package com.simak.voenapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.simak.voenapp.ads.YandexStickyBanner
import com.simak.voenapp.ui.components.BottomBarDestination
import com.simak.voenapp.ui.components.VoenBottomBar
import com.simak.voenapp.ui.screens.HomeScreen
import com.simak.voenapp.ui.screens.WelcomeScreen
import com.simak.voenapp.data.ContentRepository
import com.simak.voenapp.data.BoardStore
import com.simak.voenapp.data.UserPreferencesStore
import com.simak.voenapp.ui.screens.ArticleReaderScreen
import com.simak.voenapp.ui.screens.CaseScreen
import com.simak.voenapp.ui.screens.CalculationsScreen
import com.simak.voenapp.ui.screens.DocumentsScreen
import com.simak.voenapp.ui.screens.ContactsScreen
import com.simak.voenapp.ui.screens.OnboardingScreen
import com.simak.voenapp.ui.screens.NavigatorScreen
import com.simak.voenapp.ui.screens.NotesScreen
import com.simak.voenapp.ui.screens.ProfileScreen
import com.simak.voenapp.ui.screens.SearchScreen
import com.simak.voenapp.ui.screens.SectionsScreen
import com.simak.voenapp.ui.screens.ReferenceScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

private val bottomDestinations = listOf(
    BottomBarDestination(AppRoutes.home, "Главная", Icons.Outlined.Home),
    BottomBarDestination(AppRoutes.sections, "Разделы", Icons.Outlined.GridView),
    BottomBarDestination(AppRoutes.search, "Поиск", Icons.Outlined.Search),
    BottomBarDestination(AppRoutes.profile, "Профиль", Icons.Outlined.AccountCircle)
)

@Composable
fun VoenApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repository = remember(context) { ContentRepository.fromAssets(context) }
    val userStore = remember(context) { UserPreferencesStore(context) }
    val boardStore = remember(context) { BoardStore(context) }
    val onboardingCompleted by userStore.onboardingCompleted.collectAsState(initial = false)
    val coroutineScope = rememberCoroutineScope()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    LaunchedEffect(onboardingCompleted, currentRoute) {
        if (onboardingCompleted && currentRoute == AppRoutes.onboarding) {
            navController.navigate(AppRoutes.home) {
                popUpTo(AppRoutes.onboarding) { inclusive = true }
            }
        }
    }

    val showBottomBar = bottomDestinations.any { it.route == currentRoute }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            bottomBar = {
                if (showBottomBar) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        YandexStickyBanner(modifier = Modifier.fillMaxWidth())
                        VoenBottomBar(
                            modifier = Modifier.fillMaxWidth(),
                            destinations = bottomDestinations,
                            currentRoute = currentRoute,
                            onSelect = { route ->
                                navController.navigate(route) {
                                    popUpTo(AppRoutes.home) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = AppRoutes.welcome,
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                composable(AppRoutes.welcome) {
                    WelcomeScreen(onContinue = {
                        coroutineScope.launch {
                            val completed = userStore.onboardingCompleted.first()
                            val destination = if (completed) AppRoutes.home else AppRoutes.onboarding
                            navController.navigate(destination) {
                                popUpTo(AppRoutes.welcome) { inclusive = true }
                            }
                        }
                    })
                }
                composable(AppRoutes.onboarding) {
                    OnboardingScreen(onContinue = { role ->
                        coroutineScope.launch {
                            userStore.setRole(role)
                            userStore.markOnboardingCompleted()
                        }
                        navController.navigate(AppRoutes.home) { popUpTo(AppRoutes.onboarding) { inclusive = true } }
                    })
                }
                composable(AppRoutes.home) {
                    HomeScreen(
                        onOpenSearch = { navController.navigate(AppRoutes.search) },
                        onOpenProfile = { navController.navigate(AppRoutes.profile) },
                        onOpenNotes = { navController.navigate(AppRoutes.notes) },
                        onOpenContacts = { navController.navigate(AppRoutes.contacts) },
                        onOpenNavigator = { navController.navigate(AppRoutes.navigator) },
                        onOpenCase = { navController.navigate(AppRoutes.casePath()) },
                        onOpenCalculations = { navController.navigate(AppRoutes.calculations) },
                        onOpenDocuments = { navController.navigate(AppRoutes.documents) },
                        onOpenReference = { navController.navigate(AppRoutes.reference) }
                    )
                }
                composable(AppRoutes.sections) { SectionsScreen(onOpenArticle = { navController.navigate(AppRoutes.articlePath(it)) }) }
                composable(AppRoutes.search) { SearchScreen(onOpenArticle = { navController.navigate(AppRoutes.articlePath(it)) }, onOpenNotes = { navController.navigate(AppRoutes.notes) }, boardStore = boardStore) }
                composable(AppRoutes.profile) { ProfileScreen(repository = repository, userStore = userStore, onOpenArticle = { navController.navigate(AppRoutes.articlePath(it)) }) }
                composable(AppRoutes.notes) { NotesScreen() }
                composable(AppRoutes.contacts) { ContactsScreen() }
                composable(AppRoutes.article) { entry ->
                    ArticleReaderScreen(
                        articleId = entry.arguments?.getString("articleId").orEmpty(),
                        repository = repository,
                        userStore = userStore,
                        onBack = { navController.popBackStack() },
                        onOpenArticle = { navController.navigate(AppRoutes.articlePath(it)) }
                    )
                }
                composable(AppRoutes.navigator) {
                    NavigatorScreen(
                        repository = repository,
                        onOpenArticle = { navController.navigate(AppRoutes.articlePath(it)) },
                        onOpenCase = { stage -> navController.navigate(AppRoutes.casePath(stage)) }
                    )
                }
                composable(
                    route = AppRoutes.case,
                    arguments = listOf(navArgument("stage") { type = NavType.IntType; defaultValue = 0 })
                ) { entry ->
                    CaseScreen(
                        initialStage = entry.arguments?.getInt("stage") ?: 0,
                        onOpenArticle = { navController.navigate(AppRoutes.articlePath(it)) }
                    )
                }
                composable(AppRoutes.documents) { DocumentsScreen() }
                composable(AppRoutes.calculations) { CalculationsScreen() }
                composable(AppRoutes.reference) { ReferenceScreen() }
            }
        }
    }
}
