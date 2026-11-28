package ch.stellwerk.protocol;

import java.util.Objects;

/**
 * Anmeldung abgelehnt (Typ {@code 0x03}, Stellwerk → Zug).
 *
 * <p>Nach diesem Telegramm schliesst das Stellwerk die Verbindung.
 *
 * @param seq    Folgenummer des beantworteten {@link Hello}
 * @param reason Grund der Ablehnung, z.B. {@link ReasonCode#DUPLICATE_TRAIN_ID}
 */
public record HelloDenied(int seq, ReasonCode reason) implements Telegram {

    /**
     * Erstellt ein {@code HELLO_DENIED} und prüft die Werte.
     *
     * @throws NullPointerException     wenn {@code reason} {@code null} ist
     * @throws IllegalArgumentException wenn {@code seq} nicht übertragbar ist
     */
    public HelloDenied {
        Telegrams.requireValidSeq(seq);
        Objects.requireNonNull(reason, "reason must not be null");
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.HELLO_DENIED;
    }
}
