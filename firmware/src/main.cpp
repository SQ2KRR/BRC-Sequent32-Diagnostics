
#include <Arduino.h>
#include <BluetoothSerial.h>
#include <HardwareSerial.h>
#include <Wire.h>
#include <U8g2lib.h>
#include <esp_spp_api.h>
#include <freertos/FreeRTOS.h>
#include <freertos/semphr.h>
#include <freertos/stream_buffer.h>
#include <freertos/task.h>
#include <atomic>
#include <cstring>

namespace Konfiguracja {
    constexpr char nazwa_bluetooth[] = "BRC_KLINE_2026";

    constexpr bool diagnostyka_usb = true;
    constexpr bool raporty_okresowe_usb = false;
    constexpr bool wyswietlacz_oled = true;

    constexpr uint32_t czas_symbolu_bt_ms = 3000;
    constexpr uint32_t czas_potwierdzenia_ms = 2000;
    constexpr uint32_t odswiezanie_obrazu_ms = 200;
    constexpr uint32_t czas_rozlaczenia_ms = 3000;

    constexpr int styk_sda = 21;
    constexpr int styk_scl = 22;
}

#if !defined(CONFIG_IDF_TARGET_ESP32)
#error "Wymagany klasyczny ESP32 z Bluetooth Classic SPP."
#endif

namespace ParametryTransmisji {
    constexpr int wyprowadzenie_odbioru = 16;
    constexpr int wyprowadzenie_nadawania = 17;

    constexpr uint8_t adres_oled_pierwszy = 0x3C;
    constexpr uint8_t adres_oled_drugi = 0x3D;
    constexpr uint32_t czas_oczekiwania_i2c_ms = 20;
    constexpr uint32_t predkosc_ecu = 19200;
    constexpr uint32_t predkosc_usb = 115200;
    constexpr uint32_t break_ms = 25;
    constexpr uint32_t cisza_po_break_ms = 25;
    constexpr uint32_t czas_rozpoznawania_poczatku_ms = 20;
    constexpr uint32_t okno_odpowiedzi_ms = 2500;
    constexpr uint32_t raport_polaczony_ms = 3000;
    constexpr uint32_t raport_rozlaczony_ms = 6000;
    constexpr uint32_t stos_zadania = 4096;

    constexpr size_t bufor_rx_uart = 4096;
    constexpr size_t bufor_tx_uart = 2048;
    constexpr size_t bufor_bt = 8192;
    constexpr size_t porcja = 96;
    constexpr size_t historia = 32;
    constexpr size_t limit_polecenia = 32;

    constexpr uint8_t ramka_nawiazania_lacznosci[5] = {
        0x81, 0x91, 0xF1, 0x81, 0x84
    };
}

static BluetoothSerial polaczenie_bluetooth;
static HardwareSerial lacze_sterownika(2);

static U8G2_SH1106_128X64_NONAME_F_HW_I2C wyswietlacz(
    U8G2_R0,
    U8X8_PIN_NONE,
    Konfiguracja::styk_scl,
    Konfiguracja::styk_sda
);

static std::atomic<uint8_t> adres_wyswietlacza{0};
static std::atomic<uint32_t> licznik_bledow_i2c{0};

static SemaphoreHandle_t ochrona_lacza = nullptr;
static StreamBufferHandle_t strumien_bluetooth = nullptr;
static StaticStreamBuffer_t opis_strumienia;
static uint8_t pamiec_strumienia[ParametryTransmisji::bufor_bt + 1];

struct StatystykiTransmisji {
    std::atomic<uint32_t> nadane_uart{0};
    std::atomic<uint32_t> odebrane_uart{0};
    std::atomic<uint32_t> nadane_bt{0};
    std::atomic<uint32_t> potwierdzone_spp{0};
    std::atomic<uint32_t> utracone_bt{0};
    std::atomic<uint32_t> utracone_uart{0};
    std::atomic<uint32_t> odrzucone_szumy{0};
    std::atomic<uint32_t> odrzucone_sesja{0};
    std::atomic<uint32_t> bledy_spp{0};
    std::atomic<uint32_t> bledy_ramek{0};
    std::atomic<uint32_t> bledy_parzystosci{0};
    std::atomic<uint32_t> bledy_break_rx{0};
    std::atomic<uint32_t> przepelnienia_uart{0};
    std::atomic<uint32_t> wykonane_break{0};
    std::atomic<uint32_t> czas_break_us{0};
    std::atomic<uint32_t> wyslane_zadania_inicjalizacji{0};
    std::atomic<uint32_t> odebrane_echa_inicjalizacji{0};
    std::atomic<uint32_t> potwierdzenia_c1{0};
};

static StatystykiTransmisji statystyki;
static std::atomic<uint32_t> numer_polaczenia{0};
static std::atomic<uint32_t> czas_ostatniej_inicjalizacji_ms{0};
static std::atomic<bool> rozpoczeto_inicjalizacje{false};
static std::atomic<bool> inicjalizacja_potwierdzona{false};

struct HistoriaBajtow {
    uint8_t bajty[ParametryTransmisji::historia] = {};
    size_t nastepny = 0;
    size_t liczba = 0;
};

static HistoriaBajtow historia_nadawania;
static HistoriaBajtow historia_odbioru;
static portMUX_TYPE ochrona_historii = portMUX_INITIALIZER_UNLOCKED;

void zapisz_probke_transmisji(
    HistoriaBajtow& historia,
    const uint8_t* dane,
    size_t ile
) {
    portENTER_CRITICAL(&ochrona_historii);

    for (size_t i = 0; i < ile; ++i) {
        historia.bajty[historia.nastepny] = dane[i];
        historia.nastepny =
            (historia.nastepny + 1) % ParametryTransmisji::historia;

        if (historia.liczba < ParametryTransmisji::historia) {
            ++historia.liczba;
        }
    }

    portEXIT_CRITICAL(&ochrona_historii);
}

