package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Emergency
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.GeminiTranslationRepository
import com.example.data.PreferencesRepository
import com.example.ui.AcogidaViewModel
import com.example.ui.CivicRefreshStatus
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.QrShareDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResourcesScreen
import com.example.ui.screens.SosPhrasesScreen
import com.example.ui.screens.StepDetailScreen
import com.example.ui.screens.StepsListScreen
import com.example.ui.screens.TranslatorScreen
import com.example.ui.theme.AcogidaBilbaoTheme
import com.example.util.SpeechHelper
import com.example.util.VoiceInputHelper
import com.example.util.configureAppCheck

object Routes {
    const val HOME = "home"
    const val STEPS = "steps"
    const val TRANSLATOR = "translator"
    const val RESOURCES = "resources"
    const val SOS = "sos"
    const val STEP_DETAIL = "step_detail/{stepId}"
    fun stepDetail(stepId: String) = "step_detail/$stepId"
}

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val preferencesRepository = PreferencesRepository(applicationContext)
        val translationRepository = GeminiTranslationRepository()

        setContent {
            val viewModel: AcogidaViewModel = viewModel(
                factory = AcogidaViewModel.Factory(preferencesRepository, translationRepository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val speechHelper = remember { SpeechHelper(applicationContext) }
            val voiceInputHelper = remember { VoiceInputHelper(applicationContext) }
            val speakingId by speechHelper.speakingId.collectAsStateWithLifecycle()
            val ttsNoticeMessage by speechHelper.ttsNoticeMessage.collectAsStateWithLifecycle()
            val isListening by voiceInputHelper.isListening.collectAsStateWithLifecycle()
            val isUsingRecorder by voiceInputHelper.isUsingRecorder.collectAsStateWithLifecycle()
            val listeningPartialText by voiceInputHelper.partialText.collectAsStateWithLifecycle()
            val voiceError by voiceInputHelper.errorMessage.collectAsStateWithLifecycle()

            DisposableEffect(Unit) {
                onDispose {
                    speechHelper.release()
                    voiceInputHelper.release()
                }
            }

            val layoutDirection = if (uiState.languageOption.isRtl) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                AcogidaBilbaoTheme(easyReadMode = uiState.easyReadMode) {
                    AcogidaBilbaoApp(
                        viewModel = viewModel,
                        speakingId = speakingId,
                        ttsNoticeMessage = ttsNoticeMessage,
                        isListening = isListening,
                        isUsingRecorder = isUsingRecorder,
                        listeningPartialText = listeningPartialText,
                        voiceError = voiceError,
                        onSpeak = { id, text, tag -> speechHelper.toggleSpeak(id, text, tag) },
                        onSpeakDirect = { id, text, tag -> speechHelper.speakDirect(id, text, tag) },
                        onClearTtsNotice = { speechHelper.clearNotice() },
                        onStartVoiceInput = { tag, onTextResult, onAudioRecorded ->
                            voiceInputHelper.startListening(tag, onTextResult, onAudioRecorded)
                        },
                        onStopVoiceInput = { voiceInputHelper.stopListening() },
                        onClearVoiceError = { voiceInputHelper.clearError() }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AcogidaBilbaoApp(
    viewModel: AcogidaViewModel,
    speakingId: String?,
    ttsNoticeMessage: String?,
    isListening: Boolean,
    isUsingRecorder: Boolean,
    listeningPartialText: String?,
    voiceError: String?,
    onSpeak: (String, String, String) -> Unit,
    onSpeakDirect: (String, String, String) -> Unit,
    onClearTtsNotice: () -> Unit,
    onStartVoiceInput: (String, (String) -> Unit, (ByteArray, String) -> Unit) -> Unit,
    onStopVoiceInput: () -> Unit,
    onClearVoiceError: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = uiState.strings
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isDetailRoute = currentDestination?.route?.startsWith("step_detail") == true

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = uiState.languageOption,
            strings = strings,
            allowAutoOption = false,
            onSelectLanguage = { picked ->
                if (picked != null) viewModel.selectLanguage(picked)
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showQrDialog) {
        QrShareDialog(
            strings = strings,
            onDismiss = { showQrDialog = false }
        )
    }

    val tabs = listOf(
        TopTab(
            route = Routes.HOME,
            label = strings.navHome,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            testTag = "nav_home"
        ),
        TopTab(
            route = Routes.STEPS,
            label = strings.navSteps,
            selectedIcon = Icons.AutoMirrored.Filled.FormatListBulleted,
            unselectedIcon = Icons.AutoMirrored.Outlined.FormatListBulleted,
            testTag = "nav_steps"
        ),
        TopTab(
            route = Routes.TRANSLATOR,
            label = strings.navTranslator,
            selectedIcon = Icons.Filled.Translate,
            unselectedIcon = Icons.Outlined.Translate,
            testTag = "nav_translator"
        ),
        TopTab(
            route = Routes.RESOURCES,
            label = strings.navResources,
            selectedIcon = Icons.Filled.Apartment,
            unselectedIcon = Icons.Outlined.Apartment,
            testTag = "nav_resources"
        ),
        TopTab(
            route = Routes.SOS,
            label = strings.navSos,
            selectedIcon = Icons.Filled.Emergency,
            unselectedIcon = Icons.Outlined.Emergency,
            testTag = "nav_sos"
        )
    )

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (!isDetailRoute) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        actions = {
                            val isRefreshing = uiState.refreshStatus is CivicRefreshStatus.Loading
                            IconButton(
                                onClick = { viewModel.refreshAllCivicInfo() },
                                enabled = !isRefreshing,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_refresh_btn")
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = strings.refreshInfoButton
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showQrDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_qr_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.QrCode2,
                                    contentDescription = strings.qrShareButton
                                )
                            }
                            TextButton(
                                onClick = { showLanguageDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("topbar_language_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = strings.readingLanguageTitle,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = uiState.languageOption.shortCode,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                if (!useRail && !isDetailRoute) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useRail && !isDetailRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            speakingId = speakingId,
                            onSelectLanguage = viewModel::selectLanguage,
                            onOpenMoreLanguages = { showLanguageDialog = true },
                            onRetryTranslation = viewModel::retryOverviewTranslation,
                            onRefreshInfo = { viewModel.refreshAllCivicInfo() },
                            onToggleEasyRead = viewModel::setEasyReadMode,
                            onOpenStepDetail = { stepId ->
                                navController.navigate(Routes.stepDetail(stepId))
                            },
                            onOpenAllSteps = {
                                viewModel.setCategoryFilter(null)
                                navigateToTab(Routes.STEPS)
                            },
                            onOpenTranslatorTab = { navigateToTab(Routes.TRANSLATOR) },
                            onOpenSosTab = { navigateToTab(Routes.SOS) },
                            onOpenQrShare = { showQrDialog = true },
                            onSpeakMascot = onSpeak
                        )
                    }
                    composable(Routes.STEPS) {
                        StepsListScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateStepSearch,
                            onSelectFilter = viewModel::setStepFilter,
                            onSelectCategory = viewModel::setCategoryFilter,
                            onToggleStepDone = viewModel::toggleStepCompleted,
                            onOpenStepDetail = { stepId ->
                                navController.navigate(Routes.stepDetail(stepId))
                            },
                            onOpenMoreLanguages = { showLanguageDialog = true },
                            onRetryTranslation = viewModel::retryOverviewTranslation,
                            onRefreshInfo = { viewModel.refreshAllCivicInfo() }
                        )
                    }
                    composable(Routes.TRANSLATOR) {
                        TranslatorScreen(
                            uiState = uiState,
                            speakingId = speakingId,
                            ttsNoticeMessage = ttsNoticeMessage,
                            isListening = isListening,
                            isUsingRecorder = isUsingRecorder,
                            listeningPartialText = listeningPartialText,
                            voiceError = voiceError,
                            onInputChange = viewModel::updateTranslatorInput,
                            onSelectSource = viewModel::setTranslatorSource,
                            onSelectTarget = viewModel::setTranslatorTarget,
                            onSwapLanguages = viewModel::swapTranslatorLanguages,
                            onToggleAutoSpeak = viewModel::setAutoSpeakTranslation,
                            onTranslateNow = { cb -> viewModel.translateNow(cb) },
                            onTranscribeAudio = { bytes, mime, cb ->
                                viewModel.transcribeAndTranslateAudio(bytes, mime, cb)
                            },
                            onQuickPhraseClick = { phrase, cb ->
                                viewModel.translateQuickPhrase(phrase, cb)
                            },
                            onStartVoiceInput = onStartVoiceInput,
                            onStopVoiceInput = onStopVoiceInput,
                            onClearVoiceError = onClearVoiceError,
                            onClearTtsNotice = onClearTtsNotice,
                            onSpeak = onSpeak,
                            onSpeakDirect = onSpeakDirect
                        )
                    }
                    composable(Routes.RESOURCES) {
                        ResourcesScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateResourceSearch,
                            onToggleSavedOnly = viewModel::toggleSavedOnlyFilter,
                            onToggleSaveResource = viewModel::toggleResourceSaved,
                            onRefreshInfo = { viewModel.refreshAllCivicInfo() }
                        )
                    }
                    composable(Routes.SOS) {
                        SosPhrasesScreen(
                            uiState = uiState,
                            speakingId = speakingId,
                            onSpeakPhrase = onSpeak
                        )
                    }
                    composable(
                        route = Routes.STEP_DETAIL,
                        arguments = listOf(navArgument("stepId") { type = NavType.StringType })
                    ) { entry ->
                        val stepId = entry.arguments?.getString("stepId").orEmpty()
                        StepDetailScreen(
                            stepId = stepId,
                            uiState = uiState,
                            speakingId = speakingId,
                            onBack = { navController.popBackStack() },
                            onEnsureStepTranslated = { id, force -> viewModel.ensureStepDetailTranslated(id, force) },
                            onOpenMoreLanguages = { showLanguageDialog = true },
                            onRefreshInfo = { id -> viewModel.refreshAllCivicInfo(currentDetailStepId = id) },
                            onToggleDone = viewModel::toggleStepCompleted,
                            onToggleSaveResource = viewModel::toggleResourceSaved,
                            onSpeakGuide = onSpeak
                        )
                    }
                }
            }
        }
    }
}
