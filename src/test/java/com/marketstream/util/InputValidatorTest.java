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
}
