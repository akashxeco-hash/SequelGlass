# Sequel Glass — Native Android Media Tracker

An all-in-one native Android media tracker (**Movies**, **TV Series**, **Video Games**, and **Books**) inspired by *Sequel • Media Tracker*, crafted with Apple's **iOS 26 Liquid Glass** visual language on top of Kotlin and Jetpack Compose.

## Tech Stack
- **UI & Design System:** Kotlin 2.0.21, Jetpack Compose (Material 3 base), custom iOS 26 Liquid Glass components
- **Liquid Glass Pipeline:**
  - `dev.chrisbanes.haze:haze:1.3.1` & `haze-materials` (real-time `RenderEffect` backdrop blur on API 31+)
  - Custom **AGSL `RuntimeShader`** specular glint & bottom chromatic caustic highlight on API 33+
  - Layered translucent linear gradients and `1.dp` specular edge highlights
  - Scroll-adaptive `FloatingGlassNavBar` pill (`Saved`, `Collections`) + detached circular `Search` glass button
- **Architecture:** MVVM + Clean Architecture (`domain` / `data` / `ui`)
- **Persistence:** Room Database (`SequelDatabase`, `MediaDao`, `EpisodeDao`, `CollectionDao`) seeded with rich mock data
- **Images & Dynamic Color:** Coil + AndroidX `Palette` API (`rememberDominantDarkColor`) with 19 bundled offline cinematic drawables
- **APIs (clean Retrofit interfaces ready for keys):**
  - `TmdbApiService` (Movies, TV, Cast/Crew, Trailers, JustWatch providers)
  - `IgdbApiService` (Video Games via Twitch OAuth Apicalypse)
  - `GoogleBooksApiService` & `OpenLibraryApiService` (Books)
- **Background Alerts:** `WorkManager` (`ReleaseCheckWorker`) scheduled daily for release-day notifications with contextual `POST_NOTIFICATIONS` permission flow
- **Home Screen Widgets:** Jetpack Glance (`CountdownWidget` 2×2, `CountdownWideWidget` 4×2, `WatchNextWidget` 2×2, `OutNowWidget` 4×2)

## Screens Implemented
1. **Saved (Home):** Large header, floating circular Settings glass button, 4 color-coded stacked category cards with fanned 3-poster stacks, plus `Up Next` and `Coming Soon` spotlights.
2. **Category & Up Next:** `OUT NOW` hero pager, horizontal pill filter bar, `Watch Next` episode scroll with `S1 E9` badge and quick-tap circular checkmark, `Upcoming` horizontal scroll with live countdowns.
3. **Media Detail:** Full-bleed hero artwork fading into Palette-extracted dark gradient, floating glass Back & More buttons, rating/content-rating/genre badges, tracking status dropdown pill, `Where to Watch` provider chips, Liquid Glass segmented control (`Details` / `Episodes`), expandable synopsis, post-credits alert, `Extras & Trailers`, and `Cast & Crew` carousel.
4. **Actor / Person Detail:** Blurred portrait backdrop, centered portrait card, age/birthplace metadata, expandable biography, and `Known For` horizontal poster grid.
5. **Unified Search:** Filter pills (`Top Results`, `Movies`, `Series`, `Games`, `Books`), mixed results with color-coded media tags and circular `+` quick-add toggle, floating glass search bar docked above the keyboard (`imePadding()`).
6. **Collections:** User-created lists grouped by category with `+` creation dialog and 3-poster preview strips.
7. **Appearance & Alerts Sheet:** Live `System` / `Light` / `Dark` switcher and WorkManager test alert trigger.

## Opening & Building
Open `/home/antigravity/SequelGlass` in Android Studio Ladybug+ (or build with Gradle 8.8+ and JDK 17/21):
```bash
gradle assembleDebug
```
The compiled debug APK outputs to `app/build/outputs/apk/debug/app-debug.apk`.
