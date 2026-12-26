# Architecture hexagonale — Gestion de dossiers de crédit

> **Mini-projet pédagogique Java / Spring Boot** — Architecture **Ports & Adapters**, découplage du métier, persistance JPA et tests automatisés.

Ce dépôt illustre une architecture hexagonale sur un cas métier simple : **clôturer un dossier de crédit bancaire**. Le projet a été construit progressivement, du modèle métier jusqu'au test d'intégration traversant l'API REST et la base H2.

**Technologies :** Java 17 · Spring Boot · Gradle · Spring MVC / MockMvc · Spring Data JPA · H2 · JUnit 5 · Mockito.

---

## 1. Objectif du projet

Un dossier de crédit est créé dans l'état `EN_COURS`. Un conseiller peut demander sa clôture ; un dossier déjà `CLOTURE` ne peut pas être clôturé une seconde fois.

**Cas d'utilisation implémenté :**

```http
POST /api/dossiers/1/cloture
```

Lorsqu'un dossier `1` existe et est `EN_COURS`, le contrôleur renvoie **`204 No Content`** et le statut stocké en base devient **`CLOTURE`**.

**Important :** le projet présente un cas d'utilisation de **clôture**, pas une API CRUD complète. Le dossier doit déjà exister en base. Dans le test d'intégration, il est inséré explicitement avant la requête. La traduction des exceptions en réponses HTTP dédiées (`404`, `409`, etc.) n'a pas encore été mise en place.

## 2. Principe fondamental

L'architecture hexagonale (ou **Ports & Adapters**) vise à rendre le **cœur métier indépendant des technologies externes** : REST, Spring, JPA, H2, etc.

> **Les détails techniques dépendent du cœur applicatif ; le cœur ne dépend pas des détails techniques.**

| Élément | Rôle | Exemple dans le projet |
|---|---|---|
| **Domaine** | Définit l'état et les règles métier | `DossierCredit`, `StatutDossier` |
| **Port entrant (IN)** | Décrit ce que l'application offre | `CloturerDossierCreditUseCase` |
| **Service applicatif** | Orchestre un cas d'utilisation | `CloturerDossierCreditService` |
| **Port sortant (OUT)** | Décrit un besoin envers l'extérieur | `DossierCreditRepository` |
| **Adaptateur entrant** | Traduit une interaction externe en appel applicatif | `DossierCreditController` |
| **Adaptateur sortant** | Réalise un port à l'aide d'une technologie | `DossierCreditJpaAdapter` |
| **Configuration** | Assemble les composants techniques et applicatifs | `ApplicationConfiguration` |

Un port est **généralement une interface Java** dans cette implémentation pédagogique. Une interface n'est pas obligatoire pour *tous* les cas d'utilisation d'une architecture hexagonale, mais elle rend les frontières explicites.

### Vue des dépendances du code

```mermaid
flowchart TB
    subgraph EXTERNE[Infrastructure]
        REST["DossierCreditController\nAdaptateur entrant REST"]
        JPA["DossierCreditJpaAdapter\nAdaptateur sortant JPA"]
        DATA["SpringDataDossierCreditRepository\nSpring Data JPA"]
        MAPPER["DossierCreditJpaMapper"]
    end
    subgraph COEUR[Coeur applicatif]
        PIN["CloturerDossierCreditUseCase\nPort IN"]
        SERVICE["CloturerDossierCreditService"]
        POUT["DossierCreditRepository\nPort OUT"]
        DOMAIN["DossierCredit\nDomaine"]
    end
    REST -->|utilise| PIN
    SERVICE -->|implémente| PIN
    SERVICE -->|utilise| POUT
    SERVICE -->|utilise| DOMAIN
    JPA -->|implémente| POUT
    JPA --> DATA
    JPA --> MAPPER
    MAPPER --> DOMAIN
```

**Attention :** ce schéma illustre les **dépendances Java** (`utilise`, `implements`), pas l'ordre des appels. L'adaptateur JPA *implémente* le port défini dans l'application : l'interface ne dépend donc pas de JPA.

### Parcours de la clôture (à l'exécution)

```mermaid
sequenceDiagram
    actor Client as Client HTTP
    participant C as Controller REST
    participant U as Port IN / Service
    participant P as Port OUT / Adaptateur JPA
    participant DB as H2
    Client->>C: POST /api/dossiers/1/cloture
    C->>U: cloturer(1L)
    U->>P: findById(1L)
    P->>DB: SELECT dossier
    DB-->>P: id=1, statut=EN_COURS
    P-->>U: DossierCredit (domaine)
    Note over U: dossier.cloturer() applique la règle métier
    U->>P: save(dossier)
    P->>DB: UPDATE statut=CLOTURE
    DB-->>P: Entité sauvegardée
    P-->>U: DossierCredit
    U-->>C: fin sans erreur
    C-->>Client: HTTP 204 No Content
```

