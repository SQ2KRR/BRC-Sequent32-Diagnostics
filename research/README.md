# Technical research summary / Wyniki badań

Independent interoperability project for BRC Sequent 32 and an ESP32 Bluetooth Classic SPP to K-Line interface. Development baseline: Android 0.7.6, public firmware 0.12.1. The internal research index reached revision 65 (385 findings, including 148 mobile-app findings). This is a selected public summary, not the full private research archive.

The final Android release, v1.0.0, was published on 2 December 2026. This document is a historical research snapshot; unresolved issues are not an active development roadmap. Earlier observations do not constitute validation of every function in the final APK.

## Confirmed and unresolved

| Area | Evidence and status |
|---|---|
| K-Line | 19200 8N1, ESP32 Fast Init, 25 ms BREAK / 25 ms pause in reference firmware. Real ECU communication demonstrated. |
| ECU identification | DE817020 / S32AA102020D08 and DE817025 / S32AA107025D07 identified on real equipment. |
| Live measurements | D08 voltage/temperature readout and D07 RPM, pressures, temperatures and graphs observed. Not all scales independently validated. |
| Dynamic measurement groups | Independent implementation uses exact per-firmware definitions; acceptance varies by ECU. The catalog has 196 firmware entries, 139 with definitions and 111 unique profiles; not equivalent to verified support. |
| Fuel selector | User confirmed switching in 0.7.1. One round selector in 0.7.6; commands remain serialized, not retried automatically. ECU controls execution. |
| LPG level | Two ECU indicator masks (state and blink) rather than arbitrary voltage-to-percent conversion. D08 group split caused a known software defect; latest plans prioritize both fields. Real LED operation remains unconfirmed. |
| Background session | Android foreground connected-device service, partial wake lock during session and bounded reconnect for reads only. Earlier build lost connection when camera opened. 0.7.6 behavior not yet hardware-confirmed. |
| Privacy | Inspected 0.7.6 APK declares Bluetooth, foreground service and wake lock permissions; no INTERNET permission. |
| Calibration / DTC / OBD | Research topics, not a claim of implemented or hardware-validated write functions. Catalog label “Standard OBD” is not proof of OBD equipment. |

## Original mobile software studied

- Mobile Diagnostic Tool 1.0.35.11
- Diagnostic Tool Net 1.3.0

Comparative static analysis identified session handling, dynamic measurement groups, conversion models, fuel request versus actual fuel status, indicator masks, and diagnostic response handling. Manufacturer software, extracted libraries, full database, raw vehicle identification traces and private research notes are deliberately not distributed here.

## Historical research topics and remaining limitations

1. Preserve working D07/D08 communication and verify latest build on both ECUs.
2. Capture anonymized TX/RX and compare indicator mask readings with the physical selector at each level, including reserve. Distinguish missing/stale data from empty tank.
3. Verify camera switching, screen off, explicit task close and reconnection. Inspect Android lifecycle and transport logs before further changes.
4. Verify real fuel-state transitions and prevent duplicate or stale commands. Keep ordinary UI compact; technical details belong in diagnostic reports.
5. Keep all operation offline. Document static analysis, simulation and physical test results separately. Do not invent scales or add unverified calibration writes.
6. Use authorized local profile inputs; never publish credentials, proprietary application files or private recordings. MIT covers only the author's original software and documentation; rights to redistribute the full dataset have not been established. See [licence scope](../LICENSE_SCOPE.md).

For another AI: begin with this document, the [source snapshot](../android/source/) and [hardware documentation](../hardware/). Read the code and test classes before modifying it. Preserve existing behavior and report actual test results. The complete research archive is not part of this public repository.
