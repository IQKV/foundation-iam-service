> ## What is this template all about?
>
> A production-ready starter kit that comes with the routine checks already in place — CI build, commit-message and pull-request title validation, and automated dependency updates. It lets you start from working functionality rather than wiring the basics from scratch.

---

# iQ Key Value IAM Service

Identity and Access Management microservice for the Key Value Platform. Owns user accounts,
tenant lifecycle, memberships, and RS256 token issuance. Handles the full identity lifecycle —
signup, authentication, token management, tenant provisioning, and brute-force protection.

![CI](https://img.shields.io/github/actions/workflow/status/IQKV/foundation-iam-service/build-maven-project.yml?label=CI)
![License](https://img.shields.io/github/license/IQKV/foundation-iam-service)

## Quick Links

- [API Reference](./docs/api/README.md)
- [Architecture Overview](./docs/architecture/README.md)
- [Deployment Guide](./docs/deployment/README.md)
- [Contributing Guidelines](.github/CONTRIBUTING.md)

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

## Prerequisites

- JDK 25 (Eclipse Temurin)
- Maven 3.9+
- Node.js >= 22.15.0 & pnpm >= 10.33.2 (git hooks)
- Docker & Docker Compose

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
# → MinIO:    http://localhost:9001 (admin: iqkv/iqkv_password)
```

## Environment Variables

| Variable                                                | Default                                     | Description                                      |
| ------------------------------------------------------- | ------------------------------------------- | ------------------------------------------------ |
| `ROLLOUT_MODE`                                          | `MULTI_TENANT`                              | Platform mode: `MULTI_TENANT` or `SINGLE_TENANT` |
| `DB_HOST`                                               | `localhost`                                 | PostgreSQL host                                  |
| `DB_PORT`                                               | `5432`                                      | PostgreSQL port                                  |
| `DB_NAME`                                               | `iamservice`                                | Database name                                    |
| `DB_USERNAME`                                           | `svc_iam_dba`                               | Database user                                    |
| `DB_PASSWORD`                                           | `svc_iam_dba`                               | Database password                                |
| `RABBITMQ_HOST`                                         | `localhost`                                 | RabbitMQ host                                    |
| `RABBITMQ_PORT`                                         | `5672`                                      | RabbitMQ AMQP port                               |
| `RABBITMQ_USERNAME`                                     | `svc_iam_rmq`                               | RabbitMQ user                                    |
| `RABBITMQ_PASSWORD`                                     | `svc_iam_rmq`                               | RabbitMQ password                                |
| `REDIS_HOST`                                            | `localhost`                                 | Redis host                                       |
| `REDIS_PORT`                                            | `6379`                                      | Redis port                                       |
| `REDIS_PASSWORD`                                        | _(empty)_                                   | Redis password                                   |
| `REDIS_DATABASE`                                        | `0`                                         | Redis database index                             |
| `REDIS_TIMEOUT`                                         | `PT2S`                                      | Redis operation timeout                          |
| `MAIL_HOST`                                             | `localhost`                                 | SMTP host                                        |
| `MAIL_PORT`                                             | `587`                                       | SMTP port                                        |
| `MAIL_FROM`                                             | `noreply@iqkv.com`                          | Sender address                                   |
| `MAIL_FROM_NAME`                                        | `iQ Key Value`                              | Sender display name                              |
| `MAIL_REPLY_TO`                                         | _(empty)_                                   | Reply-to address                                 |
| `MAIL_PROVIDER`                                         | `smtp`                                      | Email transport: `smtp` or `resend`              |
| `RESEND_API_KEY`                                        | _(empty)_                                   | Resend API key (when `MAIL_PROVIDER=resend`)     |
| `OBJECTSTORAGE_ENDPOINT`                                | `http://localhost:9000`                     | S3-compatible storage endpoint                   |
| `OBJECTSTORAGE_ACCESS_KEY`                              | `iqkv`                                      | S3 access key                                    |
| `OBJECTSTORAGE_SECRET_KEY`                              | `iqkv_password`                             | S3 secret key                                    |
| `OBJECTSTORAGE_BUCKET_NAME`                             | `iam-assets`                                | S3 bucket for avatar uploads                     |
| `OBJECTSTORAGE_REGION`                                  | `us-east-1`                                 | S3 region                                        |
| `OBJECTSTORAGE_SSL`                                     | `false`                                     | Use SSL for S3 connections                       |
| `OBJECTSTORAGE_PUBLIC_ENDPOINT`                         | _(empty)_                                   | Public-facing S3 endpoint (CDN / proxy override) |
| `OBJECTSTORAGE_UPLOAD_MAX_FILE_SIZE_BYTES`              | `5242880`                                   | Max avatar upload size (default 5 MB)            |
| `OBJECTSTORAGE_UPLOAD_PRESIGNED_URL_EXPIRATION_MINUTES` | `60`                                        | Presigned URL lifetime in minutes                |
| `OBJECTSTORAGE_UPLOAD_ALLOWED_MIME_TYPES`               | `image/jpeg,image/png,image/webp,image/gif` | Allowed avatar MIME types                        |
| `JWT_PRIVATE_KEY_PATH`                                  | `classpath:keys/private.pem`                | RS256 private key                                |
| `JWT_PUBLIC_KEY_PATH`                                   | `classpath:keys/public.pem`                 | RS256 public key                                 |
| `APP_BASE_URL`                                          | `http://localhost:3000`                     | Frontend base URL (used in email links)          |
| `OAUTH2_ENABLED_PROVIDERS`                              | `google,github`                             | Enabled built-in OAuth2/OIDC providers           |
| `OAUTH2_BASE_URL`                                       | `http://localhost:8080`                     | Public IAM base URL for OAuth redirect URIs      |
| `OAUTH2_POST_LOGIN_REDIRECT_URI`                        | `http://localhost:3000/auth/callback`       | Frontend callback URI for browser OAuth flows    |
| `OAUTH2_AUTO_LINK_ENABLED`                              | `true`                                      | Allow verified-email auto-linking for OIDC       |
| `OIDC_ENCRYPTION_KEY`                                   | _(empty)_                                   | AES-256-GCM key for tenant OIDC client secrets   |
| `OAUTH2_STATE_TTL`                                      | `PT10M`                                     | Signed OAuth state / PKCE verifier lifetime      |
| `OAUTH2_STATE_TTL_MAX`                                  | `PT15M`                                     | Maximum allowed OAuth state lifetime             |
| `OAUTH2_GOOGLE_CLIENT_ID`                               | _(empty)_                                   | Google OAuth client ID                           |
| `OAUTH2_GOOGLE_CLIENT_SECRET`                           | _(empty)_                                   | Google OAuth client secret                       |
| `OAUTH2_GITHUB_CLIENT_ID`                               | _(empty)_                                   | GitHub OAuth client ID                           |
| `OAUTH2_GITHUB_CLIENT_SECRET`                           | _(empty)_                                   | GitHub OAuth client secret                       |
| `OAUTH2_MICROSOFT_CLIENT_ID`                            | _(empty)_                                   | Microsoft OAuth client ID                        |
| `OAUTH2_MICROSOFT_CLIENT_SECRET`                        | _(empty)_                                   | Microsoft OAuth client secret                    |
| `OAUTH2_MICROSOFT_TENANT_ID`                            | `common`                                    | Microsoft tenant identifier for issuer discovery |
| `INVITATION_TOKEN_TTL`                                  | `PT72H`                                     | Invitation token lifetime (ISO-8601 duration)    |
| `ENABLE_MAGIC_LINK`                                     | `true`                                      | Enable magic link passwordless authentication    |
| `BILLING_SERVICE_URI`                                   | `http://foundation-billing-service`         | Billing service base URL for plan quota checks   |
| `BILLING_PLAN_REFRESH_INTERVAL`                         | `PT10M`                                     | How often the billing plan cache is refreshed    |

> Copy `.env.example` to `.env.local` / `.env.uat` / `.env.prd` and fill in values per environment.

## Maven Commands

```bash
# Build and test (skip Checkstyle during development)
./mvnw clean verify -Dcheckstyle.skip=true

# Run tests only
./mvnw test -Dcheckstyle.skip=true

# Explicit Checkstyle check
./mvnw checkstyle:check

# Coverage report → target/site/jacoco/index.html
./mvnw jacoco:report

# Production build
./mvnw clean package -Pproduction
```

## Docker

```bash
# Infrastructure only (run service from IDE)
docker compose up -d

# Full stack including service container
docker build -t iqkv/foundation-iam-service:latest .
docker compose -f compose.container.yaml up -d
```

## Monitoring

| Endpoint                     | Description                                    |
| ---------------------------- | ---------------------------------------------- |
| `GET /actuator/health`       | Liveness + readiness probes                    |
| `GET /actuator/info`         | Build info + canonical `platform.rollout-mode` |
| `GET /actuator/prometheus`   | Prometheus scrape endpoint                     |
| `GET /swagger-ui.html`       | Swagger UI                                     |
| `GET /.well-known/jwks.json` | Public JWK Set for JWT validation              |

Custom metrics: `iam.auth.outcome`, `iam.auth.duration`, `iam.security.event`,
`iam.user.lifecycle`, `iam.tenant.provisioning`, `iam.messaging.publish`.
Grafana dashboards are in `docker/grafana/provisioning/dashboards/`.

## Project Structure

```
src/main/java/com/iqkv/foundation/iamservice/
├── announcement/      # Site-wide announcements, fan-out, admin + public REST
├── authentication/    # Signin, signup, token refresh, signout, validate
├── ban/               # Ban model and service (global + per-tenant)
├── denylist/          # JTI denylist for token revocation (Redis)
├── email/             # Email verification token + reaper job
├── invitation/        # Token-based invite flow + reaper job
├── locale/            # Supported locales
├── lockout/           # Brute-force login lockout per identity
├── magiclink/         # Magic link passwordless flow + reaper job
├── membership/        # TenantMembership, authorities
├── notification/      # In-app notifications (DB + WebSocket push)
├── oauth2/            # OAuth2/OIDC login, account linking, tenant SSO, admin remediation
├── passwordreset/     # Forgot/reset password flow + reaper job
├── platformadmin/     # Platform operator self-service account
├── platformauthority/ # Platform-level authorities (PLATFORM_ADMIN)
├── platformnote/      # Platform Health Notes (operator-only note-pad)
├── security/          # JWT filter, claim names, JWKS endpoint
├── signup/            # SignupStrategy (multi-tenant / single-tenant)
├── team/              # Teams: CRUD, members, invitations, reaper job
├── tenant/            # Tenant lifecycle, provisioning, bootstrap strategies
├── tenancy/           # MyBatis schema interceptor, TenantContext, Liquibase runner
├── user/              # User profile, admin CRUD
├── shared/            # Common exceptions, utilities, value objects
└── infrastructure/    # Spring config, security, persistence, messaging, metrics
```

> See [AGENTS.md](AGENTS.md) for repository structure, development patterns, and agent guidelines.

---

## License

Apache License 2.0 — see [LICENSE](LICENSE).

## Contributing

[Contributing Guidelines](.github/CONTRIBUTING.md) · [Code of Conduct](.github/CODE_OF_CONDUCT.md)
