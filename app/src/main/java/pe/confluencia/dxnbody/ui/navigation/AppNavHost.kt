package pe.confluencia.dxnbody.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import pe.confluencia.dxnbody.data.prefs.AppSettings
import pe.confluencia.dxnbody.ui.appContainer
import pe.confluencia.dxnbody.ui.feature.admin.AdminProductEditScreen
import pe.confluencia.dxnbody.ui.feature.admin.AdminProductsScreen
import pe.confluencia.dxnbody.ui.feature.admin.AdminScreen
import pe.confluencia.dxnbody.ui.feature.admin.AdminTextsScreen
import pe.confluencia.dxnbody.ui.feature.catalog.CatalogScreen
import pe.confluencia.dxnbody.ui.feature.catalog.ProductDetailScreen
import pe.confluencia.dxnbody.ui.feature.explore.ExploreScreen
import pe.confluencia.dxnbody.ui.feature.home.HomeScreen
import pe.confluencia.dxnbody.ui.feature.info.ConfluenciaScreen
import pe.confluencia.dxnbody.ui.feature.info.ContactScreen
import pe.confluencia.dxnbody.ui.feature.info.DxnInfoScreen
import pe.confluencia.dxnbody.ui.feature.organs.OrganDetailScreen
import pe.confluencia.dxnbody.ui.feature.organs.OrgansListScreen
import pe.confluencia.dxnbody.ui.feature.search.SearchScreen
import pe.confluencia.dxnbody.ui.feature.systems.SystemDetailScreen
import pe.confluencia.dxnbody.ui.feature.systems.SystemsListScreen
import pe.confluencia.dxnbody.ui.feature.user.FavoritesScreen
import pe.confluencia.dxnbody.ui.feature.user.HistoryScreen
import pe.confluencia.dxnbody.ui.feature.user.SettingsScreen
import pe.confluencia.dxnbody.ui.feature.welcome.WelcomeScreen

@Composable
fun AppNavHost(settings: AppSettings, nav: NavHostController = rememberNavController(), startDestination: String = Routes.WELCOME) {
    val container = appContainer()
    val scope = rememberCoroutineScope()
    val back: () -> Unit = { nav.popBackStack() }
    val go: (String) -> Unit = { nav.navigate(it) { launchSingleTop = true } }

    NavHost(
        navController = nav,
        startDestination = startDestination,
        enterTransition = { slideInHorizontally(tween(320)) { it / 6 } + fadeIn(tween(320)) },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(250)) },
        popExitTransition = { slideOutHorizontally(tween(280)) { it / 6 } + fadeOut(tween(280)) },
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                disclaimerAccepted = settings.disclaimerAccepted,
                onAccept = { scope.launch { container.settings.acceptDisclaimer() } },
                onStart = { nav.navigate(Routes.HOME) { popUpTo(Routes.WELCOME) { inclusive = true } } },
            )
        }
        composable(Routes.HOME) { HomeScreen(navigate = go) }
        composable(
            Routes.EXPLORE,
            arguments = listOf(navArgument("organ") { type = NavType.StringType; nullable = true; defaultValue = null }),
        ) {
            ExploreScreen(onBack = back, openOrgan = { go(Routes.organ(it)) }, openSystem = { go(Routes.system(it)) })
        }
        composable(Routes.SYSTEMS) { SystemsListScreen(onBack = back, openSystem = { go(Routes.system(it)) }) }
        composable(Routes.SYSTEM, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            SystemDetailScreen(onBack = back, openOrgan = { go(Routes.organ(it)) }, openProduct = { go(Routes.product(it)) })
        }
        composable(Routes.ORGANS) { OrgansListScreen(onBack = back, openOrgan = { go(Routes.organ(it)) }) }
        composable(Routes.ORGAN, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            OrganDetailScreen(
                onBack = back,
                openSystem = { go(Routes.system(it)) },
                openProduct = { go(Routes.product(it)) },
                openCatalog = { go(Routes.CATALOG) },
                showInBody = { go(Routes.explore(it)) },
            )
        }
        composable(Routes.CATALOG) { CatalogScreen(onBack = back, openProduct = { go(Routes.product(it)) }) }
        composable(Routes.PRODUCT, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
            ProductDetailScreen(onBack = back, openOrgan = { go(Routes.organ(it)) }, openSystem = { go(Routes.system(it)) })
        }
        composable(
            Routes.SEARCH,
            arguments = listOf(navArgument("q") { type = NavType.StringType; nullable = true; defaultValue = null }),
        ) {
            SearchScreen(
                onBack = back,
                openOrgan = { go(Routes.organ(it)) },
                openSystem = { go(Routes.system(it)) },
                openProduct = { go(Routes.product(it)) },
            )
        }
        composable(Routes.DXN) { DxnInfoScreen(onBack = back, openCatalog = { go(Routes.CATALOG) }, contact = { go(Routes.contact()) }) }
        composable(Routes.CONFLUENCIA) { ConfluenciaScreen(onBack = back) }
        composable(
            Routes.CONTACT,
            arguments = listOf(navArgument("product") { type = NavType.StringType; nullable = true; defaultValue = null }),
        ) { entry -> ContactScreen(onBack = back, productName = entry.arguments?.getString("product")) }
        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onBack = back,
                openOrgan = { go(Routes.organ(it)) },
                openSystem = { go(Routes.system(it)) },
                openProduct = { go(Routes.product(it)) },
            )
        }
        composable(Routes.HISTORY) { HistoryScreen(onBack = back, openOrgan = { go(Routes.organ(it)) }) }
        composable(Routes.SETTINGS) { SettingsScreen(onBack = back, openAdmin = { go(Routes.ADMIN) }) }
        composable(Routes.ADMIN) { AdminScreen(onBack = back, openProducts = { go(Routes.ADMIN_PRODUCTS) }, openTexts = { go(Routes.ADMIN_TEXTS) }) }
        composable(Routes.ADMIN_PRODUCTS) { AdminProductsScreen(onBack = back, edit = { go(Routes.adminProduct(it)) }) }
        composable(Routes.ADMIN_PRODUCT, arguments = listOf(navArgument("id") { type = NavType.StringType })) { AdminProductEditScreen(onBack = back) }
        composable(Routes.ADMIN_TEXTS) { AdminTextsScreen(onBack = back) }
    }
}
