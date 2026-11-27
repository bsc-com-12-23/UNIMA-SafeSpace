package mw.unima.safespace

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.*
import mw.unima.safespace.data.FirebaseRepository
import mw.unima.safespace.ui.components.*
import mw.unima.safespace.ui.screens.*
import mw.unima.safespace.ui.theme.SafeSpaceTheme

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val SEARCH = "search"
    const val LISTINGS = "listings"
    const val DETAIL = "detail"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val ADD = "add"
    const val EDIT = "edit"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SafeSpaceTheme { SafeSpaceApp() } }
    }
}

private val bottomItems = listOf(
    NavItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    NavItem(Routes.LISTINGS, "Listings", Icons.AutoMirrored.Filled.ListAlt, Icons.AutoMirrored.Outlined.ListAlt),
    NavItem(Routes.NOTIFICATIONS, "Notifications", Icons.Filled.Notifications, Icons.Outlined.Notifications),
    NavItem(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person),
)

@Composable
fun SafeSpaceApp() {
    val nav = rememberNavController()
    val context = LocalContext.current
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = current in bottomItems.map { it.route }

    var selectedCategory by remember { mutableStateOf("All Listings") }
    var selectedHostel by remember { mutableStateOf<Hostel?>(null) }
    var hostelToEdit by remember { mutableStateOf<Hostel?>(null) }

    fun goTab(route: String) = nav.navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true; restoreState = true
    }

    Scaffold(
        bottomBar = { if (showBottomBar) AppBottomBar(bottomItems, current, ::goTab) }
    ) { padding ->
        NavHost(nav, startDestination = Routes.SPLASH, modifier = Modifier.padding(padding)) {
            composable(Routes.SPLASH) {
                SplashScreen {
                    val targetRoute = if (FirebaseRepository.isUserLoggedIn()) Routes.HOME else Routes.LOGIN
                    nav.navigate(targetRoute) { popUpTo(Routes.SPLASH) { inclusive = true } }
                }
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLogin = { nav.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } } },
                    onCreateAccount = { nav.navigate(Routes.SIGNUP) }
                )
            }
            composable(Routes.SIGNUP) {
                CreateAccountScreen(
                    onCreated = { nav.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } } },
                    onLogin = { nav.popBackStack() }
                )
            }
            composable(Routes.HOME) {
                HomeScreen(
                    onSearchClick = { nav.navigate(Routes.SEARCH) },
                    onCategoryClick = { category ->
                        selectedCategory = category
                        nav.navigate(Routes.LISTINGS)
                    },
                    onHostelClick = { hostel ->
                        selectedHostel = hostel
                        nav.navigate(Routes.DETAIL)
                    },
                    onSeeAll = {
                        selectedCategory = "All Listings"
                        nav.navigate(Routes.LISTINGS)
                    }
                )
            }
            composable(Routes.SEARCH) {
                SearchFilterScreen(
                    onBack = { nav.popBackStack() },
                    onSearch = {
                        selectedCategory = "All Listings"
                        nav.navigate(Routes.LISTINGS)
                    }
                )
            }
            composable(Routes.LISTINGS) {
                ListingsScreen(
                    selectedCategory = selectedCategory,
                    onBack = { nav.popBackStack() },
                    onHostelClick = { hostel ->
                        selectedHostel = hostel
                        nav.navigate(Routes.DETAIL)
                    }
                )
            }
            composable(Routes.DETAIL) {
                if (selectedHostel != null) {
                    HostelDetailScreen(
                        hostel = selectedHostel!!,
                        onBack = { nav.popBackStack() },
                        onCall = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+265888123456")))
                        },
                        onEdit = {
                            hostelToEdit = selectedHostel
                            nav.navigate(Routes.EDIT)
                        },
                        onDelete = {
                            val h = selectedHostel!!
                            FirebaseRepository.deleteHostel(h) {
                                nav.popBackStack()
                            }
                        }
                    )
                } else {
                    LaunchedEffect(Unit) { nav.popBackStack() }
                }
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen()
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onAddListing = {
                        hostelToEdit = null
                        nav.navigate(Routes.ADD)
                    },
                    onListingClick = {
                        selectedCategory = "All Listings"
                        nav.navigate(Routes.LISTINGS)
                    },
                    onEditListing = { hostel ->
                        hostelToEdit = hostel
                        nav.navigate(Routes.EDIT)
                    },
                    onLogout = {
                        nav.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onBack = { goTab(Routes.HOME) }
                )
            }
            composable(Routes.ADD) {
                AddListingScreen(
                    onBack = { nav.popBackStack() },
                    onSubmit = { nav.popBackStack() },
                    hostelToEdit = null
                )
            }
            composable(Routes.EDIT) {
                AddListingScreen(
                    onBack = { nav.popBackStack() },
                    onSubmit = { nav.popBackStack() },
                    hostelToEdit = hostelToEdit
                )
            }
        }
    }
}
