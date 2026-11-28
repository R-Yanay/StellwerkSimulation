package ch.stellwerk.protocol;

/**
 * Anmeldung angenommen (Typ {@code 0x02}, Stellwerk → Zug). Ohne Inhalt.
 *
 * @param seq Folgenummer des beantworteten {@link Hello}
 */
public record HelloAck(int seq) implements Telegram {

    /**
     * Erstellt ein {@code HELLO_ACK} und prüft die Folgenummer.
     *
     * @throws IllegalArgumentException wenn {@code seq} nicht übertragbar ist
     */
    public HelloAck {
        Telegrams.requireValidSeq(seq);
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.HELLO_ACK;
    }
}
