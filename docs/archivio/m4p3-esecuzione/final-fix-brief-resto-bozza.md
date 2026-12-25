# Ultima revisione della 4p-3, seconda metà delle correzioni: tutto tranne il generatore [BOZZA: si completa con i rilievi confermati della seconda metà della revisione e con i minori dei Task 10b, 13 e 14]

I minori rimandati stanno in `/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-review-rulings.md`, con lo stesso numero. Le righe citate possono essersi spostate: si cercano le parole.

**Vincoli.** La grafica non si tocca (le tre impronte di `check_art.sh`). Nessuna soglia e nessun riquadro degli script cambia valore, salvo che una voce lo dica. I conti dei test restano [516] JUnit e [318] test in mondo per variante, salvo che una voce lo dica.

## Codice e build

1. **Minore 22, i file del repository che i test leggono** (`build.gradle.kts`, `tasks.test`). Tre prove JUnit leggono file fuori da `src/`, risalendo dalla cartella di lavoro: `SuitScaleTest` (`tools/art/exo.py`, `tools/art/heavy_design/checks.py`), `GuiMapTest` (`tools/art/gui_map.json`), `TierPaletteTest` (`docs/arte/README.md`). Gradle non lo sa, e con la cache accesa (`org.gradle.caching=true`, anche in CI) un commit che cambia solo uno di loro riusa il risultato vecchio.
   - Rimedio: in `tasks.test`, `inputs.files(...)` con i quattro file presi dalla radice (`rootProject.file`), un nome (`withPropertyName`) e il percorso relativo (`withPathSensitivity(PathSensitivity.RELATIVE)`), con un commento che dice quali prove li leggono e perché. Si controlla con `grep` che i quattro siano tutti.
   - Rosso e verde, su una variante: prova verde; poi `SUIT_SCALE = 2.9` in `tools/art/exo.py`. Prima del rimedio `test` è `FROM-CACHE` o `UP-TO-DATE` e la build passa; dopo, `test` gira e cade `SuitScaleTest`. Rimesso il valore, verde.
2. **Minore 23** (`GlowMaskTest.helmetPatches`): un osso `pieceHelmet_*` senza `cubes` darebbe un `NullPointerException` senza messaggio. Rimedio: saltare l'osso con `has("cubes")`, come fa `HeavyGeometryTest`. Le toppe con numeri non interi oggi si troncano (`getAsInt`): si leggono come in `HeavyGeometryTest.Face.of` (`intValueExact`), che le rifiuta.
3. **Minore 24** (`SuitRendererImpl`, Javadoc di `UNLIT_COLOR`): "nessun texel fino a 0x46" diventa "nessun texel conta fino a 0x46".

## Testi degli script e del README dei client

4. **Minore 26** (`tools/client/README.md`, riga di `run_checks`): "i quattro di `m4p1_shots.sh` sui log" sono cinque.
5. **Minore 28** (stesso file, sotto la tabella di `m4p1_shots.sh`): "Le misure del pesante scritte qui sono di quella variante" vale solo per i riquadri, i rapporti e i conti dei pixel; `mosso`, `bordo` e `mira` sono misurati sulle quattro. Si dice come nella testata dello script. [Dopo le corse finali la frase cambia ancora.]
6. **Minore 30** (`m4p1_shots.sh`, `m4p2_shots.sh`, `m4p3_shots.sh` e le tre voci del README): "l'interfaccia resta visibile perché lo scatto abbia più colori: `client_shot.sh` ne vuole almeno 64" fa credere che senza l'interfaccia lo scatto verrebbe rifiutato. Fuori dall'interfaccia ne ha 173 e 128: si dice che è un margine.
7. **Minori 31 e 32** (`m4p3_shots.sh`, commento di `REF_MAX`, e la riga del README sulle uscite): i pixel di arrotondamento stanno sugli spigoli "o dove due facce si incrociano" ((189;381) e (770;381)); "calcolati, con gli arrotondamenti che cadono in altro modo, al più 30" è il massimo di duecento prove a caso per vista, non un limite: "in 200 prove per vista al più 30".

8. **Minore 33** (`m4p1_shots.sh`, blocco `accovacciato` della testata, e la riga `accovacciato` del README): da dietro passa anche un pilota rimasto in piedi, se Maiusc si perde in quella sola vista, perché in piedi da dietro non si vede comunque. Lo si dice, e che la tuta china si guarda in `china-retro`.
9. **Minore 34** (`m4p1_shots.sh`, "Da guardare, non misurati", e "OK non dice che…" del README): `china-oggi` non ha uno scatto in piedi con cui confrontarlo. Si dice ciò che si vede: spada e piccone escono dal fondo degli avambracci, che coprono quasi tutti i pugni.

