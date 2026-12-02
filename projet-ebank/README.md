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
