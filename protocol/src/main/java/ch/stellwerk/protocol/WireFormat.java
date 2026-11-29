package ch.stellwerk.protocol;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Gemeinsame Konstanten des Byte-Formats für Encoder und Decoder.
 *
 * <p>Frame: {@code Typ 1B | Länge 2B | Seq 2B | Inhalt}, Big Endian.
 * Details in {@code docs/protokoll.md}. Nur innerhalb des Packages sichtbar.
 */
final class WireFormat {

    /** Grösse des Headers in Bytes: Typ (1) + Länge (2) + Seq (2). */
    static final int HEADER_SIZE = 5;

    /** Zeichensatz aller Strings im Protokoll. */
    static final Charset CHARSET = StandardCharsets.UTF_8;

    private WireFormat() {
        // Nur Konstanten, keine Instanzen.
    }
}
