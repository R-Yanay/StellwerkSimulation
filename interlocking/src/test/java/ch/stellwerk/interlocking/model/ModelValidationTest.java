package ch.stellwerk.interlocking.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests für die Prüfungen in {@link Section}, {@link Signal} und {@link Switch}.
 */
class ModelValidationTest {

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t"})
    void section_blankId_throwsIllegalArgument(String id) {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new Section(id));
    }

    @Test
    void section_nullId_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class, () -> new Section(null));
    }

    @Test
    void signal_blankId_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new Signal(""));
    }

    @Test
    void switch_leftEqualsRight_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new Switch("W1", "W1", "G1", "G1"));
    }

    @Test
    void switch_blankSection_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new Switch("W1", " ", "G1", "G2"));
    }

    @Test
    void branch_left_returnsLeftSection() {
        // Given
        Switch w1 = new Switch("W1", "W1", "G1", "G2");

        // When
        String branch = w1.branch(SwitchPosition.LEFT);

        // Then
        assertEquals("G1", branch);
    }

    @Test
    void branch_right_returnsRightSection() {
        // Given
        Switch w1 = new Switch("W1", "W1", "G1", "G2");

        // When
        String branch = w1.branch(SwitchPosition.RIGHT);

        // Then
        assertEquals("G2", branch);
    }
}
