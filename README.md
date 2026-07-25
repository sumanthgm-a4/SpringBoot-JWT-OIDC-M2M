# Spring Security JWT + OIDC + M2M Authentication

> A step-by-step evolution of an authentication system built using **Spring Boot**, **Spring Security**, **JWT**, **OIDC**, **OAuth2 Resource Server**, **RSA (RS256)** and **Machine-to-Machine Authentication**.

---

## Why this project?

Most authentication tutorials jump directly into the final solution without explaining **why** each component exists.

This repository takes the opposite approach.

Instead of implementing everything at once, the authentication system evolves gradually through multiple phases. Each phase introduces one new concept while keeping everything from the previous phase working.

By the end of this project you'll understand:

- User authentication using Email + Password
- JWT based authentication
- Refresh Tokens
- OAuth2 / OpenID Connect (OIDC)
- Symmetric vs Asymmetric JWT signing
- JWKS
- OAuth2 Resource Servers
- Downstream JWT verification
- Machine-to-Machine authentication
- Service-to-Service communication using OpenFeign
- Automatic M2M token propagation

---

# Repository Evolution

This repository intentionally evolves over several phases.

```text
Phase 1
│
├── User Registration
├── Email + Password Login
└── JWT Authentication (HS256)

        │

        ▼

Phase 2
│
├── Refresh Tokens
├── Token Rotation
└── Refresh Token Revocation

        │

        ▼

Phase 3
│
├── Google Login (OIDC)
├── LOCAL users
└── OIDC users

        │

        ▼

==========================
Everything above uses
HS256 (Symmetric Encryption)
==========================

        │

        ▼

Phase 4
│
├── RSA Key Pair
├── RS256 JWTs
├── JWKS Endpoint
└── Spring OAuth2 Resource Server

        │

        ▼

Phase 5
│
├── Protected Downstream Service
├── JWT Verification
├── User Endpoint
└── Internal Endpoint

        │

        ▼

Phase 6
│
├── Machine-to-Machine Authentication
├── Service JWTs
└── OAuth2-style Scopes

        │

        ▼

Phase 7
│
├── Caller Service
├── OpenFeign
├── Automatic Token Retrieval
└── Automatic Token Injection
```

---

# Project Structure

This project consists of three independent Spring Boot applications.

```
.
├── spring_security_oidc_m2m
│
│     Authentication Server
│
│     • User Registration
│     • Login
│     • OIDC Login
│     • JWT Issuance
│     • Refresh Tokens
│     • RSA Key Pair
│     • JWKS Endpoint
│     • M2M Token Issuance
│
│
├── sample_protected_service
│
│     OAuth2 Resource Server
│
│     • Verifies JWTs
│     • Loads Public Keys from JWKS
│     • Protects REST APIs
│     • Validates User JWTs
│     • Validates M2M JWTs
│
│
└── sample_caller_service

      Client Service

      • Calls Auth Server
      • Fetches M2M Token
      • Caches Token
      • Injects Authorization Header
      • Calls Protected Service
```

---

# Overall Architecture

```mermaid
flowchart LR

Client

AuthServer["spring_security_oidc_m2m"]

Protected["sample_protected_service"]

Caller["sample_caller_service"]

Client --> AuthServer

Client --> Protected

Caller --> AuthServer

Caller --> Protected
```

---

# Authentication Evolution

The project intentionally mirrors how authentication systems evolve in real production environments.

| Phase | Topic |
|---------|------|
| Phase 1 | Email + Password Authentication |
| Phase 2 | Refresh Tokens |
| Phase 3 | OpenID Connect |
| Phase 4 | RSA + JWKS |
| Phase 5 | Resource Server |
| Phase 6 | Machine-to-Machine Tokens |
| Phase 7 | Automatic Token Propagation |

Each phase builds directly on the previous one.

Nothing is thrown away.

Instead, the architecture becomes progressively more secure and scalable.

---

# Technology Stack

## Backend

- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Spring OAuth2 Client
- Spring OAuth2 Resource Server
- Spring Authorization concepts
- Spring Cloud OpenFeign

---

## Authentication

- JWT
- HS256
- RS256
- OAuth2
- OpenID Connect
- Google Login
- JWKS

---

## Database

- MySQL

---

## Build Tool

- Gradle

---

# Learning Roadmap

By the end of this repository you'll understand:

- Stateless Authentication
- Password Hashing
- BCrypt
- JWT Internals
- Claims
- Refresh Tokens
- Token Rotation
- OAuth2 Login
- OpenID Connect
- RSA Cryptography
- JWKS
- OAuth2 Resource Server
- Machine-to-Machine Authentication
- OpenFeign Interceptors

---

# Phase 1 — User Registration + JWT Authentication

The first phase focuses on authenticating users using a traditional **Email + Password** workflow.

No OAuth.

No Google Login.

No Refresh Tokens.

Just the fundamentals.

```
Client
    │
    │ Register
    ▼
Database

Client
    │
    │ Login
    ▼
AuthenticationManager

AuthenticationManager
        │
        ▼
Password Validation

Password Valid
        │
        ▼
Generate JWT

Return JWT

Client stores JWT

Authorization:
Bearer <token>
```

The generated JWT becomes the user's identity.

Every protected endpoint simply verifies this JWT before allowing access.

No sessions are stored on the server.

This makes the application **stateless**, which is the recommended architecture for REST APIs.

---

# Phase 1 — User Registration & JWT Authentication

## Goal

The first milestone is to allow users to authenticate using their **email address and password**.

After successful authentication, the server issues a **JSON Web Token (JWT)** which the client sends along with every future request.

At this point, there is:

- ✅ User Registration
- ✅ Email + Password Login
- ✅ BCrypt Password Hashing
- ✅ JWT Access Tokens
- ✅ Stateless Authentication
- ❌ Refresh Tokens
- ❌ Google Login
- ❌ RSA
- ❌ JWKS
- ❌ Machine-to-Machine Authentication

---

# Why JWT?

Traditionally, web applications stored a session in memory.

```text
User
   │
Login
   │
   ▼
Server

Stores Session

session_id -> User
```

Every request required looking up the session.

This approach becomes difficult when multiple application instances are running.

JWT solves this by allowing the server to place the user's identity **inside the token itself**.

```text
User
    │
Login
    ▼

JWT

contains

email
roles
expiration
issuer

↓

Client stores token

↓

Client sends token
with every request
```

Since all required identity information already exists inside the JWT, the server no longer needs to maintain session state.

This architecture is called **Stateless Authentication**.

---

# Authentication Flow

```mermaid
sequenceDiagram

participant Client
participant AuthController
participant AuthenticationManager
participant UserDetailsService
participant Database
participant JwtService

Client->>AuthController: POST /auth/login

AuthController->>AuthenticationManager: authenticate()

AuthenticationManager->>UserDetailsService: loadUserByUsername()

UserDetailsService->>Database: Find User

Database-->>UserDetailsService: User

UserDetailsService-->>AuthenticationManager: UserDetails

AuthenticationManager-->>AuthenticationManager: Verify Password

AuthenticationManager-->>AuthController: Authentication Success

AuthController->>JwtService: Generate JWT

JwtService-->>AuthController: Access Token

AuthController-->>Client: JWT
```

---

# User Registration

Registration is intentionally simple.

The client submits an email address and password.

Example request:

```http
POST /auth/register
```

```json
{
    "email": "john@example.com",
    "password": "password123"
}
```

The server performs the following steps:

```text
Receive Request

↓

Validate Input

↓

Check Email Exists

↓

Hash Password

↓

Store User

↓

Return Success
```

---

## Password Hashing

