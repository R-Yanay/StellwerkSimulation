package ch.stellwerk.protocol;

import java.util.Optional;

/**
 * Grund einer Ablehnung, übertragen als 1 Byte in {@link HelloDenied} und {@link RouteDenied}.
 *
 * <p>{@code 0x00} ist bewusst nicht vergeben, damit lauter Null-Bytes nie als gültiger
 * Code durchgehen. Welcher Code in welchem Telegramm vorkommt, steht in
 * {@code docs/protokoll.md}.
 */
public enum ReasonCode {

    /** Ein Abschnitt der Fahrstrasse ist reserviert oder besetzt. */
    SECTION_NOT_FREE(0x01),
    /** Eine Weiche ist in einer anderen Fahrstrasse verschlossen. */
    SWITCH_LOCKED(0x02),
    /** Es gibt keine Fahrstrasse vom gewünschten Start zum Ziel. */
    UNKNOWN_ROUTE(0x03),
    /** Anfrage ohne vorheriges erfolgreiches {@code HELLO}. */
    NOT_REGISTERED(0x04),
    /** Der Zug hat schon eine Fahrstrasse. */
    ROUTE_ALREADY_ACTIVE(0x05),
    /** Ein anderer Zug mit dieser ID ist schon angemeldet. */
    DUPLICATE_TRAIN_ID(0x06),
    /** Unerwarteter Fehler im Stellwerk; Details stehen nur im Log. */
    INTERNAL_ERROR(0xFF);

    private final int code;

    ReasonCode(int code) {
        this.code = code;
    }

    /**
     * Liefert den Byte-Code dieses Grundes.
     *
     * @return Code zwischen 0 und 255
     */
    public int code() {
        return code;
    }

    /**
     * Sucht den Grund zu einem Byte-Code.
     *
     * @param code gelesener Code aus dem Inhalt eines Telegramms
     * @return der passende Grund oder {@link Optional#empty()}, wenn der Code unbekannt ist
     */
    public static Optional<ReasonCode> fromCode(int code) {
        for (ReasonCode reason : values()) {
            if (reason.code == code) {
                return Optional.of(reason);
            }
        }
        return Optional.empty();
    }
}
