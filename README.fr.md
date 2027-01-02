<!-- Ten plik tworzy SQ2KRR/standard/zbuduj.py. Zmieniaj dane w SQ2KRR/standard/projekty/BRC-Sequent32-Diagnostics.json. -->
<p align="center"><img src="grafiki/naglowek.webp" width="100%" alt="BRC Sequent 32 Diagnostics"></p>

# BRC Sequent 32 Diagnostics 1.0.0

[Polski](README.md) · [English](README.en.md) · [Deutsch](README.de.md) · **Français** · [Русский](README.ru.md)

**Surveillez un système BRC Sequent 32 sur votre téléphone, sans ordinateur portable.**

Une application Android originale et une interface ESP32 maison pour Bluetooth et K-Line. L'application n'utilise pas Internet et ne demande aucun compte.

| Version | État | Prérequis | Licence |
|:---:|:---:|:---:|:---:|
| 1.0.0 | terminé | Android 8.0+, ESP32 | [MIT](LICENSE) |

### [⬇ Télécharger la version 1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0)

<table>
<tr>
<td width="33%" align="center"><img src="media/kokpit-d07.jpg" alt="Tableau de bord"><br><sub>Tableau de bord</sub></td>
<td width="33%" align="center"><img src="media/wykresy-wtrysku-d07.jpg" alt="Graphiques d'injection"><br><sub>Graphiques d'injection</sub></td>
<td width="33%" align="center"><img src="media/oled-ruch-danych.jpg" alt="Interface avec écran OLED"><br><sub>Interface avec écran OLED</sub></td>
</tr>
</table>

## Fonctions

- Tableau de bord avec régime, pression, températures et temps d'injection
- Graphiques temporels et enregistrement CSV
- Carburant utilisé et niveau de GPL, si le calculateur les fournit
- Polonais, anglais, allemand, italien, russe et turc
- Interface avec écran OLED et boîtier imprimé en 3D

## Installation

1. Construisez l'interface d'après le [schéma de câblage](hardware/WIRING.md) et installez le [micrologiciel](firmware/README.md).
2. Associez `BRC_KLINE_2026` dans les réglages Bluetooth du téléphone.
3. Installez l'APK, accordez les autorisations Bluetooth et choisissez l'interface.

## Premiers pas

1. Lancez l'application véhicule à l'arrêt et contact mis.
2. Connectez-vous à l'interface. L'écran OLED montre les échanges de données.
3. Ouvrez le tableau de bord et vérifiez que la température et la tension sont plausibles.
4. Activez l'enregistrement CSV pour comparer le fonctionnement à l'essence et au GPL.

## Avant l'utilisation

- **Utilisez l'application pour la surveillance.** Le réglage, la calibration et l'écriture de paramètres sont expérimentaux et n'ont pas été vérifiés sur du matériel réel.
- Réglez le convertisseur sur 5 V avant de brancher l'ESP32. N'appliquez jamais 12 V à l'ESP32.
- N'utilisez pas l'application en conduisant. Elle ne remplace pas un professionnel du GPL.
- Le projet est terminé et n'évolue plus. Le code source de l'application dans ce dépôt est celui de la version 0.7.6.

## Documentation

- [Application Android](android/README.md)
- [Micrologiciel ESP32 0.12.1](firmware/README.md)
- [Câblage](hardware/WIRING.md)
- [Boîtier : 3MF et FreeCAD](hardware/3d/README.md)
- [Guide de construction](https://www.instructables.com/DIY-BRC-Sequent-32-Bluetooth-Diagnostic-Interface-/)
- [Vidéo dans le véhicule](https://www.youtube.com/watch?v=55X_1NelyTw)
- [Historique des versions](CHANGELOG.md)
- [Description détaillée (en polonais)](dokumentacja/OPIS_SZCZEGOLOWY.md)
- [Signaler un problème](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/issues)

## Licence

Code et documentation du projet : [MIT](LICENSE). Les bibliothèques et éléments d'autres auteurs gardent leurs propres licences.

Projet indépendant, sans lien avec BRC. Le nom indique seulement la compatibilité.

---

<p align="center"><a href="https://github.com/SQ2KRR">Tous les projets</a> · <a href="https://github.com/SQ2KRR/SQ2KRR/blob/main/KONSTYTUCJA.md">Norme des projets (en polonais)</a></p>
