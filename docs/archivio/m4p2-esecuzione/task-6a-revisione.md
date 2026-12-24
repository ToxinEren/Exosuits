### Spec Compliance

- ✅ Conforme. Ciò che il Task 6a chiede c'è, e non ho trovato aggiunte non richieste.
  - Dati: `SuitSummary.lit` e `of` con `cell != null && !cell.isEmpty()` (`compat/SuitSummary.java:138,157-176`); `NbtKeys.UNLIT` (`compat/NbtKeys.java:96`), scritta solo a luci spente e letta con tolleranza (`compat/impl/SuitSummaryTags.java:328,344-346`); `SuitView` a tre componenti, senza il costruttore a due argomenti, `withBuild` e `of` che tengono `lit` (`compat/client/SuitView.java:213,228-238,258`); anteprima da `view.cell()` (`client/StationLayout.java:58-59`).
  - Passata: `packedLight` e `Color.ofOpaque(0x383838)` in costante con il suo perché, accesa invariata (`compat/impl/client/SuitRendererImpl.java`, `GlowLayer.UNLIT_COLOR` e `render`, righe 457-497 del diff).
  - Test: i quattro nomi del passo 1, ciascuno con la premessa accesa; dieci file, gli stessi dell'elenco; `graphify-out/`, mixin e `log_allowlist.txt` fuori dal diff; 497 JUnit e 310 test in mondo per variante (`task-6a-prove/fine-task.txt:6-9,34-37,47-50`).
  - Rossi: i quattro difetti del piano sono rossi nei test attesi, con i messaggi citati dal rapporto (`rosso-2-quattro-difetti.txt:3-18`); gli altri difetti in `rosso-3-*` e `rosso-4-*`.
  - Sguardo: scatti a grandezza piena per le due varianti, foglio dei gemelli (aperto: ogni spento è accanto al suo acceso, stessa inquadratura, numeri di `luci` uguali a `misure-1.21.1-neoforge.txt`).
- ⚠️ Non verificabile dal diff
  - Il modo di spegnere (0x383838, il grigio, o il ripiego) è la decisione di chi coordina sugli scatti.
  - Gli occhi del pesante spenti non compaiono in nessuno scatto: il passo 5 chiede il pesante solo da dietro. Da guardare nel 6b, nel Task 8 o sul PC.
  - Inventario, anteprima della stazione, braccio in prima persona e le due varianti Fabric non sono stati visti nel client (lo dice anche il rapporto). L'anteprima e la conservazione di `lit` hanno i loro JUnit.
  - Test in mondo, sequenze e `docs/compat.md` sono del 6b.

### Controlli fuori dal diff (un rischio per volta)

- Un disegno che perde `lit`: in `src/main/java` le sole costruzioni di `SuitView` sono `SuitView`, `StationLayout.java:428`, `SuitDraw.java:45` (passa da `SuitView.of`) e il `BARE` del renderer (`SuitRendererImpl.java:73`). La vista resta quella del disegno in corso per tutta la passata (`SuitRendererImpl.java:119-130`).
- Un riassunto ricostruito dai soli pezzi (acceso per difetto): fuori da `gametest/`, solo `BARE`, il valore iniziale dell'entità e `ExoframeCommand` per `debug wear`, che monta una cella carica (`DebugWear.java:113`). Entità e segnaposto passano da `SuitSummaryTags` (`FrameStateAccessImpl.java:307,314`; `ItemDataAccessImpl.java:111,117`), quindi `unlit` viaggia in entrambi.
- Un cambio di cella che non aggiorna il disegno: `FrameFitting.changed` chiama `refreshView` dopo ogni inserimento e rimozione (`FrameFitting.java:96-181,186-188`); sulla tuta indossata `SlotGuard.java:105-119` confronta il riassunto intero, `lit` compreso.
- Colore della passata spenta: il renderer non ridefinisce `getRenderColor`, il colore per osso resta `getColorForBone`; il prodotto si vede negli scatti (cella del pesante scura di giorno, `luci` 0).
- Non ho rieseguito test.

### Strengths

- Nessuna copia può dimenticare le luci in `SuitView`: il costruttore a due argomenti è sparito, e `lightsSurviveEveryCopy` gira su ogni `FrameBuild`.
- Il formato di un telaio acceso non cambia, ed è provato sulle chiavi del compound; il caso del `visual` scritto dal jar di prima è coperto (`SuitSummaryTagsTest.unlitIsWrittenOnlyWithTheLightsOff`).
- `lightsFollowTheCellOfTheState` prova piena, 1 RE, 0 RE e senza cella, sulle due corporature.
- Il rosso dell'ultima asserzione è stato rifatto dopo che la prima stesura non falliva.
- Il limite del grigio è misurato sulle maschere vere (`colore-spento-sulle-maschere.txt`: 0 texel fino a 0x3C, 158 da 0x3D), coerente con il commento della costante.

### Issues

#### Critical (Must Fix)

Nessuna.

#### Important (Should Fix)

Nessuna.

#### Minor (Nice to Have)

- `src/main/java/com/toxineren/exoframes/compat/client/SuitRenderer.java:23`: il Javadoc di `render` dice ancora "con cella, spie e vetro della visiera accesi anche al buio", ora vero solo per una vista accesa. È il contratto dell'interfaccia che il diff cambia; il file è fuori dall'elenco del task. Da assegnare esplicitamente al 6b, ultimo task che tocca `src/`.
- `src/main/java/com/toxineren/exoframes/frame/DebugWear.java:39-40`: "il riassunto dello stato sia esattamente `summary`" non vale per un riassunto con `lit` falso, perché la cella messa è sempre carica. Oggi nessun chiamante ne passa uno. Stessa sede per la correzione: una frase ("a luci accese").

### Assessment

**Task quality:** Approved

**Reasoning:** Dati, lettura, scrittura, copie e passata fanno quello che il task chiede, con test che verificano il comportamento e rossi documentati; restano due commenti da rendere veri e la decisione sugli scatti, che è di chi coordina.
