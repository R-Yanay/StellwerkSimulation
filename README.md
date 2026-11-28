# StellwerkSimulation

Ein vereinfachtes, netzwerkbasiertes Stellwerk: Simulierte Züge fahren sicher durch einen kleinen Bahnhof, alles ist live im Browser sichtbar. Ein Signal wird nur Grün, wenn der ganze Weg frei und gesichert ist.

## Voraussetzungen und Start

- Java 25, Maven 3.9+, Node.js (für die Live-Ansicht)

```
mvn clean verify                  # alles bauen und testen
mvn -pl interlocking exec:java    # Stellwerk starten
mvn -pl train-sim exec:java       # Züge starten
```

Live-Ansicht: http://localhost:8080

## Aufbau

| Modul | Inhalt |
|---|---|
| `protocol` | Telegramme und binäres Protokoll (Encoder/Decoder) |
| `interlocking` | Stellwerk: Sicherheitslogik, Streckenplan, TCP-Server (Port 5000), Web-Server |
| `train-sim` | Zug-Simulator, jeder Zug ein Thread mit eigener TCP-Verbindung |
| `web` | Live-Ansicht in HTML, CSS und TypeScript |

Züge senden Telegramme über TCP an das Stellwerk. Ein einziger Stellwerk-Thread prüft alle Anfragen der Reihe nach und reserviert Fahrstrassen ganz oder gar nicht. Änderungen gehen per WebSocket an den Browser.
