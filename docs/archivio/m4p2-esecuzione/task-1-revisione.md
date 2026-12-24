### Spec Compliance

- ✅ Conforme. I 12 file del diff coprono tutta la lista del task; nulla di richiesto manca, nulla di extra; `graphify-out/` non compare.
  - Vista: `core/station/StationView.java:54` (tredicesimo componente), `:72` (null rifiutato), `:286` (`state.build()`), `:297` e `:309` (`withSelection` e `withReply` lo tengono); forme a 9 e a 12 argomenti su `STANDARD`.
  - Codec: `station/StationViewCodec.java:59` (bit 6), `:153` (`switch` esaustivo in scrittura), `:145` (lettura); lunghezza invariata.
  - Disegno: `client/BuildLook.java:30` (32 e 22), `client/SuitPreview.java:74`, `client/StationLayout.java:426`.
  - Passo 24 della checklist e `docs/compat.md` aggiornati. Le tre frasi in più corrette in `compat.md` descrivono questo cambio: non sono lavoro extra.
  - Cancello: i `misure.txt` delle quattro varianti danno `anteprima`, `bordi`, `scelta` ok, magenta di fronte 146x216+615+77, 3 righe libere sopra l'elmo; `PREVIEW_MIN` 3410 (metà del minore dei quattro angoli) e `SEL_MIN` 480. Controllo negativo a 32: `anteprima` e `bordi` KO, riquadro da riga 74 (`task-1-prove/misure-a-32.txt`).
  - Telaio di oggi: `m4a-verdetti.txt`, OK sulle quattro varianti con le misure di prima.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - Le corse del client non sono state ripetute: verificate sui file di prova e su due scatti guardati (`1.21.1-neoforge/anteprima-0.png`, `1.20.1-forge/anteprima-90.png`: pesante intero nel ritaglio).
  - Il messaggio del commit porta le righe di attribuzione dell'ambiente, come chiede l'incarico; il vincolo del brief sui nomi nei messaggi di commit va letto con quella eccezione, oppure va deciso diversamente.

### Strengths

- I byte di oggi sono fissati per costante, presi sulla BASE, per la vista piena e per quella nuda (`StationViewCodecTest.java`, `TODAYS_FULL_VIEW`, sette zeri): il telaio di oggi è fermo byte per byte.
- `StationViewTest.java:335` prova scelta e risposta nei due ordini, le due forme corte, l'uguaglianza e il null. `StationLayoutTest.java:265` controlla corporatura e pezzi insieme.
- `mutazioni.txt`: sette difetti messi apposta, tutti rossi, con il messaggio.
- `guasti.txt`: ogni controllo del cancello rifiuta la sua immagine sbagliata, compresa la corsa vera a 32.
- Il punto cieco di `bordi` è stato trovato e chiuso con una misura in più (`bordi-contro-lo-sfondo.txt`).

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `station/StationViewCodec.java:145`: la lettura sceglie con un ternario fra `HEAVY` e `STANDARD`. Con una terza corporatura lo `switch` di `:153` non compila, ma la lettura resta a due valori, e `StationViewCodecTest.java:157` prova solo `STANDARD` e `HEAVY`. Rimedio: un giro andata e ritorno su `FrameBuild.values()` nel test del codec. Non blocca: la terza corporatura è fuori da questa parte.
2. (plan-mandated) Il controllo `bordi` come è scritto confronta le strisce solo con `anteprima-0`: una parte non dipinta che tocchi il bordo a ogni angolo, 0 compreso, passa. Qui è escluso dalla misura contro `stazione-aperta`. Il Task 8, che riprende `bordi`, deve confrontare anche con uno sfondo senza pesante.
3. `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:247`: il nuovo `/give` non dà il messaggio atteso in chat, a differenza degli altri `/give` dello stesso passo.

Controlli fatti fuori dal diff (rischio e verifica):
- Un altro punto che rifà la vista o `BuildLook` e perde il campo: cercati `new StationView(` e `new BuildLook(` in `src/main`; restano il codec, `of`, `withSelection`, `withReply`, le due righe di `BuildLook` e un test in mondo che usa la forma a 12 argomenti (`STANDARD`, voluto).
- Documenti rimasti al vecchio 32: cercato in `docs/compat.md`, `tools/*.md`, `tools/client/README.md`, `README.md`; nessuna frase superata.
- Conti dei test: gli XML di `versions/*/build/test-results/test` danno 484 per variante, senza falliti, errori o saltati; `fine-gametests.log` dà le quattro righe OK con 296; `fine-controlli.txt` dà gli OK degli script. Nessun test rieseguito.
- Del diff ho letto tutto; nessun file modificato aperto a parte.

### Assessment

**Task quality:** Approved

**Reasoning:** Il cambio fa ciò che il task chiede con il minimo di codice, e il cancello è provato sulle quattro varianti con controlli che si sono visti fallire. Restano solo tre osservazioni minori, nessuna da correggere prima del task successivo.
