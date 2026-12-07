# Examen Systèmes Distribués Agentiques — Banque CQRS / Event Sourcing

POC d'une application web permettant aux clients d'une banque de gérer leurs **bénéficiaires** et leurs **virements**, avec un **assistant conversationnel** relié aux services métier par le protocole **MCP**.

ENSET Mohammedia — Master SDIA — Pr. Mohamed YOUSSFI — Badr Eddine TOUBANI

![Architecture](docs/architecture.png)

## Démo vidéo

[![Démo : cliquer pour la vidéo complète](docs/demo/demo-preview.gif)](docs/demo/demo.mp4)

Aperçu accéléré ×2,5. **[▶ Vidéo complète en MP4 (1 min 15)](docs/demo/demo.mp4)**, enregistrée dans Chrome sur la stack locale (PostgreSQL, Axon Server, Keycloak) :

| Temps | Scène |
|---|---|
| 0:00 | Connexion OIDC + PKCE sur Keycloak (`admin1`) |
| 0:03 | Tableau de bord alimenté par les projections (partie Query) |
| 0:06 | Bénéficiaires : RIB à clé fausse refusé, puis `CreateBeneficiaryCommand` accepté |
| 0:18 | Historique du bénéficiaire relu dans l'Event Store |
| 0:21 | Virements : 50 DH refusé (montant ≤ 100 DH), 2 500 DH créé `PENDING` puis exécuté (`PENDING → EXECUTED`) |
| 0:33 | Événements du virement : `TransferCreatedEvent`, `TransferExecutedEvent` |
| 0:36 | Assistant IA : réponse construite à partir des outils MCP de transfer-service |
| 0:54 | Axon Server : beneficiary-service et transfer-service connectés |
| 1:00 | Eureka : services enregistrés |
| 1:06 | Connexion `user1` (rôle USER) : plus de boutons Exécuter / Rejeter |

## Stack

| Couche | Technologies |
|---|---|
| Micro-services | Java 21, Spring Boot 3.5, Spring Cloud 2025.0 |
| CQRS / Event Sourcing | Axon Framework 4.12 + Axon Server (Event Store, Command / Query / Event Bus) |
| Assistant IA | Spring AI 1.1 (ChatClient, mémoire), MCP (serveurs SSE dans les services métier, client dans chatbot-service), OpenAI gpt-4o-mini ou Ollama |
| Services techniques | Spring Cloud Gateway (réactive), Eureka, Spring Cloud Config (config-repo natif) |
| Données | PostgreSQL 16 (une base par service), H2 pour le développement |
| Front | Angular 22, keycloak-js (PKCE) |
| Sécurité | Keycloak 26 (OAuth2 / OIDC), JWT, rôles USER / ADMIN |
| DevOps | Docker, Docker Compose, GitHub Actions (build, tests, images GHCR, déploiement SSH) |

## Modules

| Module | Port | Rôle |
|---|---|---|
| `common-api` | — | Contrat partagé : commandes, événements, requêtes, DTO, enums, convertisseur JWT |
| `discovery-service` | 8761 | Eureka Server |
| `config-service` | 9999 | Spring Cloud Config, dossier `config-repo/` |
| `gateway-service` | 8080 | Spring Cloud Gateway, routes `lb://`, CORS |
| `beneficiary-service` | 8081 | Bénéficiaires : agrégat event-sourcé, validation du RIB, projection, outils MCP |
| `transfer-service` | 8082 | Virements : montant > 100 DH, solde, transitions d'état, projection, outils MCP |
| `chatbot-service` | 8083 | Assistant Spring AI, client MCP |
| `front-end` | 4200 | Interface Angular |

## Règles métier

**Bénéficiaire** : id, nom, prénom, RIB, type (PHYSIQUE / MORALE). Le RIB est validé dans l'agrégat par une méthode privée `isRibValid` qui simule le service REST de validation (24 chiffres, multiple de 97).

**Virement** : id, bénéficiaire, RIB débité, montant, description, date, type (NORMAL / INSTANTANE), état.
- montant strictement supérieur à 100 DH ;
- solde vérifié par une méthode privée `hasSufficientBalance` (solde simulé de 50 000 DH) ;
- transitions : `PENDING → EXECUTED | REJECTED | CANCELED`, les trois autres états sont finaux ;
- un virement INSTANTANE est exécuté dès sa création.

![États d'un virement](docs/transfer-states.png)

## Lancer en local

```bash
# infrastructure
docker run -d --name axonserver -p 8024:8024 -p 8124:8124 -e AXONIQ_AXONSERVER_STANDALONE=true -e AXONIQ_AXONSERVER_DEVMODE_ENABLED=true axoniq/axonserver
docker compose up -d postgres keycloak

# backend (depuis la racine, pour que config-service trouve config-repo/)
mvn clean package
java -jar discovery-service/target/discovery-service-1.0.0.jar
java -jar config-service/target/config-service-1.0.0.jar
java -jar beneficiary-service/target/beneficiary-service-1.0.0.jar
java -jar transfer-service/target/transfer-service-1.0.0.jar
java -jar gateway-service/target/gateway-service-1.0.0.jar
java -jar chatbot-service/target/chatbot-service-1.0.0.jar   # clé OpenAI dans .env

# front
cd front-end && npm ci && npm start   # http://localhost:4200
```

Comptes Keycloak : `user1 / 1234` (USER), `admin1 / 1234` (ADMIN, USER).

## Tout lancer avec Docker

```bash
cp .env.example .env          # renseigner OPENAI_API_KEY
mvn -DskipTests package
(cd front-end && npm ci && npm run build)
docker compose up -d --build
```

## API (via la gateway)

| Méthode | URL | Rôle |
|---|---|---|
| GET | `/api/beneficiaries/queries?keyword=` | connecté |
| POST / PUT / DELETE | `/api/beneficiaries/commands[/{id}]` | ADMIN |
| GET | `/api/beneficiaries/commands/{id}/events` | connecté (Event Store) |
| GET | `/api/transfers/queries?status=` | connecté |
| POST | `/api/transfers/commands` | USER |
| PUT | `/api/transfers/commands/{id}/execute` · `/reject` | ADMIN |
| PUT | `/api/transfers/commands/{id}/cancel` | USER |
| GET | `/api/transfers/commands/{id}/events` | connecté (Event Store) |
| POST | `/api/chat` · GET `/api/chat/tools` | connecté |

## Tests

```bash
mvn test   # 27 tests : AggregateTestFixture (règles métier et transitions) + matrice des états
```

![Diagramme de classes](docs/classes.png)
