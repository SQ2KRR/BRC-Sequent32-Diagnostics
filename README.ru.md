<!-- Ten plik tworzy SQ2KRR/standard/zbuduj.py. Zmieniaj dane w SQ2KRR/standard/projekty/BRC-Sequent32-Diagnostics.json. -->
<p align="center"><img src="grafiki/naglowek.webp" width="100%" alt="BRC Sequent 32 Diagnostics"></p>

# BRC Sequent 32 Diagnostics 1.0.0

[Polski](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · [Français](README.fr.md) · **Русский**

**Контроль системы BRC Sequent 32 на телефоне, без ноутбука.**

Авторское приложение для Android и собственный интерфейс ESP32 с Bluetooth и линией K-Line. Приложение не выходит в интернет и не требует учётной записи.

| Версия | Состояние | Требования | Лицензия |
|:---:|:---:|:---:|:---:|
| 1.0.0 | завершён | Android 8.0+, ESP32 | [MIT](LICENSE) |

### [⬇ Скачать версию 1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0)

<table>
<tr>
<td width="33%" align="center"><img src="media/kokpit-d07.jpg" alt="Панель приборов"><br><sub>Панель приборов</sub></td>
<td width="33%" align="center"><img src="media/wykresy-wtrysku-d07.jpg" alt="Графики впрыска"><br><sub>Графики впрыска</sub></td>
<td width="33%" align="center"><img src="media/oled-ruch-danych.jpg" alt="Интерфейс с OLED-экраном"><br><sub>Интерфейс с OLED-экраном</sub></td>
</tr>
</table>

## Возможности

- Панель с оборотами, давлением, температурами и временем впрыска
- Графики по времени и запись в CSV
- Вид топлива и уровень газа, если их передаёт блок управления
- Польский, английский, немецкий, итальянский, русский и турецкий языки
- Интерфейс с OLED-экраном и корпусом, напечатанным на 3D-принтере

## Установка

1. Соберите интерфейс по [схеме](hardware/WIRING.md) и загрузите [прошивку](firmware/README.md).
2. Выполните сопряжение с `BRC_KLINE_2026` в настройках Bluetooth телефона.
3. Установите APK, дайте разрешения Bluetooth и выберите интерфейс.

## Первые шаги

1. Запустите приложение на стоящем автомобиле с включённым зажиганием.
2. Подключитесь к интерфейсу. OLED-экран покажет обмен данными.
3. Откройте панель приборов и проверьте, правдоподобны ли температура и напряжение.
4. Включите запись в CSV, если хотите сравнить работу на бензине и на газе.

## Перед использованием

- **Используйте приложение только для наблюдения.** Регулировка, калибровка и запись настроек экспериментальны и не проверены на оборудовании.
- Перед подключением ESP32 установите преобразователь на 5 В. Не подавайте 12 В на ESP32.
- Не пользуйтесь приложением за рулём. Оно не заменяет сервис ГБО.
- Проект завершён и больше не развивается. Исходный код приложения в репозитории — версия 0.7.6.

## Документация

- [Приложение Android (на английском)](android/README.md)
- [Прошивка ESP32 0.12.1 (на английском)](firmware/README.md)
- [Схема подключения](hardware/WIRING.md)
- [Корпус — 3MF и FreeCAD](hardware/3d/README.md)
- [Руководство по сборке (на английском)](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)
- [Видео испытания в автомобиле](https://www.youtube.com/watch?v=55X_1NelyTw)
- [История изменений](CHANGELOG.md)
- [Подробное описание (на польском)](dokumentacja/OPIS_SZCZEGOLOWY.md)
- [Сообщить об ошибке](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/issues)

## Лицензия

Код и документация проекта: [MIT](LICENSE). Библиотеки и материалы других авторов сохраняют свои лицензии.

Независимый проект, не связанный с компанией BRC. Название лишь указывает на совместимость.

---

<p align="center"><a href="https://github.com/SQ2KRR">Все проекты</a> · <a href="https://github.com/SQ2KRR/SQ2KRR/blob/main/KONSTYTUCJA.md">Правила проектов (на польском)</a></p>
