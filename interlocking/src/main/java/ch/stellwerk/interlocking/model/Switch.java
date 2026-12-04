package ch.stellwerk.interlocking.model;

/**
 * Eine Weiche im Plan.
 *
 * <p>Die Weiche liegt im Abschnitt {@code section} und führt je nach Stellung zum Abschnitt
 * {@code left} oder {@code right}. Die aktuelle Stellung hält das {@code Interlocking}
 * ({@link SwitchPosition}).
 *
 * @param id      eindeutige ID der Weiche, z.B. {@code "W1"}
 * @param section ID des Abschnitts, in dem die Weiche liegt
 * @param left    ID des Abschnitts in Stellung {@link SwitchPosition#LEFT}
 * @param right   ID des Abschnitts in Stellung {@link SwitchPosition#RIGHT}
 */
public record Switch(String id, String section, String left, String right) {

    /**
     * Erstellt eine Weiche und prüft die Werte.
     *
     * @throws NullPointerException     wenn eine ID {@code null} ist
     * @throws IllegalArgumentException wenn eine ID leer ist oder {@code left} gleich {@code right} ist
     */
    public Switch {
        Ids.require(id, "id");
        Ids.require(section, "section");
        Ids.require(left, "left");
        Ids.require(right, "right");
        if (left.equals(right)) {
            throw new IllegalArgumentException("switch " + id + ": left and right must differ, both are " + left);
        }
    }

    /**
     * Liefert den Abschnitt, zu dem die Weiche in einer Stellung führt.
     *
     * @param position gewünschte Stellung
     * @return {@link #left()} oder {@link #right()}
     */
    public String branch(SwitchPosition position) {
        return switch (position) {
            case LEFT -> left;
            case RIGHT -> right;
        };
    }
}
