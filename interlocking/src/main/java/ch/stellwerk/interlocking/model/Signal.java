package ch.stellwerk.interlocking.model;

/**
 * Ein Signal im Plan.
 *
 * <p>Welche Fahrstrassen das Signal schützt, steht in {@link Route#signal()}; ein Signal kann
 * mehrere Fahrstrassen schützen. Das aktuelle Signalbild hält das {@code Interlocking}
 * ({@link SignalAspect}).
 *
 * @param id eindeutige ID des Signals, z.B. {@code "S1"}
 */
public record Signal(String id) {

    /**
     * Erstellt ein Signal und prüft die ID.
     *
     * @throws NullPointerException     wenn {@code id} {@code null} ist
     * @throws IllegalArgumentException wenn {@code id} leer ist
     */
    public Signal {
        Ids.require(id, "id");
    }
}
