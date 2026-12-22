### Spec Compliance

- ✅ **Conforme alla specifica.** I 21 file del diff sono esattamente quelli della lista "Files" del brief, ognuno con il suo cambiamento; nessun file in più, niente sotto `graphify-out/`.
  - `client/BuildLook.java:30-50`: record con gli 11 componenti nell'ordine dei "Tipi nuovi e cambiati". `STANDARD` è costruito dalle costanti di oggi (`SuitScale.S`, `SuitScale.PILOT_RAISE_PX`, `FirstPersonArm.SUIT_PALM_OUT_PX`/`SUIT_PALM_DOWN_PX`, `PilotPose.HAND_OFFSET_OUT_PX`/`HAND_OFFSET_DOWN_PX`, `FirstPersonArm.SCALE`/`SIDE_SHIFT_PX`, le due z a 0, limite della testa `Float.POSITIVE_INFINITY`). `HEAVY` vale 3, 36, 2,125, 8,875, −0,125, 0,75, 0, 0,75, 1,3, 0, 20, come la tabella "I numeri"; `of` usa uno switch esaustivo.
  - `compat/client/SuitView.java:23-44`: `SuitView(pieces, build)` con `NullPointerException` per null; `SuitView(pieces)` e `of` valgono `STANDARD`; c'è `withBuild`.
  - `client/SuitDraw.java:53`: `view(summary, build)`. La scala viene dalla vista (`:82`); `view(summary)` resta e vale `STANDARD`.
  - `client/SuitLayer.java:110-114` prende la corporatura da `Placeholders.torsoBuild`; il sollevamento annullato è quello della vista (`:54`).
  - `client/PilotPose.java:119`: `raise(pose, raisePx)`. `raise(pose)` resta e vale `STANDARD` (`:111`); `onScale` dipende dalla corporatura (`:191-197`).
  - `client/ExoframeEntityRenderer.java:92`: `SuitDraw.view(summary, entity.build())`, con la cache per entità.
  - Un renderer per corporatura:
    - la classe annidata privata `ClientCompat.ByBuild` (`compat/client/ClientCompat.java:65-87`) crea al primo uso il renderer della corporatura (`computeIfAbsent`, `:85`);
    - `SuitRendererImpl(FrameBuild)` tiene il campo `private final FrameBuild build` (`compat/impl/client/SuitRendererImpl.java:71`); la maschera della corporatura va nel suo `GlowLayer`, che resta l'ultimo strato (`:82`, `:87-92`);
    - `SuitModel(FrameBuild)` ha la geometria e l'atlante della corporatura e lo stesso file delle animazioni (`compat/impl/client/SuitModel.java:25-34`).
  - Segnaposto nella forma del cancello, scritto da `tools/art/heavy_placeholder.py`:
    - 86 ossa nell'ordine di `exo.TOP_BONES`;
    - il tunnel della cella sottratto (prima x, poi y, poi z) da `frameBody` e da `pieceTorso_s<k>_p1`/`_p2`;
    - la cella con la faccia sud a (357, 25), 14x6;
    - nello script, i campioni 6E6E6E, B4B4B4, 3C3C3C e trasparente, la cella C81E14 e la maschera con i soli texel della cella (`tools/art/heavy_placeholder.py:220-231`); per le PNG committate vedi ⚠️ 5;
    - nessun file letto; la scrittura passa da `exo.dumps_json`, `write_text` e `write_png`.
  - Il blocco del pesante, con il commento di testa, sta in `tools/check_art.sh:61-84`, con il messaggio chiesto dal brief. Il paragrafo è in `tools/art/README.md:359`.
  - Ci sono tutti i test del passo 1, come descritti: `BuildLookTest.java:16` e `:34`; `SuitScaleTest.java:50`; `SuitViewTest.java:106`; `HeavyPlaceholderGeometryTest.java:119`, `:133`, `:165`, `:186`, `:218` e `:257`. `GlowMaskTest` gira sulle due coppie in un ciclo, senza test nuovi (`GlowMaskTest.java:32-38`). Il conto è 448 + 2 + 6 + 1 + 1 = 458, come la tabella.
  - `docs/compat.md`, "Cuciture client", descrive il renderer per corporatura e `SuitView` con la corporatura (`:207-209`, `:215`, `:219`, `:222`, `:257-259`, `:268`, `:294`). I tre rilievi del 1a sono chiusi:
    - `client/SuitLayer.java:21-27`: i due torsi;
    - `docs/compat.md:287`: elitre e giro del tridente a 0,8 x 1,65 anche nel pesante;
    - `docs/compat.md:292`: 3,47 con il telaio di oggi, 5,45 con il pesante.
  - Il telaio di oggi non cambia. Per `STANDARD` la scala, il sollevamento applicato e quello annullato sono gli stessi `float` di prima (`SuitDraw.java:82`, `SuitLayer.java:54`, `PilotPose.java:195`, sempre con `-raisePx / 16f`). Modello, atlante e maschera di oggi hanno gli stessi percorsi, e i tre file d'arte di oggi non sono nel diff.
  - Direttive Stonecutter, nomi di GeckoLib e codice client stanno solo dove il piano li permette (regole 7 e 8). Nelle righe aggiunte non c'è nessuna direttiva `//?` e nessun `software.bernie`; le direttive e gli import di GeckoLib visibili in `SuitRendererImpl.java` sono righe di contesto, già presenti. Gli unici import client aggiunti sono `com.mojang.blaze3d.vertex.PoseStack`, `net.minecraft.client.model.HumanoidModel` e `net.minecraft.client.renderer.MultiBufferSource`, in `compat/client/ClientCompat.java`, che è uno dei quattro package client.

