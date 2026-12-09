package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

private const val SPEECH_TAG = "SpeechHelper"

private data class PendingUtterance(
    val id: String,
    val text: String,
    val languageTag: String
)

class SpeechHelper(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var isInitializing = false
    private var pendingUtterance: PendingUtterance? = null

    private val _speakingId = MutableStateFlow<String?>(null)
    val speakingId: StateFlow<String?> = _speakingId.asStateFlow()

    private val _ttsNoticeMessage = MutableStateFlow<String?>(null)
    val ttsNoticeMessage: StateFlow<String?> = _ttsNoticeMessage.asStateFlow()

    init {
        initTtsEngine()
    }

    private fun initTtsEngine() {
        if (isInitializing) return
        isInitializing = true
        isReady = false
        tts = TextToSpeech(appContext) { status ->
            mainHandler.post {
                isInitializing = false
                isReady = status == TextToSpeech.SUCCESS
                if (isReady) {
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _speakingId.value = utteranceId
                        }

                        override fun onDone(utteranceId: String?) {
                            if (_speakingId.value == utteranceId) {
                                _speakingId.value = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (_speakingId.value == utteranceId) {
                                _speakingId.value = null
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (_speakingId.value == utteranceId) {
                                _speakingId.value = null
                            }
                        }
                    })
                    val queued = pendingUtterance
                    pendingUtterance = null
                    if (queued != null) {
                        speakDirect(queued.id, queued.text, queued.languageTag)
                    }
                } else {
                    pendingUtterance = null
                    _ttsNoticeMessage.value = "El lector de voz del dispositivo no está disponible."
                }
            }
        }
    }

    fun clearNotice() {
        _ttsNoticeMessage.value = null
    }

    fun toggleSpeak(id: String, text: String, languageTag: String) {
        if (_speakingId.value == id) {
            stop()
            return
        }
        speakDirect(id, text, languageTag)
    }

    fun speakDirect(id: String, text: String, languageTag: String) {
        if (text.isBlank()) return
        _ttsNoticeMessage.value = null

        val engine = tts
        if (engine == null) {
            pendingUtterance = PendingUtterance(id, text, languageTag)
            initTtsEngine()
            return
        }
        if (!isReady) {
            pendingUtterance = PendingUtterance(id, text, languageTag)
            return
        }

        val targetLocale = Locale.forLanguageTag(languageTag)
        val availability = engine.isLanguageAvailable(targetLocale)
        if (availability >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = targetLocale
        } else if (languageTag.startsWith("eu") &&
            engine.isLanguageAvailable(Locale("es", "ES")) >= TextToSpeech.LANG_AVAILABLE
        ) {
            engine.language = Locale("es", "ES")
        } else {
            val langLabel = targetLocale.displayLanguage.ifBlank { languageTag }
            _ttsNoticeMessage.value =
                "Este teléfono no tiene instalada la voz de audio para $langLabel ($languageTag). Puedes descargarla en Ajustes > Síntesis de voz."
            return
        }

        engine.setSpeechRate(0.92f)
        val params = Bundle()
        _speakingId.value = id
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, id)
        if (result == TextToSpeech.ERROR) {
            _speakingId.value = null
            _ttsNoticeMessage.value = "No se pudo reproducir el audio en este momento."
        }
    }

    fun stop() {
        pendingUtterance = null
        tts?.stop()
        _speakingId.value = null
    }

    fun release() {
        pendingUtterance = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
        _speakingId.value = null
    }
}

class VoiceInputHelper(context: Context) {
    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null
    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null
    private var preferRecorderFallback = false

    private var activeOnTextResult: ((String) -> Unit)? = null
    private var activeOnAudioRecorded: ((ByteArray, String) -> Unit)? = null

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _isUsingRecorder = MutableStateFlow(false)
    val isUsingRecorder: StateFlow<Boolean> = _isUsingRecorder.asStateFlow()

    private val _partialText = MutableStateFlow<String?>(null)
    val partialText: StateFlow<String?> = _partialText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() {
        _errorMessage.value = null
    }

    fun startListening(
        languageTag: String,
        onFinalResult: (String) -> Unit,
        onAudioRecorded: (ByteArray, String) -> Unit
    ) {
        _errorMessage.value = null
        cancelInternal()
        activeOnTextResult = onFinalResult
        activeOnAudioRecorded = onAudioRecorded

        val canUseSpeechRecognizer = !preferRecorderFallback && SpeechRecognizer.isRecognitionAvailable(appContext)
        if (!canUseSpeechRecognizer) {
            startMediaRecorderInternal()
            return
        }

        _isUsingRecorder.value = false
        val sr = SpeechRecognizer.createSpeechRecognizer(appContext)
        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _isListening.value = true
                _partialText.value = ""
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                if (!_isUsingRecorder.value) {
                    _isListening.value = false
                }
            }

