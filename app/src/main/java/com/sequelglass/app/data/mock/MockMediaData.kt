package com.sequelglass.app.data.mock

import com.sequelglass.app.R
import com.sequelglass.app.domain.model.CastMember
import com.sequelglass.app.domain.model.Episode
import com.sequelglass.app.domain.model.MediaCollection
import com.sequelglass.app.domain.model.MediaItem
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.model.PersonProfile
import com.sequelglass.app.domain.model.TrackingStatus
import com.sequelglass.app.domain.model.TrailerExtra
import com.sequelglass.app.domain.model.WatchProvider
import java.time.LocalDate

/**
 * Rich curated mock dataset showcasing all four media categories with realistic
 * episodes, cast/crew, trailers, streaming providers, people profiles, and collections.
 */
object MockMediaData {

    private val today: LocalDate get() = LocalDate.now()

    val providerAppleTv = WatchProvider("appletv", "Apple TV+", "TV+", 0xFF1C1C22)
    val providerNetflix = WatchProvider("netflix", "Netflix", "N", 0xFFE50914)
    val providerMax = WatchProvider("max", "Max", "MAX", 0xFF002BE7)
    val providerImax = WatchProvider("imax", "In Theaters", "IMAX", 0xFF2563EB)
    val providerPs5 = WatchProvider("ps5", "PlayStation 5", "PS5", 0xFF00439C)
    val providerSteam = WatchProvider("steam", "Steam", "PC", 0xFF1B2838)
    val providerSwitch = WatchProvider("switch", "Switch 2", "SW2", 0xFFE60012)
    val providerKindle = WatchProvider("kindle", "Kindle", "KDL", 0xFF15803D)

    val people: List<PersonProfile> = listOf(
        PersonProfile(
            id = "p_clara_vance",
            name = "Clara Vance",
            department = "Actor",
            birthDate = LocalDate.of(1993, 4, 18),
            birthPlace = "Montreal, Quebec, Canada",
            biography = "Clara Vance rose to international acclaim for her grounded performances in prestige science fiction and psychological thrillers. After graduating from the National Theatre School of Canada, she starred in indie festival favorites before anchoring Midnight Protocol and Solaris Drift. Critics praise her quiet intensity and meticulous character preparation across both film and limited television.",
            portraitRes = R.drawable.portrait_actor_1,
            knownForMediaIds = listOf("m_solaris_drift", "s_midnight_protocol", "s_severance_echo", "m_crimson_orbit")
        ),
        PersonProfile(
            id = "p_marcus_hal",
            name = "Marcus Halstead",
            department = "Actor",
            birthDate = LocalDate.of(1986, 11, 2),
            birthPlace = "Bristol, England, UK",
            biography = "Known for magnetic, morally ambiguous leads, Marcus Halstead divides his time between London stage revivals and expansive cinematic productions. He earned two BAFTA nominations prior to joining the ensemble of Midnight Protocol and voicing Commander Reyes in Astral Echoes.",
            portraitRes = R.drawable.portrait_actor_2,
            knownForMediaIds = listOf("s_midnight_protocol", "m_dune_horizon", "g_astral_echoes")
        ),
        PersonProfile(
            id = "p_elena_sato",
            name = "Elena Sato",
            department = "Director & Writer",
            birthDate = LocalDate.of(1984, 7, 29),
            birthPlace = "Kyoto, Japan",
            biography = "Filmmaker and architectural photographer Elena Sato is celebrated for hypnotic wide-format compositions, practical lighting effects, and deeply human sci-fi storytelling. Her feature Solaris Drift swept winter critics' circles.",
            portraitRes = R.drawable.portrait_actor_3,
            knownForMediaIds = listOf("m_solaris_drift", "m_crimson_orbit", "s_velvet_frequency")
        )
    )

