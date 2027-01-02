<!-- Ten plik tworzy SQ2KRR/standard/zbuduj.py. Zmieniaj dane w SQ2KRR/standard/projekty/BRC-Sequent32-Diagnostics.json. -->
<p align="center"><img src="grafiki/naglowek.webp" width="100%" alt="BRC Sequent 32 Diagnostics"></p>

# BRC Sequent 32 Diagnostics 1.0.0

[Polski](README.md) · [English](README.en.md) · **Deutsch** · [Français](README.fr.md) · [Русский](README.ru.md)

**BRC Sequent 32 auf dem Telefon überwachen, ohne Laptop.**

Eine eigene Android-App mit selbst gebautem ESP32-Interface für Bluetooth und K-Line. Die App nutzt kein Internet und braucht kein Konto.

| Version | Stand | Voraussetzungen | Lizenz |
|:---:|:---:|:---:|:---:|
| 1.0.0 | abgeschlossen | Android 8.0+, ESP32 | [MIT](LICENSE) |

### [⬇ Herunterladen: Version 1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0)

<table>
<tr>
<td width="33%" align="center"><img src="media/kokpit-d07.jpg" alt="Übersicht"><br><sub>Übersicht</sub></td>
<td width="33%" align="center"><img src="media/wykresy-wtrysku-d07.jpg" alt="Einspritzdiagramme"><br><sub>Einspritzdiagramme</sub></td>
<td width="33%" align="center"><img src="media/oled-ruch-danych.jpg" alt="Interface mit OLED-Display"><br><sub>Interface mit OLED-Display</sub></td>
</tr>
</table>

## Funktionen

- Anzeige von Drehzahl, Drücken, Temperaturen und Einspritzzeiten
- Zeitdiagramme und CSV-Aufzeichnung
- Kraftstoffart und LPG-Füllstand, sofern das Steuergerät sie liefert
- Polnisch, Englisch, Deutsch, Italienisch, Russisch und Türkisch
- Interface mit OLED-Display und 3D-gedrucktem Gehäuse

## Installation

1. Baue das Interface nach dem [Anschlussplan](hardware/WIRING.md) und spiele die [Firmware](firmware/README.md) auf.
2. Kopple `BRC_KLINE_2026` in den Bluetooth-Einstellungen des Telefons.
3. Installiere die APK, erteile die Bluetooth-Berechtigungen und wähle das Interface.

## Erste Schritte

1. Starte die App bei stehendem Fahrzeug und eingeschalteter Zündung.
2. Verbinde dich mit dem Interface. Das OLED-Display zeigt den Datenverkehr.
3. Öffne die Übersicht und prüfe, ob Temperatur und Spannung plausibel sind.
4. Schalte die CSV-Aufzeichnung ein, wenn du den Lauf mit Benzin und mit LPG vergleichen willst.

## Vor der Verwendung

- **Nutze die App zum Überwachen.** Einstellen, Kalibrieren und Schreiben von Werten sind experimentell und wurden nicht an echter Hardware bestätigt.
- Stelle den Spannungswandler auf 5 V ein, bevor du den ESP32 anschließt. Lege niemals 12 V an den ESP32.
- Bediene die App nicht während der Fahrt. Sie ersetzt keine Fachwerkstatt für Autogas.
- Das Projekt ist abgeschlossen und wird nicht weiterentwickelt. Der Quellcode der App in diesem Repository ist Version 0.7.6.

## Dokumentation

- [Android-App](android/README.md)
- [ESP32-Firmware 0.12.1](firmware/README.md)
- [Anschlussplan](hardware/WIRING.md)
- [Gehäuse: 3MF und FreeCAD](hardware/3d/README.md)
- [Bauanleitung](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)
- [Video aus dem Fahrzeug](https://www.youtube.com/watch?v=55X_1NelyTw)
- [Änderungsverlauf](CHANGELOG.md)
- [Ausführliche Beschreibung (Polnisch)](dokumentacja/OPIS_SZCZEGOLOWY.md)
- [Fehler melden](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/issues)

## Lizenz

Code und Dokumentation des Projekts: [MIT](LICENSE). Bibliotheken und Materialien anderer Urheber behalten ihre eigenen Lizenzen.

Unabhängiges Projekt ohne Verbindung zu BRC. Der Name weist nur auf die Kompatibilität hin.

---

<p align="center"><a href="https://github.com/SQ2KRR">Alle Projekte</a> · <a href="https://github.com/SQ2KRR/SQ2KRR/blob/main/KONSTYTUCJA.md">Projektstandard (Polnisch)</a></p>
