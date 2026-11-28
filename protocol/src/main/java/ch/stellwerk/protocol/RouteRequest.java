package ch.stellwerk.protocol;

/**
 * Anfrage einer Fahrstrasse (Typ {@code 0x10}, Zug → Stellwerk).
 *
 * <p>Das Stellwerk antwortet mit {@link RouteGranted} oder {@link RouteDenied}.
 *
 * @param seq    Folgenummer (0 bis 65 535)
 * @param start  ID des Start-Abschnitts, nicht leer, höchstens 255 Bytes in UTF-8
 * @param target ID des Ziel-Abschnitts, nicht leer, höchstens 255 Bytes in UTF-8
 */
public record RouteRequest(int seq, String start, String target) implements Telegram {

    /**
     * Erstellt ein {@code ROUTE_REQUEST} und prüft die Werte.
     *
     * @throws NullPointerException     wenn {@code start} oder {@code target} {@code null} ist
     * @throws IllegalArgumentException wenn ein Wert nicht übertragbar ist
     */
    public RouteRequest {
        Telegrams.requireValidSeq(seq);
        Telegrams.requireValidString(start, "start");
        Telegrams.requireValidString(target, "target");
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.ROUTE_REQUEST;
    }
}
