package ch.stellwerk.protocol;

import java.util.List;

/**
 * Fahrstrasse gesichert (Typ {@code 0x11}, Stellwerk → Zug).
 *
 * <p>Enthält die Abschnitte der Fahrstrasse in Fahrtrichtung. Der Zug darf sie in
 * dieser Reihenfolge befahren.
 *
 * @param seq      Folgenummer des beantworteten {@link RouteRequest}
 * @param sections Abschnitts-IDs in Fahrtrichtung, 1 bis 255 Einträge, unveränderlich
 */
public record RouteGranted(int seq, List<String> sections) implements Telegram {

    /**
     * Erstellt ein {@code ROUTE_GRANTED}, prüft die Werte und kopiert die Liste.
     *
     * <p>Die Kopie verhindert, dass jemand die Liste nach dem Erstellen von aussen ändert.
     * Erst damit ist der Record wirklich unveränderlich.
     *
     * @throws NullPointerException     wenn die Liste oder ein Eintrag {@code null} ist
     * @throws IllegalArgumentException wenn ein Wert nicht übertragbar ist
     */
    public RouteGranted {
        Telegrams.requireValidSeq(seq);
        sections = Telegrams.requireValidStringList(sections, "sections");
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.ROUTE_GRANTED;
    }
}
