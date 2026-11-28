# Wiring reference

Verify against the actual hardware before applying power.

- J1: AMP Superseal 1.5, three-pin female. Pin 1 K-Line, pin 2 GND, pin 3 nominal +12 V (author-confirmed).
- U1: ESP32-WROOM-32 development board.
- U2: L9637D SOIC-8 on adapter board.
- U3: DSN-MINI-360 adjustable DC-DC module, set to 5 V.
- R1: 1 kΩ pull-up resistor, 0.5 W recommended.
- OLED: SH1106 128 × 64, I2C, 1.3 inch.

| Net | Connected terminals |
|---|---|
| +12 V | J1.3, U3.IN+, U2.7 (VS), R1.1 |
| GND | J1.2, U3.IN−, U3.OUT−, U1.GND, U2.5, OLED.GND |
| +5 V | U3.OUT+, U1.5V/VIN |
| +3.3 V | U1.3V3, U2.3 (VCC), OLED.VCC |
| K-Line | J1.1, U2.6, R1.2 |
| UART TX | U1.GPIO17, U2.4 (TX) |
| UART RX | U1.GPIO16, U2.1 (RX) |
| I2C SDA | U1.GPIO21, OLED.SDA |
| I2C SCL | U1.GPIO22, OLED.SCL |

U2 pins 2 (LO) and 8 (LI) are unused. Verify that the particular OLED module accepts 3.3 V. Avoid simultaneous USB and external power unless the board supports it. A MINI-360 requires appropriate protection against automotive supply transients and reverse polarity.

[L9637 manufacturer datasheet](https://www.st.com/resource/en/datasheet/l9637.pdf).
