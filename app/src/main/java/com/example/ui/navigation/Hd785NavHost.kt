package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.local.TroubleshootingCodeEntity
import com.example.ui.screens.CodeDetailScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.viewmodel.DiagnosticsViewModel

const val ROUTE_SEARCH = "search"
const val ROUTE_SAVED = "saved"
const val ROUTE_GUIDE = "guide"
const val ROUTE_DETAIL = "detail/{codeId}"

private fun detailRoute(codeId: Int): String = "detail/$codeId"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_LEVEL_DESTINATIONS = listOf(
    TopLevelDestination(
        route = ROUTE_SEARCH,
        labelRes = R.string.nav_search,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_search"
    ),
    TopLevelDestination(
        route = ROUTE_SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_saved"
    ),
    TopLevelDestination(
        route = ROUTE_GUIDE,
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_guide"
    )
)

@Composable
fun Hd785AppScaffold(
    viewModel: DiagnosticsViewModel,
    isDark: Boolean
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val searchUiState by viewModel.searchUiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedSeverity by viewModel.selectedSeverity.collectAsStateWithLifecycle()
    val bookmarkedCodes by viewModel.bookmarkedCodes.collectAsStateWithLifecycle()
    val recentCodes by viewModel.recentCodes.collectAsStateWithLifecycle()

    // Used for List-Detail canonical layout on wide/tablet screens (>= 840.dp)
    var tabletSelectedCodeId by rememberSaveable { mutableStateOf<Int?>(null) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp
        val useTwoPane = maxWidth >= 840.dp
        val isDetailRoute = currentRoute?.startsWith("detail/") == true

        val openCodeDetail: (TroubleshootingCodeEntity) -> Unit = { item ->
            viewModel.markViewed(item.id)
            if (useTwoPane) {
                tabletSelectedCodeId = item.id
            } else {
                navController.navigate(detailRoute(item.id))
            }
        }

        val navigateTopLevel: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail && !isDetailRoute) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TOP_LEVEL_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && !isDetailRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TOP_LEVEL_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_SEARCH,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_SEARCH) {
                        if (useTwoPane) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                SearchScreen(
                                    uiState = searchUiState,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    selectedSeverity = selectedSeverity,
                                    isDark = isDark,
                                    selectedCodeId = tabletSelectedCodeId,
                                    onSearchQueryChange = viewModel::onSearchQueryChange,
                                    onPrefixQuickTap = viewModel::onPrefixQuickTap,
                                    onSelectCategory = viewModel::onSelectCategory,
                                    onSelectSeverity = viewModel::onSelectSeverity,
                                    onClearFilters = viewModel::clearFilters,
                                    onToggleTheme = viewModel::toggleTheme,
                                    onCodeClick = openCodeDetail,
                                    onBookmarkToggle = { viewModel.toggleBookmark(it.id, it.isBookmarked) },
                                    modifier = Modifier
                                        .weight(0.46f)
                                        .fillMaxHeight()
                                )
                                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                val detailItem by viewModel
                                    .observeCodeById(tabletSelectedCodeId ?: -1)
                                    .collectAsStateWithLifecycle(initialValue = null)
                                CodeDetailScreen(
                                    codeItem = detailItem,
                                    isDark = isDark,
                                    showBackButton = false,
                                    onBack = {},
                                    onBookmarkToggle = { viewModel.toggleBookmark(it.id, it.isBookmarked) },
                                    onSaveNotes = viewModel::saveTechNotes,
                                    modifier = Modifier
                                        .weight(0.54f)
                                        .fillMaxHeight()
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                SearchScreen(
                                    uiState = searchUiState,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    selectedSeverity = selectedSeverity,
                                    isDark = isDark,
                                    selectedCodeId = null,
                                    onSearchQueryChange = viewModel::onSearchQueryChange,
                                    onPrefixQuickTap = viewModel::onPrefixQuickTap,
                                    onSelectCategory = viewModel::onSelectCategory,
                                    onSelectSeverity = viewModel::onSelectSeverity,
                                    onClearFilters = viewModel::clearFilters,
                                    onToggleTheme = viewModel::toggleTheme,
                                    onCodeClick = openCodeDetail,
                                    onBookmarkToggle = { viewModel.toggleBookmark(it.id, it.isBookmarked) },
                                    modifier = Modifier.widthIn(max = 720.dp)
                                )
                            }
                        }
                    }

                    composable(ROUTE_SAVED) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            SavedScreen(
                                bookmarkedCodes = bookmarkedCodes,
                                recentCodes = recentCodes,
                                isDark = isDark,
                                selectedCodeId = if (useTwoPane) tabletSelectedCodeId else null,
                                onCodeClick = { item ->
                                    viewModel.markViewed(item.id)
                                    if (useTwoPane) {
                                        tabletSelectedCodeId = item.id
                                        navigateTopLevel(ROUTE_SEARCH)
                                    } else {
                                        navController.navigate(detailRoute(item.id))
                                    }
                                },
                                onBookmarkToggle = { viewModel.toggleBookmark(it.id, it.isBookmarked) },
                                onClearRecentHistory = viewModel::clearRecentHistory,
                                modifier = Modifier.widthIn(max = 720.dp)
                            )
                        }
                    }

                    composable(ROUTE_GUIDE) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            GuideScreen(
                                isDark = isDark,
                                onQuickSearchPrefix = { prefix ->
                                    viewModel.clearFilters()
                                    viewModel.onSearchQueryChange(prefix)
                                    navigateTopLevel(ROUTE_SEARCH)
                                },
                                onSelectSystemCategory = { cat ->
                                    viewModel.clearFilters()
                                    viewModel.onSelectCategory(cat)
                                    navigateTopLevel(ROUTE_SEARCH)
                                },
                                modifier = Modifier.widthIn(max = 720.dp)
                            )
                        }
                    }

                    composable(
                        route = ROUTE_DETAIL,
                        arguments = listOf(
                            navArgument("codeId") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val codeId = backStackEntry.arguments?.getInt("codeId") ?: -1
                        val codeItem by viewModel
                            .observeCodeById(codeId)
                            .collectAsStateWithLifecycle(initialValue = null)

                        CodeDetailScreen(
                            codeItem = codeItem,
                            isDark = isDark,
                            showBackButton = true,
                            onBack = { navController.popBackStack() },
                            onBookmarkToggle = { viewModel.toggleBookmark(it.id, it.isBookmarked) },
                            onSaveNotes = viewModel::saveTechNotes
                        )
                    }
                }
            }
        }
    }
}