- ⚠️ **Non verificabile dal diff** (da guardare nel Task 1d, nel client vero):
  1. **Facce complanari fra ossa diverse, rischio di sfarfallio di profondità.** Nascono dalla regola "ogni osso è il suo ingombro e ne tocca i sei lati", voluta dal piano e dal design §4.5. Ho rifatto i conti sulla geometria del diff:
     - davanti al torso, z = −5, fra `pieceTorso_s<k>_p1` e `_p2`: x −4,5..4,5, y 15..24, cioè 81 px², fra colore primario e secondario;
     - dietro al busto, z = 4,75, fra `frameBody` e `pieceTorso_s<k>_p2`: circa 10,5 x 10,311 meno l'apertura del tunnel, cioè circa 103 px²;
     - fianco esterno del braccio, x = ±9,5, fra `frame<Lato>Arm` e `piece<Lato>Arm_s<k>_p2`: circa 33 px²;
     - suola, y = 0, fra `frame<Lato>Leg` e `piece<Lato>Leg_s<k>_p2`: 22 px².

     Gli scatti del cancello devono guardare proprio questi piani. Se l'artefatto si vede, va chiarito come cambiare la regola del segnaposto (il design e il piano chiedono che si tocchino i bordi): il codice di questo task non lo può correggere senza violarla.
  2. **Il disegno del pesante nel client vero**: il caricamento di `geo/exoframe_heavy.geo.json`, la prima creazione del renderer del pesante sul thread di rendering, la scala 3 con il sollevamento 36, e la cella accesa vista da dietro attraverso il tunnel.
  3. **Stati intermedi voluti dal piano**, fino ai Task 5 e 6 per il pesante:
     - le parti nascoste del pilota seguono ancora la regola di oggi;
     - l'oggetto in mano usa `SuitScale.S` e `PILOT_RAISE_PX` in `PilotPose.handShiftPx` e `afterHandTransform`;
     - il braccio in prima persona usa il modello del pesante con palmo, K e spostamento di oggi;
     - la testa non ha limite;
     - l'anteprima della stazione disegna `STANDARD` fino alla 4p-2.

     I controlli del Task 1d non devono contarli come difetti di questo task.
  4. **Il grafo di `graphify-out/` è indietro rispetto a questo codice**: lo aggiorna chi coordina.
  5. **Le due PNG, `exoframe_heavy.png` e `exoframe_heavy_glowmask.png`, sono binarie nel diff.** Ho verificato nello script i colori, la cella e la logica della maschera, non i pixel committati. Che i file committati siano quelli dello script si basa sull'`OK art` del rapporto (`check_art.sh` li rigenera e li confronta con `compare_png.py`) e su due classi JUnit:
     - `GlowMaskTest` prova la grandezza della maschera, l'alfa solo 0 o 255, i texel accesi uguali all'atlante e almeno un texel acceso;
     - `HeavyPlaceholderGeometryTest` prova l'atlante 1024x1024 e i texel della faccia della cella accesi e uguali all'atlante.

     I quattro colori dei campioni dell'atlante li prova solo `check_art.sh`. Non l'ho rilanciato: è un controllo che scrive.