void wypisz_ostatnie_bajty(
    const char* nazwa,
    const HistoriaBajtow& historia
) {
    HistoriaBajtow kopia;

    portENTER_CRITICAL(&ochrona_historii);
    kopia = historia;
    portEXIT_CRITICAL(&ochrona_historii);

    Serial.print(nazwa);

    if (kopia.liczba == 0) {
        Serial.println(" brak");
        return;
    }

    const size_t start =
        (kopia.nastepny +
         ParametryTransmisji::historia -
         kopia.liczba) % ParametryTransmisji::historia;

    for (size_t i = 0; i < kopia.liczba; ++i) {
        Serial.printf(
            " %02X",
            kopia.bajty[(start + i) % ParametryTransmisji::historia]
        );
    }

    Serial.println();
}

void obsluz_zdarzenie_bluetooth(
    esp_spp_cb_event_t zdarzenie,
    esp_spp_cb_param_t* dane
) {
    switch (zdarzenie) {
        case ESP_SPP_SRV_OPEN_EVT:
        case ESP_SPP_CLOSE_EVT:
            ++numer_polaczenia;
            break;

        case ESP_SPP_WRITE_EVT:
            if (dane != nullptr &&
                dane->write.status == ESP_SPP_SUCCESS) {
                statystyki.potwierdzone_spp.fetch_add(
                    dane->write.len
                );
            } else {
                ++statystyki.bledy_spp;
            }
            break;

        default:
            break;
    }
}

void przyjmij_bajty_bluetooth(
    const uint8_t* dane,
    size_t ile
) {
    if (strumien_bluetooth == nullptr ||
        dane == nullptr ||
        ile == 0) {
        return;
    }

    const size_t przyjeto = xStreamBufferSend(
        strumien_bluetooth, dane, ile, 0
    );

    if (przyjeto < ile) {
        statystyki.utracone_bt.fetch_add(ile - przyjeto);
    }
}

void zarejestruj_blad_uart(hardwareSerial_error_t blad) {
    switch (blad) {
        case UART_PARITY_ERROR:
            ++statystyki.bledy_parzystosci;
            break;
        case UART_FRAME_ERROR:
            ++statystyki.bledy_ramek;
            break;
        case UART_BREAK_ERROR:
            ++statystyki.bledy_break_rx;
            break;
        case UART_FIFO_OVF_ERROR:
        case UART_BUFFER_FULL_ERROR:
            ++statystyki.przepelnienia_uart;
            break;
        default:
            break;
    }
}

bool otworz_lacze_sterownika() {
    lacze_sterownika.setRxBufferSize(
        ParametryTransmisji::bufor_rx_uart
    );
    lacze_sterownika.setTxBufferSize(
        ParametryTransmisji::bufor_tx_uart
    );

    lacze_sterownika.begin(
        ParametryTransmisji::predkosc_ecu,
        SERIAL_8N1,
        ParametryTransmisji::wyprowadzenie_odbioru,
        ParametryTransmisji::wyprowadzenie_nadawania
    );

    if (!lacze_sterownika) {
        return false;
    }

    lacze_sterownika.setRxFIFOFull(1);
    lacze_sterownika.setRxTimeout(1);
    lacze_sterownika.onReceiveError(zarejestruj_blad_uart);
    return true;
}

bool nadaj_sygnal_break() {
    if (xSemaphoreTake(
            ochrona_lacza,
            pdMS_TO_TICKS(200)
        ) != pdTRUE) {
        return false;
    }

    lacze_sterownika.flush();
    lacze_sterownika.end();

    pinMode(
        ParametryTransmisji::wyprowadzenie_nadawania,
        OUTPUT
    );

    digitalWrite(
        ParametryTransmisji::wyprowadzenie_nadawania,
        HIGH
    );
    delayMicroseconds(100);

    const uint32_t poczatek = micros();

    digitalWrite(
        ParametryTransmisji::wyprowadzenie_nadawania,
        LOW
    );
    delay(ParametryTransmisji::break_ms);

    digitalWrite(
        ParametryTransmisji::wyprowadzenie_nadawania,
        HIGH
    );

    const uint32_t dlugosc = micros() - poczatek;
    const bool gotowy = otworz_lacze_sterownika();

    if (gotowy) {
        delay(ParametryTransmisji::cisza_po_break_ms);
        statystyki.czas_break_us.store(dlugosc);
        ++statystyki.wykonane_break;
    }

    xSemaphoreGive(ochrona_lacza);
    return gotowy;
}

bool przekaz_do_sterownika(
    const uint8_t* dane,
    size_t ile
) {
    if (ile == 0) {
        return true;
    }

    if (xSemaphoreTake(
            ochrona_lacza,
            pdMS_TO_TICKS(200)
        ) != pdTRUE) {
        statystyki.utracone_uart.fetch_add(ile);
        return false;
    }

    const size_t wyslano = lacze_sterownika.write(dane, ile);
    xSemaphoreGive(ochrona_lacza);

    statystyki.nadane_uart.fetch_add(wyslano);
    zapisz_probke_transmisji(
        historia_nadawania, dane, wyslano
    );

    if (wyslano < ile) {
        statystyki.utracone_uart.fetch_add(ile - wyslano);
    }

    return wyslano == ile;
}

size_t odbierz_od_sterownika(
    uint8_t* dane,
    size_t maks
) {
    if (xSemaphoreTake(ochrona_lacza, 0) != pdTRUE) {
        return 0;
    }

    const int dostepne = lacze_sterownika.available();
    const size_t ile = dostepne > 0
        ? lacze_sterownika.read(
            dane,
            min(maks, static_cast<size_t>(dostepne))
          )
        : 0;

    xSemaphoreGive(ochrona_lacza);
    return ile;
}

void przekaz_do_komputera(
    const uint8_t* dane,
    size_t ile
) {
    size_t pozycja = 0;
    const uint32_t poczatek = millis();

    while (pozycja < ile &&
           polaczenie_bluetooth.hasClient()) {
        const size_t n = polaczenie_bluetooth.write(
            dane + pozycja,
            ile - pozycja
        );

        if (n > 0) {
            pozycja += n;
            statystyki.nadane_bt.fetch_add(n);
        } else {
            ++statystyki.bledy_spp;

            if (millis() - poczatek > 100) {
                break;
            }
            vTaskDelay(1);
        }
    }

    if (pozycja < ile) {
        statystyki.odrzucone_sesja.fetch_add(
            ile - pozycja
        );
    }
}

