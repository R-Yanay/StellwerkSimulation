package ch.stellwerk.interlocking.model;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Eine Fahrstrasse im Plan: fester Weg von einem Start- zu einem Zielabschnitt.
 *
 * <p>Fahrstrassen werden nicht berechnet, sondern stehen fest im Streckenplan. Wird eine
 * Fahrstrasse gesichert, reserviert das {@code Interlocking} alle {@code sections}, stellt die
 * Weichen laut {@code switchPositions} und zeigt am Signal {@code signal} Grün.
 *
 * @param id              eindeutige ID der Fahrstrasse, z.B. {@code "R1"}
 * @param sections        IDs der Abschnitte in Fahrtrichtung, inklusive Start und Ziel;
 *                        mindestens 2, ohne Wiederholung, unveränderlich
 * @param switchPositions nötige Stellung je Weiche (Weichen-ID → Stellung), kann leer sein, unveränderlich
 * @param signal          ID des Signals, das die Fahrstrasse schützt
 */
public record Route(String id, List<String> sections, Map<String, SwitchPosition> switchPositions, String signal) {

    /**
     * Erstellt eine Fahrstrasse, prüft die Werte und kopiert Liste und Map.
     *
     * <p>Die Kopien verhindern, dass sich die Fahrstrasse nach dem Erstellen von aussen ändert.
     *
     * @throws NullPointerException     wenn ein Wert, ein Eintrag oder ein Schlüssel {@code null} ist
     * @throws IllegalArgumentException wenn eine ID leer ist, weniger als 2 Abschnitte angegeben sind
     *                                  oder ein Abschnitt doppelt vorkommt
     */
    public Route {
        Ids.require(id, "id");
        Ids.require(signal, "signal");

        Objects.requireNonNull(sections, "sections must not be null");
        if (sections.size() < 2) {
            throw new IllegalArgumentException(
                    "route " + id + " needs at least a start and a target section, had " + sections.size());
        }
        // Set.add liefert false, wenn der Eintrag schon drin ist: so finden wir Wiederholungen.
        Set<String> seen = new HashSet<>();
        for (String section : sections) {
            Ids.require(section, "section of route " + id);
            if (!seen.add(section)) {
                throw new IllegalArgumentException("route " + id + " contains section " + section + " twice");
            }
        }
        sections = List.copyOf(sections);

        Objects.requireNonNull(switchPositions, "switchPositions must not be null");
        for (String switchId : switchPositions.keySet()) {
            Ids.require(switchId, "switch of route " + id);
        }
        // Map.copyOf lehnt null als Schlüssel oder Wert selbst mit einer NullPointerException ab.
        switchPositions = Map.copyOf(switchPositions);
    }

    /**
     * Liefert den Startabschnitt, also den ersten Abschnitt der Fahrstrasse.
     *
     * @return ID des Startabschnitts
     */
    public String start() {
        return sections.getFirst();
    }

    /**
     * Liefert den Zielabschnitt, also den letzten Abschnitt der Fahrstrasse.
     *
     * @return ID des Zielabschnitts
     */
    public String target() {
        return sections.getLast();
    }
}
