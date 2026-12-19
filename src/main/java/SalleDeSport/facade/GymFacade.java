package SalleDeSport.facade;

public class GymFacade {

    private final MemberService memberService;
    private final MembershipService membershipService;
    private final CourseService courseService;
    private final ReservationService reservationService;
    private final PricingService pricingService;

    public GymFacade(MemberService memberService, MembershipService membershipService, CourseService courseService,
                     ReservationService reservationService, PricingService pricingService) {
        this.memberService = memberService;
        this.membershipService = membershipService;
        this.courseService = courseService;
        this.reservationService = reservationService;
        this.pricingService = pricingService;
    }

    /**
     * Registration workflow:
     * 1. create the membership offer (Factory Method + Decorator) - validates the options,
     * 2. register the member (validation, duplicate e-mail, notification),
     * 3. store the membership subscription.
     */
    public RegistrationResult registerMember(String firstName, String lastName, String email, String phone,
                                             MembershipType type, boolean nutritionPlan) {
        Membership membership = membershipService.createMembership(type, nutritionPlan);
        Member member = memberService.register(firstName, lastName, email, phone, type);
        MembershipSubscription subscription = membershipService.subscribe(member.getId(), membership);
        return new RegistrationResult(member, membership, subscription);
    }

    /** Changes the membership of an existing member (new subscription). */
    public MembershipSubscription changeMembership(int memberId, MembershipType type, boolean nutritionPlan) {
        return membershipService.changeMembership(memberId, type, nutritionPlan);
    }

    /**
     * Booking workflow: compute the price, create the reservation, then confirm it
     * (takes a place and sends the notifications).
     */
    public BookingResult bookCourse(int memberId, int courseId) {
        Member member = memberService.findById(memberId);
        Course course = courseService.findById(courseId);
        PriceQuote quote = pricingService.quoteForCourse(member.getMembershipType(), course);

        Reservation pending = reservationService.create(memberId, courseId);
        Reservation confirmed = reservationService.confirm(pending.getId());
        return new BookingResult(confirmed, courseService.findById(courseId), quote);
    }

    /** Cancellation workflow: state transition, capacity update and notifications. */
    public Reservation cancelReservation(int reservationId) {
        return reservationService.cancel(reservationId);
    }

    /** Price of a session for a membership type and a time period. */
    public PriceQuote calculatePrice(MembershipType type, TimePeriod period) {
        return pricingService.quote(type, period);
    }

    /** Price of a given course for a given member (strategy chosen automatically). */
    public PriceQuote calculatePriceForMember(int memberId, int courseId) {
        Member member = memberService.findById(memberId);
        Course course = courseService.findById(courseId);
        return pricingService.quoteForCourse(member.getMembershipType(), course);
    }
}

