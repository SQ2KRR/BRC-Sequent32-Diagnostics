# BRC Sequent 32 – DIY Bluetooth Diagnostics

Independent, non-commercial LPG diagnostic project using an ESP32, L9637D K-Line transceiver, OLED display and a custom 3D-printed enclosure.

**[Complete step-by-step build guide on Instructables](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)**

[Watch the real vehicle demonstration on YouTube](https://www.youtube.com/watch?v=55X_1NelyTw).

## Downloads and documentation

**[Download BRC Android 32 v0.7.6 — APK](https://raw.githubusercontent.com/SQ2KRR/BRC-Sequent32-Diagnostics/main/android/BRC_Mini_0_7_6.apk)**

| Component | Version / availability |
|---|---|
| ESP32 firmware | [PlatformIO source v0.12.1](firmware/) |
| Android application | [Download APK v0.7.6](https://raw.githubusercontent.com/SQ2KRR/BRC-Sequent32-Diagnostics/main/android/BRC_Mini_0_7_6.apk) · [Installation and release notes](android/) |
| Android development source | [v0.7.6 source snapshot and build prerequisites](android/source/) |
| Research summary | [Technical notes and handover](research/) |
| 3D-printable enclosure | [3MF model information](hardware/3d/) |
| Hardware | [Wiring reference](hardware/WIRING.md) |
| Changes | [Release history](CHANGELOG.md) |

The latest downloadable Android APK is v0.7.6. The previous v0.7.3 APK remains available in the [Android archive](android/). The LPG level indicator and background communication changes still need hardware confirmation. See the enclosure folder for the current status of the 3MF models.

## From HC-05 to ESP32

The author's earlier two-transistor wired interface, built approximately ten years ago, used an LED in the collector circuit to visualize data activity. Attempts to use conventional HC-05 Bluetooth serial bridges with BRC were unsuccessful. Investigating the initialization sequence led to firmware-controlled UART BREAK generation on the ESP32. The new OLED display continues the original idea of visualizing communication.

## Quick start

Use an original ESP32 with Bluetooth Classic SPP support. Open the `firmware/` folder in VS Code with PlatformIO, build and upload via USB with automotive power disconnected. The Bluetooth name is `BRC_KLINE_2026`. UART2 uses GPIO16 (RX), GPIO17 (TX), 19200 bit/s, 8N1. The reference firmware uses a nominal 25 ms BREAK and 25 ms pause. The SH1106 OLED uses GPIO21 (SDA) and GPIO22 (SCL).

The author has demonstrated communication with BRC Sequent 32 using the original BRC Calibration Tool on Windows and an independent Android application. Other ECU models and all calibration functions have not been validated. The original BRC software is not distributed here.

## Hardware and limitations

Verify connector numbering and polarity. Set the converter output to 5 V before connecting the ESP32. Never apply 12 V directly to the ESP32. The MINI-360 is not a complete automotive-grade power supply; appropriate fuse, reverse-polarity and transient protection are needed for permanent installations. This is a portable prototype, not an automotive-certified device. Use initial tests for monitoring, not calibration changes, and do not operate diagnostic software while driving.

This is an independent project, not affiliated with or endorsed by BRC. No official BRC software, firmware images, or license files are provided. No open-source license has been selected yet.
