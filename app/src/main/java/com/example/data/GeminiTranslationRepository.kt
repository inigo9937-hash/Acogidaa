package com.example.data

import android.util.Log
import com.example.model.BilbaoResource
import com.example.model.GuideLanguageOption
import com.example.model.GuideStep
import com.example.model.VerifiedSource
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "GeminiTranslationRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AudioTranslationResult(
    val transcript: String,
    val translation: String
)

data class RefreshedCivicData(
    val steps: List<GuideStep>,
    val resources: List<BilbaoResource>,
    val summaryNote: String,
    val sources: List<VerifiedSource>,
    val updatedAtEpochMs: Long
)

class GeminiTranslationRepository {

    private val translatorInstruction = content {
        text(
            "You are a clear, empathetic civic translator for newcomers arriving in Bilbao (Basque Country, Spain). " +
                "Translate accurately into simple, natural, easy-to-read language. " +
                "Preserve local Bilbao proper nouns (like Harreragune, Osakidetza, Barik, Lanbide, San Agustín, Padrón) when helpful so the user recognizes signs and offices. " +
                "Return ONLY the translated text without quotes, notes, or markdown."
        )
    }

    private val stepDetailSchema = Schema.obj(
        properties = mapOf(
            "costTag" to Schema.string(description = "Translated short tag like Free / Appointment"),
            "title" to Schema.string(description = "Translated step title"),
            "shortSummary" to Schema.string(description = "Translated 1-sentence summary"),
            "easyReadBox" to Schema.string(description = "Translated Easy-Read highlight summary"),
            "whyItMatters" to Schema.string(description = "Translated explanation of why it matters"),
            "documentsNeeded" to Schema.array(
                items = Schema.string(),
                description = "Translated list of required documents"
            ),
            "instructions" to Schema.array(
                items = Schema.string(),
                description = "Translated ordered instructions"
            ),
            "importantTip" to Schema.string(description = "Translated important tip")
        )
    )