Passwords should **never** be stored in plain text.

Instead, Spring Security uses BCrypt.

```java
@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

When registering a user:

```java
user.setPassword(passwordEncoder.encode(request.password()));
```

Instead of storing:

```text
password123
```

The database stores something similar to:

```text
$2a$10$g7Y...
```

This is a one-way hash.

The original password cannot be recovered.

---

# Login

The login endpoint accepts:

```json
{
    "email": "john@example.com",
    "password": "password123"
}
```

Instead of manually comparing passwords, Spring Security performs the authentication.

```java
Authentication authentication =
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.email(),
            request.password()
        )
    );
```

Spring internally performs:

```text
Load User

↓

Read BCrypt Hash

↓

Compare Password

↓

Authentication Success

↓

Return UserDetails
```

If the password is incorrect, authentication fails immediately.

---

# AuthenticationManager

One of the biggest advantages of Spring Security is that **you never compare passwords yourself**.

Instead:

```java
authenticationManager.authenticate(...)
```

delegates to the configured `AuthenticationProvider`.

In this project:

```text
AuthenticationManager

↓

DaoAuthenticationProvider

↓

UserDetailsService

↓

PasswordEncoder
```

The `DaoAuthenticationProvider` performs the password verification using BCrypt.

---

# UserDetailsService

Spring Security knows nothing about your database.

It only understands `UserDetails`.

Your `UserDetailsService` acts as the bridge.

```text
Database User

↓

CustomUserDetails

↓

Spring Security
```

Your implementation returns:

```java
CustomUserDetails
```

which exposes:

- username
- password
- authorities
- enabled flag

---

# CustomUserDetails

Spring Security authenticates using the `UserDetails` interface.

Your implementation wraps the application's `User` entity.

```java
public class CustomUserDetails implements UserDetails
```

Instead of exposing the database entity directly, Spring interacts only through this interface.

It also provides convenient helper methods like:

```java
getId()

getUser()
```

which are useful while generating JWTs.

---

# Generating the JWT

Once authentication succeeds, a JWT is created.

```text
Authentication Success

↓

CustomUserDetails

↓

JwtService

↓

Generate Token

↓

Return JWT
```

At this stage of the project (Phases 1–3), JWTs are signed using **HS256 (HMAC-SHA256)**.

The token typically contains claims such as:

- Subject (email)
- User ID
- Roles
- Issued At
- Expiration
- Issuer
- Token Type

Conceptually:

```java
subject = user@example.com

roles = ROLE_USER

issuer = spring_security_oidc_m2m

expiration = now + configured duration
```

The resulting token is cryptographically signed using the application's shared secret.

---

# Protecting Endpoints

After login, the client includes the JWT with every request.

```http
Authorization: Bearer eyJhbGciOi...
```

The request flow looks like this:

```mermaid
sequenceDiagram

participant Client
participant JwtAuthenticationFilter
participant JwtService
participant Controller

Client->>JwtAuthenticationFilter: Bearer Token

JwtAuthenticationFilter->>JwtService: Validate JWT

JwtService-->>JwtAuthenticationFilter: Valid

JwtAuthenticationFilter->>Controller: Authenticated Request

