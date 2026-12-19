package SalleDeSport.service;

public class MembershipService implements MembershipChecker {

    private final MembershipFactoryProvider factories;
    private final MembershipRepository membershipRepository;
    private final MemberRepository memberRepository;
    private final PricingConfig pricingConfig;
    private final Clock clock;

    public MembershipService(MembershipFactoryProvider factories, MembershipRepository membershipRepository,
                             MemberRepository memberRepository, PricingConfig pricingConfig, Clock clock) {
        this.factories = factories;
        this.membershipRepository = membershipRepository;
        this.memberRepository = memberRepository;
        this.pricingConfig = pricingConfig;
        this.clock = clock;
    }

    /** The three offers, each one created by its own factory. */
    public List<Membership> getCatalog() {
        return factories.all().stream().map(factory -> factory.createMembership()).toList();
    }

    /**
     * Creates a membership offer. The client does not know the concrete classes:
     * the factory chosen for the type decides (Factory Method).
     *
     * @param nutritionPlan optional premium benefit, added with a decorator
     */
    public Membership createMembership(MembershipType type, boolean nutritionPlan) {
        Membership membership = factories.forType(type).createMembership();
        if (nutritionPlan) {
            if (type != MembershipType.PREMIUM) {
                throw new BusinessRuleException("The nutrition plan option is only available for Premium memberships.");
            }
            membership = new NutritionPlanDecorator(membership, pricingConfig.nutritionPlanFee());
        }
        return membership;
    }

    /** Premium membership without any decorator (used to compare basic vs decorated). */
    public Membership createBasicPremiumMembership() {
        return new PremiumMembership(pricingConfig.monthlyFee(MembershipType.PREMIUM));
    }

    /** Stores a new active membership for the member (previous one is deactivated). */
    public MembershipSubscription subscribe(int memberId, Membership membership) {
        requireMember(memberId);
        return membershipRepository.subscribe(MembershipSubscription.of(membership, memberId, LocalDate.now(clock)));
    }

    /** Changes (or renews) the membership of an existing member. */
    public MembershipSubscription changeMembership(int memberId, MembershipType type, boolean nutritionPlan) {
        requireMember(memberId);
        return subscribe(memberId, createMembership(type, nutritionPlan));
    }

    public Optional<MembershipSubscription> findActiveMembership(int memberId) {
        requireMember(memberId);
        return membershipRepository.findActiveByMemberId(memberId);
    }

    public List<MembershipSubscription> getHistory(int memberId) {
        requireMember(memberId);
        return membershipRepository.findByMemberId(memberId);
    }

    /**
     * A member can book only if his status is ACTIVE and his membership is valid today.
     */
    @Override
    public void checkCanBook(Member member) {
        if (!member.isActive()) {
            throw new InvalidMembershipException(member.getFullName() + " is " + member.getStatus()
                    + ": only ACTIVE members can book a course.");
        }
        MembershipSubscription subscription = membershipRepository.findActiveByMemberId(member.getId())
                .orElseThrow(() -> new InvalidMembershipException(member.getFullName() + " has no active membership."));
        LocalDate today = LocalDate.now(clock);
        if (!subscription.isValidOn(today)) {
            throw new InvalidMembershipException("The membership of " + member.getFullName()
                    + " is not valid today (valid from " + subscription.getStartDate()
                    + " to " + subscription.getEndDate() + ").");
        }
    }

    private Member requireMember(int memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member", memberId));
    }
}
