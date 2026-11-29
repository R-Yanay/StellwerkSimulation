package ch.stellwerk.protocol;

import org.junit.jupiter.params.provider.Arguments;

import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

/**
 * Die Hex-Beispiele aus {@code docs/protokoll.md} als Testdaten.
 *
 * <p>Encoder- und Decoder-Tests benutzen dieselben Beispiele. Ändert sich das Protokoll,
 * werden sie hier und in {@code protokoll.md} gemeinsam angepasst.
 */
final class ProtocolExamples {

    private ProtocolExamples() {
        // Nur statische Hilfen.
    }

    /**
     * Wandelt Hex-Text in Bytes. Leerzeichen dienen nur der Lesbarkeit und werden entfernt.
     *
     * @param hex z.B. {@code "01 0004 0001 03 494331"}
     * @return die entsprechenden Bytes
     */
    static byte[] hex(String hex) {
        return HexFormat.of().parseHex(hex.replace(" ", ""));
    }

    /**
     * Liefert alle Beispiele als Paare (Telegramm, Hex-Bytes).
     *
     * @return ein Eintrag pro Telegramm-Typ, Gliederung: Typ | Länge | Seq | Inhalt
     */
    static Stream<Arguments> all() {
        return Stream.of(
                Arguments.of(new Hello(1, "IC1"),
                        "01 0004 0001 03 494331"),
                Arguments.of(new HelloAck(1),
                        "02 0000 0001"),
                Arguments.of(new HelloDenied(1, ReasonCode.DUPLICATE_TRAIN_ID),
                        "03 0001 0001 06"),
                Arguments.of(new RouteRequest(2, "E1", "G1"),
                        "10 0006 0002 02 4531 02 4731"),
                Arguments.of(new RouteDenied(2, ReasonCode.SECTION_NOT_FREE),
                        "12 0001 0002 01"),
                Arguments.of(new RouteGranted(3, List.of("E1", "W1", "G1")),
                        "11 000A 0003 03 02 4531 02 5731 02 4731"),
                Arguments.of(new PositionReport(4, "E1"),
                        "20 0003 0004 02 4531"),
                Arguments.of(new RouteReleased(7),
                        "21 0000 0007"));
    }
}
