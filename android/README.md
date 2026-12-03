# BRC Android 32 — v1.0.0 Final Edition

Independent mobile diagnostic application for the ESP32 BRC Sequent 32 Bluetooth Classic / K-Line interface.

**[Download BRC Android 32 v1.0.0 (APK)](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/latest/download/BRC_Android_32.apk)**

[Latest release and checksum](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/latest)

- File: `BRC_Android_32.apk` (1,021,507 bytes).
- Version: 1.0.0 (version code 33).
- Minimum Android: 8.0 (API 26); target SDK 34.
- Signed with the project's own RSA 3072-bit release certificate.
- No INTERNET permission, account or telemetry service.
- Live monitoring, configurable dashboard, graphs, CSV export and ECU diagnostics; Polish, English, German, Italian, Russian and Turkish interface.
- Automated unit tests and Android Lint passed. This does not establish hardware validation of every function. The published digest matches the production-signed file; installation of this exact signed APK on a physical phone has not been separately documented.
- Graphical interface, icons and visual elements independently designed for this project.

SHA-256: `e1fc569d6cc22787302376bc3846d3adfc7205208930cf40a57da637ad043b2f`

## Installation

Pair the compatible ESP32 adapter in Android Bluetooth settings, install the APK, grant the required Bluetooth permissions and select the paired adapter. If an earlier build uses a different signing certificate with the same application ID, back up your data and uninstall it before installing this version. Uninstalling may remove local settings and recordings.

## Final project status and limitations

The original goal of monitoring the LPG installation on a smartphone without a laptop has been achieved. This is the final hobby release; no further development or support is currently planned.

**Use for monitoring only unless the relevant functions have been independently validated by a qualified LPG specialist in controlled conditions.** Adjustment, calibration, map editing and other ECU-changing functions are experimental. Writing settings and their persistence have not been verified on hardware. Not all ECU hardware/firmware combinations and functions have been tested. Do not operate while driving. Provided as is, without warranty to the extent permitted by applicable law; use at your own risk. Not a substitute for professional LPG service.

## Historical development builds

The following files are retained for historical reference and are not the current release.

### v0.7.6

Independent mobile diagnostic application for the ESP32 BRC K-Line interface.

[Archived v0.7.6 APK](https://raw.githubusercontent.com/SQ2KRR/BRC-Sequent32-Diagnostics/main/android/BRC_Mini_0_7_6.apk)

File: `BRC_Mini_0_7_6.apk` (981,605 bytes).

- Version: 0.7.6 (version code 17).
- Minimum Android: 8.0 (API 26).
- Target SDK: 34.
- Debug-signed development build.
- No INTERNET permission; Bluetooth, foreground-service and wake-lock permissions.
- Round fuel selector, revised LPG indicator acquisition and background Bluetooth session with bounded reconnect.
- Compilation, unit tests and signature checks passed. The new LPG indicator and camera/background changes still require hardware confirmation.

SHA-256: `2b1bce87a724e5fc0e1c3841d6c2c2f2f9092b292b896d7f49843ef4de392bbc`

Download the APK, install it on a compatible Android phone and grant Bluetooth permissions. Select the paired BRC_KLINE_2026 adapter (or your existing compatible adapter). This version uses a separate application identifier and may install alongside older versions.

The author has demonstrated live monitoring and fuel-request switching on real equipment with earlier builds. Not all ECU models and measurements are validated. Do not operate diagnostic software while driving.

[Previous version 0.7.3 (APK)](https://raw.githubusercontent.com/SQ2KRR/BRC-Sequent32-Diagnostics/main/android/BRC_Mini_0_7_3.apk)

[Source, tests and build prerequisites](source/) · [Technical notes](../research/).

Independent project, not affiliated with BRC. Redistribution rights for the embedded diagnostic profile dataset have not been independently verified. No original manufacturer APKs, signing keys or private research archives are distributed here.
