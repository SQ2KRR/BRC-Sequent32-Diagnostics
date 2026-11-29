# BRC Android 32 – v0.7.3

Experimental mobile diagnostic application for the ESP32 BRC K-Line interface.

**[Download BRC Android 32 v0.7.3 (APK)](https://raw.githubusercontent.com/SQ2KRR/BRC-Sequent32-Diagnostics/main/android/BRC_Mini_0_7_3.apk)**

File: `BRC_Mini_0_7_3.apk` (971,717 bytes).

- Version: 0.7.3 (version code 14).
- Minimum Android: 8.0 (API 26).
- Target SDK: 34.
- Debug build, not a production-hardened release.
- Declared Bluetooth permissions; no INTERNET permission in the inspected manifest.

The author has demonstrated live monitoring in a real vehicle. Not all measurements, ECU models and calibration functions have been validated.

Download the APK from the link above, install it on a compatible Android phone and grant Bluetooth permissions. Select BRC_KLINE_2026 after connecting the interface to the vehicle.

The APK is an early development build. Redistribution rights for the diagnostic profile dataset should be verified separately. No signing keys or private research materials are distributed in this repository.

## Development snapshot v0.7.6

[Source, tests and build prerequisites](source/) · [Technical notes](../research/).

The newer snapshot includes the round fuel selector, revised measurement-group plans for D07/D08, and an independently maintained Bluetooth session. It was compiled and unit-tested in development; the LPG level indicator and camera/background behavior still need hardware confirmation. No new APK is distributed in this update. The existing download remains v0.7.3.