void usun_pozostalosci_polaczenia() {
    uint8_t porcja[ParametryTransmisji::porcja];

    for (int i = 0; i < 4; ++i) {
        const size_t n = xStreamBufferReceive(
            strumien_bluetooth,
            porcja,
            sizeof(porcja),
            0
        );

        statystyki.odrzucone_sesja.fetch_add(n);

        if (n == 0) {
            break;
        }
    }
}

struct StanRozpoznawania {
    uint8_t ostatnie[7] = {};
    size_t liczba = 0;
    uint32_t sesja = 0;
    uint32_t ostatnie_echo_dla_startu = 0;
};

void przesun_okno_rozpoznawania(
    StanRozpoznawania& stan,
    uint8_t bajt
) {
    if (stan.liczba < sizeof(stan.ostatnie)) {
        stan.ostatnie[stan.liczba++] = bajt;
    } else {
        memmove(
            stan.ostatnie,
            stan.ostatnie + 1,
            sizeof(stan.ostatnie) - 1
        );
        stan.ostatnie[sizeof(stan.ostatnie) - 1] = bajt;
    }
}

void rozpoznaj_bajt_inicjalizacji(
    StanRozpoznawania& stan,
    uint8_t bajt
) {
    przesun_okno_rozpoznawania(stan, bajt);

    ++statystyki.odrzucone_szumy;
    const uint32_t start =
        czas_ostatniej_inicjalizacji_ms.load();

    if (start == 0 ||
        millis() - start >
            ParametryTransmisji::okno_odpowiedzi_ms) {
        return;
    }

    if (stan.liczba >= 5 &&
        memcmp(
            stan.ostatnie + stan.liczba - 5,
            ParametryTransmisji::ramka_nawiazania_lacznosci,
            5
        ) == 0) {

        const uint32_t liczba_startow =
            statystyki.wyslane_zadania_inicjalizacji.load();

        if (stan.ostatnie_echo_dla_startu != liczba_startow) {
            przekaz_do_komputera(
                ParametryTransmisji::ramka_nawiazania_lacznosci,
                5
            );
            statystyki.odrzucone_szumy.fetch_sub(5);
            ++statystyki.odebrane_echa_inicjalizacji;
            stan.ostatnie_echo_dla_startu = liczba_startow;
        }
        return;
    }

    if (stan.liczba == 7 &&
        stan.ostatnie[0] == 0x83 &&
        stan.ostatnie[1] == 0xF1 &&
        stan.ostatnie[2] == 0x91 &&
        stan.ostatnie[3] == 0xC1) {

        uint8_t suma = 0;
        for (size_t i = 0; i < 6; ++i) {
            suma = static_cast<uint8_t>(
                suma + stan.ostatnie[i]
            );
        }

        if (suma == stan.ostatnie[6]) {
            ++statystyki.potwierdzenia_c1;
            inicjalizacja_potwierdzona.store(true);
            przekaz_do_komputera(stan.ostatnie, 7);
            statystyki.odrzucone_szumy.fetch_sub(7);
        }
    }
}

void zadanie_sterownik_do_komputera(void*) {
    uint8_t dane[ParametryTransmisji::porcja];
    StanRozpoznawania stan;

    for (;;) {
        const bool klient = polaczenie_bluetooth.hasClient();
        const uint32_t teraz_sesja = numer_polaczenia.load();

        if (!klient || stan.sesja != teraz_sesja) {
            stan.sesja = teraz_sesja;
            stan.liczba = 0;
            stan.ostatnie_echo_dla_startu = 0;

            if (!klient) {
                for (int i = 0; i < 4; ++i) {
                    if (odbierz_od_sterownika(
                            dane,
                            sizeof(dane)
                        ) == 0) {
                        break;
                    }
                }
            }

            vTaskDelay(1);
            continue;
        }

        const size_t ile = odbierz_od_sterownika(
            dane,
            sizeof(dane)
        );

        if (ile == 0) {
            vTaskDelay(1);
            continue;
        }

        statystyki.odebrane_uart.fetch_add(ile);
        zapisz_probke_transmisji(
            historia_odbioru, dane, ile
        );

        if (inicjalizacja_potwierdzona.load()) {
            przekaz_do_komputera(dane, ile);
        } else {
            for (size_t i = 0; i < ile; ++i) {
                if (inicjalizacja_potwierdzona.load()) {
                    przekaz_do_komputera(
                        dane + i,
                        ile - i
                    );
                    break;
                }
                rozpoznaj_bajt_inicjalizacji(stan, dane[i]);
            }
        }
    }
}

void zadanie_komputer_do_sterownika(void*) {
    uint8_t poczatek_ramki[
        sizeof(ParametryTransmisji::ramka_nawiazania_lacznosci)
    ] = {};

    size_t dlugosc = 0;
    uint32_t czas_pierwszego = 0;
    uint32_t sesja = numer_polaczenia.load();
    bool klient_poprzednio = false;

    for (;;) {
        const bool klient = polaczenie_bluetooth.hasClient();
        const uint32_t teraz_sesja = numer_polaczenia.load();

        if (!klient ||
            teraz_sesja != sesja ||
            !klient_poprzednio) {

            sesja = teraz_sesja;

            if (dlugosc) {
                statystyki.odrzucone_sesja.fetch_add(
                    dlugosc
                );
            }
            dlugosc = 0;

            if (!klient) {
                usun_pozostalosci_polaczenia();
            } else {
                rozpoczeto_inicjalizacje.store(false);
                inicjalizacja_potwierdzona.store(false);
                czas_ostatniej_inicjalizacji_ms.store(0);
            }

            klient_poprzednio = klient;
            vTaskDelay(1);
            continue;
        }

        klient_poprzednio = true;
        uint8_t bajt = 0;

        if (xStreamBufferReceive(
                strumien_bluetooth,
                &bajt,
                1,
                0
            ) == 0) {

            if (dlugosc &&
                millis() - czas_pierwszego >=
                    ParametryTransmisji::czas_rozpoznawania_poczatku_ms) {
                przekaz_do_sterownika(
                    poczatek_ramki, dlugosc
                );
                dlugosc = 0;
            }

            vTaskDelay(1);
            continue;
        }

        if (inicjalizacja_potwierdzona.load()) {
            if (dlugosc) {
                przekaz_do_sterownika(
                    poczatek_ramki, dlugosc
                );
                dlugosc = 0;
            }

            uint8_t porcja[ParametryTransmisji::porcja];
            porcja[0] = bajt;

            const size_t dodatkowe = xStreamBufferReceive(
                strumien_bluetooth,
                porcja + 1,
                sizeof(porcja) - 1,
                0
            );

            przekaz_do_sterownika(
                porcja,
                dodatkowe + 1
            );
            continue;
        }

        if (dlugosc == 0) {
            if (bajt !=
                ParametryTransmisji::ramka_nawiazania_lacznosci[0]) {
                przekaz_do_sterownika(&bajt, 1);
                continue;
            }
            czas_pierwszego = millis();
        }

        poczatek_ramki[dlugosc++] = bajt;

        if (memcmp(
                poczatek_ramki,
                ParametryTransmisji::ramka_nawiazania_lacznosci,
                dlugosc
            ) != 0) {
            przekaz_do_sterownika(
                poczatek_ramki, dlugosc
            );
            dlugosc = 0;
            continue;
        }

        if (dlugosc <
            sizeof(ParametryTransmisji::ramka_nawiazania_lacznosci)) {
            continue;
        }

        dlugosc = 0;

        if (!rozpoczeto_inicjalizacje.load()) {
            if (!nadaj_sygnal_break()) {
                statystyki.utracone_uart.fetch_add(
                    sizeof(ParametryTransmisji::ramka_nawiazania_lacznosci)
                );
                continue;
            }
            rozpoczeto_inicjalizacje.store(true);
        }

        czas_ostatniej_inicjalizacji_ms.store(millis());
        ++statystyki.wyslane_zadania_inicjalizacji;

        przekaz_do_sterownika(
            ParametryTransmisji::ramka_nawiazania_lacznosci,
            sizeof(ParametryTransmisji::ramka_nawiazania_lacznosci)
        );
    }
}

