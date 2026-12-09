package com.example.model

enum class AppLanguage(
    val code: String,
    val label: String,
    val shortCode: String,
    val ttsTag: String
) {
    ES("es", "Español", "ES", "es-ES"),
    EU("eu", "Euskera", "EU", "eu-ES"),
    EN("en", "English", "EN", "en-US"),
    FR("fr", "Français", "FR", "fr-FR");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ES
    }
}

data class GuideLanguageOption(
    val id: String,
    val nativeName: String,
    val englishName: String,
    val shortCode: String,
    val ttsTag: String,
    val builtInLanguage: AppLanguage? = null,
    val isRtl: Boolean = false
) {
    val requiresAiTranslation: Boolean get() = builtInLanguage == null

    companion object {
        val ALL_PRESETS: List<GuideLanguageOption> = listOf(
            GuideLanguageOption("es", "Español", "Spanish", "ES", "es-ES", AppLanguage.ES),
            GuideLanguageOption("eu", "Euskera", "Basque", "EU", "eu-ES", AppLanguage.EU),
            GuideLanguageOption("en", "English", "English", "EN", "en-US", AppLanguage.EN),
            GuideLanguageOption("fr", "Français", "French", "FR", "fr-FR", AppLanguage.FR),
            GuideLanguageOption("ar", "العربية (Árabe)", "Arabic", "AR", "ar-SA", isRtl = true),
            GuideLanguageOption("zh", "中文 (Chino)", "Simplified Chinese", "ZH", "zh-CN"),
            GuideLanguageOption("hi", "हिन्दी (Hindi)", "Hindi", "HI", "hi-IN"),
            GuideLanguageOption("ru", "Русский (Ruso)", "Russian", "RU", "ru-RU"),
            GuideLanguageOption("uk", "Українська (Ucraniano)", "Ukrainian", "UK", "uk-UA"),
            GuideLanguageOption("ro", "Română (Rumano)", "Romanian", "RO", "ro-RO"),
            GuideLanguageOption("pt", "Português (Portugués)", "Portuguese", "PT", "pt-PT"),
            GuideLanguageOption("ur", "اردو (Urdu)", "Urdu", "UR", "ur-PK", isRtl = true),
            GuideLanguageOption("wo", "Wolof", "Wolof", "WO", "fr-FR"),
            GuideLanguageOption("bn", "বাংলা (Bengalí)", "Bengali", "BN", "bn-BD"),
            GuideLanguageOption("it", "Italiano", "Italian", "IT", "it-IT")
        )

        val QUICK_FEATURED_IDS: List<String> = listOf("es", "eu", "en", "fr", "ar", "zh", "hi", "ru")

        fun fromId(id: String): GuideLanguageOption {
            ALL_PRESETS.firstOrNull { it.id == id }?.let { return it }
            if (id.startsWith("custom:")) {
                val customName = id.removePrefix("custom:").trim().ifEmpty { "English" }
                return GuideLanguageOption(
                    id = id,
                    nativeName = customName,
                    englishName = customName,
                    shortCode = customName.take(3).uppercase(),
                    ttsTag = "en-US",
                    builtInLanguage = null
                )
            }
            return ALL_PRESETS.first()
        }

        fun custom(languageName: String): GuideLanguageOption {
            val clean = languageName.trim()
            return GuideLanguageOption(
                id = "custom:$clean",
                nativeName = clean,
                englishName = clean,
                shortCode = clean.take(3).uppercase(),
                ttsTag = "en-US",
                builtInLanguage = null
            )
        }
    }
}

data class TranslationHistoryItem(
    val id: String,
    val sourceLabel: String,
    val targetLabel: String,
    val originalText: String,
    val translatedText: String,
    val targetTtsTag: String
)

enum class GuideCategory {
    ESSENTIAL,
    HEALTH,
    TRANSPORT,
    WORK_SOCIAL,
    LANGUAGE_EDUCATION,
    HOUSING_LEGAL
}

enum class StepIconType {
    HOME_REGISTER,
    ORIENTATION,
    HEALTH,
    TRANSPORT,
    WORK,
    SOCIAL_HELP,
    LANGUAGE,
    LEGAL
}

data class GuideStep(
    val id: String,
    val stepNumber: Int,
    val category: GuideCategory,
    val iconType: StepIconType,
    val costTag: String,
    val title: String,
    val shortSummary: String,
    val easyReadBox: String,
    val whyItMatters: String,
    val documentsNeeded: List<String>,
    val instructions: List<String>,
    val importantTip: String,
    val linkedResourceIds: List<String>
)

data class BilbaoResource(
    val id: String,
    val name: String,
    val category: GuideCategory,
    val district: String,
    val address: String,
    val hours: String,
    val phone: String?,
    val email: String?,
    val websiteUrl: String?,
    val mapQuery: String,
    val description: String,
    val appointmentRequired: Boolean,
    val isFree: Boolean = true
)

data class EmergencyContact(
    val id: String,
    val number: String,
    val title: String,
    val subtitle: String,
    val availability: String,
    val isUrgent: Boolean
)

data class UsefulPhrase(
    val id: String,
    val situation: String,
    val spanish: String,
    val euskera: String,
    val english: String,
    val french: String
)

data class VerifiedSource(
    val title: String,
    val url: String
)

data class CivicRefreshMetadata(
    val lastUpdatedEpochMs: Long = 0L,
    val summaryNote: String = "",
    val sources: List<VerifiedSource> = emptyList()
)
