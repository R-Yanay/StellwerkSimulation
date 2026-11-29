package ch.stellwerk.protocol;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Wandelt Bytes in ein {@link Telegram} nach {@code docs/protokoll.md}.
 *
 * <p>Der Decoder vertraut den Bytes nicht: Jede Abweichung vom Format führt zu einer
 * {@link TelegramDecodeException} mit verständlicher Meldung. Er hat keinen Zustand und
 * darf von mehreren Threads gleichzeitig benutzt werden.
 */
public final class TelegramDecoder {

    /**
     * Dekodiert einen vollständigen Frame (Header + Inhalt).
     *
     * @param frame genau ein Frame, ohne zusätzliche Bytes davor oder danach
     * @return das dekodierte Telegramm
     * @throws TelegramDecodeException wenn die Bytes nicht dem Protokoll entsprechen
     * @throws NullPointerException    wenn {@code frame} {@code null} ist
     */
    public Telegram decode(byte[] frame) throws TelegramDecodeException {
        Objects.requireNonNull(frame, "frame must not be null");
        if (frame.length < WireFormat.HEADER_SIZE) {
            throw new TelegramDecodeException("frame too short: " + frame.length
                    + " bytes, header needs " + WireFormat.HEADER_SIZE);
        }

        // wrap: kein Kopieren, der ByteBuffer liest direkt aus dem Array.
        ByteBuffer buffer = ByteBuffer.wrap(frame);

        // Bytes sind in Java vorzeichenbehaftet (0xFF wäre -1); darum toUnsignedInt.
        // Auswertung des Headers: Typ, Länge, Seq. Die Länge ist die Anzahl Bytes des Inhalts, ohne Header.
        int typeCode = Byte.toUnsignedInt(buffer.get());
        int length = Short.toUnsignedInt(buffer.getShort());
        int seq = Short.toUnsignedInt(buffer.getShort());

        TelegramType type = TelegramType.fromCode(typeCode)
                .orElseThrow(() -> new TelegramDecodeException(
                        String.format("unknown telegram type 0x%02X", typeCode)));

        if (length != buffer.remaining()) {
            throw new TelegramDecodeException("length field says " + length + " payload bytes, but frame has "
                    + buffer.remaining());
        }

        Telegram telegram = readPayload(type, seq, buffer);

        if (buffer.hasRemaining()) {
            throw new TelegramDecodeException(buffer.remaining() + " unexpected bytes after payload of " + type);
        }
        return telegram;
    }

    /**
     * Liest den Inhalt je nach Typ und erstellt das Telegramm.
     *
     * <p>Java wertet Argumente von links nach rechts aus; bei {@code ROUTE_REQUEST} wird darum
     * zuerst {@code start}, dann {@code target} gelesen, genau in der Reihenfolge der Bytes.
     */
    private static Telegram readPayload(TelegramType type, int seq, ByteBuffer buffer)
            throws TelegramDecodeException {
        try {
            return switch (type) {
                case HELLO -> new Hello(seq, readString(buffer, "trainId"));
                case HELLO_ACK -> new HelloAck(seq);
                case HELLO_DENIED -> new HelloDenied(seq, readReason(buffer));
                case ROUTE_REQUEST -> new RouteRequest(seq, readString(buffer, "start"), readString(buffer, "target"));
                case ROUTE_GRANTED -> new RouteGranted(seq, readStringList(buffer, "sections"));
                case ROUTE_DENIED -> new RouteDenied(seq, readReason(buffer));
                case POSITION_REPORT -> new PositionReport(seq, readString(buffer, "section"));
                case ROUTE_RELEASED -> new RouteReleased(seq);
            };
        } catch (IllegalArgumentException e) {
            // Sicherheitsnetz: Die Prüfungen der Records sollen nie als RuntimeException
            // aus dem Decoder entkommen, sondern als fachlicher Decode-Fehler.
            throw new TelegramDecodeException("invalid " + type + ": " + e.getMessage(), e);
        }
    }

    /** Liest einen String: 1 Byte Länge + UTF-8-Bytes. */
    private static String readString(ByteBuffer buffer, String field) throws TelegramDecodeException {
        requireRemaining(buffer, 1, field + " length");
        int length = Byte.toUnsignedInt(buffer.get());
        if (length == 0) {
            throw new TelegramDecodeException(field + " must not be empty");
        }
        requireRemaining(buffer, length, field);

        byte[] bytes = new byte[length];
        buffer.get(bytes);
        return decodeUtf8Strictly(bytes, field);
    }

    /** Liest eine Liste: 1 Byte Anzahl + so viele Strings. */
    private static List<String> readStringList(ByteBuffer buffer, String field) throws TelegramDecodeException {
        requireRemaining(buffer, 1, field + " count");
        int count = Byte.toUnsignedInt(buffer.get());
        if (count == 0) {
            throw new TelegramDecodeException(field + " must not be empty");
        }
        List<String> values = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            values.add(readString(buffer, field + "[" + i + "]"));
        }
        return values;
    }

    /** Liest einen ReasonCode (1 Byte). */
    private static ReasonCode readReason(ByteBuffer buffer) throws TelegramDecodeException {
        requireRemaining(buffer, 1, "reason");
        int code = Byte.toUnsignedInt(buffer.get());
        return ReasonCode.fromCode(code)
                .orElseThrow(() -> new TelegramDecodeException(String.format("unknown reason code 0x%02X", code)));
    }

    /**
     * Dekodiert UTF-8 streng.
     *
     * <p>{@code new String(bytes, UTF_8)} würde ungültige Bytes stillschweigend durch «�» ersetzen.
     * Ein Protokoll soll kaputte Daten aber melden. Ein {@link CharsetDecoder} ist nicht
     * thread-sicher; darum wird pro Aufruf ein neuer erstellt (das ist günstig).
     */
    private static String decodeUtf8Strictly(byte[] bytes, String field) throws TelegramDecodeException {
        CharsetDecoder decoder = WireFormat.CHARSET.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw new TelegramDecodeException(field + " is not valid UTF-8", e);
        }
    }

    /** Prüft, dass noch genug Bytes zum Lesen da sind. */
    private static void requireRemaining(ByteBuffer buffer, int needed, String what) throws TelegramDecodeException {
        if (buffer.remaining() < needed) {
            throw new TelegramDecodeException(what + " needs " + needed + " bytes, only "
                    + buffer.remaining() + " left");
        }
    }
}
