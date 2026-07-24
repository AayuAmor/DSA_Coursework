package com.marketstream.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class InputValidatorTest {

  @Test
  void parsesValidIntegerAndWhitespace() {
    assertEquals(20, InputValidator.parseInteger("20").orElseThrow());
    assertEquals(20, InputValidator.parseInteger(" 20 ").orElseThrow());
  }

  @Test
  void rejectsBlankAndNonNumericInput() {
    assertTrue(InputValidator.parseInteger(" ").isEmpty());
    assertTrue(InputValidator.parseInteger("abc").isEmpty());
  }

  @Test
  void parsesIntegerInRangeIncludingBounds() {
    OptionalInt lower = InputValidator.parseIntegerInRange("2", 2, 200);
    OptionalInt upper = InputValidator.parseIntegerInRange("200", 2, 200);

    assertEquals(2, lower.orElseThrow());
    assertEquals(200, upper.orElseThrow());
  }

  @Test
  void rejectsValuesOutsideRange() {
    assertTrue(InputValidator.parseIntegerInRange("1", 2, 200).isEmpty());
    assertTrue(InputValidator.parseIntegerInRange("201", 2, 200).isEmpty());
  }

  @Test
  void rejectsBlankDecimalAndTextPeriod() {
    assertTrue(InputValidator.parseIntegerInRange("", 2, 200).isEmpty());
    assertTrue(InputValidator.parseIntegerInRange("20.5", 2, 200).isEmpty());
    assertTrue(InputValidator.parseIntegerInRange("twenty", 2, 200).isEmpty());
  }

  @Test
  void validatesPeriodBoundaries() {
    assertEquals(
      2,
      InputValidator.parseIntegerInRange("2", 2, 200).orElseThrow()
    );
    assertEquals(
      200,
      InputValidator.parseIntegerInRange("200", 2, 200).orElseThrow()
    );
    assertTrue(InputValidator.parseIntegerInRange("1", 2, 200).isEmpty());
    assertTrue(InputValidator.parseIntegerInRange("201", 2, 200).isEmpty());
  }

  @Test
  void validatesWorkerCountBoundaries() {
    assertTrue(InputValidator.parseIntegerInRange("", 1, 8).isEmpty());
    assertTrue(InputValidator.parseIntegerInRange("workers", 1, 8).isEmpty());
    assertTrue(InputValidator.parseIntegerInRange("0", 1, 8).isEmpty());
    assertTrue(InputValidator.parseIntegerInRange("9", 1, 8).isEmpty());
    assertEquals(
      1,
      InputValidator.parseIntegerInRange("1", 1, 8).orElseThrow()
    );
    assertEquals(
      8,
      InputValidator.parseIntegerInRange("8", 1, 8).orElseThrow()
    );
  }

  @Test
  void providesNaturalLanguageRangeAndHistoryMessages() {
    assertEquals(
      "Window Size must be a whole number between 2 and 200.",
      InputValidator.integerRangeError("Window Size", 2, 200)
    );
    assertEquals(
      "Worker Threads must be a whole number between 1 and 8.",
      InputValidator.integerRangeError("Worker Threads", 1, 8)
    );
    assertEquals(
      "At least 20 AAPL prices are required, but only 13 are available.",
      InputValidator.insufficientHistoryError("AAPL", 20, 13)
    );
  }
}
