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
