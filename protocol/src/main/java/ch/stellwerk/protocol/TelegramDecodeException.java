package ch.stellwerk.protocol;

import java.io.Serial;

/**
 * Empfangene Bytes ergeben kein gültiges Telegramm.
 *
 * <p>Bewusst eine <em>checked</em> Exception: Kaputte Bytes von aussen sind ein erwartbarer
 * Fehler. Der Compiler zwingt den Aufrufer, darauf zu reagieren (loggen, Verbindung schliessen).
 * Die Meldung ist für das Log gedacht und geht nie an den Zug.
 */
public class TelegramDecodeException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Erstellt die Exception mit einer Beschreibung des Fehlers.
     *
     * @param message was an den Bytes falsch ist
     */
    public TelegramDecodeException(String message) {
        super(message);
    }

    /**
     * Erstellt die Exception mit Beschreibung und ursprünglicher Ursache.
     *
     * @param message was an den Bytes falsch ist
     * @param cause   ursprüngliche Exception, z.B. ein UTF-8-Fehler
     */
    public TelegramDecodeException(String message, Throwable cause) {
        super(message, cause);
    }
}
