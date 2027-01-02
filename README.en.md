<!-- Ten plik tworzy SQ2KRR/standard/zbuduj.py. Zmieniaj dane w SQ2KRR/standard/projekty/BRC-Sequent32-Diagnostics.json. -->
<p align="center"><img src="grafiki/naglowek.webp" width="100%" alt="BRC Sequent 32 Diagnostics"></p>

# BRC Sequent 32 Diagnostics 1.0.0

[Polski](README.md) · **English** · [Deutsch](README.de.md) · [Français](README.fr.md) · [Русский](README.ru.md)

**Monitor a BRC Sequent 32 system on your phone, without a laptop.**

An original Android application with a custom ESP32 Bluetooth and K-Line interface. The app does not use the internet or need an account.

| Version | Status | Requires | Licence |
|:---:|:---:|:---:|:---:|
| 1.0.0 | completed | Android 8.0+, ESP32 | [MIT](LICENSE) |

### [⬇ Download version 1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0)

<table>
<tr>
<td width="33%" align="center"><img src="media/kokpit-d07.jpg" alt="Dashboard"><br><sub>Dashboard</sub></td>
<td width="33%" align="center"><img src="media/wykresy-wtrysku-d07.jpg" alt="Injection graphs"><br><sub>Injection graphs</sub></td>
<td width="33%" align="center"><img src="media/oled-ruch-danych.jpg" alt="Interface with an OLED screen"><br><sub>Interface with an OLED screen</sub></td>
</tr>
</table>

## Features

- Dashboard with engine speed, pressure, temperatures and injection times
- Time graphs and CSV logging
- Fuel state and LPG level, where the controller provides them
- Polish, English, German, Italian, Russian and Turkish
- Interface with an OLED screen and a 3D-printed case

## Installation

1. Build the interface from the [wiring reference](hardware/WIRING.md) and flash the [firmware](firmware/README.md).
2. Pair `BRC_KLINE_2026` in the phone's Bluetooth settings.
3. Install the APK, grant Bluetooth permissions and select the interface.

## First steps

1. Start the app with the car stationary and the ignition on.
2. Connect to the interface. The OLED screen shows the data traffic.
3. Open the dashboard and check that the temperature and voltage look plausible.
4. Turn on CSV logging if you want to compare running on petrol and on LPG.

## Before you use it

- **Use the app for monitoring.** Adjustment, calibration and writing settings are experimental and have not been verified on hardware.
- Set the converter to 5 V before connecting the ESP32. Never apply 12 V to the ESP32.
- Do not operate the app while driving. It does not replace professional LPG service.
- The project is complete and no longer developed. The app source in this repository is version 0.7.6.

## Documentation

- [Android application](android/README.md)
- [ESP32 firmware 0.12.1](firmware/README.md)
- [Wiring](hardware/WIRING.md)
- [Enclosure — 3MF and FreeCAD](hardware/3d/README.md)
- [Build guide](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)
- [Vehicle demonstration video](https://www.youtube.com/watch?v=55X_1NelyTw)
- [Changelog](CHANGELOG.md)
- [Detailed description (Polish)](dokumentacja/OPIS_SZCZEGOLOWY.md)
- [Report a problem](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/issues)

## Licence

Project code and documentation: [MIT](LICENSE). Third-party libraries and materials keep their own licences.

Independent project, not affiliated with BRC. The name only indicates compatibility.

---

<p align="center"><a href="https://github.com/SQ2KRR">All projects</a> · <a href="https://github.com/SQ2KRR/SQ2KRR/blob/main/KONSTYTUCJA.md">Project standard (Polish)</a></p>
