# Lumen Client

Lekki, minimalistyczny client do Minecrafta 1.21.4 (Fabric, Java 21).

## Funkcje

- `ModuleManager` z kategoriami HUD / Gameplay / Visual
- ClickGUI pod **Right Shift**: ciemny panel, zaokraglone rogi, easing, akcent `#38BDF8`
- HUD: FPS, Ping, Coordinates, Keystrokes (animowane), Armor Status
- HUD Editor: przeciaganie elementow myszka (przycisk "HUD Editor" w ClickGUI)
- Zoom pod **C**: plynne FOV + wygladzanie kamery
- Custom main menu (Mixin na `TitleScreen`) z animacja przyciskow
- Konfiguracja w `config/lumenclient.json`

## Budowanie

```bash
gradle build          # lub ./gradlew build
```

Plik wynikowy: `build/libs/lumen-client-1.0.0.jar`.

## Uruchomienie w IDE

```bash
gradle runClient
```

## Modpack

`modpack/modrinth.index.json` to gotowy plik dla Modrinth App / Prism: wrzucasz go razem z
katalogiem `overrides/` (z buildem moda w `overrides/mods/`) do archiwum `.mrpack`.
Sam `modrinth.index.json` nie jest archiwum - bez `overrides/` nie zaimportuje sie.

## Wydajnosc

Mody wydajnosciowe sa w `modpack/modrinth.index.json`: Sodium, Lithium, FerriteCore,
ImmediatelyFast, EntityCulling, Iris, plus opcjonalne ModernFix / BadOptimizations.
Dokladne wersje i hashe sa zapisane w tym pliku.
