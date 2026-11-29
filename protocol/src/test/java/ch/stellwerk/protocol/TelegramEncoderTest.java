package ch.stellwerk.protocol;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HexFormat;

import static ch.stellwerk.protocol.ProtocolExamples.hex;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests für {@link TelegramEncoder}: Jedes Telegramm ergibt genau die Bytes aus
 * {@code docs/protokoll.md} (Teil von Pflicht-Test 7).
 */
class TelegramEncoderTest {

    private final TelegramEncoder encoder = new TelegramEncoder();

    @ParameterizedTest(name = "{0}")
    @MethodSource("ch.stellwerk.protocol.ProtocolExamples#all")
    void encode_protocolExample_returnsExpectedBytes(Telegram telegram, String expectedHex) {
        // Given
        byte[] expected = hex(expectedHex);

        // When
        byte[] actual = encoder.encode(telegram);

        // Then: als Hex-Text vergleichen, damit die Fehlermeldung lesbar ist.
        assertEquals(HexFormat.of().formatHex(expected), HexFormat.of().formatHex(actual));
    }

    /** Seq über 32 767 prüft, dass das obere Bit korrekt geschrieben wird. */
    @Test
    void encode_highSeq_writesUnsignedBigEndian() {
        // Given
        Telegram telegram = new HelloAck(0xABCD);

        // When
        byte[] actual = encoder.encode(telegram);

        // Then
        assertEquals("020000abcd", HexFormat.of().formatHex(actual));
    }

    /** {@code INTERNAL_ERROR} ist 0xFF, als {@code byte} in Java eigentlich -1. */
    @Test
    void encode_internalErrorReason_writesFF() {
        // Given
        Telegram telegram = new RouteDenied(1, ReasonCode.INTERNAL_ERROR);

        // When
        byte[] actual = encoder.encode(telegram);

        // Then
        assertEquals("1200010001ff", HexFormat.of().formatHex(actual));
    }

    /** «ä» braucht in UTF-8 zwei Bytes: Die Länge zählt Bytes, nicht Zeichen. */
    @Test
    void encode_umlautInString_lengthCountsBytes() {
        // Given
        Telegram telegram = new PositionReport(1, "ä");

        // When
        byte[] actual = encoder.encode(telegram);

        // Then: Länge 3 = 1 Längenbyte + 2 Bytes für «ä» (C3 A4)
        assertEquals("200003000102c3a4", HexFormat.of().formatHex(actual));
    }

    @Test
    void encode_null_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class, () -> encoder.encode(null));
    }
}
