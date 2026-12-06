package com.example.ui

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Group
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.AuthState
import com.example.auth.GoogleAuthManager
import com.example.data.Deck8AndExpeditionsCurriculum
import com.example.data.ThemePreferences
import com.example.model.ChallengeCard
import com.example.ui.components.CasarevaDarkWordmarkBlock
import com.example.ui.components.CasarevaIntroOverlay
import com.example.ui.screens.BouquetDetailScreen
import com.example.ui.screens.ChallengeDetailScreen
import com.example.ui.screens.CompositionScreen
import com.example.ui.screens.FirstTimeWelcomeDialog
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.InfluenceAndBooksScreen
import com.example.ui.screens.JourneyMapScreen
import com.example.ui.screens.LandingAuthScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.resolveCardStatus
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CasarevaTheme
import com.example.viewmodel.AtelierViewModel
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

enum class AtelierSection(val label: String, val tag: String) {
    DESIGN_DECKS("Play", "nav_design_decks"),
    COMPOSITION("Sketch", "nav_composition"),
    FRIENDS("Circle", "nav_friends"),
    INFLUENCES("Library", "nav_influences"),
    PROFILE("Profile", "nav_profile")
}

@Composable
fun AtelierApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authManager = remember(context) { GoogleAuthManager(context) }
    val themePreferences = remember(context) { ThemePreferences(context) }
    val authState by authManager.authStateFlow.collectAsStateWithLifecycle(initialValue = AuthState.Loading)
    val themeMode by themePreferences.themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.LIGHT)
    val isDarkTheme = themeMode == AppThemeMode.DARK

    var showBrandIntro by remember { mutableStateOf(true) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        authManager.attemptAutoSignIn()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val current = authState) {
            AuthState.Loading -> {
                CasarevaTheme(level = 1, darkTheme = isDarkTheme) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CasarevaDarkWordmarkBlock(compact = false)
                            CircularProgressIndicator(strokeWidth = 3.dp)
                        }
                    }
                }
            }

            AuthState.SignedOut -> {
                CasarevaTheme(level = 1, darkTheme = isDarkTheme) {
                    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { padding ->
                        LandingAuthScreen(
                            isSigningIn = isSigningIn,
                            authError = authError,
                            onGoogleSignInClick = {
                                scope.launch {
                                    isSigningIn = true
                                    authError = null
                                    val res = authManager.signInInteractive(context)
                                    isSigningIn = false
                                    if (res.isFailure) {
                                        authError = res.exceptionOrNull()?.localizedMessage
                                    }
                                }
                            },
                            modifier = Modifier.padding(padding)
                        )
                    }
                }
            }

            is AuthState.SignedIn -> {
                androidx.compose.runtime.key(current.user.uid) {
                    AtelierStudioHost(
                        firebaseUser = current.user,
                        themeMode = themeMode,
                        onSelectTheme = { nextMode ->
                            scope.launch { themePreferences.setThemeMode(nextMode) }
                        },
                        onSignOut = {
                            scope.launch {
                                authManager.signOut()
                            }
                        }
                    )
                }
            }
        }

        if (showBrandIntro) {
            CasarevaTheme(level = 1, darkTheme = isDarkTheme) {
                CasarevaIntroOverlay(
                    onFinished = { showBrandIntro = false }
                )
            }
        }
    }
}

