> Szczegółowy opis przeniesiony ze strony głównej 30.12.2026. Aktualną wersję i pobieranie podaje [strona projektu](../README.md).

# BRC Sequent 32 — DIY Bluetooth Diagnostics

<p align="center">
  <strong>Final Edition · v1.0.0 · Android 8.0+ · ESP32 · Bluetooth Classic · K-Line</strong>
</p>

<p align="center">
  <a href="https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/download/v1.0.0/BRC_Android_32.apk"><strong>⬇ Download APK v1.0.0</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0">Release &amp; checksum</a>
  &nbsp;·&nbsp;
  <a href="https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/">Build guide</a>
  &nbsp;·&nbsp;
  <a href="https://www.youtube.com/watch?v=55X_1NelyTw">Vehicle demonstration</a>
</p>

## The real interface and Android application

<p align="center">
  <a href="../media/interfejs-w-pojezdzie.jpg"><img src="../media/interfejs-w-pojezdzie.jpg" height="280" alt="Real ESP32 interface connected during vehicle testing"></a>
  <a href="../media/oled-ruch-danych.jpg"><img src="../media/oled-ruch-danych.jpg" height="280" alt="Real OLED traffic display in the printed enclosure"></a>
  <a href="../media/kokpit-d07.jpg"><img src="../media/kokpit-d07.jpg" height="280" alt="Actual Android dashboard during development"></a>
</p>

<p align="center"><em>Author's actual prototype photographs and a development screenshot. Click to enlarge. Exact APK build not established. Portable adapter, not a permanent under-bonnet installation.</em></p>

[More photographs and image notes](../media/README.md)

## A smartphone instead of a laptop

I started this independent, non-commercial hobby project because I wanted to monitor my BRC LPG installation on a smartphone without carrying a laptop. The project combines an Android diagnostic application with a custom ESP32 Bluetooth Classic / K-Line interface, an L9637D transceiver, a small OLED display and a 3D-printed enclosure.

The original goal has been achieved. **Version 1.0.0 is the final application release (2 December 2026). No further development or support is currently planned.**

> [!IMPORTANT]
> Use the application for **monitoring only** unless the relevant functions have been independently validated by a qualified LPG specialist in controlled conditions. ECU adjustment, calibration, map editing and other ECU-changing functions are experimental. Writing settings and their persistence have not been verified on hardware. Not all functions and ECU variants have been tested. Do not operate the app while driving.

## Android application

| Feature | Description |
|---|---|
| Dashboard | Configurable view of engine speed, pressure, temperatures and injection times, where supported by the ECU profile. |
| Parameters & graphs | Diagnostic values and time-series plots. Displayed values depend on the ECU and available sensors. |
| Fuel indication | Petrol/LPG status and level indication where supported. |
| Diagnostics & logs | ECU diagnostics and CSV export; additional functions are experimental. |
| Languages | Polish, English, German, Italian, Russian and Turkish. |
| Privacy | Local Bluetooth connection; no INTERNET permission, account or telemetry service. |

Hardware communication and monitoring were demonstrated during development. The final signed APK matches the published digest; automated unit tests and Android Lint passed. Installation of this exact signed APK on a physical phone has not been separately documented. The photographs and screenshots document development, not testing of the exact final APK.

### Application in use

<p align="center">
  <img src="../media/kokpit-d07.jpg" alt="Dashboard with engine speed, pressure and temperature during LPG operation" width="30%">
  <img src="../media/wykresy-wtrysku-d07.jpg" alt="Time-series graphs of petrol and LPG injection times" width="30%">
  <img src="../media/parametry-d07.jpg" alt="Parameter list with coolant temperature, RPM and raw data" width="30%">
</p>

<p align="center"><em>Actual development screenshots supplied by the author — dashboard, graphs and parameters. ECU identifiers are masked. The exact APK build in these screenshots is not established.</em></p>

## Downloads and documentation

