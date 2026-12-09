package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.GuideLanguageOption
import com.example.ui.AcogidaUiState
import com.example.ui.TranslatorResultState
import com.example.ui.components.LanguagePickerDialog

@Composable
fun TranslatorScreen(
    uiState: AcogidaUiState,
    speakingId: String?,
    ttsNoticeMessage: String?,
    isListening: Boolean,
    isUsingRecorder: Boolean,
    listeningPartialText: String?,
    voiceError: String?,
    onInputChange: (String) -> Unit,
    onSelectSource: (GuideLanguageOption?) -> Unit,
    onSelectTarget: (GuideLanguageOption) -> Unit,
    onSwapLanguages: () -> Unit,
    onToggleAutoSpeak: (Boolean) -> Unit,
    onTranslateNow: (autoSpeakCallback: ((String, String) -> Unit)?) -> Unit,
    onTranscribeAudio: (ByteArray, String, autoSpeakCallback: ((String, String) -> Unit)?) -> Unit,
    onQuickPhraseClick: (String, autoSpeakCallback: ((String, String) -> Unit)?) -> Unit,
    onStartVoiceInput: (String, (String) -> Unit, (ByteArray, String) -> Unit) -> Unit,
    onStopVoiceInput: () -> Unit,
    onClearVoiceError: () -> Unit,
    onClearTtsNotice: () -> Unit,
    onSpeak: (String, String, String) -> Unit,
    onSpeakDirect: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = uiState.strings
    val translator = uiState.translator
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var pickingSource by remember { mutableStateOf(false) }
    var pickingTarget by remember { mutableStateOf(false) }
    var copiedJustNow by remember { mutableStateOf(false) }
    var micPermissionDenied by remember { mutableStateOf(false) }

    val sourceTtsTag = translator.sourceLanguage?.ttsTag
        ?: if (uiState.languageOption.builtInLanguage != null) uiState.languageOption.ttsTag else "es-ES"

    fun launchSpeechInput() {
        micPermissionDenied = false
        onClearVoiceError()
        onClearTtsNotice()
        onStartVoiceInput(
            sourceTtsTag,
            { recognizedText ->
                onInputChange(recognizedText)
                onTranslateNow { translated, targetTag ->
                    onSpeakDirect("translator_result", translated, targetTag)
                }
            },
            { audioBytes, mimeType ->
                onTranscribeAudio(audioBytes, mimeType) { translated, targetTag ->
                    onSpeakDirect("translator_result", translated, targetTag)
                }
            }
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSpeechInput()
        } else {
            micPermissionDenied = true
        }
    }

    fun onMicButtonClick() {
        if (isListening) {
            onStopVoiceInput()
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            launchSpeechInput()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val quickBilbaoPhrases = remember {
        listOf(
            "Necesito cita para el empadronamiento en Bilbao.",
            "¿Dónde está el centro de salud más cercano?",
            "¿Hablan más despacio o tienen intérprete, por favor?",
            "Quiero sacar o recargar la tarjeta Barik.",
            "Busco orientación en Harreragune."
        )
    }

    if (pickingSource) {
        LanguagePickerDialog(
            currentLanguage = translator.sourceLanguage ?: GuideLanguageOption.ALL_PRESETS.first(),
            strings = strings,
            allowAutoOption = true,
            onSelectLanguage = { onSelectSource(it) },
            onDismiss = { pickingSource = false }
        )
    }

    if (pickingTarget) {
        LanguagePickerDialog(
            currentLanguage = translator.targetLanguage,
            strings = strings,
            allowAutoOption = false,
            onSelectLanguage = { picked ->
                if (picked != null) onSelectTarget(picked)
            },
            onDismiss = { pickingTarget = false }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = strings.translatorTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.translatorSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Source -> Swap -> Target Language Selector Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { pickingSource = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("translator_source_btn")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = strings.translatorFromLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = translator.sourceLanguage?.nativeName ?: strings.translatorAutoDetect,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onSwapLanguages,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("translator_swap_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = "Intercambiar idiomas",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    FilledTonalButton(
                        onClick = { pickingTarget = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("translator_target_btn")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = strings.translatorToLabel,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = translator.targetLanguage.nativeName,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Quick Target Language Pills (ES, EU, EN, FR, Árabe, Chino, Hindi, Ruso)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GuideLanguageOption.QUICK_FEATURED_IDS.forEach { id ->
                        val option = GuideLanguageOption.fromId(id)
                        val selected = translator.targetLanguage.id == option.id
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTarget(option) },
                            label = {
                                Text(
                                    text = option.nativeName.substringBefore(" ("),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("translator_quick_target_${option.id}")
                        )
                    }
                }
            }

            // Conversational Audio <-> Text Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isListening) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                        }
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isListening) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.translatorConversationTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            FilterChip(
                                selected = translator.autoSpeakTranslation,
                                onClick = { onToggleAutoSpeak(!translator.autoSpeakTranslation) },
                                label = {
                                    Text(
                                        text = strings.translatorAutoSpeakLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("translator_autospeak_toggle")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onMicButtonClick() },
                                enabled = !translator.isTranscribingAudio,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("translator_audio_to_text_btn")
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Filled.GraphicEq else Icons.Filled.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isListening) strings.translatorStopListening else strings.translatorSpeakToText)
                            }

                            val currentResult = when (val s = translator.resultState) {
                                is TranslatorResultState.Success -> s.text
                                is TranslatorResultState.Streaming -> s.text
                                else -> translator.inputText
                            }
                            val resultTtsTag = when (translator.resultState) {
                                is TranslatorResultState.Success,
                                is TranslatorResultState.Streaming -> translator.targetLanguage.ttsTag
                                else -> sourceTtsTag
                            }
                            val isPlayingMain = speakingId == "translator_converter_audio"

                            FilledTonalButton(
                                onClick = {
                                    if (currentResult.isNotBlank()) {
                                        onSpeak("translator_converter_audio", currentResult, resultTtsTag)
                                    }
                                },
                                enabled = currentResult.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("translator_text_to_audio_btn")
                            ) {
                                Icon(
                                    imageVector = if (isPlayingMain) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isPlayingMain) strings.stopAudio else strings.translatorListen)
                            }
                        }

                        if (isListening) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = when {
                                    isUsingRecorder -> strings.translatorRecordingHint
                                    !listeningPartialText.isNullOrBlank() ->
                                        "${strings.translatorListeningHint} \"$listeningPartialText\""
                                    else -> strings.translatorListeningHint
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        } else if (translator.isTranscribingAudio) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.translatorTranscribingAudio,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        if (micPermissionDenied) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.translatorMicPermissionDenied,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (!voiceError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = voiceError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        if (!ttsNoticeMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = ttsNoticeMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onClearTtsNotice,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Cerrar aviso",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Input TextField + Translate Button
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        OutlinedTextField(
                            value = translator.inputText,
                            onValueChange = {
                                copiedJustNow = false
                                onInputChange(it)
                            },
                            placeholder = { Text(strings.translatorInputHint) },
                            trailingIcon = {
                                if (translator.inputText.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onInputChange("") },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = null)
                                    }
                                }
                            },
                            minLines = 3,
                            maxLines = 6,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("translator_input_field")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val isLoading = translator.resultState is TranslatorResultState.Loading ||
                            translator.resultState is TranslatorResultState.Streaming

                        Button(
                            onClick = {
                                copiedJustNow = false
                                onTranslateNow { translated, targetTag ->
                                    onSpeakDirect("translator_result", translated, targetTag)
                                }
                            },
                            enabled = translator.inputText.isNotBlank() && !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("translator_submit_btn")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (translator.isTranscribingAudio) {
                                        strings.translatorTranscribingAudio
                                    } else {
                                        strings.translatorTranslating
                                    }
                                )
                            } else {
                                Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.translatorButton)
                            }
                        }
                    }
                }
            }

            // Translation Output / Streaming / Error Card
            when (val resState = translator.resultState) {
                TranslatorResultState.Idle -> Unit
                TranslatorResultState.Loading -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (translator.isTranscribingAudio) {
                                        strings.translatorTranscribingAudio
                                    } else {
                                        strings.translatorTranslating
                                    },
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
                is TranslatorResultState.Streaming,
                is TranslatorResultState.Success -> {
                    val resultText = if (resState is TranslatorResultState.Streaming) {
                        resState.text
                    } else {
                        (resState as TranslatorResultState.Success).text
                    }
                    val speakUtteranceId = "translator_result"
                    val isSpeaking = speakingId == speakUtteranceId

                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "${strings.translatorResultLabel} (${translator.targetLanguage.nativeName})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = resultText,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilledTonalButton(
                                        onClick = {
                                            onSpeak(
                                                speakUtteranceId,
                                                resultText,
                                                translator.targetLanguage.ttsTag
                                            )
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("translator_listen_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isSpeaking) strings.stopAudio else strings.translatorListen)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(resultText))
                                            copiedJustNow = true
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("translator_copy_btn")
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (copiedJustNow) strings.translatorCopied else strings.translatorCopy)
                                    }
                                }
                            }
                        }
                    }
                }
                is TranslatorResultState.Error -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = resState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = { onTranslateNow(null) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(strings.retryLabel)
                                }
                            }
                        }
                    }
                }
            }

            // Quick Bilbao Phrases
            item {
                Text(
                    text = strings.translatorQuickPhrases,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickBilbaoPhrases.forEachIndexed { index, phrase ->
                        AssistChip(
                            onClick = {
                                onQuickPhraseClick(phrase) { translated, targetTag ->
                                    onSpeakDirect("translator_result", translated, targetTag)
                                }
                            },
                            label = {
                                Text(
                                    text = phrase,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quick_phrase_$index")
                        )
                    }
                }
            }

            // Recent History
            if (translator.history.isNotEmpty()) {
                item {
                    Text(
                        text = strings.translatorHistoryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(translator.history, key = { it.id }) { item ->
                    val histId = "hist_${item.id}"
                    val isSpeakingHist = speakingId == histId
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.sourceLabel} → ${item.targetLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = item.originalText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.translatedText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { onSpeak(histId, item.translatedText, item.targetTtsTag) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (isSpeakingHist) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = strings.translatorListen
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
