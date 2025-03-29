# infrastructure-starter

The `infrastructure-starter` module serves as the **central dependency point** for including common infrastructure code across all microservices in the system.

This module does **not contain any source code** of its own — instead, it aggregates reusable building blocks from other infrastructure modules via Maven dependencies.

---

## Included Modules

| Module                   | Description                                               |
|--------------------------|-----------------------------------------------------------|
| `infrastructure-autoconfigure` | Auto-configures WebFlux/Servlet security with JWT support |
| `infrastructure-dto`           | Contains shared DTOs used across services (UserDTO, EventDTO, etc.) |
| `infrastructure-request`       | Provides internal token handling and typed REST client factory |

---

### Dependencies

To use it in another microservice:
```
<dependency>  
  <groupId>cz.cvut.fel</groupId>  
  <artifactId>infrastructure-starter</artifactId>  
  <version>0.0.1-SNAPSHOT</version>  
</dependency>  
```
This will transitively include:

- `infrastructure-autoconfigure`
- `infrastructure-dto`
- `infrastructure-request`
- `spring-boot-starter-security`
