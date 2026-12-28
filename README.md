# StayScape

A distributed vacation-rental platform built with **Java 21**, **Spring Boot 4.2 REST**, **Spring Security (OAuth2/JWT)**, **Spring Data JPA**, **Redis**, **Apache Kafka**, **Spring Boot Mail**, **Spring Batch**, **Spring Scheduling**, a **Spring Cloud / WebFlux** gateway, and a **React 19** client.

## Architecture Overview

- `stayscape-gateway` — Spring Cloud Gateway (WebFlux), JWT/OAuth2 resource-server validation, CORS, Redis rate limiting
- `auth-service` — Registration, OAuth2/OIDC login, access/refresh JWT issuance and rotation
- `property-service` — `/api/v1/properties` search, CRUD, DTO validation, Redis caching
- `booking-service` — `/api/v1/bookings` holds, locking against double bookings, `Idempotency-Key`, Outbox pattern, `ProblemDetail` errors
- `batch-notification-service` — Kafka consumers, Spring Boot Mail notifications, `@Scheduled` hold expiry, Spring Batch payout reconciliation
- `stayscape-web` — React 19 + Vite SPA with Axios interceptors and checkout idempotency

## Target Scope (24+ REST Endpoints)

- **Auth (`/api/v1/auth`):** register, login, refresh, logout, me
- **Properties (`/api/v1/properties`):** search/paginate, get by id, create, update, delete, upload images
- **Bookings (`/api/v1/bookings`):** create hold, get by id, my-trips, host-bookings, confirm, cancel
- **Payments (`/api/v1/payments`):** create-order, webhook
- **Reviews (`/api/v1/reviews`):** create, list by property, delete
- **Admin & Jobs (`/api/v1/admin`):** approve property, trigger payout batch job

## Build Status

- [ ] Repository & root `.gitignore` initialized
- [ ] `property-service` skeleton & DB connection
- [ ] `booking-service` locking & concurrency test
- [ ] `auth-service` OAuth2/JWT
- [ ] `stayscape-web` React 19 thin slice
- [ ] `stayscape-gateway` routing & rate limiting
- [ ] Redis caching, Kafka outbox & Spring Mail
- [ ] `@Scheduled` expiry & Spring Batch payouts

## Local Setup

1. Start infrastructure (MySQL or Oracle, Redis, Kafka) using `docker-compose.yml`.
2. Configure local profiles/environment variables without committing secrets.
3. Run services via Maven/Eclipse (`Java 21`, `Spring Boot 4.2.x`) and start `stayscape-web`.
