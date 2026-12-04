package ch.stellwerk.interlocking.model;

import java.util.Objects;

/**
 * Prüf-Hilfe für IDs in den Konstruktoren des Modells. Nur innerhalb des Packages sichtbar.
 */
final class Ids {

    private Ids() {
        // Nur statische Methoden, keine Instanzen.
    }

    /**
     * Prüft, dass eine ID gesetzt ist und nicht nur aus Leerzeichen besteht.
     *
     * @param id   zu prüfende ID
     * @param name Name des Felds für die Fehlermeldung
     * @return die unveränderte ID, damit der Aufruf direkt zugewiesen werden kann
     * @throws NullPointerException     wenn {@code id} {@code null} ist
     * @throws IllegalArgumentException wenn {@code id} leer oder nur Leerzeichen ist
     */
    static String require(String id, String name) {
        Objects.requireNonNull(id, name + " must not be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return id;
    }
}