    private val stepSummaryBatchSchema = Schema.obj(
        properties = mapOf(
            "steps" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(description = "Original step id unchanged"),
                        "costTag" to Schema.string(description = "Translated short cost/appointment tag"),
                        "title" to Schema.string(description = "Translated title"),
                        "shortSummary" to Schema.string(description = "Translated short summary"),
                        "easyReadBox" to Schema.string(description = "Translated easy-read box")
                    )
                ),
                description = "List of translated step summaries"
            )
        )
    )

    private val primaryTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = translatorInstruction
        )
    }

    private val fallbackTextModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = translatorInstruction
        )
    }

    private fun stepDetailConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = stepDetailSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryStepDetailModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = stepDetailConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackStepDetailModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = stepDetailConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun batchStepsConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = stepSummaryBatchSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryBatchStepsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = batchStepsConfig(ThinkingLevel.LOW)
        )
    }

    private val audioTranslationSchema = Schema.obj(
        properties = mapOf(
            "transcript" to Schema.string(description = "Exact verbatim transcription of the spoken audio in its original language"),
            "translation" to Schema.string(description = "Natural, clear translation of the spoken audio into the target language")
        )
    )

    private fun audioConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = audioTranslationSchema
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryAudioModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = audioConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackAudioModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = audioConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val fallbackBatchStepsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = batchStepsConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryGroundedSearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            tools = listOf(Tool.googleSearch())
        )
    }

    private val fallbackGroundedSearchModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            tools = listOf(Tool.googleSearch())
        )
    }

    private val refreshSyncSchema = Schema.obj(
        properties = mapOf(
            "summaryNote" to Schema.string(description = "Brief 1-2 sentence Spanish Easy-Read note summarizing what was verified or updated today"),
            "steps" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(description = "Original step id unchanged"),
                        "costTag" to Schema.string(description = "Updated short cost/appointment tag in Spanish"),
                        "title" to Schema.string(description = "Clear Easy-Read Spanish step title"),
                        "shortSummary" to Schema.string(description = "Updated 1-sentence summary in Spanish"),
                        "easyReadBox" to Schema.string(description = "Updated Easy-Read summary box in Spanish"),
                        "whyItMatters" to Schema.string(description = "Updated explanation in Spanish"),
                        "documentsNeeded" to Schema.array(items = Schema.string()),
                        "instructions" to Schema.array(items = Schema.string()),
                        "importantTip" to Schema.string(description = "Updated practical tip in Spanish")
                    )
                ),
                description = "All 8 Bilbao welcome steps updated cleanly"
            ),
            "resources" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(description = "Original resource id unchanged"),
                        "address" to Schema.string(description = "Verified address in Bilbao"),
                        "hours" to Schema.string(description = "Verified opening hours in Spanish"),
                        "phone" to Schema.string(description = "Verified phone number without extra symbols, empty if none"),
                        "websiteUrl" to Schema.string(description = "Verified official URL"),
                        "description" to Schema.string(description = "Concise Spanish description")
                    )
                ),
                description = "All 9 Bilbao civic resources updated cleanly"
            )
        )
    )

    private fun refreshSyncConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = refreshSyncSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryRefreshSyncModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = refreshSyncConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackRefreshSyncModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = refreshSyncConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val resourcesBatchSchema = Schema.obj(
        properties = mapOf(
            "resources" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(description = "Original resource id unchanged"),
                        "hours" to Schema.string(description = "Translated opening hours"),
                        "description" to Schema.string(description = "Translated short description")
                    )
                )
            )
        )
    )

    private fun resourcesBatchConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = resourcesBatchSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryResourcesTranslateModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = resourcesBatchConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackResourcesTranslateModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = resourcesBatchConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun translateTextStreaming(
        text: String,
        sourceLanguageEnglishName: String?,
        targetLanguageEnglishName: String,
        onPartialUpdate: (String) -> Unit
    ): String {
        val sourceInstruction = if (sourceLanguageEnglishName.isNullOrBlank()) {
            "Automatically detect the source language"
        } else {
            "Translate from $sourceLanguageEnglishName"
        }
        val prompt = "$sourceInstruction into $targetLanguageEnglishName. " +
            "Return only the translation:\n\n$text"

        return runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialUpdate(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun transcribeAndTranslateAudio(
        audioBytes: ByteArray,
        mimeType: String,
        sourceLanguageEnglishName: String?,
        targetLanguageEnglishName: String
    ): AudioTranslationResult {
        val sourceHint = if (sourceLanguageEnglishName.isNullOrBlank()) {
            "Detect the spoken language automatically."
        } else {
            "The speaker is likely speaking $sourceLanguageEnglishName."
        }
        val promptText = "Listen carefully to this voice clip from a newcomer in Bilbao. $sourceHint " +
            "Transcribe what was said verbatim in 'transcript' (empty string if silent or unintelligible), " +
            "and provide a clear, empathetic Easy-Read translation into $targetLanguageEnglishName in 'translation'. " +
            "Preserve local Bilbao proper nouns (Harreragune, Osakidetza, Barik, Lanbide, Padrón) when appropriate."

        val multimodalPrompt = content {
            inlineData(audioBytes, mimeType)
            text(promptText)
        }

        val jsonString = runWithFallback(primaryAudioModel, fallbackAudioModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(multimodalPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("El traductor devolvió una respuesta vacía para el audio.")
        }

        val json = JSONObject(jsonString)
        return AudioTranslationResult(
            transcript = json.optString("transcript", "").trim(),
            translation = json.optString("translation", "").trim()
        )
    }

    suspend fun translateStepsOverview(
        spanishSteps: List<GuideStep>,
        targetLanguage: GuideLanguageOption
    ): List<GuideStep> {
        val inputJson = buildString {
            append("[")
            spanishSteps.forEachIndexed { idx, step ->
                if (idx > 0) append(",")
                append(
                    JSONObject().apply {
                        put("id", step.id)
                        put("costTag", step.costTag)
                        put("title", step.title)
                        put("shortSummary", step.shortSummary)
                        put("easyReadBox", step.easyReadBox)
                    }.toString()
                )
            }
            append("]")
        }

        val prompt = "Translate the following Bilbao welcome guide step summaries from Spanish into " +
            "${targetLanguage.englishName} (${targetLanguage.nativeName}) using clear, simple Easy-Read wording. " +
            "Keep each 'id' identical. Keep local institution names like Harreragune, Osakidetza, Barik, Lanbide recognizable.\n\n$inputJson"

        val jsonString = runWithFallback(primaryBatchStepsModel, fallbackBatchStepsModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Empty translation response from Gemini.")
        }

        val root = JSONObject(jsonString)
        val array = root.getJSONArray("steps")
        val translatedMap = mutableMapOf<String, JSONObject>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            translatedMap[item.getString("id")] = item
        }

        return spanishSteps.map { base ->
            val t = translatedMap[base.id]
            if (t != null) {
                base.copy(
                    costTag = t.optString("costTag", base.costTag),
                    title = t.optString("title", base.title),
                    shortSummary = t.optString("shortSummary", base.shortSummary),
                    easyReadBox = t.optString("easyReadBox", base.easyReadBox)
                )
            } else {
                base
            }
        }
    }

    suspend fun translateStepDetail(
        spanishStep: GuideStep,
        targetLanguage: GuideLanguageOption
    ): GuideStep {
        val sourcePayload = JSONObject().apply {
            put("costTag", spanishStep.costTag)
            put("title", spanishStep.title)
            put("shortSummary", spanishStep.shortSummary)
            put("easyReadBox", spanishStep.easyReadBox)
            put("whyItMatters", spanishStep.whyItMatters)
            put("documentsNeeded", spanishStep.documentsNeeded)
            put("instructions", spanishStep.instructions)
            put("importantTip", spanishStep.importantTip)
        }.toString()

        val prompt = "Translate this Bilbao civic welcome step from Spanish into " +
            "${targetLanguage.englishName} (${targetLanguage.nativeName}) in clear, simple Easy-Read language. " +
            "Keep addresses, phone numbers (010, 112, 944 00 82 00), and proper nouns (Harreragune, Osakidetza, Barik, Lanbide, San Agustín) accurate.\n\n$sourcePayload"

        val jsonString = runWithFallback(primaryStepDetailModel, fallbackStepDetailModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Empty step translation response from Gemini.")
        }

        val json = JSONObject(jsonString)
        val docsArray = json.getJSONArray("documentsNeeded")
        val docs = (0 until docsArray.length()).map { docsArray.getString(it) }
        val instrArray = json.getJSONArray("instructions")
        val instructions = (0 until instrArray.length()).map { instrArray.getString(it) }

        return spanishStep.copy(
            costTag = json.optString("costTag", spanishStep.costTag),
            title = json.optString("title", spanishStep.title),
            shortSummary = json.optString("shortSummary", spanishStep.shortSummary),
            easyReadBox = json.optString("easyReadBox", spanishStep.easyReadBox),
            whyItMatters = json.optString("whyItMatters", spanishStep.whyItMatters),
            documentsNeeded = if (docs.isNotEmpty()) docs else spanishStep.documentsNeeded,
            instructions = if (instructions.isNotEmpty()) instructions else spanishStep.instructions,
            importantTip = json.optString("importantTip", spanishStep.importantTip)
        )
    }

    suspend fun translateResourcesList(
        spanishResources: List<BilbaoResource>,
        targetLanguage: GuideLanguageOption
    ): List<BilbaoResource> {
        val inputArray = JSONArray().apply {
            spanishResources.forEach { res ->
                put(
                    JSONObject().apply {
                        put("id", res.id)
                        put("hours", res.hours)
                        put("description", res.description)
                    }
                )
            }
        }
        val prompt = "Translate the hours and description of these Bilbao public services into " +
            "${targetLanguage.englishName} (${targetLanguage.nativeName}) in clear, simple language. Keep each 'id' unchanged.\n\n$inputArray"

        val jsonString = runWithFallback(primaryResourcesTranslateModel, fallbackResourcesTranslateModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonString.isBlank()) return spanishResources

        val root = JSONObject(jsonString)
        val array = root.optJSONArray("resources") ?: return spanishResources
        val map = mutableMapOf<String, JSONObject>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            map[item.optString("id")] = item
        }
        return spanishResources.map { base ->
            val t = map[base.id]
            if (t != null) {
                base.copy(
                    hours = t.optString("hours", base.hours).ifBlank { base.hours },
                    description = t.optString("description", base.description).ifBlank { base.description }
                )
            } else base
        }
    }

    suspend fun refreshBilbaoCivicInfo(
        currentSpanishSteps: List<GuideStep>,
        currentSpanishResources: List<BilbaoResource>
    ): RefreshedCivicData {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val searchPrompt = """
            Fecha actual: $today.
            Busca información oficial y vigente en Bilbao y Euskadi (bilbao.eus, osakidetza.euskadi.eus, euskadi.eus/harreragune, ctb.eus, lanbide.euskadi.eus, biltzen.org, cear-euskadi.org, caritasbi.org, cruzroja.es) para personas recién llegadas sobre estos 8 temas y oficinas:
            1. Empadronamiento en Bilbao (Ayuntamiento de Bilbao, OAC San Agustín, cita previa 010 / 944 010 010, requisitos de vivienda y empadronamiento social).
            2. Harreragune Bilbao (C/ Colón de Larreategui 3, teléfono 944 00 82 00, horarios vigentes).
            3. Osakidetza y Tarjeta Sanitaria TIS en Bilbao (centros de salud, requisitos con y sin padrón, Consejo Sanitario 900 203 050, urgencias 112).
            4. Tarjeta Barik y Consorcio de Transportes de Bizkaia (precio de tarjeta personalizada, descuentos vigentes y Barik Giza).
            5. Orientación jurídica y extranjería en Bilbao (Biltzen / Aholku-Sarea, CEAR Euskadi, arraigo e informes).
            6. Lanbide en Bilbao (cita previa 945 160 600, oficinas y RGI).
            7. Servicios Sociales municipales de Bilbao (010, AES) y entidades sociales (Cruz Roja Bizkaia, Cáritas Bizkaia).
            8. Clases gratuitas de castellano/euskera y escolarización (EPA Bilbao, Euskaltegis, Delegación de Educación Gran Vía 85).
            Resume de forma precisa cualquier dato clave vigente (teléfonos, direcciones, horarios, tarifas y requisitos).
        """.trimIndent()

        val collectedSources = LinkedHashMap<String, VerifiedSource>()
        val groundedReport = runWithFallback(primaryGroundedSearchModel, fallbackGroundedSearchModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(searchPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
                chunk.candidates.firstOrNull()?.groundingMetadata?.groundingChunks?.forEach { gChunk ->
                    val web = gChunk.web
                    val uri = web?.uri?.trim().orEmpty()
                    if (uri.isNotBlank() && uri !in collectedSources && collectedSources.size < 6) {
                        val title = web?.title?.trim()?.takeIf { it.isNotBlank() }
                            ?: web?.domain?.trim()?.takeIf { it.isNotBlank() }
                            ?: uri
                        collectedSources[uri] = VerifiedSource(title = title, url = uri)
                    }
                }
            }
            buffer.toString().trim()
        }

        if (groundedReport.isBlank()) {
            throw IllegalStateException("No se pudo obtener información verificada en este momento.")
        }

        val baselineStepsJson = JSONArray().apply {
            currentSpanishSteps.forEach { s ->
                put(
                    JSONObject().apply {
                        put("id", s.id)
                        put("costTag", s.costTag)
                        put("title", s.title)
                        put("shortSummary", s.shortSummary)
                        put("easyReadBox", s.easyReadBox)
                        put("whyItMatters", s.whyItMatters)
                        put("documentsNeeded", JSONArray(s.documentsNeeded))
                        put("instructions", JSONArray(s.instructions))
                        put("importantTip", s.importantTip)
                    }
                )
            }
        }
        val baselineResourcesJson = JSONArray().apply {
            currentSpanishResources.forEach { r ->
                put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("name", r.name)
                        put("address", r.address)
                        put("hours", r.hours)
                        put("phone", r.phone ?: "")
                        put("websiteUrl", r.websiteUrl ?: "")
                        put("description", r.description)
                    }
                )
            }
        }

        val syncPrompt = """
            Con base en la verificación oficial realizada hoy ($today):
            ---
            $groundedReport
            ---
            Actualiza de forma concisa y en Lectura Fácil (español claro y directo) los 8 pasos de la guía y los 9 recursos manteniendo TODOS los 'id' exactamente iguales y sin inventar datos no verificados.
            Si algún dato no cambió, mantenlo claro y fiel al texto actual; si hay tarifas, horarios, teléfonos, direcciones o requisitos actualizados hoy, aplícalos.
            Incluye en 'summaryNote' 1 o 2 frases breves en español resumiendo lo verificado hoy.

            Pasos actuales:
            $baselineStepsJson

            Recursos actuales:
            $baselineResourcesJson
        """.trimIndent()

        val syncJsonString = runWithFallback(primaryRefreshSyncModel, fallbackRefreshSyncModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(syncPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (syncJsonString.isBlank()) {
            throw IllegalStateException("No se pudo sincronizar la guía actualizada.")
        }

        val root = JSONObject(syncJsonString)
        val summaryNote = root.optString(
            "summaryNote",
            "Información verificada con fuentes oficiales de Bilbao y Euskadi."
        ).trim()

        val updatedSteps = mergeUpdatedSteps(currentSpanishSteps, root.optJSONArray("steps"))
        val updatedResources = mergeUpdatedResources(currentSpanishResources, root.optJSONArray("resources"))

        return RefreshedCivicData(
            steps = updatedSteps,
            resources = updatedResources,
            summaryNote = summaryNote,
            sources = collectedSources.values.toList(),
            updatedAtEpochMs = System.currentTimeMillis()
        )
    }

    private fun mergeUpdatedSteps(
        baseline: List<GuideStep>,
        array: JSONArray?
    ): List<GuideStep> {
        if (array == null) return baseline
        val byId = mutableMapOf<String, JSONObject>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val id = item.optString("id")
            if (id.isNotBlank()) byId[id] = item
        }
        return baseline.map { base ->
            val upd = byId[base.id] ?: return@map base
            val docs = upd.optJSONArray("documentsNeeded")?.let { arr ->
                (0 until arr.length()).map { arr.optString(it).trim() }.filter { it.isNotBlank() }
            }.orEmpty()
            val instr = upd.optJSONArray("instructions")?.let { arr ->
                (0 until arr.length()).map { arr.optString(it).trim() }.filter { it.isNotBlank() }
            }.orEmpty()
            base.copy(
                costTag = upd.optString("costTag", base.costTag).trim().ifBlank { base.costTag },
                title = upd.optString("title", base.title).trim().ifBlank { base.title },
                shortSummary = upd.optString("shortSummary", base.shortSummary).trim().ifBlank { base.shortSummary },
                easyReadBox = upd.optString("easyReadBox", base.easyReadBox).trim().ifBlank { base.easyReadBox },
                whyItMatters = upd.optString("whyItMatters", base.whyItMatters).trim().ifBlank { base.whyItMatters },
                documentsNeeded = if (docs.isNotEmpty()) docs else base.documentsNeeded,
                instructions = if (instr.isNotEmpty()) instr else base.instructions,
                importantTip = upd.optString("importantTip", base.importantTip).trim().ifBlank { base.importantTip }
            )
        }
    }

    private fun mergeUpdatedResources(
        baseline: List<BilbaoResource>,
        array: JSONArray?
    ): List<BilbaoResource> {
        if (array == null) return baseline
        val byId = mutableMapOf<String, JSONObject>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val id = item.optString("id")
            if (id.isNotBlank()) byId[id] = item
        }
        return baseline.map { base ->
            val upd = byId[base.id] ?: return@map base
            val phone = upd.optString("phone", "").trim()
            val web = upd.optString("websiteUrl", "").trim()
            base.copy(
                address = upd.optString("address", base.address).trim().ifBlank { base.address },
                hours = upd.optString("hours", base.hours).trim().ifBlank { base.hours },
                phone = phone.ifBlank { base.phone },
                websiteUrl = web.ifBlank { base.websiteUrl },
                description = upd.optString("description", base.description).trim().ifBlank { base.description }
            )
        }
    }
}