    fun seedMediaItems(): List<MediaItem> = listOf(
        // ---------------- MOVIES (Red / Coral) ----------------
        MediaItem(
            id = "m_solaris_drift",
            type = MediaType.MOVIE,
            title = "Solaris Drift",
            subtitle = "IMAX 70mm · Sci-Fi Epic",
            releaseDate = today.minusDays(12),
            contentRating = "PG-13",
            genres = listOf("Sci-Fi", "Drama", "Mystery"),
            statusBadge = "OUT NOW",
            rating = 9.1f,
            synopsis = "When a faint harmonic beacon begins echoing from beneath the obsidian ice of Saturn's outer moon, orbital cartographer Maya Lin leads a fragile three-person descent. Cut off from mission control by ring-storm interference, the crew discovers the signal is not an alien message — it is a timestamped archive of their own future decisions.",
            hasPostCreditsScene = true,
            postCreditsNote = "1 mid-credits scene (stay for ~2 min after main titles)",
            posterRes = R.drawable.poster_solaris_drift,
            backdropRes = R.drawable.poster_solaris_drift,
            trackingStatus = TrackingStatus.IN_PROGRESS,
            isOutNowHighlight = true,
            runtimeOrLength = "2h 28m",
            creator = "Elena Sato",
            providers = listOf(providerImax, providerAppleTv),
            extras = listOf(
                TrailerExtra("tr_1", "Official Theatrical Trailer", "2:34", "dQw4w9WgXcQ", R.drawable.still_trailer_1),
                TrailerExtra("tr_2", "IMAX 70mm Sound Featurette", "4:12", "aqz-KE-bpKQ", R.drawable.still_episode_orbit)
            ),
            cast = listOf(
                CastMember("p_clara_vance", "Clara Vance", "Dr. Maya Lin", R.drawable.portrait_actor_1),
                CastMember("p_marcus_hal", "Marcus Halstead", "Capt. David Mercer", R.drawable.portrait_actor_2),
                CastMember("p_elena_sato", "Elena Sato", "Director", R.drawable.portrait_actor_3)
            )
        ),
        MediaItem(
            id = "m_dune_horizon",
            type = MediaType.MOVIE,
            title = "Eclipse of Aridia",
            subtitle = "Director's Cut · Adventure",
            releaseDate = today.plusDays(26),
            contentRating = "PG-13",
            genres = listOf("Sci-Fi", "Adventure"),
            statusBadge = "UPCOMING",
            rating = 8.7f,
            synopsis = "During the century's longest solar eclipse, rival desert navigators must cross an unmapped glass basin to recover the last working atmospheric condenser before the monsoon winds erase the trail forever.",
            hasPostCreditsScene = false,
            posterRes = R.drawable.poster_dune_horizon,
            backdropRes = R.drawable.poster_dune_horizon,
            trackingStatus = TrackingStatus.WANT,
            isOutNowHighlight = false,
            runtimeOrLength = "2h 16m",
            creator = "Denis Laurent",
            providers = listOf(providerImax, providerMax),
            extras = listOf(
                TrailerExtra("tr_3", "Teaser Trailer", "1:48", "ysz5S6PUM-U", R.drawable.still_trailer_1)
            ),
            cast = listOf(
                CastMember("p_marcus_hal", "Marcus Halstead", "Soren Kade", R.drawable.portrait_actor_2),
                CastMember("p_clara_vance", "Clara Vance", "Amina Ross", R.drawable.portrait_actor_1)
            )
        ),
        MediaItem(
            id = "m_crimson_orbit",
            type = MediaType.MOVIE,
            title = "Crimson Orbit",
            subtitle = "Neo-Noir · Thriller",
            releaseDate = today.minusDays(94),
            contentRating = "R",
            genres = listOf("Thriller", "Sci-Fi"),
            statusBadge = "WATCHED",
            rating = 8.3f,
            synopsis = "A forensic orbital insurer investigates a supposedly routine satellite de-orbit only to uncover a black-market memory vault drifting inside graveyard orbit.",
            hasPostCreditsScene = true,
            postCreditsNote = "Short audio-only sting after final credits",
            posterRes = R.drawable.poster_crimson_orbit,
            backdropRes = R.drawable.poster_crimson_orbit,
            trackingStatus = TrackingStatus.COMPLETED,
            isOutNowHighlight = true,
            runtimeOrLength = "1h 58m",
            creator = "Elena Sato",
            providers = listOf(providerNetflix, providerAppleTv),
            cast = listOf(
                CastMember("p_clara_vance", "Clara Vance", "Tessa Ward", R.drawable.portrait_actor_1),
                CastMember("p_elena_sato", "Elena Sato", "Director", R.drawable.portrait_actor_3)
            )
        ),

        // ---------------- SERIES (Purple / Magenta) ----------------
        MediaItem(
            id = "s_midnight_protocol",
            type = MediaType.SERIES,
            title = "Midnight Protocol",
            subtitle = "2 Seasons · Returning Weekly",
            releaseDate = today.minusDays(4),
            contentRating = "TV-MA",
            genres = listOf("Thriller", "Cyberpunk", "Drama"),
            statusBadge = "RETURNING SERIES",
            rating = 9.0f,
            synopsis = "Beneath rain-soaked neon towers, a burned-out signal analyst tracks an encrypted citywide blackout protocol that predicts violent crimes nine minutes before they happen — and begins sending coordinates tied to her own vanished sister.",
            hasPostCreditsScene = false,
            posterRes = R.drawable.poster_midnight_protocol,
            backdropRes = R.drawable.backdrop_severance_hall,
            trackingStatus = TrackingStatus.IN_PROGRESS,
            isOutNowHighlight = true,
            runtimeOrLength = "1 Season · 10 Episodes",
            creator = "Noah Lindqvist",
            providers = listOf(providerAppleTv, providerNetflix),
            extras = listOf(
                TrailerExtra("tr_s1", "Season 1 Finale Preview", "1:18", "aqz-KE-bpKQ", R.drawable.still_episode_neon),
                TrailerExtra("tr_s2", "Inside the Neon Brutalism", "5:02", "dQw4w9WgXcQ", R.drawable.backdrop_severance_hall)
            ),
            cast = listOf(
                CastMember("p_clara_vance", "Clara Vance", "Nora Mercer", R.drawable.portrait_actor_1),
                CastMember("p_marcus_hal", "Marcus Halstead", "Det. Elias Cross", R.drawable.portrait_actor_2),
                CastMember("p_elena_sato", "Elena Sato", "Ep. Director", R.drawable.portrait_actor_3)
            )
        ),
        MediaItem(
            id = "s_severance_echo",
            type = MediaType.SERIES,
            title = "Glass Corridor",
            subtitle = "2 Seasons · Psychological Sci-Fi",
            releaseDate = today.minusDays(18),
            contentRating = "TV-MA",
            genres = listOf("Sci-Fi", "Mystery", "Drama"),
            statusBadge = "OUT NOW",
            rating = 9.3f,
            synopsis = "Employees at a spotless subterranean design institute voluntarily undergo temporal memory partitioning during work hours. When an unarchived hallway appears on Floor 4, four colleagues begin reconstructing who they really are outside the concrete.",
            hasPostCreditsScene = true,
            postCreditsNote = "Tag scene at the very end of the Season 2 premiere",
            posterRes = R.drawable.poster_severance_poster,
            backdropRes = R.drawable.backdrop_severance_hall,
            trackingStatus = TrackingStatus.IN_PROGRESS,
            isOutNowHighlight = true,
            runtimeOrLength = "2 Seasons · 18 Episodes",
            creator = "Hannah Meyer",
            providers = listOf(providerAppleTv),
            extras = listOf(
                TrailerExtra("tr_gc1", "Official Trailer", "2:21", "ysz5S6PUM-U", R.drawable.backdrop_severance_hall)
            ),
            cast = listOf(
                CastMember("p_clara_vance", "Clara Vance", "Iris Lane", R.drawable.portrait_actor_1),
                CastMember("p_marcus_hal", "Marcus Halstead", "Arthur Penn", R.drawable.portrait_actor_2)
            )
        ),
        MediaItem(
            id = "s_velvet_frequency",
            type = MediaType.SERIES,
            title = "Velvet Frequency",
            subtitle = "Limited Series · Mystery",
            releaseDate = today.plusDays(32),
            contentRating = "TV-14",
            genres = listOf("Mystery", "Music", "Drama"),
            statusBadge = "UPCOMING",
            rating = 8.4f,
            synopsis = "A pirate radio host broadcasting from an abandoned observatory starts receiving live vinyl pressings of songs that haven't been recorded yet.",
            posterRes = R.drawable.poster_velvet_frequency,
            backdropRes = R.drawable.poster_velvet_frequency,
            trackingStatus = TrackingStatus.WANT,
            isOutNowHighlight = false,
            runtimeOrLength = "1 Season · 6 Episodes",
            creator = "Elena Sato",
            providers = listOf(providerMax),
            cast = listOf(
                CastMember("p_elena_sato", "Elena Sato", "Showrunner", R.drawable.portrait_actor_3)
            )
        ),

        // ---------------- GAMES (Blue) ----------------
        MediaItem(
            id = "g_astral_echoes",
            type = MediaType.GAME,
            title = "Astral Echoes",
            subtitle = "Action RPG · Open World",
            releaseDate = today.plusDays(55),
            contentRating = "T",
            genres = listOf("RPG", "Action", "Sci-Fi"),
            statusBadge = "PRE-ORDER",
            rating = 9.4f,
            synopsis = "Sail gliders across a shattered floating archipelago, master kinetic swordplay fueled by gravity crystals, and rebuild forgotten orbital lighthouses in this sweeping single-player action RPG.",
            posterRes = R.drawable.poster_astral_echoes,
            backdropRes = R.drawable.poster_astral_echoes,
            trackingStatus = TrackingStatus.WANT,
            isOutNowHighlight = false,
            runtimeOrLength = "~45 hrs main story",
            creator = "Northstar Interactive",
            providers = listOf(providerPs5, providerSteam),
            extras = listOf(
                TrailerExtra("tr_g1", "Gameplay Reveal Trailer", "3:45", "aqz-KE-bpKQ", R.drawable.still_episode_orbit)
            ),
            cast = listOf(
                CastMember("p_marcus_hal", "Marcus Halstead", "Commander Reyes (Voice)", R.drawable.portrait_actor_2)
            )
        ),
        MediaItem(
            id = "g_neon_circuit",
            type = MediaType.GAME,
            title = "Neon Circuit: Zero",
            subtitle = "Anti-Gravity Racer",
            releaseDate = today.minusDays(8),
            contentRating = "E10+",
            genres = listOf("Racing", "Indie", "Synthwave"),
            statusBadge = "OUT NOW",
            rating = 8.6f,
            synopsis = "Hyper-responsive anti-gravity racing across rain-slicked skyline viaducts with dynamic synth stems that react to every drift boost and slipstream.",
            posterRes = R.drawable.poster_neon_circuit,
            backdropRes = R.drawable.poster_neon_circuit,
            trackingStatus = TrackingStatus.IN_PROGRESS,
            isOutNowHighlight = true,
            runtimeOrLength = "14 hrs campaign + online",
            creator = "Volt & Glass Studio",
            providers = listOf(providerSwitch, providerSteam, providerPs5)
        ),
        MediaItem(
            id = "g_chrono_blade",
            type = MediaType.GAME,
            title = "Chrono Blade IV",
            subtitle = "Tactical Roguelike",
            releaseDate = today.minusDays(140),
            contentRating = "M",
            genres = listOf("Roguelike", "Strategy"),
            statusBadge = "PLAYED",
            rating = 8.9f,
            synopsis = "Bend turn order and rewind enemy projectiles across hand-painted crystal citadels in the sharpest tactical blade-runner yet.",
            posterRes = R.drawable.poster_chrono_blade,
            backdropRes = R.drawable.poster_chrono_blade,
            trackingStatus = TrackingStatus.COMPLETED,
            isOutNowHighlight = false,
            runtimeOrLength = "32 hrs played",
            creator = "Helios Works",
            providers = listOf(providerSwitch, providerSteam)
        ),

        // ---------------- BOOKS (Green) ----------------
        MediaItem(
            id = "b_emerald_atlas",
            type = MediaType.BOOK,
            title = "The Emerald Observatory",
            subtitle = "Hardcover · Literary Fantasy",
            releaseDate = today.minusDays(22),
            contentRating = "YA+",
            genres = listOf("Fantasy", "Literary", "Mystery"),
            statusBadge = "OUT NOW",
            rating = 9.2f,
            synopsis = "High above a drowned valley, an apprentice lens-maker restores a centuries-old brass observatory only to discover its star charts map memories instead of constellations.",
            posterRes = R.drawable.poster_emerald_atlas,
            backdropRes = R.drawable.poster_emerald_atlas,
            trackingStatus = TrackingStatus.IN_PROGRESS,
            isOutNowHighlight = true,
            runtimeOrLength = "418 pages",
            creator = "Sora Takahashi",
            providers = listOf(providerKindle)
        ),
        MediaItem(
            id = "b_glass_garden",
            type = MediaType.BOOK,
            title = "Architecture of Glass",
            subtitle = "Speculative Fiction",
            releaseDate = today.plusDays(41),
            contentRating = "Adult",
            genres = listOf("Sci-Fi", "Speculative"),
            statusBadge = "UPCOMING",
            rating = 8.5f,
            synopsis = "A botanical archivist travels between orbital greenhouse cities documenting the final surviving heirloom seeds before a scheduled solar migration.",
            posterRes = R.drawable.poster_glass_garden,
            backdropRes = R.drawable.poster_glass_garden,
            trackingStatus = TrackingStatus.WANT,
            runtimeOrLength = "356 pages",
            creator = "Mina Kapoor",
            providers = listOf(providerKindle)
        ),
        MediaItem(
            id = "b_silent_archive",
            type = MediaType.BOOK,
            title = "The Silent Cartographer",
            subtitle = "Essays & Folklore",
            releaseDate = today.minusDays(210),
            contentRating = "All Ages",
            genres = listOf("Non-Fiction", "History"),
            statusBadge = "FINISHED",
            rating = 8.8f,
            synopsis = "An evocative journey through forgotten coastal lighthouses, antique star globes, and the quiet craft of mapping vanishing islands.",
            posterRes = R.drawable.poster_silent_archive,
            backdropRes = R.drawable.poster_silent_archive,
            trackingStatus = TrackingStatus.COMPLETED,
            runtimeOrLength = "292 pages",
            creator = "Julian Brooks",
            providers = listOf(providerKindle)
        ),

        // ---------------- UNSAVED SEARCH CATALOG EXTRAS ----------------
        MediaItem(
            id = "m_search_echo_zero",
            type = MediaType.MOVIE,
            title = "Echo Zero",
            subtitle = "Sci-Fi · Theatrical",
            releaseDate = today.plusDays(72),
            contentRating = "PG-13",
            genres = listOf("Sci-Fi", "Action"),
            statusBadge = "UPCOMING",
            rating = 8.1f,
            synopsis = "A deep-sea acoustic engineer picks up a repeating countdown broadcast from the Mariana Trench.",
            posterRes = R.drawable.poster_crimson_orbit,
            backdropRes = R.drawable.poster_crimson_orbit,
            trackingStatus = TrackingStatus.NOT_SAVED,
            runtimeOrLength = "2h 04m",
            creator = "Marcus Reid",
            providers = listOf(providerImax)
        ),
        MediaItem(
            id = "g_search_skyline_drift",
            type = MediaType.GAME,
            title = "Skyline Drift II",
            subtitle = "Indie Adventure",
            releaseDate = today.minusDays(3),
            contentRating = "E",
            genres = listOf("Indie", "Exploration"),
            statusBadge = "OUT NOW",
            rating = 8.8f,
            synopsis = "Pilot a solar airship through serene cloud canyons while solving acoustic wind puzzles.",
            posterRes = R.drawable.poster_astral_echoes,
            backdropRes = R.drawable.poster_astral_echoes,
            trackingStatus = TrackingStatus.NOT_SAVED,
            runtimeOrLength = "10 hrs",
            creator = "Aether Collective",
            providers = listOf(providerSteam, providerSwitch)
        )
    )

