package ch.stellwerk.protocol;

/**
 * Gemeinsamer Typ aller Telegramme des Protokolls.
 *
 * <p>{@code sealed} legt fest, dass nur die hier aufgeführten Records dieses Interface
 * implementieren dürfen. Der Compiler kennt damit alle Telegramme und kann bei einem
 * {@code switch} prüfen, dass jeder Typ behandelt wird.
 *
 * <p>Alle Telegramme sind unveränderlich und dürfen deshalb gefahrlos zwischen Threads
 * weitergegeben werden.
 */
public sealed interface Telegram
        permits Hello, HelloAck, HelloDenied,
                RouteRequest, RouteGranted, RouteDenied,
                PositionReport, RouteReleased {

    /**
     * Liefert die Folgenummer dieses Telegramms.
     *
     * <p>Der Zug zählt sie pro Verbindung hoch; eine Antwort trägt die Folgenummer
     * ihrer Anfrage.
     *
     * @return Folgenummer zwischen 0 und 65 535
     */
    int seq();

    /**
     * Liefert die Art dieses Telegramms.
     *
     * @return der Typ, dessen Code im Header steht
     */
    TelegramType type();
}
