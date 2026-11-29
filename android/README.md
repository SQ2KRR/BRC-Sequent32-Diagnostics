# BRC Android 32 – v0.7.6

Independent mobile diagnostic application for the ESP32 BRC K-Line interface.

**[Download BRC Android 32 v0.7.6 (APK)](https://raw.githubusercontent.com/SQ2KRR/BRC-Sequent32-Diagnostics/main/android/BRC_Mini_0_7_6.apk)**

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
