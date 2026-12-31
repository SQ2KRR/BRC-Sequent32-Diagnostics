# Obudowa interfejsu BRC Sequent 32 / 3D-printed enclosure

Oryginalny projekt obudowy przenośnego interfejsu ESP32 z OLED, odzyskany z archiwum autora.

| Element | Wymiary z 3MF (mm) | Do druku | Do edycji |
|---|---:|---|---|
| Korpus / Body | 80 × 40 × 29 | [3MF](obudowa.3mf) | [FreeCAD](obudowa.FCStd) |
| Pokrywa / Cover | 80 × 40 × 2,6 | [3MF](pokrywa.3mf) | [FreeCAD](pokrywa.FCStd) |

## Druk i montaż

- Importuj 3MF w skali 100% (milimetry). Przed drukiem sprawdź orientację i podpory w slicerze.
- Zalecany materiał: PETG; ewentualnie ASA przy odpowiednich warunkach druku. Nie zakładaj odporności termicznej typowej dla obudowy pod maską.
- Przed montażem sprawdź dopasowanie płytki, OLED, złączy, przewodów i zamknięcia; zapewnij odciążenie przewodu.
- Osobnego modelu zacisku przewodu wspomnianego w starszej dokumentacji nie udało się jednoznacznie odnaleźć w archiwum.
- Obudowa nie ma potwierdzonej szczelności ani kwalifikacji do stałego montażu w samochodzie.

## Weryfikacja

31.12.2026: sprawdzono integralność archiwów, wymiary siatek, wszystkie krawędzie siatki mają dokładnie dwa sąsiednie trójkąty. Zapisane bryły BREP obu dokumentów są poprawne i jednoczęściowe w OpenCASCADE. Źródła zapisano pierwotnie w FreeCAD 1.1; dostępny FreeCAD 1.0 nie odtworzył pełnego drzewa Part Design. Nie potwierdzono ponownego przeliczenia modeli w FreeCAD 1.1 ani nowego próbnego wydruku. Geometrii nie zmieniano, w źródłach ujednolicono metadane licencji.

**English:** Original body and cover are provided as 3MF and editable FreeCAD source (created with FreeCAD 1.1). Print at 100% scale; PETG is recommended. Check physical fit and provide cable strain relief. Not rated for waterproof or under-bonnet use. Mesh edge closure and saved BREP solids were checked; no new fit/print test or full parametric rebuild was performed. A separate cable clamp was not identified in the archive.

Modele autorskie: [MIT](../../LICENSE).
