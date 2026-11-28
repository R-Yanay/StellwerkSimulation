package ch.stellwerk.protocol;

/**
 * Zug meldet den Abschnitt, in den er eingefahren ist (Typ {@code 0x20}, Zug → Stellwerk).
 *
 * <p>Das Stellwerk antwortet nicht.
 *
 * @param seq     Folgenummer (0 bis 65 535)
 * @param section ID des Abschnitts, nicht leer, höchstens 255 Bytes in UTF-8
 */
public record PositionReport(int seq, String section) implements Telegram {

    /**
     * Erstellt ein {@code POSITION_REPORT} und prüft die Werte.
     *
     * @throws NullPointerException     wenn {@code section} {@code null} ist
     * @throws IllegalArgumentException wenn ein Wert nicht übertragbar ist
     */
    public PositionReport {
        Telegrams.requireValidSeq(seq);
        Telegrams.requireValidString(section, "section");
    }

    /** {@inheritDoc} */
    @Override
    public TelegramType type() {
        return TelegramType.POSITION_REPORT;
    }
}
