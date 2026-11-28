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
 * Tests für {@link TelegramType}: Codes laut {@code docs/protokoll.md} und Suche per Code.
 */
class TelegramTypeTest {

    /** Die Codes sind Teil des Protokolls; dieser Test schützt sie vor versehentlichen Änderungen. */
    @ParameterizedTest
    @CsvSource({
            "HELLO,           0x01",
            "HELLO_ACK,       0x02",
            "HELLO_DENIED,    0x03",
            "ROUTE_REQUEST,   0x10",
            "ROUTE_GRANTED,   0x11",
            "ROUTE_DENIED,    0x12",
            "POSITION_REPORT, 0x20",
            "ROUTE_RELEASED,  0x21"
    })
    void code_eachType_matchesProtocolSpec(TelegramType type, String expectedHex) {
        // Given
        int expected = Integer.decode(expectedHex);

        // When
        int actual = type.code();

        // Then
        assertEquals(expected, actual);
    }

    @Test
    void code_allTypes_areUnique() {
        // Given
        TelegramType[] types = TelegramType.values();

        // When
        long distinctCodes = Arrays.stream(types).mapToInt(TelegramType::code).distinct().count();

        // Then
        assertEquals(types.length, distinctCodes);
    }

    @ParameterizedTest
    @EnumSource(TelegramType.class)
    void fromCode_knownCode_returnsType(TelegramType type) {
        // When
        Optional<TelegramType> found = TelegramType.fromCode(type.code());

        // Then
        assertEquals(Optional.of(type), found);
    }

    @ParameterizedTest
    @ValueSource(ints = {0x00, 0x04, 0x13, 0xFF, -1, 256})
    void fromCode_unknownCode_returnsEmpty(int code) {
        // When
        Optional<TelegramType> found = TelegramType.fromCode(code);

        // Then
        assertTrue(found.isEmpty());
    }
}
