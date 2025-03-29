# Gateway Service

The Gateway Service is the centralized entry point for all API traffic in the microservices architecture.
It is implemented using Spring Cloud Gateway with WebFlux and handles routing, JWT-based authorization,
and CORS configuration for cross-origin requests from the frontend.

## Features

- Reverse proxy and route forwarding
- OAuth2 Resource Server using JWT tokens
- CORS enabled for frontend integration
- Supports internal service-to-service authentication via client_credentials

## Configuration Summary

Service Name: gateway  
Port: 8085  
Application Type: Reactive (Spring WebFlux)

### Routes Table

ID                  | Path                    | URI                        | Strip Prefix
------------------- | ----------------------- | -------------------------- | -------------
core-service        | /api/core/**            | http://localhost:8081      | 2
chat-service        | /api/chat/**            | http://localhost:8082      | 2
location-service    | /api/location/**        | http://localhost:8083      | 2
notification-service| /api/notifications/**   | http://localhost:8084      | 2
auth-server         | /auth-server/**         | http://localhost:8090      | 1

## Security Details

JWT validation configured via auth-server:

- Permits unauthenticated access to /api/core/auth/login
- All other endpoints require valid JWT
- CORS configured for frontend

## Internal Authentication

client-id: gateway-service  
client-secret: gateway  
token-uri: http://auth-server/oauth2/token

## Technologies Used

- Spring Boot
- Spring Cloud Gateway
- Spring Security (OAuth2 Resource Server)
- Spring WebFlux
- JWT (Nimbus)

## Maintainer Notes

- All microservices must accept tokens issued by the auth-server
- Keep route mappings synchronized with service endpoints
