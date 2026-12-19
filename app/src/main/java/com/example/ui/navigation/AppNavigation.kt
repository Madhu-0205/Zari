package com.example.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.view.WindowManager
import com.example.ai.ZariAiService
import com.example.core.AppThemeMode
import com.example.core.cleanupTransientLocalCaches
import com.example.core.localizedCopy
import com.example.core.safeUserErrorMessage
import com.example.data.local.EncryptedOfflineCacheStore
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.EncryptedOfflineWardrobeDataSource
import com.example.data.repository.FirestoreWardrobeDataSource
import com.example.data.repository.GuestSnapshot
import com.example.data.repository.GuestWardrobeDataSource
import com.example.data.repository.attemptAutoSignIn
import com.example.data.repository.findActivity
import com.example.data.repository.onGoogleSignInClicked
import com.example.data.repository.signOut
import com.example.data.repository.validateRestoredSession
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialErrorState
import com.example.ui.components.EditorialSkeletonLoading
import com.example.ui.components.ZariBrandLoadingScreen
import com.example.ui.components.ZariLogoIntroOverlay
import com.example.ui.screens.AddGarmentScreen
import com.example.ui.screens.AiSaathiScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GarmentDetailScreen
import com.example.ui.screens.LookbookGalleryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OutfitPreviewScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileYouScreen
import com.example.ui.screens.StyleStudioScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WardrobeAnalyticsScreen
import com.example.ui.screens.WardrobeScreen
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.ZariTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object AppRoutes {
    const val TODAY = "today"
    const val WARDROBE = "wardrobe"
    const val AI_SAATHI = "ai_saathi"
    const val DISCOVER = "discover"
    const val YOU = "you"

    const val ADD_GARMENT = "add_garment?category={category}"
    const val GARMENT_DETAIL = "garment_detail/{garmentId}"
    const val STYLE_STUDIO = "style_studio"
    const val PLANNER = "planner"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val ANALYTICS = "analytics"
    const val LOOKBOOK = "lookbook?spreadId={spreadId}"
    const val OUTFIT_PREVIEW = "outfit_preview?outfitId={outfitId}"

    fun addGarment(category: String? = null): String =
        if (category.isNullOrBlank()) "add_garment"
        else "add_garment?category=${android.net.Uri.encode(category)}"
    fun garmentDetail(id: String) = "garment_detail/$id"
    fun productDetail(id: String) = "product_detail/$id"
    fun lookbook(spreadId: String? = null): String =
        if (spreadId.isNullOrBlank()) "lookbook" else "lookbook?spreadId=$spreadId"
    fun outfitPreview(outfitId: String? = null): String =
        if (outfitId.isNullOrBlank()) "outfit_preview" else "outfit_preview?outfitId=${android.net.Uri.encode(outfitId)}"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun ZariAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val prefsStore = remember(context) { UserPreferencesStore(context.applicationContext) }
    val prefs by prefsStore.preferences.collectAsStateWithLifecycle(initialValue = AppPreferences())

    val darkTheme = when (prefs.themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    DisposableEffect(context, prefs.privacyScreenShield) {
        val window = context.findActivity()?.window
        if (prefs.privacyScreenShield) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(false) }
    var isMigratingGuest by remember { mutableStateOf(false) }
    var pendingMigrationSnapshot by remember { mutableStateOf<GuestSnapshot?>(null) }
    var pendingMigrationNotice by remember { mutableStateOf<String?>(null) }
    var isBootstrappingAuth by remember { mutableStateOf(true) }
    var showBrandIntro by remember { mutableStateOf(true) }

    val guestDataSource = remember { GuestWardrobeDataSource(context.applicationContext) }
    val offlineCacheStore = remember(context) { EncryptedOfflineCacheStore.getInstance(context.applicationContext) }
    val aiService = remember { ZariAiService() }

    DisposableEffect(Unit) {
        val authListener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            currentUser = user
            if (user != null) {
                isGuestMode = false
            }
        }
        val tokenListener = FirebaseAuth.IdTokenListener { auth ->
            if (auth.currentUser == null && currentUser != null) {
                currentUser = null
            }
        }
        Firebase.auth.addAuthStateListener(authListener)
        Firebase.auth.addIdTokenListener(tokenListener)
        onDispose {
            Firebase.auth.removeAuthStateListener(authListener)
            Firebase.auth.removeIdTokenListener(tokenListener)
        }
    }

    LaunchedEffect(Unit) {
        val initialPrefs = prefsStore.preferences.first()
        val restoredUser = Firebase.auth.currentUser
        if (restoredUser != null) {
            val isValidSession = validateRestoredSession(credentialManager)
            if (isValidSession) {
                prefsStore.setGuestMode(false)
                currentUser = Firebase.auth.currentUser
                isGuestMode = false
            } else {
                currentUser = null
                isGuestMode = initialPrefs.guestModeActive
            }
            isBootstrappingAuth = false
        } else if (initialPrefs.guestModeActive) {
            isGuestMode = true
            isBootstrappingAuth = false
        } else {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    scope.launch { prefsStore.setGuestMode(false) }
                    currentUser = Firebase.auth.currentUser
                    isGuestMode = false
                    isBootstrappingAuth = false
                },
                onUnauthenticated = {
                    isBootstrappingAuth = false
                },
                scope = scope
            )
        }
    }

    val startGuestToGoogleLink: (onError: (String) -> Unit, onCancelled: () -> Unit) -> Unit = { onError, onCancelled ->
        val snapshot = guestDataSource.snapshotForMigration()
        pendingMigrationSnapshot = snapshot
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                val signedInUser = Firebase.auth.currentUser
                if (signedInUser == null) {
                    pendingMigrationSnapshot = null
                    isMigratingGuest = false
                    onError("Sign-in completed without an active account session.")
                } else {
                    isMigratingGuest = true
                    scope.launch {
                        try {
                            val firestoreDs = FirestoreWardrobeDataSource(context.applicationContext)
                            val result = firestoreDs.migrateGuestSnapshot(signedInUser.uid, snapshot)
                            if (result.isSuccess) {
                                guestDataSource.clearAfterMigration()
                                prefsStore.setGuestMode(false)
                                pendingMigrationNotice = "Guest wardrobe synced to your Google account."
                            } else {
                                prefsStore.setGuestMode(false)
                                val errMsg = safeUserErrorMessage(result.exceptionOrNull(), "Cloud sync hit an error.")
                                pendingMigrationNotice = "Signed in, but guest items could not sync yet: $errMsg"
                            }
                            currentUser = signedInUser
                            isGuestMode = false
                        } finally {
                            isMigratingGuest = false
                            pendingMigrationSnapshot = null
                        }
                    }
                }
            },
            onAuthError = { err ->
                pendingMigrationSnapshot = null
                isMigratingGuest = false
                onError(err)
            },
            onAuthCancelled = {
                pendingMigrationSnapshot = null
                isMigratingGuest = false
                onCancelled()
            },
            scope = scope
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compactWidth = maxWidth < 360.dp

        ZariTheme(
            darkTheme = darkTheme,
            language = prefs.language,
            reducedMotion = prefs.reducedMotion,
            compactWidth = compactWidth
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isBootstrappingAuth || (currentUser != null && (isMigratingGuest || pendingMigrationSnapshot != null)) -> {
                        ZariBrandLoadingScreen(
                            statusMessage = if (isMigratingGuest || pendingMigrationSnapshot != null) {
                                "Syncing your wardrobe to Google Cloud..."
                            } else {
                                null
                            }
                        )
                    }

                    currentUser == null && !isGuestMode -> {
                        WelcomeAuthScreen(
                            reducedMotion = prefs.reducedMotion,
                            onAuthSuccess = {
                                scope.launch { prefsStore.setGuestMode(false) }
                                currentUser = Firebase.auth.currentUser
                            },
                            onExploreAsGuest = {
                                scope.launch { prefsStore.setGuestMode(true) }
                                isGuestMode = true
                            },
                            onReplayIntro = { showBrandIntro = true }
                        )
                    }

                    else -> {
                    val activeUid = currentUser?.uid ?: "guest"
                    val sessionKey = if (currentUser != null) "cloud_$activeUid" else "guest_session"

                    key(sessionKey) {
                        val dataSource = remember(sessionKey) {
                            if (currentUser != null) {
                                EncryptedOfflineWardrobeDataSource(
                                    remote = FirestoreWardrobeDataSource(context.applicationContext),
                                    cache = offlineCacheStore
                                )
                            } else {
                                guestDataSource
                            }
                        }
                        val viewModel: MainViewModel = viewModel(
                            key = sessionKey,
                            factory = viewModelFactory {
                                initializer {
                                    MainViewModel(
                                        dataSource = dataSource,
                                        prefsStore = prefsStore,
                                        aiService = aiService,
                                        currentUserId = activeUid
                                    )
                                }
                            }
                        )

                        LaunchedEffect(pendingMigrationNotice) {
                            val notice = pendingMigrationNotice
                            if (notice != null) {
                                viewModel.showBanner(notice)
                                pendingMigrationNotice = null
                            }
                        }

                        val profileUi by viewModel.profileState.collectAsStateWithLifecycle()

                        when (val pState = profileUi) {
                            is UiState.Loading -> {
                                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .windowInsetsPadding(WindowInsets.safeDrawing)
                                            .padding(horizontal = 20.dp, vertical = 20.dp),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        EditorialSkeletonLoading(
                                            modifier = Modifier.widthIn(max = 860.dp)
                                        )
                                    }
                                }
                            }
                            is UiState.Error -> {
                                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .windowInsetsPadding(WindowInsets.safeDrawing)
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        EditorialErrorState(
                                            message = pState.message,
                                            modifier = Modifier.widthIn(max = 520.dp)
                                        )
                                    }
                                }
                            }
                            is UiState.Success -> {
                                val profile = pState.data
                                if (profile == null || !profile.onboardingCompleted) {
                                    OnboardingScreen(
                                        initialProfile = profile,
                                        defaultDisplayName = currentUser?.displayName.orEmpty(),
                                        onSaveProfile = { newProfile, seedStarter ->
                                            viewModel.saveProfile(newProfile) {
                                                if (seedStarter) viewModel.seedStarterCapsule()
                                            }
                                        },
                                        onSkip = { skippedProfile ->
                                            viewModel.saveProfile(skippedProfile)
                                        }
                                    )
                                } else {
                                    MainAuthenticatedShell(
                                        viewModel = viewModel,
                                        prefs = prefs,
                                        onLinkGoogleAccount = startGuestToGoogleLink,
                                        onSignOutRequested = {
                                            val signingOutUid = activeUid
                                            if (viewModel.isGuest) {
                                                scope.launch {
                                                    withContext(NonCancellable) {
                                                        withContext(Dispatchers.IO) {
                                                            prefsStore.setGuestMode(false)
                                                        }
                                                        cleanupTransientLocalCaches(context)
                                                    }
                                                    isGuestMode = false
                                                }
                                            } else {
                                                signOut(
                                                    credentialManager = credentialManager,
                                                    scope = scope,
                                                    onBeforeFirebaseSignOut = {
                                                        withContext(Dispatchers.IO) {
                                                            prefsStore.setGuestMode(false)
                                                            if (signingOutUid != "guest") {
                                                                runCatching { offlineCacheStore.clearUserCache(signingOutUid) }
                                                            }
                                                        }
                                                        cleanupTransientLocalCaches(context)
                                                    },
                                                    onSignOutComplete = {
                                                        currentUser = null
                                                    }
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

                ZariLogoIntroOverlay(
                    visible = showBrandIntro,
                    reducedMotion = prefs.reducedMotion,
                    onIntroFinished = { showBrandIntro = false }
                )
            }
        }
    }
}

@Composable
private fun MainAuthenticatedShell(
    viewModel: MainViewModel,
    prefs: AppPreferences,
    onLinkGoogleAccount: (onError: (String) -> Unit, onCancelled: () -> Unit) -> Unit,
    onSignOutRequested: () -> Unit
) {
    val navController = rememberNavController()
    val copy = localizedCopy(prefs.language)
    val tokens = LocalAtelierTokens.current

    val topDestinations = remember(copy) {
        listOf(
            TopDestination(AppRoutes.TODAY, copy.navToday, Icons.Filled.WbSunny, Icons.Outlined.WbSunny, "nav_today"),
            TopDestination(AppRoutes.WARDROBE, copy.navWardrobe, Icons.Filled.Checkroom, Icons.Outlined.Checkroom, "nav_wardrobe"),
            TopDestination(AppRoutes.AI_SAATHI, copy.navAiSaathi, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_saathi"),
            TopDestination(AppRoutes.DISCOVER, copy.navDiscover, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
            TopDestination(AppRoutes.YOU, copy.navYou, Icons.Filled.Person, Icons.Outlined.Person, "nav_you")
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val topRoutesSet = remember { setOf(AppRoutes.TODAY, AppRoutes.WARDROBE, AppRoutes.AI_SAATHI, AppRoutes.DISCOVER, AppRoutes.YOU) }
    val showTopChrome = currentDestination?.route in topRoutesSet

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navColors = NavigationBarItemDefaults.colors(
        selectedIconColor = tokens.zariGold,
        selectedTextColor = tokens.zariGold,
        indicatorColor = tokens.zariGoldContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
    val railColors = NavigationRailItemDefaults.colors(
        selectedIconColor = tokens.zariGold,
        selectedTextColor = tokens.zariGold,
        indicatorColor = tokens.zariGoldContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopChrome && !useNavRail) {
                    Column {
                        HorizontalDivider(thickness = 0.75.dp, color = tokens.goldHairlineBorder)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTop(dest.route) },
                                    colors = navColors,
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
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
                if (showTopChrome && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        Spacer(Modifier.height(14.dp))
                        topDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                colors = railColors,
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                    VerticalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.TODAY,
                    enterTransition = {
                        if (prefs.reducedMotion) EnterTransition.None else fadeIn(tween(180))
                    },
                    exitTransition = {
                        if (prefs.reducedMotion) ExitTransition.None else fadeOut(tween(150))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.TODAY) {
                        TodayScreen(
                            viewModel = viewModel,
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) },
                            onOpenPlanner = { navController.navigate(AppRoutes.PLANNER) },
                            onOpenAddGarment = { navController.navigate(AppRoutes.addGarment()) },
                            onOpenAiSaathi = { navigateTop(AppRoutes.AI_SAATHI) },
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) },
                            onOpenWardrobe = { navigateTop(AppRoutes.WARDROBE) },
                            onOpenLookbook = { spreadId -> navController.navigate(AppRoutes.lookbook(spreadId)) },
                            onOpenOutfitPreview = { navController.navigate(AppRoutes.outfitPreview()) }
                        )
                    }

                    composable(AppRoutes.WARDROBE) {
                        WardrobeScreen(
                            viewModel = viewModel,
                            onOpenAddGarment = { navController.navigate(AppRoutes.addGarment()) },
                            onOpenGarmentDetail = { id -> navController.navigate(AppRoutes.garmentDetail(id)) },
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) },
                            onOpenAnalytics = { navController.navigate(AppRoutes.ANALYTICS) },
                            onOpenAddWithCategory = { category -> navController.navigate(AppRoutes.addGarment(category)) },
                            onOpenAiSaathi = { navigateTop(AppRoutes.AI_SAATHI) },
                            onOpenDiscover = { navigateTop(AppRoutes.DISCOVER) },
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) }
                        )
                    }

                    composable(AppRoutes.AI_SAATHI) {
                        AiSaathiScreen(
                            viewModel = viewModel,
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) },
                            onOpenWardrobe = { navigateTop(AppRoutes.WARDROBE) },
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) },
                            onOpenAddGarment = { category -> navController.navigate(AppRoutes.addGarment(category)) },
                            onOpenDiscover = { navigateTop(AppRoutes.DISCOVER) }
                        )
                    }

                    composable(AppRoutes.DISCOVER) {
                        DiscoverScreen(
                            viewModel = viewModel,
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) },
                            onOpenWishlist = { navigateTop(AppRoutes.YOU) },
                            onOpenLookbook = { spreadId -> navController.navigate(AppRoutes.lookbook(spreadId)) },
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) }
                        )
                    }

                    composable(AppRoutes.YOU) {
                        ProfileYouScreen(
                            viewModel = viewModel,
                            onOpenAnalytics = { navController.navigate(AppRoutes.ANALYTICS) },
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) },
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) },
                            onOpenLookbook = { spreadId -> navController.navigate(AppRoutes.lookbook(spreadId)) },
                            onOpenOutfitPreview = { oid -> navController.navigate(AppRoutes.outfitPreview(oid)) },
                            onLinkGoogleAccount = onLinkGoogleAccount,
                            onSignOutRequested = onSignOutRequested
                        )
                    }

                    composable(
                        route = AppRoutes.ADD_GARMENT,
                        arguments = listOf(
                            navArgument("category") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStack ->
                        val initialCat = backStack.arguments?.getString("category")
                        AddGarmentScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            initialCategory = initialCat
                        )
                    }

                    composable(
                        route = AppRoutes.GARMENT_DETAIL,
                        arguments = listOf(navArgument("garmentId") { type = NavType.StringType })
                    ) { backStack ->
                        val garmentId = backStack.arguments?.getString("garmentId").orEmpty()
                        GarmentDetailScreen(
                            garmentId = garmentId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) }
                        )
                    }

                    composable(AppRoutes.STYLE_STUDIO) {
                        StyleStudioScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenPlanner = { navController.navigate(AppRoutes.PLANNER) },
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) },
                            onOpenAddGarment = { category -> navController.navigate(AppRoutes.addGarment(category)) },
                            onOpenOutfitPreview = { navController.navigate(AppRoutes.outfitPreview()) }
                        )
                    }

                    composable(AppRoutes.PLANNER) {
                        PlannerScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) },
                            onOpenOutfitPreview = { navController.navigate(AppRoutes.outfitPreview()) },
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) }
                        )
                    }

                    composable(
                        route = AppRoutes.PRODUCT_DETAIL,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { backStack ->
                        val productId = backStack.arguments?.getString("productId").orEmpty()
                        ProductDetailScreen(
                            productId = productId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.ANALYTICS) {
                        WardrobeAnalyticsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenGarment = { id -> navController.navigate(AppRoutes.garmentDetail(id)) }
                        )
                    }

                    composable(
                        route = AppRoutes.LOOKBOOK,
                        arguments = listOf(
                            navArgument("spreadId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStack ->
                        val spreadId = backStack.arguments?.getString("spreadId")
                        LookbookGalleryScreen(
                            initialSpreadId = spreadId,
                            onBack = { navController.popBackStack() },
                            onOpenProduct = { id -> navController.navigate(AppRoutes.productDetail(id)) },
                            onOpenDiscoverCollection = { collectionId ->
                                viewModel.clearDiscoverFilters()
                                viewModel.updateDiscoverFilter { it.copy(collectionId = collectionId) }
                                navigateTop(AppRoutes.DISCOVER)
                            },
                            onOpenAiWithOccasion = { occasion ->
                                viewModel.selectAiOccasion(occasion)
                                navigateTop(AppRoutes.AI_SAATHI)
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.OUTFIT_PREVIEW,
                        arguments = listOf(
                            navArgument("outfitId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStack ->
                        val outfitId = backStack.arguments?.getString("outfitId")
                        OutfitPreviewScreen(
                            outfitId = outfitId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOpenGarmentDetail = { gid -> navController.navigate(AppRoutes.garmentDetail(gid)) },
                            onOpenProduct = { pid -> navController.navigate(AppRoutes.productDetail(pid)) },
                            onOpenStyleStudio = { navController.navigate(AppRoutes.STYLE_STUDIO) },
                            onOpenPlanner = { navController.navigate(AppRoutes.PLANNER) }
                        )
                    }
                }
            }
        }
    }
}
