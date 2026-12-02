# BRC Sequent 32 – DIY Bluetooth Diagnostics

Independent, non-commercial LPG diagnostic project using an ESP32, L9637D K-Line transceiver, OLED display and a custom 3D-printed enclosure.

**[Complete step-by-step build guide on Instructables](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)**

[Watch the real vehicle demonstration on YouTube](https://www.youtube.com/watch?v=55X_1NelyTw).

## Downloads and documentation

**[Download BRC Android 32 v1.0.0 — Final Edition (APK)](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/latest/download/BRC_Android_32.apk)**

[Latest release, installation notes and SHA-256 checksum](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/latest)

| Component | Version / availability |
|---|---|
| ESP32 firmware | [PlatformIO source v0.12.1](firmware/) |
| Android application | [Download final APK v1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/latest/download/BRC_Android_32.apk) · [Installation and release notes](android/) |
| Android development source | [v0.7.6 source snapshot and build prerequisites](android/source/) |
| Research summary | [Technical notes and handover](research/) |
| 3D-printable enclosure | [3MF model information](hardware/3d/) |
| Hardware | [Wiring reference](hardware/WIRING.md) |
| Changes | [Release history](CHANGELOG.md) |

Version 1.0.0 is the final release of this independent hobby project. The original goal — monitoring the LPG system on a smartphone without carrying a laptop — has been achieved. No further development or support is currently planned. Earlier development APKs v0.7.6 and v0.7.3 remain in the [Android archive](android/). See the enclosure folder for the current status of the 3MF models.

**Important:** ECU adjustment, calibration, map editing and other ECU-changing functions are experimental. Writing settings and their persistence have not been verified on hardware. Use the app for monitoring only unless the relevant functions have been independently validated by a qualified LPG specialist in controlled conditions. Not all functions and ECU variants have been tested. Do not operate the app while driving. Use at your own risk; provided as is, without warranty to the extent permitted by applicable law.

## From HC-05 to ESP32

The author's earlier two-transistor wired interface, built approximately ten years ago, used an LED in the collector circuit to visualize data activity. Attempts to use conventional HC-05 Bluetooth serial bridges with BRC were unsuccessful. Investigating the initialization sequence led to firmware-controlled UART BREAK generation on the ESP32. The new OLED display continues the original idea of visualizing communication.

## Quick start

Use an original ESP32 with Bluetooth Classic SPP support. Open the `firmware/` folder in VS Code with PlatformIO, build and upload via USB with automotive power disconnected. The Bluetooth name is `BRC_KLINE_2026`. UART2 uses GPIO16 (RX), GPIO17 (TX), 19200 bit/s, 8N1. The reference firmware uses a nominal 25 ms BREAK and 25 ms pause. The SH1106 OLED uses GPIO21 (SDA) and GPIO22 (SCL).

The author has demonstrated communication with BRC Sequent 32 using the original BRC Calibration Tool on Windows and an independent Android application. Other ECU models and all calibration functions have not been validated. The original BRC software is not distributed here.

## Hardware and limitations

Verify connector numbering and polarity. Set the converter output to 5 V before connecting the ESP32. Never apply 12 V directly to the ESP32. The MINI-360 is not a complete automotive-grade power supply; appropriate fuse, reverse-polarity and transient protection are needed for permanent installations. This is a portable prototype, not an automotive-certified device. Use initial tests for monitoring, not calibration changes, and do not operate diagnostic software while driving.

This is an independent project, not affiliated with or endorsed by BRC. No official BRC software, firmware images, or license files are provided. No open-source license has been selected yet.
