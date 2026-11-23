package com.simak.voenapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.simak.voenapp.ui.components.BottomBarDestination
import com.simak.voenapp.ui.components.VoenBottomBar
import com.simak.voenapp.ui.screens.HomeScreen
import com.simak.voenapp.data.ContentRepository
import com.simak.voenapp.data.BoardStore
import com.simak.voenapp.data.UserPreferencesStore
import com.simak.voenapp.ui.screens.ArticleReaderScreen
import com.simak.voenapp.ui.screens.ContactsScreen
import com.simak.voenapp.ui.screens.OnboardingScreen
import com.simak.voenapp.ui.screens.NotesScreen
import com.simak.voenapp.ui.screens.PlaceholderScreen
import com.simak.voenapp.ui.screens.ProfileScreen
import com.simak.voenapp.ui.screens.SearchScreen
import com.simak.voenapp.ui.screens.SectionsScreen

private object Routes {
    const val onboarding = "onboarding"
    const val home = "home"
    const val sections = "sections"
    const val search = "search"
    const val profile = "profile"
    const val notes = "notes"
    const val article = "article/{articleId}"
    const val contacts = "contacts"
}

private val bottomDestinations = listOf(
    BottomBarDestination(Routes.home, "Главная", Icons.Outlined.Home),
    BottomBarDestination(Routes.sections, "Разделы", Icons.Outlined.GridView),
    BottomBarDestination(Routes.search, "Поиск", Icons.Outlined.Search),
    BottomBarDestination(Routes.profile, "Профиль", Icons.Outlined.AccountCircle)
)

@Composable
fun VoenApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repository = remember(context) { ContentRepository.fromAssets(context) }
    val userStore = remember(context) { UserPreferencesStore(context) }
    val boardStore = remember(context) { BoardStore(context) }
    var hasCompletedOnboarding by rememberSaveable { mutableStateOf(false) }
    val start = if (hasCompletedOnboarding) Routes.home else Routes.onboarding
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    androidx.compose.foundation.layout.Box(modifier = Modifier) {
        NavHost(navController = navController, startDestination = start) {
            composable(Routes.onboarding) {
                OnboardingScreen(onContinue = {
                    hasCompletedOnboarding = true
                    navController.navigate(Routes.home) { popUpTo(Routes.onboarding) { inclusive = true } }
                })
            }
            composable(Routes.home) { HomeScreen(onOpenSearch = { navController.navigate(Routes.search) }, onOpenNotes = { navController.navigate(Routes.notes) }, onOpenContacts = { navController.navigate(Routes.contacts) }) }
            composable(Routes.sections) { SectionsScreen(onOpenArticle = { navController.navigate("article/$it") }) }
            composable(Routes.search) { SearchScreen(onOpenArticle = { navController.navigate("article/$it") }, onOpenNotes = { navController.navigate(Routes.notes) }, boardStore = boardStore) }
            composable(Routes.profile) { ProfileScreen(repository = repository, userStore = userStore, onOpenArticle = { navController.navigate("article/$it") }) }
            composable(Routes.notes) { NotesScreen() }
            composable(Routes.contacts) { ContactsScreen() }
            composable(Routes.article) { entry ->
                ArticleReaderScreen(
                    articleId = entry.arguments?.getString("articleId").orEmpty(),
                    repository = repository,
                    userStore = userStore,
                    onBack = { navController.popBackStack() },
                    onOpenArticle = { navController.navigate("article/$it") }
                )
            }
            composable("navigator") { PlaceholderScreen("Навигатор", "Пошаговый маршрут по ситуации") }
            composable("case") { PlaceholderScreen("Моё дело", "Стадии и заметки по вашему делу") }
            composable("documents") { PlaceholderScreen("Документы", "Шаблоны и экспорт документов") }
            composable("calc") { PlaceholderScreen("Расчёты", "Понятные расчёты по вашей ситуации") }
        }
        if (currentRoute != Routes.onboarding && currentRoute in bottomDestinations.map { it.route }) {
            VoenBottomBar(
                destinations = bottomDestinations,
                currentRoute = currentRoute,
                onSelect = { route -> navController.navigate(route) { launchSingleTop = true; restoreState = true } }
            )
        }
    }
}
