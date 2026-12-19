package SalleDeSport.service;

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final MemberRepository memberRepository;
    private final CourseRepository courseRepository;
    private final MembershipChecker membershipChecker;
    private final PricingService pricingService;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    public ReservationService(ReservationRepository reservationRepository, MemberRepository memberRepository,
                              CourseRepository courseRepository, MembershipChecker membershipChecker,
                              PricingService pricingService, EventPublisher eventPublisher, Clock clock) {
        this.reservationRepository = reservationRepository;
        this.memberRepository = memberRepository;
        this.courseRepository = courseRepository;
        this.membershipChecker = membershipChecker;
        this.pricingService = pricingService;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    /** Creates a PENDING reservation. No place is taken until confirmation. */
    public Reservation create(int memberId, int courseId) {
        Member member = findMember(memberId);
        Course course = findCourse(courseId);

        membershipChecker.checkCanBook(member);
        if (course.getDate().isBefore(LocalDate.now(clock))) {
            throw new BusinessRuleException("The course '" + course.getName() + "' has already taken place.");
        }
        if (!course.hasAvailablePlaces()) {
            throw new BusinessRuleException("The course '" + course.getName() + "' is full.");
        }
        if (reservationRepository.existsActive(memberId, courseId)) {
            throw new DuplicateEntityException(member.getFullName() + " already has an active reservation for '"
                    + course.getName() + "'.");
        }

        PriceQuote quote = pricingService.quoteForCourse(member.getMembershipType(), course);
        Reservation reservation = new Reservation(memberId, courseId, quote.finalPrice(), quote.period(), now());
        return reservationRepository.save(reservation);
    }

    /** PENDING -> CONFIRMED: takes one place in the course (transaction) and notifies the member. */
    public Reservation confirm(int reservationId) {
        Reservation reservation = findById(reservationId);
        Member member = findMember(reservation.getMemberId());
        Course course = findCourse(reservation.getCourseId());

        reservation.confirm(now());                         // State pattern: may throw
        membershipChecker.checkCanBook(member);
        reservationRepository.updateStatusAndCapacity(reservation, -1);

        eventPublisher.publish(GymEvent.forMember(NotificationEvent.RESERVATION_CONFIRMED, member,
                describe(course, reservation), now()));
        return reservation;
    }

    /** PENDING/CONFIRMED -> CANCELLED: releases the place if it was confirmed, then notifies. */
    public Reservation cancel(int reservationId) {
        Reservation reservation = findById(reservationId);
        Member member = findMember(reservation.getMemberId());
        Course course = findCourse(reservation.getCourseId());

        boolean releasesPlace = reservation.occupiesPlace();
        reservation.cancel(now());                          // State pattern: may throw
        reservationRepository.updateStatusAndCapacity(reservation, releasesPlace ? 1 : 0);

        eventPublisher.publish(GymEvent.forMember(NotificationEvent.RESERVATION_CANCELLED, member,
                describe(course, reservation), now()));
        return reservation;
    }

    public Reservation findById(int reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException("Reservation", reservationId));
    }

    /** Returns the course with its current number of available places. */
    public Course checkAvailability(int courseId) {
        return findCourse(courseId);
    }

    public List<ReservationDetails> findAll() {
        return reservationRepository.findAllDetails();
    }

    public List<ReservationDetails> findActive() {
        return reservationRepository.findActiveDetails();
    }

    public List<ReservationDetails> getHistory(int memberId) {
        findMember(memberId);
        return reservationRepository.findDetailsByMemberId(memberId);
    }

    private Member findMember(int memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member", memberId));
    }

    private Course findCourse(int courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course", courseId));
    }

    private static String describe(Course course, Reservation reservation) {
        return "Course: " + course.getName() + " on " + course.getDate() + " at "
                + DateTimeUtils.format(course.getStartTime()) + " (price " + Money.format(reservation.getPrice()) + ").";
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).withNano(0);
    }
}