            override fun onError(error: Int) {
                val shouldSwitchToRecorder = error == SpeechRecognizer.ERROR_CLIENT ||
                    error == SpeechRecognizer.ERROR_SERVER ||
                    error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                    error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                    error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY

                destroySpeechRecognizer()

                if (shouldSwitchToRecorder) {
                    preferRecorderFallback = true
                    startMediaRecorderInternal()
                    return
                }

                _isListening.value = false
                _partialText.value = null
                _errorMessage.value = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No se escuchó ninguna frase. Inténtalo de nuevo."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Tiempo de espera agotado al escuchar."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Falta permiso de micrófono."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Se necesita conexión para el dictado por voz."
                    else -> "No se pudo reconocer el audio."
                }
            }

            override fun onResults(results: Bundle?) {
                _isListening.value = false
                _partialText.value = null
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()?.trim().orEmpty()
                if (best.isNotEmpty()) {
                    activeOnTextResult?.invoke(best)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    _partialText.value = text
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        try {
            _isListening.value = true
            sr.startListening(intent)
        } catch (e: Exception) {
            Log.w(SPEECH_TAG, "SpeechRecognizer failed to start; falling back to MediaRecorder", e)
            destroySpeechRecognizer()
            preferRecorderFallback = true
            startMediaRecorderInternal()
        }
    }

    private fun startMediaRecorderInternal() {
        _partialText.value = null
        val outFile = File(appContext.cacheDir, "bilbao_voice_clip.m4a")
        if (outFile.exists()) {
            outFile.delete()
        }
        recordingFile = outFile

        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(64_000)
                setAudioSamplingRate(16_000)
                setMaxDuration(45_000)
                setOutputFile(outFile.absolutePath)
                setOnInfoListener { _, what, _ ->
                    if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                        stopListening()
                    }
                }
                prepare()
                start()
            }
            mediaRecorder = recorder
            _isUsingRecorder.value = true
            _isListening.value = true
        } catch (e: Exception) {
            Log.e(SPEECH_TAG, "Failed to start MediaRecorder", e)
            try {
                recorder.release()
            } catch (_: Exception) {
            }
            mediaRecorder = null
            outFile.delete()
            recordingFile = null
            _isUsingRecorder.value = false
            _isListening.value = false
            _errorMessage.value = "No se pudo acceder al micrófono de este dispositivo."
        }
    }

    fun stopListening() {
        if (_isUsingRecorder.value && mediaRecorder != null) {
            finishMediaRecorderAndEmit()
            return
        }
        _isListening.value = false
        _partialText.value = null
        try {
            recognizer?.stopListening()
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }

    private fun finishMediaRecorderAndEmit() {
        val recorder = mediaRecorder
        val file = recordingFile
        val callback = activeOnAudioRecorded
        mediaRecorder = null
        recordingFile = null
        _isListening.value = false
        _isUsingRecorder.value = false
        _partialText.value = null

        var recordedOk = false
        try {
            recorder?.stop()
            recordedOk = true
        } catch (e: Exception) {
            Log.w(SPEECH_TAG, "MediaRecorder stop failed (too short or invalid)", e)
        } finally {
            try {
                recorder?.reset()
                recorder?.release()
            } catch (_: Exception) {
            }
        }

        try {
            if (recordedOk && file != null && file.exists() && file.length() > 1024L) {
                val bytes = file.readBytes()
                if (bytes.isNotEmpty()) {
                    callback?.invoke(bytes, "audio/mp4")
                } else {
                    _errorMessage.value = "No se capturó audio. Habla un poco más cerca del micrófono."
                }
            } else {
                _errorMessage.value = "Grabación demasiado corta. Toca el micrófono y habla una frase."
            }
        } catch (e: Exception) {
            Log.e(SPEECH_TAG, "Failed reading recorded audio", e)
            _errorMessage.value = "No se pudo procesar el audio grabado."
        } finally {
            file?.delete()
        }
    }

    private fun destroySpeechRecognizer() {
        try {
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
    }

    private fun cancelInternal() {
        _isListening.value = false
        _isUsingRecorder.value = false
        _partialText.value = null
        destroySpeechRecognizer()
        try {
            mediaRecorder?.reset()
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
        recordingFile?.delete()
        recordingFile = null
    }

    fun release() {
        activeOnTextResult = null
        activeOnAudioRecorded = null
        cancelInternal()
    }
}

object IntentHelper {
    fun dialPhone(context: Context, phoneNumber: String) {
        val clean = phoneNumber.replace(" ", "")
        launchSafely(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
    }

    fun openMap(context: Context, geoUri: String) {
        launchSafely(context, Intent(Intent.ACTION_VIEW, Uri.parse(geoUri)))
    }

    fun openUrl(context: Context, url: String) {
        launchSafely(context, Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun sendEmail(context: Context, email: String) {
        launchSafely(context, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")))
    }

    fun shareText(context: Context, subject: String, text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No se encontró una aplicación para compartir", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchSafely(context: Context, intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No se encontró una aplicación para abrir este enlace", Toast.LENGTH_SHORT).show()
        }
    }
}
