package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BilbaoGuideContent
import com.example.data.BilbaoResourcesData
import com.example.data.GeminiTranslationRepository
import com.example.data.LocalizedUiText
import com.example.data.PreferencesRepository
import com.example.data.UiStrings
import com.example.model.AppLanguage
import com.example.model.BilbaoResource
import com.example.model.CivicRefreshMetadata
import com.example.model.EmergencyContact
import com.example.model.GuideCategory
import com.example.model.GuideLanguageOption
import com.example.model.GuideStep
import com.example.model.TranslationHistoryItem
import com.example.model.UsefulPhrase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "AcogidaViewModel"

enum class StepFilter {
    ALL, PENDING, DONE
}

sealed interface GuideTranslationStatus {
    data object Idle : GuideTranslationStatus
    data object Loading : GuideTranslationStatus
    data object Ready : GuideTranslationStatus
    data class Error(val message: String) : GuideTranslationStatus
}

sealed interface CivicRefreshStatus {
    data object Idle : CivicRefreshStatus
    data object Loading : CivicRefreshStatus
    data object Success : CivicRefreshStatus
    data class Error(val message: String) : CivicRefreshStatus
}

sealed interface TranslatorResultState {
    data object Idle : TranslatorResultState
    data object Loading : TranslatorResultState
    data class Streaming(val text: String) : TranslatorResultState
    data class Success(val text: String) : TranslatorResultState
    data class Error(val message: String) : TranslatorResultState
}

data class TranslatorState(
    val sourceLanguage: GuideLanguageOption? = null, // null = Auto-detect
    val targetLanguage: GuideLanguageOption = GuideLanguageOption.ALL_PRESETS.first(),
    val inputText: String = "",
    val autoSpeakTranslation: Boolean = true,
    val isTranscribingAudio: Boolean = false,
    val resultState: TranslatorResultState = TranslatorResultState.Idle,
    val history: List<TranslationHistoryItem> = emptyList()
)

data class AcogidaUiState(
    val languageOption: GuideLanguageOption = GuideLanguageOption.ALL_PRESETS.first(),
    val baseUiLanguage: AppLanguage = AppLanguage.ES,
    val easyReadMode: Boolean = false,
    val completedStepIds: Set<String> = emptySet(),
    val savedResourceIds: Set<String> = emptySet(),
    val strings: UiStrings = LocalizedUiText.get(AppLanguage.ES),
    val allSteps: List<GuideStep> = BilbaoGuideContent.getSteps(AppLanguage.ES),
    val filteredSteps: List<GuideStep> = BilbaoGuideContent.getSteps(AppLanguage.ES),
    val detailedStepOverrides: Map<String, GuideStep> = emptyMap(),
    val overviewTranslationStatus: GuideTranslationStatus = GuideTranslationStatus.Idle,
    val detailTranslationStatus: GuideTranslationStatus = GuideTranslationStatus.Idle,
    val allResources: List<BilbaoResource> = BilbaoResourcesData.getResources(AppLanguage.ES),
    val filteredResources: List<BilbaoResource> = BilbaoResourcesData.getResources(AppLanguage.ES),
    val emergencyContacts: List<EmergencyContact> = BilbaoResourcesData.getEmergencyContacts(AppLanguage.ES),
    val usefulPhrases: List<UsefulPhrase> = BilbaoResourcesData.getUsefulPhrases(),
    val stepSearchQuery: String = "",
    val stepFilter: StepFilter = StepFilter.ALL,
    val selectedCategory: GuideCategory? = null,
    val resourceSearchQuery: String = "",
    val savedOnlyFilter: Boolean = false,
    val translator: TranslatorState = TranslatorState(),
    val refreshMetadata: CivicRefreshMetadata = CivicRefreshMetadata(),
    val refreshStatus: CivicRefreshStatus = CivicRefreshStatus.Idle
) {
    val completedCount: Int get() = allSteps.count { it.id in completedStepIds }
    val totalStepsCount: Int get() = allSteps.size
    val nextRecommendedStep: GuideStep?
        get() = allSteps.firstOrNull { it.id !in completedStepIds } ?: allSteps.firstOrNull()

    fun getStepForDetail(stepId: String): GuideStep? =
        detailedStepOverrides[stepId] ?: allSteps.firstOrNull { it.id == stepId }
}

