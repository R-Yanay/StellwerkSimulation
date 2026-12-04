package ch.stellwerk.interlocking.model;

/**
 * Zustand eines Abschnitts ({@link Section}). Wird nur vom {@code Interlocking} gehalten.
 */
public enum SectionState {

    /** Frei: keine Fahrstrasse, kein Zug. */
    FREE,
    /** Reserviert: Teil einer gesicherten Fahrstrasse, der Zug ist noch nicht da. */
    RESERVED,
    /** Besetzt: Ein Zug befindet sich im Abschnitt. */
    OCCUPIED
}