## 3. Organisation du code

```text
src/
├── main/java/com/architecturehexagonale/
│   ├── domain/
│   │   ├── DossierCredit.java
│   │   └── StatutDossier.java
│   ├── application/
│   │   ├── port/
│   │   │   ├── in/CloturerDossierCreditUseCase.java
│   │   │   └── out/DossierCreditRepository.java
│   │   └── service/CloturerDossierCreditService.java
│   └── infrastructure/
│       ├── config/ApplicationConfiguration.java
│       └── adapter/
│           ├── in/rest/DossierCreditController.java
│           └── out/persistance/
│               ├── DossierCreditJpaEntity.java
│               ├── DossierCreditJpaMapper.java
│               ├── SpringDataDossierCreditRepository.java
│               └── DossierCreditJpaAdapter.java
└── test/
    ├── java/com/architecturehexagonale/
    │   ├── domain/DossierCreditTest.java
    │   ├── application/service/CloturerDossierCreditServiceTests.java
    │   └── infrastructure/adapter/
    │       ├── in/rest/
    │       │   ├── DossierCreditControllerTest.java
    │       │   └── DossierCreditIntegrationTest.java
    │       └── out/persistance/
    │           ├── DossierCreditJpaMapperTest.java
    │           └── DossierCreditJpaAdapterTest.java
    └── resources/application-test.properties
```

Le package **`persistance`** correspond au nom utilisé dans ce projet. Le nom anglais `persistence` est également courant ; si tu le renommes, mets à jour tous les packages et imports ensemble.

## 4. Responsabilités des composants

### Domaine : `DossierCredit`

- Contient `id` et `statut` (`EN_COURS` ou `CLOTURE`).
- Vérifie que l'identifiant est strictement positif.
- Expose `cloturer()` : refuse une deuxième clôture en lançant `IllegalStateException`.
- Expose `reconstituer(id, statut)` : restaure l'état enregistré, sans exécuter artificiellement une opération métier.
- **Aucune annotation Spring ou JPA.**

```java
DossierCredit nouveau = new DossierCredit(1L); // EN_COURS
nouveau.cloturer();                            // CLOTURE

DossierCredit existant = DossierCredit.reconstituer(
    2L, StatutDossier.CLOTURE
);
```

La méthode de fabrique statique `reconstituer(...)` est utile parce que `new DossierCredit(id)` initialise toujours le dossier à `EN_COURS`. La reconstitution doit préserver `CLOTURE` lorsqu'il est déjà enregistré.

### Port entrant : `CloturerDossierCreditUseCase`

```java
public interface CloturerDossierCreditUseCase {
    void cloturer(Long id);
}
```

Le port IN représente **une capacité offerte par l'application**. Le contrôleur dépend de ce contrat, pas du service concret.

### Service applicatif : `CloturerDossierCreditService`

Il **implémente le port entrant** et reçoit le **port sortant** dans son constructeur.

```java
DossierCredit dossier = repository.findById(id)
    .orElseThrow(() -> new NoSuchElementException("Dossier non trouvé"));

dossier.cloturer();
repository.save(dossier);
```

Il décide **dans quel ordre effectuer les opérations**, mais la règle « ne pas clôturer deux fois » reste dans `DossierCredit`.

### Port sortant : `DossierCreditRepository`

```java
public interface DossierCreditRepository {
    Optional<DossierCredit> findById(Long id);
    DossierCredit save(DossierCredit dossier);
}
```

Le port OUT décrit **ce dont l'application a besoin**. Il ne fait référence ni à `JpaRepository`, ni à `@Entity`, ni à H2.

### Adaptateur entrant REST

`DossierCreditController` expose `POST /api/dossiers/{id}/cloture`, appelle le port entrant et renvoie `ResponseEntity.noContent().build()` en cas de réussite. Il ne doit gérer ni SQL ni les règles de clôture.

### Adaptateur sortant JPA et mapper

- **`DossierCreditJpaEntity`** : objet de persistance annoté `@Entity`, avec `@Id` et `@Enumerated(EnumType.STRING)`.
- **`SpringDataDossierCreditRepository`** : interface `JpaRepository<DossierCreditJpaEntity, Long>` ; Spring Data fournit les opérations de base.
- **`DossierCreditJpaMapper`** : transforme `DossierCreditJpaEntity ↔ DossierCredit`.
- **`DossierCreditJpaAdapter`** : implémente `DossierCreditRepository`, appelle Spring Data et le mapper.