- **Controlli fuori dal diff** (rischio, controllo, esito):
  1. *Rischio:* la nuova condizione di `onScale` non coincide con `applies`. *Controllo:* `client/SuitLayer.java:58-95`, letto perché il pezzo di `suitView` nel diff è tagliato a metà funzione. *Esito:* `wearsSuit` è `suitView(player) != null` (`:65-67`) e `suitView` cattura `RuntimeException | LinkageError` (`:74-81`). La condizione di `PilotPose.java:191-197` è quindi `applies`, con i due test in ordine inverso, e non lancia.
  2. *Rischio:* `ByBuild` non inoltra un metodo dell'interfaccia. *Controllo:* `compat/client/SuitRenderer.java:21-49`. *Esito:* l'interfaccia ha solo `render` e `renderArm`.
  3. *Rischio:* la `EnumMap` senza sincronizzazione è usata fuori dal thread di rendering. *Controllo:* `graphify callers suitRenderer`. *Esito:* la chiamano solo `SuitDraw.draw` e `FirstPersonArm.onHandPrepared` (`client/FirstPersonArm.java:213`), tutte e due sul thread di rendering.
  4. *Rischio:* la tabella degli ingombri è ricopiata male, nello stesso modo, nello script e nel test. *Controllo:* design exoframe pesante §4.5, righe 297-314 del design. *Esito:* le 18 righe di `tools/art/heavy_placeholder.py:58-77` e di `HeavyPlaceholderGeometryTest.java:59-80` sono uguali al design, una per una. Anche i perni (§4.5) e la cella con la sua UV (§4.4) coincidono; §3.1 conferma 36 = 12 · S contro 48.
  5. *Rischio:* i messaggi in italiano dello script (`ValueError`, la riga "86 ossa, 109 cubi") violano la regola dei messaggi in inglese. *Controllo:* `tools/art/exo.py:99` e `:154`, `tools/art/station.py:42-50`, `tools/art/build.py:75`. *Esito:* scrivono già in italiano; lo script segue la convenzione degli strumenti.
  6. *Rischio:* `python3 -I` nasconde un numpy installato nei pacchetti dell'utente. *Controllo:* le altre chiamate negli strumenti. *Esito:* è la convenzione già in uso (`tools/gen_data.py`, `tools/check_log.py`, `tools/gen_placeholders.py` in `tools/README.md:17-19`) e il piano la chiede.
  7. *Rischio:* `"cubes": []` (le zone `n` delle gambe) è una forma nuova per il caricatore delle geometrie. *Controllo:* conteggio in `geo/exoframe.geo.json`. *Esito:* la geometria di oggi ne ha già 24.
  8. *Controllo:* scansione delle 2950 righe aggiunte. *Esito:* nessun rimando a piano, task, revisione o rapporti degli spike, nessun nome vietato. Nel codice l'unico carattere non ASCII è `§`; gli accenti stanno solo in `docs/compat.md`, che li usava già.
  9. *Controllo:* il diff, letto in più passate (documenti, Java, geometria generata, test, script e controllo). Della geometria ho letto per intero `frameBody` (5 scatole più la cella), `pieceTorso_s0_*`, le due decalcomanie e lo stato 0 di testa, braccia e gambe. *Esito:* il conteggio ricostruito dagli ingombri è 13 + 51 + 13 + 14 + 9 + 9 = 109 cubi in 86 ossa, come stampa lo script.
  10. *Rischio:* il blocco nuovo di `check_art.sh` copia il ciclo di confronto di `build.py`. *Controllo:* `tools/check_art.sh:20-60` e `:84-173`, letti perché il pezzo del diff comincia a metà del ciclo (riga 51). *Esito:* il ciclo di `build.py` sta a `:45-59`. Il blocco della stazione (`:95-111`) e quello dell'interfaccia (`:138-149`) hanno già ciascuno il proprio ciclo mancante/PNG/`cmp`: un ciclo per generatore è la struttura del file, e il blocco del pesante la segue (vedi Minor 1).
  11. *Rischio:* righe aggiunte con direttive Stonecutter, il package di GeckoLib o codice client fuori posto. *Controllo:* ricerca per file nelle righe aggiunte di `//?`, `software.bernie`, `net.minecraft.client` e `com.mojang.blaze3d`. *Esito:* tre import in `compat/client/ClientCompat.java` e nient'altro (vedi ✅).

