package ch.stellwerk.protocol;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Roundtrip-Tests: {@code decode(encode(t))} ergibt wieder {@code t} (Pflicht-Test 7).
 *
 * <p>Neben den Beispielen aus {@code docs/protokoll.md} werden die Grenzen des Formats geprüft.
 */
class TelegramCodecRoundtripTest {

    private final TelegramEncoder encoder = new TelegramEncoder();
    private final TelegramDecoder decoder = new TelegramDecoder();

    private Telegram roundtrip(Telegram telegram) throws TelegramDecodeException {
        return decoder.decode(encoder.encode(telegram));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ch.stellwerk.protocol.ProtocolExamples#all")
    void roundtrip_protocolExample_returnsEqualTelegram(Telegram telegram, String ignoredHex) throws Exception {
        // When
        Telegram result = roundtrip(telegram);

        // Then
        assertEquals(telegram, result);
    }

    /** Alle ReasonCodes, auch 0xFF, das als {@code byte} negativ ist. */
    @ParameterizedTest
    @EnumSource(ReasonCode.class)
    void roundtrip_routeDeniedWithEachReason_returnsEqualTelegram(ReasonCode reason) throws Exception {
        // Given
        Telegram telegram = new RouteDenied(9, reason);

        // When
        Telegram result = roundtrip(telegram);

        // Then
        assertEquals(telegram, result);
    }

    @Test
    void roundtrip_maxSeqAnd255ByteString_returnsEqualTelegram() throws Exception {
        // Given
        Telegram telegram = new Hello(65_535, "x".repeat(255));

        // When
        Telegram result = roundtrip(telegram);

        // Then
        assertEquals(telegram, result);
    }

    @Test
    void roundtrip_umlauts_returnsEqualTelegram() throws Exception {
        // Given
        Telegram telegram = new RouteRequest(40_000, "Zürich-Süd", "Bahnhofstrasse-Ä");

        // When
        Telegram result = roundtrip(telegram);

        // Then
        assertEquals(telegram, result);
    }

    /**
     * Grösster mögliche Frame: 255 Abschnitte à 255 Bytes ergeben 65 281 Bytes Inhalt.
     * Das Längenfeld liegt damit über 32 767 und muss vorzeichenlos gelesen werden.
     */
    @Test
    void roundtrip_largestPossibleRouteGranted_returnsEqualTelegram() throws Exception {
        // Given
        List<String> sections = IntStream.range(0, 255)
                .mapToObj(i -> String.format("%03d", i) + "x".repeat(252))
                .toList();
        Telegram telegram = new RouteGranted(1, sections);

        // When
        byte[] frame = encoder.encode(telegram);
        Telegram result = decoder.decode(frame);

        // Then
        assertEquals(WireFormat.HEADER_SIZE + 65_281, frame.length);
        assertEquals(telegram, result);
    }
}
