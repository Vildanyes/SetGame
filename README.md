# Set Game

Das Kartenspiel SET als Android-App in Java. Abschlussprojekt im Kurs Mobile Software Development.

<img src="screenshot.jpg" width="260" alt="Spielfeld mit zwölf Karten, drei davon als Hinweis markiert">

Eine kurze Demo als Video gibt es auf [vildanyes.github.io](https://vildanyes.github.io/#projekte).

## Spielregeln

Jede der 81 Karten hat vier Eigenschaften: Anzahl, Form, Füllung und Farbe. Drei Karten bilden ein Set, wenn jede Eigenschaft auf allen drei Karten entweder gleich oder überall verschieden ist. Ein richtiges Set gibt drei Punkte, ein falsches kostet einen.

## Funktionen

- Einzelspieler, auf Wunsch mit Countdown
- Spiel gegen den Computer in drei Schwierigkeitsstufen (Easy, Medium, Hard)
- Hinweis, der ein gültiges Set kurz markiert
- Drei weitere Karten auf Knopfdruck, oder automatisch, wenn kein Set auf dem Feld liegt
- Töne, Hoch- und Querformat, gespeicherte Einstellungen

## Aufbau

| Paket | Aufgabe |
|---|---|
| `model` | `Card` und `Deck`: die 81 Karten, Mischen und Austeilen |
| `logic` | `GameController` als Zustandsautomat, `SetValidator`, `AiOpponent` |
| `ui` | Activities, `CardAdapter` für die RecyclerView, `SoundManager` |

Der `GameController` kennt keine Views. Er meldet Änderungen über das Interface `GameControllerListener` an die Oberfläche.

Ob drei Karten ein Set sind, prüft eine Zeile je Eigenschaft: `(x + y + z) % 3 == 0`.

## Technik

Java, XML, Android SDK (minSdk 24, targetSdk 34), AndroidX, Material Components, RecyclerView, Gradle, JUnit 4

## Starten

Projekt in Android Studio öffnen und auf einem Emulator oder Gerät starten. Gradle 8.4 braucht hier JDK 17.

Tests ausführen:

```bash
./gradlew test
```

Unter Windows: `gradlew.bat test`
