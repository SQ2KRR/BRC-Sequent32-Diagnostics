# Historia zmian / Release history

## 2026-12-31 — Modele obudowy / Enclosure files

- Opublikowano korpus i pokrywę jako oryginalne modele 3MF oraz źródła FreeCAD (MIT).
- Sprawdzono zamknięcie siatek oraz poprawność zapisanych brył BREP. Brak nowej próby druku i pełnego przeliczenia drzewa w FreeCAD 1.1.
- Nie odnaleziono osobnego zacisku przewodu. Zmiana dokumentacji i modeli; APK, firmware i wydanie 1.0.0 bez zmian.

## 2026-12-03 — Public documentation and visual layout

- Reorganized the public README, added independent project illustrations and a bilingual summary.
- Added a generated illustrative cover, three anonymized application screenshots and three real hardware photographs; documented the distinction between illustration and development evidence.
- Clarified final APK versus historical source snapshot and research status.
- Documentation only; APK, firmware, release tag and physical test status unchanged.

## 2026-12-02 — BRC Android 32 v1.0.0 Final Edition

- Published the final signed Android APK and SHA-256 checksum in [GitHub Releases](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/latest).
- Verified published APK digest against the received production-signed file; version 1.0.0 (33).
- Unit tests and Android Lint passed during the build. No new physical ECU test is claimed.
- Added final-release links and documented experimental ECU-changing functions and monitoring-only recommendation.
- The original monitoring goal is achieved; no further development or support is currently planned. Earlier development APKs remain archived.

## 2026-11-28 — Initial public documentation and ESP32 source

- Added firmware v0.12.1 with Bluetooth Classic, K-Line initialization and SH1106 OLED.
- Preserved the original C++ source; removed fixed COM4 settings from the PlatformIO configuration.
- Added hardware wiring, installation information and demonstration video link.
- Android v0.7.3 APK uploaded by the author; direct download added to documentation.
- Three 3MF models remain pending binary upload.
- No new compilation or hardware tests were performed during publication.

## 2026-11-29 — Android development source archive v0.7.6

- Preserved independent Kotlin source, Android/Gradle configuration, unit tests and profile-generation scripts.
- Added public research summary and handover instructions, including test status and remaining issues.
- Excluded manufacturer applications, complete diagnostic databases and private research archives. The generated profile data is not included.
- Existing v0.7.3 APK and ESP32 v0.12.1 remain unchanged. No new public binary or license was created.

## 2026-11-29 — Android APK v0.7.6

- Added the verified development APK v0.7.6 from the completed build, without rebuilding or changing its contents.
- Updated the main download link; retained v0.7.3 and ESP32 v0.12.1.
- Hardware confirmation of the new LPG indicator and background communication remains pending.
