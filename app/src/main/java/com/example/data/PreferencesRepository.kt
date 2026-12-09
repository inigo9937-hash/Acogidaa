package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.BilbaoResource
import com.example.model.CivicRefreshMetadata
import com.example.model.GuideLanguageOption
import com.example.model.GuideStep
import com.example.model.VerifiedSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "acogida_bilbao_prefs")

data class UserPreferencesState(
    val languageOption: GuideLanguageOption = GuideLanguageOption.ALL_PRESETS.first(),
    val easyReadMode: Boolean = false,
    val completedStepIds: Set<String> = emptySet(),
    val savedResourceIds: Set<String> = emptySet(),
    val refreshedSpanishSteps: List<GuideStep>? = null,
    val refreshedSpanishResources: List<BilbaoResource>? = null,
    val refreshMetadata: CivicRefreshMetadata = CivicRefreshMetadata()
) {
    val baseUiLanguage: AppLanguage
        get() = languageOption.builtInLanguage ?: AppLanguage.ES
}

object CivicCacheCodec {
    fun encodeStepsOverrides(steps: List<GuideStep>): String {
        val array = JSONArray()
        steps.forEach { step ->
            array.put(
                JSONObject().apply {
                    put("id", step.id)
                    put("costTag", step.costTag)
                    put("title", step.title)
                    put("shortSummary", step.shortSummary)
                    put("easyReadBox", step.easyReadBox)
                    put("whyItMatters", step.whyItMatters)
                    put("documentsNeeded", JSONArray(step.documentsNeeded))
                    put("instructions", JSONArray(step.instructions))
                    put("importantTip", step.importantTip)
                }
            )
        }
        return array.toString()
    }

