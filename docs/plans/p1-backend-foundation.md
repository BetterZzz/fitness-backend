# P1 Backend Foundation Implementation Plan

**Goal:** Build the backend foundation for the fitness management system with testable API response contracts, system metadata, permission rules, and lifecycle state machines.

**Tech Stack:** Java 8, Spring Boot 2.7.18, Maven, JUnit 5, MockMvc.

## Scope

- Add a common `ApiResponse<T>` wrapper.
- Add a `/api/system/metadata` endpoint for admin web and miniapp bootstrap data.
- Add role and permission enums matching the OpenSpec backend management needs.
- Add staff permission checking as a pure domain service.
- Add order and member card lifecycle state machines as pure domain services.

## Out Of Scope

- Database schema and persistence.
- Login and JWT authentication.
- Payment and WeChat callbacks.
- Admin web API integration.
- Miniapp API integration.

## Tasks

1. Write controller tests for `/api/system/metadata`.
2. Implement `ApiResponse`, metadata DTOs, service, and controller.
3. Write unit tests for permission checks.
4. Implement role, permission, staff access model, and permission service.
5. Write unit tests for order and card state transitions.
6. Implement order and card status enums plus transition helpers.
7. Run `mvn test` and commit the backend foundation.

