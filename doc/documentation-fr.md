# Gym Management System — Documentation complète (français)

> Projet universitaire de Programmation Orientée Objet (POO)
> Java 21 · Maven · SQLite · JDBC · JUnit 5 · Mockito · JaCoCo · PlantUML
> Application **console** (aucune interface graphique).

---

## Sommaire

- [A. Introduction](#a-introduction)
- [B. Architecture](#b-architecture)
- [C. Programmation orientée objet](#c-programmation-orientée-objet)
- [D. Les cinq principes SOLID](#d-les-cinq-principes-solid)
- [E. Les six Design Patterns](#e-les-six-design-patterns)
- [F. Base de données](#f-base-de-données)
- [G. Tests](#g-tests)
- [H. Installation et exécution](#h-installation-et-exécution)
- [I. Préparation à la soutenance orale](#i-préparation-à-la-soutenance-orale)

---

## A. Introduction

### A.1 Contexte du projet

Une salle de sport gère chaque jour des **membres**, des **abonnements**, des **cours collectifs**
(yoga, HIIT, spinning…) encadrés par des **coachs**, des **réservations** avec des places limitées,
des **tarifs** qui varient selon le type d'abonnement et l'heure, et des **notifications** envoyées aux
membres. Le *Gym Management System* centralise toutes ces opérations dans une application Java en
console, avec une base de données locale SQLite.

### A.2 Problématique

Sans logiciel, la gestion est manuelle et source d'erreurs :

- un cours peut être **sur-réservé** (plus de réservations que de places) ;
- un membre suspendu ou dont l'abonnement est **expiré** peut réserver ;
- un même email peut être utilisé par **deux membres** ;
- les prix varient (étudiant, heures creuses…) et sont **calculés à la main** ;
- les membres ne sont **pas prévenus** d'un changement d'horaire.

### A.3 Objectifs

1. Construire une application **complète, exécutable et testée**.
2. Démontrer les concepts de la **POO** (encapsulation, héritage, polymorphisme, abstraction, interfaces,
   composition, injection de dépendances).
3. Appliquer réellement les **cinq principes SOLID**.
4. Utiliser **exactement six Design Patterns GoF** dans de vrais workflows :
   Factory Method, Strategy, Observer, State, Decorator, Facade.
5. Persister les données avec **SQLite + JDBC** (sans ORM), avec transactions.
6. Tester avec **JUnit 5 + Mockito** et mesurer la couverture avec **JaCoCo**.

### A.4 Exigences fonctionnelles (réalisées)

| Module | Fonctionnalités |
|---|---|
| Membres | Ajouter, modifier, supprimer (avec confirmation), afficher tous, rechercher par ID / nom / email, validation complète, email unique |
| Abonnements | 3 types (Étudiant, Standard, Premium) avec description, prix, durée, avantages, conditions ; création par Factory Method ; avantages Premium ajoutés par Decorator ; changement / renouvellement |
| Cours | CRUD, recherche, affectation d'un coach, modification du planning, places disponibles, validation de la capacité et des horaires, détection des conflits de coach |
| Réservations | Créer, confirmer, annuler, afficher, historique par membre, vérifier la disponibilité, refuser les doublons, refuser si complet, vérifier l'abonnement, statuts PENDING / CONFIRMED / CANCELLED (State) |
| Tarification | 6 combinaisons (3 types × heures pleines / creuses), configuration centralisée (`pricing.properties`), explication détaillée du calcul (Strategy) |
| Notifications | Email, SMS et interne simulés ; 4 événements ; plusieurs observateurs ; historique en base ; activation / désactivation des canaux (Observer) |

### A.5 Exigences techniques

| Élément | Choix |
|---|---|
| Langage | Java 21 |
| IDE | IntelliJ IDEA |
| Build | Maven (`pom.xml`) |
| Base de données | SQLite (fichier local `gym.db`), driver `org.xerial:sqlite-jdbc` |
| Accès aux données | JDBC pur + `PreparedStatement` (pas d'ORM, pas de JPA/Hibernate) |
| Tests | JUnit 5, Mockito, JaCoCo |
| UML | PlantUML (fichiers `.puml` éditables + aperçus `.png`) |
| Interface | Console (`Scanner`), menus et sous-menus |
| Langue du code | Anglais — langue de la documentation : français |

---

## B. Architecture

### B.1 Structure du projet

```
GymManagementSystem/
├── pom.xml
├── README.md
├── src/main/java/com/gym/
│   ├── Main.java                 point d'entrée (méthode main)
│   ├── ApplicationContext.java   composition root : crée et relie tous les objets
│   ├── model/                    entités : Member, Course, Reservation, MembershipSubscription,
│   │                             AbstractMembership, Student/Standard/PremiumMembership, records
│   ├── enums/                    MembershipType, MemberStatus, ReservationStatus, TimePeriod,
│   │                             NotificationChannel, NotificationEvent
│   ├── interfaces/               Membership, ConnectionProvider, EventPublisher, ObserverRegistry,
│   │                             NotificationRecorder, NotificationHistoryReader, MembershipChecker, Validator
│   ├── exception/                GymException et ses sous-classes (exceptions métier)
│   ├── repository/               interfaces *Repository + implémentations Sqlite*Repository
│   ├── database/                 DatabaseConnection, DatabaseInitializer, SqlExecutor
│   ├── service/                  services métier + validateurs + PeakHoursPolicy
│   ├── factory/                  Factory Method
│   ├── strategy/                 Strategy
│   ├── observer/                 Observer
│   ├── state/                    State
│   ├── decorator/                Decorator
│   ├── facade/                   Facade
│   ├── console/                  menus, ConsoleIO, MenuRunner, TablePrinter
│   └── util/                     PricingConfig, TimeRange, Money, DateTimeUtils
├── src/main/resources/
│   ├── pricing.properties        configuration centralisée des prix
│   └── sql/schema.sql, sql/data.sql
├── src/test/java/com/gym/        tests unitaires et d'intégration (même découpage en packages)
└── docs/                         diagrammes PlantUML + cette documentation
```

> Remarque : Maven impose `src/main/resources` (et non `src/resources`) pour que les scripts SQL
> soient copiés dans le classpath ; c'est la convention standard reconnue par IntelliJ.

### B.2 Responsabilités des packages

| Package | Responsabilité | Ne fait jamais… |
|---|---|---|
| `console` | Lire les saisies, afficher les résultats | de logique métier ni de SQL |
| `facade` | Enchaîner plusieurs services pour un workflow | de SQL |
| `service` | Règles métier, validations, coordination des repositories | d'affichage console ni de SQL |
| `repository` | Requêtes SQL d'une table | de règle métier |
| `database` | Connexion, initialisation, exécution JDBC, transactions | de règle métier |
| `model` / `enums` | Données et comportements propres aux entités | d'accès à la base |
| `factory`, `strategy`, `observer`, `state`, `decorator` | Les design patterns | — |
| `util` | Configuration et petits outils (prix, dates) | — |

### B.3 Architecture en couches

![Architecture](architecture/architecture-diagram.png)
(source : `docs/architecture/architecture-diagram.puml`)

```
Console (menus)  ──►  GymFacade  ──►  Services  ──►  Repositories (interfaces)
                                         │                    ▲
                                         ▼                    │ implémente
                                 Patterns (factory,   Sqlite*Repository ─► SqlExecutor ─► SQLite
                                 strategy, observer…)
```

Chaque couche ne dépend que de la couche inférieure, et à travers des **interfaces**. Les
dépendances sont créées à un seul endroit : `ApplicationContext` (*composition root*).

### B.4 Fonctionnement de l'application (workflow)

1. `Main` crée `ApplicationContext` avec le fichier `gym.db`.
2. `DatabaseInitializer` exécute `schema.sql` (création des tables si elles n'existent pas) puis,
   si la base est vide, `data.sql` (données de démonstration).
3. `ApplicationContext` instancie les repositories, les services, les fabriques, les stratégies,
   le centre de notifications et ses 3 observateurs, puis la façade.
4. `MainMenu` affiche le menu principal ; chaque choix ouvre un sous-menu.
5. Un sous-menu lit les saisies (`ConsoleIO`), appelle la façade ou un service, affiche le résultat.
   Les erreurs métier (`GymException`) sont affichées par `MenuRunner` sous la forme `[ERROR] …` :
   l'application ne plante jamais.

### B.5 Organisation de la base de données

Cinq tables : `members`, `memberships`, `courses`, `reservations`, `notifications`
(détails en section F).

---

## C. Programmation orientée objet

| Concept | Définition simple | Exemple réel dans le projet |
|---|---|---|
| **Encapsulation** | Les données sont privées et accessibles par des méthodes contrôlées. | `Course` : attributs `private` ; la capacité ne change que via `changeCapacity()`, qui refuse une capacité inférieure aux places déjà réservées. `Reservation` : le statut ne change que via `confirm()` / `cancel()`. |
| **Héritage** | Une classe réutilise et spécialise une classe parente. | `StudentMembership`, `StandardMembership`, `PremiumMembership` héritent de `AbstractMembership`. Les 3 fabriques héritent de `MembershipFactory`. `InvalidMembershipException` hérite de `BusinessRuleException` qui hérite de `GymException`. |
| **Polymorphisme** | Un même appel produit un comportement différent selon l'objet réel. | `strategy.calculate(period)` : calcul différent pour étudiant / standard / premium. `state.confirm()` : accepté en `PendingState`, refusé en `ConfirmedState`. `membership.getMonthlyPrice()` : simple pour `PremiumMembership`, cumulé pour un décorateur. |
| **Abstraction** | On manipule le « quoi » sans connaître le « comment ». | Les services utilisent `MemberRepository` sans savoir que c'est SQLite. `MembershipService` utilise `MembershipFactory` sans connaître la classe créée. |
| **Interfaces** | Contrat que plusieurs classes respectent. | `Membership`, `PricingStrategy`, `ReservationState`, `NotificationObserver`, `EventPublisher`, `ConnectionProvider`, `Validator<T>`… |
| **Classes abstraites** | Classe incomplète qui factorise du code commun. | `AbstractMembership`, `MembershipFactory`, `MembershipDecorator`. |
| **Composition** | Un objet contient d'autres objets et leur délègue du travail. | Un décorateur **contient** un `Membership` (`wrapped`). `Reservation` **contient** son `ReservationState`. `NotificationCenter` **contient** une liste d'observateurs. `GymFacade` **contient** 5 services. |
| **Injection de dépendances** | Un objet reçoit ses dépendances (constructeur) au lieu de les créer. | `new MemberService(memberRepository, reservationRepository, validator, publisher, clock)` dans `ApplicationContext`. Dans les tests, on injecte des **mocks** Mockito et une horloge fixe (`Clock.fixed`). |

Autres bonnes pratiques visibles :

- **records Java** pour les objets de données immuables (`PriceQuote`, `GymEvent`, `Notification`, `PricingConfig`…) ;
- **exceptions métier** explicites (`DuplicateEntityException`, `InvalidStateTransitionException`…) ;
- **aucun état global statique** : la seule chose `static` est constituée de constantes et de fonctions utilitaires pures ;
- `java.time.Clock` injectée : la « date du jour » est contrôlable dans les tests.

---

## D. Les cinq principes SOLID

### D.1 SRP — Single Responsibility Principle (responsabilité unique)

- **Définition :** une classe ne doit avoir qu'une seule raison de changer.
- **Classes concernées :** `MemberValidator`, `MemberService`, `SqliteMemberRepository`, `MemberMenu`,
  `TablePrinter`, `NotificationMessageFormatter`, `PeakHoursPolicy`.
- **Implémentation :** pour les membres, la responsabilité est découpée en quatre classes :
  `MemberValidator` (règles de format), `MemberService` (règles métier : email unique, suppression
  impossible avec réservations actives), `SqliteMemberRepository` (SQL), `MemberMenu` (saisie/affichage).
- **Exemple pratique :** si la règle du téléphone change, seul `MemberValidator` est modifié ; si l'on
  passe de SQLite à MySQL, seuls les repositories changent ; si l'on change l'affichage, seuls les menus changent.
- **Explication orale :** « Chaque classe a un seul métier. Le validateur valide, le service applique les
  règles, le repository parle à la base, le menu parle à l'utilisateur. »

### D.2 OCP — Open/Closed Principle (ouvert/fermé)

- **Définition :** une classe doit être ouverte à l'extension mais fermée à la modification.
- **Classes concernées :** `MembershipDecorator` et ses sous-classes, `PricingStrategy`,
  `NotificationObserver`, `MembershipFactoryProvider`, `MainMenu`, `PricingConfig` + `pricing.properties`.
- **Implémentation :**
  - ajouter un avantage (ex. « accès piscine ») = créer un nouveau décorateur, **sans modifier** `PremiumMembership` ;
  - ajouter un canal (ex. notification push) = créer un nouvel observateur et l'abonner, **sans modifier** les services ;
  - `MainMenu` reçoit une `List<Menu>` : ajouter un menu ne modifie pas `MainMenu` ;
  - changer un prix = modifier `pricing.properties`, **aucun code Java**.
- **Explication orale :** « On ajoute des fonctionnalités en ajoutant des classes, pas en modifiant celles qui marchent déjà. »

### D.3 LSP — Liskov Substitution Principle (substitution de Liskov)

- **Définition :** un objet d'une sous-classe doit pouvoir remplacer un objet de la classe parente (ou de
  l'interface) sans casser le programme.
- **Classes concernées :** toutes les implémentations de `Membership` (memberships de base et décorateurs),
  de `PricingStrategy`, de `ReservationState`, de `NotificationObserver`, de `MemberRepository`.
- **Implémentation :** `MembershipSubscription.of(Membership m, …)` fonctionne avec `StudentMembership`
  comme avec `NutritionPlanDecorator(SpaAccessDecorator(...))`. `PricingService` traite les trois stratégies
  de la même façon. Les tests remplacent `MemberRepository` par un mock et le service fonctionne pareil.
  Le test `strategiesAreInterchangeableThroughTheInterface` vérifie ce comportement commun.
- **Explication orale :** « Partout où j'attends un `Membership`, je peux donner n'importe quel abonnement,
  décoré ou non, et le programme reste correct. »

### D.4 ISP — Interface Segregation Principle (ségrégation des interfaces)

- **Définition :** un client ne doit pas dépendre de méthodes qu'il n'utilise pas ; on préfère plusieurs petites interfaces.
- **Classes concernées :** `EventPublisher` / `ObserverRegistry`, `NotificationRecorder` /
  `NotificationHistoryReader`, `MembershipChecker`.
- **Implémentation :**
  - `NotificationCenter` implémente deux interfaces : les services ne voient que `publish()` (`EventPublisher`),
    seul `NotificationService` voit `subscribe()/unsubscribe()` (`ObserverRegistry`) ;
  - les observateurs ne voient que `record()` (`NotificationRecorder`), le menu ne voit que la lecture
    (`NotificationHistoryReader`) ; `NotificationRepository` étend les deux ;
  - `ReservationService` dépend de `MembershipChecker` (une seule méthode `checkCanBook`) et non de tout `MembershipService`.
- **Explication orale :** « Je donne à chaque classe uniquement les méthodes dont elle a besoin. Un service
  peut publier un événement mais ne peut pas désabonner un observateur. »

### D.5 DIP — Dependency Inversion Principle (inversion des dépendances)

- **Définition :** les modules de haut niveau ne dépendent pas des modules de bas niveau ; les deux dépendent d'abstractions.
- **Classes concernées :** tous les services, `SqlExecutor`, `ConnectionProvider`, `ApplicationContext`.
- **Implémentation :** `ReservationService` dépend des interfaces `ReservationRepository`, `MemberRepository`,
  `CourseRepository`, `MembershipChecker`, `EventPublisher` ; `SqlExecutor` dépend de `ConnectionProvider` ;
  `MainMenu` dépend de l'interface `Menu`. Les classes concrètes ne sont créées que dans `ApplicationContext`.
- **Exemple pratique :** dans `ReservationServiceTest`, les repositories sont des mocks ; dans les tests
  d'intégration, `ConnectionProvider` pointe vers un fichier SQLite temporaire.
- **Explication orale :** « Mes services dépendent d'interfaces, pas de SQLite. On branche l'implémentation
  au démarrage, ce qui rend le code testable et remplaçable. »

---

## E. Les six Design Patterns

Les diagrammes PlantUML dédiés se trouvent dans `docs/design-patterns/` (un `.puml` + un aperçu `.png` par pattern).
Le menu **7. Demonstrate Design Patterns** de l'application montre chaque pattern en action.

### E.1 Factory Method (création)

- **Définition :** une classe abstraite déclare une méthode de création ; ce sont les sous-classes qui
  décident quelle classe concrète instancier.
- **Catégorie :** création.
- **Objectif :** créer les trois types d'abonnement sans que le code client connaisse les classes concrètes.
- **Pourquoi ce choix :** chaque abonnement a ses propres prix, durée, avantages et conditions ; le Premium
  nécessite en plus un assemblage de décorateurs. La logique de construction est isolée dans une fabrique par type.
- **Classes :** `MembershipFactory` (Creator) ; `StudentMembershipFactory`, `StandardMembershipFactory`,
  `PremiumMembershipFactory` (ConcreteCreator) ; `Membership` (Product) ; `StudentMembership`… (ConcreteProduct) ;
  `MembershipFactoryProvider` (choisit la fabrique) ; `MembershipService` (client).
- **Fonctionnement :** `factories.forType(type).createMembership()` → la fabrique retourne un `Membership`.
- **Exemple réel :** inscription d'un membre (`GymFacade.registerMember`), changement d'abonnement, catalogue des offres.
- **Diagramme :** `docs/design-patterns/01-factory-method.puml`
- **Tests :** `MembershipFactoryTest` (création Étudiant / Standard / Premium, provider, type inconnu).
- **Avantages :** client découplé des classes concrètes ; ajout d'un type = une nouvelle fabrique ; construction complexe cachée.
- **Inconvénients :** une classe de fabrique par produit (plus de classes).
- **Explication orale :** « Le service demande "donne-moi un abonnement Premium" à la bonne fabrique ; c'est
  la fabrique qui sait comment le construire. Le service ne fait jamais `new PremiumMembership()`. »

### E.2 Strategy (comportement)

- **Définition :** une famille d'algorithmes interchangeables, encapsulés chacun dans une classe, choisis à l'exécution.
- **Catégorie :** comportement.
- **Objectif :** calculer le prix d'une séance selon le type d'abonnement et la période (pleine / creuse).
- **Pourquoi ce choix :** évite un gros `if/else` ou `switch` ; chaque règle de prix est isolée et testable.
- **Classes :** `PricingStrategy` (Strategy) ; `StudentPricingStrategy`, `StandardPricingStrategy`,
  `PremiumPricingStrategy` (ConcreteStrategy) ; `PricingService` (Context) ; `PeakHoursPolicy` (détermine la
  période) ; `PricingConfig` (paramètres centralisés) ; `OffPeakAdjustment` (remise heures creuses partagée).
- **Fonctionnement :** `PricingService` stocke les stratégies dans une `Map<MembershipType, PricingStrategy>`
  et choisit dynamiquement celle du membre ; la période est calculée à partir de l'heure de début du cours.
- **Grille (configuration par défaut, base 10 €) :**

  | Abonnement | Heures pleines | Heures creuses (-20 %) |
  |---|---|---|
  | Étudiant (-30 %) | 7,00 € | 5,60 € |
  | Standard (prix normal) | 10,00 € | 8,00 € |
  | Premium (+20 %) | 12,00 € | 9,60 € |

  Heures pleines : 07:00-09:00 et 17:00-21:00 (configurable).
- **Exemple réel :** chaque réservation enregistre le prix calculé ; menu « Pricing Management ».
- **Diagramme :** `docs/design-patterns/02-strategy.puml` ; séquence `docs/sequence/sequence-dynamic-pricing.puml`
- **Tests :** `PricingStrategyTest` (les 6 combinaisons, explication, configuration), `PricingServiceTest` (sélection, bornes horaires).
- **Avantages :** algorithmes interchangeables, plus de conditions imbriquées, respect d'OCP.
- **Inconvénients :** plus de classes ; le contexte doit savoir choisir la stratégie.
- **Explication orale :** « Chaque type d'abonnement a sa propre formule de prix dans sa propre classe. Le
  service de tarification choisit la bonne formule au moment du calcul. »

### E.3 Observer (comportement)

- **Définition :** un sujet notifie automatiquement une liste d'observateurs abonnés quand un événement se produit.
- **Catégorie :** comportement.
- **Objectif :** envoyer des notifications (email, SMS, interne) après les événements importants.
- **Pourquoi ce choix :** les services n'ont pas à connaître les canaux ; on peut ajouter / retirer un canal sans toucher aux services.
- **Classes :** `NotificationCenter` (Subject, implémente `EventPublisher` et `ObserverRegistry`) ;
  `NotificationObserver` (Observer) ; `EmailNotificationObserver`, `SmsNotificationObserver`,
  `InternalNotificationObserver` (ConcreteObserver) ; `GymEvent` (événement) ; `NotificationMessageFormatter` ;
  `NotificationRecorder` (historique SQLite).
- **Fonctionnement :** après une opération **réussie**, le service appelle `publish(event)` ; le centre appelle
  `update(event)` sur chaque observateur ; chacun affiche le message simulé et l'enregistre dans `notifications`.
  Si un observateur échoue, les autres sont quand même notifiés.
- **Événements :** `MEMBER_REGISTERED`, `RESERVATION_CONFIRMED`, `RESERVATION_CANCELLED`, `COURSE_SCHEDULE_CHANGED`.
- **Exemple réel :** une modification d'horaire notifie tous les membres ayant une réservation active sur ce cours.
- **Diagramme :** `docs/design-patterns/03-observer.puml` ; séquence `docs/sequence/sequence-notification.puml`
- **Tests :** `NotificationCenterTest`, `NotificationObserversTest`, `ObserverWorkflowTest`
  (notification après inscription / confirmation / annulation, plusieurs observateurs, aucune notification après un échec).
- **Avantages :** couplage faible, extensible, canaux activables/désactivables à l'exécution.
- **Inconvénients :** ordre des notifications implicite ; plus difficile à déboguer (appels indirects).
- **Explication orale :** « Le service crie "réservation confirmée !" une seule fois ; tous ceux qui sont
  abonnés — email, SMS, interne — réagissent chacun à leur manière. »

### E.4 State (comportement)

- **Définition :** un objet change de comportement quand son état interne change ; chaque état est une classe.
- **Catégorie :** comportement.
- **Objectif :** gérer le cycle de vie d'une réservation et refuser les transitions invalides.
- **Pourquoi ce choix :** les règles « que peut-on faire dans cet état ? » sont regroupées dans chaque classe
  d'état au lieu d'un `switch` répété partout.
- **Classes :** `Reservation` (Context) ; `ReservationState` (State) ; `PendingState`, `ConfirmedState`,
  `CancelledState` (ConcreteState) ; `ReservationStates` (reconstruit l'état depuis la base).
- **Transitions :**

  | Depuis \ Action | `confirm()` | `cancel()` |
  |---|---|---|
  | PENDING | → CONFIRMED (prend une place) | → CANCELLED |
  | CONFIRMED | **refusé** | → CANCELLED (libère une place) |
  | CANCELLED | **refusé** | **refusé** |

- **Fonctionnement :** `reservation.confirm()` exécute `state = state.confirm()`. `occupiesPlace()` indique
  si une annulation doit libérer une place (polymorphisme : seul `ConfirmedState` retourne `true`).
- **Diagramme :** `docs/design-patterns/04-state.puml` et `04-state-machine.puml`
- **Tests :** `ReservationStateTest` (transitions valides et invalides), `ReservationServiceTest`.
- **Avantages :** règles claires par état, ajout d'un état facile, pas de conditions dispersées.
- **Inconvénients :** une classe par état.
- **Explication orale :** « Une réservation confirmée sait qu'on ne peut pas la confirmer une deuxième fois :
  c'est l'objet état lui-même qui refuse. »

### E.5 Decorator (structure)

- **Définition :** ajouter dynamiquement des responsabilités à un objet en l'enveloppant dans un autre objet
  qui a la même interface.
- **Catégorie :** structure.
- **Objectif :** ajouter les avantages Premium (coaching, spa, plan nutritionnel) sans modifier la classe de base.
- **Pourquoi ce choix :** les combinaisons d'options sont nombreuses ; l'héritage créerait une explosion de
  sous-classes (`PremiumWithSpa`, `PremiumWithSpaAndCoaching`…).
- **Classes :** `Membership` (Component) ; `PremiumMembership` (ConcreteComponent) ; `MembershipDecorator`
  (Decorator) ; `PersonalCoachingDecorator`, `SpaAccessDecorator`, `NutritionPlanDecorator` (ConcreteDecorator).
- **Fonctionnement :** chaque décorateur délègue à l'objet enveloppé puis ajoute son avantage et son tarif.
- **Différence basique / décoré :**

  | Objet | Prix mensuel | Avantages |
  |---|---|---|
  | `PremiumMembership` seul | 60 € | 4 |
  | + `PersonalCoachingDecorator` + `SpaAccessDecorator` (offre Premium vendue) | 85 € | 6 |
  | + `NutritionPlanDecorator` (option à l'inscription) | 93 € | 7 (+ 1 condition) |

- **Exemple réel :** `PremiumMembershipFactory` assemble les décorateurs ; l'option nutrition est proposée
  à l'inscription d'un membre Premium (`MembershipService.createMembership(PREMIUM, true)`).
- **Diagramme :** `docs/design-patterns/05-decorator.puml`
- **Tests :** `MembershipDecoratorTest` (avantages de base, avantages ajoutés, décorateurs combinés).
- **Avantages :** combinaisons libres à l'exécution, classe de base intacte (OCP).
- **Inconvénients :** beaucoup de petits objets ; l'ordre d'empilement peut compter.
- **Explication orale :** « Comme des couches de vêtements : l'abonnement de base reste le même, et chaque
  couche ajoute un avantage et un prix. »

### E.6 Facade (structure)

- **Définition :** une interface simple qui cache la complexité d'un sous-système.
- **Catégorie :** structure.
- **Objectif :** simplifier les workflows principaux pour la console.
- **Pourquoi ce choix :** une réservation implique 4 services dans un ordre précis ; les menus ne doivent pas connaître cet ordre.
- **Classes :** `GymFacade` (Facade) ; `MemberService`, `MembershipService`, `CourseService`,
  `ReservationService`, `PricingService` (sous-système) ; `RegistrationResult`, `BookingResult`.
- **Méthodes :** `registerMember`, `changeMembership`, `bookCourse`, `cancelReservation`, `calculatePrice`,
  `calculatePriceForMember`.
- **Fonctionnement (`bookCourse`) :** trouver le membre → trouver le cours → calculer le prix → créer la réservation → la confirmer.
- **Exemple réel :** `MemberMenu`, `ReservationMenu`, `PricingMenu`, `MembershipMenu` appellent la façade.
- **Diagramme :** `docs/design-patterns/06-facade.puml` ; séquences inscription et réservation.
- **Tests :** `GymFacadeTest` (inscription, réservation, annulation, tarification — services mockés, ordre vérifié avec `InOrder`).
- **Avantages :** console simple, workflows centralisés, couplage réduit.
- **Inconvénients :** risque de « classe dieu » si on y met tout — ici, les opérations CRUD simples restent dans les services.
- **Explication orale :** « La façade, c'est l'accueil de la salle de sport : on demande "je veux réserver" et
  l'accueil s'occupe de tout vérifier en coulisse. »

---

## F. Base de données

### F.1 SQLite

SQLite est une base de données **embarquée** : toute la base tient dans un fichier (`gym.db`), aucun serveur
n'est nécessaire. Le fichier est créé automatiquement au premier lancement dans le dossier de travail
(racine du projet sous IntelliJ). Un autre emplacement peut être choisi avec `-Dgym.db=chemin/fichier.db`.

### F.2 JDBC

JDBC est l'API standard Java pour exécuter du SQL. Le driver `org.xerial:sqlite-jdbc` est déclaré dans le `pom.xml`.
Aucun ORM (ni JPA, ni Hibernate) : toutes les requêtes sont écrites à la main dans les repositories.

### F.3 Connexion

`DatabaseConnection` (implémente `ConnectionProvider`) ouvre une connexion `jdbc:sqlite:<chemin>` et **active
les clés étrangères** (`enforceForeignKeys(true)`), désactivées par défaut dans SQLite.
`DatabaseInitializer` exécute `sql/schema.sql` puis `sql/data.sql` (si la base est vide), chacun dans une transaction.

### F.4 Tables

| Table | Contenu | Contraintes principales |
|---|---|---|
| `members` | membres | PK `id`, `email` **UNIQUE**, NOT NULL, CHECK sur `membership_type` et `status` |
| `memberships` | abonnements souscrits (historique) | FK `member_id` → `members` ON DELETE CASCADE, CHECK prix ≥ 0, durée > 0, `end_date > start_date`, index unique partiel : **un seul abonnement actif par membre** |
| `courses` | cours | CHECK `max_capacity > 0`, `0 ≤ available_places ≤ max_capacity`, `end_time > start_time`, UNIQUE (`name`, `course_date`, `start_time`) |
| `reservations` | réservations | FK vers `members` et `courses`, CHECK statut et période, index unique partiel : **une seule réservation active (PENDING/CONFIRMED) par membre et par cours** |
| `notifications` | historique des notifications | FK `member_id` ON DELETE SET NULL (l'historique est conservé), CHECK canal et événement |

### F.5 Relations

- Un **membre** a 0..n **abonnements** (dont un seul actif), 0..n **réservations**, 0..n **notifications**.
- Un **cours** a 0..n **réservations**.
- Une **réservation** relie un membre et un cours.

### F.6 Repositories

Une interface par table (`MemberRepository`, `MembershipRepository`, `CourseRepository`,
`ReservationRepository`, `NotificationRepository`) et une implémentation SQLite (`Sqlite…Repository`).
**Tout le SQL est dans ces classes** ; les services ne contiennent aucune requête.
`SqlExecutor` factorise le code JDBC répétitif (connexion, binding, conversion des exceptions).

### F.7 PreparedStatement

Toutes les requêtes utilisent `PreparedStatement` avec des paramètres `?`. Avantages : protection contre
l'**injection SQL**, conversion propre des types (dates au format ISO), lisibilité.

### F.8 Transactions

Une transaction garantit que plusieurs requêtes réussissent **toutes** ou **aucune** (`commit` / `rollback`).
`SqlExecutor.inTransaction(...)` désactive l'auto-commit, exécute le travail, puis valide ou annule.

Utilisations :

1. **Confirmation d'une réservation** (`SqliteReservationRepository.updateStatusAndCapacity(r, -1)`) :
   `UPDATE courses SET available_places = available_places - 1 WHERE … available_places - 1 >= 0`
   puis `UPDATE reservations SET status = 'CONFIRMED'`. Si le cours est complet, 0 ligne est modifiée →
   exception → **rollback** : la réservation reste PENDING.
2. **Annulation** (`… , +1` si elle était confirmée) : libération de la place + nouveau statut, ensemble.
3. **Souscription d'abonnement** : désactivation de l'ancien abonnement + insertion du nouveau + mise à jour
   du type du membre.

Ainsi, le statut des réservations et la capacité des cours restent **toujours cohérents**
(vérifié par `DatabaseInitializerIntegrationTest.sampleCapacitiesAreConsistentWithConfirmedReservations`).

---

## G. Tests

### G.1 JUnit 5

Framework de tests (`@Test`, `@BeforeEach`, `@TempDir`, `assertEquals`, `assertThrows`…).
Les tests sont organisés dans les mêmes packages que le code : `model`, `service`, `factory`, `strategy`,
`observer`, `state`, `decorator`, `facade`, `repository`, `integration`, `util`.

### G.2 Mockito

Mockito crée de faux objets (**mocks**) pour isoler la classe testée :
`mock(MemberRepository.class)`, `when(...).thenReturn(...)`, `verify(publisher, never()).publish(any())`,
`ArgumentCaptor`, `InOrder`. Exemple : `MemberServiceTest` vérifie qu'un email en doublon empêche la
sauvegarde **et** la notification, sans aucune base de données.

### G.3 Tests d'intégration

Ils utilisent une **vraie base SQLite isolée** créée dans un dossier temporaire JUnit (`@TempDir`) :

- `*RepositoryIntegrationTest` : SQL, contraintes (email unique, clés étrangères, CHECK), transactions et rollback ;
- `DatabaseInitializerIntegrationTest` : création des 5 tables, idempotence, cohérence des données d'exemple ;
- `GymWorkflowIntegrationTest` : workflows complets via `ApplicationContext` (inscription, réservation,
  annulation, cours complet, doublon, changement d'horaire, suppression) avec une horloge fixe.

### G.4 Couverture des exigences de test

| Exigence | Tests |
|---|---|
| Membres : inscription, email invalide, champs vides, doublon, modification, suppression | `MemberServiceTest`, `ValidatorTest`, `MemberRepositoryIntegrationTest` |
| Tarification : 6 combinaisons | `PricingStrategyTest` (`studentPeak` … `premiumOffPeak`), `PricingServiceTest` |
| Réservations : succès, complet, doublon, annulation, capacité, abonnement invalide, transitions | `ReservationServiceTest`, `ReservationStateTest`, `ReservationRepositoryIntegrationTest`, `GymWorkflowIntegrationTest` |
| Observer : inscription, confirmation, annulation, plusieurs observateurs, pas de notification après échec | `ObserverWorkflowTest`, `NotificationCenterTest`, `NotificationObserversTest` |
| Factory | `MembershipFactoryTest` |
| Decorator | `MembershipDecoratorTest` |
| Facade | `GymFacadeTest` |

### G.5 Résultats des tests

Résultat obtenu lors de la vérification du projet :

```
Tests run: 166, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

(26 classes de test, plus deux classes d'aide : `TestFixtures` et `TestDatabase`.)

### G.6 JaCoCo et rapport de couverture

JaCoCo mesure les lignes de code exécutées par les tests. Le `pom.xml` :

- génère le rapport HTML à chaque `mvn test` → `target/site/jacoco/index.html` ;
- vérifie lors de `mvn verify` que la couverture des lignes est **≥ 80 %** ;
- exclut la couche console (`com.gym.console`), `Main` et `ApplicationContext` : ce sont des classes
  d'interface et d'assemblage, la mesure porte sur la **logique métier**.

Couverture mesurée sur la logique métier lors de la vérification : **96,8 % des lignes** (1101/1137),
**85 % des branches**.

---

## H. Installation et exécution

### H.1 Installer Java 21

1. Télécharger un JDK 21 (par exemple Eclipse Temurin 21 sur adoptium.net) ou le laisser installer par IntelliJ
   (*File → Project Structure → SDK → Download JDK → version 21*).
2. Vérifier dans un terminal : `java -version` doit afficher `21`.

### H.2 Ouvrir le projet dans IntelliJ IDEA

1. Décompresser `GymManagementSystem_POO_Java.zip`.
2. IntelliJ → **File → Open…** → sélectionner le dossier `GymManagementSystem` (celui qui contient `pom.xml`).
3. Choisir **Open as Project** ; IntelliJ reconnaît automatiquement le projet Maven.
4. *File → Project Structure → Project* : SDK = **21**, Language level = **21**.

### H.3 Importer les dépendances Maven

IntelliJ télécharge automatiquement les dépendances (connexion Internet nécessaire la première fois).
Sinon : fenêtre **Maven** (à droite) → bouton **Reload All Maven Projects**.
En ligne de commande : `mvn dependency:resolve`.

### H.4 Initialiser SQLite

Rien à installer : au premier lancement, `gym.db` est créé dans le dossier du projet, les tables sont
créées (`schema.sql`) et les données de démonstration insérées (`data.sql`).
Pour **réinitialiser** la base, supprimer le fichier `gym.db` puis relancer l'application.

Données de démonstration : 6 membres (dont David, **suspendu**, et Felix, **abonnement expiré**),
6 cours (dont *Boxing Basics*, **complet**), 8 réservations et 3 notifications.

### H.5 Lancer Main.java

- Ouvrir `src/main/java/com/gym/Main.java` → flèche verte à côté de `main` → **Run 'Main.main()'**.
- Ou en ligne de commande : `mvn clean package` puis `java -jar target/gym-management-system.jar`.

### H.6 Exécuter les tests

- IntelliJ : clic droit sur `src/test/java` → **Run 'All Tests'**.
- Ligne de commande : `mvn clean test`.

### H.7 Générer le rapport de couverture

- `mvn clean test` puis ouvrir `target/site/jacoco/index.html` dans un navigateur.
- `mvn clean verify` vérifie aussi le seuil de 80 %.
- IntelliJ : clic droit sur `src/test/java` → **More Run/Debug → Run 'All Tests' with Coverage**.

### H.8 Scénario de démonstration conseillé (5 minutes)

1. Menu **7 → 7** : démonstration des 6 patterns.
2. Menu **5 → 2** : grille des 6 prix.
3. Menu **1 → 1** : inscrire un membre Premium avec plan nutritionnel → 3 notifications simulées.
4. Menu **4 → 1** : réserver le cours 6 (complet) → erreur ; réserver le cours 4 → confirmé + détail du prix.
5. Menu **4 → 1** avec le membre 4 (suspendu) → erreur d'abonnement.
6. Menu **3 → 3** : modifier l'horaire du cours 1 → les membres concernés sont notifiés.
7. Menu **6 → 1** : historique des notifications.

---

## I. Préparation à la soutenance orale

### I.1 Présentation courte du projet (≈ 1 minute)

« Notre projet est un système de gestion de salle de sport en Java 21, en console. Il gère les membres,
les abonnements, les cours, les réservations, une tarification dynamique et des notifications. Les données
sont stockées dans une base SQLite via JDBC. L'architecture est en couches : console, façade, services,
repositories, base de données. Nous avons appliqué les cinq principes SOLID et six design patterns :
Factory Method pour créer les abonnements, Decorator pour les avantages Premium, Strategy pour les prix,
State pour le cycle de vie des réservations, Observer pour les notifications et Facade pour simplifier les
workflows. Le projet contient 166 tests JUnit 5 et Mockito, et JaCoCo mesure environ 97 % de couverture
des lignes de la logique métier. »

### I.2 Architecture en une phrase

« La console parle à la façade, la façade coordonne les services, les services appliquent les règles et
utilisent des interfaces de repositories, et seules les classes `Sqlite…Repository` contiennent du SQL. »

### I.3 POO en une phrase par concept

- Encapsulation : `Course.changeCapacity()` protège la cohérence des places.
- Héritage : `StudentMembership extends AbstractMembership`.
- Polymorphisme : `strategy.calculate()` et `state.confirm()` changent selon l'objet réel.
- Abstraction / interfaces : les services utilisent `MemberRepository`, pas SQLite.
- Composition : le décorateur contient un `Membership` ; la réservation contient son état.
- Injection de dépendances : tout est passé par les constructeurs dans `ApplicationContext`.

### I.4 Les cinq principes SOLID (à mémoriser)

| Lettre | Mot-clé | Exemple à citer |
|---|---|---|
| S | une seule raison de changer | `MemberValidator` / `MemberService` / `SqliteMemberRepository` / `MemberMenu` |
| O | étendre sans modifier | nouveau décorateur, nouvel observateur, `pricing.properties` |
| L | remplacer sans casser | tout `Membership` (décoré ou non) fonctionne partout |
| I | petites interfaces | `EventPublisher` vs `ObserverRegistry`, `MembershipChecker` |
| D | dépendre d'abstractions | services → interfaces de repositories, créées dans `ApplicationContext` |

### I.5 Les six patterns (à mémoriser)

| Pattern | Catégorie | Problème résolu | Classe clé |
|---|---|---|---|
| Factory Method | Création | créer le bon abonnement | `MembershipFactory` |
| Strategy | Comportement | formule de prix interchangeable | `PricingStrategy` |
| Observer | Comportement | prévenir plusieurs canaux | `NotificationCenter` |
| State | Comportement | transitions de réservation | `ReservationState` |
| Decorator | Structure | ajouter des avantages | `MembershipDecorator` |
| Facade | Structure | simplifier les workflows | `GymFacade` |

### I.6 Base de données et tests en une phrase

- « SQLite est un fichier, JDBC exécute des `PreparedStatement`, et une transaction garantit que le statut
  d'une réservation et la capacité du cours changent ensemble. »
- « Les tests unitaires isolent les services avec Mockito ; les tests d'intégration utilisent une vraie base
  SQLite temporaire ; JaCoCo mesure la couverture. »

### I.7 Classes importantes et responsabilités

| Classe | Responsabilité |
|---|---|
| `Main` | lance l'application |
| `ApplicationContext` | crée et relie tous les objets (injection de dépendances) |
| `GymFacade` | workflows simplifiés (inscription, réservation, annulation, prix) |
| `MemberService` | règles des membres (email unique, suppression) |
| `MembershipService` | création d'abonnements, validité (`checkCanBook`) |
| `CourseService` | cours, planning, conflits de coach, notification de changement d'horaire |
| `ReservationService` | création, confirmation, annulation des réservations |
| `PricingService` | choix de la stratégie et de la période |
| `NotificationCenter` | sujet de l'Observer |
| `Reservation` + `*State` | cycle de vie des réservations |
| `SqlExecutor` | JDBC, `PreparedStatement`, transactions |
| `DatabaseInitializer` | création de la base au premier lancement |
| `MenuRunner` / `ConsoleIO` | boucle des menus, saisies sécurisées |

### I.8 Questions possibles du professeur (avec réponses)

1. **Pourquoi une application console ?**
   C'est une exigence du sujet ; cela permet de se concentrer sur la POO, l'architecture et les patterns
   plutôt que sur l'interface graphique.

2. **Quelle est la différence entre une classe abstraite et une interface ?**
   Une interface est un contrat (méthodes à implémenter, éventuellement des méthodes `default`) ; une classe
   peut en implémenter plusieurs. Une classe abstraite peut avoir des attributs et du code commun, mais on ne
   peut hériter que d'une seule. Exemple : `Membership` (interface) et `AbstractMembership` (classe abstraite).

3. **Où se trouve l'encapsulation dans votre projet ?**
   Les attributs sont `private`. Par exemple, `availablePlaces` de `Course` ne peut changer que par
   `changeCapacity()`, qui empêche d'avoir moins de places que de réservations confirmées.

4. **Donnez un exemple de polymorphisme.**
   `PricingService` appelle `strategy.calculate(period)` sans savoir si c'est la stratégie étudiante ou premium :
   le résultat dépend de l'objet réel.

5. **Pourquoi Factory Method et pas simplement `new` ?**
   Pour que le service ne dépende pas des classes concrètes ; le Premium nécessite en plus d'assembler des
   décorateurs. Ajouter un type d'abonnement = ajouter une fabrique.

6. **Quelle est la différence entre Strategy et State ?**
   Les deux utilisent le polymorphisme. Strategy : le client **choisit** l'algorithme (prix selon l'abonnement).
   State : l'objet **change lui-même** d'état et son comportement change (une réservation confirmée refuse d'être reconfirmée).

7. **Pourquoi Decorator plutôt que l'héritage pour les avantages Premium ?**
   Avec l'héritage, il faudrait une sous-classe par combinaison (spa, spa+coaching, spa+coaching+nutrition…).
   Avec Decorator, on empile les avantages à l'exécution sans modifier `PremiumMembership`.

8. **Comment fonctionne l'Observer dans votre projet ?**
   Les services publient un `GymEvent` sur `NotificationCenter` ; celui-ci appelle `update()` sur les observateurs
   Email, SMS et Interne, qui affichent un message simulé et l'enregistrent dans la table `notifications`.

9. **Que se passe-t-il si une opération échoue : une notification est-elle envoyée ?**
   Non. `publish()` est appelé seulement après la réussite de l'opération ; une exception l'empêche. C'est
   vérifié par le test `noNotificationAfterFailedOperations`.

10. **À quoi sert la façade ? N'est-ce pas une classe dieu ?**
    Elle simplifie les workflows qui enchaînent plusieurs services. Ce n'est pas une classe dieu : elle ne contient
    aucune règle métier, seulement la coordination, et les opérations CRUD simples restent dans les services.

11. **Comment évitez-vous la sur-réservation d'un cours ?**
    Par trois protections : vérification des places à la création, requête SQL conditionnelle
    (`available_places - 1 >= 0`) lors de la confirmation dans une transaction, et contrainte CHECK en base.

12. **Qu'est-ce qu'une transaction et où l'utilisez-vous ?**
    Un ensemble de requêtes exécutées « tout ou rien ». On l'utilise pour confirmer / annuler une réservation
    (statut + capacité) et pour souscrire un abonnement.

13. **Pourquoi `PreparedStatement` ?**
    Pour éviter les injections SQL, gérer correctement les types et séparer la requête des valeurs.

14. **Comment empêchez-vous deux membres d'avoir le même email ?**
    Le service vérifie avec `findByEmail` (insensible à la casse, email normalisé en minuscules) et la base a une
    contrainte `UNIQUE` sur `email` comme seconde protection.

15. **Pourquoi des interfaces pour les repositories ?**
    Pour respecter DIP : les services ne dépendent pas de SQLite, on peut changer de base, et on peut tester avec Mockito.

16. **Qu'est-ce qu'un mock ?**
    Un faux objet créé par Mockito qui simule une dépendance : on définit ses réponses (`when…thenReturn`) et on
    vérifie les appels (`verify`). Il permet de tester une classe isolément.

17. **Différence entre test unitaire et test d'intégration ?**
    Le test unitaire teste une classe seule avec des mocks ; le test d'intégration teste plusieurs couches ensemble
    avec une vraie base SQLite temporaire.

18. **Que mesure JaCoCo et pourquoi excluez-vous la console ?**
    Le pourcentage de code exécuté par les tests. La console est exclue car c'est de l'affichage et de la saisie ;
    l'objectif de 80 % porte sur la logique métier (mesurée à environ 97 % des lignes).

19. **Comment la date du jour est-elle gérée dans les tests ?**
    Les services reçoivent un `java.time.Clock`. En production c'est l'horloge système ; dans les tests une horloge
    fixe, ce qui rend les tests reproductibles (abonnement expiré, cours passé…).

20. **Comment ajouteriez-vous un nouveau type d'abonnement « Senior » ?**
    Ajouter la valeur `SENIOR` dans l'enum, une classe `SeniorMembership`, une `SeniorMembershipFactory`, une
    `SeniorPricingStrategy`, le tarif dans `pricing.properties`, et les enregistrer dans `ApplicationContext`.
    Les services, la façade et les menus ne changent pas (OCP).

21. **Comment ajouteriez-vous des notifications push ?**
    Créer `PushNotificationObserver implements NotificationObserver` et l'abonner au `NotificationCenter`.
    Aucun service n'est modifié.

22. **Pourquoi une réservation PENDING ne prend-elle pas de place ?**
    Seule la confirmation réserve réellement une place (`ConfirmedState.occupiesPlace()` = `true`). La
    confirmation est donc vérifiée de façon atomique, ce qui évite qu'un cours soit rempli par des réservations
    jamais confirmées.

23. **Pourquoi SQLite et pas MySQL ?**
    Aucun serveur à installer : le projet fonctionne directement après ouverture dans IntelliJ. Grâce aux
    interfaces de repositories, passer à MySQL ne toucherait que la couche d'accès aux données.

24. **Pourquoi les clés étrangères sont-elles activées explicitement ?**
    SQLite les désactive par défaut ; `DatabaseConnection` les active à chaque connexion pour garantir l'intégrité référentielle.

25. **Que se passe-t-il quand on supprime un membre ?**
    Le service refuse s'il a des réservations actives. Sinon, ses abonnements et réservations sont supprimés
    (`ON DELETE CASCADE`) et son historique de notifications est conservé (`ON DELETE SET NULL`).
