package ch.stellwerk.protocol;

import java.util.Optional;

/**
 * Art eines Telegramms mit seinem Byte-Code im Header (Feld «Typ»).
 *
 * <p>Die Codes sind Teil des Protokolls und dürfen nicht geändert werden,
 * ohne zuerst {@code docs/protokoll.md} anzupassen.
 */
public enum TelegramType {

    /** Anmeldung eines Zugs (Zug → Stellwerk). */
    HELLO(0x01),
    /** Anmeldung angenommen (Stellwerk → Zug). */
    HELLO_ACK(0x02),
    /** Anmeldung abgelehnt (Stellwerk → Zug). */
    HELLO_DENIED(0x03),
    /** Anfrage einer Fahrstrasse (Zug → Stellwerk). */
    ROUTE_REQUEST(0x10),
    /** Fahrstrasse gesichert (Stellwerk → Zug). */
    ROUTE_GRANTED(0x11),
    /** Fahrstrasse abgelehnt (Stellwerk → Zug). */
    ROUTE_DENIED(0x12),
    /** Zug meldet seinen aktuellen Abschnitt (Zug → Stellwerk). */
    POSITION_REPORT(0x20),
    /** Zug gibt seine Fahrstrasse frei (Zug → Stellwerk). */
    ROUTE_RELEASED(0x21);

    private final int code;

    TelegramType(int code) {
        this.code = code;
    }

    /**
     * Liefert den Byte-Code dieses Typs.
     *
     * <p>Als {@code int} statt {@code byte}, weil {@code byte} in Java ein Vorzeichen hat:
     * Werte ab {@code 0x80} wären sonst negativ.
     *
     * @return Code zwischen 0 und 255
     */
    public int code() {
        return code;
    }

    /**
     * Sucht den Typ zu einem Byte-Code.
     *
     * @param code gelesener Code aus dem Header
     * @return der passende Typ oder {@link Optional#empty()}, wenn der Code unbekannt ist
     */
    public static Optional<TelegramType> fromCode(int code) {
        for (TelegramType type : values()) {
            if (type.code == code) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
