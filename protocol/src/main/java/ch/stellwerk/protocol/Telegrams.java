package ch.stellwerk.protocol;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * Prüf-Hilfen für die Konstruktoren der Telegramme.
 *
 * <p>Die Grenzen ergeben sich aus dem Byte-Layout: Die Seq hat 2 Bytes, Längen und
 * Anzahlen haben je 1 Byte. Ein Telegramm, das sich nicht übertragen liesse, soll gar
 * nicht erst entstehen können. Nur innerhalb des Packages sichtbar.
 */
final class Telegrams {

    /** Grösste Folgenummer, die in 2 Bytes passt. */
    static final int MAX_SEQ = 0xFFFF;

    /** Grösste String-Länge in Bytes und grösste Listenlänge, die in 1 Byte passen. */
    static final int MAX_LENGTH_U8 = 0xFF;

    private Telegrams() {
        // Nur statische Methoden, keine Instanzen.
    }

    /**
     * Prüft, dass die Folgenummer in 2 Bytes passt.
     *
     * @param seq zu prüfende Folgenummer
     * @throws IllegalArgumentException wenn {@code seq} ausserhalb von 0 bis 65 535 liegt
     */
    static void requireValidSeq(int seq) {
        if (seq < 0 || seq > MAX_SEQ) {
            throw new IllegalArgumentException("seq must be between 0 and " + MAX_SEQ + ", was " + seq);
        }
    }

    /**
     * Prüft, dass ein String als «1 Byte Länge + UTF-8» übertragbar ist.
     *
     * @param value zu prüfender String
     * @param name  Name des Felds für die Fehlermeldung
     * @return den unveränderten String, damit der Aufruf direkt zugewiesen werden kann
     * @throws NullPointerException     wenn {@code value} {@code null} ist
     * @throws IllegalArgumentException wenn {@code value} leer ist oder in UTF-8 mehr als 255 Bytes hat
     */
    static String requireValidString(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        // Massgebend ist die Länge in Bytes, nicht in Zeichen: «ä» braucht in UTF-8 zwei Bytes.
        int byteLength = value.getBytes(StandardCharsets.UTF_8).length;
        if (byteLength > MAX_LENGTH_U8) {
            throw new IllegalArgumentException(
                    name + " must not exceed " + MAX_LENGTH_U8 + " bytes in UTF-8, was " + byteLength);
        }
        return value;
    }

    /**
     * Prüft eine Liste von Strings und liefert eine unveränderliche Kopie.
     *
     * @param values zu prüfende Liste
     * @param name   Name des Felds für die Fehlermeldung
     * @return unveränderliche Kopie; spätere Änderungen an {@code values} wirken sich nicht aus
     * @throws NullPointerException     wenn die Liste oder ein Eintrag {@code null} ist
     * @throws IllegalArgumentException wenn die Liste leer ist, mehr als 255 Einträge hat
     *                                  oder ein Eintrag ungültig ist
     */
    static List<String> requireValidStringList(List<String> values, String name) {
        Objects.requireNonNull(values, name + " must not be null");
        if (values.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be empty");
        }
        if (values.size() > MAX_LENGTH_U8) {
            throw new IllegalArgumentException(
                    name + " must not have more than " + MAX_LENGTH_U8 + " entries, had " + values.size());
        }
        for (String value : values) {
            requireValidString(value, name + " entry");
        }
        return List.copyOf(values);
    }
}
