# infrastructure-request

The `infrastructure-request` module provides a unified, reusable set of utilities for performing HTTP communication
between internal microservices. It is built with a focus on clean, typed REST interactions and consistent response handling
across the application.

---

## Purpose

This module abstracts and standardizes:

- Sending authenticated internal HTTP requests (GET, POST, PUT, DELETE)
- Automatic token management using client_credentials flow
- Handling request success/failure with a uniform ServiceResponse<T> wrapper
- Utility for resolving ParameterizedTypeReference at runtime

---

## Internal Auth Handling

Requests use the client_credentials grant type to obtain tokens from the auth-server.
Configuration is injected via application.yml:

internal.auth:  
client-id: your-service-id  
client-secret: your-service-secret  
token-uri: http://auth-server/oauth2/token

Tokens are cached and refreshed automatically when expired.
