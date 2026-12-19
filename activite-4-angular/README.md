# Activité 4 — Angular et Spring Boot

**Réalisé par : Adam Sakhri**

## Objectif

Développer une application web de gestion des produits en séparant le frontend Angular du backend Spring Boot.

## Architecture

| Partie | Dossier | Technologies |
|---|---|---|
| Frontend | `mundia-app/` | Angular, TypeScript, Bootstrap, Bootstrap Icons, RxJS |
| Backend | `products-service/` | Java 21, Spring Boot, Spring Data JPA, Maven, Lombok, H2 |

Le frontend communique avec l'API REST du backend avec HttpClient et les Observables. Le serveur autorise les requêtes cross-origin pour la démonstration locale.

## Fonctionnalités

- Navigation entre Home et Products.
- Récupération et affichage de la liste des produits depuis le backend.
- Suppression d'un produit par une requête HTTP DELETE.
- Actualisation du tableau après suppression.
- Initialisation automatique de trois produits dans la base H2 en mémoire.

## Exécution du projet

### 1. Backend

Prérequis : JDK 21, connexion pour télécharger les dépendances Maven.

Depuis ce dossier :

```bash
cd products-service
./mvnw spring-boot:run
```

API REST : http://localhost:8083/products

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/products` | Liste des produits |
| GET | `/products/{id}` | Détails d'un produit |
| DELETE | `/products/{id}` | Suppression d'un produit |

### 2. Frontend

Dans un deuxième terminal, depuis le dossier de l'activité :

```bash
cd mundia-app
npm ci
npm start
```

Interface : http://localhost:4200/prods

Les deux serveurs doivent fonctionner simultanément. La base H2 en mémoire est réinitialisée à chaque redémarrage du backend.

## Résultat final

Capture de l'application après connexion au backend :

![Résultat final — affichage des produits](resultat.png)

| ID | Name | Price | Selected |
|---|---|---:|---|
| 1 | Computer | 5400 | Non |
| 2 | Printer | 1299 | Non |
| 3 | Smart Phone | 12000 | Non |

## Références

- [Cours du professeur Mohamed Youssfi — Bases de Angular 19](https://www.youtube.com/watch?v=7cy5MMkoMTo)
- [Backend de référence](https://github.com/mohamedYoussfi/products-service)
- [Frontend de référence](https://github.com/mohamedYoussfi/angular-front-products)

Le projet a été adapté aux versions d'Angular et de Spring Boot installées sur la machine de développement.
