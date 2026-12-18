# ProxiBanqueSI

Application REST **Spring Boot** de gestion bancaire simplifiée (clients, comptes et virements compte à compte).

## Expérience / Méthode de travail

J'ai commencé en début de séance par choisir la fonctionnalité que je souhaitais implémenter : **les virements (transactions) entre comptes bancaires**.

1. **Conception UML et architecture** : j'ai d'abord réalisé un diagramme UML afin d'avoir une vision globale de ma stratégie d'implémentation, en partant sur une architecture en couches (qui correspond à ma zone de confort). Il se trouve à la racine du projet si vous souhaitez le regarder.
2. **Squelette et pseudo-code** : j'ai ensuite créé le projet ainsi que la majorité des fichiers nécessaires (initialement vides), puis j'ai listé dans chacun les méthodes attendues et la logique envisagée sous forme de pseudo-code.
3. **Revue et implémentation** : j'ai vérifié la cohérence de mon architecture auprès d'un agent IA, apporté quelques ajustements, puis implémenté le projet. J'ai rédigé une grande partie des méthodes moi-même, en m'appuyant sur un agent codeur lorsque je bloquais ou pour la syntaxe. Étant assez lent pour écrire du code, l'utilisation de l'IA m'a permis de gagner du temps et de terminer le projet dans les délais impartis.
4. **Tests et documentation** : j'ai enfin généré la suite de tests, je l'ai exécutée pour valider le bon fonctionnement, puis j'ai généré ce `README.md`.

### Périmètre fonctionnel
Le projet prend en charge :
- le **CRUD complet** sur les clients (`Customer`) ;
- le **CRUD complet** sur les comptes (`Account`) ;
- la gestion des **virements compte à compte** (`TransferService` et `TransferResult`).

> **Note de transparence**  
> Ce fichier `README.md` ainsi que la suite de tests (`src/test/`) ont été générés par un agent de code.  
> L'architecture logicielle et le code métier (`src/main/`) ont été pensés et créés par l'auteur du projet.

---

## Prérequis pour exécuter le projet

Pour compiler et lancer l'application sur votre poste, vous avez besoin de :