namespace Wzornictwo {
    constexpr size_t liczba_slupkow = 16;
    constexpr uint8_t najwyzszy_slupek = 34;
    constexpr uint32_t okres_probkowania_ms = 200;
    constexpr uint32_t okres_deszczu_ms = 140;
    constexpr uint32_t minimalny_czas_laczenia_ms = 650;
}

enum class ScenaEkranu : uint8_t {
    ZnakBrc,
    ZnakBluetooth,
    Oczekiwanie,
    Laczenie,
    Potwierdzenie,
    Praca,
    Rozlaczenie
};

struct StanEkranu {
    ScenaEkranu scena = ScenaEkranu::ZnakBrc;
    uint32_t od_kiedy_ms = 0;
    uint32_t numer_polaczenia = 0;
    bool poprzednio_bluetooth = false;

    uint32_t ostatnia_probka_ms = 0;
    uint32_t poprzednie_nadane = 0;
    uint32_t poprzednie_odebrane = 0;
    uint8_t wysokosci[Wzornictwo::liczba_slupkow] = {};
    uint8_t szczyty[Wzornictwo::liczba_slupkow] = {};

    uint32_t ziarno_znakow = 1;
    uint8_t poczatki_kolumn[Wzornictwo::liczba_slupkow] = {};
    uint8_t predkosci_kolumn[Wzornictwo::liczba_slupkow] = {};

    uint8_t kolejne_bledy_i2c = 0;
    uint32_t ostatnia_klatka_ms = 0;
    bool klatka_narysowana = false;
};

uint32_t nastepna_liczba(StanEkranu& stan) {
    uint32_t liczba = stan.ziarno_znakow;
    liczba ^= liczba << 13;
    liczba ^= liczba >> 17;
    liczba ^= liczba << 5;
    stan.ziarno_znakow = liczba;
    return liczba;
}

void przygotuj_deszcz_znakow(
    StanEkranu& stan,
    uint32_t teraz_ms
) {
    stan.ziarno_znakow = teraz_ms ^ 0x51A7C09Du;
    if (stan.ziarno_znakow == 0) {
        stan.ziarno_znakow = 1;
    }

    for (size_t i = 0; i < Wzornictwo::liczba_slupkow; ++i) {
        stan.poczatki_kolumn[i] =
            nastepna_liczba(stan) % 12;
        stan.predkosci_kolumn[i] =
            1 + (nastepna_liczba(stan) % 3);
    }
}

void rozpocznij_scene(
    StanEkranu& stan,
    ScenaEkranu nowa,
    uint32_t teraz_ms
) {
    stan.scena = nowa;
    stan.od_kiedy_ms = teraz_ms;
    stan.klatka_narysowana = false;

    if (nowa == ScenaEkranu::Rozlaczenie) {
        przygotuj_deszcz_znakow(stan, teraz_ms);
    }
}

void napis_na_srodku(
    int wysokosc,
    const char* napis
) {
    const int szerokosc = wyswietlacz.getStrWidth(napis);
    wyswietlacz.drawStr(
        (128 - szerokosc) / 2,
        wysokosc,
        napis
    );
}

// Logo z podwójną zaokrągloną ramką.
void rysuj_znak_brc() {
    wyswietlacz.drawRFrame(3, 3, 122, 58, 20);
    wyswietlacz.drawRFrame(5, 5, 118, 54, 18);

    wyswietlacz.setFont(u8g2_font_logisoso32_tf);
    napis_na_srodku(48, "BRC");
}

void rysuj_symbol_bluetooth() {
    wyswietlacz.drawCircle(64, 32, 29);
    wyswietlacz.drawCircle(64, 32, 28);

    for (int przesuniecie = 0; przesuniecie < 2; ++przesuniecie) {
        const int x = 64 + przesuniecie;
        wyswietlacz.drawLine(x, 9, x, 55);
        wyswietlacz.drawLine(x, 9, 81 + przesuniecie, 22);
        wyswietlacz.drawLine(
            81 + przesuniecie, 22,
            49 + przesuniecie, 43
        );
        wyswietlacz.drawLine(x, 55, 81 + przesuniecie, 42);
        wyswietlacz.drawLine(
            81 + przesuniecie, 42,
            49 + przesuniecie, 21
        );
    }
}

