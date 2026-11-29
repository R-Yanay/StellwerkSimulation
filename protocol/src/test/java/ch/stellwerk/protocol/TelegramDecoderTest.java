package ch.stellwerk.protocol;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import static ch.stellwerk.protocol.ProtocolExamples.hex;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests für {@link TelegramDecoder}: gültige Beispiele aus {@code docs/protokoll.md} und
 * kaputte Bytes (Teil von Pflicht-Test 7).
 */
class TelegramDecoderTest {

    private final TelegramDecoder decoder = new TelegramDecoder();

    @ParameterizedTest(name = "{0}")
    @MethodSource("ch.stellwerk.protocol.ProtocolExamples#all")
    void decode_protocolExample_returnsTelegram(Telegram expected, String frameHex) throws Exception {
        // Given
        byte[] frame = hex(frameHex);

        // When
        Telegram actual = decoder.decode(frame);

        // Then
        assertEquals(expected, actual);
    }

    /** Seq und Länge sind vorzeichenlos: 0xFFFF muss 65 535 ergeben, nicht -1. */
    @Test
    void decode_maxSeq_readsUnsigned() throws Exception {
        // Given
        byte[] frame = hex("02 0000 FFFF");

        // When
        Telegram actual = decoder.decode(frame);

        // Then
        assertEquals(65_535, actual.seq());
    }

    /**
     * Jeder Fall verletzt genau eine Regel aus {@code docs/protokoll.md}, Abschnitt
     * «Beim Dekodieren». Gliederung der Bytes: Typ | Länge | Seq | Inhalt.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            leerer Frame                              |
            Header unvollständig                      | 01 0004 00
            unbekannter Typ 0x99                      | 99 0000 0001
            Typ 0x00                                  | 00 0000 0001
            Längenfeld zu gross                       | 01 0005 0001 03 494331
            Längenfeld zu klein                       | 01 0003 0001 03 494331
            String mit Länge 0                        | 01 0001 0001 00
            String länger als restliche Bytes         | 01 0004 0001 05 494331
            ungültiges UTF-8                          | 01 0003 0001 02 C328
            ROUTE_REQUEST ohne target                 | 10 0003 0002 02 4531
            ROUTE_GRANTED mit Anzahl 0                | 11 0001 0003 00
            ROUTE_GRANTED mit zu wenig Abschnitten    | 11 0004 0003 02 02 4531
            ROUTE_DENIED ohne ReasonCode              | 12 0000 0002
            ReasonCode 0x00                           | 12 0001 0002 00
            unbekannter ReasonCode 0x07               | 12 0001 0002 07
            überzählige Bytes nach HELLO_ACK          | 02 0001 0001 FF
            überzählige Bytes nach POSITION_REPORT    | 20 0004 0004 02 4531 00
            """)
    void decode_brokenFrame_throwsDecodeException(String description, String frameHex) {
        // Given: CsvSource liefert für eine leere Spalte null
        byte[] frame = frameHex == null ? new byte[0] : hex(frameHex);

        // When / Then
        assertThrows(TelegramDecodeException.class, () -> decoder.decode(frame));
    }

    @Test
    void decode_unknownType_messageNamesTypeInHex() {
        // Given
        byte[] frame = hex("99 0000 0001");

        // When
        TelegramDecodeException exception =
                assertThrows(TelegramDecodeException.class, () -> decoder.decode(frame));

        // Then
        assertTrue(exception.getMessage().contains("0x99"), exception.getMessage());
    }

    @Test
    void decode_null_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class, () -> decoder.decode(null));
    }
}
