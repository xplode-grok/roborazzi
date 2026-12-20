package com.github.takahirom.roborazzi

import com.github.takahirom.roborazzi.annotations.ManualClockOptions
import com.github.takahirom.roborazzi.annotations.PreviewCaptureType
import com.github.takahirom.roborazzi.annotations.PreviewVideoOptions
import com.github.takahirom.roborazzi.annotations.RoboComposePreviewOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalRoborazziApi::class)
class PreviewCaptureVariationsTest {
  private object Annotated {
    @RoboComposePreviewOptions
    fun inherited() {}

    @RoboComposePreviewOptions(
      captureTypes = [PreviewCaptureType.Screenshot, PreviewCaptureType.AccessibilityLegend]
    )
    fun both() {}

    @RoboComposePreviewOptions(captureTypes = [PreviewCaptureType.AccessibilityLegend])
    fun legendOnly() {}

    @RoboComposePreviewOptions(
      manualClockOptions = [ManualClockOptions(advanceTimeMillis = 516)],
      captureTypes = [PreviewCaptureType.Screenshot, PreviewCaptureType.AccessibilityLegend],
    )
    fun clockAndBoth() {}

    @RoboComposePreviewOptions(
      videoOptions = [PreviewVideoOptions()],
      captureTypes = [PreviewCaptureType.AccessibilityLegend],
    )
    fun legendOnlyWithVideo() {}

    @RoboComposePreviewOptions(
      captureTypes = [PreviewCaptureType.Screenshot, PreviewCaptureType.Screenshot]
    )
    fun duplicate() {}
  }

  private fun options(name: String) =
    Annotated::class.java.getDeclaredMethod(name).getAnnotation(RoboComposePreviewOptions::class.java)!!

  @Test
  fun emptyCaptureTypesInheritTheScreenshotDefault() {
    val variations = options("inherited").variations()
    assertEquals(1, variations.size)
    assertEquals(PreviewCaptureType.Screenshot, variations.single().captureType)
    assertEquals("", variations.single().nameWithPrefix())
  }

  @Test
  fun emptyCaptureTypesInheritTheGradleList() {
    val variations = options("inherited").variations(
      inheritedCaptureTypes = listOf(
        PreviewCaptureType.Screenshot,
        PreviewCaptureType.AccessibilityLegend,
      )
    )
    assertEquals(
      listOf("", "_AccessibilityLegend"),
      variations.map { it.nameWithPrefix() },
    )
  }

  @Test
  fun bothTypesKeepTheScreenshotNameAndSuffixTheLegend() {
    val variations = options("both").variations()
    assertEquals(listOf("", "_AccessibilityLegend"), variations.map { it.nameWithPrefix() })
    assertEquals(PreviewCaptureType.Screenshot, variations[0].captureType)
    assertEquals(PreviewCaptureType.AccessibilityLegend, variations[1].captureType)
  }

  @Test
  fun legendOnlyDoesNotAlsoTakeTheScreenshot() {
    val variation = options("legendOnly").variations().single()
    assertEquals(PreviewCaptureType.AccessibilityLegend, variation.captureType)
    assertEquals("_AccessibilityLegend", variation.nameWithPrefix())
  }

  @Test
  fun theLegendSuffixComesAfterTheClockSuffix() {
    assertEquals(
      listOf("_TIME_516ms", "_TIME_516ms_AccessibilityLegend"),
      options("clockAndBoth").variations().map { it.nameWithPrefix() },
    )
  }

  @Test
  fun legendOnlyRejectsVideoOptions() {
    val message = assertThrows(IllegalArgumentException::class.java) {
      options("legendOnlyWithVideo").variations("Foo.bar")
    }.message
    assertTrue(message, message!!.contains("Foo.bar"))
    assertTrue(message, message.contains("videoOptions"))
  }

  @Test
  fun duplicateCaptureTypesAreRejected() {
    val message = assertThrows(IllegalArgumentException::class.java) {
      options("duplicate").variations("Foo.bar")
    }.message
    assertTrue(message, message!!.contains("Foo.bar"))
    assertTrue(message, message.contains("duplicates"))
  }

  @Test
  fun legendVariationMapsToTheAccessibilityLegendCaptureType() {
    val variation = options("legendOnly").variations().single()
    assertEquals(
      RoborazziOptions.CaptureType.AccessibilityLegend(),
      variation.toCaptureType(),
    )
    assertEquals(
      RoborazziOptions.CaptureType.Screenshot::class.java.name,
      options("inherited").variations().single().toCaptureType()::class.java.name,
    )
  }
}
