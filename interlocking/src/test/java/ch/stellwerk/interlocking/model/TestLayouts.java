package ch.stellwerk.interlocking.model;

import java.util.List;
import java.util.Map;

/**
 * Beispiel-Bahnhöfe für Tests, direkt in Java statt aus einer Datei.
 *
 * <p>Wird ab Schritt 5 auch für die Pflicht-Tests der Stellwerk-Logik verwendet.
 */
public final class TestLayouts {

    private TestLayouts() {
        // Nur statische Hilfen.
    }

    /**
     * Kleiner Bahnhof mit zwei Gleisen.
     *
     * <pre>
     *                  S1               ┌──── G1 ────┐ S3
     *    E1  ────────► |  ──── W1 ──────┤            ├────── W2 ──── A1
     *   (Einfahrt)                      └──── G2 ────┘ S4       (Ausfahrt)
     *
     *    R1  E1 → G1   [E1, W1, G1]   W1 links    Signal S1
     *    R2  E1 → G2   [E1, W1, G2]   W1 rechts   Signal S1
     *    R3  G1 → A1   [G1, W2, A1]   W2 links    Signal S3
     *    R4  G2 → A1   [G2, W2, A1]   W2 rechts   Signal S4
     * </pre>
     *
     * @return der Bahnhof
     */
    public static TrackLayout smallStation() {
        return new TrackLayout(
                List.of(new Section("E1"), new Section("W1"), new Section("G1"),
                        new Section("G2"), new Section("W2"), new Section("A1")),
                List.of(new Switch("W1", "W1", "G1", "G2"),
                        new Switch("W2", "W2", "G1", "G2")),
                List.of(new Signal("S1"), new Signal("S3"), new Signal("S4")),
                List.of(new Route("R1", List.of("E1", "W1", "G1"), Map.of("W1", SwitchPosition.LEFT), "S1"),
                        new Route("R2", List.of("E1", "W1", "G2"), Map.of("W1", SwitchPosition.RIGHT), "S1"),
                        new Route("R3", List.of("G1", "W2", "A1"), Map.of("W2", SwitchPosition.LEFT), "S3"),
                        new Route("R4", List.of("G2", "W2", "A1"), Map.of("W2", SwitchPosition.RIGHT), "S4")));
    }
}
