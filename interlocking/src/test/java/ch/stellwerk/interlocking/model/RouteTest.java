package ch.stellwerk.interlocking.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests für {@link Route}: abgeleiteter Start und Ziel, Prüfungen und defensive Kopien.
 */
class RouteTest {

    private static final Map<String, SwitchPosition> W1_LEFT = Map.of("W1", SwitchPosition.LEFT);

    @Test
    void start_routeWithThreeSections_returnsFirstSection() {
        // Given
        Route route = new Route("R1", List.of("E1", "W1", "G1"), W1_LEFT, "S1");

        // When
        String start = route.start();

        // Then
        assertEquals("E1", start);
    }

    @Test
    void target_routeWithThreeSections_returnsLastSection() {
        // Given
        Route route = new Route("R1", List.of("E1", "W1", "G1"), W1_LEFT, "S1");

        // When
        String target = route.target();

        // Then
        assertEquals("G1", target);
    }

    @Test
    void constructor_withoutSwitches_isAccepted() {
        // When / Then
        assertDoesNotThrow(() -> new Route("R9", List.of("A", "B"), Map.of(), "S9"));
    }

    @Test
    void constructor_onlyOneSection_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class,
                () -> new Route("R1", List.of("E1"), Map.of(), "S1"));
    }

    @Test
    void constructor_sectionTwice_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class,
                () -> new Route("R1", List.of("E1", "W1", "E1"), Map.of(), "S1"));
    }

    @Test
    void constructor_blankSection_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class,
                () -> new Route("R1", List.of("E1", " "), Map.of(), "S1"));
    }

    @Test
    void constructor_blankId_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class,
                () -> new Route("", List.of("E1", "W1"), Map.of(), "S1"));
    }

    @Test
    void constructor_nullSignal_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class,
                () -> new Route("R1", List.of("E1", "W1"), Map.of(), null));
    }

    @Test
    void constructor_nullSwitchPosition_throwsNullPointer() {
        // Given: HashMap erlaubt null als Wert, Map.of nicht
        Map<String, SwitchPosition> positions = new HashMap<>();
        positions.put("W1", null);

        // When / Then
        assertThrows(NullPointerException.class,
                () -> new Route("R1", List.of("E1", "W1"), positions, "S1"));
    }

    @Test
    void constructor_originalListChangedAfterCreation_routeUnchanged() {
        // Given
        List<String> sections = new ArrayList<>(List.of("E1", "W1", "G1"));
        Route route = new Route("R1", sections, W1_LEFT, "S1");

        // When
        sections.add("A1");

        // Then
        assertEquals(List.of("E1", "W1", "G1"), route.sections());
    }

    @Test
    void constructor_originalMapChangedAfterCreation_routeUnchanged() {
        // Given
        Map<String, SwitchPosition> positions = new HashMap<>(W1_LEFT);
        Route route = new Route("R1", List.of("E1", "W1", "G1"), positions, "S1");

        // When
        positions.put("W1", SwitchPosition.RIGHT);

        // Then
        assertEquals(SwitchPosition.LEFT, route.switchPositions().get("W1"));
    }

    @Test
    void switchPositions_modify_throwsUnsupportedOperation() {
        // Given: veränderbare Map übergeben, damit nur die Kopie in Route schützen kann
        Route route = new Route("R1", List.of("E1", "W1", "G1"), new HashMap<>(W1_LEFT), "S1");

        // When / Then
        assertThrows(UnsupportedOperationException.class,
                () -> route.switchPositions().put("W2", SwitchPosition.LEFT));
    }
}
