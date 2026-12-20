package com.github.takahirom.roborazzi

import com.github.takahirom.roborazzi.annotations.PreviewCaptureType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DesktopCaptureTypesTest {
  @Test
  fun screenshotOnlyAndAnEmptyListAreAccepted() {
    emptyArray<PreviewCaptureType>().requireDesktopCaptureTypes("example.Preview")
    arrayOf(PreviewCaptureType.Screenshot).requireDesktopCaptureTypes("example.Preview")
  }

  @Test
  fun accessibilityLegendFailsAndNamesThePreview() {
    val message = assertThrows(IllegalArgumentException::class.java) {
      arrayOf(PreviewCaptureType.AccessibilityLegend).requireDesktopCaptureTypes("example.LegendPreview")
    }.message
    assertEquals(
      "example.LegendPreview: AccessibilityLegend capture is not supported for Compose Desktop " +
        "previews. AccessibilityLegend is Android only.",
      message,
    )
  }
}
