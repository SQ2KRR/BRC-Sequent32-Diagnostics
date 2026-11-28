# ESP32 firmware v0.12.1 – OLED SH1106

## Installation

1. Install Visual Studio Code and PlatformIO IDE.
2. Download the repository using Code → Download ZIP, or clone it.
3. Open the `firmware` directory as a project in VS Code.
4. Connect the ESP32 via USB with the vehicle power disconnected.
5. Build and upload. Select the correct serial port if necessary.
6. Restart the interface and pair with `BRC_KLINE_2026`.

## Configuration

- Board: esp32dev (original ESP32, Bluetooth Classic SPP).
- Espressif32 platform: 6.12.0; Arduino framework.
- U8g2: 2.36.18; SH1106 128 × 64 I2C display.
- GPIO21 SDA, GPIO22 SCL.
- UART2: GPIO16 RX, GPIO17 TX, 19200 bit/s, 8N1.
- BREAK: nominal 25 ms low and 25 ms pause.
- USB serial monitor: 115200 bit/s.

The source `src/main.cpp` is byte-for-byte identical to the author's supplied v0.12.1 source (SHA-256: `587a693267f2dd49ae94357f9dfb0e0c9007968b5ff3aefb5f9142a0a7b98dcd`). The fixed COM4 port settings were removed from the PlatformIO configuration for portability. No new compilation or hardware test was performed during publication preparation. ESP32-C3 and ESP32-S3 do not support Bluetooth Classic SPP.
