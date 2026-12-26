package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.model.ListingStatus
import com.example.data.model.UserRole
import com.example.data.util.toPersianDigits
import com.example.ui.navigation.EjarehRoute
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GuidesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalInfoScreen
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.ListingWizardScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.TrustSafetyScreen
import com.example.ui.theme.EjarehTheme
import com.example.ui.viewmodel.EjarehViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: EjarehViewModel = viewModel()
            val darkMode by vm.darkMode.collectAsStateWithLifecycle()
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                EjarehTheme(darkTheme = darkMode) {
                    EjarehApp(vm = vm)
                }
            }
        }
    }
}

private data class BottomNavTab(
    val route: EjarehRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
private fun EjarehApp(vm: EjarehViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val destination = backStack?.destination
    val snackbarHostState = remember { SnackbarHostState() }

    val listings by vm.listings.collectAsStateWithLifecycle()
    val owners by vm.owners.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val requests by vm.requests.collectAsStateWithLifecycle()
    val threads by vm.threads.collectAsStateWithLifecycle()
    val notifications by vm.notifications.collectAsStateWithLifecycle()
    val authUser by vm.authUser.collectAsStateWithLifecycle()
    val monetization by vm.monetizationSettings.collectAsStateWithLifecycle()
    val siteSettings by vm.siteSettings.collectAsStateWithLifecycle()
    val rules by vm.rules.collectAsStateWithLifecycle()
    val reports by vm.reports.collectAsStateWithLifecycle()
    val filters by vm.searchFilters.collectAsStateWithLifecycle()
    val darkMode by vm.darkMode.collectAsStateWithLifecycle()
    val savedDraft by vm.savedDraft.collectAsStateWithLifecycle()
    val activeThreadId by vm.activeThreadId.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    val categoriesWithCounts = remember(listings) { vm.repository.getCategoriesWithCounts() }
    val filteredListings = remember(listings, filters, owners) { vm.repository.filterListings(filters) }
    val unreadMessages = remember(threads) { threads.sumOf { it.unreadCount } }

    val showBottomBar = destination?.hasRoute(EjarehRoute.Home::class) == true ||
        destination?.hasRoute(EjarehRoute.Search::class) == true ||
        destination?.hasRoute(EjarehRoute.Messages::class) == true ||
        destination?.hasRoute(EjarehRoute.Dashboard::class) == true

    val tabs = remember {
        listOf(
            BottomNavTab(EjarehRoute.Home, "خانه", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            BottomNavTab(EjarehRoute.Search, "جستجو", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
            BottomNavTab(EjarehRoute.Wizard, "ثبت آگهی", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "nav_wizard"),
            BottomNavTab(EjarehRoute.Messages, "گفتگوها", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
            BottomNavTab(EjarehRoute.Dashboard, "حساب", Icons.Filled.Person, Icons.Outlined.PersonOutline, "nav_dashboard")
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = destination?.hasRoute(tab.route::class) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    launchSingleTop = true
                                    if (tab.route != EjarehRoute.Wizard) {
                                        popUpTo(EjarehRoute.Home) { saveState = true }
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                if (tab.route == EjarehRoute.Messages && unreadMessages > 0) {
                                    BadgedBox(badge = { Badge { Text(toPersianDigits(unreadMessages)) } }) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                }
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = EjarehRoute.Home
            ) {
                composable<EjarehRoute.Home> {
                    HomeScreen(
                        categories = categoriesWithCounts,
                        listings = listings,
                        owners = owners,
                        favorites = favorites,
                        siteSettings = siteSettings,
                        role = authUser?.role ?: UserRole.RENTER,
                        darkMode = darkMode,
                        isAdmin = authUser?.isAdmin == true,
                        onToggleDarkMode = vm::toggleDarkMode,
                        onToggleRole = vm::toggleRole,
                        onToggleFavorite = vm::toggleFavorite,
                        onSelectListing = { id -> navController.navigate(EjarehRoute.ListingDetail(id)) },
                        onSearchSubmit = { q, catId ->
                            vm.updateSearchFilters { it.copy(query = q, categoryId = catId) }
                            navController.navigate(EjarehRoute.Search) {
                                launchSingleTop = true
                            }
                        },
                        onOpenWizard = { navController.navigate(EjarehRoute.Wizard) },
                        onOpenGuides = { navController.navigate(EjarehRoute.Guides()) },
                        onOpenSafety = { navController.navigate(EjarehRoute.Safety) },
                        onOpenLegal = { sec -> navController.navigate(EjarehRoute.Legal(sec)) },
                        onOpenAdmin = { navController.navigate(EjarehRoute.Admin) }
                    )
                }

                composable<EjarehRoute.Search> {
                    SearchScreen(
                        categories = categoriesWithCounts,
                        filteredListings = filteredListings,
                        owners = owners,
                        favorites = favorites,
                        filters = filters,
                        onUpdateFilters = vm::updateSearchFilters,
                        onToggleFavorite = vm::toggleFavorite,
                        onSelectListing = { id -> navController.navigate(EjarehRoute.ListingDetail(id)) }
                    )
                }

                composable<EjarehRoute.ListingDetail> { entry ->
                    val route = entry.toRoute<EjarehRoute.ListingDetail>()
                    val listing = listings.find { it.id == route.listingId }
                    if (listing != null) {
                        val similar = remember(listing, listings) { vm.repository.getSimilarListings(listing) }
                        ListingDetailScreen(
                            listing = listing,
                            owner = owners[listing.ownerId],
                            similarListings = similar,
                            owners = owners,
                            favorites = favorites,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = vm::toggleFavorite,
                            onSelectListing = { id -> navController.navigate(EjarehRoute.ListingDetail(id)) },
                            onStartChat = { l ->
                                vm.openChatForListing(l)
                                navController.navigate(EjarehRoute.Messages) {
                                    launchSingleTop = true
                                }
                            },
                            onSubmitRequest = { start, end, days, fee, dep, total ->
                                vm.submitRentalRequest(listing, start, end, days, fee, dep, total)
                            },
                            onAddReview = { rating, comment -> vm.addReview(listing.id, rating, comment) },
                            onReportListing = { navController.navigate(EjarehRoute.Safety) }
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Text("آگهی پیدا نشد.", modifier = Modifier.padding(24.dp))
                        }
                    }
                }

                composable<EjarehRoute.Wizard> {
                    ListingWizardScreen(
                        categories = categoriesWithCounts,
                        initialDraft = savedDraft,
                        onSaveDraft = vm::saveDraft,
                        onPublish = { draft ->
                            val res = vm.publishListing(draft)
                            res.onSuccess {
                                navController.navigate(EjarehRoute.Dashboard) {
                                    popUpTo(EjarehRoute.Home)
                                }
                            }
                        },
                        onCancel = { navController.popBackStack() }
                    )
                }

                composable<EjarehRoute.Messages> {
                    MessagesScreen(
                        threads = threads,
                        activeThreadId = activeThreadId,
                        onSelectThread = vm::selectThread,
                        onSendMessage = vm::sendMessage,
                        onOpenListing = { id -> navController.navigate(EjarehRoute.ListingDetail(id)) }
                    )
                }

                composable<EjarehRoute.Dashboard> {
                    DashboardScreen(
                        user = authUser,
                        listings = listings,
                        owners = owners,
                        favorites = favorites,
                        requests = requests,
                        notifications = notifications,
                        monetization = monetization,
                        discountCodes = vm.discountCodes,
                        darkMode = darkMode,
                        onToggleDarkMode = vm::toggleDarkMode,
                        onToggleRole = vm::toggleRole,
                        onToggleFavorite = vm::toggleFavorite,
                        onSelectListing = { id -> navController.navigate(EjarehRoute.ListingDetail(id)) },
                        onOpenWizard = { navController.navigate(EjarehRoute.Wizard) },
                        onOpenAdmin = { navController.navigate(EjarehRoute.Admin) },
                        onOpenSafety = { navController.navigate(EjarehRoute.Safety) },
                        onPromoteListing = vm::promoteListing,
                        onUpdateListingStatus = { id, status -> vm.updateListingStatus(id, status) },
                        onDeleteListing = vm::deleteListing,
                        onUpdateRequestStatus = vm::updateRequestStatus,
                        onConfirmHandover = vm::confirmHandover,
                        onConfirmReturn = vm::confirmReturn,
                        onRequestExtension = vm::requestExtension,
                        onMarkAllNotificationsRead = vm::markAllNotificationsRead,
                        onSubmitKyc = vm::submitKyc,
                        onUpdateProfile = vm::updateProfile,
                        onSignIn = vm::signIn,
                        onSignOut = vm::signOut
                    )
                }

                composable<EjarehRoute.Guides> { entry ->
                    val route = entry.toRoute<EjarehRoute.Guides>()
                    GuidesScreen(
                        guides = vm.guides,
                        initialSlug = route.slug,
                        onBack = { navController.popBackStack() },
                        onBrowseCategory = { catId ->
                            vm.updateSearchFilters { it.copy(categoryId = catId) }
                            navController.navigate(EjarehRoute.Search)
                        }
                    )
                }

                composable<EjarehRoute.Safety> {
                    TrustSafetyScreen(
                        user = authUser,
                        rules = rules,
                        reports = reports,
                        onBack = { navController.popBackStack() },
                        onSubmitReport = { type, ref, desc -> vm.submitSafetyReport(type, ref, desc) }
                    )
                }

                composable<EjarehRoute.Legal> { entry ->
                    val route = entry.toRoute<EjarehRoute.Legal>()
                    LegalInfoScreen(
                        section = route.section,
                        rules = rules,
                        settings = siteSettings,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<EjarehRoute.Admin> {
                    AdminConsoleScreen(
                        listings = listings,
                        reports = reports,
                        monetization = monetization,
                        onBack = { navController.popBackStack() },
                        onApproveListing = { id -> vm.updateListingStatus(id, ListingStatus.ACTIVE) },
                        onRejectListing = { id -> vm.updateListingStatus(id, ListingStatus.REJECTED, "رد توسط مدیر") },
                        onResolveReport = vm::resolveReport,
                        onSaveSettings = vm::updateMonetizationSettings
                    )
                }
            }
        }
    }
}
