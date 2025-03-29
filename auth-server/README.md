# Auth Server

The **Auth Server** is a dedicated OAuth2 Authorization Server responsible for issuing and validating JWT access tokens across the microservices architecture.

It is built using Spring Authorization Server and supports both:
- User authentication (via credentials delegated to the core-service)
- Internal service authentication (via client_credentials flow)

---

## Overview

The Auth Server performs these key functions:

- Handles all OAuth2-related endpoints (token, authorize, jwks, etc.)
- Issues signed JWT access tokens
- Delegates user credential validation to the core-service
- Supports OIDC (OpenID Connect) scopes
- Provides a custom /login endpoint for username/password login

---

## Technologies

- Spring Authorization Server
- Spring Security
- JWT (Nimbus)
- Spring Boot
- Custom REST-based authentication delegation

---

## Configuration Overview

Service Name: auth-server  
Port: 8090

### Key Components

Component          | Purpose
------------------ | ---------------------------------------------------------------
SecurityConfig     | Sets up the OAuth2 server, token endpoints, and custom login
LoginController    | Custom endpoint to authenticate users via REST call to core-service
CoreAuthClient     | Communicates with core-service to validate credentials and fetch roles
JwtCustomizer      | Adds additional claims (like scopes) to the JWT

---

## Token Endpoints

Standard OAuth2 token endpoints:

- /oauth2/token — Token issuance
- /oauth2/authorize — Authorization endpoint
- /oauth2/jwks — JSON Web Key Set for JWT validation
- /login — Custom login endpoint (username/password)

---

## Client Registrations

Registered clients (in-memory):

- community-app — Authorization Code flow (frontend)
- core-service — Client Credentials flow
- chat-service, notification-service, location-service — Internal service clients

---

## Security Highlights

- Uses RSA key pair to sign JWTs
- Token claims include username, roles, scope
- Tokens validated via JWKS endpoint
- CORS and CSRF settings tailored for stateless auth

---

## Related Services

Service       | Purpose
------------- | --------------------------------------------
core-service  | Validates credentials and returns roles
gateway       | Validates JWTs and routes requests
frontend      | Uses tokens to authenticate user sessions
