package ch.stellwerk.interlocking.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Der ganze Bahnhof: alle Abschnitte, Weichen, Signale und Fahrstrassen des Plans.
 *
 * <p>Unveränderlich und darum gefahrlos zwischen Threads teilbar. Der Konstruktor prüft nur,
 * was er für den Zugriff per ID braucht (keine doppelten IDs, keine zwei Fahrstrassen mit
 * gleichem Start und Ziel). Ob alle Verweise zwischen den Teilen stimmen, prüft der Validator
 * beim Laden des Streckenplans.
 */
public final class TrackLayout {

    // Listen für die Reihenfolge aus dem Plan, Maps für den schnellen Zugriff per ID.
    private final List<Section> sections;
    private final List<Switch> switches;
    private final List<Signal> signals;
    private final List<Route> routes;

    private final Map<String, Section> sectionsById;
    private final Map<String, Switch> switchesById;
    private final Map<String, Signal> signalsById;
    private final Map<String, Route> routesById;
    private final Map<String, Route> routesByStartAndTarget;

    /**
     * Erstellt den Bahnhof aus seinen Teilen.
     *
     * @param sections alle Abschnitte
     * @param switches alle Weichen
     * @param signals  alle Signale
     * @param routes   alle Fahrstrassen
     * @throws NullPointerException     wenn eine Liste oder ein Eintrag {@code null} ist
     * @throws IllegalArgumentException wenn eine ID innerhalb ihrer Art doppelt vorkommt oder zwei
     *                                  Fahrstrassen denselben Start und dasselbe Ziel haben
     */
    public TrackLayout(List<Section> sections, List<Switch> switches, List<Signal> signals, List<Route> routes) {
        this.sections = List.copyOf(sections);
        this.switches = List.copyOf(switches);
        this.signals = List.copyOf(signals);
        this.routes = List.copyOf(routes);

        this.sectionsById = indexUnique(this.sections, Section::id, "section");
        this.switchesById = indexUnique(this.switches, Switch::id, "switch");
        this.signalsById = indexUnique(this.signals, Signal::id, "signal");
        this.routesById = indexUnique(this.routes, Route::id, "route");
        this.routesByStartAndTarget = indexUnique(this.routes,
                route -> startTargetKey(route.start(), route.target()), "route from/to");
    }

    /**
     * Baut eine unveränderliche Map von Schlüssel zu Element und lehnt doppelte Schlüssel ab.
     *
     * @param items  Elemente
     * @param keyOf  wie der Schlüssel eines Elements bestimmt wird, z.B. {@code Section::id}
     * @param kind   Art des Elements für die Fehlermeldung
     */
    private static <T> Map<String, T> indexUnique(List<T> items, Function<T, String> keyOf, String kind) {
        Map<String, T> index = new HashMap<>();
        for (T item : items) {
            String key = keyOf.apply(item);
            // put liefert den alten Wert zurück; ist er nicht null, gab es den Schlüssel schon.
            if (index.put(key, item) != null) {
                throw new IllegalArgumentException("duplicate " + kind + " " + key);
            }
        }
        return Map.copyOf(index);
    }

    /** Schlüssel für die Suche nach Start und Ziel, z.B. {@code "E1->G1"}. */
    private static String startTargetKey(String start, String target) {
        return start + "->" + target;
    }

    /**
     * Liefert alle Abschnitte in der Reihenfolge des Plans.
     *
     * @return unveränderliche Liste
     */
    public List<Section> sections() {
        return sections;
    }

    /**
     * Liefert alle Weichen in der Reihenfolge des Plans.
     *
     * @return unveränderliche Liste
     */
    public List<Switch> switches() {
        return switches;
    }

    /**
     * Liefert alle Signale in der Reihenfolge des Plans.
     *
     * @return unveränderliche Liste
     */
    public List<Signal> signals() {
        return signals;
    }

    /**
     * Liefert alle Fahrstrassen in der Reihenfolge des Plans.
     *
     * @return unveränderliche Liste
     */
    public List<Route> routes() {
        return routes;
    }

    /**
     * Sucht einen Abschnitt.
     *
     * @param id ID des Abschnitts
     * @return der Abschnitt oder {@link Optional#empty()}, wenn es ihn nicht gibt
     */
    public Optional<Section> findSection(String id) {
        return Optional.ofNullable(sectionsById.get(Objects.requireNonNull(id)));
    }

    /**
     * Sucht eine Weiche.
     *
     * @param id ID der Weiche
     * @return die Weiche oder {@link Optional#empty()}, wenn es sie nicht gibt
     */
    public Optional<Switch> findSwitch(String id) {
        return Optional.ofNullable(switchesById.get(Objects.requireNonNull(id)));
    }

    /**
     * Sucht ein Signal.
     *
     * @param id ID des Signals
     * @return das Signal oder {@link Optional#empty()}, wenn es es nicht gibt
     */
    public Optional<Signal> findSignal(String id) {
        return Optional.ofNullable(signalsById.get(Objects.requireNonNull(id)));
    }

    /**
     * Sucht eine Fahrstrasse über ihre ID.
     *
     * @param id ID der Fahrstrasse
     * @return die Fahrstrasse oder {@link Optional#empty()}, wenn es sie nicht gibt
     */
    public Optional<Route> findRouteById(String id) {
        return Optional.ofNullable(routesById.get(Objects.requireNonNull(id)));
    }

    /**
     * Sucht die Fahrstrasse von einem Start- zu einem Zielabschnitt, wie ein Zug sie mit
     * {@code ROUTE_REQUEST} anfragt.
     *
     * @param start  ID des Startabschnitts
     * @param target ID des Zielabschnitts
     * @return die Fahrstrasse oder {@link Optional#empty()}, wenn es keine gibt
     */
    public Optional<Route> findRoute(String start, String target) {
        Objects.requireNonNull(start);
        Objects.requireNonNull(target);
        return Optional.ofNullable(routesByStartAndTarget.get(startTargetKey(start, target)));
    }
}
