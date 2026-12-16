package com.example.myapplication.ui.navigation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.R
import com.example.myapplication.data.preferences.UserPreferencesRepository
import com.example.myapplication.data.repository.BibleRepository
import com.example.myapplication.model.BibleVerse
import com.example.myapplication.ui.chapters.ChaptersScreen
import com.example.myapplication.ui.favorites.FavoritesScreen
import com.example.myapplication.ui.favorites.FavoritesViewModel
import com.example.myapplication.ui.home.HomeScreen
import com.example.myapplication.ui.home.HomeViewModel
import com.example.myapplication.ui.reading.ReadingScreen
import com.example.myapplication.ui.reading.ReadingViewModel
import com.example.myapplication.ui.search.SearchScreen
import com.example.myapplication.ui.search.SearchViewModel
import com.example.myapplication.ui.settings.SettingsScreen
import com.example.myapplication.ui.settings.SettingsViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Lire")
    data object Search : Screen("search", "Rechercher")
    data object Favorites : Screen("favorites", "Favoris")
    data object Settings : Screen("settings", "Paramètres")
    data object Chapters : Screen("chapters/{bookId}", "Chapitres") {
        fun createRoute(bookId: Int) = "chapters/$bookId"
    }
    data object Reading : Screen("reading/{bookId}/{chapter}", "Lecture") {
        fun createRoute(bookId: Int, chapter: Int) = "reading/$bookId/$chapter"
    }
}

@Composable
fun BibleNavHost(
    repository: BibleRepository,
    userPreferencesRepository: UserPreferencesRepository,
    fontSizeMultiplier: Float,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val bookmarks by userPreferencesRepository.bookmarksFlow.collectAsState(initial = emptySet())

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(Screen.Home, Screen.Search, Screen.Favorites, Screen.Settings)
    val showBottomBar = currentRoute in listOf(Screen.Home.route, Screen.Search.route, Screen.Favorites.route, Screen.Settings.route)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { screen ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                val icon = when (screen) {
                                    Screen.Home -> if (selected) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
                                    Screen.Search -> if (selected) Icons.Filled.Search else Icons.Outlined.Search
                                    Screen.Favorites -> if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
                                    Screen.Settings -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
                                    else -> Icons.AutoMirrored.Outlined.MenuBook
                                }
                                Icon(imageVector = icon, contentDescription = screen.title)
                            },
                            label = { Text(screen.title) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val viewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(repository, userPreferencesRepository)
                )
                HomeScreen(
                    viewModel = viewModel,
                    onBookClick = { bookId -> navController.navigate(Screen.Chapters.createRoute(bookId)) },
                    onContinueReadingClick = { bookId, chapter ->
                        navController.navigate(Screen.Reading.createRoute(bookId, chapter))
                    },
                    onBookmarkVerseOfDay = { _ ->
                        coroutineScope.launch {
                            val verseId = "1:7:7" // ID du verset du jour
                            userPreferencesRepository.toggleBookmark(verseId)
                        }
                    },
                    onShareVerseOfDay = { verse ->
                        shareText(context, context.getString(verse.text))
                    },
                    onCopyVerseOfDay = { verse ->
                        copyText(context, context.getString(verse.text))
                    },
                    isVerseOfDayBookmarked = "1:7:7" in bookmarks
                )
            }

            composable(
                route = Screen.Chapters.route,
                arguments = listOf(navArgument("bookId") { type = NavType.IntType })
            ) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getInt("bookId") ?: 1
                ChaptersScreen(
                    bookId = bookId,
                    onChapterClick = { bId, chapter ->
                        navController.navigate(Screen.Reading.createRoute(bId, chapter))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Reading.route,
                arguments = listOf(
                    navArgument("bookId") { type = NavType.IntType },
                    navArgument("chapter") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getInt("bookId") ?: 1
                val chapter = backStackEntry.arguments?.getInt("chapter") ?: 1
                val viewModel: ReadingViewModel = viewModel(
                    key = "reading_${bookId}_$chapter",
                    factory = ReadingViewModel.Factory(repository, userPreferencesRepository, bookId, chapter)
                )
                ReadingScreen(
                    viewModel = viewModel,
                    onBookmarkClick = { verse ->
                        coroutineScope.launch { userPreferencesRepository.toggleBookmark(verse.id) }
                    },
                    onShareClick = { verse -> shareVerse(context, verse) },
                    onCopyClick = { verse -> copyVerse(context, verse) },
                    isBookmarked = { verse -> verse.id in bookmarks },
                    onBackClick = { navController.popBackStack() },
                    onSettingsClick = { navController.navigate(Screen.Settings.route) },
                    fontSizeMultiplier = fontSizeMultiplier
                )
            }

            composable(Screen.Search.route) {
                val viewModel: SearchViewModel = viewModel(
                    factory = SearchViewModel.Factory(repository)
                )
                SearchScreen(
                    viewModel = viewModel,
                    onBookmarkClick = { verse ->
                        coroutineScope.launch { userPreferencesRepository.toggleBookmark(verse.id) }
                    },
                    onShareClick = { verse -> shareVerse(context, verse) },
                    onCopyClick = { verse -> copyVerse(context, verse) },
                    isBookmarked = { verse -> verse.id in bookmarks },
                    fontSizeMultiplier = fontSizeMultiplier
                )
            }

            composable(Screen.Favorites.route) {
                val viewModel: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModel.Factory(repository, userPreferencesRepository)
                )
                FavoritesScreen(
                    viewModel = viewModel,
                    onBookmarkClick = { verse ->
                        coroutineScope.launch { userPreferencesRepository.toggleBookmark(verse.id) }
                    },
                    onShareClick = { verse -> shareVerse(context, verse) },
                    onCopyClick = { verse -> copyVerse(context, verse) },
                    fontSizeMultiplier = fontSizeMultiplier
                )
            }

            composable(Screen.Settings.route) {
                val viewModel: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.Factory(userPreferencesRepository)
                )
                SettingsScreen(
                    viewModel = viewModel,
                    onBackClick = null
                )
            }
        }
    }
}

private fun formatBibleVerseForSharing(verse: BibleVerse): String {
    return "« ${verse.text} » — ${verse.bookName} ${verse.chapter}:${verse.verse} (${verse.translation})"
}

private fun shareVerse(context: Context, verse: BibleVerse) {
    shareText(context, formatBibleVerseForSharing(verse))
}

private fun copyVerse(context: Context, verse: BibleVerse) {
    copyText(context, formatBibleVerseForSharing(verse))
}

//Partager un texte
private fun shareText(context: Context, text: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, context.getString(R.string.share_title))
    context.startActivity(shareIntent)
}

//Copier untexte

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(context.getString(R.string.action_copy), text)
    clipboard.setPrimaryClip(clip)
    if (Build.VERSION.SDK_INT < 33) {
        Toast.makeText(context, context.getString(R.string.verse_copied), Toast.LENGTH_SHORT).show()
    }
}
