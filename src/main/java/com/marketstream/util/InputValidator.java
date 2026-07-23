package com.marketstream.util;

import java.util.OptionalInt;

/**
 * Lightweight validation helpers for Phase 1 interface foundations.
 */
public final class InputValidator {

    private InputValidator() {
    }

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
}