    fun seedEpisodes(): List<Episode> = listOf(
        // Midnight Protocol episodes (S1 E9 is next unwatched!)
        Episode("ep_mp_107", "s_midnight_protocol", 1, 7, "Blue Line Static", today.minusDays(25), 52, "Nora decodes the third relay tower and realizes the outage started inside the precinct.", R.drawable.still_episode_neon, true),
        Episode("ep_mp_108", "s_midnight_protocol", 1, 8, "Afterimage", today.minusDays(18), 54, "Cross confronts the former network architect across a flooded transit terminal.", R.drawable.still_episode_neon, true),
        Episode("ep_mp_109", "s_midnight_protocol", 1, 9, "Glass Meridian", today.minusDays(4), 58, "With only nine minutes before the final sweep, Nora enters the cold-storage core to pull the original audio log.", R.drawable.still_episode_neon, false),
        Episode("ep_mp_110", "s_midnight_protocol", 1, 10, "Zero Hour Protocol", today.plusDays(3), 64, "Season Finale. The city awakens to a silent sky as the final broadcast resolves.", R.drawable.backdrop_severance_hall, false),

        // Glass Corridor episodes
        Episode("ep_gc_203", "s_severance_echo", 2, 3, "Hallway C", today.minusDays(19), 49, "The design team uncovers a blueprint dated twelve years before the building broke ground.", R.drawable.backdrop_severance_hall, true),
        Episode("ep_gc_204", "s_severance_echo", 2, 4, "The Soft Partition", today.minusDays(5), 51, "Iris receives an unsigned postcard from her own desk drawer during shift transition.", R.drawable.backdrop_severance_hall, false),
        Episode("ep_gc_205", "s_severance_echo", 2, 5, "Terrazzo Light", today.plusDays(2), 53, "An elevator calibration test accidentally blends two departments for seven minutes.", R.drawable.still_episode_orbit, false)
    )

