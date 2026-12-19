package SalleDeSport.service;


public class MemberService {

    private final MemberRepository memberRepository;
    private final ReservationRepository reservationRepository;
    private final Validator<Member> validator;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    public MemberService(MemberRepository memberRepository, ReservationRepository reservationRepository,
                         Validator<Member> validator, EventPublisher eventPublisher, Clock clock) {
        this.memberRepository = memberRepository;
        this.reservationRepository = reservationRepository;
        this.validator = validator;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    /**
     * Registers a new active member. The notification is published only after a successful save.
     */
    public Member register(String firstName, String lastName, String email, String phone, MembershipType type) {
        Member member = new Member(firstName, lastName, email, phone, type, LocalDate.now(clock), MemberStatus.ACTIVE);
        normalize(member);
        validator.validateOrThrow(member);
        ensureEmailAvailable(member.getEmail(), 0);

        Member saved = memberRepository.save(member);
        eventPublisher.publish(GymEvent.forMember(NotificationEvent.MEMBER_REGISTERED, saved,
                "Membership type: " + type.getLabel() + ".", now()));
        return saved;
    }

    /** Updates name, e-mail, phone and status of an existing member. */
    public Member update(Member changes) {
        findById(changes.getId());
        Member member = changes.copy();
        normalize(member);
        validator.validateOrThrow(member);
        ensureEmailAvailable(member.getEmail(), member.getId());
        memberRepository.update(member);
        return member;
    }

    /** Deletes a member who has no pending or confirmed reservation. */
    public void delete(int memberId) {
        Member member = findById(memberId);
        int active = reservationRepository.countActiveByMemberId(memberId);
        if (active > 0) {
            throw new BusinessRuleException(member.getFullName() + " has " + active
                    + " active reservation(s). Cancel them before deleting the member.");
        }
        memberRepository.deleteById(memberId);
    }

    public Member findById(int memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member", memberId));
    }

    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    public List<Member> searchByName(String fragment) {
        if (fragment == null || fragment.isBlank()) {
            throw new ValidationException("Please enter at least one character to search.");
        }
        return memberRepository.findByName(fragment);
    }

    public Optional<Member> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Please enter an e-mail address.");
        }
        return memberRepository.findByEmail(email.trim().toLowerCase());
    }

    private void ensureEmailAvailable(String email, int currentMemberId) {
        memberRepository.findByEmail(email)
                .filter(existing -> existing.getId() != currentMemberId)
                .ifPresent(existing -> {
                    throw new DuplicateEntityException("The e-mail " + email + " is already used by member #"
                            + existing.getId() + ".");
                });
    }

    /** Cleans user input: trims texts, lower-cases the e-mail, removes spaces in the phone. */
    private static void normalize(Member member) {
        member.setFirstName(trim(member.getFirstName()));
        member.setLastName(trim(member.getLastName()));
        member.setEmail(member.getEmail() == null ? null : member.getEmail().trim().toLowerCase());
        member.setPhone(member.getPhone() == null ? null : member.getPhone().replaceAll("[\\s.\\-]", ""));
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock).withNano(0);
    }
}