```java
@Override
public Optional<DossierCredit> findById(Long id) {
    return springRepository.findById(id).map(mapper::toDomain);
}

@Override
public DossierCredit save(DossierCredit dossier) {
    DossierCreditJpaEntity saved = springRepository.save(mapper.toEntity(dossier));
    return mapper.toDomain(saved);
}
```

**Choix d'identifiant :** dans cet exercice, l'`id` est fourni à la création du dossier et n'utilise pas `@GeneratedValue`. Une génération par la base serait possible, mais demanderait d'adapter le modèle de création.

### Assemblage Spring : `ApplicationConfiguration`

La configuration se situe dans **`infrastructure.config`**, car `@Configuration` et `@Bean` sont des détails du framework :

```java
@Configuration
public class ApplicationConfiguration {

    @Bean
    CloturerDossierCreditUseCase cloturerUseCase(DossierCreditRepository repository) {
        return new CloturerDossierCreditService(repository);
    }

    @Bean
    DossierCreditJpaMapper jpaMapper() {
        return new DossierCreditJpaMapper();
    }

    @Bean
    DossierCreditRepository jpaAdapter(
            SpringDataDossierCreditRepository springRepository,
            DossierCreditJpaMapper mapper) {
        return new DossierCreditJpaAdapter(springRepository, mapper);
    }
}
```

La classe `@SpringBootApplication` doit se trouver dans le package racine `com.architecturehexagonale` (ou un parent adapté) pour détecter ces composants. La configuration ci-dessus suppose qu'un bean Spring Data JPA est bien créé pour `SpringDataDossierCreditRepository`.

---

## 5. Stratégie de tests

Chaque test vérifie **une responsabilité de la couche ciblée**. On ne duplique pas les règles métier dans les tests des adaptateurs.

| Niveau | Classe de test | Outils | Ce qui est vérifié |
|---|---|---|---|
| **Domaine** | `DossierCreditTest` | JUnit 5 | État initial, identifiant invalide, clôture, double clôture, reconstitution |
| **Application** | `CloturerDossierCreditServiceTests` | JUnit 5 + Mockito | Orchestration, dossier absent, clôture impossible, absence de sauvegarde lors d'un échec |
| **REST isolé** | `DossierCreditControllerTest` | `@WebMvcTest` + `@MockitoBean` + MockMvc | HTTP 204 et appel du port entrant |
| **Mapper** | `DossierCreditJpaMapperTest` | JUnit 5 | Conversions dans les deux sens, états `EN_COURS` et `CLOTURE` |
| **Adaptateur JPA isolé** | `DossierCreditJpaAdapterTest` | JUnit 5 + Mockito | `findById`, résultat absent, `save`, conversion, données transmises à Spring Data |
| **Intégration serveur complète** | `DossierCreditIntegrationTest` | `@SpringBootTest` + MockMvc + H2 | Requête REST → application → domaine → JPA → base |

### Où placer les tests ?

Ils vivent dans **`src/test/java`**, idéalement avec les mêmes packages que les classes testées. La configuration des tests vit dans **`src/test/resources`**. Les noms peuvent se terminer par `Test` ou `Tests` selon les conventions de découverte configurées.

### Exemple A — Test unitaire du domaine

```java
@Test
void devraitRefuserUneDeuxiemeCloture() {
    DossierCredit dossier = new DossierCredit(1L);
    dossier.cloturer();

    assertThrows(IllegalStateException.class, dossier::cloturer);
    assertEquals(StatutDossier.CLOTURE, dossier.getStatut());
}
```

Pas de contexte Spring : la règle métier est testée seule.

### Exemple B — Test du service avec Mockito

```java
@ExtendWith(MockitoExtension.class)
class CloturerDossierCreditServiceTests {
    @Mock DossierCreditRepository repository;
    @InjectMocks CloturerDossierCreditService service;

    @Test
    void devraitCloturerEtSauvegarder() {
        DossierCredit dossier = new DossierCredit(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(dossier));

        service.cloturer(1L);

        assertEquals(StatutDossier.CLOTURE, dossier.getStatut());
        verify(repository).save(dossier);
    }
}
```

Le repository est mocké parce qu'on teste **l'orchestration**, pas la base de données. Les scénarios d'échec vérifient également `verify(repository, never()).save(any(DossierCredit.class))`.

### Exemple C — Test isolé du contrôleur REST

