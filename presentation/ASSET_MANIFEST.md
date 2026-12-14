# Asset manifest

Genuine assets copied into `presentation/public/brand/`. No logo or icon was redrawn. Paths relative to the repo root.

| presentation file | source path | conversion notes | missing assets |
| --- | --- | --- | --- |
| `brand/welcome_olive_logo.png` | `app/src/main/res/drawable-nodpi/welcome_olive_logo.png` | Byte copy, 512x512 PNG. | none |
| `brand/olive.svg` | `web/public/icons/olive.svg` | Byte copy. | none |
| `brand/olive-512.png`, `brand/olive-192.png` | `web/public/icons/olive-512.png`, `olive-192.png` | Byte copy. | none |
| `brand/ic_game.svg` | `app/src/main/res/drawable/ic_launcher_game_foreground.xml` | Converted 1:1: viewport 108, width/height 108dp to 108px, one path, fillColor kept, pathData unchanged. Well-formed. | none |
| `brand/ic_game_full.svg` | same as above + `mipmap-anydpi/ic_launcher_game.xml` (background `@android:color/white`) | Same path plus a full-viewport white rect (`#FFFFFF`) as the background layer. | none |
| `brand/ic_wear_fitness.svg` | `wear/src/main/res/drawable/ic_watch_fitness.xml` (Wear app icon, label "Olive Fitness") | Converted 1:1: 48 viewport, three paths, fills unchanged. No background colour in source, so no full variant. Well-formed. | none |
| `brand/ic_fitness.svg` | `web/public/icons/fitness.svg` | NOT an Android conversion. The Android fitness launcher is raster (see below), so the existing web SVG is used. Byte copy. | Android-vector source for fitness |
| `brand/ic_news.svg` | `web/public/icons/daily-digest.svg` | NOT an Android conversion. Android news launcher is raster. Byte copy of the Daily Digest web icon. | Android-vector source for news |
| `brand/ic_game_web.svg` | `web/public/icons/game.svg` | Byte copy of the Little Grove web icon (separate from the Android game vector). | none |
| `brand/ic_fitness_launcher_art.png` | `app/src/main/res/drawable-nodpi/fitness_launcher_art.png` | Raster art (1254x1254), the real Android fitness launcher artwork. Not converted: source is a bitmap. Fitness background in source is a gradient (`ic_launcher_fitness_background.xml`, #294A1E / #123418 / #042210), not a colour. | vector form |
| `brand/ic_news_launcher_art.png` | `app/src/main/res/drawable-nodpi/cover_art_news.png` | Raster art 512x512, referenced by `ic_launcher_news_foreground.xml` (inset 16%). Not converted. | vector form |
| `brand/ic_branch_launcher_art.png` | `app/src/main/res/drawable-nodpi/cover_art_branch.png` | Raster art 512x512, referenced by `ic_launcher_branch_foreground.xml`. Not converted. Background is white. | vector form |
| `brand/ic_tree_launcher_art.png` | `app/src/main/res/drawable-nodpi/cover_art_tree.png` | Raster art 512x512, referenced by `ic_launcher_tree_foreground.xml`. Not converted. Background is white. | vector form |
| `brand/ic_fitness_web-512.png` | `web/public/icons/fitness-512.png` | Byte copy. | none |
| `brand/ic_news_web-512.png` | `web/public/icons/daily-digest-512.png` | Byte copy. | none |
| `brand/ic_game_web-512.png` | `web/public/icons/game-512.png` | Byte copy. | none |
| `brand/android-download-qr.svg` | `web/public/android-download-qr.svg` | Byte copy of genuine Android APK download QR code. | none |
| `tour/video/<scene>.{mp4,webm,jpg}` | Generated 16:9 documentary film loops (16 scenes: `advocate`, `kitchen`, `run`, `library`, `tense`, `nightdesk`, `broken`, `chat`, `chat3`, `help`, `street`, `alarm`, `office`, `safe`, `staff`, `dawn`) | Seamless 6s 1280x720 24fps H.264/VP9 background loops + JPEG posters for desktop guided tour; zero brand marks or UI screens. | none |

## Gaps

- Android fitness, news, branch and tree launchers have no vector source. Their foregrounds are bitmap insets, so requested `ic_fitness.svg`, `ic_news.svg`, `ic_branch.svg`, `ic_tree.svg` could not be made as 1:1 conversions. Branch and tree have no SVG at all.
- `ic_launcher_game` has a vector but no activity-alias in the manifest, so it is not a shipped launcher.
- Olive Activity and Olive Vitals (wear labels) have no separate icon files found.
- No brand font files in `app/src/main/res/font`; font stacks are system fonts (see FEATURES.md section 6).

## Verification

Checked 2026-12-04 by the Brand Authenticity Reviewer. Read-only review, no code changed.

- Byte hashes (sha256) of all 17 files in `public/brand/` match their listed sources, including the copies `ic_fitness.svg`, `ic_news.svg`, `ic_game_web.svg` and the four PNG launcher-art files.
- Converted SVGs `ic_game.svg`, `ic_game_full.svg` and `ic_wear_fitness.svg` match their Android source XML: same pathData and fill values in the same order, viewport 108 and 48 unchanged. The only addition is the white background rect in `ic_game_full.svg`, which matches the manifest.
- Every `/brand/`, `/rec/stills/` and `/screens/` reference in `src/film/`, `index.html` and `presenter.html` resolves to a file that exists. Brand files are listed here. Stills are listed in `public/rec/stills/INDEX.md` and `/screens/little-grove.png` is listed in `public/screens/README.md`. This manifest has no entries for `rec/` or `screens/`.
- No references to `public/assets/`. No inline SVG drawing a logo or icon, and no icon-library imports (only `gsap`).
- App names used are all valid. No invented names found.
- Open items: `devices.js` defaults the phone mark to `/brand/olive.svg`, so the Daily Digest, Olive Fitness and Olive Branch phones show the Olive mark. The staff and admin phones show `ic_tree_launcher_art.png`, but no genuine Olive Tree screen exists (`timeline.js` notes no admin session was captured). `ic_branch_launcher_art.png` and `ic_news_launcher_art.png` are in `brand/` but unused. The `public/assets/` copies are not in this manifest and are unreferenced.
