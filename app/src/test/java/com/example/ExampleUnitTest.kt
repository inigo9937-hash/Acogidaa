package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun multilingualGuideContentIsCompleteAndConsistent() {
    val baseSteps = com.example.data.BilbaoGuideContent.getSteps(com.example.model.AppLanguage.ES)
    assertEquals(8, baseSteps.size)
    val baseIds = baseSteps.map { it.id }

    com.example.model.AppLanguage.entries.forEach { lang ->
      val steps = com.example.data.BilbaoGuideContent.getSteps(lang)
      assertEquals(baseIds, steps.map { it.id })
      steps.forEach { step ->
        assertTrue(step.title.isNotBlank())
        assertTrue(step.easyReadBox.isNotBlank())
        assertTrue(step.documentsNeeded.isNotEmpty())
        assertTrue(step.instructions.isNotEmpty())
      }

      val resources = com.example.data.BilbaoResourcesData.getResources(lang)
      assertEquals(9, resources.size)
      val emergencies = com.example.data.BilbaoResourcesData.getEmergencyContacts(lang)
      assertEquals(5, emergencies.size)
    }

    val phrases = com.example.data.BilbaoResourcesData.getUsefulPhrases()
    assertEquals(8, phrases.size)
  }

  @Test
  fun languageOptionsResolveBuiltInAndCustomLanguages() {
    assertEquals(15, com.example.model.GuideLanguageOption.ALL_PRESETS.size)
    assertFalse(com.example.model.GuideLanguageOption.fromId("es").requiresAiTranslation)
    assertTrue(com.example.model.GuideLanguageOption.fromId("ar").requiresAiTranslation)
    assertTrue(com.example.model.GuideLanguageOption.fromId("ar").isRtl)
    assertTrue(com.example.model.GuideLanguageOption.fromId("hi").requiresAiTranslation)
    assertEquals("hi-IN", com.example.model.GuideLanguageOption.fromId("hi").ttsTag)

    val custom = com.example.model.GuideLanguageOption.custom("Tagalog")
    assertTrue(custom.requiresAiTranslation)
    assertEquals("Tagalog", com.example.model.GuideLanguageOption.fromId(custom.id).nativeName)
  }

  @Test
  fun localizedAudioAndTranslatorStringsAreComplete() {
    com.example.model.AppLanguage.entries.forEach { lang ->
      val ui = com.example.data.LocalizedUiText.get(lang)
      assertTrue(ui.translatorRecordingHint.isNotBlank())
      assertTrue(ui.translatorTranscribingAudio.isNotBlank())
      assertTrue(ui.translatorSpeakToText.isNotBlank())
      assertTrue(ui.translatorListen.isNotBlank())
      assertTrue(ui.refreshInfoButton.isNotBlank())
      assertTrue(ui.refreshInfoCardTitle.isNotBlank())
      assertTrue(ui.refreshInfoCardSubtitle.isNotBlank())
      assertTrue(ui.refreshInfoLoading.isNotBlank())
      assertTrue(ui.refreshInfoNeverUpdated.isNotBlank())
      assertTrue(ui.refreshInfoLastUpdated("06/12/2026 12:00").contains("06/12/2026"))
      assertTrue(ui.qrShareButton.isNotBlank())
      assertTrue(ui.qrDialogTitle.isNotBlank())
      assertTrue(ui.qrDialogSubtitle.isNotBlank())
      assertTrue(ui.qrModeWebUniversal.isNotBlank())
      assertTrue(ui.qrModeCustomApp.isNotBlank())
      assertTrue(ui.qrCustomUrlHint.isNotBlank())
      assertTrue(ui.qrIosNote.isNotBlank())
      assertTrue(ui.qrShareLink.isNotBlank())
      assertTrue(ui.qrOpenLink.isNotBlank())
    }
    assertTrue(com.example.model.GuideLanguageOption.QUICK_FEATURED_IDS.containsAll(listOf("ar", "zh", "hi", "ru")))
  }

  @Test
  fun qrCodeGeneratorProducesValidMatrixAndValidatesBounds() {
    val url = "https://gu-a-f-cil-de-acogida-bilbao.ai.studio/"
    val matrix = com.example.util.QrCodeGenerator.generate(url)
    assertNotNull(matrix)
    val m = matrix!!
    assertTrue(m.size >= 29)
    assertEquals(0, (m.size - 17) % 4)

    // Required ISO/IEC 18004 dark module at (size - 8, 8)
    assertTrue(m[m.size - 8, 8])

    // Top-left 7x7 finder pattern outer ring and inner 3x3 solid square
    for (i in 0..6) {
      assertTrue(m[0, i])
      assertTrue(m[6, i])
      assertTrue(m[i, 0])
      assertTrue(m[i, 6])
    }
    assertFalse(m[1, 1])
    assertTrue(m[3, 3])

    // Horizontal & vertical timing patterns alternating at index 6
    for (i in 8 until m.size - 8) {
      val expectedDark = (i % 2) == 0
      assertEquals(expectedDark, m[6, i])
      assertEquals(expectedDark, m[i, 6])
    }

    assertNull(com.example.util.QrCodeGenerator.generate(""))
    assertNull(com.example.util.QrCodeGenerator.generate("a".repeat(301)))
  }
}