| Component | Version / availability |
|---|---|
| Android APK | [**v1.0.0 Final Edition**](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/download/v1.0.0/BRC_Android_32.apk) · [Installation notes](../android/) |
| Release information | [Version, checksum and signed APK](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0) |
| ESP32 firmware | [PlatformIO source v0.12.1](../firmware/) |
| Wiring | [Electrical reference](../hardware/WIRING.md) |
| Enclosure | [3MF model information](../hardware/3d/) — binary models not yet uploaded |
| Android source | [Historical v0.7.6 snapshot and build prerequisites](../android/source/) |
| Research | [Technical findings and limitations](../research/) |
| History | [Release history](../CHANGELOG.md) |

The ESP32 firmware and Android application are independently versioned. The public Android source is an **archival v0.7.6 snapshot, not the complete source of the final v1.0.0 APK**. Earlier APKs v0.7.6 and v0.7.3 remain in the [Android archive](../android/).

## Hardware

<p align="center"><img src="../media/communication.svg" alt="Android to ESP32 via Bluetooth Classic SPP; UART to L9637D K-Line transceiver and ECU" width="100%"></p>

The earlier two-transistor wired interface, built approximately ten years ago, used an LED in the collector circuit to visualize data activity. Conventional HC-05 serial bridges did not work with BRC during the author's attempts. Investigating the initialization sequence led to firmware-controlled UART BREAK generation on the ESP32. The OLED display continues the original idea of visualizing communication.


### Quick start

1. Use an original ESP32 with Bluetooth Classic SPP support, an L9637D K-Line transceiver and appropriate power protection.
2. Open the `firmware/` folder in VS Code with PlatformIO. Build and upload via USB with automotive power disconnected.
3. Verify connector numbering, polarity and converter output before attaching automotive power.
4. Pair `BRC_KLINE_2026` in Android Bluetooth settings, install the APK, grant Bluetooth permissions and select the paired adapter.
5. Begin with monitoring on a stationary vehicle or protected bench.

| Reference firmware parameter | Value |
|---|---|
| UART2 RX / TX | GPIO16 / GPIO17 |
| Serial format | 19200 bit/s, 8N1 |
| Initialization | Nominal 25 ms BREAK / 25 ms pause |
| SH1106 OLED I²C | GPIO21 SDA / GPIO22 SCL |

The author has demonstrated communication with BRC Sequent 32 using the original BRC Calibration Tool on Windows and the independent Android application. Other ECU models and all calibration functions have not been validated.

**[Complete illustrated build guide on Instructables](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)** · **[Watch the real vehicle demonstration](https://www.youtube.com/watch?v=55X_1NelyTw)**

## Safety and independence

- Set the converter output to 5 V before connecting the ESP32. Never apply 12 V directly to the ESP32.
- The MINI-360 is not a complete automotive-grade power supply. Appropriate fuse, reverse-polarity and transient protection are needed for permanent installations. The adapter is a portable prototype, not an automotive-certified device.
- Not a substitute for professional LPG service. Do not operate diagnostic software while driving.
- Provided as is, without warranty to the extent permitted by applicable law. Use at your own risk.
- Independent project, not affiliated with or endorsed by BRC. The name describes compatibility. No official BRC software, firmware images or license files are provided. The application, interface and documentation are original work by SQ2KRR, released under the MIT licence.

## Po polsku

BRC Android 32 jest niezależnym projektem hobbystycznym, który umożliwia podgląd parametrów instalacji LPG BRC Sequent 32 na telefonie przez interfejs ESP32 Bluetooth Classic / K-Line. Wersja 1.0.0 kończy projekt. Aplikacja działa lokalnie i nie wymaga konta.

**[Pobierz APK 1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/download/v1.0.0/BRC_Android_32.apk)** · [Instrukcja budowy](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)

Zalecane zastosowanie: podgląd parametrów. Regulacja, zapis nastaw i pozostałe czynne funkcje są eksperymentalne i nie zostały w pełni zweryfikowane. Nie obsługuj aplikacji podczas jazdy. Korzystasz na własną odpowiedzialność.

---

*Independent hobby project · final application release 1.0.0*

## Licencja / License

[MIT](../LICENSE).
