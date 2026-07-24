package com.marketstream.util;

import java.util.OptionalInt;

/**
 * Lightweight validation helpers for MarketStream interface input.
 */
public final class InputValidator {

  private InputValidator() {}

  public static boolean isInteger(final String text) {
    return parseInteger(text).isPresent();
  }

  public static OptionalInt parseInteger(final String text) {
    if (text == null || text.trim().isEmpty()) {
      return OptionalInt.empty();
    }

    try {
      return OptionalInt.of(Integer.parseInt(text.trim()));
    } catch (NumberFormatException exception) {
      return OptionalInt.empty();
    }
  }

  public static OptionalInt parseIntegerInRange(
    final String text,
    final int minimum,
    final int maximum
  ) {
    OptionalInt parsedValue = parseInteger(text);
    if (parsedValue.isEmpty()) {
      return OptionalInt.empty();
    }
    int value = parsedValue.getAsInt();
    if (value < minimum || value > maximum) {
      return OptionalInt.empty();
    }
    return parsedValue;
  }

  public static String integerRangeError(
    final String fieldName,
    final int minimum,
    final int maximum
  ) {
    return (
      fieldName +
      " must be a whole number between " +
      minimum +
      " and " +
      maximum +
      "."
    );
  }

  public static String insufficientHistoryError(
    final String symbol,
    final int required,
    final int available
  ) {
    return (
      "At least " +
      required +
      " " +
      symbol +
      " prices are required, but only " +
      available +
      " are available."
    );
  }
}
