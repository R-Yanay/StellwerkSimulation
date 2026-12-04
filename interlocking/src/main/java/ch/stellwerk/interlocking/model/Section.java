package ch.stellwerk.interlocking.model;

/**
 * Ein Gleisabschnitt im Plan.
 *
 * <p>Ob der Abschnitt frei, reserviert oder besetzt ist, steht nicht hier, sondern im
 * {@code Interlocking} ({@link SectionState}).
 *
 * @param id eindeutige ID des Abschnitts, z.B. {@code "G1"}
 */
public record Section(String id) {

    /**
     * Erstellt einen Abschnitt und prüft die ID.
     *
     * @throws NullPointerException     wenn {@code id} {@code null} ist
     * @throws IllegalArgumentException wenn {@code id} leer ist
     */
    public Section {
        Ids.require(id, "id");
    }
}
