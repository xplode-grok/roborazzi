package io.github.takahirom.roborazzi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CaptureTypesValidationTest {
  @Test
  fun screenshotAndLegendAreAccepted() {
    assertEquals(
      listOf("Screenshot", "AccessibilityLegend"),
      validateCaptureTypes(listOf("Screenshot", "AccessibilityLegend")),
    )
  }

  @Test
  fun anUnknownNameIsRejectedWithTheBadValue() {
    val message = assertThrows(IllegalArgumentException::class.java) {
      validateCaptureTypes(listOf("Dump"))
    }.message
    assertEquals(
      "captureTypes must be Screenshot or AccessibilityLegend, but was Dump",
      message,
    )
  }

  @Test
  fun anEmptyListIsRejected() {
    val message = assertThrows(IllegalArgumentException::class.java) {
      validateCaptureTypes(emptyList())
    }.message
    assertEquals("captureTypes must not be empty, but was []", message)
  }

  @Test
  fun duplicatesAreRejected() {
    val message = assertThrows(IllegalArgumentException::class.java) {
      validateCaptureTypes(listOf("Screenshot", "Screenshot"))
    }.message
    assertEquals(
      "captureTypes must not contain duplicates, but was [Screenshot, Screenshot]",
      message,
    )
  }
}