void rysuj_etapy_polaczenia(
    bool wyslano_start,
    bool odpowiedz_c1,
    uint32_t teraz_ms,
    bool animuj = true
) {
    constexpr int szerokosc_pola = 30;
    constexpr int poczatek_x = 14;
    constexpr int y = 44;

    for (int etap = 0; etap < 3; ++etap) {
        const int x = poczatek_x + etap * 35;
        wyswietlacz.drawFrame(x, y, szerokosc_pola, 9);

        const bool ukonczony =
            etap == 0 ||
            (etap == 1 && wyslano_start) ||
            (etap == 2 && odpowiedz_c1);

        if (ukonczony) {
            wyswietlacz.drawBox(
                x + 2, y + 2,
                szerokosc_pola - 4, 5
            );
        } else if (
            etap == 2 &&
            wyslano_start &&
            !odpowiedz_c1 &&
            animuj
        ) {
            const int ruch =
                static_cast<int>((teraz_ms / 130) % 5);
            wyswietlacz.drawBox(
                x + 2 + ruch * 5,
                y + 2,
                4, 5
            );
        }
    }
}

void rysuj_nawiazywanie(
    bool wyslano_start,
    uint32_t teraz_ms,
    bool odpowiedz_c1 = false
) {
    wyswietlacz.setFont(u8g2_font_6x10_tf);
    napis_na_srodku(
        20,
        wyslano_start
            ? "START ECU"
            : "GOTOWY DO PRACY"
    );

    rysuj_etapy_polaczenia(
        wyslano_start,
        odpowiedz_c1,
        teraz_ms
    );
}

void rysuj_polskie_polaczono(int y) {
    wyswietlacz.setFont(u8g2_font_6x10_tf);
    const char* napis = "POLACZONO";
    const int szerokosc = wyswietlacz.getStrWidth(napis);
    const int x = (128 - szerokosc) / 2;
    wyswietlacz.drawStr(x, y, napis);

    const int litera_l =
        x + wyswietlacz.getStrWidth("PO");
    wyswietlacz.drawLine(
        litera_l, y - 5,
        litera_l + 6, y - 7
    );

    const int litera_a =
        x + wyswietlacz.getStrWidth("POL");
    wyswietlacz.drawLine(
        litera_a + 5, y - 1,
        litera_a + 6, y + 2
    );
}

void rysuj_potwierdzenie(uint32_t teraz_ms) {
    wyswietlacz.setFont(u8g2_font_logisoso32_tf);
    napis_na_srodku(35, "OK");
    rysuj_etapy_polaczenia(true, true, teraz_ms);
    rysuj_polskie_polaczono(61);
}

// Wizualizacja wykorzystuje rzeczywiste bajty TX i RX.
void aktualizuj_analizator(
    StanEkranu& stan,
    uint32_t teraz_ms
) {
    if (teraz_ms - stan.ostatnia_probka_ms <
        Wzornictwo::okres_probkowania_ms) {
        return;
    }

    stan.ostatnia_probka_ms = teraz_ms;

    const uint32_t nadane =
        statystyki.nadane_uart.load();
    const uint32_t odebrane =
        statystyki.odebrane_uart.load();

    const bool nowa_transmisja =
        nadane != stan.poprzednie_nadane ||
        odebrane != stan.poprzednie_odebrane;

    stan.poprzednie_nadane = nadane;
    stan.poprzednie_odebrane = odebrane;

    uint8_t wysokosci_docelowe[
        Wzornictwo::liczba_slupkow
    ] = {};

    if (nowa_transmisja) {
        HistoriaBajtow nadawanie;
        HistoriaBajtow odbior;

        portENTER_CRITICAL(&ochrona_historii);
        nadawanie = historia_nadawania;
        odbior = historia_odbioru;
        portEXIT_CRITICAL(&ochrona_historii);

        const auto policz_bajty =
            [&](const HistoriaBajtow& historia) {
                for (size_t i = 0;
                     i < historia.liczba; ++i) {
                    const uint8_t bajt =
                        historia.bajty[i];

                    const uint8_t przedzial =
                        (bajt ^ (bajt >> 4)) & 0x0F;

                    const uint8_t dotychczas =
                        wysokosci_docelowe[przedzial];

                    wysokosci_docelowe[przedzial] =
                        dotychczas <
                            Wzornictwo::najwyzszy_slupek - 6
                        ? dotychczas + 6
                        : Wzornictwo::najwyzszy_slupek;
                }
            };

        policz_bajty(nadawanie);
        policz_bajty(odbior);
    }

    for (size_t i = 0;
         i < Wzornictwo::liczba_slupkow; ++i) {

        uint8_t& wysokosc = stan.wysokosci[i];
        uint8_t& szczyt = stan.szczyty[i];
        const uint8_t cel = wysokosci_docelowe[i];

        if (cel > wysokosc) {
            wysokosc = cel;
        } else {
            wysokosc =
                wysokosc > 3 ? wysokosc - 3 : 0;
        }

        if (wysokosc > szczyt) {
            szczyt = wysokosc;
        } else {
            szczyt = szczyt > 1 ? szczyt - 1 : 0;
        }
    }
}

void rysuj_analizator(const StanEkranu& stan) {
    wyswietlacz.setFont(u8g2_font_6x10_tf);
    wyswietlacz.drawStr(5, 10, "BRC");
    wyswietlacz.drawStr(37, 10, "RUCH DANYCH");
    wyswietlacz.drawHLine(5, 14, 118);

    constexpr int poczatek_x = 8;
    constexpr int poziom_podstawy = 55;
    constexpr int odstep = 7;
    constexpr int szerokosc_slupka = 5;

    for (size_t i = 0;
         i < Wzornictwo::liczba_slupkow; ++i) {
        const int x =
            poczatek_x + static_cast<int>(i) * odstep;
        const int wysokosc = stan.wysokosci[i];
        const int szczyt = stan.szczyty[i];

        if (wysokosc > 0) {
            wyswietlacz.drawBox(
                x,
                poziom_podstawy - wysokosc,
                szerokosc_slupka,
                wysokosc
            );
        }

        if (szczyt > 0) {
            wyswietlacz.drawHLine(
                x,
                poziom_podstawy - szczyt - 2,
                szerokosc_slupka
            );
        }
    }

    wyswietlacz.drawHLine(5, 57, 118);
}

