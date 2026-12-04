package ch.stellwerk.interlocking.model;

/**
 * Signalbild eines Signals ({@link Signal}). Wird nur vom {@code Interlocking} gehalten.
 *
 * <p>Kernregel: Ein Signal zeigt nur {@link #GREEN}, wenn der ganze Weg frei und gesichert ist.
 */
public enum SignalAspect {

    /** Halt. Grundstellung jedes Signals. */
    RED,
    /** Fahrt: Die dahinterliegende Fahrstrasse ist gesichert. */
    GREEN
}
