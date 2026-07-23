# Authentication

This module implements the foundational authentication layer for the application using stateless JSON Web Tokens (JWT).

At this stage, the system supports:

- User registration
- Email & password authentication
- JWT issuance after successful login
- Stateless authentication for protected endpoints
- Automatic authentication of incoming requests using JWTs

---

# Architecture

```mermaid
flowchart LR

    U[Client]

    subgraph Auth
        R["POST /auth/register"]
        L["POST /auth/login"]
        JWT["JWT Generation"]
    end

    subgraph Protected_API
        F["JWT Authentication Filter"]
        SC["Security Context"]
        C["Protected Controllers"]
    end

    U --> R
    U --> L
    L --> JWT
    JWT --> U

    U -->|Bearer Token| F
    F --> SC
    SC --> C
```

---

# Authentication Flow

```mermaid
sequenceDiagram

    participant Client
    participant Auth API
    participant Authentication Manager
    participant User Details
    participant JWT Service

    Client->>Auth API: POST /auth/login

    Auth API->>Authentication Manager: Authenticate credentials
    Authentication Manager->>User Details: Load user
    Authentication Manager-->>Auth API: Authentication successful

    Auth API->>JWT Service: Generate JWT
    JWT Service-->>Auth API: Signed JWT

    Auth API-->>Client: JWT

    Client->>Auth API: Protected Request (Bearer JWT)

    Auth API->>JWT Service: Validate JWT
    JWT Service-->>Auth API: Valid

    Auth API-->>Client: Protected Resource
```

---

# Features

## User Registration

Supports creation of new users with email and password credentials.

Implementation details can be found in the registration-related controller, service, and persistence classes.

---

## Email & Password Login

Authenticates users using their registered credentials.

Upon successful authentication, the application issues its own JWT which is used for all subsequent requests.

Refer to the authentication controller and authentication service for the implementation.

---

## JWT Generation

After a successful login, a signed JWT is generated and returned to the client.

The token represents the authenticated user and is intended to be supplied as a Bearer token in future requests.

Implementation can be found in:

- `JwtService`
- `JwtServiceImpl`

---

## Stateless Authentication

The application does not maintain HTTP sessions.

Each request is authenticated independently using the JWT supplied in the `Authorization` header.

Spring Security is configured to operate in stateless mode.

Refer to:

- `SecurityConfig`

---

## JWT Authentication Filter

Every protected request passes through a JWT authentication filter.

Its responsibility is to:

- Inspect incoming requests
- Authenticate valid JWTs
- Populate Spring Security's authentication context
- Allow authenticated requests to proceed

Implementation:

- `JwtAuthenticationFilter`

---

## Spring Security Integration

Spring Security protects every endpoint except explicitly exposed public endpoints.

Public endpoints include authentication-related APIs while all remaining endpoints require a valid authenticated user.

Configuration is available in:

- `SecurityConfig`

---

# JWT Lifecycle

```mermaid
flowchart TD

    Login[Successful Login]
    Generate[Generate JWT]
    Client[Client Stores JWT]
    Request[Protected Request]
    Validate[Validate JWT]
    Authenticated[Authenticated Request]

    Login --> Generate
    Generate --> Client
    Client --> Request
    Request --> Validate
    Validate --> Authenticated
```

---

# Project Components

| Component | Responsibility |
|-----------|----------------|
| `User` | Represents an application user |
| `CustomUserDetails` | Spring Security representation of an authenticated user |
| `JwtService` | JWT contract |
| `JwtServiceImpl` | JWT generation and validation |
| `JwtAuthenticationFilter` | Authenticates every incoming JWT |
| `SecurityConfig` | Spring Security configuration |
| `SecurityBeans` | Various security related beans |
| Authentication Controller | Registration and login endpoints |
| Authentication Service | Authentication business logic |

---

# Current Authentication Pipeline

```text
Client
   │
   │ POST /auth/login
   ▼
Authentication
   │
   ▼
JWT Issued
   │
   ▼
Client stores JWT
   │
   ▼
Protected Request
Authorization: Bearer <JWT>
   │
   ▼
JWT Authentication Filter
   │
   ▼
Security Context
   │
   ▼
Protected Endpoint
```

---

# Current Scope

The authentication module currently provides the core building blocks required for secure API authentication.

Implemented capabilities include:

- User registration
- Email & password authentication
- JWT issuance
- Stateless authentication
- Protected endpoints
- Spring Security integration

Future enhancements such as email verification, refresh tokens, OAuth2/OIDC login, role-based authorization, and machine-to-machine authentication can be built on top of this foundation.