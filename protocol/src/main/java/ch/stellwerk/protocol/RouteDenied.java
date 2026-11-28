package ch.stellwerk.protocol;

import java.util.Objects;

/**
 * Fahrstrasse abgelehnt (Typ {@code 0x12}, Stellwerk → Zug).
 *
 * <p>Bei einer Ablehnung bleibt im Stellwerk nichts reserviert.
 *
 * @param seq    Folgenummer des beantworteten {@link RouteRequest}
 * @param reason Grund der Ablehnung, z.B. {@link ReasonCode#SECTION_NOT_FREE}
 */
public record RouteDenied(int seq, ReasonCode reason) implements Telegram {

    /**
     * Erstellt ein {@code ROUTE_DENIED} und prüft die Werte.
     *
     * @throws NullPointerException     wenn {@code reason} {@code null} ist
     * @throws IllegalArgumentException wenn {@code seq} nicht übertragbar ist
     */
    public RouteDenied {
        Telegrams.requireValidSeq(seq);
        Objects.requireNonNull(reason, "reason must not be null");
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.ROUTE_DENIED;
    }
}