### Strengths

- **Il telaio di oggi è tenuto fermo con prove.** `BuildLook.STANDARD` è fatto delle costanti stesse (`client/BuildLook.java:30-33`) ed è confrontato al bit: `assertEquals(float, float, String)` confronta i bit (`BuildLookTest.java:16-28`). I tre punti che leggono la tabella danno, per `STANDARD`, gli stessi `float` di prima: la scala (`SuitDraw.java:82`), l'annullamento (`SuitLayer.java:54`) e il sollevamento (`PilotPose.java:195`).
- **Un solo numero per il sollevamento.** `PilotPose.onScale` e `SuitLayer.render` leggono `BuildLook.of(view.build()).pilotRaisePx()` dalla stessa vista in cache per stack. Applicato e annullato non possono separarsi, neanche nel fotogramma in cui cambia il petto.
- **`ByBuild` è piccolo e fedele al contratto.** Rifiuta una vista null e uno slot che non è un braccio prima di creare un renderer (`ClientCompat.java:77-79`, `:84`), come chiede `SuitRenderer.java:45` ("prima di toccare qualunque cosa"). Il controllo ripetuto rispetto a `SuitRendererImpl.renderArm` è giustificato da questo, ed è di tre righe. La mappa non sincronizzata è corretta, perché tutti i chiamanti sono sul thread di rendering.
- **Script pulito.**
  - La sottrazione di scatole è generale e corretta (`tools/art/heavy_placeholder.py:141-160`): parti nell'ordine x, y, z, e una scatola senza interno in comune resta intera.
  - Calcola tutto prima di scrivere e fa da guardia sullo spessore minimo (`:180`).
  - Non legge file, è deterministico, e il sinistro è lo specchio del destro tranne la decalcomania del braccio, che ha il suo ingombro.