- **Java JDK 25** (`<java.version>25</java.version>` dans `pom.xml`)
- **Apache Maven 3.9+** (ou le Maven intégré d'IntelliJ IDEA)
- **Aucune base de données externe** : le projet utilise **H2** en mémoire.

---

## Dépendances Maven nécessaires (`pom.xml`)

Le projet s'appuie sur `spring-boot-starter-parent` (**4.1.1**) et les dépendances suivantes :

### Exécution et compilation
- `org.springframework.boot:spring-boot-starter-webmvc` : exposition des contrôleurs REST et gestion globale des exceptions (`@RestControllerAdvice`).
- `org.springframework.boot:spring-boot-starter-data-jpa` : persistance JPA / Hibernate et dépôts `JpaRepository`.
- `org.springframework.boot:spring-boot-starter-validation` : validation des entrées (`@Valid`, `@NotBlank`, `@NotNull`, `@PositiveOrZero`).
- `com.h2database:h2` (`runtime`) : base de données relationnelle en mémoire.
- `org.mapstruct:mapstruct` (`1.6.3`) : génération à la compilation des mappers entre entités et DTOs.
- `org.projectlombok:lombok` (`provided`) : génération des constructeurs, getters/setters (`@Data`, `@NoArgsConstructor`, `@RequiredArgsConstructor`).

### Processeurs d'annotations (`maven-compiler-plugin` `3.13.0`, option `-parameters`)
- `org.projectlombok:lombok`
- `org.projectlombok:lombok-mapstruct-binding` (`0.2.0`)
- `org.mapstruct:mapstruct-processor` (`1.6.3`)

### Tests (`scope = test`)
- `org.springframework.boot:spring-boot-starter-data-jpa-test`
- `org.springframework.boot:spring-boot-starter-validation-test`
- `org.springframework.boot:spring-boot-starter-webmvc-test`

---

## Architecture du projet

Le code source (`src/main/java/org/example/`) est structuré en couches :

- `domain` : entités métier `Customer` (composition `1 -> 0..*` avec `Account`), `Account` (`canWithdraw`, `debit`, `credit`, découvert autorisé par défaut `1000.00` en `BigDecimal`) et `TransferResult`.
- `repository` : `CustomerRepository`, `AccountRepository`, `TransferResultRepository`.
- `dto` & `mapper` : DTOs immuables (`record`) et mappers MapStruct (`CustomerMapper`, `AccountMapper`, `TransferResultMapper`).
- `service` : `CustomerService`, `AccountService` et `TransferService` (`@Transactional` pour le virement compte à compte).
- `controller` : `CustomerController` (`/customers`), `AccountController` (`/accounts`), `TransferController` (`/transfers`) et `ControllerExceptionHandler` (`404`, `400`, `422`).
- `exception` : exceptions métier dédiées (`CustomerNotFoundException`, `AccountNotFoundException`, `InvalidTransferAmountException`, `SameAccountTransferException`, `InsufficientFundsException`, `DuplicateAccountNumberException`).

---

## Lancer l'application

### Depuis IntelliJ IDEA
Ouvrir `src/main/java/org/example/Main.java` et exécuter la méthode `main`.

### En ligne de commande (depuis le dossier `ProxiBanqueSI`)
Si `mvn` est dans votre `PATH` :
```powershell
mvn spring-boot:run
```

Si `mvn` n'est pas reconnu dans PowerShell, utilisez le Maven intégré d'IntelliJ IDEA :
```powershell
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" spring-boot:run
```

L'API démarre par défaut sur `http://localhost:8080`.

---

## Lancer les tests

### Depuis IntelliJ IDEA
- Clic droit sur `src/test/java` → **Run 'All Tests'**
- Ou via l'onglet **Maven** (à droite) : `ProxiBanqueSI` → `Lifecycle` → `test`.

### En ligne de commande (depuis le dossier `ProxiBanqueSI`)
Si `mvn` est dans votre `PATH` :
```powershell
mvn test
```

Sinon, avec le Maven intégré d'IntelliJ IDEA :
```powershell
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" test
```

*(Les tests dans `src/test/java/org/example/` couvrent le chargement du contexte Spring Boot, le service de virement avec H2 via `@DataJpaTest`, et les contrôleurs REST via `@WebMvcTest`.)*

---

## Tester l'API avec `curl`

Une fois l'application démarrée sur `http://localhost:8080`, les commandes ci-dessous permettent de tester l'ensemble des fonctionnalités (CRUD `Customer`, CRUD `Account`, virements et gestion d'erreurs).

> **Note Windows PowerShell** : dans PowerShell, `curl` est un alias de `Invoke-WebRequest`. Utilisez `curl.exe` (ou exécutez ces commandes dans Git Bash / Linux / macOS).

### 1. CRUD Client (`/customers`)

Créer un client :
```bash
curl -i -X POST http://localhost:8080/customers \
  -H "Content-Type: application/json" \
  -d '{"lastName":"Dupont","firstName":"Jean"}'
```

Lister tous les clients :
```bash
curl -i http://localhost:8080/customers
```

Consulter un client par son `id` :
```bash
curl -i http://localhost:8080/customers/1
```

Modifier un client (`PATCH`) :
```bash
curl -i -X PATCH http://localhost:8080/customers/1 \
  -H "Content-Type: application/json" \
  -d '{"lastName":"Durand"}'
```

### 2. CRUD Compte (`/accounts`)

Créer deux comptes rattachés au client `1` (le découvert `overdraftLimit` vaut `1000.00` par défaut) :
```bash
curl -i -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" \
  -d '{"accountNumber":"FR001","balance":500.00,"customerId":1}'

curl -i -X POST http://localhost:8080/accounts \
  -H "Content-Type: application/json" \
  -d '{"accountNumber":"FR002","balance":200.00,"customerId":1}'
```

Lister tous les comptes / consulter un compte :
```bash
curl -i http://localhost:8080/accounts
curl -i http://localhost:8080/accounts/1
```

Modifier le découvert autorisé d'un compte (`PATCH`) :
```bash
curl -i -X PATCH http://localhost:8080/accounts/1 \
  -H "Content-Type: application/json" \
  -d '{"overdraftLimit":1000.00}'
```

### 3. Virement compte à compte (`/transfers`)

Effectuer un virement nominal de `150.00` de `FR001` vers `FR002` :
```bash
curl -i -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountNumber":"FR001","targetAccountNumber":"FR002","amount":150.00}'
```

Consulter l'historique des virements persistés (`TransferResult`) :
```bash
curl -i http://localhost:8080/transfers
```

### 4. Cas d'erreurs gérés (`@RestControllerAdvice`)

Solde + découvert insuffisant (`422 Unprocessable Content`) :
```bash
curl -i -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountNumber":"FR001","targetAccountNumber":"FR002","amount":5000.00}'
```

Montant invalide (`<= 0`) ou même compte source/cible (`400 Bad Request`) :
```bash
curl -i -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountNumber":"FR001","targetAccountNumber":"FR002","amount":-10}'

curl -i -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountNumber":"FR001","targetAccountNumber":"FR001","amount":50}'
```

Ressource inexistante (`404 Not Found`) :
```bash
curl -i http://localhost:8080/customers/999

curl -i -X POST http://localhost:8080/transfers \
  -H "Content-Type: application/json" \
  -d '{"sourceAccountNumber":"INCONNU","targetAccountNumber":"FR002","amount":50}'
```

### 5. Suppression (`DELETE`)

Supprimer un compte puis le client :
```bash
curl -i -X DELETE http://localhost:8080/accounts/2
curl -i -X DELETE http://localhost:8080/customers/1
```

