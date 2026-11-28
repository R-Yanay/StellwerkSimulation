package ch.stellwerk.protocol;

/**
 * Zug gibt seine Fahrstrasse frei (Typ {@code 0x21}, Zug → Stellwerk). Ohne Inhalt.
 *
 * <p>Das Stellwerk antwortet nicht. Danach sind alle Abschnitte und Weichen der
 * Fahrstrasse wieder frei.
 *
 * @param seq Folgenummer (0 bis 65 535)
 */
public record RouteReleased(int seq) implements Telegram {

    /**
     * Erstellt ein {@code ROUTE_RELEASED} und prüft die Folgenummer.
     *
     * @throws IllegalArgumentException wenn {@code seq} nicht übertragbar ist
     */
    public RouteReleased {
        Telegrams.requireValidSeq(seq);
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.ROUTE_RELEASED;
    }
}
