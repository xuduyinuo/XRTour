# Map Guide For Resource And Route Detail Pages

## Summary

Add an in-page map guide to the public cultural resource detail page and tour route detail page. The map guide uses existing resource longitude and latitude fields, stays inside the platform, and does not open external navigation apps.

The approved layout is a single-column detail flow. The map guide appears below the title, metadata, and summary, and before the long detail content.

## User Experience

Resource detail page:

```text
Cover image
Title / tags / address / summary
Map guide: one marker for the resource
Detail text / gallery
```

Route detail page:

```text
Cover image
Title / theme / duration / summary
Map guide: numbered resource markers and connecting polyline
Route detail text / included resources
```

The map guide should feel like part of the detail content, not a separate page or sidebar. It should be visible early in the page so visitors can understand where the resource or route is before reading long descriptions.

## Implementation Design

Create a reusable frontend component, tentatively named `MapGuideCard`, using the existing Leaflet dependency.

The component receives a normalized list of guide points:

- `id`
- `name`
- `address`
- `longitude`
- `latitude`
- optional `coverImage`

Behavior:

- With one valid point, render a single marker and center the map on it.
- With multiple valid points, render numbered markers in list order and draw a polyline through them.
- Fit the map bounds to all valid points for route guides.
- Show a station list below the map within the same card for route guides.
- Clicking a station recenters the map on that point.
- If a resource lacks valid coordinates, skip it on the map but keep it visible in the station list with a coordinate-missing hint.
- If all points lack valid coordinates, show an empty state instead of an erroring map.

No backend endpoint changes are required. Resource detail already includes coordinates. Route detail already loads associated resources through `publicRouteResources`.

## Page Integration

Resource detail:

- Insert `MapGuideCard` after the summary and metadata section.
- Pass a single point derived from the current `TourResource`.
- Keep the existing coordinate text in descriptions if present, but the map becomes the primary location affordance.

Route detail:

- Insert `MapGuideCard` after the route summary and before route detail text.
- Pass `resources` returned by `publicRouteResources`.
- Preserve the existing included resources grid below the route detail.

Styling:

- Use a compact card with a fixed map height on desktop and smaller height on mobile.
- Match existing 8px radius, white card surfaces, and blue platform accents.
- Ensure Leaflet CSS is imported once by the component.

## Test Plan

- Run `npm run build`.
- Verify resource detail with valid coordinates shows a single marker.
- Verify route detail with multiple valid resource coordinates shows numbered markers and a connecting line.
- Verify clicking a route station recenters the map.
- Verify resources without coordinates do not break the map.
- Verify all-missing coordinates shows an empty state.
- Verify mobile layout stacks cleanly without horizontal overflow.

## Assumptions

- Use Leaflet and OpenStreetMap tiles already available in the frontend dependency set.
- Do not add external navigation links.
- Do not add or change backend APIs for this feature.
- Use existing longitude and latitude string fields from `TourResource`.
