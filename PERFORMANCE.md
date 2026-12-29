# Lumen Client - konfiguracja wydajnosciowa

## 1. Zestaw modow (wszystko w modpack/modrinth.index.json)

| Mod | Rola | Wersja 1.21.4 |
|---|---|---|
| Sodium | zastepuje renderer chunkow | 0.6.13 |
| Lithium | optymalizacja logiki serwera i klienta | 0.15.3 |
| FerriteCore | mniejsze zuzycie RAM | 7.1.1 |
| ImmediatelyFast | szybszy HUD, tekst, render bezposredni | 1.8.9 |
| EntityCulling | nie rysuje niewidocznych encji | 1.12.3 |
| Iris | shadery | 1.8.8 |
| Fabric API | wymagane | 0.119.4 |

Opcjonalnie: ModernFix (szybszy start), Krypton (siec), Dynamic FPS (limit FPS w tle),
BadOptimizations. Dodawaj po jednym i sprawdzaj FPS - wiecej modow nie znaczy wiecej klatek.

## 2. options.txt (plik options.txt w katalogu z projektem)

Kluczowe ustawienia:
- `maxFps:260` i `enableVsync:false` - bez limitu odswiezania ekranu
- `renderDistance:10`, `simulationDistance:8` - najwiekszy pojedynczy zysk
- `entityDistanceScaling:0.85` - mniej animowanych encji
- `particles:1` (Decreased) - efektow nadal widac
- `ao:true` + `graphicsMode:1` (Fancy) - miekki blending i ladne liscie zostaja
- `renderClouds:"fast"` - chmury bez kosztu "true"
- `inactivityFpsLimit:"minimized"` - gra zwalnia tylko zminimalizowana

## 3. Shader (shader-settings/lumen-fast.json)

Complementary Unbound w profilu **LOW**: cienie 1 krok, brak colored lighting, brak
world-space reflections, FXAA wlaczony. Efekt: ladne slonce, mgla i woda przy spadku
klatkow rzedu kilku procent. Alternatywa na slaby sprzet: MakeUp - Ultra Fast (profil
FAST/POTATO), ktory kosztuje jeszcze mniej.

## 4. Klient (wlasny mod)

- Zoom pod **C** - plynne FOV z easingiem i wygladzaniem ruchu kamery
- ClickGUI pod **Right Shift** - animowane przejscie, zaokraglone rogi, akcent #38BDF8
- Kazdy element HUD mozna wylaczyc jednym kliknieciem, wiec nie placisz klatkami za nic
- Cala implementacja uzywa API 1.21.4 (HudLayerRegistrationCallback, DrawContext, Yarn
  `getFov`, `updateMouse`, `getArmorStack`) - bez metod z 1.16.5
