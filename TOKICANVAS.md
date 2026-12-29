# TokiCanvas — Test.1 candidate

TokiCanvas is an independent preview derivative of [Pexiov](https://github.com/Rinrroy/Pexiov), initially prepared from commit `359ec4753eddee079167b1c99654a8855b2224a6`, then rebased by a three-way merge onto fork parent `3b6f9cdb17294d7cb5cce613c8d7935e31f99e4f`. Upstream fixes are retained. It is not affiliated with pixiv. The upstream root AGPL-3.0 license and all original acknowledgements are retained. The bundled renderer retains its own Apache-2.0 license. Any distributed binary must have its corresponding source available under the applicable licenses; this is not a published release.

## First migration pass
- Separate test app identity: `com.ichiyotsu.tokicanvas.test`, label TokiCanvasTest, Test.1 versionCode 1. No upstream signing keys. Original 108dp white adaptive canvas with ~42dp black picture-frame glyph.
- Codesign-style fixed floating title shell and five-destination floating navigation, selected state semantics and actual backdrop blur. The existing SoftGlass renderer provides sampling; remaining NexioUI components continue to function while migrated. Primary chrome: 25% (8dp/21.25%), 50% (16dp/42.5%, default), 75% (24dp/63.75%), and 100% (solid / slight shadow). Other screens retain upstream material behavior until they are explicitly migrated.
- Retain upstream browsing, ranking, illustration/manga/novel readers, normal account login, bookmarks/search/download workflows without importing private Codesign sources, keys, fonts or account records.
- Preview does not download updates from Pexiov, automatically fetch its announcements, or request shared premium sessions. Personal account permissions and normal public search fallback remain in place. No new endpoint or user credentials are supplied.
- Still required: verify compilation, actual phone and tablet appearance, content contrast on artwork backgrounds, search and other secondary pages, full login and network tests using personal account consent, and independent release/update and feedback paths. No claims of runtime validation until measured.

## Reference
PixEz Flutter (GPL-3.0) and its retired native MIT predecessor are useful behavior references, not dependencies copied into this candidate.

Dependency note: upstream pins NexioUI 0.2.2-pexiov1; that artifact returns HTTP 404 and no matching public tag was found. This candidate uses the accessible official NexioUI 0.2.2 release as a build portability trial. Compatibility must be verified before any distribution.

### Codesign floating chrome · TokiMusic 0.2.2 alignment (candidate)

Source of geometry and navigation behavior: TokiMusic tag `0.2.2`, commit
`7f8f3a5def8a1f0a8da84d074fc628172e3f9902`,
`android/app/src/main/java/com/tokimusic/app/ui/components/OverlayHeader.kt`
and `FloatingNavBar.kt`, plus its semantic space tokens. Adapted to Canvas's
five actual destinations and the existing SoftGlass/Nexio backdrop pipeline.
The gallery and tablet rail retain their existing navigation callbacks.

- Fixed top chrome row 64 dp plus status-bar inset exactly once; all title,
  back, search and bookmark capsules 56 dp, 24 dp outer edge and 12 dp gaps.
  Title uses 28 sp bold, single line with ellipsis and 16 dp internal edges.
- Bottom navigation: 72 dp overall from 56 dp items + two 8 dp insets;
  nominal item width 64 dp, constrained by available width. Icons are 24 dp with
  accessible labels and selected semantics. Selection slides as a single
  constant-shape capsule, using the Music 300 ms / 0.15 bounce spring.
- Shared translucent capsules have a restrained 0.5 dp edge highlight; solid
  material keeps its existing faint shadow. Existing reader/detail native
  glass icons retain their own original highlight and press/morph renderer.
- Real-device screenshots and motion acceptance remain necessary.
- Dynamic feed filters now occupy an independently sampled, fixed floating
  band beneath the 64dp title row, with measured first-item list padding.
  Four original categories and conditional second-level categories are
  retained. The reusable chip uses Explore's 48dp minimum height and 18dp
  text padding; the actual list, not an empty layer, provides its backdrop.

### Test.5 — Gaussian chrome and upstream performance

- Shared floating capsules use Android RenderEffect Gaussian blur (16/32/48dp, solid fallback) and directional rim/shadow; no refraction shader in the common chrome. Every progressive page header uses NexioUI’s two-pass Gaussian variant.
- Recommend, ranking, favorites, feed, user and FANBOX category bars are anchored above scrolling content; existing search/follow/feedback overlays share the material. Detail actions share one blurred dock; download, external link, share, optional manga translation and viewer/back-to-top remain distinct.
- Selective upstream [v1.7.0](https://github.com/Rinrroy/Pexiov/releases/tag/v1.7.0) / [v1.7.0.1](https://github.com/Rinrroy/Pexiov/releases/tag/v1.7.0.1) optimizations: animation-frame loop cache, reusable decode buffers, batch content-filter rule snapshots. Retain Canvas 12MiB animation cache budget. The separate NexioUI upgrading and web-cookie/account changes are not imported.
- Deduplicated tag-cover work, global enrichment concurrency cap and gradual LRU eviction; regression tests added. Actual device FPS and power need device benchmarks.

### Test.6 candidate — upstream feature layout and Codesign compact navigation

References: Pexiov v1.7.0 and v1.7.0.1 release source, Codesign Gaussian Dock standard.
- Keep TokiCanvas Gaussian chrome, small semantic titles with the actual work/creator name on a one-line subtitle, and shared secondary/tertiary shells.
- Compact 56dp labeled dock, inset selection, adaptive width and near-critical surrender/recovery. Artwork and novel detail controls share a single capsule. Direct current-page save with long-press selection; reader floating controls sample only the image sibling.
- Search adds four persisted scopes, direct numeric PID, ranking label/original mode fix and date picker dock surrender.
- Public artwork/novel comments and replies get a dedicated Codesign page; writing remains through the authorized official work page.
- Five reader spacing levels and event-driven footer show progress, time, battery.
- Not a full upstream source merge: keep existing login/data authorization, account, server configuration, app identity, and visual brand. New upstream shared-element viewer exit/morph, full in-app comment composer, and follow-novel pagination are separate remaining implementation work. Actual device FPS and visual acceptance require testing.
