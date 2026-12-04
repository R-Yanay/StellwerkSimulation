package ch.stellwerk.interlocking.model;

/**
 * Stellung einer Weiche ({@link Switch}).
 *
 * <p>Im Plan legt eine Fahrstrasse fest, wie eine Weiche stehen muss; die aktuelle Stellung
 * hält das {@code Interlocking}.
 */
public enum SwitchPosition {

    /** Die Weiche führt zum Abschnitt {@link Switch#left()}. */
    LEFT,
    /** Die Weiche führt zum Abschnitt {@link Switch#right()}. */
    RIGHT
}
