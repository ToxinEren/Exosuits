### Spec Compliance

- ✅ Spec compliant (a243f64..a420143), salvo la clausola del passo 2 che l'incarico rimanda (sotto). Percorsi Java relativi a `src/{main,test}/java/com/toxineren/exoframes/`.
  - File: i 6 tipi nuovi, i 5 test nuovi, le 2 classi di config e i 5 test da cambiare ci sono tutti; in piu' solo `art/HeavyGeometryTest.java`, per rendere visibile il lettore. `docs/compat.md` non toccato: un grep delle chiavi di `station` non mostra un elenco delle chiavi di config.
  - Firme di §21.7 e `DyePalette.nameKey` presenti. Ordine di `check` come in §21.7 (`core/station/PaintPlan.java:146`). Il secondario manca solo alle gambe di `STANDARD` (`core/station/PaintRegions.java:24`).
  - Config: predefinito 1 (`core/config/ExoframesConfig.java:148-149`), limiti 0..64 copiati per tutte e due le chiavi (`core/config/ConfigValidation.java:219-222`), ciascun limite provato su entrambe con i messaggi di §21.6 (`core/config/ExoframesConfigTest.java:202`, `:224`).
  - I test per classe sono 3+2+2+5+18, piu' 5 di config e 3 guardie: 38, da 516 a 554. `presetOfTodaysFrameOnAHeavy` prova i due versi (`core/station/PaintPlanTest.java:348`).
  - Il diff non ha `graphify-out/`, `docs/memoria/`, `tools/art/`, classi di disegno, `NbtKeys` o PNG: i guasti piantati del passo 3 non sono rimasti. Commenti in italiano, citano solo il design; identificatori e messaggi in inglese.
- ⚠️ Non verificabile dal diff, o rimandato:
  - `tools/server/config_vecchia.py`, le sue prove e `bash tools/server/prova.sh` (passo 2): non fatti, rimandati dall'incarico; `tools/server/` non esiste in questa copia. Il coordinatore deve farli chiudere quando i due lavori stanno sul ramo.
  - `tools/art/gui_layout.py:203-206` (e `tools/art/preview/gui_preview.py:273`) scrive gia' i colori delle tinte, fuori dal diff: e' roba di prima, che il piano vieta di toccare. Nessun altro file di `src/` li scrive, oltre `DyePalette` e `DyePaletteTest` (grep in `src/` e `tools/`).
  - Indice, nome e colore contro `DyeColor` del gioco: li lega il test in mondo di un task successivo (§21.3, punto 1); qui le due copie scritte a mano coincidono.
  - Build, 554 JUnit per variante, 318 in mondo e script di controllo: letti nelle uscite in `task-2-prove/` (04, 05, 06), non rieseguiti. La nota di API deprecata in `02-verde-neoforge-1.21.1.txt:10-11` e' della compilazione di `main`; i file nuovi non usano API del gioco.

### Strengths

- La regola di che cosa cambia e quanto costa sta in un solo metodo (`core/station/PaintPlan.java:184`): `paint` e `preset` preparano solo i colori voluti, e l'unica domanda sulla corporatura passa da `PaintRegions` (`:202`).
- Liste e mappe copiate e non modificabili, nell'ordine di `PieceSlot` (`Colors.copyOf`): l'uguaglianza che la vista confrontera' a ogni tick regge. Il trabocco del costo lancia (`PaintPlan.java:222`).
- I test guardano il comportamento vero, senza mock: ordine delle verifiche, `NOT_A_DYE` solo dove la regione cambierebbe, i due versi fra i telai, le decalcomanie riportate su un `FrameState`, la regola legata ai cubi delle due geometrie (`core/station/PaintRegionsTest.java:61`).
- Il lettore della geometria resta uno: `cubeCounts` (`art/HeavyGeometryTest.java:694`) invece di una copia.
- Il rosso e' documentato con i messaggi: le tre guardie da sole cadono con i due guasti (`task-2-prove/03-rosso-tre-guardie.txt`), e ognuno degli altri 35 test nuovi cade per almeno un errore piantato (`07-errori-piantati.txt`).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `core/station/Colors.java:69-74`: il controllo di un colore, con lo stesso messaggio, sta ora in tre posti (`core/armor/Appearance.java:30`, `core/station/StationView.java:226`, `Colors`). Se cambia il limite o il testo, vanno tenuti insieme. Il task che tocca `StationView` puo' usare `Colors.checkColor`; il rapporto dell'implementatore lo segnala gia'.

### Assessment

**Task quality:** Approved

**Reasoning:** Le regole corrispondono a §21.3, §21.6 e §21.7, casi limite compresi, con test che li provano e nulla di piu' del richiesto. Resta solo la clausola su `config_vecchia.py` e `prova.sh`, rimandata dal coordinatore.