@Composable
private fun AtelierStudioHost(
    firebaseUser: FirebaseUser,
    themeMode: AppThemeMode,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val vm: AtelierViewModel = viewModel(
        key = firebaseUser.uid,
        factory = AtelierViewModel.Factory(application, firebaseUser)
    )
    val state by vm.uiState.collectAsStateWithLifecycle()

    var currentSection by remember { mutableStateOf(AtelierSection.DESIGN_DECKS) }
    var selectedCard by remember { mutableStateOf<ChallengeCard?>(null) }
    var isInSpecialisedTerritory by remember { mutableStateOf(false) }
    var showBouquetDetail by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBannerMessage, state.errorMessage) {
        val msg = state.errorMessage ?: state.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.dismissMessages()
        }
    }

    CasarevaTheme(
        level = state.profile.level,
        darkTheme = themeMode == AppThemeMode.DARK
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val usePersistentSidebar = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    val showMobileBottomNav = !usePersistentSidebar &&
                        selectedCard == null &&
                        !showBouquetDetail &&
                        !(currentSection == AtelierSection.DESIGN_DECKS && isInSpecialisedTerritory)
                    if (showMobileBottomNav) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                AtelierSection.entries.forEach { sec ->
                                    val selected = currentSection == sec
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            showBouquetDetail = false
                                            currentSection = sec
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = sectionIcon(sec, selected),
                                                contentDescription = sec.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = sec.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(sec.tag)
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
                    if (usePersistentSidebar) {
                        val railColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.weight(0.04f))
                            CasarevaDarkWordmarkBlock(
                                compact = true,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            Spacer(Modifier.weight(0.04f))
                            NavigationRailItem(
                                selected = currentSection == AtelierSection.PROFILE && selectedCard == null,
                                onClick = {
                                    selectedCard = null
                                    showBouquetDetail = false
                                    vm.clearLatestReview()
                                    currentSection = AtelierSection.PROFILE
                                },
                                icon = {
                                    Icon(
                                        sectionIcon(AtelierSection.PROFILE, currentSection == AtelierSection.PROFILE && selectedCard == null),
                                        contentDescription = "Profile"
                                    )
                                },
                                label = { Text("Profile") },
                                colors = railColors,
                                modifier = Modifier.testTag(AtelierSection.PROFILE.tag)
                            )

                            Spacer(Modifier.weight(0.28f))

                            NavigationRailItem(
                                selected = currentSection == AtelierSection.DESIGN_DECKS || selectedCard != null,
                                onClick = {
                                    selectedCard = null
                                    showBouquetDetail = false
                                    vm.clearLatestReview()
                                    currentSection = AtelierSection.DESIGN_DECKS
                                },
                                icon = {
                                    Icon(
                                        sectionIcon(AtelierSection.DESIGN_DECKS, currentSection == AtelierSection.DESIGN_DECKS || selectedCard != null),
                                        contentDescription = "Play"
                                    )
                                },
                                label = { Text("Play") },
                                colors = railColors,
                                modifier = Modifier.testTag(AtelierSection.DESIGN_DECKS.tag)
                            )
                            NavigationRailItem(
                                selected = currentSection == AtelierSection.COMPOSITION && selectedCard == null,
                                onClick = {
                                    selectedCard = null
                                    showBouquetDetail = false
                                    currentSection = AtelierSection.COMPOSITION
                                },
                                icon = {
                                    Icon(
                                        sectionIcon(AtelierSection.COMPOSITION, currentSection == AtelierSection.COMPOSITION && selectedCard == null),
                                        contentDescription = "Sketch"
                                    )
                                },
                                label = { Text("Sketch") },
                                colors = railColors,
                                modifier = Modifier.testTag(AtelierSection.COMPOSITION.tag)
                            )

                            Spacer(Modifier.weight(0.50f))

                            NavigationRailItem(
                                selected = currentSection == AtelierSection.FRIENDS && selectedCard == null,
                                onClick = {
                                    selectedCard = null
                                    showBouquetDetail = false
                                    currentSection = AtelierSection.FRIENDS
                                },
                                icon = {
                                    Icon(
                                        sectionIcon(AtelierSection.FRIENDS, currentSection == AtelierSection.FRIENDS && selectedCard == null),
                                        contentDescription = "Circle"
                                    )
                                },
                                label = { Text("Circle") },
                                colors = railColors,
                                modifier = Modifier.testTag(AtelierSection.FRIENDS.tag)
                            )
                            NavigationRailItem(
                                selected = currentSection == AtelierSection.INFLUENCES && selectedCard == null,
                                onClick = {
                                    selectedCard = null
                                    showBouquetDetail = false
                                    currentSection = AtelierSection.INFLUENCES
                                },
                                icon = {
                                    Icon(
                                        sectionIcon(AtelierSection.INFLUENCES, currentSection == AtelierSection.INFLUENCES && selectedCard == null),
                                        contentDescription = "Library"
                                    )
                                },
                                label = { Text("Library") },
                                colors = railColors,
                                modifier = Modifier.testTag(AtelierSection.INFLUENCES.tag)
                            )
                            Spacer(Modifier.weight(0.05f))
                        }
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (state.isLoading) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(strokeWidth = 3.dp)
                            }
                        } else if (selectedCard != null) {
                            val activeCard = selectedCard!!
                            val deckCards = remember(activeCard.deckId) {
                                Deck8AndExpeditionsCurriculum.cardsForDeck(activeCard.deckId)
                            }
                            val effectiveStatus = resolveCardStatus(
                                card = activeCard,
                                deckCards = deckCards,
                                progress = state.cardProgress[activeCard.id],
                                allProgress = state.cardProgress
                            )
                            ChallengeDetailScreen(
                                card = activeCard,
                                initialProgress = state.cardProgress[activeCard.id],
                                effectiveStatus = effectiveStatus,
                                isReviewing = state.isReviewingSubmission,
                                aiReviewPendingUnavailable = state.aiReviewPendingUnavailable,
                                latestAiReview = state.latestAiReview,
                                onBack = {
                                    selectedCard = null
                                    vm.clearLatestReview()
                                },
                                onSaveDraft = { draft -> vm.saveCardDraft(activeCard, draft) },
                                onSubmitForAiReview = { draft, uri, label ->
                                    vm.submitCardForAiReview(activeCard, draft, uri, label)
                                }
                            )
                        } else if (showBouquetDetail && currentSection == AtelierSection.PROFILE) {
                            BouquetDetailScreen(
                                state = state,
                                onBack = { showBouquetDetail = false },
                                onStartDailyStudy = {
                                    showBouquetDetail = false
                                    currentSection = AtelierSection.COMPOSITION
                                }
                            )
                        } else {
                            when (currentSection) {
                                AtelierSection.DESIGN_DECKS -> JourneyMapScreen(
                                    state = state,
                                    onSelectDeck = vm::selectDeck,
                                    onOpenCard = { card ->
                                        vm.clearLatestReview()
                                        selectedCard = card
                                    },
                                    onOpenComposition = { currentSection = AtelierSection.COMPOSITION },
                                    onSaveStudio = vm::saveStudio,
                                    onSaveExpedition = vm::saveExpedition,
                                    onSubmitMilestoneAssessment = vm::submitLevel2MilestoneAssessment,
                                    onSpecialisedTerritoryVisibilityChange = { inTerritory ->
                                        isInSpecialisedTerritory = inTerritory
                                    }
                                )

                                AtelierSection.COMPOSITION -> CompositionScreen(
                                    state = state,
                                    onSubmitComposition = vm::submitComposition,
                                    onDismissCelebration = vm::dismissMessages
                                )

                                AtelierSection.INFLUENCES -> InfluenceAndBooksScreen(
                                    state = state,
                                    onToggleSaveInfluence = vm::toggleSavedInfluence,
                                    onSaveBook = vm::saveBook
                                )

                                AtelierSection.FRIENDS -> FriendsScreen(
                                    state = state,
                                    renderMyQrBitmap = vm::renderMyQrBitmap,
                                    onAddFriend = vm::addFriendByCodeOrQrImage,
                                    onRespondRequest = vm::respondToFriendRequest,
                                    onRemoveFriend = vm::removeFriend,
                                    onSetPartner = vm::setAccountabilityPartner,
                                    onSendNudge = vm::sendPartnerNudge,
                                    onUpdateFriendGate = { req, mode ->
                                        vm.updateSettings(requireFriendGate = req, friendGateMode = mode)
                                    }
                                )

                                AtelierSection.PROFILE -> ProfileSettingsScreen(
                                    state = state,
                                    themeMode = themeMode,
                                    onSelectTheme = onSelectTheme,
                                    onOpenBouquetDetail = { showBouquetDetail = true },
                                    onUpdateCadence = { rule -> vm.updateSettings(dailyUnlockRule = rule) },
                                    onUpdateNotifications = { enabled, hr, min, ev ->
                                        vm.updateSettings(
                                            notificationEnabled = enabled,
                                            notificationHour = hr,
                                            notificationMinute = min,
                                            eveningReminderEnabled = ev
                                        )
                                    },
                                    onPreviewNotification = vm::previewNotificationNow,
                                    onSignOut = onSignOut
                                )
                            }
                        }

                        if (!state.isLoading && !state.profile.hasCompletedOnboarding && state.profile.uid.isNotBlank()) {
                            FirstTimeWelcomeDialog(
                                displayName = state.profile.displayName,
                                onCompleteOnboarding = vm::completeOnboarding
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun sectionIcon(section: AtelierSection, selected: Boolean): ImageVector = when (section) {
    AtelierSection.PROFILE -> if (selected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
    AtelierSection.DESIGN_DECKS -> if (selected) Icons.Filled.Architecture else Icons.Outlined.Architecture
    AtelierSection.COMPOSITION -> if (selected) Icons.Filled.Brush else Icons.Outlined.Brush
    AtelierSection.FRIENDS -> if (selected) Icons.Filled.Group else Icons.Outlined.Group
    AtelierSection.INFLUENCES -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
}
