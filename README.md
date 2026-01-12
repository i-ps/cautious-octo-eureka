# Aplikacja Android - Object Detector

Aplikacja do rozpoznawania obiektów na zdjęciach z wykorzystaniem AI (ML Kit), zapisywania wyników do JSON i generowania kodów QR.

## Funkcjonalności

- **Robienie zdjęć**: Wykorzystuje CameraX do robienia zdjęć przedmiotów
- **Rozpoznawanie AI**: Google ML Kit do rozpoznawania obiektów na zdjęciach
- **Zapis do JSON**: Zapisuje rozpoznane obiekty do pliku JSON z timestampem
- **Generator QR**: Tworzy kod QR z linkiem do listy obiektów

## Wymagania

- Android Studio Arctic Fox lub nowszy
- Android SDK 24 (Android 7.0) lub wyższy
- Urządzenie z kamerą

## Technologie

- **Język**: Kotlin
- **Camera**: CameraX
- **AI/ML**: Google ML Kit Object Detection
- **JSON**: Gson
- **QR Codes**: ZXing
- **UI**: ViewBinding, ConstraintLayout

## Instalacja

1. Otwórz projekt w Android Studio
2. Zsynchronizuj Gradle:
   ```
   File > Sync Project with Gradle Files
   ```
3. Podłącz urządzenie Android lub uruchom emulator
4. Kliknij "Run" lub naciśnij Shift+F10

## Użycie

1. **Uruchom aplikację** - przy pierwszym uruchomieniu zostaniesz poproszony o uprawnienia do kamery
2. **Zrób zdjęcie** - naciśnij przycisk "Zrób zdjęcie"
3. **Poczekaj na rozpoznanie** - aplikacja automatycznie rozpozna obiekty na zdjęciu
4. **Zobacz wyniki** - rozpoznane obiekty pojawią się na liście
5. **Zapisz i generuj QR** - naciśnij przycisk, aby zapisać do JSON i wygenerować kod QR
6. **Zeskanuj QR** - kod QR zawiera link do zapisanego pliku JSON

## Struktura projektu

```
app/
├── src/main/
│   ├── java/com/example/objectdetector/
│   │   ├── MainActivity.kt              # Główna aktywność
│   │   ├── ObjectDetectionManager.kt    # Zarządzanie rozpoznawaniem AI
│   │   ├── JsonManager.kt               # Obsługa JSON
│   │   ├── QRCodeGenerator.kt           # Generowanie kodów QR
│   │   └── DetectedObject.kt            # Model danych
│   ├── res/
│   │   ├── layout/
│   │   │   └── activity_main.xml        # Layout UI
│   │   └── values/
│   │       ├── strings.xml              # Teksty
│   │       ├── colors.xml               # Kolory
│   │       └── themes.xml               # Tematy
│   └── AndroidManifest.xml              # Manifest z uprawnieniami
└── build.gradle.kts                     # Zależności
```

## Format JSON

Przykładowy plik JSON:

```json
{
  "timestamp": "2026-01-08_15-30-45",
  "totalObjects": 3,
  "objects": [
    {
      "name": "Book",
      "confidence": "85.50%",
      "detectedAt": "2026-01-08 15:30:45"
    },
    {
      "name": "Phone",
      "confidence": "92.30%",
      "detectedAt": "2026-01-08 15:30:45"
    }
  ]
}
```

## Uprawnienia

Aplikacja wymaga następujących uprawnień:
- `CAMERA` - do robienia zdjęć
- `READ_EXTERNAL_STORAGE` - do odczytu plików
- `WRITE_EXTERNAL_STORAGE` - do zapisu plików JSON (Android 9 i niżej)
- `INTERNET` - dla ML Kit (pobieranie modeli)

## Uwagi

- Pliki JSON są zapisywane w: `/storage/emulated/0/Android/data/com.example.objectdetector/files/ObjectDetector/`
- ML Kit automatycznie pobiera modele przy pierwszym użyciu (wymaga internetu)
- Rozpoznawanie działa najlepiej przy dobrym oświetleniu
- Kod QR zawiera lokalną ścieżkę do pliku - w produkcji należy dodać upload do serwera

## Dalszy rozwój

- Upload plików JSON na serwer
- Współdzielenie kodów QR
- Historia rozpoznanych obiektów
- Edycja nazw obiektów
- Export do innych formatów (CSV, XML)
- Rozpoznawanie tekstu (OCR)

## Licencja

Projekt edukacyjny - do użytku własnego

## Autor

Utworzone: Styczeń 2026
