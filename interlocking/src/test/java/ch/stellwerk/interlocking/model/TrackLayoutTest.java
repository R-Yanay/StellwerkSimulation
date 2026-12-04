package ch.stellwerk.interlocking.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests für {@link TrackLayout}: Zugriff per ID, Suche nach Start und Ziel, doppelte IDs.
 */
class TrackLayoutTest {

    private final TrackLayout station = TestLayouts.smallStation();

    // --- Zugriff per ID ---

    @Test
    void findSection_knownId_returnsSection() {
        // When
        Optional<Section> found = station.findSection("G1");

        // Then
        assertEquals(Optional.of(new Section("G1")), found);
    }

    @Test
    void findSection_unknownId_returnsEmpty() {
        // When
        Optional<Section> found = station.findSection("X9");

        // Then
        assertTrue(found.isEmpty());
    }

    @Test
    void findSwitch_knownId_returnsSwitchWithBranches() {
        // When
        Switch w1 = station.findSwitch("W1").orElseThrow();

        // Then
        assertEquals(new Switch("W1", "W1", "G1", "G2"), w1);
    }

    @Test
    void findSignal_unknownId_returnsEmpty() {
        // When
        Optional<Signal> found = station.findSignal("S2");

        // Then
        assertTrue(found.isEmpty());
    }

    @Test
    void findRouteById_knownId_returnsRoute() {
        // When
        Route route = station.findRouteById("R3").orElseThrow();

        // Then
        assertEquals(List.of("G1", "W2", "A1"), route.sections());
    }

    // --- Suche nach Start und Ziel ---

    @Test
    void findRoute_startAndTargetOfR2_returnsR2() {
        // When
        Optional<Route> found = station.findRoute("E1", "G2");

        // Then
        assertEquals("R2", found.orElseThrow().id());
    }

    @Test
    void findRoute_reversedDirection_returnsEmpty() {
        // When: Fahrstrassen gelten nur in Fahrtrichtung
        Optional<Route> found = station.findRoute("G1", "E1");

        // Then
        assertTrue(found.isEmpty());
    }

    @Test
    void findRoute_noDirectRoute_returnsEmpty() {
        // When: E1 → A1 gibt es nicht als eine Fahrstrasse, nur über zwei
        Optional<Route> found = station.findRoute("E1", "A1");

        // Then
        assertTrue(found.isEmpty());
    }

    // --- Listen ---

    @Test
    void sections_smallStation_keepsPlanOrder() {
        // When
        List<String> ids = station.sections().stream().map(Section::id).toList();

        // Then
        assertEquals(List.of("E1", "W1", "G1", "G2", "W2", "A1"), ids);
    }

    @Test
    void routes_modify_throwsUnsupportedOperation() {
        // When / Then
        assertThrows(UnsupportedOperationException.class, () -> station.routes().clear());
    }

    // --- doppelte IDs ---

    @Test
    void constructor_duplicateSectionId_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new TrackLayout(
                List.of(new Section("E1"), new Section("E1")), List.of(), List.of(), List.of()));
    }

    @Test
    void constructor_duplicateRouteId_throwsIllegalArgument() {
        // Given
        Route first = new Route("R1", List.of("E1", "G1"), Map.of(), "S1");
        Route second = new Route("R1", List.of("E1", "G2"), Map.of(), "S1");

        // When / Then
        assertThrows(IllegalArgumentException.class,
                () -> new TrackLayout(List.of(), List.of(), List.of(), List.of(first, second)));
    }

    @Test
    void constructor_twoRoutesWithSameStartAndTarget_throwsIllegalArgument() {
        // Given: gleicher Start und gleiches Ziel, aber anderer Weg
        Route viaW1 = new Route("R1", List.of("E1", "W1", "G1"), Map.of(), "S1");
        Route viaW9 = new Route("R9", List.of("E1", "W9", "G1"), Map.of(), "S1");

        // When / Then
        assertThrows(IllegalArgumentException.class,
                () -> new TrackLayout(List.of(), List.of(), List.of(), List.of(viaW1, viaW9)));
    }

    @Test
    void constructor_sameIdForSectionAndSwitch_isAllowed() {
        // When: Weiche W1 liegt im Abschnitt W1, die gleiche ID ist gewollt
        TrackLayout layout = new TrackLayout(
                List.of(new Section("W1")), List.of(new Switch("W1", "W1", "G1", "G2")), List.of(), List.of());

        // Then
        assertTrue(layout.findSection("W1").isPresent());
        assertTrue(layout.findSwitch("W1").isPresent());
    }
}
