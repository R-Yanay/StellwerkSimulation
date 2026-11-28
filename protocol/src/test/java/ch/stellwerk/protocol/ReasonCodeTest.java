package ch.stellwerk.protocol;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests für {@link ReasonCode}: Codes laut {@code docs/protokoll.md} und Suche per Code.
 */
class ReasonCodeTest {

    /** Die Codes sind Teil des Protokolls; dieser Test schützt sie vor versehentlichen Änderungen. */
    @ParameterizedTest
    @CsvSource({
            "SECTION_NOT_FREE,     0x01",
            "SWITCH_LOCKED,        0x02",
            "UNKNOWN_ROUTE,        0x03",
            "NOT_REGISTERED,       0x04",
            "ROUTE_ALREADY_ACTIVE, 0x05",
            "DUPLICATE_TRAIN_ID,   0x06",
            "INTERNAL_ERROR,       0xFF"
    })
    void code_eachReason_matchesProtocolSpec(ReasonCode reason, String expectedHex) {
        // Given
        int expected = Integer.decode(expectedHex);

        // When
        int actual = reason.code();

        // Then
        assertEquals(expected, actual);
    }

    @Test
    void code_allReasons_areUnique() {
        // Given
        ReasonCode[] reasons = ReasonCode.values();

        // When
        long distinctCodes = Arrays.stream(reasons).mapToInt(ReasonCode::code).distinct().count();

        // Then
        assertEquals(reasons.length, distinctCodes);
    }

    @ParameterizedTest
    @EnumSource(ReasonCode.class)
    void fromCode_knownCode_returnsReason(ReasonCode reason) {
        // When
        Optional<ReasonCode> found = ReasonCode.fromCode(reason.code());

        // Then
        assertEquals(Optional.of(reason), found);
    }

    /** {@code 0x00} muss unbekannt sein, damit Null-Bytes nie als gültiger Grund gelesen werden. */
    @ParameterizedTest
    @ValueSource(ints = {0x00, 0x07, 0xFE, -1, 256})
    void fromCode_unknownCode_returnsEmpty(int code) {
        // When
        Optional<ReasonCode> found = ReasonCode.fromCode(code);

        // Then
        assertTrue(found.isEmpty());
    }
}
