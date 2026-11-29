package ch.stellwerk.protocol;

import java.nio.ByteBuffer;
import java.util.Objects;

/**
 * Wandelt ein {@link Telegram} in Bytes nach {@code docs/protokoll.md}.
 *
 * <p>Der Encoder hat keinen Zustand und darf von mehreren Threads gleichzeitig benutzt werden.
 * Die Telegramme sind schon beim Erstellen geprüft; jedes Telegramm lässt sich darum
 * ohne Fehler kodieren.
 */
public final class TelegramEncoder {

    /**
     * Kodiert ein Telegramm als vollständigen Frame (Header + Inhalt).
     *
     * @param telegram zu kodierendes Telegramm
     * @return Frame-Bytes, bereit zum Senden
     * @throws NullPointerException wenn {@code telegram} {@code null} ist
     */
    public byte[] encode(Telegram telegram) {
        Objects.requireNonNull(telegram, "telegram must not be null");

        // Zuerst die Grösse berechnen, damit der ByteBuffer genau passt.
        // Der grösste mögliche Inhalt (ROUTE_GRANTED: 1 + 255 × 256 = 65 281 Bytes)
        // passt immer in das 2 Byte lange Längenfeld.
        int payloadSize = payloadSize(telegram);
        ByteBuffer buffer = ByteBuffer.allocate(WireFormat.HEADER_SIZE + payloadSize);

        // Header. ByteBuffer schreibt standardmässig Big Endian.
        // Die Casts schneiden auf 1 bzw. 2 Bytes ab; die Werte sind vorher geprüft.
        buffer.put((byte) telegram.type().code());
        buffer.putShort((short) payloadSize);
        buffer.putShort((short) telegram.seq());

        writePayload(buffer, telegram);
        return buffer.array();
    }

    /** Anzahl Bytes des Inhalts, ohne Header. */
    private static int payloadSize(Telegram telegram) {
        // «_» (seit Java 22): Muster ohne Variable, wenn der Wert nicht gebraucht wird.
        return switch (telegram) {
            case Hello hello -> stringSize(hello.trainId());
            case HelloAck _ -> 0;
            case HelloDenied _ -> 1;
            case RouteRequest request -> stringSize(request.start()) + stringSize(request.target());
            case RouteGranted granted -> 1 + granted.sections().stream()
                    .mapToInt(TelegramEncoder::stringSize)
                    .sum();
            case RouteDenied _ -> 1;
            case PositionReport report -> stringSize(report.section());
            case RouteReleased _ -> 0;
        };
    }

    /**
     * Schreibt den Inhalt je nach Typ. Kein {@code default}: Weil {@link Telegram} sealed ist,
     * meldet der Compiler jedes neue Telegramm, das hier noch fehlt.
     */
    private static void writePayload(ByteBuffer buffer, Telegram telegram) {
        switch (telegram) {
            case Hello hello -> putString(buffer, hello.trainId());
            case HelloAck _ -> {
                // kein Inhalt
            }
            case HelloDenied denied -> buffer.put((byte) denied.reason().code());
            case RouteRequest request -> {
                putString(buffer, request.start());
                putString(buffer, request.target());
            }
            case RouteGranted granted -> {
                buffer.put((byte) granted.sections().size());
                for (String section : granted.sections()) {
                    putString(buffer, section);
                }
            }
            case RouteDenied denied -> buffer.put((byte) denied.reason().code());
            case PositionReport report -> putString(buffer, report.section());
            case RouteReleased _ -> {
                // kein Inhalt
            }
        }
    }

    /** Grösse eines Strings im Protokoll: 1 Byte Länge + UTF-8-Bytes. */
    private static int stringSize(String value) {
        return 1 + value.getBytes(WireFormat.CHARSET).length;
    }

    /** Schreibt einen String als 1 Byte Länge + UTF-8-Bytes. */
    private static void putString(ByteBuffer buffer, String value) {
        byte[] bytes = value.getBytes(WireFormat.CHARSET);
        buffer.put((byte) bytes.length);
        buffer.put(bytes);
    }
}
