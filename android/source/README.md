# Android development snapshot 0.7.6

Independent Kotlin implementation and tests, archived for development continuity. See [technical notes](../../research/). This is source preservation, not a self-contained distributable application.

## Structure

- `mini/app/src/main/java/pl/brc/mini/`: Bluetooth, protocol, measurement model, UI, graphs, translations and fuel selector.
- `mini/app/src/test/`: 11 test classes.
- `mini/generuj_katalog_d08.py`, `mini/generuj_profile.py`: deterministic local profile generators.
- Android SDK 35, JDK 17, Gradle 8.9. Minimum Android API 26, target API 34.

## Building with authorized local data

The generators require a lawfully held compatible historical input archive named `BRC_Android_32_1_1_0_540_RC1_Projekt.zip` placed alongside the `mini/` folder. It is NOT included in this public repository, nor are the generated `KatalogD08.kt` and `profile_odczyt.json`. Do not replace them with invented ECU definitions. Without those inputs this source snapshot is incomplete for compilation and runtime.

From this directory, after supplying the authorized input:

```sh
python3 mini/generuj_katalog_d08.py .
python3 mini/generuj_profile.py .
cd mini
gradle :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

The development build 0.7.6 passed compilation, signature verification and automated tests before this archival copy. This public snapshot has not been rebuilt. The current and final public APK is [v1.0.0](https://github.com/SQ2KRR/BRC-Sequent32-Diagnostics/releases/tag/v1.0.0). This source snapshot does not correspond to the final APK. The [v0.7.6 development APK](../BRC_Mini_0_7_6.apk) and older v0.7.3 are retained for historical reference. No signing credentials or manufacturer binaries are provided.

The application is independent and not affiliated with BRC. The author's original source is MIT-licensed, subject to the [licence scope](../../LICENSE_SCOPE.md); diagnostic data and third-party material are excluded.