    fun decodeStepsOverrides(
        jsonString: String?,
        baseline: List<GuideStep>
    ): List<GuideStep>? {
        if (jsonString.isNullOrBlank()) return null
        return try {
            val array = JSONArray(jsonString)
            val overrideMap = mutableMapOf<String, JSONObject>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                if (id.isNotBlank()) overrideMap[id] = obj
            }
            if (overrideMap.isEmpty()) return null
            baseline.map { base ->
                val obj = overrideMap[base.id] ?: return@map base
                val docs = obj.optJSONArray("documentsNeeded")?.let { arr ->
                    (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
                }.orEmpty()
                val instr = obj.optJSONArray("instructions")?.let { arr ->
                    (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
                }.orEmpty()
                base.copy(
                    costTag = obj.optString("costTag", base.costTag).ifBlank { base.costTag },
                    title = obj.optString("title", base.title).ifBlank { base.title },
                    shortSummary = obj.optString("shortSummary", base.shortSummary).ifBlank { base.shortSummary },
                    easyReadBox = obj.optString("easyReadBox", base.easyReadBox).ifBlank { base.easyReadBox },
                    whyItMatters = obj.optString("whyItMatters", base.whyItMatters).ifBlank { base.whyItMatters },
                    documentsNeeded = if (docs.isNotEmpty()) docs else base.documentsNeeded,
                    instructions = if (instr.isNotEmpty()) instr else base.instructions,
                    importantTip = obj.optString("importantTip", base.importantTip).ifBlank { base.importantTip }
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    fun encodeResourcesOverrides(resources: List<BilbaoResource>): String {
        val array = JSONArray()
        resources.forEach { res ->
            array.put(
                JSONObject().apply {
                    put("id", res.id)
                    put("address", res.address)
                    put("hours", res.hours)
                    put("phone", res.phone ?: "")
                    put("websiteUrl", res.websiteUrl ?: "")
                    put("description", res.description)
                }
            )
        }
        return array.toString()
    }

    fun decodeResourcesOverrides(
        jsonString: String?,
        baseline: List<BilbaoResource>
    ): List<BilbaoResource>? {
        if (jsonString.isNullOrBlank()) return null
        return try {
            val array = JSONArray(jsonString)
            val overrideMap = mutableMapOf<String, JSONObject>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                if (id.isNotBlank()) overrideMap[id] = obj
            }
            if (overrideMap.isEmpty()) return null
            baseline.map { base ->
                val obj = overrideMap[base.id] ?: return@map base
                val phoneRaw = obj.optString("phone", "").trim()
                val webRaw = obj.optString("websiteUrl", "").trim()
                base.copy(
                    address = obj.optString("address", base.address).ifBlank { base.address },
                    hours = obj.optString("hours", base.hours).ifBlank { base.hours },
                    phone = phoneRaw.ifBlank { base.phone },
                    websiteUrl = webRaw.ifBlank { base.websiteUrl },
                    description = obj.optString("description", base.description).ifBlank { base.description }
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    fun encodeSources(sources: List<VerifiedSource>): String {
        val array = JSONArray()
        sources.forEach { src ->
            array.put(
                JSONObject().apply {
                    put("title", src.title)
                    put("url", src.url)
                }
            )
        }
        return array.toString()
    }

    fun decodeSources(jsonString: String?): List<VerifiedSource> {
        if (jsonString.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(jsonString)
            (0 until array.length()).mapNotNull { i ->
                val obj = array.getJSONObject(i)
                val title = obj.optString("title", "").trim()
                val url = obj.optString("url", "").trim()
                if (url.isNotBlank()) {
                    VerifiedSource(title = title.ifBlank { url }, url = url)
                } else null
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_ID = stringPreferencesKey("language_code")
        val EASY_READ_MODE = booleanPreferencesKey("easy_read_mode")
        val COMPLETED_STEPS = stringSetPreferencesKey("completed_step_ids")
        val SAVED_RESOURCES = stringSetPreferencesKey("saved_resource_ids")
        val REFRESHED_STEPS_JSON = stringPreferencesKey("refreshed_steps_json")
        val REFRESHED_RESOURCES_JSON = stringPreferencesKey("refreshed_resources_json")
        val LAST_REFRESH_EPOCH_MS = longPreferencesKey("last_refresh_epoch_ms")
        val LAST_REFRESH_SUMMARY = stringPreferencesKey("last_refresh_summary")
        val LAST_REFRESH_SOURCES_JSON = stringPreferencesKey("last_refresh_sources_json")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        val baseSteps = BilbaoGuideContent.getSteps(AppLanguage.ES)
        val baseResources = BilbaoResourcesData.getResources(AppLanguage.ES)
        UserPreferencesState(
            languageOption = GuideLanguageOption.fromId(prefs[Keys.LANGUAGE_ID] ?: AppLanguage.ES.code),
            easyReadMode = prefs[Keys.EASY_READ_MODE] ?: false,
            completedStepIds = prefs[Keys.COMPLETED_STEPS] ?: emptySet(),
            savedResourceIds = prefs[Keys.SAVED_RESOURCES] ?: emptySet(),
            refreshedSpanishSteps = CivicCacheCodec.decodeStepsOverrides(
                prefs[Keys.REFRESHED_STEPS_JSON],
                baseSteps
            ),
            refreshedSpanishResources = CivicCacheCodec.decodeResourcesOverrides(
                prefs[Keys.REFRESHED_RESOURCES_JSON],
                baseResources
            ),
            refreshMetadata = CivicRefreshMetadata(
                lastUpdatedEpochMs = prefs[Keys.LAST_REFRESH_EPOCH_MS] ?: 0L,
                summaryNote = prefs[Keys.LAST_REFRESH_SUMMARY] ?: "",
                sources = CivicCacheCodec.decodeSources(prefs[Keys.LAST_REFRESH_SOURCES_JSON])
            )
        )
    }

    suspend fun setLanguageOption(option: GuideLanguageOption) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_ID] = option.id
        }
    }

    suspend fun setEasyReadMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EASY_READ_MODE] = enabled
        }
    }

    suspend fun toggleStepCompleted(stepId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_STEPS] ?: emptySet()
            prefs[Keys.COMPLETED_STEPS] = if (stepId in current) current - stepId else current + stepId
        }
    }

    suspend fun toggleResourceSaved(resourceId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_RESOURCES] ?: emptySet()
            prefs[Keys.SAVED_RESOURCES] = if (resourceId in current) current - resourceId else current + resourceId
        }
    }

    suspend fun saveRefreshedCivicData(
        steps: List<GuideStep>,
        resources: List<BilbaoResource>,
        metadata: CivicRefreshMetadata
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.REFRESHED_STEPS_JSON] = CivicCacheCodec.encodeStepsOverrides(steps)
            prefs[Keys.REFRESHED_RESOURCES_JSON] = CivicCacheCodec.encodeResourcesOverrides(resources)
            prefs[Keys.LAST_REFRESH_EPOCH_MS] = metadata.lastUpdatedEpochMs
            prefs[Keys.LAST_REFRESH_SUMMARY] = metadata.summaryNote
            prefs[Keys.LAST_REFRESH_SOURCES_JSON] = CivicCacheCodec.encodeSources(metadata.sources)
        }
    }
}
