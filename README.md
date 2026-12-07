# ZOUHARI-DYAE-ERRAHMANE-EXAMEN-SD-ENSET


POC d'une application bancaire web permettant à un client de gérer ses **bénéficiaires** et ses
**virements**, basée sur une architecture de **micro-services** mettant en œuvre **CQRS** et
**Event Sourcing**, avec un **assistant conversationnel** connecté aux services métier via le
protocole **MCP** (Model Context Protocol).

---

## Sommaire

- [Architecture](#architecture)
- [Modules Maven](#modules-maven)
- [Fonctionnalités](#fonctionnalités)
- [Démarrage rapide](#démarrage-rapide)
- [API REST](#api-rest)
- [Tests](#tests)
- [Captures d'écran](#captures-décran)
- [DevOps](#devops)
- [Sécurité](#sécurité)
- [Rapport](#rapport)

---

## Architecture

```mermaid
flowchart LR
    WEB[React] --> GW[gateway-service :8080]
    GW --> BEN[beneficiary-service :8081]
    GW --> TRF[transfer-service :8082]
    GW --> BOT[chatbot-service :8083]
    BEN <--> AXON[(Axon Server :8124)]
    TRF <--> AXON
    BOT -->|MCP / SSE| BEN
    BOT -->|MCP / SSE| TRF
    BEN --> DB1[(beneficiary_view)]
    TRF --> DB2[(transfer_view)]
    EUR[discovery-service :8761] -.-> GW
    CFG[config-service :8888] -.-> BEN
```

## Modules Maven

| Module | Port | Rôle |
|---|---|---|
| `common` | — | DTO, énumérations, exceptions, validateur RIB |
| `discovery-service` | 8761 | Serveur Eureka |
| `config-service` | 8888 | Serveur de configuration centralisée |
| `gateway-service` | 8080 | API Gateway réactive + CORS |
| `beneficiary-service` | 8081 | Gestion des bénéficiaires (CQRS/ES + serveur MCP) |
| `transfer-service` | 8082 | Gestion des virements (CQRS/ES + serveur MCP) |
| `chatbot-service` | 8083 | Assistant conversationnel (client MCP) |
| `frontend` | 5173 / 3000 | Interface React |

## Fonctionnalités

### Bénéficiaires
- création, mise à jour, suppression et recherche ;
- validation du RIB : 24 chiffres, clé modulo 97, appel bancaire simulé (méthode privée) ;
- unicité du RIB vérifiée via une requête CQRS (`RibExistsQuery`) ;
- historique des événements (Event Store) exposé par `GET /api/beneficiaries/{id}/history`.

### Virements
- création avec vérification du montant (`> 100 DH`) et du solde source (API simulée) ;
- machine à états : `PENDING → EXECUTED | REJECTED | CANCELED`, états terminaux ;
- motif de rejet obligatoire ;
- filtres par état et par bénéficiaire, statistiques, historique des événements.

### Assistant conversationnel
- serveurs MCP exposant 4 outils de lecture par service métier ;
- agent qui détecte l'intention, sélectionne l'outil MCP, l'exécute puis synthétise la réponse ;
- aucun accès direct du chatbot aux bases de données.

## Démarrage rapide

### Prérequis
Java 17, Maven 3.9+, Node.js 20+, Docker (optionnel).

### 1. Compiler et tester

```bash
mvn clean test
```

### 2. Lancer les services (développement, sans Axon Server)

```bash
# Terminal 1 - découverte
mvn -pl discovery-service spring-boot:run

# Terminal 2 - configuration
mvn -pl config-service spring-boot:run

# Terminal 3 - bénéficiaires (Event Store JPA)
set AXON_SERVER_ENABLED=false
mvn -pl beneficiary-service spring-boot:run

# Terminal 4 - virements
set AXON_SERVER_ENABLED=false
mvn -pl transfer-service spring-boot:run

# Terminal 5 - passerelle
mvn -pl gateway-service spring-boot:run

# Terminal 6 - assistant
mvn -pl chatbot-service spring-boot:run

# Terminal 7 - frontend
cd frontend && npm install && npm run dev
```

### 3. Lancer l'infrastructure complète (Docker)

```bash
docker compose up -d --build
```

| URL | Service |
|---|---|
| http://localhost:3000 | Frontend (Nginx) |
| http://localhost:5173 | Frontend dev (Vite) |
| http://localhost:8080 | API Gateway |
| http://localhost:8761 | Eureka |
| http://localhost:8024 | Console Axon Server |
| http://localhost:8081/swagger-ui.html | Swagger bénéficiaires |
| http://localhost:8082/swagger-ui.html | Swagger virements |
| http://localhost:8083/swagger-ui.html | Swagger assistant |

## API REST

### Bénéficiaires

| Méthode | URI | Description |
|---|---|---|
| POST | `/api/beneficiaries` | créer un bénéficiaire |
| PUT | `/api/beneficiaries/{id}` | mettre à jour |
| DELETE | `/api/beneficiaries/{id}` | supprimer |
| GET | `/api/beneficiaries?q=...` | lister / rechercher |
| GET | `/api/beneficiaries/{id}` | consulter |
| GET | `/api/beneficiaries/{id}/history` | flux d'événements |
| GET | `/api/beneficiaries/rib/{rib}` | retrouver par RIB |

### Virements

| Méthode | URI | Description |
|---|---|---|
| POST | `/api/transfers` | créer un virement |
| POST | `/api/transfers/{id}/execute` | exécuter |
| POST | `/api/transfers/{id}/reject?motif=...` | rejeter |
| POST | `/api/transfers/{id}/cancel` | annuler |
| GET | `/api/transfers?status=&beneficiaryId=` | lister / filtrer |
| GET | `/api/transfers/{id}/history` | flux d'événements |
| GET | `/api/transfers/statistics` | statistiques par état |

### Assistant

| Méthode | URI | Description |
|---|---|---|
| POST | `/api/chat` | dialogue avec l'agent (`{message, conversationId}`) |

### Exemple de virement

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "beneficiaryId": "<uuid>",
    "sourceRib": "011780000012345678901296",
    "montant": 250.00,
    "description": "Loyer",
    "date": "2026-12-07",
    "type": "NORMAL"
  }'
```

## Tests

```bash
mvn clean test
```

| Module | Tests | Échecs |
|---|---|---|
| `beneficiary-service` | 16 | 0 |
| `transfer-service` | 19 | 0 |
| `chatbot-service` | 10 | 0 |
| **Total** | **46** | **0** |

Les tests couvrent les validateurs, les agrégats (Axon `AggregateTestFixture`) et les API REST
(Spring Boot Test + H2 + Event Store JPA).

## Captures d'écran

| Interface | Capture |
|---|---|
| Bénéficiaires | ![Bénéficiaires](docs/screenshots/ui-beneficiaries.png) |
| Virements | ![Virements](docs/screenshots/ui-transfers.png) |
| Assistant MCP | ![Assistant](docs/screenshots/ui-chatbot.png) |
| Validation RIB | ![Validation](docs/screenshots/ui-validation-rib.png) |
| Event Sourcing | ![Historique](docs/screenshots/ui-event-history.png) |
| Eureka | ![Eureka](docs/screenshots/eureka-dashboard.png) |
| Tests | ![Tests](docs/screenshots/tests-beneficiary-summary.png) |

## DevOps

- **Dockerfile** multi-stage générique (`--build-arg MODULE=...`) ;
- **docker-compose.yml** : Axon Server, PostgreSQL, services techniques, services métier, frontend ;
- **GitHub Actions** : build + tests + artefacts + images Docker (Buildx) ;
- **Jenkins** : pipeline déclaratif avec publication JUnit et déploiement Compose ;
- **Kubernetes** : déploiements, services, Ingress TLS, HPA, ConfigMap/Secret.

## Sécurité

Deux profils sont disponibles :

- **défaut** : passerelle permissive pour le POC et les tests locaux ;
- **secure** : validation JWT (Keycloak), contrôle d'accès par scopes
  (`beneficiaries:read/write`, `transfers:read/write`, `chat:use`), mTLS entre services, secrets
  gérés par Vault, rate limiting, validation des entrées et audit via l'Event Store.

```bash
# Démarrer Keycloak avec le realm d'ENSET Banking
docker compose --profile secure up -d keycloak

# Activer le profil sécurisé sur la passerelle
SPRING_PROFILES_ACTIVE=secure java -jar gateway-service/target/gateway-service-1.0.0.jar
```



## Auteur

**ZOUHARI Dyae Errahmane** — Examen final Systèmes Distribués Agentiques — ENSET 2025/2026.