10. **Minore 36** (`tools/client/client_shot.sh`, commento alla riga 439 circa): la qualità di disegno che in italiano il gioco chiama "Semplice" lì è "Rapida". E `tools/client/README.md` dà le altezze degli occhi senza quella del pesante: 4,455 in piedi, 3,4925 accovacciato, 1,10 a carponi.
11. **Minore 37** (`docs/compat.md`, la voce di `SuitReach` in "Mixin" e "al bordo, su Fabric 1.20.1" in "Limiti noti e rinvii"): sul pennello dicono più del vero. Il pennello COMINCIA solo da un blocco mirato (`BrushItem.useOn`, dal clic), quindi lì gli scarti della mira valgono; mentre lo si tiene premuto `BrushItem.onUseTick` rifà il suo raggio (`calculateHitResult`) e spazzola il blocco che quello colpisce, che può essere uno senza contorno, e il server non controlla distanze [javap, 1.20.1-fabric]. Si scrive così in tutti e due i posti; "tranne il pennello" cade o si precisa.
12. **Minore 38** (`README.md` nella radice, riga 11): su Fabric 1.20.1 la portata "la dà un mixin del client": oggi sono due, quello della mira, sul client, e quello degli oggetti che rifanno un raggio loro (secchi, barche, ninfee, bottiglie), sui due lati; il pennello ne ha uno anche su Forge 1.20.1. Una frase corta, da giocatore: con il pesante anche questi oggetti arrivano lontano come la mira.

## Dalla seconda metà della revisione

### Lente `misure` (rapporto: `onda/finale-lente-misure.md`)

13. **`misure-1`, le luci di una tuta spenta al buio.** Al buio nessun controllo si accorge se le luci di una tuta spenta si disegnano a luce piena invece che con la luce del posto (`SuitRendererImpl`, la riga che sceglie `packedLight` o `FULL_BRIGHT`): il rosso arriva al più a 38 su 255 e `luci` conta da 52 in su, quindi `luci-fronte` e `luci-retro` di `m4p3_shots.sh` e `luci-buio` di `m4p2_shots.sh` dicono `ok`. Le testate e il README promettono invece di rifiutare "una tuta spenta che brilla". Nello stesso buco passano tre scatti fatti di giorno al posto di quelli al buio.
    - Rimedio: un modo nuovo di `arm_measure.sh`, `braci <scatto.png> [<LxA+X+Y>]`, uguale a `luci` ma con il rosso da 0,08 in su (20 su 255), che stampa `braci=<N> riquadro=<…>` e non `luci=`. La soglia passa come terzo argomento di `lamp_mask` (0.2 se manca), mai da una variabile che si possa ereditare dall'ambiente. Lo usano `darkness()` di `m4p3_shots.sh` per C e D, e `luci-buio` di `m4p2_shots.sh` per il solo `spento-buio`; `luci-giorno` resta com'è. L'atteso è zero.
    - Nel `--selftest` di `arm_measure.sh`: su `buio.png`, che ha già 300 pixel di (45,5,5), `braci=1400 riquadro=130x110+100+100` dove `luci` dà 1100; il conto delle "uscite note", l'elenco dei modi in testa, `usage` e il messaggio "misura sconosciuta".
    - Testi: le testate di `m4p3_shots.sh` (righe 51-54) e `m4p2_shots.sh` (riga 86); nel README le righe `luci-*` e la tabella dei modi, con la prova negativa nuova.
    - Rosso e verde: sugli scatti veri salvati, in una copia, gli script di oggi e quelli nuovi, con `M4P3_SOLO_CONTROLLI=1` e `M4P2_SOLO_CONTROLLI=1`. Verde sugli scatti giusti delle quattro varianti (`…/corse/finali/`). Rosso, una volta, nel client vero su 1.21.1-neoforge: `m4p3_shots.sh` con quella riga di `SuitRendererImpl` cambiata in luce piena (difetto usa e getta, mai committato), attesi `KO luci-fronte` e `KO luci-retro` con lo script nuovo e cinque `ok` con quello vecchio sugli stessi scatti.
14. **Minore 13** (`client_shot.sh`, prima di `check_log.py`): se il file del giocatore non si salva il gioco scrive solo `Failed to save player data for <nome>`, senza nominare la mod, e la corsa dice OK. Rimedio: dopo il secondo d'attesa si cerca quella riga nel log del server (`$out/gradle-server.log`) e la corsa fallisce, con un messaggio che dice quale log aprire. La riga non c'è in nessuno dei 2605 log salvati: si riconta. Rosso con un log di prova in cui la si aggiunge. Con lei cambiano `tools/client/README.md` ("La chiusura", che oggi dice il contrario) e il design §13 (la voce sui tre difetti degli script). La riga di `docs/memoria/trappole.md` la cambia chi coordina.
15. **Minore 14** (stesso punto): il messaggio "dopo gli scatti il server non risponde o non riesce a salvare il mondo" dice dove guardare, come gli altri: "(risposta in $out/rcon.log, log del server in $out/gradle-server.log)".

### Lenti `portata` e `requisiti`

[rilievi confermati]

### Revisione del Task 13 e ri-revisione del generatore

[minori, se ce ne sono]

## Alla fine

I comandi di fine task del piano: [build, JUnit, `check_jars.sh`, test in mondo sulle quattro varianti, perché le voci 1-3 toccano `build.gradle.kts` e `src/`], `check_sources.sh`, `check_data.sh`, `check_art.sh`, le autoprove degli script toccati, e i soli controlli delle tre sequenze su una COPIA degli scatti salvati se una voce tocca il codice di uno script.
