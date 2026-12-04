/**
 * Bausteine des Bahnhofs: Abschnitte, Weichen, Signale und Fahrstrassen.
 *
 * <p>Alle Klassen beschreiben nur den <em>Plan</em> und sind unveränderlich (Entscheidung E11).
 * Der Zustand, also ob ein Abschnitt besetzt ist, wie eine Weiche steht und was ein Signal
 * zeigt, liegt allein im {@code Interlocking}. Die Enums {@link ch.stellwerk.interlocking.model.SectionState},
 * {@link ch.stellwerk.interlocking.model.SwitchPosition} und {@link ch.stellwerk.interlocking.model.SignalAspect}
 * liefern dafür das Vokabular.
 *
 * <p>Die Records verweisen per ID aufeinander, nicht per Objekt-Referenz. Ob jede ID existiert,
 * prüft der Validator beim Laden des Streckenplans.
 */
package ch.stellwerk.interlocking.model;