- **Il test è un oracolo indipendente.** La tabella del design è copiata due volte, nello script e nel test, e le due copie sono uguali al design: il test non ricopia lo script. I messaggi dicono osso, lato e percorso (per esempio `GlowMaskTest`, con il percorso della maschera).
- **Prove di TDD complete.** Il RED si ferma su `BuildLook` come previsto dal piano, il GREEN è a 458. Sette mutazioni mirate fanno fallire ciascuna il suo test con il suo messaggio. C'è la prova negativa di `check_art.sh` sia sul JSON sia sulla PNG.
- **Documenti precisi.** Oltre ai tre rilievi, l'implementatore ha corretto anche le due frasi del Javadoc di `PilotPose` sul sollevamento e sulla targhetta, che sarebbero diventate false (`PilotPose.java` nel Javadoc della classe). La nota sull'anteprima della stazione, che resta `STANDARD`, sta in `docs/compat.md:222`.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. **`tools/check_art.sh:71-84` ripete il ciclo di confronto di `:45-59`.** File mancante, PNG con `compare_png.py`, JSON con `cmp`: cambiano solo la cartella (`$tmp/heavy`) e il comando da suggerire. Una regola di confronto cambiata in un posto solo indebolirebbe in silenzio l'altro. Resta Minor perché segue la struttura del file: i blocchi della stazione (`:95-111`) e dell'interfaccia (`:138-149`) hanno già ciascuno il proprio ciclo con le stesse tre condizioni. *Correzione:* una funzione (cartella generata, comando, file...) per i cicli di confronto del file, da fare in un cambiamento a parte, perché tocca anche i blocchi di prima.
2. **Tre switch sulla corporatura per un solo schema di nomi, divisi fra due classi.** Geometria e atlante sono in `compat/impl/client/SuitModel.java:26-33`, la maschera in `compat/impl/client/SuitRendererImpl.java:87-92`; lo schema è `<nome>.geo.json`, `<nome>.png`, `<nome>_glowmask.png`. Essendo esaustivi non sbagliano in silenzio, ma una terza corporatura va aggiunta in tre posti. *Correzione:* un nome base per corporatura (`exoframe`, `exoframe_heavy`) in un punto solo, come fa già `GlowMaskTest.pair`.
3. **Copertura: nessun test prova che i cubi riempiano l'ingombro tranne il tunnel.** `HeavyPlaceholderGeometryTest.java:218-250` prova il contenimento e il contatto con i sei lati, non il riempimento. Un buco non voluto, introdotto modificando lo script e rigenerando, passerebbe il JUnit; e `check_art.sh` confronta i file solo con lo script. *Correzione:* per ogni osso, cubi senza interno in comune e volume totale uguale a ingombro meno tunnel (più la cella per `frameBody`).
4. **Collezioni `static final` modificabili riempite in `@BeforeAll`**: `HeavyPlaceholderGeometryTest.java:97-115` e `GlowMaskTest.java:32-38`. Una seconda esecuzione della classe nella stessa JVM accumulerebbe voci; in `HeavyPlaceholderGeometryTest` farebbe scattare l'asserzione "duplicate bone" (`:110`). *Correzione:* assegnare collezioni nuove in `@BeforeAll`, come faceva il vecchio `GlowMaskTest` con `atlas = read(...)`.
5. **"Una volta sola per sessione" ora è per corporatura.** `docs/compat.md:208`, riscritto in questo diff, e `SuitRendererImpl.java:55` dicono che un osso mancante va nel log (WARN) una volta sola per sessione. Ma `reportedMissing` è un campo d'istanza (`SuitRendererImpl.java:73`), quindi vale per sessione e per corporatura. Con le geometrie di oggi non manca nessun osso. *Correzione:* "una volta per sessione e per corporatura".
6. **Rumore preesistente, non di questo task.** Il rapporto riporta nella build la nota di deprecazione del compilatore su `StationRepairPanel` (1.20.1-forge), che c'era già e riguarda un file non toccato. È da tenere presente per la pulizia dell'output, non a carico del 1b.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff fa esattamente i file e le interfacce del brief. Tiene il telaio di oggi identico al bit e scrive un segnaposto uguale, riga per riga, alla tabella di design §4.5, provato da test che leggono le risorse vere e che, come mostrano le mutazioni, possono fallire. Restano solo note minori di manutenzione e copertura, e il rischio delle facce complanari, voluto dalla regola del piano, da guardare nel client vero del Task 1d.