```java
@WebMvcTest(DossierCreditController.class)
class DossierCreditControllerTest {
    @Autowired MockMvc mockMvc;
    @MockitoBean CloturerDossierCreditUseCase useCase;

    @Test
    void devraitRetourner204() throws Exception {
        mockMvc.perform(post("/api/dossiers/1/cloture"))
               .andExpect(status().isNoContent());

        verify(useCase).cloturer(1L);
    }
}
```

Le service est remplacé par un mock. Ce test n'exige **ni JPA ni H2**.

### Exemple D — Test d'intégration du parcours complet

```java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DossierCreditIntegrationTest {
    @Autowired MockMvc mockMvc;
    @Autowired SpringDataDossierCreditRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.save(new DossierCreditJpaEntity(1L, StatutDossier.EN_COURS));
    }

    @Test
    void devraitCloturerUnDossierDeBoutEnBout() throws Exception {
        mockMvc.perform(post("/api/dossiers/1/cloture"))
               .andExpect(status().isNoContent());

        DossierCreditJpaEntity dossier = repository.findById(1L).orElseThrow();
        assertEquals(StatutDossier.CLOTURE, dossier.getStatutDossier());
    }
}
```

Ce dernier test nécessite que le constructeur à deux paramètres de `DossierCreditJpaEntity` soit accessible depuis le package du test (par exemple `public`). **Aucun mock** : le test fait travailler les vrais composants. Il est « de bout en bout » **côté serveur**, avec MockMvc, mais sans serveur HTTP réseau réel ni navigateur.

### Configuration H2 des tests

Fichier : `src/test/resources/application-test.properties`

```properties
spring.datasource.url=jdbc:h2:mem:hexagonale
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=create-drop
```

Le profil `test` est activé dans le test d'intégration par `@ActiveProfiles("test")`. La dépendance H2 doit être présente dans Gradle (généralement en `runtimeOnly`).

---

## 6. Exécuter les tests avec Gradle

Se placer à la **racine du projet**, où se trouve `build.gradle` ou `build.gradle.kts`.

| Action | Linux / macOS | Windows (PowerShell) |
|---|---|---|
| Tous les tests | `./gradlew test` | `.\gradlew.bat test` |
| Nettoyage puis tests | `./gradlew clean test` | `.\gradlew.bat clean test` |
| Affichage détaillé | `./gradlew test --info` | `.\gradlew.bat test --info` |

Exécuter uniquement le test d'intégration :

```bash
./gradlew test --tests "*DossierCreditIntegrationTest"
```

Sous Windows, remplacer `./gradlew` par `.\gradlew.bat`.

**Rapport HTML :** `build/reports/tests/test/index.html`.

À la fin du parcours pédagogique, la tâche Gradle a retourné **`BUILD SUCCESSFUL`**. Les messages de fermeture d'HikariCP et de l'EntityManager JPA sont normaux ; un avertissement HotSpot relatif au partage de classes n'indique pas en lui-même un échec.

## 7. Comment ajouter un nouveau cas d'utilisation ?

Exemple futur : **réouvrir un dossier** ou **consulter son état**.

1. Définir la **règle métier** dans `domain`, si nécessaire, avec son test JUnit.
2. Définir un **port entrant** représentant le cas d'utilisation.
3. Implémenter le **service applicatif**, en dépendant uniquement de ports sortants.
4. Ajouter ou réutiliser un **port sortant** si une ressource externe est nécessaire.
5. Ajouter un **adaptateur entrant** (REST, message, CLI...) et un **adaptateur sortant** (JPA, API externe...) selon le besoin.
6. Assembler les beans Spring dans `infrastructure.config` et tester les couches séparément puis ensemble.

### Règles à retenir

- Le **domaine décide** si une opération métier est autorisée.
- Le **service applicatif orchestre** le cas d'utilisation.
- Le **port IN** décrit ce que l'application expose.
- Le **port OUT** décrit ce dont elle dépend à l'extérieur.
- Les **adaptateurs** traduisent entre l'application et les technologies.
- Les **dépendances de code pointent vers le cœur**, même lorsque les appels vont vers la base.
- Un test unitaire **ne nécessite pas** de démarrer Spring ; un test d'intégration vérifie le câblage et les échanges réels.

---

**Conclusion :** ce projet montre comment faire évoluer une fonctionnalité métier indépendamment de ses points d'entrée et de sortie techniques. L'architecture hexagonale n'est pas une structure de dossiers magique : sa valeur vient de **la séparation des responsabilités et de la maîtrise des dépendances**.
