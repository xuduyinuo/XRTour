# XRTour Phase 1 Design

## Scope

Build a separated backend and frontend culture-tourism resource management system. Phase 1 includes authentication, role-based access, admin CRUD, public browsing, route-resource binding, logical deletes, file upload to Tencent COS, and a Vue admin/user interface. AI, RAG, knowledge graph, recommendation, payment, mini-program, and multi-tenant features are explicitly out of scope.

## Architecture

- Backend: Spring Boot 3, Java 17, Maven, MyBatis-Plus, MySQL, Spring Security, JWT.
- Frontend: Vue 3, Vite, TypeScript, Pinia, Vue Router, Axios, Element Plus.
- API: REST under `/api`, with `/api/auth`, `/api/public`, and `/api/admin`.
- Auth: one login endpoint returns token, user info, and role. Admin APIs require `ADMIN`; public browsing APIs require no admin role and only expose enabled data.

## Data Model

The operational resource module uses `xrt_tour_resource` with `resource_type` values `SCENIC_SPOT` and `CULTURAL_STORY`. The schema also includes `xrt_scenic_spot` and `xrt_cultural_story` tables to satisfy first-stage domain table requirements and allow later split-domain maintenance without disrupting the unified API.

All business tables include `id`, `create_time`, `update_time`, and `deleted`, and all delete APIs use MyBatis-Plus logical delete.

## Frontend Design

The user portal follows the referenced China tourism news style: blue top navigation, large resource hero area, dense recommendation/list sections, and content-forward cards. The admin side uses an Element Plus shell with sidebar navigation, data tables, dialogs, forms, status switches, pagination, and upload controls.

## Extension Points

AI features can be added later under backend packages `ai`, `rag`, and `recommendation`, with frontend views under `views/ai` or admin configuration under `views/admin/ai`. No current code depends on AI modules.