// Deszcz znaków uruchamiany po zamknięciu SPP.
void rysuj_deszcz_znakow(
    const StanEkranu& stan,
    uint32_t teraz_ms
) {
    wyswietlacz.setFont(u8g2_font_6x10_tf);

    const uint32_t klatka =
        (teraz_ms - stan.od_kiedy_ms) /
        Wzornictwo::okres_deszczu_ms;

    constexpr char alfabet[] = "01ABCDEF";
    constexpr int liczba_znakow =
        sizeof(alfabet) - 1;

    for (size_t kolumna = 0;
         kolumna < Wzornictwo::liczba_slupkow;
         ++kolumna) {

        const uint32_t przesuniecie =
            klatka * stan.predkosci_kolumn[kolumna] +
            stan.poczatki_kolumn[kolumna];

        const int czolo =
            static_cast<int>(przesuniecie % 12);

        const int x =
            1 + static_cast<int>(kolumna) * 8;

        for (int slad = 0; slad < 5; ++slad) {
            const int wiersz = czolo - slad;

            if (wiersz < 0 || wiersz >= 7) {
                continue;
            }

            const uint32_t wzor =
                stan.ziarno_znakow ^
                (klatka * 2654435761u) ^
                (static_cast<uint32_t>(kolumna) * 97u) ^
                (static_cast<uint32_t>(slad) * 31u);

            if (slad >= 3 && (wzor & 1u) != 0u) {
                continue;
            }

            const char znak =
                alfabet[(wzor >> 5) % liczba_znakow];

            char napis[2] = {znak, '\0'};
            wyswietlacz.drawStr(
                x,
                9 + wiersz * 9,
                napis
            );
        }
    }
}

void wyznacz_scene(
    StanEkranu& stan,
    uint32_t teraz_ms
) {
    const bool bluetooth_aktywny =
        polaczenie_bluetooth.hasClient();

    const uint32_t aktualne_polaczenie =
        numer_polaczenia.load();

    if (!bluetooth_aktywny) {
        if (stan.poprzednio_bluetooth) {
            stan.poprzednio_bluetooth = false;
            stan.numer_polaczenia =
                aktualne_polaczenie;

            rozpocznij_scene(
                stan,
                ScenaEkranu::Rozlaczenie,
                teraz_ms
            );
            return;
        }

        if (stan.scena == ScenaEkranu::Rozlaczenie) {
            if (teraz_ms - stan.od_kiedy_ms >=
                Konfiguracja::czas_rozlaczenia_ms) {
                rozpocznij_scene(
                    stan,
                    ScenaEkranu::ZnakBrc,
                    teraz_ms
                );
            }
            return;
        }

        if (stan.scena != ScenaEkranu::ZnakBrc) {
            rozpocznij_scene(
                stan,
                ScenaEkranu::ZnakBrc,
                teraz_ms
            );
        }
        return;
    }

    if (!stan.poprzednio_bluetooth ||
        stan.numer_polaczenia != aktualne_polaczenie) {
        stan.poprzednio_bluetooth = true;
        stan.numer_polaczenia = aktualne_polaczenie;

        rozpocznij_scene(
            stan,
            ScenaEkranu::ZnakBluetooth,
            teraz_ms
        );
        return;
    }

    const bool rozpoczeto =
        rozpoczeto_inicjalizacje.load();
    const bool potwierdzono =
        inicjalizacja_potwierdzona.load();

    if (stan.scena == ScenaEkranu::ZnakBluetooth) {
        if (teraz_ms - stan.od_kiedy_ms >=
            Konfiguracja::czas_symbolu_bt_ms) {
            rozpocznij_scene(
                stan,
                (rozpoczeto || potwierdzono)
                    ? ScenaEkranu::Laczenie
                    : ScenaEkranu::Oczekiwanie,
                teraz_ms
            );
        }
        return;
    }

    if (stan.scena == ScenaEkranu::Oczekiwanie &&
        (rozpoczeto || potwierdzono)) {
        rozpocznij_scene(
            stan,
            ScenaEkranu::Laczenie,
            teraz_ms
        );
        return;
    }

    if (stan.scena == ScenaEkranu::Laczenie &&
        potwierdzono &&
        teraz_ms - stan.od_kiedy_ms >=
            Wzornictwo::minimalny_czas_laczenia_ms) {
        rozpocznij_scene(
            stan,
            ScenaEkranu::Potwierdzenie,
            teraz_ms
        );
        return;
    }

    if (stan.scena == ScenaEkranu::Potwierdzenie &&
        teraz_ms - stan.od_kiedy_ms >=
            Konfiguracja::czas_potwierdzenia_ms) {
        rozpocznij_scene(
            stan,
            ScenaEkranu::Praca,
            teraz_ms
        );
    }
}

void rysuj_obecna_scene(
    const StanEkranu& stan,
    uint32_t teraz_ms
) {
    wyswietlacz.clearBuffer();

    switch (stan.scena) {
        case ScenaEkranu::ZnakBrc:
            rysuj_znak_brc();
            break;

        case ScenaEkranu::ZnakBluetooth:
            rysuj_symbol_bluetooth();
            break;

        case ScenaEkranu::Oczekiwanie:
            rysuj_nawiazywanie(false, teraz_ms);
            break;

        case ScenaEkranu::Laczenie:
            if (inicjalizacja_potwierdzona.load()) {
                rysuj_nawiazywanie(
                    true, teraz_ms, true
                );
            } else if (
                teraz_ms -
                    czas_ostatniej_inicjalizacji_ms.load() >
                    ParametryTransmisji::okno_odpowiedzi_ms
            ) {
                wyswietlacz.setFont(u8g2_font_6x10_tf);
                napis_na_srodku(
                    20, "BRAK ODPOWIEDZI"
                );
                rysuj_etapy_polaczenia(
                    true, false, teraz_ms, false
                );
            } else {
                rysuj_nawiazywanie(true, teraz_ms);
            }
            break;

        case ScenaEkranu::Potwierdzenie:
            rysuj_potwierdzenie(teraz_ms);
            break;

        case ScenaEkranu::Praca:
            rysuj_analizator(stan);
            break;

        case ScenaEkranu::Rozlaczenie:
            rysuj_deszcz_znakow(stan, teraz_ms);
            break;
    }

    wyswietlacz.sendBuffer();
}