    fun seedCollections(): List<MediaCollection> = listOf(
        MediaCollection(
            id = "col_nolan_scifi",
            title = "Mind-Bending Sci-Fi",
            category = MediaType.MOVIE,
            mediaIds = listOf("m_solaris_drift", "m_dune_horizon", "m_crimson_orbit")
        ),
        MediaCollection(
            id = "col_prestige_tv",
            title = "Late-Night Prestige",
            category = MediaType.SERIES,
            mediaIds = listOf("s_midnight_protocol", "s_severance_echo", "s_velvet_frequency")
        ),
        MediaCollection(
            id = "col_playstation",
            title = "PlayStation Showcase",
            category = MediaType.GAME,
            mediaIds = listOf("g_astral_echoes", "g_neon_circuit", "g_chrono_blade")
        ),
        MediaCollection(
            id = "col_switch",
            title = "Switch Handheld Picks",
            category = MediaType.GAME,
            mediaIds = listOf("g_neon_circuit", "g_chrono_blade", "g_search_skyline_drift")
        ),
        MediaCollection(
            id = "col_reading",
            title = "Weekend Reading Stack",
            category = MediaType.BOOK,
            mediaIds = listOf("b_emerald_atlas", "b_glass_garden", "b_silent_archive")
        )
    )

    fun richExtrasFor(mediaId: String): MediaItem? = seedMediaItems().find { it.id == mediaId }
}
