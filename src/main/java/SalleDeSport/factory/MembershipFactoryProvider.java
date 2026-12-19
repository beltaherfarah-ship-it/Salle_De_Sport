package SalleDeSport.factory;

public class MembershipFactoryProvider {

    private final Map<MembershipType, MembershipFactory> factories = new EnumMap<>(MembershipType.class);

    public MembershipFactoryProvider(Collection<? extends MembershipFactory> factories) {
        for (MembershipFactory factory : factories) {
            this.factories.put(factory.getType(), factory);
        }
    }

    public MembershipFactory forType(MembershipType type) {
        MembershipFactory factory = factories.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("No membership factory registered for " + type);
        }
        return factory;
    }

    public List<MembershipFactory> all() {
        return List.copyOf(factories.values());
    }
}