void zadanie_wyswietlacza(void*) {
    vTaskDelay(pdMS_TO_TICKS(150));

    Wire.begin(
        Konfiguracja::styk_sda,
        Konfiguracja::styk_scl,
        100000
    );
    Wire.setTimeOut(
        ParametryTransmisji::czas_oczekiwania_i2c_ms
    );

    uint8_t adres = 0;

    for (const uint8_t badany_adres : {
        ParametryTransmisji::adres_oled_pierwszy,
        ParametryTransmisji::adres_oled_drugi
    }) {
        Wire.beginTransmission(badany_adres);
        if (Wire.endTransmission() == 0) {
            adres = badany_adres;
            break;
        }
    }

    if (adres == 0) {
        if (Konfiguracja::diagnostyka_usb) {
            Serial.println(
                "SH1106: nie wykryto wyświetlacza I²C."
            );
        }
        vTaskDelete(nullptr);
        return;
    }

    adres_wyswietlacza.store(adres);
    wyswietlacz.setI2CAddress(adres << 1);
    wyswietlacz.begin();

    StanEkranu stan;
    stan.od_kiedy_ms = millis();
    stan.ostatnia_probka_ms = millis();
    stan.poprzednie_nadane =
        statystyki.nadane_uart.load();
    stan.poprzednie_odebrane =
        statystyki.odebrane_uart.load();
    stan.numer_polaczenia = numer_polaczenia.load();

    for (;;) {
        const uint32_t teraz_ms = millis();

        aktualizuj_analizator(stan, teraz_ms);
        wyznacz_scene(stan, teraz_ms);

        const bool scena_ruchoma =
            stan.scena == ScenaEkranu::Laczenie ||
            stan.scena == ScenaEkranu::Praca ||
            stan.scena == ScenaEkranu::Rozlaczenie;

        const uint32_t okres_obrazu =
            stan.scena == ScenaEkranu::Rozlaczenie
                ? Wzornictwo::okres_deszczu_ms
                : Konfiguracja::odswiezanie_obrazu_ms;

        const bool odswiezyc =
            !stan.klatka_narysowana ||
            (
                scena_ruchoma &&
                teraz_ms - stan.ostatnia_klatka_ms >=
                    okres_obrazu
            );

        if (odswiezyc) {
            Wire.beginTransmission(adres);

            if (Wire.endTransmission() != 0) {
                ++licznik_bledow_i2c;

                if (++stan.kolejne_bledy_i2c >= 3) {
                    adres_wyswietlacza.store(0);
                    vTaskDelete(nullptr);
                    return;
                }
            } else {
                stan.kolejne_bledy_i2c = 0;
                rysuj_obecna_scene(stan, teraz_ms);
                stan.klatka_narysowana = true;
                stan.ostatnia_klatka_ms = teraz_ms;
            }
        }

        vTaskDelay(pdMS_TO_TICKS(40));
    }
}

void wyzeruj_statystyki() {
    statystyki.nadane_uart = 0;
    statystyki.odebrane_uart = 0;
    statystyki.nadane_bt = 0;
    statystyki.potwierdzone_spp = 0;
    statystyki.utracone_bt = 0;
    statystyki.utracone_uart = 0;
    statystyki.odrzucone_szumy = 0;
    statystyki.odrzucone_sesja = 0;
    statystyki.bledy_spp = 0;
    statystyki.bledy_ramek = 0;
    statystyki.bledy_parzystosci = 0;
    statystyki.bledy_break_rx = 0;
    statystyki.przepelnienia_uart = 0;
    statystyki.wykonane_break = 0;
    statystyki.czas_break_us = 0;
    statystyki.wyslane_zadania_inicjalizacji = 0;
    statystyki.odebrane_echa_inicjalizacji = 0;
    statystyki.potwierdzenia_c1 = 0;

    portENTER_CRITICAL(&ochrona_historii);
    historia_odbioru = {};
    historia_nadawania = {};
    portEXIT_CRITICAL(&ochrona_historii);
}

void wypisz_raport() {
    if (!Konfiguracja::diagnostyka_usb) {
        return;
    }

    Serial.println(
        "\n========== BRC K-LINE v0.12.1 OLED SH1106 =========="
    );
    Serial.printf(
        "Bluetooth: %s | UART2: 19200 8N1 | nadawanie GPIO17\n",
        polaczenie_bluetooth.hasClient() ? "POŁĄCZONY" : "BRAK"
    );
    Serial.printf(
        "BREAK: %lu razy, ostatni %lu µs | odpowiedzi C1: %lu\n",
        (unsigned long)statystyki.wykonane_break.load(),
        (unsigned long)statystyki.czas_break_us.load(),
        (unsigned long)statystyki.potwierdzenia_c1.load()
    );
    Serial.printf(
        "Żądania inicjalizacji: %lu | odebrane echa: %lu | łączność: %s\n",
        (unsigned long)statystyki.wyslane_zadania_inicjalizacji.load(),
        (unsigned long)statystyki.odebrane_echa_inicjalizacji.load(),
        inicjalizacja_potwierdzona.load()
            ? "POTWIERDZONE, PRZESYŁ PRZEZROCZYSTY"
            : "NIE"
    );
    Serial.printf(
        "BT -> UART: %lu B | UART -> BT: %lu B | UART RX: %lu B\n",
        (unsigned long)statystyki.nadane_uart.load(),
        (unsigned long)statystyki.nadane_bt.load(),
        (unsigned long)statystyki.odebrane_uart.load()
    );
    Serial.printf(
        "UART: błędy ramek %lu | parzystości %lu | BREAK RX %lu | przepełnienia %lu\n",
        (unsigned long)statystyki.bledy_ramek.load(),
        (unsigned long)statystyki.bledy_parzystosci.load(),
        (unsigned long)statystyki.bledy_break_rx.load(),
        (unsigned long)statystyki.przepelnienia_uart.load()
    );
    Serial.printf(
        "Odrzucone zakłócenia RX %lu | utracone Bluetooth %lu | UART TX %lu\n",
        (unsigned long)statystyki.odrzucone_szumy.load(),
        (unsigned long)statystyki.utracone_bt.load(),
        (unsigned long)statystyki.utracone_uart.load()
    );
    Serial.printf(
        "SPP: potwierdzone %lu | błędy %lu | odrzucone z sesji %lu\n",
        (unsigned long)statystyki.potwierdzone_spp.load(),
        (unsigned long)statystyki.bledy_spp.load(),
        (unsigned long)statystyki.odrzucone_sesja.load()
    );
    wypisz_ostatnie_bajty("Ostatnie TX:", historia_nadawania);
    wypisz_ostatnie_bajty("Ostatnie surowe RX:", historia_odbioru);
    Serial.printf(
        "OLED SH1106 I²C: %s | adres: 0x%02X | błędy: %lu\n",
        adres_wyswietlacza.load() ? "AKTYWNY" : "BRAK",
        adres_wyswietlacza.load(),
        (unsigned long)licznik_bledow_i2c.load()
    );
    Serial.printf(
        "GPIO16 odbiór: %d | GPIO17 nadawanie: %d | wolna pamięć: %u B\n",
        digitalRead(ParametryTransmisji::wyprowadzenie_odbioru),
        digitalRead(ParametryTransmisji::wyprowadzenie_nadawania),
        ESP.getFreeHeap()
    );
    Serial.println(
        "==============================================="
    );
}

