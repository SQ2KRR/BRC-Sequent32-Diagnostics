<!-- Ten plik tworzy SQ2KRR/standard/zbuduj.py. Zmieniaj dane w SQ2KRR/standard/projekty/BRC-Sequent32-Diagnostics.json. -->
<p align="center"><img src="grafiki/naglowek.webp" width="100%" alt="BRC Sequent 32 Diagnostics"></p>

# BRC Sequent 32 Diagnostics 1.0.0

**Polski** · [English](README.en.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · [Русский](README.ru.md)

**Podgląd instalacji BRC Sequent 32 na telefonie, bez laptopa.**

Autorska aplikacja na Androida i własny interfejs ESP32 Bluetooth z torem K-Line. Aplikacja nie łączy się z internetem i nie wymaga konta.

| Wersja | Stan | Wymagania | Licencja |
|:---:|:---:|:---:|:---:|
| 1.0.0 | zakończona | Android 8.0+, ESP32 | [MIT](LICENSE) |

### [⬇ Pobierz wersję 1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0)

<table>
<tr>
<td width="33%" align="center"><img src="media/kokpit-d07.jpg" alt="Kokpit"><br><sub>Kokpit</sub></td>
<td width="33%" align="center"><img src="media/wykresy-wtrysku-d07.jpg" alt="Wykresy wtrysku"><br><sub>Wykresy wtrysku</sub></td>
<td width="33%" align="center"><img src="media/oled-ruch-danych.jpg" alt="Interfejs z ekranem OLED"><br><sub>Interfejs z ekranem OLED</sub></td>
</tr>
</table>

## Możliwości

- Kokpit z obrotami, ciśnieniem, temperaturami i czasami wtrysku
- Wykresy w czasie i zapis do CSV
- Stan paliwa i wskaźnik poziomu LPG, jeśli sterownik je udostępnia
- Język polski, angielski, niemiecki, włoski, rosyjski i turecki
- Interfejs z ekranem OLED i obudową z drukarki 3D

## Instalacja

1. Zbuduj interfejs według [schematu](hardware/WIRING.md) i wgraj [firmware](firmware/README.md).
2. Sparuj `BRC_KLINE_2026` w ustawieniach Bluetooth telefonu.
3. Zainstaluj plik APK, nadaj uprawnienia Bluetooth i wybierz interfejs.

## Pierwsze kroki

1. Uruchom aplikację przy stojącym samochodzie, z włączonym zapłonem.
2. Połącz się z interfejsem. Ekran OLED pokaże ruch danych.
3. Otwórz kokpit i sprawdź, czy temperatura i napięcie mają sens.
4. Włącz zapis do CSV, jeśli chcesz porównać pracę na benzynie i na gazie.

## Zanim użyjesz

- **Używaj aplikacji do podglądu parametrów.** Regulacja, kalibracja i zapis nastaw są eksperymentalne i niesprawdzone na sprzęcie.
- Przed podłączeniem ESP32 ustaw przetwornicę na 5 V. Nie podawaj 12 V na ESP32.
- Nie obsługuj aplikacji podczas jazdy. Nie zastępuje ona serwisu LPG.
- Projekt jest zakończony i nie jest dalej rozwijany. Źródła aplikacji w repozytorium to wersja 0.7.6.

## Dokumentacja

- [Aplikacja Android](android/README.md)
- [Firmware ESP32 0.12.1 (po angielsku)](firmware/README.md)
- [Schemat połączeń](hardware/WIRING.md)
- [Obudowa — 3MF i FreeCAD](hardware/3d/README.md)
- [Instrukcja budowy (po angielsku)](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)
- [Film z próby w samochodzie](https://www.youtube.com/watch?v=55X_1NelyTw)
- [Historia zmian](CHANGELOG.md)
- [Szczegółowy opis](dokumentacja/OPIS_SZCZEGOLOWY.md)
- [Zgłoś błąd](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/issues)

## Licencja

Kod i dokumentacja projektu: [MIT](LICENSE). Biblioteki i materiały innych autorów zachowują własne licencje.

Projekt niezależny, niepowiązany z firmą BRC. Nazwa wskazuje tylko zgodność.

---

<p align="center"><a href="https://github.com/SQ2KRR">Wszystkie projekty</a> · <a href="https://github.com/SQ2KRR/SQ2KRR/blob/main/KONSTYTUCJA.md">Zasady projektów</a></p>
