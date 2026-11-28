package ch.stellwerk.protocol;

/**
 * Anmeldung eines Zugs beim Stellwerk (Typ {@code 0x01}, Zug → Stellwerk).
 *
 * <p>Das Stellwerk antwortet mit {@link HelloAck} oder {@link HelloDenied}.
 *
 * @param seq     Folgenummer (0 bis 65 535)
 * @param trainId eindeutige ID des Zugs, nicht leer, höchstens 255 Bytes in UTF-8
 */
public record Hello(int seq, String trainId) implements Telegram {

    /**
     * Erstellt ein {@code HELLO} und prüft die Werte.
     *
     * @throws NullPointerException     wenn {@code trainId} {@code null} ist
     * @throws IllegalArgumentException wenn ein Wert nicht übertragbar ist
     */
    public Hello {
        Telegrams.requireValidSeq(seq);
        Telegrams.requireValidString(trainId, "trainId");
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.HELLO;
    }
}
