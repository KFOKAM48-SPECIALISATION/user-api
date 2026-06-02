# Documentation complète — User API
### API REST de gestion des utilisateurs avec authentification JWT

> **Niveau :** Débutant → Intermédiaire  
> **Stack :** Spring Boot 4 · Spring Security 7 · JWT · Spring Data JPA · Swagger/OpenAPI  
> **Auteur :** Généré à partir du projet réel

---

## Table des matières

1. [Introduction](#1-introduction)
2. [Initialisation du projet](#2-initialisation-du-projet)
3. [Architecture du projet](#3-architecture-du-projet)
4. [Implémentation pas à pas](#4-implémentation-pas-à-pas)
5. [Authentification JWT](#5-authentification-jwt)
6. [Tests avec Postman](#6-tests-avec-postman)
7. [Documentation Swagger](#7-documentation-swagger)
8. [Gestion des erreurs](#8-gestion-des-erreurs)
9. [README — Lancer le projet](#9-readme--lancer-le-projet)
10. [User Stories](#10-user-stories)
11. [Planification sur 1 semaine](#11-planification-sur-1-semaine)

---

# 1. Introduction

## Présentation du projet

**User API** est une API REST complète permettant de gérer des utilisateurs avec un système d'authentification sécurisé basé sur JWT (JSON Web Token).

Une API REST (Representational State Transfer) est un service web qui permet à des applications de communiquer entre elles via le protocole HTTP. Dans ce projet, l'API expose des **endpoints** (points d'entrée) que des clients — comme Postman, une application mobile, ou un front-end React/Angular — peuvent appeler pour effectuer des opérations sur les utilisateurs.

## Objectifs du projet

| Objectif | Description |
|---|---|
| Créer un utilisateur | Inscription avec nom, email et mot de passe sécurisé |
| Consulter les utilisateurs | Récupérer la liste de tous les utilisateurs |
| Modifier un utilisateur | Mettre à jour le nom et l'email |
| Supprimer un utilisateur | Suppression définitive d'un utilisateur |
| Authentification | Login avec email + mot de passe, retour d'un token JWT |
| Sécurisation | Endpoints protégés nécessitant un token valide |

## Technologies utilisées

| Technologie | Rôle | Version |
|---|---|---|
| **Java** | Langage de programmation | 25 |
| **Spring Boot** | Framework principal — démarre l'application | 4.0.6 |
| **Spring Security** | Sécurité — authentification et autorisation | 7.x |
| **Spring Data JPA** | Accès base de données via ORM | Inclus Spring Boot |
| **Hibernate** | Implémentation JPA — gestion des requêtes SQL | 7.x |
| **H2** | Base de données en mémoire (développement) | Inclus |
| **PostgreSQL** | Base de données relationnelle (production) | Inclus |
| **JJWT** | Génération et validation des tokens JWT | 0.12.6 |
| **Lombok** | Réduction du code boilerplate (getters, constructeurs…) | Inclus |
| **SpringDoc OpenAPI** | Documentation Swagger interactive | 3.0.2 |
| **Maven** | Gestionnaire de dépendances et build | 3.x |

## Prérequis

Avant de commencer, assurez-vous d'avoir installé :

- **Java Development Kit (JDK) 21+** — [Télécharger ici](https://adoptium.net/)
- **Maven 3.8+** — [Télécharger ici](https://maven.apache.org/)
- **Postman** (pour tester l'API) — [Télécharger ici](https://www.postman.com/)
- **Git** — [Télécharger ici](https://git-scm.com/)
- **IntelliJ IDEA** ou **VS Code** (recommandé)

Vérifier l'installation :
```bash
java -version    # doit afficher Java 21 ou supérieur
mvn -version     # doit afficher Maven 3.x
```

---

# 2. Initialisation du projet

## Générer le projet avec Spring Initializr

**Spring Initializr** est un outil officiel qui génère automatiquement la structure d'un projet Spring Boot avec les dépendances choisies. C'est le point de départ de tout projet Spring Boot.

**Accès :** [https://start.spring.io](https://start.spring.io)

### Paramètres à sélectionner

| Champ | Valeur |
|---|---|
| **Project** | Maven |
| **Language** | Java |
| **Spring Boot** | 4.0.6 (ou la version stable la plus récente) |
| **Group** | `com.example` |
| **Artifact** | `user-api` |
| **Packaging** | Jar |
| **Java** | 21 (ou supérieur) |

### Dépendances à ajouter

Cliquer sur **"Add Dependencies"** et ajouter :

| Dépendance | Pourquoi ? |
|---|---|
| **Spring Web** | Créer les endpoints REST (GET, POST, PUT, DELETE) |
| **Spring Security** | Sécuriser l'API |
| **Spring Data JPA** | Communiquer avec la base de données simplement |
| **H2 Database** | Base de données en mémoire pour les tests |
| **PostgreSQL Driver** | Base de données pour la production |
| **Validation** | Valider les données envoyées par les clients |
| **Lombok** | Éviter de réécrire les getters/setters/constructeurs |

Cliquer sur **"Generate"**, décompresser le fichier ZIP obtenu, et ouvrir le dossier dans votre IDE.

## Dépendances supplémentaires à ajouter manuellement

Spring Initializr ne propose pas encore JWT et SpringDoc. Ajouter ces dépendances dans `pom.xml` :

```xml
<!-- JWT (JJWT) -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>

<!-- Swagger / OpenAPI -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.2</version>
</dependency>
```

> **Pourquoi 3 artefacts pour JWT ?**
> - `jjwt-api` : les interfaces publiques (ce qu'on utilise dans le code)
> - `jjwt-impl` : l'implémentation (runtime seulement, pas besoin au compile)
> - `jjwt-jackson` : la sérialisation JSON des tokens (runtime)

## Structure du projet généré

```
user-api/
├── pom.xml                          ← Configuration Maven et dépendances
├── mvnw / mvnw.cmd                  ← Maven Wrapper (lancer sans installer Maven)
└── src/
    ├── main/
    │   ├── java/com/example/user_api/
    │   │   └── UserApiApplication.java   ← Point d'entrée de l'application
    │   └── resources/
    │       └── application.yaml          ← Configuration (BDD, JWT, serveur...)
    └── test/
        └── java/com/example/user_api/
            └── UserApiApplicationTests.java
```

## Configuration de application.yaml

Ce fichier centralise toute la configuration de l'application. C'est ici qu'on définit la base de données, le serveur, et les paramètres JWT.

```yaml
spring:
  application:
    name: user-api

  # Base de données H2 en mémoire (développement)
  datasource:
    url: jdbc:h2:mem:userdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: ""

  # JPA / Hibernate
  jpa:
    hibernate:
      ddl-auto: create-drop   # Crée les tables au démarrage, les supprime à l'arrêt
    show-sql: true             # Affiche les requêtes SQL dans la console
    open-in-view: false

  # Console H2 (accessible sur /h2-console en développement)
  h2:
    console:
      enabled: true
      path: /h2-console

# Configuration JWT
application:
  jwt:
    # Clé secrète encodée en Base64 (min 256 bits = 32 caractères)
    secret: dGhpcy1pcy1hLXN1cGVyLXNlY3JldC1rZXktZm9yLWp3dC10b2tlbi1nZW5lcmF0aW9u
    expiration: 86400000  # 24 heures en millisecondes

# Swagger / OpenAPI
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html

server:
  port: 8080
```

> **Points importants :**
> - `ddl-auto: create-drop` : pratique en développement, **ne jamais utiliser en production** (utilisez `validate` ou `none`)
> - Le secret JWT doit faire au minimum 256 bits (32 octets). En production, le stocker dans une variable d'environnement, jamais en dur dans le code.

---

# 3. Architecture du projet

## Vue d'ensemble des couches

Une bonne architecture sépare les responsabilités. Ce projet suit l'architecture **MVC en couches** :

```
┌─────────────────────────────────────────────────────────────┐
│                        CLIENT                               │
│              (Postman, React, Mobile...)                    │
└───────────────────────────┬─────────────────────────────────┘
                            │ HTTP Request
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   SPRING SECURITY                           │
│         JwtAuthFilter → vérifie le token JWT                │
└───────────────────────────┬─────────────────────────────────┘
                            │ Si authentifié
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                     CONTROLLER                              │
│    Reçoit la requête HTTP, délègue au Service               │
│    AuthController    UserController                         │
└───────────────────────────┬─────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                      SERVICE                                │
│    Contient la logique métier (règles business)             │
│    UserService                                              │
└───────────────────────────┬─────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    REPOSITORY                               │
│    Communique avec la base de données via JPA               │
│    UserRepository                                           │
└───────────────────────────┬─────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                     BASE DE DONNÉES                         │
│              H2 (dev) / PostgreSQL (prod)                   │
│              Table : app_users                              │
└─────────────────────────────────────────────────────────────┘
```

## Rôle de chaque couche

### Controller
- **Rôle :** Porte d'entrée de l'API. Reçoit les requêtes HTTP et renvoie les réponses.
- **Ce qu'il fait :** Lire les données de la requête, appeler le Service, retourner la réponse.
- **Ce qu'il ne fait PAS :** La logique métier (pas de règles business ici).

### Service
- **Rôle :** Cerveau de l'application. Contient toutes les règles métier.
- **Ce qu'il fait :** Vérifier si un email existe déjà, encoder le mot de passe, valider les règles business.
- **Ce qu'il ne fait PAS :** Communiquer directement avec la BDD.

### Repository
- **Rôle :** Passerelle vers la base de données.
- **Ce qu'il fait :** Exécuter les requêtes SQL (via Spring Data JPA — automatiquement généré).
- **Ce qu'il ne fait PAS :** La logique métier.

### Entity
- **Rôle :** Représentation d'une table en base de données sous forme d'objet Java.
- **Ce qu'il fait :** Mapper la table `app_users` en classe Java `User`.

### DTO (Data Transfer Object)
- **Rôle :** Objets de transfert de données entre le client et l'API.
- **Pourquoi ?** Éviter d'exposer l'entité directement (on ne renvoie jamais le mot de passe au client).

### Security
- **Rôle :** Intercepter toutes les requêtes, vérifier les tokens JWT, configurer les autorisations.

## Organisation des packages

```
src/main/java/com/example/user_api/
│
├── UserApiApplication.java          ← @SpringBootApplication (point d'entrée)
│
├── entity/
│   └── User.java                    ← Entité JPA → table app_users
│
├── dto/                             ← Objets de transfert (pas d'entité exposée)
│   ├── RegisterRequest.java         ← Données d'inscription reçues
│   ├── LoginRequest.java            ← Données de connexion reçues
│   ├── UpdateUserRequest.java       ← Données de modification reçues
│   ├── UserResponse.java            ← Données utilisateur envoyées (sans password)
│   ├── AuthResponse.java            ← Réponse login : token + infos user
│   └── ErrorResponse.java          ← Format unifié des erreurs
│
├── repository/
│   └── UserRepository.java          ← Interface JPA pour accès BDD
│
├── service/
│   └── UserService.java             ← Logique métier CRUD
│
├── security/
│   ├── JwtUtil.java                 ← Génération et validation JWT
│   ├── CustomUserDetailsService.java← Chargement utilisateur pour Spring Security
│   ├── JwtAuthFilter.java           ← Filtre exécuté à chaque requête
│   └── SecurityConfig.java          ← Configuration générale de la sécurité
│
├── controller/
│   ├── AuthController.java          ← POST /auth/register et /auth/login
│   └── UserController.java          ← GET/PUT/DELETE /users
│
├── config/
│   └── SwaggerConfig.java           ← Configuration OpenAPI/Swagger
│
└── exception/
    ├── UserNotFoundException.java
    ├── EmailAlreadyExistsException.java
    └── GlobalExceptionHandler.java  ← Gestion centralisée des erreurs
```

---

# 4. Implémentation pas à pas

## a. Création de l'entité User

### Qu'est-ce qu'une entité ?

Une entité est une classe Java qui représente une table en base de données. Chaque instance de la classe correspond à une ligne dans la table.

L'annotation `@Entity` indique à Hibernate (l'ORM) : *"Cette classe correspond à une table en base de données"*.

### Le code

```java
// src/main/java/com/example/user_api/entity/User.java

package com.example.user_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "app_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;
}
```

### Explication annotation par annotation

| Annotation | Signification |
|---|---|
| `@Entity` | Cette classe est une entité JPA → Hibernate crée la table |
| `@Table(name = "app_users")` | Nom de la table en BDD. On évite `users` qui est un mot réservé SQL |
| `@Id` | Ce champ est la clé primaire de la table |
| `@GeneratedValue(IDENTITY)` | L'ID est généré automatiquement par la BDD (auto-increment) |
| `@Column(nullable = false)` | Ce champ ne peut pas être `NULL` en BDD |
| `@Column(unique = true)` | Chaque email est unique — contrainte SQL `UNIQUE` |
| `@Getter / @Setter` | Lombok génère automatiquement les getters et setters |
| `@NoArgsConstructor` | Lombok génère un constructeur sans argument (requis par JPA) |
| `@AllArgsConstructor` | Lombok génère un constructeur avec tous les champs |
| `@Builder` | Lombok génère le pattern Builder : `User.builder().name("Alice").build()` |

> **Pourquoi `app_users` et pas `users` ?**
> Le mot `users` est réservé dans certaines bases de données (PostgreSQL, H2). Pour éviter des erreurs SQL, on utilise `app_users`.

---

## b. Création du Repository

### Qu'est-ce qu'un repository ?

Un repository est une interface qui fournit des méthodes pour interroger la base de données. Grâce à **Spring Data JPA**, il n'est pas nécessaire d'écrire les requêtes SQL à la main : Spring les génère automatiquement à partir du nom des méthodes.

### Le code

```java
// src/main/java/com/example/user_api/repository/UserRepository.java

package com.example.user_api.repository;

import com.example.user_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
```

### Explication

| Élément | Signification |
|---|---|
| `extends JpaRepository<User, Long>` | Hérite de toutes les méthodes CRUD (`save`, `findById`, `findAll`, `deleteById`...). `User` = l'entité, `Long` = le type de l'ID |
| `findByEmail(String email)` | Spring génère `SELECT * FROM app_users WHERE email = ?` automatiquement |
| `existsByEmail(String email)` | Spring génère `SELECT COUNT(*) > 0 FROM app_users WHERE email = ?` automatiquement |
| `Optional<User>` | Retourne soit un `User` soit `empty` si non trouvé — évite les `NullPointerException` |

> **La magie de Spring Data JPA :**
> Les méthodes comme `findByEmail`, `findByName`, `existsByEmail` sont générées automatiquement par Spring à partir du nom de la méthode. Aucune requête SQL à écrire !

---

## c. Création des DTOs

### Qu'est-ce qu'un DTO ?

Un **DTO (Data Transfer Object)** est un objet utilisé pour transporter des données entre le client et l'API. On utilise des DTOs pour deux raisons principales :
1. **Sécurité** : ne jamais renvoyer le mot de passe dans une réponse
2. **Flexibilité** : adapter les données reçues/envoyées indépendamment de l'entité

On utilise des **Java Records** (Java 16+) : des classes immuables parfaites pour les DTOs.

### DTOs de requête (données reçues du client)

```java
// src/main/java/com/example/user_api/dto/RegisterRequest.java
package com.example.user_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Le nom est obligatoire")
        String name,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
        String password
) {}
```

```java
// src/main/java/com/example/user_api/dto/LoginRequest.java
package com.example.user_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String password
) {}
```

```java
// src/main/java/com/example/user_api/dto/UpdateUserRequest.java
package com.example.user_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(

        @NotBlank(message = "Le nom est obligatoire")
        String name,

        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email
) {}
```

### DTOs de réponse (données envoyées au client)

```java
// src/main/java/com/example/user_api/dto/UserResponse.java
package com.example.user_api.dto;

// Pas de champ "password" — on ne l'expose jamais
public record UserResponse(
        Long id,
        String name,
        String email
) {}
```

```java
// src/main/java/com/example/user_api/dto/AuthResponse.java
package com.example.user_api.dto;

public record AuthResponse(
        String token,       // Le token JWT
        String tokenType,   // Toujours "Bearer"
        Long userId,
        String name,
        String email
) {
    // Constructeur raccourci : tokenType est toujours "Bearer"
    public AuthResponse(String token, Long userId, String name, String email) {
        this(token, "Bearer", userId, name, email);
    }
}
```

```java
// src/main/java/com/example/user_api/dto/ErrorResponse.java
package com.example.user_api.dto;

import java.time.Instant;

// Format unifié pour toutes les erreurs de l'API
public record ErrorResponse(
        int status,       // 404, 400, 409...
        String error,     // "Not Found", "Bad Request"...
        String message,   // Message lisible par un humain
        Instant timestamp // Heure de l'erreur
) {
    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, Instant.now());
    }
}
```

### Annotations de validation

| Annotation | Signification |
|---|---|
| `@NotBlank` | Le champ ne peut pas être vide ou contenir que des espaces |
| `@Email` | Le champ doit être un email valide (format `x@x.x`) |
| `@Size(min = 6)` | Le champ doit contenir au moins 6 caractères |

Ces annotations s'activent automatiquement avec `@Valid` dans le Controller.

---

## d. Création du Service

### Qu'est-ce qu'un service ?

Le service contient la **logique métier** de l'application. C'est lui qui décide :
- "Est-ce que cet email est déjà pris ?"
- "Comment encoder le mot de passe ?"
- "Que faire si l'utilisateur n'existe pas ?"

### Le code complet

```java
// src/main/java/com/example/user_api/service/UserService.java

package com.example.user_api.service;

import com.example.user_api.dto.RegisterRequest;
import com.example.user_api.dto.UpdateUserRequest;
import com.example.user_api.dto.UserResponse;
import com.example.user_api.entity.User;
import com.example.user_api.exception.EmailAlreadyExistsException;
import com.example.user_api.exception.UserNotFoundException;
import com.example.user_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)   // Par défaut toutes les méthodes sont en lecture seule
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional   // Écriture → nécessite une transaction en écriture
    public UserResponse register(RegisterRequest request) {
        // 1. Vérifier que l'email n'est pas déjà utilisé
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        // 2. Créer l'utilisateur avec le mot de passe crypté
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password())) // BCrypt ici
                .build();
        // 3. Sauvegarder en BDD et retourner la réponse sans le password
        return toResponse(userRepository.save(user));
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        // 1. Récupérer l'utilisateur ou lever une exception 404
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // 2. Si l'email change, vérifier qu'il n'est pas pris par un autre
        if (!user.getEmail().equals(request.email()) && userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        // 3. Mettre à jour et sauvegarder
        user.setName(request.name());
        user.setEmail(request.email());
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur introuvable avec l'email : " + email));
        return toResponse(user);
    }

    // Méthode privée : convertit une entité User en UserResponse (sans password)
    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
```

### Points clés à retenir

| Concept | Explication |
|---|---|
| `@Service` | Indique à Spring que cette classe est un service (composant métier) |
| `@RequiredArgsConstructor` | Lombok génère un constructeur avec les champs `final` — c'est l'injection de dépendances |
| `@Transactional(readOnly = true)` | Optimisation : pour les lectures, pas besoin de gérer une transaction en écriture |
| `@Transactional` | Pour les méthodes qui modifient la BDD, Spring gère la transaction (commit/rollback) |
| `passwordEncoder.encode(...)` | Crypte le mot de passe avec BCrypt avant de le sauvegarder |
| `toResponse(user)` | Méthode de conversion : entité → DTO (sans exposer le password) |

---

## e. Création des Controllers

### Qu'est-ce qu'un controller ?

Le controller est la couche qui **expose les endpoints HTTP**. Chaque méthode correspond à une URL et une méthode HTTP (GET, POST, PUT, DELETE).

### AuthController — Endpoints publics

```java
// src/main/java/com/example/user_api/controller/AuthController.java

package com.example.user_api.controller;

import com.example.user_api.dto.AuthResponse;
import com.example.user_api.dto.LoginRequest;
import com.example.user_api.dto.RegisterRequest;
import com.example.user_api.dto.UserResponse;
import com.example.user_api.security.CustomUserDetailsService;
import com.example.user_api.security.JwtUtil;
import com.example.user_api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController                          // Controller REST : retourne du JSON automatiquement
@RequestMapping("/auth")                 // Toutes les URL commencent par /auth
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Inscription et connexion des utilisateurs")
@SecurityRequirements                    // Ces endpoints ne nécessitent PAS de token
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @PostMapping("/register")
    @Operation(summary = "Inscrire un nouvel utilisateur")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Utilisateur créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    })
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter et obtenir un token JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token JWT retourné"),
            @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect")
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        // 1. Vérifier email + mot de passe via Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        // 2. Charger l'utilisateur et générer le token JWT
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        String token = jwtUtil.generateToken(userDetails);
        // 3. Récupérer les infos utilisateur et retourner la réponse
        UserResponse user = userService.getUserByEmail(request.email());
        return ResponseEntity.ok(new AuthResponse(token, user.id(), user.name(), user.email()));
    }
}
```

### UserController — Endpoints protégés

```java
// src/main/java/com/example/user_api/controller/UserController.java

package com.example.user_api.controller;

import com.example.user_api.dto.UpdateUserRequest;
import com.example.user_api.dto.UserResponse;
import com.example.user_api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs (requiert JWT)")
@SecurityRequirement(name = "Bearer Authentication")  // Tous ces endpoints nécessitent un token
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Lister tous les utilisateurs")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un utilisateur")
    public ResponseEntity<UserResponse> updateUser(
            @Parameter(description = "ID de l'utilisateur") @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID de l'utilisateur") @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
```

### Annotations importantes des Controllers

| Annotation | Signification |
|---|---|
| `@RestController` | Combine `@Controller` + `@ResponseBody` : retourne du JSON automatiquement |
| `@RequestMapping("/users")` | Préfixe de toutes les URL de ce controller |
| `@GetMapping` | Mappe les requêtes HTTP GET |
| `@PostMapping` | Mappe les requêtes HTTP POST |
| `@PutMapping("/{id}")` | Mappe les requêtes HTTP PUT avec un paramètre `id` |
| `@DeleteMapping("/{id}")` | Mappe les requêtes HTTP DELETE |
| `@PathVariable` | Récupère `{id}` depuis l'URL |
| `@RequestBody` | Désérialise le corps JSON de la requête vers un objet Java |
| `@Valid` | Active la validation Bean Validation sur l'objet reçu |
| `ResponseEntity<T>` | Permet de contrôler le code HTTP de la réponse (200, 201, 204, 404...) |

---

## f. Configuration de Spring Security + JWT

### Pourquoi Spring Security ?

Spring Security est le framework qui protège l'API. Sans lui, n'importe qui pourrait appeler n'importe quel endpoint. Il intercepte chaque requête HTTP et vérifie si l'utilisateur est autorisé.

### Architecture de la sécurité

```
Requête HTTP
     │
     ▼
JwtAuthFilter                    ← Intercepte TOUTES les requêtes
     │ Extrait le token du header "Authorization: Bearer <token>"
     │ Valide le token avec JwtUtil
     │ Si valide → place l'utilisateur dans le SecurityContext
     │
     ▼
SecurityFilterChain              ← Vérifie les autorisations
     │ /auth/** → PERMITALL (tout le monde)
     │ /users/** → AUTHENTICATED (token requis)
     │
     ▼
Controller → Service → Repository
```

### 1. JwtUtil — Génération et validation des tokens

```java
// src/main/java/com/example/user_api/security/JwtUtil.java

package com.example.user_api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    @Value("${application.jwt.secret}")       // Lu depuis application.yaml
    private String secretKey;

    @Value("${application.jwt.expiration}")    // 86400000 ms = 24 heures
    private long jwtExpiration;

    // Génère un token JWT pour un utilisateur
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())                    // Sujet = email
                .issuedAt(new Date())                                  // Date de création
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration)) // Expiration
                .signWith(getSignKey())                                // Signature HMAC-SHA384
                .compact();
    }

    // Extrait l'email (username) du token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Vérifie si le token est valide pour un utilisateur donné
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSignKey())  // Vérifie la signature
                .build()
                .parseSignedClaims(token)  // Parse et valide le token
                .getPayload();
        return claimsResolver.apply(claims);
    }

    // Construit la clé secrète à partir du secret Base64 en config
    private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
```

### 2. CustomUserDetailsService — Charger l'utilisateur pour Spring Security

Spring Security a besoin de savoir comment charger un utilisateur depuis la base de données. On lui indique via `UserDetailsService`.

```java
// src/main/java/com/example/user_api/security/CustomUserDetailsService.java

package com.example.user_api.security;

import com.example.user_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .map(user -> org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .roles("USER")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable avec l'email : " + email));
    }
}
```

> **Remarque :** Dans notre projet, le "username" au sens Spring Security est l'**email** (pas un pseudonyme). La méthode `loadUserByUsername` reçoit un email et retourne un objet `UserDetails` que Spring Security utilise pour vérifier le mot de passe.

### 3. JwtAuthFilter — Filtre appliqué à chaque requête

```java
// src/main/java/com/example/user_api/security/JwtAuthFilter.java

package com.example.user_api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    // OncePerRequestFilter garantit que le filtre s'exécute UNE SEULE fois par requête

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Lire le header "Authorization"
        String authHeader = request.getHeader("Authorization");

        // 2. Si pas de header ou ne commence pas par "Bearer " → passer au filtre suivant
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extraire le token (enlever "Bearer ")
        String token = authHeader.substring(7);
        String email = jwtUtil.extractUsername(token);

        // 4. Si email valide et pas encore authentifié dans ce contexte
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            // 5. Valider le token
            if (jwtUtil.isTokenValid(token, userDetails)) {
                // 6. Créer l'objet d'authentification et le mettre dans le SecurityContext
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 7. Continuer la chaîne de filtres
        filterChain.doFilter(request, response);
    }
}
```

### 4. SecurityConfig — Configuration générale

```java
// src/main/java/com/example/user_api/security/SecurityConfig.java

package com.example.user_api.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    // URLs accessibles sans authentification
    private static final String[] PUBLIC_ENDPOINTS = {
            "/auth/**",          // Register et Login
            "/v3/api-docs/**",   // Documentation OpenAPI
            "/swagger-ui/**",    // Interface Swagger
            "/swagger-ui.html",
            "/h2-console/**"     // Console H2 (dev uniquement)
    };

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // Désactiver CSRF : inutile pour une API REST stateless
                .csrf(AbstractHttpConfigurer::disable)
                // Autoriser les iframes pour la console H2
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.sameOrigin())
                )
                // Pas de session : l'API est STATELESS (le token porte toute l'info)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // Règles d'autorisation
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()  // Routes publiques
                        .anyRequest().authenticated()                    // Tout le reste = token requis
                )
                // Retourner 401 (pas 403) quand non authentifié
                .exceptionHandling(exc -> exc
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Non autorisé"))
                )
                .authenticationProvider(authenticationProvider())
                // Insérer le filtre JWT AVANT le filtre d'authentification par défaut
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        // Spring Security 7 : le UserDetailsService est passé dans le constructeur
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // Algorithme BCrypt pour hacher les mots de passe
    }
}
```

---

## g. Cryptage du mot de passe avec BCrypt

### Pourquoi crypter les mots de passe ?

Stocker les mots de passe en clair en base de données est une **faille de sécurité critique**. Si la BDD est compromise, tous les mots de passe seraient exposés. BCrypt résout ce problème.

### Comment fonctionne BCrypt ?

```
Mot de passe en clair : "secret123"
                │
                ▼
BCrypt (avec salt aléatoire + coût = 10 rounds)
                │
                ▼
Hash stocké en BDD : "$2a$10$xyzABCDEFGHIJKLMNOPQRS..."
```

**Propriétés de BCrypt :**
- Même mot de passe → hash différent à chaque fois (grâce au "salt")
- Impossible de retrouver le mot de passe original depuis le hash
- La vérification se fait avec `passwordEncoder.matches("secret123", hashStocké)`

### Où intervient BCrypt dans le projet ?

**À l'inscription (`register`) :**
```java
// UserService.java
.password(passwordEncoder.encode(request.password()))  // "secret123" → "$2a$10$..."
```

**À la connexion (`login`) :**
```java
// AuthController.java — Spring Security vérifie automatiquement
authenticationManager.authenticate(
    new UsernamePasswordAuthenticationToken(request.email(), request.password())
);
// En interne, Spring appelle passwordEncoder.matches(motDePasseFourni, hashEnBDD)
```

---

# 5. Authentification JWT

## Qu'est-ce qu'un JWT ?

Un **JWT (JSON Web Token)** est un token compact et autonome qui contient des informations encodées. Il se compose de 3 parties séparées par des points :

```
eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJhbGljZUBleGFtcGxlLmNvbSIsImlhdCI6MTcxMDAw...
│                   │ │                                                        │ │            │
└─── HEADER ────────┘ └────────────── PAYLOAD ──────────────────────────────────┘ └─ SIGNATURE ┘
```

| Partie | Contenu | Exemple |
|---|---|---|
| **Header** | Algorithme de signature | `{"alg": "HS384"}` |
| **Payload** | Les données (email, expiration...) | `{"sub": "alice@example.com", "exp": 1710000000}` |
| **Signature** | Hash HMAC du header + payload avec la clé secrète | Garantit l'intégrité |

> **Important :** Le payload d'un JWT est seulement encodé en Base64, **pas chiffré**. Ne jamais y mettre des données sensibles (mot de passe, numéro de carte...).

## Flux d'authentification complet

```
1. Client → POST /auth/login  {"email": "alice@example.com", "password": "secret123"}
                │
                ▼
2. AuthController → authenticationManager.authenticate(email, password)
                │
                ▼
3. Spring Security → CustomUserDetailsService.loadUserByUsername(email)
   → Charge l'utilisateur depuis la BDD
   → Vérifie le mot de passe avec BCrypt
                │
                ▼
4. Si OK → JwtUtil.generateToken(userDetails)
   → Crée un JWT signé avec la clé secrète
   → Valide 24 heures
                │
                ▼
5. API → Réponse 200 : {"token": "eyJ...", "tokenType": "Bearer", ...}
                │
                ▼
6. Client stocke le token
                │
                ▼
7. Client → GET /users avec Header : Authorization: Bearer eyJ...
                │
                ▼
8. JwtAuthFilter intercepte la requête
   → Extrait le token du header
   → JwtUtil.extractUsername(token) → "alice@example.com"
   → JwtUtil.isTokenValid(token, userDetails) → true
   → Place l'authentification dans le SecurityContext
                │
                ▼
9. Spring Security → requête autorisée → Controller exécuté
```

## Invalidation implicite du token après changement d'email

> **Comportement attendu :** Si un utilisateur change son email via `PUT /users/{id}`, son token JWT existant devient invalide. En effet, le token contient l'ancien email dans son `sub` (subject). Le `JwtAuthFilter` essaie de charger l'utilisateur avec cet ancien email → introuvable → authentification échouée → 401.
>
> **Solution :** Après un changement d'email, l'utilisateur doit se reconnecter pour obtenir un nouveau token.

---

# 6. Tests avec Postman

## Configuration initiale

1. Ouvrir Postman
2. Créer une nouvelle **Collection** : `User API Tests`
3. Créer une **Variable de collection** : `base_url` = `http://localhost:8080`
4. Créer une **Variable de collection** : `token` = *(vide — sera remplie automatiquement)*

## Endpoint 1 : Inscription (Register)

| Champ | Valeur |
|---|---|
| **Méthode** | `POST` |
| **URL** | `{{base_url}}/auth/register` |
| **Header** | `Content-Type: application/json` |

**Body (JSON) :**
```json
{
  "name": "Alice Martin",
  "email": "alice@example.com",
  "password": "secret123"
}
```

**Réponse attendue (201 Created) :**
```json
{
  "id": 1,
  "name": "Alice Martin",
  "email": "alice@example.com"
}
```

> Le mot de passe n'apparaît jamais dans la réponse.

**Script de test Postman (onglet Tests) :**
```javascript
pm.test("Status 201", () => pm.response.to.have.status(201));
pm.test("Pas de password dans la réponse", () => {
    pm.expect(pm.response.json()).to.not.have.property("password");
});
pm.collectionVariables.set("userId", pm.response.json().id);
```

## Endpoint 2 : Connexion (Login)

| Champ | Valeur |
|---|---|
| **Méthode** | `POST` |
| **URL** | `{{base_url}}/auth/login` |
| **Header** | `Content-Type: application/json` |

**Body (JSON) :**
```json
{
  "email": "alice@example.com",
  "password": "secret123"
}
```

**Réponse attendue (200 OK) :**
```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJhbGljZUBleGFtcGxlLmNvbSIs...",
  "tokenType": "Bearer",
  "userId": 1,
  "name": "Alice Martin",
  "email": "alice@example.com"
}
```

**Script de test Postman — capture automatique du token :**
```javascript
pm.test("Status 200", () => pm.response.to.have.status(200));
pm.test("Token JWT présent", () => {
    pm.expect(pm.response.json().token).to.be.a("string").and.not.empty;
});
// Sauvegarder le token pour les requêtes suivantes
pm.collectionVariables.set("token", pm.response.json().token);
```

## Ajouter le token JWT dans Postman

**Méthode 1 — Header manuel :**
Dans l'onglet **Headers** de la requête :
```
Key   : Authorization
Value : Bearer {{token}}
```

**Méthode 2 — Onglet Authorization :**
- Type : `Bearer Token`
- Token : `{{token}}`

## Endpoint 3 : Lister les utilisateurs

| Champ | Valeur |
|---|---|
| **Méthode** | `GET` |
| **URL** | `{{base_url}}/users` |
| **Header** | `Authorization: Bearer {{token}}` |

**Réponse attendue (200 OK) :**
```json
[
  {
    "id": 1,
    "name": "Alice Martin",
    "email": "alice@example.com"
  },
  {
    "id": 2,
    "name": "Bob Dupont",
    "email": "bob@example.com"
  }
]
```

**Sans token → réponse 401 :**
```json
// Corps vide, status HTTP 401 Unauthorized
```

## Endpoint 4 : Modifier un utilisateur

| Champ | Valeur |
|---|---|
| **Méthode** | `PUT` |
| **URL** | `{{base_url}}/users/{{userId}}` |
| **Header** | `Authorization: Bearer {{token}}` |
| **Header** | `Content-Type: application/json` |

**Body (JSON) :**
```json
{
  "name": "Alice Dupont",
  "email": "alice.dupont@example.com"
}
```

**Réponse attendue (200 OK) :**
```json
{
  "id": 1,
  "name": "Alice Dupont",
  "email": "alice.dupont@example.com"
}
```

> **Attention :** Après ce changement d'email, votre token JWT est lié à l'ancien email. Reconnectez-vous pour obtenir un nouveau token.

## Endpoint 5 : Supprimer un utilisateur

| Champ | Valeur |
|---|---|
| **Méthode** | `DELETE` |
| **URL** | `{{base_url}}/users/{{userId}}` |
| **Header** | `Authorization: Bearer {{token}}` |

**Réponse attendue (204 No Content) :**
- Code HTTP : `204`
- Corps : *(vide)*

## Tableau récapitulatif des codes HTTP

| Code | Signification | Quand |
|---|---|---|
| `200 OK` | Succès | GET, PUT réussi |
| `201 Created` | Créé | POST /auth/register |
| `204 No Content` | Supprimé | DELETE réussi |
| `400 Bad Request` | Données invalides | Validation échouée |
| `401 Unauthorized` | Non authentifié | Token manquant ou invalide |
| `404 Not Found` | Introuvable | ID inexistant |
| `409 Conflict` | Conflit | Email déjà utilisé |
| `500 Server Error` | Erreur serveur | Bug inattendu |

---

# 7. Documentation Swagger

## Configuration OpenAPI

La documentation Swagger est configurée dans `SwaggerConfig.java`. Elle permet de tester l'API directement depuis un navigateur.

```java
// src/main/java/com/example/user_api/config/SwaggerConfig.java

package com.example.user_api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String BEARER_AUTH = "Bearer Authentication";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("User API")
                        .description("API REST de gestion des utilisateurs avec authentification JWT")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("User API Team")
                                .email("contact@user-api.com")))
                // Active le bouton "Authorize" pour les endpoints protégés
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH))
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .in(SecurityScheme.In.HEADER)
                                .description("Entrez votre token JWT (sans le préfixe 'Bearer ')")));
    }
}
```

## Accéder à l'interface Swagger

Une fois l'application lancée, ouvrir dans un navigateur :

```
http://localhost:8080/swagger-ui.html
```

## Tester un endpoint protégé depuis Swagger

1. Appeler `POST /auth/register` pour créer un utilisateur
2. Appeler `POST /auth/login` → copier le token JWT de la réponse
3. Cliquer sur le bouton **Authorize** (cadenas vert en haut de la page)
4. Coller le token JWT (sans le préfixe `Bearer `)
5. Cliquer **Authorize** puis **Close**
6. Tous les endpoints `🔒` sont maintenant accessibles

## Annotations Swagger dans le code

| Annotation | Rôle |
|---|---|
| `@Tag(name = "...", description = "...")` | Groupe les endpoints dans la doc |
| `@Operation(summary = "...")` | Décrit ce que fait un endpoint |
| `@ApiResponse(responseCode = "201", description = "...")` | Documente les codes de réponse |
| `@Parameter(description = "...")` | Documente un paramètre de l'URL |
| `@SecurityRequirement(name = "...")` | Indique que l'endpoint nécessite un token |
| `@SecurityRequirements` | Indique que l'endpoint EST public (pas de token) |

---

# 8. Gestion des erreurs

## Principe du GlobalExceptionHandler

Au lieu de gérer les erreurs dans chaque Controller, on centralise la gestion via `@RestControllerAdvice`. Cette classe intercepte automatiquement toutes les exceptions levées dans l'application et les transforme en réponses JSON structurées.

```java
// src/main/java/com/example/user_api/exception/GlobalExceptionHandler.java

package com.example.user_api.exception;

import com.example.user_api.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice   // Intercepte les exceptions de TOUS les controllers
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(404, "Not Found", ex.getMessage()));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(409, "Conflict", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        // Concatène tous les messages de validation
        String errors = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(400, "Bad Request", errors));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(401, "Unauthorized", "Email ou mot de passe incorrect"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(500, "Internal Server Error", "Une erreur inattendue s'est produite"));
    }
}
```

## Exceptions personnalisées

```java
// src/main/java/com/example/user_api/exception/UserNotFoundException.java
package com.example.user_api.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long id) {
        super("Utilisateur introuvable avec l'id : " + id);
    }

    public UserNotFoundException(String message) {
        super(message);
    }
}
```

```java
// src/main/java/com/example/user_api/exception/EmailAlreadyExistsException.java
package com.example.user_api.exception;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Un utilisateur avec l'email '" + email + "' existe déjà");
    }
}
```

## Format unifié des erreurs

Toutes les erreurs retournent le même format JSON :

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Utilisateur introuvable avec l'id : 99",
  "timestamp": "2024-01-15T10:30:00.000Z"
}
```

## Tableau des erreurs gérées

| Exception | Code HTTP | Déclenchée quand |
|---|---|---|
| `UserNotFoundException` | 404 | ID inexistant dans la BDD |
| `EmailAlreadyExistsException` | 409 | Email déjà utilisé lors d'un register ou update |
| `MethodArgumentNotValidException` | 400 | `@Valid` échoue sur un DTO |
| `BadCredentialsException` | 401 | Email ou mot de passe incorrect au login |
| `Exception` (générique) | 500 | Toute erreur non prévue |

---

# 9. README — Lancer le projet

## Prérequis

- JDK 21 ou supérieur
- Maven 3.8+ (ou utiliser `./mvnw` inclus)
- Git

## Cloner et lancer

```bash
# 1. Cloner le projet
git clone <URL_DU_REPO>
cd user-api

# 2. Compiler le projet
./mvnw clean compile

# 3. Lancer l'application
./mvnw spring-boot:run

# Sur Windows :
mvnw.cmd spring-boot:run
```

## URLs disponibles après démarrage

| URL | Description |
|---|---|
| `http://localhost:8080` | Base de l'API |
| `http://localhost:8080/swagger-ui.html` | Documentation interactive Swagger |
| `http://localhost:8080/v3/api-docs` | Définition OpenAPI JSON |
| `http://localhost:8080/h2-console` | Console base de données H2 (dev) |

## Connexion H2 Console

```
JDBC URL  : jdbc:h2:mem:userdb
Username  : sa
Password  : (vide)
```

## Endpoints de l'API

| Méthode | URL | Auth | Description |
|---|---|---|---|
| `POST` | `/auth/register` | Non | Créer un utilisateur |
| `POST` | `/auth/login` | Non | Se connecter (obtenir JWT) |
| `GET` | `/users` | Oui | Lister les utilisateurs |
| `PUT` | `/users/{id}` | Oui | Modifier un utilisateur |
| `DELETE` | `/users/{id}` | Oui | Supprimer un utilisateur |

## Configuration pour PostgreSQL (production)

Modifier `application.yaml` :

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/userdb
    username: postgres
    password: votre_mot_de_passe
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate   # Ne jamais utiliser create-drop en production !
    database-platform: org.hibernate.dialect.PostgreSQLDialect
```

## Variables d'environnement recommandées (production)

```bash
export JWT_SECRET=votre_secret_tres_long_et_securise
export DB_PASSWORD=votre_mot_de_passe_bdd
```

Et dans `application.yaml` :
```yaml
application:
  jwt:
    secret: ${JWT_SECRET}
```

---

# 10. User Stories

> En tant que **Business Analyst**, voici les User Stories professionnelles couvrant l'ensemble des fonctionnalités du projet.

## Légende de priorisation

| Priorité | Signification |
|---|---|
| **Must** | Indispensable — le produit ne peut pas fonctionner sans |
| **Should** | Important — forte valeur, à faire si possible |
| **Could** | Utile — à faire si le temps le permet |

---

## US-01 — Inscription d'un utilisateur

> **En tant que** visiteur non authentifié  
> **Je veux** créer un compte en fournissant mon nom, mon email et un mot de passe  
> **Afin de** pouvoir accéder aux fonctionnalités de l'application

**Priorité :** `Must`

**Critères d'acceptation :**
- [ ] Le système accepte un nom, un email et un mot de passe
- [ ] Le mot de passe doit comporter au minimum 6 caractères
- [ ] L'email doit respecter un format valide (`x@x.x`)
- [ ] Le mot de passe est stocké de façon cryptée (BCrypt) — jamais en clair
- [ ] Si l'email est déjà utilisé, le système retourne une erreur 409 avec un message explicite
- [ ] En cas de succès, le système retourne les informations de l'utilisateur créé (sans le mot de passe) avec le code HTTP 201
- [ ] Les champs obligatoires manquants retournent une erreur 400 avec les messages de validation

---

## US-02 — Connexion et obtention du token JWT

> **En tant que** utilisateur enregistré  
> **Je veux** me connecter avec mon email et mon mot de passe  
> **Afin de** recevoir un token JWT me permettant d'accéder aux fonctionnalités protégées

**Priorité :** `Must`

**Critères d'acceptation :**
- [ ] Le système accepte un email et un mot de passe en entrée
- [ ] Si les identifiants sont corrects, un token JWT est retourné avec le code 200
- [ ] Le token contient l'email de l'utilisateur et expire après 24 heures
- [ ] Le token indique son type (`Bearer`)
- [ ] La réponse inclut aussi les informations de l'utilisateur (id, nom, email)
- [ ] Si l'email ou le mot de passe est incorrect, le système retourne une erreur 401
- [ ] Le mot de passe n'apparaît jamais dans la réponse

---

## US-03 — Consultation de la liste des utilisateurs

> **En tant que** utilisateur authentifié  
> **Je veux** consulter la liste de tous les utilisateurs enregistrés  
> **Afin de** avoir une vue globale des comptes présents dans le système

**Priorité :** `Must`

**Critères d'acceptation :**
- [ ] L'endpoint nécessite un token JWT valide dans le header `Authorization: Bearer <token>`
- [ ] Sans token valide, le système retourne une erreur 401
- [ ] Le système retourne un tableau JSON contenant tous les utilisateurs
- [ ] Chaque entrée contient l'id, le nom et l'email — jamais le mot de passe
- [ ] Si aucun utilisateur n'existe, un tableau vide est retourné (200 OK)

---

## US-04 — Modification d'un utilisateur

> **En tant que** utilisateur authentifié  
> **Je veux** modifier le nom et l'email d'un utilisateur existant  
> **Afin de** maintenir les informations à jour dans le système

**Priorité :** `Must`

**Critères d'acceptation :**
- [ ] L'endpoint nécessite un token JWT valide
- [ ] Si l'ID fourni n'existe pas, le système retourne une erreur 404
- [ ] Si le nouvel email est déjà utilisé par un autre utilisateur, le système retourne une erreur 409
- [ ] Modifier son propre email avec la même valeur ne génère pas d'erreur
- [ ] En cas de succès, le système retourne les nouvelles informations (200 OK) sans le mot de passe
- [ ] Les champs invalides (email malformé, nom vide) retournent une erreur 400
- [ ] Après changement d'email, l'utilisateur doit se reconnecter pour obtenir un nouveau token

---

## US-05 — Suppression d'un utilisateur

> **En tant que** utilisateur authentifié  
> **Je veux** supprimer définitivement un compte utilisateur  
> **Afin de** gérer le cycle de vie des comptes dans le système

**Priorité :** `Must`

**Critères d'acceptation :**
- [ ] L'endpoint nécessite un token JWT valide
- [ ] Si l'ID fourni n'existe pas, le système retourne une erreur 404
- [ ] En cas de succès, le système retourne un code 204 (No Content) sans corps de réponse
- [ ] Une deuxième tentative de suppression du même utilisateur retourne 404

---

## US-06 — Documentation Swagger de l'API

> **En tant que** développeur frontend ou intégrateur  
> **Je veux** accéder à une documentation interactive de l'API  
> **Afin de** comprendre rapidement les endpoints disponibles et les tester sans outil externe

**Priorité :** `Should`

**Critères d'acceptation :**
- [ ] L'interface Swagger est accessible sur `/swagger-ui.html`
- [ ] Tous les endpoints sont documentés avec leur description
- [ ] Les codes de réponse possibles sont documentés pour chaque endpoint
- [ ] Un bouton "Authorize" permet de saisir le token JWT pour tester les endpoints protégés
- [ ] Les endpoints publics sont clairement distingués des endpoints protégés

---

## US-07 — Gestion cohérente des erreurs

> **En tant que** développeur client (frontend/mobile)  
> **Je veux** recevoir des réponses d'erreur structurées et prévisibles  
> **Afin de** afficher des messages clairs à l'utilisateur final et gérer les erreurs programmatiquement

**Priorité :** `Should`

**Critères d'acceptation :**
- [ ] Toutes les erreurs suivent le même format JSON : `{status, error, message, timestamp}`
- [ ] Les messages d'erreur sont lisibles par un humain
- [ ] Le code HTTP correspond à la nature de l'erreur (4xx client, 5xx serveur)
- [ ] Les erreurs de validation listent les champs en erreur dans le message

---

## US-08 — Sécurité des données sensibles

> **En tant que** responsable sécurité  
> **Je veux** que les mots de passe soient toujours stockés et transmis de façon sécurisée  
> **Afin de** protéger les données des utilisateurs en cas de compromission de la base de données

**Priorité :** `Must`

**Critères d'acceptation :**
- [ ] Les mots de passe sont hachés avec BCrypt avant stockage
- [ ] Le mot de passe en clair n'apparaît jamais dans aucune réponse de l'API
- [ ] Le secret JWT est configurable via variable d'environnement (pas en dur dans le code)
- [ ] Les tokens JWT ont une durée de vie limitée (24h par défaut)

---

# 11. Planification sur 1 semaine (niveau débutant)

> Cette planification est adaptée à un débutant qui découvre Spring Boot. Chaque journée correspond à environ 4 à 6 heures de travail effectif.

---

## Jour 1 — Mise en place du projet

**Objectif :** Avoir un projet Spring Boot qui se lance sans erreur.

| Tâche | Durée estimée |
|---|---|
| Installer JDK 21, Maven, IntelliJ IDEA | 1h |
| Générer le projet sur start.spring.io | 30min |
| Comprendre la structure générée (pom.xml, main class) | 30min |
| Ajouter les dépendances JWT et SpringDoc dans pom.xml | 30min |
| Configurer application.yaml (BDD H2, JWT, port) | 1h |
| Lancer l'application : `./mvnw spring-boot:run` | 30min |
| Vérifier que http://localhost:8080 répond | 15min |

**Livrable :** Application qui démarre sur le port 8080 (même si elle ne fait rien encore).

**Points de vigilance :**
- Bien choisir Java 21+ lors de la génération
- Vérifier que `JAVA_HOME` pointe vers la bonne version de Java

---

## Jour 2 — Entité et Repository

**Objectif :** Avoir la table `app_users` créée automatiquement en BDD et les requêtes de base opérationnelles.

| Tâche | Durée estimée |
|---|---|
| Comprendre ce qu'est une entité JPA | 30min |
| Créer `User.java` avec les annotations Lombok et JPA | 1h |
| Comprendre Spring Data JPA et `JpaRepository` | 30min |
| Créer `UserRepository.java` | 30min |
| Lancer et vérifier la création de la table dans H2 Console | 30min |
| Créer les DTOs (RegisterRequest, UserResponse...) | 1h |
| Créer `ErrorResponse.java` | 30min |

**Livrable :** Table `app_users` visible dans H2 Console (http://localhost:8080/h2-console).

**Points de vigilance :**
- Bien utiliser `@Table(name = "app_users")` et non `users`
- Vérifier que `ddl-auto: create-drop` est bien configuré

---

## Jour 3 — Service (logique métier)

**Objectif :** Implémenter toute la logique CRUD dans le service.

| Tâche | Durée estimée |
|---|---|
| Comprendre le rôle du Service | 20min |
| Créer les exceptions `UserNotFoundException` et `EmailAlreadyExistsException` | 30min |
| Créer `GlobalExceptionHandler.java` | 1h |
| Créer `UserService.java` — méthode `register()` | 1h |
| Créer `UserService.java` — méthodes `getAllUsers()`, `updateUser()`, `deleteUser()` | 1h30 |
| Tester mentalement le flux (pas encore de controller) | 30min |

**Livrable :** Service complet avec gestion des erreurs.

**Points de vigilance :**
- Comprendre la différence entre `@Transactional` et `@Transactional(readOnly = true)`
- Ne jamais retourner l'entité directement — toujours utiliser `toResponse()`

---

## Jour 4 — Controllers REST

**Objectif :** Exposer les endpoints HTTP et les tester avec Postman.

| Tâche | Durée estimée |
|---|---|
| Comprendre `@RestController`, `@RequestMapping`, `ResponseEntity` | 45min |
| Créer `AuthController.java` — endpoint `/auth/register` | 1h |
| Tester `/auth/register` avec Postman | 30min |
| Créer `UserController.java` — GET, PUT, DELETE `/users` | 1h30 |
| Tester tous les endpoints avec Postman | 1h |
| Comprendre les codes HTTP 200, 201, 204, 400, 404 | 20min |

**Livrable :** Tous les endpoints CRUD fonctionnels (sans sécurité encore).

**Points de vigilance :**
- Utiliser `@Valid` devant `@RequestBody` pour activer la validation
- Retourner `ResponseEntity.noContent().build()` pour les DELETE (204)

---

## Jour 5 — Sécurité Spring Security + JWT

**Objectif :** Sécuriser l'API avec JWT. C'est le jour le plus complexe.

| Tâche | Durée estimée |
|---|---|
| Comprendre le principe du JWT (header/payload/signature) | 30min |
| Créer `JwtUtil.java` (génération + validation) | 1h30 |
| Créer `CustomUserDetailsService.java` | 45min |
| Créer `JwtAuthFilter.java` | 1h |
| Créer `SecurityConfig.java` | 1h |
| Tester le login et la protection des endpoints | 1h |

**Livrable :** Login fonctionnel qui retourne un JWT. `GET /users` nécessite un token.

**Points de vigilance :**
- Spring Security 7 : `DaoAuthenticationProvider` prend le `UserDetailsService` dans son constructeur
- Ajouter un `authenticationEntryPoint` pour retourner 401 (pas 403) quand non authentifié
- Le secret JWT doit faire au moins 256 bits (32 octets)

---

## Jour 6 — Tests complets avec Postman

**Objectif :** Couvrir tous les cas nominaux et d'erreur avec Postman.

| Tâche | Durée estimée |
|---|---|
| Installer la collection Postman fournie | 15min |
| Tester les cas nominaux (register, login, CRUD) | 1h |
| Tester les cas d'erreur (400, 401, 404, 409) | 1h30 |
| Vérifier l'invalidation du token après changement d'email | 30min |
| Corriger les bugs éventuels | 1h |
| Documenter les comportements observés | 30min |

**Livrable :** Collection Postman avec 100% des tests qui passent.

**Points de vigilance :**
- Vérifier que `Authorization: Bearer {{token}}` est bien dans les headers
- Relancer l'application entre les tests (la BDD H2 est remise à zéro)

---

## Jour 7 — Swagger + Documentation + README

**Objectif :** Finaliser la documentation et préparer la livraison du projet.

| Tâche | Durée estimée |
|---|---|
| Créer et configurer `SwaggerConfig.java` | 45min |
| Ajouter les annotations Swagger sur les controllers (`@Tag`, `@Operation`, `@ApiResponse`) | 1h |
| Tester Swagger UI (http://localhost:8080/swagger-ui.html) | 30min |
| Tester les endpoints protégés via Swagger (bouton Authorize) | 30min |
| Rédiger le README.md final | 1h |
| Vérifier que tout fonctionne de bout en bout | 30min |

**Livrable final :** API complète, sécurisée, documentée, testée.

---

## Récapitulatif de la semaine

```
Lun  │ Setup projet          │ Application qui démarre
Mar  │ Entity + Repository   │ Table app_users en BDD
Mer  │ Service               │ Logique métier + erreurs
Jeu  │ Controllers           │ Endpoints REST testables
Ven  │ Security + JWT        │ API sécurisée avec token
Sam  │ Tests Postman         │ 100% des tests validés
Dim  │ Swagger + README      │ Projet livré et documenté
```

## Conseils pour un débutant

1. **Ne pas essayer de tout comprendre en une fois.** Concentrez-vous sur un fichier à la fois.
2. **Lancer l'application après chaque modification.** Les erreurs de compilation vous guident.
3. **Lire les messages d'erreur.** Spring Boot donne des messages très explicites.
4. **Tester avec Postman dès que possible.** Ne pas attendre d'avoir tout terminé.
5. **Le Jour 5 (Security + JWT) est le plus difficile.** Prenez le temps de comprendre le flux avant de coder.
6. **Utiliser la console H2** (`/h2-console`) pour visualiser les données en base.
7. **Consulter la documentation officielle** : [spring.io/guides](https://spring.io/guides)

---

*Documentation générée à partir du projet réel — Spring Boot 4.0.6 · Java 25 · JJWT 0.12.6 · SpringDoc OpenAPI 3.0.2*
