# TokiCanvas · Codesign migration candidate

Base: published Test.1. Test.2 is the next test build of this migration. The application ID remains unchanged; the version code increments to 2, and the signed release must use the original Test.1 certificate.

## Design
- Shared controls across app screens: capsule actions and filters, grouped settings and cards, preference rows, input fields, modal controls, dropdowns, switches and toolbar actions. Default spacing is 16dp horizontally with 8dp grouping gaps; cards use the 20dp/8dp shape hierarchy where practical.
- Retain the existing top progressive backdrop blur and SoftGlass renderer, including the material fallback. Keep reader/illustration gestures and image transitions intact; shared dock motion uses a 300ms near-linear easing with responsive state feedback.
- Neutral, contrast-aware light/dark palettes; dynamic color remains optional. Native controls continue to supply semantics and navigation behavior.

The adapters intentionally retain the original rendering infrastructure. Nested dropdowns, modal radius (renderer default), title collapse, and content-specific readers still share upstream rendering behavior. This is a migration candidate, not a claim of exact visual parity with Codesign.

## Functionality
- Illustration, manga and novel recommendation requests are cancellable, deduplicate items and stop repeated/cyclic pagination.
- Malformed responses remain retryable, and failed refreshes retain the prior valid list and cursor.
- Account switch/logout invalidates pending and stale recommendation requests. Existing personal-account permissions are unchanged.
- New unit tests cover cursor cycles/reset, endpoint checks, and malformed response handling.

## Verification gate
Before a signed release: build both variants, run JVM tests, verify the existing app identity and signing continuity; visually verify light/dark rendering, all material levels, 16dp edge alignment, search with IME, details and readers, modal placement, navigation/back and interrupted animations on phone/tablet. Live recommendation/login/bookmark/download checks require a normal personal account. Do not treat unit tests as device or account validation.

Codesign reference: https://github.com/ichiyotsu/Codesign/blob/main/docs/Codesign-Beta-022.md
