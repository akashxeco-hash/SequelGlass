package com.sequelglass.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sequelglass.app.core.designsystem.AmbientGlassBackground
import com.sequelglass.app.core.designsystem.FloatingGlassNavBar
import com.sequelglass.app.core.designsystem.GlassNavTab
import com.sequelglass.app.core.designsystem.ThemeMode
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.domain.repository.MediaRepository
import com.sequelglass.app.ui.screens.category.CategoryScreen
import com.sequelglass.app.ui.screens.category.CategoryViewModel
import com.sequelglass.app.ui.screens.collections.CollectionsScreen
import com.sequelglass.app.ui.screens.collections.CollectionsViewModel
import com.sequelglass.app.ui.screens.detail.MediaDetailScreen
import com.sequelglass.app.ui.screens.detail.MediaDetailViewModel
import com.sequelglass.app.ui.screens.person.PersonDetailScreen
import com.sequelglass.app.ui.screens.person.PersonDetailViewModel
import com.sequelglass.app.ui.screens.saved.SavedScreen
import com.sequelglass.app.ui.screens.saved.SavedViewModel
import com.sequelglass.app.ui.screens.search.SearchScreen
import com.sequelglass.app.ui.screens.search.SearchViewModel
import com.sequelglass.app.ui.screens.settings.SettingsSheet
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

object SequelRoutes {
    const val SAVED = "saved"
    const val COLLECTIONS = "collections"
    const val SEARCH = "search"
    const val CATEGORY = "category/{type}"
    const val DETAIL = "detail/{mediaId}"
    const val PERSON = "person/{personId}"

    fun category(type: MediaType) = "category/${type.name}"
    fun detail(mediaId: String) = "detail/$mediaId"
    fun person(personId: String) = "person/$personId"
}

@Composable
fun SequelNavHost(
    repository: MediaRepository,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: SequelRoutes.SAVED

    val hazeState = remember { HazeState() }
    var showSettings by remember { mutableStateOf(false) }

    val savedListState = rememberLazyListState()
    val collectionsListState = rememberLazyListState()
    val categoryListState = rememberLazyListState()

    val isScrolledCompact by remember(currentRoute) {
        derivedStateOf {
            when {
                currentRoute == SequelRoutes.SAVED ->
                    savedListState.firstVisibleItemIndex > 0 || savedListState.firstVisibleItemScrollOffset > 90
                currentRoute == SequelRoutes.COLLECTIONS ->
                    collectionsListState.firstVisibleItemIndex > 0 || collectionsListState.firstVisibleItemScrollOffset > 90
                currentRoute.startsWith("category/") ->
                    categoryListState.firstVisibleItemIndex > 0 || categoryListState.firstVisibleItemScrollOffset > 90
                else -> false
            }
        }
    }

    val showFloatingNav = currentRoute == SequelRoutes.SAVED ||
        currentRoute == SequelRoutes.COLLECTIONS ||
        currentRoute.startsWith("category/")

    val currentTab = when (currentRoute) {
        SequelRoutes.SAVED -> GlassNavTab.SAVED
        SequelRoutes.COLLECTIONS -> GlassNavTab.COLLECTIONS
        else -> null
    }

    AmbientGlassBackground(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = SequelRoutes.SAVED,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
            ) {
                composable(SequelRoutes.SAVED) {
                    val vm: SavedViewModel = viewModel(factory = SavedViewModel.Factory(repository))
                    SavedScreen(
                        viewModel = vm,
                        listState = savedListState,
                        hazeState = hazeState,
                        onCategoryClick = { navController.navigate(SequelRoutes.category(it)) },
                        onMediaClick = { navController.navigate(SequelRoutes.detail(it)) },
                        onSettingsClick = { showSettings = true }
                    )
                }

                composable(SequelRoutes.COLLECTIONS) {
                    val vm: CollectionsViewModel = viewModel(factory = CollectionsViewModel.Factory(repository))
                    CollectionsScreen(
                        viewModel = vm,
                        listState = collectionsListState,
                        hazeState = hazeState,
                        onMediaClick = { navController.navigate(SequelRoutes.detail(it)) }
                    )
                }

                composable(SequelRoutes.SEARCH) {
                    val vm: SearchViewModel = viewModel(factory = SearchViewModel.Factory(repository))
                    SearchScreen(
                        viewModel = vm,
                        onBackClick = { navController.popBackStack() },
                        onMediaClick = { navController.navigate(SequelRoutes.detail(it)) }
                    )
                }

                composable(
                    route = SequelRoutes.CATEGORY,
                    arguments = listOf(navArgument("type") { type = NavType.StringType })
                ) { entry ->
                    val typeName = entry.arguments?.getString("type") ?: MediaType.SERIES.name
                    val type = runCatching { MediaType.valueOf(typeName) }.getOrDefault(MediaType.SERIES)
                    val vm: CategoryViewModel = viewModel(
                        key = "cat_$typeName",
                        factory = CategoryViewModel.Factory(type, repository)
                    )
                    CategoryScreen(
                        viewModel = vm,
                        listState = categoryListState,
                        hazeState = hazeState,
                        onBackClick = { navController.popBackStack() },
                        onMediaClick = { navController.navigate(SequelRoutes.detail(it)) }
                    )
                }

                composable(
                    route = SequelRoutes.DETAIL,
                    arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
                ) { entry ->
                    val mediaId = entry.arguments?.getString("mediaId") ?: return@composable
                    val vm: MediaDetailViewModel = viewModel(
                        key = "detail_$mediaId",
                        factory = MediaDetailViewModel.Factory(mediaId, repository)
                    )
                    MediaDetailScreen(
                        viewModel = vm,
                        onBackClick = { navController.popBackStack() },
                        onPersonClick = { navController.navigate(SequelRoutes.person(it)) }
                    )
                }

                composable(
                    route = SequelRoutes.PERSON,
                    arguments = listOf(navArgument("personId") { type = NavType.StringType })
                ) { entry ->
                    val personId = entry.arguments?.getString("personId") ?: return@composable
                    val vm: PersonDetailViewModel = viewModel(
                        key = "person_$personId",
                        factory = PersonDetailViewModel.Factory(personId, repository)
                    )
                    PersonDetailScreen(
                        viewModel = vm,
                        onBackClick = { navController.popBackStack() },
                        onMediaClick = { navController.navigate(SequelRoutes.detail(it)) }
                    )
                }
            }

            // Floating iOS 26 Liquid Glass navigation bar with separate Search glass button
            AnimatedVisibility(
                visible = showFloatingNav,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FloatingGlassNavBar(
                    currentTab = currentTab,
                    onTabSelected = { tab ->
                        if (currentRoute != tab.route) {
                            navController.navigate(tab.route) {
                                popUpTo(SequelRoutes.SAVED) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onSearchClick = { navController.navigate(SequelRoutes.SEARCH) },
                    hazeState = hazeState,
                    isCompact = isScrolledCompact
                )
            }
        }
    }

    if (showSettings) {
        SettingsSheet(
            themeMode = themeMode,
            onThemeModeChange = onThemeModeChange,
            onDismiss = { showSettings = false }
        )
    }
}