private data class FilterState(
    val stepSearchQuery: String = "",
    val stepFilter: StepFilter = StepFilter.ALL,
    val selectedCategory: GuideCategory? = null,
    val resourceSearchQuery: String = "",
    val savedOnlyFilter: Boolean = false
)

private data class AiCacheState(
    val overviewCache: Map<String, List<GuideStep>> = emptyMap(),
    val detailCache: Map<Pair<String, String>, GuideStep> = emptyMap(),
    val resourcesCache: Map<String, List<BilbaoResource>> = emptyMap(),
    val overviewStatus: GuideTranslationStatus = GuideTranslationStatus.Idle,
    val detailStatus: GuideTranslationStatus = GuideTranslationStatus.Idle
)

class AcogidaViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val translationRepository: GeminiTranslationRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())
    private val aiCacheState = MutableStateFlow(AiCacheState())
    private val translatorState = MutableStateFlow(TranslatorState())
    private val refreshStatusState = MutableStateFlow<CivicRefreshStatus>(CivicRefreshStatus.Idle)

    private var overviewJob: Job? = null
    private var detailJob: Job? = null
    private var translateJob: Job? = null
    private var refreshJob: Job? = null

    val uiState: StateFlow<AcogidaUiState> = combine(
        preferencesRepository.preferencesFlow,
        filterState,
        aiCacheState,
        translatorState,
        refreshStatusState
    ) { prefs, filters, aiCache, translator, refreshStatus ->
        val langOption = prefs.languageOption
        val baseLang = prefs.baseUiLanguage
        val hasRefreshedData = prefs.refreshedSpanishSteps != null
        val canonicalSpanishSteps = prefs.refreshedSpanishSteps ?: BilbaoGuideContent.getSteps(AppLanguage.ES)
        val canonicalSpanishResources = prefs.refreshedSpanishResources ?: BilbaoResourcesData.getResources(AppLanguage.ES)

        val allSteps = when {
            langOption.id == "es" -> canonicalSpanishSteps
            langOption.builtInLanguage != null && !hasRefreshedData ->
                BilbaoGuideContent.getSteps(langOption.builtInLanguage)
            else -> aiCache.overviewCache[langOption.id]
                ?: if (langOption.builtInLanguage != null) {
                    BilbaoGuideContent.getSteps(langOption.builtInLanguage)
                } else {
                    canonicalSpanishSteps
                }
        }

        val detailOverridesForLang = if (langOption.id == "es" || (langOption.builtInLanguage != null && !hasRefreshedData)) {
            emptyMap()
        } else {
            aiCache.detailCache
                .filterKeys { it.first == langOption.id }
                .mapKeys { it.key.second }
        }

        val allResources = when {
            langOption.id == "es" -> canonicalSpanishResources
            langOption.builtInLanguage != null && !hasRefreshedData ->
                BilbaoResourcesData.getResources(langOption.builtInLanguage)
            else -> aiCache.resourcesCache[langOption.id]
                ?: if (langOption.builtInLanguage != null) {
                    BilbaoResourcesData.getResources(langOption.builtInLanguage)
                } else {
                    canonicalSpanishResources
                }
        }

        val stepQuery = filters.stepSearchQuery.trim().lowercase()
        val filteredSteps = allSteps.filter { step ->
            val matchesQuery = stepQuery.isEmpty() ||
                step.title.lowercase().contains(stepQuery) ||
                step.shortSummary.lowercase().contains(stepQuery) ||
                step.easyReadBox.lowercase().contains(stepQuery)
            val isDone = step.id in prefs.completedStepIds
            val matchesStatus = when (filters.stepFilter) {
                StepFilter.ALL -> true
                StepFilter.PENDING -> !isDone
                StepFilter.DONE -> isDone
            }
            val matchesCat = filters.selectedCategory == null || step.category == filters.selectedCategory
            matchesQuery && matchesStatus && matchesCat
        }

        val resQuery = filters.resourceSearchQuery.trim().lowercase()
        val filteredResources = allResources.filter { res ->
            val matchesQuery = resQuery.isEmpty() ||
                res.name.lowercase().contains(resQuery) ||
                res.district.lowercase().contains(resQuery) ||
                res.address.lowercase().contains(resQuery) ||
                res.description.lowercase().contains(resQuery)
            val matchesSaved = !filters.savedOnlyFilter || res.id in prefs.savedResourceIds
            matchesQuery && matchesSaved
        }

        AcogidaUiState(
            languageOption = langOption,
            baseUiLanguage = baseLang,
            easyReadMode = prefs.easyReadMode,
            completedStepIds = prefs.completedStepIds,
            savedResourceIds = prefs.savedResourceIds,
            strings = LocalizedUiText.get(baseLang),
            allSteps = allSteps,
            filteredSteps = filteredSteps,
            detailedStepOverrides = detailOverridesForLang,
            overviewTranslationStatus = if (langOption.requiresAiTranslation) aiCache.overviewStatus else GuideTranslationStatus.Idle,
            detailTranslationStatus = if (langOption.requiresAiTranslation) aiCache.detailStatus else GuideTranslationStatus.Idle,
            allResources = allResources,
            filteredResources = filteredResources,
            emergencyContacts = BilbaoResourcesData.getEmergencyContacts(baseLang),
            usefulPhrases = BilbaoResourcesData.getUsefulPhrases(),
            stepSearchQuery = filters.stepSearchQuery,
            stepFilter = filters.stepFilter,
            selectedCategory = filters.selectedCategory,
            resourceSearchQuery = filters.resourceSearchQuery,
            savedOnlyFilter = filters.savedOnlyFilter,
            translator = translator,
            refreshMetadata = prefs.refreshMetadata,
            refreshStatus = refreshStatus
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AcogidaUiState()
    )

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                val needsTranslatedRefresh = prefs.languageOption.id != "es" &&
                    (prefs.languageOption.requiresAiTranslation || prefs.refreshedSpanishSteps != null)
                if (needsTranslatedRefresh) {
                    ensureOverviewTranslated(
                        option = prefs.languageOption,
                        baseStepsOverride = prefs.refreshedSpanishSteps
                    )
                    if (prefs.refreshedSpanishResources != null) {
                        ensureResourcesTranslated(
                            option = prefs.languageOption,
                            baseResourcesOverride = prefs.refreshedSpanishResources
                        )
                    }
                }
            }
        }
    }

    fun refreshAllCivicInfo(currentDetailStepId: String? = null) {
        if (refreshStatusState.value is CivicRefreshStatus.Loading) return
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            refreshStatusState.value = CivicRefreshStatus.Loading
            try {
                val prefs = preferencesRepository.preferencesFlow.first()
                val currentSteps = prefs.refreshedSpanishSteps ?: BilbaoGuideContent.getSteps(AppLanguage.ES)
                val currentResources = prefs.refreshedSpanishResources ?: BilbaoResourcesData.getResources(AppLanguage.ES)

                val refreshed = translationRepository.refreshBilbaoCivicInfo(
                    currentSpanishSteps = currentSteps,
                    currentSpanishResources = currentResources
                )

                val option = prefs.languageOption
                val localizedSummary = if (option.id != "es" && refreshed.summaryNote.isNotBlank()) {
                    try {
                        translationRepository.translateTextStreaming(
                            text = refreshed.summaryNote,
                            sourceLanguageEnglishName = "Spanish",
                            targetLanguageEnglishName = option.englishName,
                            onPartialUpdate = {}
                        ).ifBlank { refreshed.summaryNote }
                    } catch (_: Exception) {
                        refreshed.summaryNote
                    }
                } else {
                    refreshed.summaryNote
                }

                val metadata = CivicRefreshMetadata(
                    lastUpdatedEpochMs = refreshed.updatedAtEpochMs,
                    summaryNote = localizedSummary,
                    sources = refreshed.sources
                )

                preferencesRepository.saveRefreshedCivicData(
                    steps = refreshed.steps,
                    resources = refreshed.resources,
                    metadata = metadata
                )

                // Clear cached AI translations so every view shows the newly refreshed data
                aiCacheState.value = AiCacheState()

                if (option.id != "es") {
                    ensureOverviewTranslated(option, force = true, baseStepsOverride = refreshed.steps)
                    ensureResourcesTranslated(option, force = true, baseResourcesOverride = refreshed.resources)
                    if (!currentDetailStepId.isNullOrBlank()) {
                        ensureStepDetailTranslated(currentDetailStepId, force = true, baseStepsOverride = refreshed.steps)
                    }
                }

                refreshStatusState.value = CivicRefreshStatus.Success
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Civic info refresh timed out", e)
                refreshStatusState.value = CivicRefreshStatus.Error(
                    "Tiempo de espera agotado al actualizar. Inténtalo de nuevo."
                )
            } catch (e: CancellationException) {
                refreshStatusState.value = CivicRefreshStatus.Idle
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Civic info refresh failed", e)
                refreshStatusState.value = CivicRefreshStatus.Error(
                    e.localizedMessage ?: "No se pudo actualizar la información."
                )
            }
        }
    }

    fun selectLanguage(option: GuideLanguageOption) {
        viewModelScope.launch {
            preferencesRepository.setLanguageOption(option)
        }
        if (option.requiresAiTranslation) {
            translatorState.value = translatorState.value.copy(targetLanguage = option)
            ensureOverviewTranslated(option)
        } else {
            aiCacheState.value = aiCacheState.value.copy(
                overviewStatus = GuideTranslationStatus.Idle,
                detailStatus = GuideTranslationStatus.Idle
            )
        }
    }

    fun retryOverviewTranslation() {
        val currentOption = uiState.value.languageOption
        if (currentOption.requiresAiTranslation) {
            ensureOverviewTranslated(currentOption, force = true)
        }
    }

    private fun ensureResourcesTranslated(
        option: GuideLanguageOption,
        force: Boolean = false,
        baseResourcesOverride: List<BilbaoResource>? = null
    ) {
        if (option.id == "es") return
        if (!force && aiCacheState.value.resourcesCache.containsKey(option.id)) return
        viewModelScope.launch {
            try {
                val baseRes = baseResourcesOverride
                    ?: preferencesRepository.preferencesFlow.first().refreshedSpanishResources
                    ?: BilbaoResourcesData.getResources(AppLanguage.ES)
                val translated = translationRepository.translateResourcesList(baseRes, option)
                val updatedMap = aiCacheState.value.resourcesCache.toMutableMap().apply {
                    put(option.id, translated)
                }
                aiCacheState.value = aiCacheState.value.copy(resourcesCache = updatedMap)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Resource list translation failed cleanly", e)
            }
        }
    }

    private fun ensureOverviewTranslated(
        option: GuideLanguageOption,
        force: Boolean = false,
        baseStepsOverride: List<GuideStep>? = null
    ) {
        if (option.id == "es") return
        if (!force && aiCacheState.value.overviewCache.containsKey(option.id)) {
            aiCacheState.value = aiCacheState.value.copy(overviewStatus = GuideTranslationStatus.Ready)
            return
        }

        overviewJob?.cancel()
        overviewJob = viewModelScope.launch {
            aiCacheState.value = aiCacheState.value.copy(overviewStatus = GuideTranslationStatus.Loading)
            try {
                val spanishSteps = baseStepsOverride
                    ?: preferencesRepository.preferencesFlow.first().refreshedSpanishSteps
                    ?: BilbaoGuideContent.getSteps(AppLanguage.ES)
                val translated = translationRepository.translateStepsOverview(spanishSteps, option)
                val updatedMap = aiCacheState.value.overviewCache.toMutableMap().apply {
                    put(option.id, translated)
                }
                aiCacheState.value = aiCacheState.value.copy(
                    overviewCache = updatedMap,
                    overviewStatus = GuideTranslationStatus.Ready
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Overview translation timed out", e)
                aiCacheState.value = aiCacheState.value.copy(
                    overviewStatus = GuideTranslationStatus.Error("Tiempo de espera agotado al traducir la guía.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Overview translation failed", e)
                aiCacheState.value = aiCacheState.value.copy(
                    overviewStatus = GuideTranslationStatus.Error(
                        e.localizedMessage ?: "Error al traducir la guía."
                    )
                )
            }
        }
    }

    fun ensureStepDetailTranslated(
        stepId: String,
        force: Boolean = false,
        baseStepsOverride: List<GuideStep>? = null
    ) {
        val option = uiState.value.languageOption
        if (option.id == "es") {
            aiCacheState.value = aiCacheState.value.copy(detailStatus = GuideTranslationStatus.Idle)
            return
        }
        val cacheKey = option.id to stepId
        if (!force && aiCacheState.value.detailCache.containsKey(cacheKey)) {
            aiCacheState.value = aiCacheState.value.copy(detailStatus = GuideTranslationStatus.Ready)
            return
        }

        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            val prefs = preferencesRepository.preferencesFlow.first()
            val refreshedSteps = baseStepsOverride ?: prefs.refreshedSpanishSteps
            if (option.builtInLanguage != null && refreshedSteps == null) {
                aiCacheState.value = aiCacheState.value.copy(detailStatus = GuideTranslationStatus.Idle)
                return@launch
            }
            val spanishStep = (refreshedSteps ?: BilbaoGuideContent.getSteps(AppLanguage.ES))
                .firstOrNull { it.id == stepId } ?: return@launch

            aiCacheState.value = aiCacheState.value.copy(detailStatus = GuideTranslationStatus.Loading)
            try {
                val translated = translationRepository.translateStepDetail(spanishStep, option)
                val updatedMap = aiCacheState.value.detailCache.toMutableMap().apply {
                    put(cacheKey, translated)
                }
                aiCacheState.value = aiCacheState.value.copy(
                    detailCache = updatedMap,
                    detailStatus = GuideTranslationStatus.Ready
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Step detail translation timed out", e)
                aiCacheState.value = aiCacheState.value.copy(
                    detailStatus = GuideTranslationStatus.Error("Tiempo de espera agotado al traducir este paso.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Step detail translation failed", e)
                aiCacheState.value = aiCacheState.value.copy(
                    detailStatus = GuideTranslationStatus.Error(
                        e.localizedMessage ?: "Error al traducir este paso."
                    )
                )
            }
        }
    }

    // Translator actions
    fun updateTranslatorInput(text: String) {
        translatorState.value = translatorState.value.copy(inputText = text)
    }

    fun setTranslatorSource(option: GuideLanguageOption?) {
        translatorState.value = translatorState.value.copy(sourceLanguage = option)
    }

    fun setTranslatorTarget(option: GuideLanguageOption) {
        translatorState.value = translatorState.value.copy(targetLanguage = option)
    }

    fun swapTranslatorLanguages() {
        val current = translatorState.value
        val oldSource = current.sourceLanguage
        val oldTarget = current.targetLanguage
        if (oldSource != null) {
            translatorState.value = current.copy(
                sourceLanguage = oldTarget,
                targetLanguage = oldSource
            )
        } else {
            // Auto -> Spanish if target isn't Spanish, else English
            val newTarget = if (oldTarget.id == "es") {
                GuideLanguageOption.fromId("en")
            } else {
                GuideLanguageOption.fromId("es")
            }
            translatorState.value = current.copy(
                sourceLanguage = oldTarget,
                targetLanguage = newTarget
            )
        }
    }

    fun setAutoSpeakTranslation(enabled: Boolean) {
        translatorState.value = translatorState.value.copy(autoSpeakTranslation = enabled)
    }

    fun translateQuickPhrase(phraseText: String, onCompletedSpeak: ((String, String) -> Unit)? = null) {
        translatorState.value = translatorState.value.copy(inputText = phraseText)
        translateNow(onCompletedSpeak)
    }

    fun translateNow(onCompletedSpeak: ((String, String) -> Unit)? = null) {
        val current = translatorState.value
        val input = current.inputText.trim()
        if (input.isEmpty()) return

        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            translatorState.value = translatorState.value.copy(
                resultState = TranslatorResultState.Loading
            )
            try {
                val translated = translationRepository.translateTextStreaming(
                    text = input,
                    sourceLanguageEnglishName = current.sourceLanguage?.englishName,
                    targetLanguageEnglishName = current.targetLanguage.englishName,
                    onPartialUpdate = { partial ->
                        translatorState.value = translatorState.value.copy(
                            resultState = TranslatorResultState.Streaming(partial)
                        )
                    }
                )
                if (translated.isNotBlank()) {
                    val historyItem = TranslationHistoryItem(
                        id = "${System.currentTimeMillis()}",
                        sourceLabel = current.sourceLanguage?.shortCode ?: "AUTO",
                        targetLabel = current.targetLanguage.shortCode,
                        originalText = input,
                        translatedText = translated,
                        targetTtsTag = current.targetLanguage.ttsTag
                    )
                    val updatedHistory = (listOf(historyItem) + translatorState.value.history).take(10)
                    translatorState.value = translatorState.value.copy(
                        resultState = TranslatorResultState.Success(translated),
                        history = updatedHistory
                    )
                    if (translatorState.value.autoSpeakTranslation) {
                        onCompletedSpeak?.invoke(translated, current.targetLanguage.ttsTag)
                    }
                } else {
                    translatorState.value = translatorState.value.copy(
                        resultState = TranslatorResultState.Error("El traductor devolvió una respuesta vacía.")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Translation timed out", e)
                translatorState.value = translatorState.value.copy(
                    resultState = TranslatorResultState.Error("Tiempo de espera agotado. Inténtalo de nuevo.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Translation failed", e)
                translatorState.value = translatorState.value.copy(
                    resultState = TranslatorResultState.Error(
                        e.localizedMessage ?: "No se pudo traducir el texto."
                    )
                )
            }
        }
    }

    fun transcribeAndTranslateAudio(
        audioBytes: ByteArray,
        mimeType: String,
        onCompletedSpeak: ((String, String) -> Unit)? = null
    ) {
        if (audioBytes.isEmpty()) return
        val current = translatorState.value

        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            translatorState.value = translatorState.value.copy(
                isTranscribingAudio = true,
                resultState = TranslatorResultState.Loading
            )
            try {
                val audioResult = translationRepository.transcribeAndTranslateAudio(
                    audioBytes = audioBytes,
                    mimeType = mimeType,
                    sourceLanguageEnglishName = current.sourceLanguage?.englishName,
                    targetLanguageEnglishName = current.targetLanguage.englishName
                )
                if (audioResult.transcript.isNotBlank() && audioResult.translation.isNotBlank()) {
                    val historyItem = TranslationHistoryItem(
                        id = "${System.currentTimeMillis()}",
                        sourceLabel = current.sourceLanguage?.shortCode ?: "VOZ",
                        targetLabel = current.targetLanguage.shortCode,
                        originalText = audioResult.transcript,
                        translatedText = audioResult.translation,
                        targetTtsTag = current.targetLanguage.ttsTag
                    )
                    val updatedHistory = (listOf(historyItem) + translatorState.value.history).take(10)
                    translatorState.value = translatorState.value.copy(
                        inputText = audioResult.transcript,
                        isTranscribingAudio = false,
                        resultState = TranslatorResultState.Success(audioResult.translation),
                        history = updatedHistory
                    )
                    if (translatorState.value.autoSpeakTranslation) {
                        onCompletedSpeak?.invoke(audioResult.translation, current.targetLanguage.ttsTag)
                    }
                } else {
                    translatorState.value = translatorState.value.copy(
                        isTranscribingAudio = false,
                        resultState = TranslatorResultState.Error("No se escuchó voz clara en la grabación. Inténtalo de nuevo.")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Audio transcription timed out", e)
                translatorState.value = translatorState.value.copy(
                    isTranscribingAudio = false,
                    resultState = TranslatorResultState.Error("Tiempo de espera agotado al transcribir el audio.")
                )
            } catch (e: CancellationException) {
                translatorState.value = translatorState.value.copy(isTranscribingAudio = false)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audio transcription failed", e)
                translatorState.value = translatorState.value.copy(
                    isTranscribingAudio = false,
                    resultState = TranslatorResultState.Error(
                        e.localizedMessage ?: "No se pudo transcribir el audio."
                    )
                )
            }
        }
    }

    fun setEasyReadMode(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setEasyReadMode(enabled) }
    }

    fun toggleStepCompleted(stepId: String) {
        viewModelScope.launch { preferencesRepository.toggleStepCompleted(stepId) }
    }

    fun toggleResourceSaved(resourceId: String) {
        viewModelScope.launch { preferencesRepository.toggleResourceSaved(resourceId) }
    }

    fun updateStepSearch(query: String) {
        filterState.value = filterState.value.copy(stepSearchQuery = query)
    }

    fun setStepFilter(filter: StepFilter) {
        filterState.value = filterState.value.copy(stepFilter = filter)
    }

    fun setCategoryFilter(category: GuideCategory?) {
        filterState.value = filterState.value.copy(selectedCategory = category)
    }

    fun updateResourceSearch(query: String) {
        filterState.value = filterState.value.copy(resourceSearchQuery = query)
    }

    fun toggleSavedOnlyFilter() {
        filterState.value = filterState.value.copy(savedOnlyFilter = !filterState.value.savedOnlyFilter)
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val translationRepository: GeminiTranslationRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AcogidaViewModel(preferencesRepository, translationRepository) as T
        }
    }
}
