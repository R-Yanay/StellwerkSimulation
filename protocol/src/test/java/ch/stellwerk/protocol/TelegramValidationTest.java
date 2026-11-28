package ch.stellwerk.protocol;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests für die Prüfungen in den Konstruktoren der Telegramme.
 *
 * <p>Ein Telegramm, das sich laut Byte-Layout nicht übertragen liesse, darf gar nicht
 * erst entstehen.
 */
class TelegramValidationTest {

    // --- Seq ---

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 65_535})
    void constructor_seqWithinRange_isAccepted(int seq) {
        // When / Then
        assertDoesNotThrow(() -> new HelloAck(seq));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 65_536, Integer.MAX_VALUE})
    void constructor_seqOutOfRange_throwsIllegalArgument(int seq) {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new HelloAck(seq));
    }

    // --- Strings ---

    @Test
    void hello_nullTrainId_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class, () -> new Hello(1, null));
    }

    @Test
    void hello_emptyTrainId_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new Hello(1, ""));
    }

    @Test
    void hello_trainIdWith255Bytes_isAccepted() {
        // Given
        String trainId = "x".repeat(255);

        // When / Then
        assertDoesNotThrow(() -> new Hello(1, trainId));
    }

    /** 128 × «ä» sind nur 128 Zeichen, aber 256 Bytes in UTF-8 und passen nicht in das Längenbyte. */
    @Test
    void hello_trainIdWith256Utf8Bytes_throwsIllegalArgument() {
        // Given
        String trainId = "ä".repeat(128);

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new Hello(1, trainId));
    }

    @Test
    void routeRequest_emptyTarget_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new RouteRequest(1, "E1", ""));
    }

    @Test
    void positionReport_nullSection_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class, () -> new PositionReport(1, null));
    }

    // --- Listen ---

    @Test
    void routeGranted_emptySections_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new RouteGranted(1, List.of()));
    }

    @Test
    void routeGranted_256Sections_throwsIllegalArgument() {
        // Given
        List<String> sections = Collections.nCopies(256, "S");

        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new RouteGranted(1, sections));
    }

    @Test
    void routeGranted_sectionsContainEmptyString_throwsIllegalArgument() {
        // When / Then
        assertThrows(IllegalArgumentException.class, () -> new RouteGranted(1, List.of("E1", "")));
    }

    @Test
    void routeGranted_originalListChangedAfterCreation_telegramUnchanged() {
        // Given
        List<String> sections = new ArrayList<>(List.of("E1", "W1", "G1"));
        RouteGranted granted = new RouteGranted(3, sections);

        // When
        sections.add("A1");

        // Then
        assertEquals(List.of("E1", "W1", "G1"), granted.sections());
    }

    /**
     * Übergibt bewusst eine veränderbare {@link ArrayList}: Mit {@code List.of(...)} wäre der Test
     * auch ohne Kopie in {@link RouteGranted} grün, weil {@code List.of} schon unveränderlich ist.
     */
    @Test
    void routeGranted_modifySections_throwsUnsupportedOperation() {
        // Given
        RouteGranted granted = new RouteGranted(3, new ArrayList<>(List.of("E1", "W1", "G1")));

        // When / Then
        assertThrows(UnsupportedOperationException.class, () -> granted.sections().add("A1"));
    }

    // --- ReasonCode ---

    @Test
    void routeDenied_nullReason_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class, () -> new RouteDenied(1, null));
    }

    @Test
    void helloDenied_nullReason_throwsNullPointer() {
        // When / Then
        assertThrows(NullPointerException.class, () -> new HelloDenied(1, null));
    }

    // --- Typ ---

    static Stream<Arguments> allTelegrams() {
        return Stream.of(
                Arguments.of(new Hello(1, "IC1"), TelegramType.HELLO),
                Arguments.of(new HelloAck(1), TelegramType.HELLO_ACK),
                Arguments.of(new HelloDenied(1, ReasonCode.DUPLICATE_TRAIN_ID), TelegramType.HELLO_DENIED),
                Arguments.of(new RouteRequest(2, "E1", "G1"), TelegramType.ROUTE_REQUEST),
                Arguments.of(new RouteGranted(3, List.of("E1", "W1", "G1")), TelegramType.ROUTE_GRANTED),
                Arguments.of(new RouteDenied(2, ReasonCode.SECTION_NOT_FREE), TelegramType.ROUTE_DENIED),
                Arguments.of(new PositionReport(4, "E1"), TelegramType.POSITION_REPORT),
                Arguments.of(new RouteReleased(7), TelegramType.ROUTE_RELEASED));
    }

    @ParameterizedTest
    @MethodSource("allTelegrams")
    void type_eachTelegram_returnsMatchingType(Telegram telegram, TelegramType expected) {
        // When / Then
        assertEquals(expected, telegram.type());
    }
}
