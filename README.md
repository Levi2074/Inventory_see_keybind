# Invsee Keybind (Fabric 1.21.11, clientseitig)

Taste drücken -> `/invsee <Name>` für den Zielspieler.

## Einstellungen (Mod Menu > Invsee Keybind > Konfigurieren)
- Max. Distanz in Blöcken (1–256, Slider, ganze Blöcke)
- Toggle "Nur beim Anschauen":
  - AUS: nächster Spieler in Reichweite
  - AN: nur der Spieler, auf den du zielst (Blöcke dazwischen werden ignoriert)
- Button "Keybind: ..." -> anklicken, dann gewünschte Taste drücken (ESC = Taste entfernen)
Gespeichert in `config/invsee-keybind.json`.

## Bauen
Java 21 nötig. Beim ersten Start lädt `gradlew` Gradle selbst herunter.

    Windows:     gradlew.bat build
    Linux/macOS: ./gradlew build

Fertige Mod: `build/libs/invsee-keybind-1.2.1.jar` (NICHT die -sources.jar) in den mods-Ordner.
Benötigt: Fabric Loader, Fabric API, Mod Menu (für das Menü).

## Falls der Build wegen Versionen fehlschlägt
Werte in `gradle.properties` mit https://fabricmc.net/develop/ abgleichen.