void obsluz_polecenia_konsoli() {
    if (!Konfiguracja::diagnostyka_usb) {
        return;
    }

    static char tekst[ParametryTransmisji::limit_polecenia] = {};
    static size_t dlugosc = 0;

    while (Serial.available()) {
        const int znak = Serial.read();

        if (znak == '\n' || znak == '\r') {
            if (dlugosc) {
                tekst[dlugosc] = '\0';

                if (strcmp(tekst, "STATUS") == 0) {
                    wypisz_raport();
                } else if (strcmp(tekst, "ZERUJ") == 0) {
                    wyzeruj_statystyki();
                    Serial.println(
                        "Wyzerowano statystyki bez przerywania sesji."
                    );
                } else if (strcmp(tekst, "POMOC") == 0) {
                    Serial.println(
                        "STATUS, ZERUJ, POMOC; nowe połączenie Bluetooth rozpoczyna próbę."
                    );
                } else {
                    Serial.println(
                        "Nieznane polecenie. Wpisz POMOC."
                    );
                }
            }

            dlugosc = 0;
        } else if (dlugosc + 1 < sizeof(tekst)) {
            if (znak >= 'a' && znak <= 'z') {
                tekst[dlugosc++] =
                    znak - 'a' + 'A';
            } else {
                tekst[dlugosc++] =
                    static_cast<char>(znak);
            }
        } else {
            dlugosc = 0;
        }
    }
}

void zatrzymaj_po_bledzie(const char* powod) {
    if (Konfiguracja::diagnostyka_usb) {
        Serial.printf(
            "BŁĄD KRYTYCZNY: %s\n",
            powod
        );
        Serial.flush();
    }

    for (;;) {
        vTaskDelay(pdMS_TO_TICKS(1000));
    }
}

void setup() {
    if (Konfiguracja::diagnostyka_usb) {
        Serial.begin(ParametryTransmisji::predkosc_usb);
        Serial.println(
            "\nBRC K-LINE 2026 v0.12.1 OLED SH1106"
        );
    }

    ochrona_lacza = xSemaphoreCreateMutex();

    strumien_bluetooth = xStreamBufferCreateStatic(
        ParametryTransmisji::bufor_bt,
        1,
        pamiec_strumienia,
        &opis_strumienia
    );

    if (!ochrona_lacza || !strumien_bluetooth) {
        zatrzymaj_po_bledzie("Pamiec/FreeRTOS");
    }

    if (!otworz_lacze_sterownika()) {
        zatrzymaj_po_bledzie(
            "Nie udało się uruchomić UART2"
        );
    }

    polaczenie_bluetooth.onData(przyjmij_bajty_bluetooth);
    polaczenie_bluetooth.register_callback(
        obsluz_zdarzenie_bluetooth
    );

    if (!polaczenie_bluetooth.begin(
            Konfiguracja::nazwa_bluetooth
        )) {
        zatrzymaj_po_bledzie("Bluetooth");
    }

    polaczenie_bluetooth.setTimeout(0);

    if (
        xTaskCreatePinnedToCore(
            zadanie_komputer_do_sterownika,
            "brc_tx",
            ParametryTransmisji::stos_zadania,
            nullptr, 2, nullptr, 1
        ) != pdPASS ||
        xTaskCreatePinnedToCore(
            zadanie_sterownik_do_komputera,
            "brc_rx",
            ParametryTransmisji::stos_zadania,
            nullptr, 2, nullptr, 1
        ) != pdPASS
    ) {
        zatrzymaj_po_bledzie(
            "Nie udało się utworzyć zadań FreeRTOS"
        );
    }

    if (Konfiguracja::diagnostyka_usb) {
        Serial.println(
            "UART2: 19200 8N1, RX GPIO16, TX GPIO17."
        );
        Serial.println(
            "BREAK 25 ms i 25 ms ciszy przed StartCommunication."
        );
        Serial.printf(
            "Bluetooth Classic SPP: %s\n",
            Konfiguracja::nazwa_bluetooth
        );
        Serial.println(
            "Polecenia USB: STATUS, ZERUJ, POMOC."
        );
    }

    if (
        Konfiguracja::wyswietlacz_oled &&
        xTaskCreatePinnedToCore(
            zadanie_wyswietlacza,
            "brc_wyswietlacz",
            4096,
            nullptr, 1, nullptr, 0
        ) != pdPASS
    ) {
        if (Konfiguracja::diagnostyka_usb) {
            Serial.println(
                "Wyświetlacz: nie uruchomiono zadania; łączność działa dalej."
            );
        }
    }
}

void loop() {
    static uint32_t ostatni_raport = 0;

    if (Konfiguracja::diagnostyka_usb) {
        obsluz_polecenia_konsoli();

        if (Konfiguracja::raporty_okresowe_usb) {
            const uint32_t teraz = millis();

            const uint32_t odstep =
                polaczenie_bluetooth.hasClient()
                    ? ParametryTransmisji::raport_polaczony_ms
                    : ParametryTransmisji::raport_rozlaczony_ms;

            if (teraz - ostatni_raport >= odstep) {
                ostatni_raport = teraz;
                wypisz_raport();
            }
        }
    }

    vTaskDelay(1);
}