Controller-->>Client: Response
```

In Phases 1–3, a custom `JwtAuthenticationFilter` is responsible for:

1. Reading the `Authorization` header
2. Extracting the JWT
3. Validating its signature
4. Loading the corresponding user
5. Populating Spring Security's `SecurityContext`

This custom filter is intentionally implemented to demonstrate how JWT authentication works internally.

> **Note:** In Phase 4, this custom filter is removed entirely and replaced with Spring Security's built-in OAuth2 Resource Server support.

---

# Security Configuration

The application is configured to be completely stateless.

```java
.sessionManagement(session ->
    session.sessionCreationPolicy(
        SessionCreationPolicy.STATELESS
    )
)
```

This tells Spring Security:

- Do not create HTTP sessions
- Do not store authentication state
- Authenticate every request independently using the JWT

Protected routes require authentication:

```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/auth/**").permitAll()
    .anyRequest().authenticated()
)
```

Everything under `/auth/**` is publicly accessible, while every other endpoint requires a valid JWT.

---

# End of Phase 1

At the end of this phase, the system supports:

- ✅ User registration
- ✅ Password hashing with BCrypt
- ✅ Email + Password login
- ✅ JWT generation
- ✅ Stateless authentication
- ✅ Protected REST endpoints

However, there is one important limitation.

Once the JWT expires, the user must log in again to obtain a new one.

The next phase introduces **Refresh Tokens**, allowing short-lived access tokens to be renewed securely without requiring the user to re-enter their credentials.

---

# Phase 2 — Refresh Tokens

## Goal

In Phase 1, users receive a JWT after successfully logging in.

While this works, it introduces a usability problem.

When the JWT expires, the user is immediately logged out and must enter their credentials again.

```text
User logs in

↓

Receives JWT

↓

JWT expires

↓

401 Unauthorized

↓

User must login again
```

This creates a poor user experience.

To solve this, Phase 2 introduces **Refresh Tokens**.

---

# Why not make the JWT live longer?

A common beginner question is:

> "Why not simply make the JWT valid for 30 days?"

Because JWTs are **Bearer Tokens**.

Anyone who possesses a valid JWT can use it until it expires.

Suppose a JWT is stolen.

```text
JWT Lifetime

30 Days
```

The attacker now has **30 days** of unrestricted access.

Instead, production systems typically use:

| Token | Lifetime |
|---------|----------|
| Access Token | Short (5–30 minutes) |
| Refresh Token | Long (Days / Weeks) |

This dramatically reduces the attack window.

---

# Access Token vs Refresh Token

They serve completely different purposes.

| Access Token | Refresh Token |
|--------------|---------------|
| JWT | Random UUID |
| Sent with every API request | Sent only to `/auth/refresh` |
| Short-lived | Long-lived |
| Contains user identity | Contains no user information |
| Self-contained | Stored in database |

One important design decision in this project is:

> **Refresh Tokens are NOT JWTs.**

Instead, they are simply cryptographically random UUIDs.

Example:

```text
8df4f19c-2d72-44cb-b682-c9d7f7b91a92
```

The UUID itself has no meaning.

All information about it lives inside the database.

---

# Why use random UUIDs?

Imagine using JWTs as refresh tokens.

The server cannot revoke them unless it maintains an additional blacklist.

Instead, this project stores refresh tokens in MySQL.

```text
Refresh Token

↓

Lookup Database

↓

Exists?

↓

Not Revoked?

↓

Not Expired?

↓

Issue New JWT
```

This provides complete control over refresh tokens.

---

# Refresh Token Lifecycle

```mermaid
sequenceDiagram

participant Client
participant AuthController
participant Database
participant JwtService

Client->>AuthController: POST /auth/login

AuthController->>JwtService: Generate Access Token

AuthController->>Database: Store Refresh Token(UUID)

Database-->>AuthController: Saved

AuthController-->>Client: Access Token + Refresh Token
```

---

# Database Representation

Each refresh token is stored as a separate database record.

Conceptually:

| Field | Purpose |
|--------|----------|
| refreshToken | Random UUID |
| user | Owner of the token |
| expiresAt | Expiration timestamp |
| revoked | Revocation flag |

This allows the server to invalidate refresh tokens whenever necessary.

---

# Login Flow

After successful authentication:

```text
AuthenticationManager

↓

Authentication Success

↓

Generate Access Token

↓

Generate UUID Refresh Token

↓

Store Refresh Token

↓

Return Both Tokens
```

The response now looks conceptually like:

```json
{
    "accessToken": "...",
    "refreshToken": "...",
    "expiresAt": "..."
}
```

Notice that the refresh token is **generated independently** from the JWT.

```java
String refreshToken = UUID.randomUUID().toString();
```

It is then persisted.

```java
refreshTokenRepository.save(...)
```

---

# Refresh Endpoint

When the access token expires, the client does **not** ask the user to log in again.

Instead, it calls:

```http
POST /auth/refresh
```

with:

```json
{
    "refreshToken": "8df4f19c..."
}
```

---

# Refresh Flow

```mermaid
sequenceDiagram

participant Client
participant AuthController
participant Database
participant JwtService

Client->>AuthController: POST /auth/refresh

AuthController->>Database: Find Refresh Token

Database-->>AuthController: Refresh Token

AuthController->>AuthController: Revoked?

AuthController->>AuthController: Expired?

AuthController->>Database: Mark Old Token Revoked

AuthController->>JwtService: Generate New JWT

AuthController->>Database: Store New Refresh Token

AuthController-->>Client: New Access Token + New Refresh Token
```

---

# Refresh Token Validation

The refresh endpoint performs several checks before issuing a new access token.

### 1. Token Exists

```text
Database Lookup

↓

Found?
```

If the UUID doesn't exist, the request fails immediately.

---

### 2. Revoked?

Every refresh token contains a boolean flag.

```text
revoked = true
```

If the token has already been used or explicitly invalidated, authentication fails.

---

### 3. Expired?

Refresh tokens also have an expiration timestamp.

```text
expiresAt

↓

Current Time

↓

Expired?
```

Expired tokens are rejected and removed.

---

# Refresh Token Rotation

One of the most important security features implemented in this project is **Refresh Token Rotation**.

Instead of reusing the same refresh token forever:

```text
Refresh Token A

↓

Issue JWT

↓

Reuse Refresh Token A

↓

Issue JWT

↓

Reuse Refresh Token A

↓

Issue JWT
```

The project does this:

```text
Refresh Token A

↓

Issue JWT

↓

Revoke A

↓

Generate B

↓

Return B
```

Every successful refresh produces:

- A brand new Access Token
- A brand new Refresh Token

The previous refresh token immediately becomes unusable.

---

# Why rotate refresh tokens?

Suppose an attacker steals a refresh token.

Without rotation:

```text
User

Refresh Token A

↓

Attacker copies A

↓

Both continue using A
```

The server has no way to detect the theft.

With rotation:

```text
User uses A

↓

Server revokes A

↓

Creates B

↓

Attacker tries A

↓

Rejected
```

This dramatically limits the usefulness of stolen refresh tokens.

---

# Refresh Token Revocation

The refresh endpoint explicitly revokes the previous token before generating a new one.

Conceptually:

```java
refreshToken.setRevoked(true);

refreshTokenRepository.save(refreshToken);
```

Only after revocation does the server create another refresh token.

This guarantees that every refresh token is effectively **single-use**.

---

# Complete Authentication Flow

```mermaid
flowchart TD

A[Login]

A --> B[AuthenticationManager]

B --> C[Generate JWT]

C --> D[Generate Refresh Token]

D --> E[Store in Database]

E --> F[Return Both Tokens]

F --> G[JWT Expires]

G --> H["/auth/refresh"]  

H --> I[Lookup Refresh Token]

I --> J{Valid?}

J -->|No| K[401 Unauthorized]

J -->|Yes| L[Revoke Old Token]

L --> M[Generate New JWT]

M --> N[Generate New Refresh Token]

N --> O[Return New Tokens]
```

---

# End of Phase 2

At the end of this phase, the authentication system now supports:

- ✅ User Registration
- ✅ BCrypt Password Hashing
- ✅ JWT Authentication
- ✅ Stateless APIs
- ✅ Refresh Tokens
- ✅ Database-backed Refresh Tokens
- ✅ Refresh Token Rotation
- ✅ Refresh Token Revocation

The system is now much closer to a production-ready authentication server.

However, users can still authenticate only through email and password.

Modern applications often allow users to sign in using existing identity providers such as Google, GitHub, or Microsoft.

The next phase introduces **OpenID Connect (OIDC)**, allowing users to authenticate using their Google account while preserving the existing email/password login flow.

---

# Phase 3 — OpenID Connect (OIDC) Login

## Goal

Up until Phase 2, users could authenticate only using an email address and password stored in our database.

While this works perfectly, modern applications often allow users to sign in using an existing identity provider such as:

- Google
- GitHub
- Microsoft
- Facebook
- Apple

Instead of creating another username and password, users simply click **"Continue with Google"**.

This phase adds **Google Login** using **OpenID Connect (OIDC)** while keeping the existing email/password authentication completely intact.

At the end of this phase, the authentication server supports **both**:

- Local authentication
- Google authentication

---

# OAuth2 vs OpenID Connect

These two terms are often used interchangeably, but they solve different problems.

## OAuth2

OAuth2 is an **authorization framework**.

It answers the question:

> "What is this application allowed to access?"

Example:

```
Spotify wants access to:

✓ Your playlists

✗ Your password
```

OAuth2 is about **permissions**.

---

## OpenID Connect (OIDC)

OIDC is an identity layer built on top of OAuth2.

It answers:

> "Who is this user?"

Instead of only returning an Access Token, Google also returns an **ID Token** containing verified user information such as:

- Email
- Name
- Profile Picture
- Google User ID

This makes OIDC suitable for **authentication**.

---

# Authentication Options

By the end of Phase 3, users have two ways to sign in.

```text
                 User

            Choose Login Method

          /                     \

 Email + Password         Continue with Google

        |                         |

 LOCAL Authentication      Google Authentication

        |                         |

        +------------+------------+

                     |

               Local JWT

                     |

         Protected Endpoints
```

Notice that regardless of how the user authenticates, the application still issues **its own JWT**.

This keeps the rest of the system completely unaware of whether the user logged in locally or through Google.

---

# Why issue our own JWT?

A common beginner question is:

> "Google already gives us a token. Why generate another JWT?"

Because the rest of our application expects **our own token format**.

Our JWT contains application-specific claims such as:

- Internal User ID
- Roles
- Token Type
- Issuer

Google has no knowledge of these values.

Therefore, after Google verifies the user's identity, our server creates its own JWT.

```text
Google

↓

Verifies User

↓

Returns Identity

↓

Application

↓

Creates Local JWT

↓

Client Uses Local JWT
```

From this point onward, every request is authenticated exactly the same way as a local user.

---

# Google Login Flow

```mermaid
sequenceDiagram

participant User
participant Browser
participant AuthServer
participant Google
participant Database
participant JwtService

User->>Browser: Click "Continue with Google"

Browser->>Google: Redirect

Google->>User: Login Screen

User->>Google: Authenticate

Google-->>AuthServer: ID Token

AuthServer->>Database: Find User

alt User Exists
Database-->>AuthServer: Existing User
else First Login
AuthServer->>Database: Create User
end

AuthServer->>JwtService: Generate Local JWT

JwtService-->>Browser: JWT
```

---

# Spring Security OAuth2 Login

Spring Security provides first-class support for OAuth2 and OpenID Connect.

The authentication flow is enabled using:

```java
.oauth2Login(oauth -> oauth
    .userInfoEndpoint(userInfo ->
        userInfo.oidcUserService(customOidcUserService)
    )
    .successHandler(oAuth2AuthenticationSuccessHandler)
)
```

There are two important components:

- `CustomOidcUserService`
- `OAuth2AuthenticationSuccessHandler`

Each has a distinct responsibility.

---

# CustomOidcUserService

Google authenticates the user.

However, our application still needs to decide what to do with that identity.

This responsibility belongs to the `CustomOidcUserService`.

Its job is to:

1. Read the user's identity from Google's ID Token
2. Check if the user already exists locally
3. Create a new user if necessary
4. Return a Spring Security `OidcUser`

Conceptually:

```text
Google User

↓

Extract Email

↓

Lookup Database

↓

Exists?

↓

No

↓

Create LOCAL User Record

↓

Return OidcUser
```

---

# Storing OIDC Users

Instead of creating a separate table for Google users, this project stores every user in the same `users` table.

The only difference is the authentication provider.

```text
users

--------------------------------------------

email

provider

provider_user_id

name

picture
```

The `provider` field identifies how the account was created.

```java
public enum AuthProvider {

    LOCAL,

    GOOGLE,

    GITHUB,

    MICROSOFT

}
```

Examples:

| Email | Provider |
|---------|----------|
| john@gmail.com | LOCAL |
| alice@gmail.com | GOOGLE |

This allows the application to support multiple identity providers without changing the database structure.

---

# Provider User ID

Every Google account has a globally unique identifier.

Instead of relying only on the email address, the application also stores Google's user ID.

```
provider_user_id
```

This prevents ambiguity if additional providers are introduced later.

For example:

```
Google User

↓

provider = GOOGLE

provider_user_id = 10348239847239472
```

---

# Success Handler

Authentication with Google finishes successfully.

Now the client needs a JWT.

This is handled by the `OAuth2AuthenticationSuccessHandler`.

Conceptually it performs:

```text
Google Login Success

↓

Load Local User

↓

Generate JWT

↓

Return JWT
```

This step ensures that **both local users and Google users receive identical JWTs**.

From this point forward, every protected endpoint behaves exactly the same.

---

# Local Users vs Google Users

Although users authenticate differently, they eventually become identical from the application's perspective.

```text
LOCAL User

↓

Generate JWT

↓

Protected API

-------------------------

GOOGLE User

↓

Generate JWT

↓

Protected API
```

Controllers do not need separate logic.

Spring Security sees only a valid JWT.

---

# Why this design?

Imagine if every endpoint had to know whether the user logged in using Google or email/password.

```text
if (googleUser)

else if (localUser)

else if (githubUser)

...
```

The codebase would quickly become difficult to maintain.

Instead, the authentication server converts every successful login into a standard application JWT.

This creates a single authentication model for the rest of the system.

---

# Authentication Timeline

After Phase 3, the complete authentication flow looks like this.

```mermaid
flowchart TD

A[User]

A --> B{Login Method}

B -->|Email & Password| C[AuthenticationManager]

B -->|Google| D[Google OIDC]

C --> E[Generate JWT]

D --> E

E --> F[Client Receives JWT]

F --> G[Protected APIs]
```

---

# End of Phase 3

At the end of this phase, the authentication server now supports:

- ✅ Email & Password Authentication
- ✅ BCrypt Password Hashing
- ✅ JWT Authentication
- ✅ Refresh Tokens
- ✅ Refresh Token Rotation
- ✅ Google Login using OIDC
- ✅ Local and Google users stored in the same database
- ✅ Unified JWT generation for all users

---

# Transition to Phase 4

Everything implemented so far signs JWTs using **HS256 (HMAC-SHA256)**.

```
                Shared Secret

        Auth Server
             │
             │
             ▼
        Sign JWT

             ▲
             │
             │

Verify JWT using
the SAME secret
```

This approach works perfectly while **issuing and verifying JWTs inside the same application**.

That has been the case so far—the authentication server both generated and validated its own tokens while testing protected endpoints within the same project.

However, this model breaks down once authentication is split across multiple microservices.

If another service needs to verify a JWT, it would also need the same secret key.

Sharing the signing secret across multiple services introduces unnecessary security risk.

The next phase replaces HS256 with **RSA (RS256)**, allowing the authentication server to keep the **private key** secret while exposing only the **public key** through a **JWKS endpoint**.

This lays the foundation for secure JWT verification across independent microservices.

---

# Phase 4 — Migrating from HS256 to RS256

## Goal

Until Phase 3, the Authentication Server was responsible for both:

- Issuing JWTs
- Verifying JWTs

Because both operations happened inside the same application, using **HS256 (HMAC-SHA256)** was perfectly acceptable.

However, modern systems rarely consist of a single application.

Instead, authentication is centralized while many independent services consume the issued tokens.

This phase replaces **symmetric cryptography** with **asymmetric cryptography**, allowing downstream services to verify JWTs **without ever possessing the signing key**.

---

# What changes?

Nothing changes for the client.

The login API remains identical.

```http
POST /auth/login
```

The response also remains identical.

```json
{
    "accessToken": "...",
    "refreshToken": "...",
    "expiresAt": "..."
}
```

The only difference is **how the JWT is signed internally**.

---

# Before Phase 4

The Authentication Server signs JWTs using one shared secret.

```text
JWT_SECRET

↓

Sign JWT

↓

Verify JWT
```

Both operations require the exact same secret.

```mermaid
flowchart LR

Secret["Shared Secret"]

Secret --> Sign["Sign JWT"]

Secret --> Verify["Verify JWT"]
```

This is called **Symmetric Cryptography**.

---

# Why is HS256 a problem?

Imagine introducing another microservice.

```
Auth Server

↓

Issues JWT

↓

Protected Service

↓

Needs to verify JWT
```

How can the Protected Service verify the signature?

It must know the secret.

```
JWT_SECRET

↓

Auth Server

↓

Protected Service
```

Now two different services know the signing secret.

Add ten services.

Now ten different applications know the same secret.

If any one of them is compromised, an attacker can generate valid JWTs.

That defeats the entire purpose of centralized authentication.

---

# Asymmetric Cryptography

Instead of one key, RSA uses two completely different keys.

```
Private Key

Public Key
```

These keys have different responsibilities.

| Key | Purpose |
|------|----------|
| Private Key | Sign JWTs |
| Public Key | Verify JWTs |

The public key **cannot** generate valid JWTs.

Only the private key can.

---

# High-Level Architecture

```mermaid
flowchart LR

Private["Private Key"]

Public["Public Key"]

Private --> Sign["Sign JWT"]

Sign --> JWT

JWT --> Verify["Verify JWT"]

Public --> Verify
```

Notice something important.

The verifier never needs the private key.

This is exactly what enables secure microservice architectures.

---

# RSA Key Pair

The Authentication Server now owns an RSA key pair.

```
spring_security_oidc_m2m

src/main/resources

certs

├── private.pem
└── public.pem
```

The private key **never leaves** the Authentication Server.

The public key is safe to distribute.

---

# RSAKeyConfiguration

The project loads both keys during application startup.

Conceptually:

```java
@Bean
RSAPrivateKey privateKey()

@Bean
RSAPublicKey publicKey()
```

These are combined into a `KeyPair`.

```java
@Bean
KeyPair keyPair(...)
```

From this key pair, Spring creates:

- JwtEncoder
- JwtDecoder
- RSAKey
- JWKSource

These beans become the cryptographic engine of the authentication server.

---

# JWT Encoder

Previously, JWT generation looked something like this.

```text
Claims

↓

MACSigner

↓

HS256 JWT
```

Now the flow becomes:

```text
Claims

↓

JwtEncoder

↓

RS256 JWT
```

Spring Security's `NimbusJwtEncoder` handles all low-level signing.

```java
@Bean
JwtEncoder jwtEncoder(...)
```

Your application now focuses only on creating claims.

The framework handles the cryptography.

---

# JWT Decoder

Verification also changes.

Instead of manually verifying signatures, Spring performs verification using the public key.

```java
@Bean
JwtDecoder jwtDecoder(...)
```

Internally, the decoder verifies:

- Signature
- Expiration
- Token structure

before returning a decoded JWT.

---

# Migrating JwtService

One of the biggest changes in this phase is the migration of `JwtService`.

If you compare the implementation, you'll notice two distinct approaches.

---

## Previous Implementation (HS256)

The commented code shows how JWTs were originally created.

Conceptually:

```text
Claims

↓

MACSigner

↓

SignedJWT

↓

Serialize
```

Verification required:

```text
Parse JWT

↓

MACVerifier

↓

Verify Signature

↓

Extract Claims
```

Everything depended on the shared secret.

---

## New Implementation (RS256)

The new implementation is significantly simpler.

```text
JwtClaimsSet

↓

JwtEncoder

↓

RS256 JWT
```

Verification becomes:

```text
JwtDecoder

↓

Verify Signature

↓

Return Jwt
```

Notice that almost all cryptographic code disappears.

Spring Security performs the heavy lifting.

---

# JWT Claims

The claims themselves remain largely unchanged.

A typical user JWT still contains:

```text
issuer

subject

audience

issuedAt

expiresAt

roles

userId

token_type
```

The important difference is that the payload is now signed using **RS256** instead of **HS256**.

---

# Key ID (kid)

Every RSA key receives a unique identifier.

```java
.keyID(UUID.randomUUID().toString())
```

This value becomes the JWT header.

Example:

```json
{
    "alg": "RS256",
    "kid": "3a1ef..."
}
```

The `kid` tells downstream services **which public key** should verify the JWT.

This becomes extremely useful when keys are rotated.

---

# Introducing JWKS

A downstream service still needs the public key.

Instead of manually copying PEM files into every application, the Authentication Server publishes its public key through a **JWKS endpoint**.

```
GET

/auth/.well-known/jwks.json
```

The endpoint returns only the **public** portion of the RSA key.

Never the private key.

Conceptually:

```java
@GetMapping("/.well-known/jwks.json")
```

The response contains information such as:

- Key Type
- Algorithm
- Public Modulus
- Public Exponent
- Key ID

This allows other services to automatically discover the correct public key.

---

# Why JWKS?

Without JWKS:

```
Generate Key

↓

Copy PEM

↓

Commit

↓

Deploy

↓

Repeat
```

Every key rotation would require updating every service manually.

With JWKS:

```
Generate Key

↓

Publish Public Key

↓

Services Download Automatically
```

The authentication server becomes the single source of truth.

---

# Spring Security Configuration

Another major improvement happens inside the security configuration.

Previously, every request passed through a custom filter.

```text
HTTP Request

↓

JwtAuthenticationFilter

↓

JwtService

↓

SecurityContext
```

This filter manually:

- Read the Authorization header
- Parsed the JWT
- Verified the signature
- Loaded the user
- Populated Spring Security

While educational, this duplicates functionality already provided by Spring Security.

---

# OAuth2 Resource Server

Starting with Phase 4, the Authentication Server uses Spring Security's built-in Resource Server support.

```java
.oauth2ResourceServer(oauth2 ->
    oauth2.jwt(...)
)
```

This completely replaces the custom JWT parsing logic.

The framework now:

- Reads the Authorization header
- Validates the JWT
- Verifies the signature
- Checks expiration
- Creates the Authentication object
- Populates the SecurityContext

No custom filter required.

---

# Removing JwtAuthenticationFilter

The project intentionally keeps the old implementation commented.

This serves two purposes.

1. It demonstrates how JWT authentication works internally.
2. It shows how much simpler the application becomes when using Spring Security's native Resource Server support.

In production, the custom filter is no longer necessary.

---

# Authentication Flow after Migration

```mermaid
sequenceDiagram

participant Client
participant AuthServer
participant JwtEncoder
participant PrivateKey

Client->>AuthServer: Login

AuthServer->>JwtEncoder: Build Claims

JwtEncoder->>PrivateKey: Sign JWT

PrivateKey-->>JwtEncoder: RS256 Signature

JwtEncoder-->>Client: JWT
```

Notice that verification is no longer performed here.

The Authentication Server's primary responsibility is now **issuing trusted tokens**.

Verification will soon move into dedicated downstream services.

---

# End of Phase 4

At the end of this phase, the project now supports:

- ✅ Email & Password Authentication
- ✅ Refresh Tokens
- ✅ Google OIDC Login
- ✅ RSA Key Pair
- ✅ RS256 JWTs
- ✅ Spring `JwtEncoder`
- ✅ Spring `JwtDecoder`
- ✅ Key IDs (`kid`)
- ✅ JWKS Endpoint
- ✅ Native OAuth2 Resource Server Support
- ✅ Removal of the custom JWT filter

---

# Transition to Phase 5

Until now, JWTs have still been generated **and verified inside the same application**.

The next step is to separate these responsibilities.

A new application, **`sample_protected_service`**, will be introduced.

Instead of sharing secrets or public key files manually, it will retrieve the Authentication Server's public key directly from the JWKS endpoint and verify incoming JWTs independently.

This marks the beginning of a true microservice architecture, where one service is responsible for **issuing identities** and another is responsible for **trusting and enforcing them**.

---

# Phase 5 — Building a Downstream Resource Server

## Goal

Until now, the Authentication Server has been responsible for both issuing **and** verifying JWTs.

Although this works, it isn't how authentication is implemented in a microservice architecture.

In a production system:

- One service is responsible for **issuing identities**
- Many services are responsible for **verifying identities**

This phase introduces a new application:

```
sample_protected_service
```

Its sole responsibility is to protect APIs by validating JWTs issued by the Authentication Server.

---

# Why another service?

Imagine an e-commerce platform.

```
                 Authentication Server

                    Issues JWT

                        │
                        ▼

        ┌───────────────┼───────────────┐
        │               │               │

 Product Service   Order Service   Payment Service

        │               │               │

      Verify         Verify          Verify

       JWT             JWT             JWT
```

Every service trusts the Authentication Server.

None of them issue tokens.

They only verify them.

This is one of the biggest advantages of OAuth2 Resource Servers.

---

# Updated Architecture

```mermaid
flowchart LR

Client

Auth["spring_security_oidc_m2m"]

Protected["sample_protected_service"]

Client -->|Login| Auth

Auth -->|JWT| Client

Client -->|Bearer JWT| Protected
```

Notice that the Authentication Server is **not involved** after login.

The client talks directly to the downstream service.

---

# What is an OAuth2 Resource Server?

A Resource Server is simply a service that protects resources.

For example:

```
GET /orders

GET /products

GET /profile

POST /payments
```

Before executing the request, it validates the incoming JWT.

If the token is valid:

```
↓

Continue

↓

Controller
```

Otherwise:

```
↓

401 Unauthorized
```

---

# Configuring the Resource Server

Spring Boot makes this surprisingly simple.

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri:
            http://localhost:9090/auth/.well-known/jwks.json
```

This single property tells Spring Security:

> "Whenever you receive a JWT, download the public keys from this endpoint."

That's it.

No PEM files.

No manual parsing.

No custom verification logic.

---

# What happens internally?

This is where the real magic begins.

When the application starts:

```
sample_protected_service

↓

Reads JWKS URI

↓

Creates NimbusJwtDecoder

↓

Application Starts
```

No HTTP request is made yet.

The keys are fetched lazily.

---

# First Incoming Request

Suppose a client calls:

```http
GET /api/user/profile
Authorization: Bearer eyJhbGciOiJSUzI1Ni...
```

Internally Spring performs something very similar to this.

```text
Read Authorization Header

↓

Extract JWT

↓

Read kid from JWT Header

↓

Download JWKS (if necessary)

↓

Find Matching Public Key

↓

Verify Signature

↓

Check Expiration

↓

Create Authentication

↓

Store Authentication
```

Only then is your controller executed.

---

# Behind the Scenes — JWKS Caching

Many beginners assume Spring downloads the JWKS endpoint for every request.

It doesn't.

The process actually looks like this.

```text
First Request

↓

Download JWKS

↓

Cache Keys

↓

Second Request

↓

Use Cache

↓

Third Request

↓

Use Cache
```

Only when necessary (for example after key rotation) does Spring fetch the JWKS again.

This makes JWT verification extremely fast.

---

# Security Configuration

Notice how small the security configuration becomes.

```java
.oauth2ResourceServer(oauth2 ->
    oauth2.jwt(jwt ->
        jwt
            .decoder(targetJwtDecoder())
            .jwtAuthenticationConverter(jwtAuthenticationConverter())
    )
)
```

There is:

- No JWT parsing
- No signature verification code
- No SecurityContext manipulation
- No Authorization header handling

Spring Security performs all of it automatically.

---

# JwtDecoder

The Resource Server creates a decoder using the Authentication Server's JWKS endpoint.

Conceptually:

```java
NimbusJwtDecoder
    .withJwkSetUri(
        "http://localhost:9090/auth/.well-known/jwks.json"
    )
```

Whenever a JWT arrives, this decoder performs:

- Signature Verification
- Expiration Validation
- JWT Structure Validation

before returning a decoded JWT object.

---

# JwtAuthenticationConverter

After a JWT is verified, Spring still needs to answer another question.

> "What authorities should this user have?"

The JWT itself contains claims.

For example:

```json
{
  "roles": [
    "ROLE_USER"
  ]
}
```

Spring doesn't automatically understand custom claims like `roles`.

Your `JwtAuthenticationConverter` bridges that gap.

---

# Mapping Roles

Conceptually, your converter performs:

```text
JWT

↓

roles claim

↓

ROLE_USER

↓

GrantedAuthority

↓

Authentication
```

This allows annotations like:

```java
@PreAuthorize("hasAuthority('ROLE_USER')")
```

to work exactly as they would with traditional Spring Security authentication.

---

# Mapping Scopes

Later in this project, Machine-to-Machine tokens will contain OAuth2 scopes.

Example:

```json
{
    "scp": [
        "internal:read",
        "internal:write"
    ]
}
```

The converter transforms them into:

```
SCOPE_internal:read

SCOPE_internal:write
```

which Spring Security recognizes as authorities.

This is why your converter handles **both**:

- `roles`
- `scp`

instead of only one.

---

# SecurityContext Creation

One of the biggest differences from the earlier phases is that no custom filter manually authenticates users anymore.

Previously:

```text
JWT Filter

↓

Load User

↓

Validate JWT

↓

Create Authentication

↓

Store SecurityContext
```

Now:

```text
OAuth2 Resource Server

↓

JwtDecoder

↓

JwtAuthenticationConverter

↓

JwtAuthenticationToken

↓

SecurityContext
```

Every step is handled by Spring Security.

---

# Accessing JWT Claims

Controllers can access the verified JWT directly.

```java
@AuthenticationPrincipal Jwt jwt
```

This object contains every verified claim.

Examples:

```java
jwt.getSubject()

jwt.getClaimAsString("userId")

jwt.getClaimAsStringList("roles")
```

Notice something important.

The controller never verifies the JWT.

Verification has already happened before the controller is invoked.

---

# Protecting Endpoints

The downstream service contains two different endpoints.

## User Endpoint

```
GET /api/user/profile
```

This endpoint is intended for interactive users.

It requires:

```java
ROLE_USER
```

Conceptually:

```java
@PreAuthorize(
    "hasAuthority('ROLE_USER')"
)
```

Only JWTs issued for authenticated users satisfy this requirement.

---

## Internal Endpoint

```
GET /api/internal/data
```

This endpoint is different.

It is **not** intended for browsers.

It is **not** intended for end users.

Instead, it will eventually be called by another backend service.

Instead of checking roles, it checks OAuth2 scopes.

```java
@PreAuthorize(
    "hasAuthority('SCOPE_internal:write')"
)
```

At this stage of the project, no user JWT contains this scope.

Therefore, users cannot call this endpoint.

It has been intentionally reserved for Phase 6.

---

# Complete Request Flow

```mermaid
sequenceDiagram

participant Client
participant ProtectedService
participant JwtDecoder
participant AuthServer
participant Controller

Client->>ProtectedService: Bearer JWT

ProtectedService->>JwtDecoder: Verify JWT

alt Public Key Not Cached
JwtDecoder->>AuthServer: Download JWKS
AuthServer-->>JwtDecoder: Public Keys
end

JwtDecoder-->>ProtectedService: Valid JWT

ProtectedService->>Controller: Authenticated Request

Controller-->>Client: Response
```

Notice that the Authentication Server is contacted **only if the public keys are required**.

It is **not** contacted for every API request.

---

# End of Phase 5

The project now consists of two independent applications.

```
spring_security_oidc_m2m

↓

Issues JWTs

↓

Publishes JWKS

↓

-------------------------

sample_protected_service

↓

Downloads JWKS

↓

Verifies JWTs

↓

Protects REST APIs
```

At this point the architecture is already suitable for production systems where one central Authentication Server serves many independent Resource Servers.

However, there is still one limitation.

Every JWT currently represents a **human user**.

Microservices also need a secure way to authenticate **themselves** when communicating with each other.

The next phase introduces **Machine-to-Machine (M2M) Authentication**, allowing backend services to obtain their own JWTs without any human user being involved.

---

# Phase 6 — Machine-to-Machine (M2M) Authentication

## Goal

Up until this point, every JWT issued by the Authentication Server represented a **human user**.

For example:

```
John logs in

↓

JWT

↓

Call Protected APIs
```

But what happens when **one microservice needs to call another microservice?**

There is no human user involved.

No browser.

No login screen.

No Google OAuth flow.

Yet the downstream service still needs to know:

> "Who is calling me?"

This is where **Machine-to-Machine (M2M) Authentication** comes into play.

---

# Why not reuse the user's JWT?

Suppose a frontend calls:

```
Order Service
```

The Order Service then calls:

```
Inventory Service
```

Should it simply forward the user's JWT?

```
Frontend

↓

User JWT

↓

Order Service

↓

Inventory Service
```

Sometimes this is the correct approach (known as **Token Relay**).

However, many internal operations are **not triggered by a user**.

Examples include:

- Scheduled jobs
- Batch processing
- Event consumers
- Data synchronization
- Report generation
- Cache warming
- Health monitoring

In these cases, there is **no user identity** to forward.

The calling service needs its own identity.

---

# Introducing Service Identities

Instead of authenticating users, we authenticate **applications**.

Think of it this way.

```
Human Identity

↓

John Doe

---------------------

Service Identity

↓

sample_caller_service
```

Both receive JWTs.

The only difference is **who the subject represents**.

---

# Updated Architecture

```mermaid
flowchart LR

Caller["sample_caller_service"]

Auth["spring_security_oidc_m2m"]

Protected["sample_protected_service"]

Caller -->|Client Credentials| Auth

Auth -->|M2M JWT| Caller

Caller -->|Bearer M2M JWT| Protected
```

Notice that there is still only **one Authentication Server**.

It now issues two different kinds of JWTs.

---

# Two Types of JWTs

After this phase, the Authentication Server can issue:

| Token | Represents |
|--------|------------|
| User JWT | A human user |
| M2M JWT | A backend service |

Although both are JWTs, their claims are intentionally different.

---

# User JWT

A user JWT contains information about a person.

Example claims:

```text
subject = john@example.com

userId = ...

roles = ROLE_USER

token_type = access
```

These tokens are used by browsers and mobile applications.

---

# M2M JWT

A Machine-to-Machine JWT contains information about a service.

Example:

```text
subject = sample_protected_downstream

scp =

internal:read

internal:write

token_type = m2m
```

Notice that there is:

- No email
- No password
- No userId
- No ROLE_USER

Instead, the service receives **OAuth2 scopes**.

---

# Why scopes instead of roles?

Roles typically describe **who you are**.

```
ROLE_ADMIN

ROLE_USER
```

Scopes describe **what you are allowed to do**.

Examples:

```
internal:read

internal:write

payments:create

orders:update
```

Scopes are the standard authorization mechanism for OAuth2.

This is why M2M tokens use:

```
scp
```

instead of

```
roles
```

---

# Client Credentials

Before receiving an M2M JWT, the calling service must identify itself.

In this project, the service sends:

```
clientId

clientSecret
```

Conceptually:

```text
sample_protected_downstream

↓

Client Secret

↓

Authentication Server
```

The Authentication Server validates these credentials before issuing a JWT.

> **Note:** For simplicity, this project validates the client credentials directly inside the controller. In a production system, these credentials would typically be stored in a database, configuration service, or a dedicated OAuth2 Authorization Server.

---

# M2M Token Endpoint

The Authentication Server exposes a dedicated endpoint.

```http
POST /auth/v1/m2m/token
```

Example request:

```
clientId=sample_protected_downstream

clientSecret=************
```

If the credentials are valid, the server responds with:

```json
{
    "access_token": "...",
    "token_type": "Bearer",
    "expires_in": 3600
}
```

This closely resembles the OAuth2 Token Endpoint specification.

---

# Authentication Flow

```mermaid
sequenceDiagram

participant CallerService
participant AuthServer
participant JwtService

CallerService->>AuthServer: POST "/auth/v1/m2m/token"

AuthServer->>AuthServer: Validate Client Credentials

AuthServer->>JwtService: Generate Service JWT

JwtService-->>AuthServer: RS256 JWT

AuthServer-->>CallerService: Access Token
```

Notice that there is **no user authentication** involved.

Only application authentication.

---

# Generating an M2M JWT

The Authentication Server generates a JWT specifically for services.

Conceptually:

```java
generateServiceToken(
    serviceName,
    scopes
)
```

The claims are intentionally different from user tokens.

Instead of:

```text
roles

userId

email
```

the JWT contains:

```text
subject

audience

scp

token_type
```

---

# Audience

User tokens contain:

```text
audience = client-facing-backend
```

Machine-to-Machine tokens contain:

```text
audience = internal-services
```

This separation prevents accidentally using a user JWT where a service JWT is expected.

Different audiences represent different trust boundaries.

---

# Token Type

Every JWT also contains a custom claim.

```
token_type
```

For user authentication:

```text
token_type = access
```

For service authentication:

```text
token_type = m2m
```

Although the downstream service currently authorizes requests using scopes, having an explicit token type makes it easier to distinguish different categories of JWTs and extend the system in the future.

---

# Why RS256 helps here

Imagine every service had the signing secret.

```
Caller Service

↓

Can Generate JWT

↓

Protected Service accepts it
```

That would be disastrous.

Instead:

```
Caller Service

↓

Requests JWT

↓

Authentication Server

↓

Signs JWT

↓

Caller Service

↓

Uses JWT

↓

Protected Service verifies signature
```

Only the Authentication Server possesses the private key.

No other service can forge valid tokens.

---

# Security Model

```mermaid
flowchart TD

A[Caller Service]

A -->|clientId + clientSecret| B[Authentication Server]

B -->|RS256 M2M JWT| A

A -->|Bearer Token| C[Protected Service]

C -->|Verify with JWKS| D[Public Key]
```

Notice that every service has a clearly defined responsibility.

| Service | Responsibility |
|----------|----------------|
| Authentication Server | Authenticate applications and issue JWTs |
| Caller Service | Request and use JWTs |
| Protected Service | Verify JWTs and authorize requests |

---

# Behind the Scenes — One JwtService, Two Token Types

One of the nicest aspects of the project is that **both user tokens and service tokens are generated by the same `JwtService`**.

Instead of duplicating cryptographic logic, the service simply builds different claim sets.

```text
User Login

↓

generateToken()

↓

RS256 JWT

-----------------------

M2M Request

↓

generateServiceToken()

↓

RS256 JWT
```

The signing process is identical.

Only the payload changes.

This keeps the implementation small while supporting multiple authentication models.

---

# End of Phase 6

At this stage, the Authentication Server has evolved into a centralized identity provider capable of issuing:

- ✅ User JWTs
- ✅ Refresh Tokens
- ✅ Google OIDC Logins
- ✅ RS256 JWTs
- ✅ JWKS
- ✅ Machine-to-Machine JWTs

However, one manual step still remains.

A service currently has to **explicitly request** an M2M token before calling another service.

In a real microservice environment, developers shouldn't have to remember this for every outgoing request.

The next phase introduces **`sample_caller_service`**, where an **OpenFeign `RequestInterceptor`** automatically:

1. Obtains an M2M token from the Authentication Server.
2. Caches it until it expires.
3. Refreshes it when necessary.
4. Injects it into every outgoing Feign request automatically.

From the perspective of the calling code, secure service-to-service authentication becomes completely transparent.

---

# Phase 7 — Automatic M2M Token Propagation using OpenFeign

## Goal

By the end of Phase 6, our Authentication Server can successfully issue Machine-to-Machine (M2M) JWTs.

However, the calling service still has to manually:

1. Request a token.
2. Store it.
3. Attach it to every outgoing request.

Imagine having dozens of downstream services.

```text
Service A

↓

Get Token

↓

Call Service B

↓

Get Token

↓

Call Service C

↓

Get Token

↓

Call Service D
```

This quickly becomes repetitive and error-prone.

Instead, we want service-to-service authentication to happen **automatically**.

That is exactly what `sample_caller_service` demonstrates.

---

# Introducing sample_caller_service

The third application in this repository acts as a client.

It communicates with two services.

```text
sample_caller_service

│

├── Authentication Server

└── Protected Service
```

Its responsibilities are:

- Request an M2M JWT
- Cache the JWT
- Refresh it when necessary
- Attach it to outgoing HTTP requests
- Call the downstream service

---

# Final Architecture

```mermaid
flowchart LR

Client

Caller["sample_caller_service"]

Auth["spring_security_oidc_m2m"]

Protected["sample_protected_service"]

Client --> Caller

Caller --> Auth

Caller --> Protected

Protected --> Client
```

Notice that the frontend never communicates with the Authentication Server directly.

Everything happens transparently inside the backend.

---

# Why OpenFeign?

Calling another REST service manually usually involves:

- Building URLs
- Creating HTTP requests
- Adding headers
- Handling responses
- Parsing JSON

OpenFeign removes all of this boilerplate.

Instead of writing HTTP client code, we simply define an interface.

Example:

```java
@FeignClient(
    name = "downstream-client",
    url = "localhost:8080"
)
```

Spring generates the implementation automatically.

---

# Two Feign Clients

The caller service contains two independent clients.

## AuthServiceClient

Responsible for requesting an M2M token.

```text
Caller Service

↓

POST /auth/v1/m2m/token

↓

Authentication Server
```

---

## DownstreamServiceClient

Responsible for calling the protected service.

```text
Caller Service

↓

GET /api/internal/data

↓

Protected Service
```

Neither client contains authentication logic.

That responsibility belongs elsewhere.

---

# RequestInterceptor

This is where everything comes together.

Instead of modifying every Feign client individually, Spring Cloud OpenFeign allows us to intercept **every outgoing request**.

```text
Feign Request

↓

RequestInterceptor

↓

Add Authorization Header

↓

Send Request
```

This is exactly what `FeignM2MTokenInterceptor` does.

---

# High-Level Flow

```mermaid
sequenceDiagram

participant Caller
participant Interceptor
participant AuthServer
participant Protected

Caller->>Interceptor: Outgoing Request

alt Cached Token Valid

Interceptor-->>Caller: Use Cached Token

else Token Missing / Expired

Interceptor->>AuthServer: POST /auth/v1/m2m/token

AuthServer-->>Interceptor: RS256 JWT

end

Interceptor->>Protected: Authorization: Bearer ...

Protected-->>Caller: Response
```

Notice that the controller never requests a token explicitly.

The interceptor does it automatically.

---

# Skipping the Auth Endpoint

The interceptor itself calls the Authentication Server.

If it also attempted to attach an Authorization header to **that** request, an infinite loop would occur.

To prevent this, it simply ignores requests targeting the token endpoint.

Conceptually:

```text
Calling Auth Endpoint?

↓

Yes

↓

Do Nothing

--------------------

No

↓

Attach JWT
```

This tiny check prevents recursive authentication.

---

# Lazy Token Retrieval

The interceptor does **not** request a token during application startup.

Instead, it waits until the first outgoing request.

```text
Application Starts

↓

No Token

↓

First API Call

↓

Request Token

↓

Cache Token

↓

Continue
```

This approach is called **Lazy Initialization**.

It avoids unnecessary authentication requests when the service starts but never actually calls another service.

---

# In-Memory Token Cache

Fetching a new JWT before every request would work...

...but it would also create unnecessary load on the Authentication Server.

Instead, the interceptor caches the token.

```text
Request 1

↓

Fetch Token

↓

Store Token

↓

Requests 2...N

↓

Reuse Token
```

This greatly reduces network traffic.

---

# Expiration Tracking

Alongside the JWT itself, the interceptor stores its expiration time.

Conceptually:

```text
Cached JWT

+

Expiration Timestamp
```

Before every outgoing request it checks:

```text
Current Time

↓

Expired?

↓

Yes

↓

Request New Token

------------

No

↓

Reuse Existing Token
```

---

# Safety Buffer

Notice that the implementation refreshes the token **30 seconds before** it actually expires.

```text
JWT

↓

Expires

↓

30 Seconds Early

↓

Request New Token
```

Why?

Because clocks are never perfectly synchronized.

Network latency also exists.

Refreshing slightly early avoids edge cases where a token expires while the request is still in transit.

This is a common production practice.

---

# Automatic Header Injection

Once a valid JWT is available, the interceptor adds it to the outgoing request.

Every request automatically receives:

```http
Authorization: Bearer eyJhbGciOiJSUzI1Ni...
```

The controller never sees this happening.

Neither do the Feign clients.

Authentication becomes completely transparent.

---

# End-to-End Request Flow

```mermaid
sequenceDiagram

participant Browser

participant Caller

participant Auth

participant Protected

Browser->>Caller: GET /api/downstream

Caller->>Auth: Request M2M Token

Auth-->>Caller: RS256 JWT

Caller->>Protected: Bearer JWT

Protected->>Protected: Verify Signature

Protected-->>Caller: Internal Data

Caller-->>Browser: Response
```

On subsequent requests, the Authentication Server is skipped because the JWT is already cached.

---

# Complete System Architecture

```mermaid
flowchart TB

subgraph Authentication

A["spring_security_oidc_m2m"]

end

subgraph ResourceServer

B["sample_protected_service"]

end

subgraph ClientService

C["sample_caller_service"]

end

User

User -->|Email / Password| A

User -->|Google OIDC| A

A -->|User JWT| User

C -->|clientId + clientSecret| A

A -->|M2M JWT| C

User -->|Bearer User JWT| B

C -->|Bearer M2M JWT| B

B -->|Verify using JWKS| A
```

---

# Complete Authentication Evolution

```mermaid
flowchart TD

P1["Phase 1
Email + Password
JWT (HS256)"]

P2["Phase 2
Refresh Tokens"]

P3["Phase 3
Google OIDC"]

P4["Phase 4
RS256 + JWKS"]

P5["Phase 5
OAuth2 Resource Server"]

P6["Phase 6
Machine-to-Machine JWTs"]

P7["Phase 7
OpenFeign Token Propagation"]

P1 --> P2

P2 --> P3

P3 --> P4

P4 --> P5

P5 --> P6

P6 --> P7
```

---

# What You Learned

By completing all seven phases, you've progressively built a production-style authentication platform covering:

### Authentication

- Email & Password Login
- BCrypt Password Hashing
- JWT Authentication
- Stateless APIs
- Refresh Token Rotation
- Refresh Token Revocation

### Identity Providers

- Google Login using OpenID Connect (OIDC)
- Unified Local JWT generation

### Cryptography

- HS256 (Symmetric Signing)
- RS256 (Asymmetric Signing)
- RSA Key Pairs
- Public vs Private Keys
- Key IDs (`kid`)
- JWKS

### Spring Security

- AuthenticationManager
- UserDetailsService
- PasswordEncoder
- OAuth2 Login
- OAuth2 Resource Server
- JwtEncoder
- JwtDecoder
- JwtAuthenticationConverter
- Method Security (`@PreAuthorize`)

### Microservices

- Dedicated Authentication Server
- Downstream Resource Server
- Machine-to-Machine Authentication
- OAuth2-style Scopes
- OpenFeign
- Request Interceptors
- Automatic Token Propagation
- Token Caching

---

# Possible Future Enhancements

This project intentionally focuses on the authentication fundamentals. A natural next step would be to evolve it further with features commonly found in production systems.

Some ideas include:

- Redis-backed M2M token cache shared across service instances
- Refresh Token reuse detection
- Refresh Token device tracking
- Key rotation with multiple active `kid` values
- Database-backed OAuth2 clients
- Spring Authorization Server
- API Gateway authentication
- Role-Based Access Control (RBAC)
- Attribute-Based Access Control (ABAC)
- Multi-tenancy
- Audit logging
- Distributed tracing
- Rate limiting
- Token introspection
- Token revocation endpoint
- Fine-grained permission model

---

# Conclusion

This repository demonstrates the evolution of an authentication system from a simple email/password login into a modern, microservice-ready identity platform.

Instead of treating authentication as a single feature, each phase introduces one new concept while preserving everything built previously. This incremental approach makes it easier to understand not only **how** each technology works, but also **why** it becomes necessary as the architecture grows.

The final system consists of:

- **`spring_security_oidc_m2m`** — Authentication Server responsible for user authentication, OIDC login, JWT issuance, refresh tokens, RSA key management, JWKS publishing, and Machine-to-Machine token issuance.
- **`sample_protected_service`** — OAuth2 Resource Server responsible for validating JWTs and protecting user and internal APIs.
- **`sample_caller_service`** — Client service demonstrating transparent service-to-service authentication using OpenFeign and automatic M2M token propagation.

Together, these three applications form a complete authentication ecosystem that mirrors many of the architectural patterns used in modern Spring Boot microservice environments.