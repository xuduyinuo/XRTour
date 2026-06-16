# XRTour Mock Data Design

## Goal

Add richer, repeatable mock data for the current XRTour modules so the public site and admin console have enough content for demonstration, browsing, and basic manual testing.

## Scope

The mock data will cover the modules already present in the system:

- Users
- Categories
- Resource type dictionary
- Cultural tourism resources
- Tourism routes
- Route-resource relationships
- Home carousel
- Home notices

The change will update `docs/sql/schema.sql` and then import the same SQL into the local MySQL `xrtour` database.

## Data Shape

The seed data will grow from the current minimal set to a demo-sized dataset:

- Categories: about 6 active categories.
- Resource types: about 5 active resource types.
- Cultural tourism resources: about 12 to 16 active resources.
- Tourism routes: about 5 to 6 active routes.
- Route-resource relationships: each route links to multiple resources in display order.
- Carousel: about 5 active carousel items.
- Notices: about 4 to 5 active notices.
- Users: add a few ordinary users for admin user-management screens.

## Content Direction

The content will stay consistent with the existing product positioning: XRTour as a cultural tourism resource management system. Mock content will focus on Xianrendong Town, Zhuanghe, Dalian, and related themes:

- Mountains, rivers, wetlands, rural landscapes, and ecological tourism.
- Ethnic culture, folk customs, intangible cultural heritage, and community stories.
- Red tourism, study travel, and family-friendly route planning.
- Seasonal recommendations and suitable crowds for filtering and comparison.

Images will use stable public image URLs, following the existing Unsplash-based approach, so no local asset import is required.

## Implementation Approach

The existing `INSERT ... ON DUPLICATE KEY UPDATE` pattern in `docs/sql/schema.sql` will be preserved. New rows will use fixed ID ranges above the current seed IDs so the script remains repeatable and does not fail when re-run.

Existing core demo accounts and base data will remain intact. The mock data update will enrich the dataset without deleting local user-created rows.

## Validation

After updating the SQL file and importing it locally, validation will include:

- Run the SQL import against the local `xrtour` database.
- Query row counts for all affected tables.
- Hit representative public APIs, including resources, routes, carousels, and notices.
- Confirm the already running frontend can load the enriched data through the existing Vite proxy.

## Out of Scope

- No schema changes.
- No backend or frontend behavior changes.
- No upload-file lifecycle records for external mock images.
- No production data migration script.
