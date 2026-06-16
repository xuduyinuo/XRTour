# XRTour Mock Data Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add richer repeatable mock data to the XRTour SQL seed file and import it into the local MySQL database.

**Architecture:** This is a data-only change. `docs/sql/schema.sql` remains the single source of truth for schema and seed data, and the local `xrtour` database is refreshed by importing that same file. Existing `INSERT ... ON DUPLICATE KEY UPDATE` patterns are preserved so repeated imports are safe.

**Tech Stack:** MySQL 8-compatible SQL, Spring Boot public APIs, Vite frontend proxy.

---

## File Structure

- Modify: `docs/sql/schema.sql`
  - Extend existing seed `INSERT` blocks for users, categories, resource types, tour resources, routes, route-resource links, carousel items, and notices.
  - Keep fixed IDs and `ON DUPLICATE KEY UPDATE` behavior.
- No backend Java changes.
- No frontend Vue changes.
- No schema changes.

### Task 1: Expand SQL Seed Data

**Files:**
- Modify: `docs/sql/schema.sql`

- [x] **Step 1: Replace current seed rows with enriched rows**

Edit the seed section beginning at `INSERT INTO xrt_user` and ending at the final `INSERT INTO xrt_notice` block.

Use fixed ID ranges:

```text
Users: 1001-1005
Categories: 2001-2006
Resource types: 2101-2105
Tour resources: 3001-3015
Tour routes: 4001-4006
Route-resource links: 5001-5024
Carousel: 6001-6005
Notices: 7001-7005
```

Keep the existing password hash for all demo users:

```text
$2b$12$gRJVlGn5w0XSDs/zzvkrEuIuTE4uXP.SJUZ1J8VV04Y1ripWkUDD.
```

Keep the existing SQL style:

```sql
INSERT INTO xrt_category (id, name, code, sort, status, remark, create_time, update_time, deleted)
VALUES
  (2001, '自然景观', 'nature', 10, 1, '山水、海岛、地质公园等', NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE update_time = VALUES(update_time);
```

- [x] **Step 2: Validate SQL syntax without importing into a different database**

Run:

```bash
mysql -uroot -p12345678 -D xrtour < docs/sql/schema.sql
```

Expected: command exits with status `0`. MySQL may print the standard command-line password warning.

- [x] **Step 3: Commit the SQL change**

Run:

```bash
git add docs/sql/schema.sql
git commit -m "data: expand mock seed data"
```

Expected: commit succeeds and only `docs/sql/schema.sql` is included.

### Task 2: Verify Local Database Data

**Files:**
- No file changes.

- [x] **Step 1: Query affected table counts**

Run:

```bash
mysql -uroot -p12345678 -D xrtour -e "SELECT 'users' module, COUNT(*) rows_count FROM xrt_user WHERE deleted=0 UNION ALL SELECT 'categories', COUNT(*) FROM xrt_category WHERE deleted=0 UNION ALL SELECT 'resource_types', COUNT(*) FROM xrt_resource_type WHERE deleted=0 UNION ALL SELECT 'resources', COUNT(*) FROM xrt_tour_resource WHERE deleted=0 UNION ALL SELECT 'routes', COUNT(*) FROM xrt_tour_route WHERE deleted=0 UNION ALL SELECT 'route_links', COUNT(*) FROM xrt_route_resource WHERE deleted=0 UNION ALL SELECT 'carousel', COUNT(*) FROM xrt_carousel WHERE deleted=0 UNION ALL SELECT 'notices', COUNT(*) FROM xrt_notice WHERE deleted=0;"
```

Expected active row counts:

```text
users: 5 or more
categories: 6 or more
resource_types: 5 or more
resources: 15 or more
routes: 6 or more
route_links: 24 or more
carousel: 5 or more
notices: 5 or more
```

- [x] **Step 2: Check route-resource relationships**

Run:

```bash
mysql -uroot -p12345678 -D xrtour -e "SELECT r.id, r.name, COUNT(rr.resource_id) resource_count FROM xrt_tour_route r LEFT JOIN xrt_route_resource rr ON rr.route_id = r.id AND rr.deleted = 0 WHERE r.deleted = 0 GROUP BY r.id, r.name ORDER BY r.sort DESC, r.id;"
```

Expected: each seeded route has at least 2 related resources.

### Task 3: Verify Running APIs

**Files:**
- No file changes.

- [x] **Step 1: Check public resources API**

Run:

```bash
curl -sS --max-time 5 "http://localhost:8080/api/public/resources?page=1&pageSize=5" | head -c 800
```

Expected: JSON response with `"code":200` and resource records.

- [x] **Step 2: Check public routes API**

Run:

```bash
curl -sS --max-time 5 "http://localhost:8080/api/public/routes?page=1&pageSize=5" | head -c 800
```

Expected: JSON response with `"code":200` and route records.

- [x] **Step 3: Check carousel and notice APIs**

Run:

```bash
curl -sS --max-time 5 "http://localhost:8080/api/public/carousels" | head -c 800
curl -sS --max-time 5 "http://localhost:8080/api/public/notices" | head -c 800
```

Expected: both responses include `"code":200` and several active records.

- [x] **Step 4: Check frontend dev server still responds**

Run:

```bash
curl -I --max-time 5 http://localhost:5173/
```

Expected: `HTTP/1.1 200 OK`.
