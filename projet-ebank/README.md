# Projet Ebank — Partie 1 : Architecture microservices

## Description

Ce projet de TP met en place une application bancaire distribuée avec Spring Boot et Spring Cloud, en suivant la [partie 1 du cours](https://www.youtube.com/watch?v=cdFz3VemT1Q). Il permet de consulter les clients et leurs comptes bancaires, de découvrir les services dynamiquement et de gérer l'indisponibilité du service client.

## Architecture

```mermaid
flowchart TD
    U[Client REST / Swagger / Postman] --> G[Gateway : 9999]
    G --> C[Customer Service : 8056]
    G --> B[Ebank Service : 8057]
    B -->|OpenFeign + Resilience4J| C
    C --> H1[(H2 Customer)]
    B --> H2[(H2 Ebank)]
    C -. Enregistrement .-> E[Eureka : 8761]
    B -. Enregistrement .-> E
    G -. Découverte .-> E
```

## Technologies

Java 21, Maven, Spring Boot, Spring Cloud, Spring Data JPA, H2, Lombok, Netflix Eureka, Spring Cloud Gateway, OpenFeign, Resilience4J et SpringDoc OpenAPI (Swagger UI).

## Structure et démarrage

| Module | Rôle | Port |
| --- | --- | ---: |
| `discovery-service` | Annuaire Eureka | 8761 |
| `customer-service` | Gestion des clients | 8056 |
| `ebank-service` | Gestion des comptes bancaires | 8057 |
| `gateway-service` | Point d'entrée des API | 9999 |

Démarrer les quatre applications dans IntelliJ, en commençant par Discovery Service, puis Customer Service, Ebank Service et Gateway Service. Les laisser fonctionner simultanément. Java 21 est requis.

## Endpoints de test

| Méthode | URL | Description |
| --- | --- | --- |
| GET | `http://localhost:8056/customers` | Liste des clients |
| GET | `http://localhost:8056/customers/1` | Client par ID |
| GET | `http://localhost:8057/accounts` | Liste des comptes |
| GET | `http://localhost:8057/accounts/{id}` | Compte et informations du client |
| GET | `http://localhost:9999/customer-service/customers` | Clients via Gateway |
| GET | `http://localhost:9999/ebank-service/accounts` | Comptes via Gateway |

Remplacer `{id}` par un identifiant obtenu dans la liste des comptes. Les identifiants peuvent changer au redémarrage. Les routes Gateway ci-dessus supposent le routage dynamique avec les noms de services en minuscules.

Interfaces : [Eureka](http://localhost:8761), [Swagger Customer](http://localhost:8056/swagger-ui.html), [Swagger Ebank](http://localhost:8057/swagger-ui.html).

## Tests et résultats

- **Eureka :** enregistrement des microservices dans le serveur de découverte.
- **Swagger UI :** consultation et test des endpoints REST.
- **OpenFeign :** la consultation d’un compte par son identifiant retourne les informations du client associé.
- **Resilience4J :** lorsque Customer Service est arrêté, le service bancaire reste accessible et le fallback retourne `Not Available` pour le nom et l’adresse e-mail du client.
- **Gateway :** accès aux services via le port 9999.
- **Postman :** les requêtes GET du tableau peuvent être utilisées pour vérifier le statut HTTP `200 OK`. Les résultats de ces tests ne sont pas encore confirmés.

## Conclusion

Cette première partie du projet met en pratique une architecture microservices avec Spring Cloud, la découverte dynamique des services, le routage, la communication interservices et la tolérance aux pannes.

---

# Projet Ebank — Partie 2 : Agent IA et MCP

## Description

Cette deuxième partie, basée sur la [partie 2 du cours](https://www.youtube.com/watch?v=JHvxSZTWSsY), ajoute un chatbot à l'application bancaire. L'utilisateur pose une question en langage naturel et l'agent IA interroge les microservices avec le protocole MCP (Model Context Protocol).

## Architecture

```mermaid
flowchart LR
    U[Navigateur / Swagger] --> BOT[Ebank Bot : 8058]
    TG[Telegram] --> BOT
    DC[Discord] --> BOT
    BOT -->|API compatible OpenAI| LLM[LLM : Groq]
    BOT -->|MCP Streamable HTTP| C[Customer Service : 8056]
    BOT -->|MCP Streamable HTTP| B[Ebank Service : 8057]
    BOT -. Enregistrement .-> E[Eureka : 8761]
```

## Technologies ajoutées

Spring AI 1.1.2 (client OpenAI, serveur MCP, client MCP), Groq (`openai/gpt-oss-120b`), Telegram Bots 6.9.7.1 et Spring Boot Starter Discord 5.0.4.

## Fonctionnement

- **Serveurs MCP :** les méthodes de `CustomerService` et `EbankService` sont exposées avec `@McpTool`, sur le endpoint `/mcp` de chaque service.
- **Client MCP :** au démarrage, `ebank-bot` se connecte aux deux serveurs et découvre leurs outils.
- **Agent :** `EbankAIAgent` contient la mémoire de conversation, les outils et le prompt système qui limite les réponses aux clients et aux comptes.
- **Canaux :** le même agent sert au contrôleur REST et aux clients Discord et Telegram.

| Service | Outils MCP exposés |
| --- | --- |
| `customer-service` | `getAllCustomers`, `findCustomerById`, `saveCustomer` |
| `ebank-service` | `getAllBankAccounts`, `getBankAccountById`, `save` |

## Configuration

Les clés ne sont pas publiées dans le dépôt. Dans `ebank-bot/src/main/resources`, copier `secrets.properties.example` sous le nom `secrets.properties`, puis remplir :

```properties
OPENAI_API_KEY=
DISCORD_TOKEN=
TELEGRAM_TOKEN=
TELEGRAM_BOT_USERNAME=
```

`OPENAI_API_KEY` contient la clé Groq. Pour activer Telegram et Discord, décommenter dans `application.properties` :

```properties
spring.profiles.active=discord,telegram
```

Pour utiliser un seul des deux, garder uniquement son nom, par exemple `spring.profiles.active=telegram`.

## Démarrage

Démarrer dans cet ordre : Discovery Service, Customer Service, Ebank Service, Gateway Service, puis Ebank Bot. Le bot démarre en dernier, car il se connecte aux serveurs MCP.

## Tester le chatbot

| URL | Description |
| --- | --- |
| `http://localhost:8058/chat?query=Bonjour` | Test du LLM |
| `http://localhost:8058/chat?query=Je veux la liste des clients` | Appel du serveur MCP de Customer Service |
| `http://localhost:8058/chat?query=Je veux les comptes du client 1` | Appel du serveur MCP d'Ebank Service |
| `http://localhost:9999/ebank-bot/chat?query=Je veux la liste des clients` | Chatbot via Gateway |

## Avancement

| Fonctionnalité | État |
| --- | --- |
| Agent IA, mémoire et prompt système | Réalisé |
| Serveurs MCP et client MCP | Réalisé et testé |
| Client REST | Réalisé et testé |
| Client Discord | Code réalisé, test à faire |
| Client Telegram | Réalisé et testé |

## Résultats

### Client REST

Question posée : « Je veux la liste des clients ». L'agent récupère les données de Customer Service via MCP :

![Liste des clients retournée par le chatbot](docs/images/chat-liste-clients.png)

### Client Telegram

Le bot Telegram utilise le même agent. Il répond aux questions sur les clients (Customer Service) et sur les comptes (Ebank Service) :

| « Liste des clients » | « Les comptes du client 1 » |
| --- | --- |
| <img src="docs/images/telegram-liste-clients.png" alt="Liste des clients dans Telegram" width="320"> | <img src="docs/images/telegram-comptes-client.png" alt="Comptes du client 1 dans Telegram" width="320"> |

---

# Projet Ebank — Partie 3 : Front-end Angular

## Description

Cette troisième partie, basée sur la [partie 3 du cours](https://www.youtube.com/watch?v=wDheR7_2jkQ), ajoute une interface web Angular. Elle communique avec les microservices en passant par la Gateway.

## Technologies

Angular 22, Bootstrap 5.3, Bootstrap Icons et ngx-markdown.

## Fonctionnement

- **Navigation :** le menu Bootstrap utilise `routerLink` et la page choisie s'affiche dans `<router-outlet>`.
- **Liste des comptes :** le composant `Accounts` appelle `http://localhost:9999/ebank-service/accounts` avec `HttpClient` et affiche la réponse avec le pipe `async`.
- **État de la requête :** `AccountListState` contient les comptes ou un message d'erreur. Les opérateurs RxJS `map` et `catchError` créent cet état, et la page affiche le tableau ou l'erreur.
- **Chargement :** un intercepteur HTTP active `LoadingService` avant chaque requête et le désactive à la fin, ce qui affiche un spinner.
- **Chatbot :** la page `/bot` envoie la question à l'agent IA via la Gateway et met la réponse en forme avec `ngx-markdown`.
- **Streaming :** `ebank-bot` expose `/chat/stream`, qui retourne un `Flux<String>`. Angular lit les morceaux reçus avec `observe: 'events'` et `reportProgress`.
- **CORS :** la Gateway autorise les requêtes venant de `http://localhost:4200`.

## Démarrage

Démarrer Discovery Service, Customer Service, Ebank Service, Gateway Service et Ebank Bot, puis :

```bash
cd angular-front
npm install
ng serve
```

L'application est disponible sur `http://localhost:4200`.

## Résultats

Projet Angular créé :

![Page de démarrage Angular](docs/images/angular-demarrage.png)

Liste des comptes récupérée via la Gateway :

![Liste des comptes dans Angular](docs/images/angular-liste-comptes.png)

Formulaire du chatbot :

![Formulaire du chatbot dans Angular](docs/images/angular-formulaire-bot.png)

Réponse du chatbot, obtenue via MCP et affichée en tableau :

![Réponse du chatbot dans Angular](docs/images/angular-chatbot.png)
