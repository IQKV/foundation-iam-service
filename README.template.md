# Foundation IAM Service

Identity and Access Management microservice for the Key Value Platform. Owns user accounts,
tenant lifecycle, memberships, and RS256 token issuance. Handles the full identity lifecycle —
signup, authentication, token management, tenant provisioning, and brute-force protection.

![CI](https://img.shields.io/github/actions/workflow/status/IQKV/foundation-iam-service/build-maven-project.yml?label=CI)
![License](https://img.shields.io/github/license/IQKV/foundation-iam-service)

---

## What this service does

The IAM service is the identity backbone of the platform. Every user account, tenant
organization, and access token originates here.

**Identity & authentication** — Self-service signup creates a user account and provisions a
new tenant. Users sign in with email and password via a two-step tenant-discovery flow,
or with OAuth2 social login (Google, GitHub, Microsoft), enterprise SSO via tenant-configured
OIDC, or passwordless magic links. RS256-signed access tokens (15 min) and refresh tokens
(7 days) carry the tenant context, authorities, and billing plan code that downstream
services need.

**Token security** — Every token carries a unique JTI checked against a Redis denylist on
each request. Global sign-out invalidates all prior tokens via a `last_global_signout_at`
timestamp. Brute-force protection locks accounts after 5 failed attempts for 15 minutes.
Platform operators can unlock accounts manually.

**Multi-tenancy** — Users are global identities. Tenant isolation is enforced through
membership records that carry per-tenant authorities (`TENANT_OWNER`, `ADMIN`, `MEMBER`).
Tenant owners manage their team — invite, ban, change roles, transfer ownership. Owners can
also configure enterprise SSO per tenant.

**Platform operations** — Platform admins have a separate sign-in flow issuing a
platform-scoped token (null `tenant_id`). From there they manage users, tenants,
invitations, announcements, and audit health notes across the entire platform.

**Teams** — Lightweight collaboration groups within the platform workspace. Team membership
is embedded in the access token (`team_ids` claim) so downstream services can enforce
team-scoped visibility without a cross-service call.

**Real-time & async** — In-app notifications are persisted and pushed over WebSocket
(STOMP/SockJS). Site-wide announcements fan out asynchronously to all users via RabbitMQ.
Transactional emails (verification, password reset, invitations, magic links) are sent via
SMTP or Resend.

**Entitlements** — The `plan_code` JWT claim enables downstream plan-feature enforcement
without an extra API call.

---

## API

Base path: `/api/v1/iam`

All endpoints require a valid RS256 Bearer token unless marked `public`. Tenant-scoped
endpoints additionally require the `X-Tenant-ID` header.

**Auth legend:** `public` = no token · `JWT` = Bearer token · `JWT ROLE` = token with that
authority · `X-Tenant-ID` = 8-char tenant key header

JWKS endpoint (consumed by the gateway): `GET /.well-known/jwks.json`

WebSocket (STOMP/SockJS): connect to `/api/v1/iam/ws`, subscribe to
`/user/{userId}/queue/notifications` or `/topic/announcements`

### Endpoint groups

| Group                                                                                 | Base path                    | Auth                   |
| ------------------------------------------------------------------------------------- | ---------------------------- | ---------------------- |
| [Authentication](./docs/api/README.md#authentication)                                 | `/auth`                      | mixed                  |
| [Magic link](./docs/api/README.md#magic-link-authentication)                          | `/auth/magic-link`           | public                 |
| [OAuth2 / OIDC](./docs/api/README.md#oauth2oidc-authentication)                       | `/auth/oauth2`               | mixed                  |
| [Platform admin account](./docs/api/README.md#platform-admin-account)                 | `/auth/admin/me`             | `PLATFORM_ADMIN`       |
| [User profile](./docs/api/README.md#user-profile)                                     | `/users/me`                  | JWT                    |
| [Password reset](./docs/api/README.md#password-reset)                                 | `/users/password`            | public                 |
| [Email verification](./docs/api/README.md#email-verification)                         | `/users/email`               | public                 |
| [In-app notifications](./docs/api/README.md#in-app-notifications)                     | `/users/notifications`       | JWT                    |
| [Announcements](./docs/api/README.md#announcements-public)                            | `/announcements`             | public                 |
| [Tenant management](./docs/api/README.md#tenant-management)                           | `/tenants`                   | JWT                    |
| [Tenant SSO](./docs/api/README.md#tenant-sso-configuration)                           | `/tenants/sso`               | `TENANT_OWNER`         |
| [Invitations](./docs/api/README.md#invitations-tenant-scoped)                         | `/tenants/{key}/invitations` | `TENANT_OWNER`/`ADMIN` |
| [Teams](./docs/api/README.md#teams)                                                   | `/teams`                     | JWT                    |
| [Team invitations](./docs/api/README.md#team-invitations----apiv1iamteam-invitations) | `/team-invitations`          | mixed                  |
| [Locales](./docs/api/README.md#locales)                                               | `/locales`                   | public                 |
| [Admin — users](./docs/api/README.md#platform-admin--users)                           | `/admin/users`               | `PLATFORM_ADMIN`       |
| [Admin — tenants](./docs/api/README.md#platform-admin--tenants)                       | `/admin/tenants`             | `PLATFORM_ADMIN`       |
| [Admin — invitations](./docs/api/README.md#platform-admin--invitations)               | `/admin/invitations`         | `PLATFORM_ADMIN`       |
| [Admin — announcements](./docs/api/README.md#platform-admin--announcements)           | `/admin/announcements`       | `PLATFORM_ADMIN`       |
| [Admin — health notes](./docs/api/README.md#platform-admin--platform-health-notes)    | `/admin/platform-notes`      | `PLATFORM_ADMIN`       |
| [Admin — OIDC remediation](./docs/api/README.md#platform-admin--oidc)                 | `/admin/oidc/users`          | `PLATFORM_ADMIN`       |

Full endpoint tables with request/response details: [docs/api/README.md](./docs/api/README.md)

---

## Events

The service publishes lifecycle events to RabbitMQ exchange `iqkv.events` (Topic).

| Routing key prefix       | Events                                                                             |
| ------------------------ | ---------------------------------------------------------------------------------- |
| `tenant.*`               | `created`, `provisioned`, `provisioning_failed`, `updated`, `suspended`, `deleted` |
| `user.*`                 | `created`, `updated`, `deleted`, `removed`, `invited`                              |
| `notification.iam.email` | Transactional email + in-app notification + WebSocket push                         |
| `announcement.publish`   | Fan-out to all users in batches + WebSocket broadcast                              |

Failed messages route to `iqkv.dlx` → `iqkv.dlq`.

---

## Tech Stack

- Java 25 / Spring Boot 4.2
- MyBatis + PostgreSQL 17 · Liquibase (system + per-tenant migrations)
- RabbitMQ · Redis · MinIO (S3-compatible)
- JJWT RS256 · Spring Security OAuth2
- ShedLock · Spring WebSocket (STOMP/SockJS)
- Thymeleaf · Micrometer + Prometheus · springdoc-openapi

---

## Quick Start

```bash
git clone https://github.com/IQKV/foundation-iam-service.git
cd foundation-iam-service

pnpm install          # git hooks

cp .env.example .env.local
# Edit .env.local — defaults work for local Docker setup

docker compose up -d  # PostgreSQL, RabbitMQ, Redis, MailHog, MinIO

export $(grep -v '^#' .env.local | xargs)
./mvnw spring-boot:run -Plocal
# → API:      http://localhost:8080
# → Actuator: http://localhost:8081/actuator/health
# → Swagger:  http://localhost:8080/swagger-ui.html
# → MailHog:  http://localhost:8025
# → MinIO:    http://localhost:9001
```

---

## Documentation

- [API Reference](./docs/api/README.md)
- [Architecture Overview](./docs/architecture/README.md)
- [Deployment Guide](./docs/deployment/README.md)
- [Contributing Guidelines](.github/CONTRIBUTING.md)

---

## License

Apache License 2.0 — see [LICENSE](LICENSE).
