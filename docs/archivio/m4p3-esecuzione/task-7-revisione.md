### Spec Compliance

- ✅ Spec compliant. Ogni voce dell'elenco dei file ha il suo hunk; nessun extra oltre a ciò che l'incarico aggiunge (Javadoc di `PlayerRendererMixin`, docstring di `heavy.py`).
  - I tre file: rifatti da me con `python3 -I tools/art/heavy.py --out` in un clone usa e getta di `b022054`; JSON uguale byte per byte (`cmp`), due PNG uguali per `compare_png.py`, impronte `3f9fa27f174102e5`, `6de9c9050a11c682`, `084f9a230016c2fd`, cioè quelle del passo 6.
  - `HeavyGeometryTest`: tutte e tredici le prove, con i numeri del brief. Le 7365 facce non sono asserite da sole, ma seguono da 4763 toppe + 2602 doppie (`HeavyGeometryTest.java` `atlasRegionsHoldTheirOwnPatches`, con al più due facce per toppa).
  - Rosso: otto prove sul segnaposto (`task-7-prove/01`, "40 tests completed, 8 failed", i messaggi del rapporto); le altre cinque e le tre del passo 2 con il difetto nominato (`03`, `06`). Il dito è stato ripetuto sul cubo 16, perché il 15 è il palmo.
  - Due vertici scritti a mano: ricalcolati da me dal file con la regola (-rx, +ry, -rz): (-6,75; 23,25; -4,125) e (-9,25; 20,6161; 1,3394), come nel test e in RJ§2.4. Con il segno di tutte le rotazioni invertito cade solo quella prova (`03`).
  - Scatole del pilota e margini del test: uguali a `PLAYER` di `tools/art/exo.py:53-59` senza le gambe.
  - `brokenEyesAreNotRed` usa la soglia di `lamp_mask` (`tools/client/arm_measure.sh`: r>0.2, g e b < 0.45 r), sulle toppe di `pieceHelmet_*` non accese, per le due coppie. `heavyMatchesTheArtGenerator` legge le due righe di `checks.py:22-23`. `handCubes` rifiuta un cubo ruotato entro il taglio; uno ruotato che uscisse dal taglio farebbe cadere il conto di 12.
  - `check_art.sh`: le tre righe di `heavy.py` vanno dritte sullo stdout, le impronte attese sono tolte, `cmp`/`compare_png.py` contro i committati, il FAIL dice il comando per rigenerare. Rifatto da me: `OK art` in 74 s con le tre impronte. Rosso con un texel cambiato in `04` (non rifatto).
  - Telaio di oggi: `exo.py`, `exoframe.geo.json`, `exoframe*.png`, `SuitDraw`, `SuitBoneRules`, `GlowLayer` fuori dallo stat; `SuitRendererImpl` e `PlayerRendererMixin` solo Javadoc; nel diff nulla di `graphify-out/` né di `docs/memoria/`.
  - Segnaposto: ricerca in `tools`, `src`, `docs/compat.md`, `README.md`; del pesante restano solo le frasi di `tools/client/` (task seguente). Gli altri "segnaposto" sono gli oggetti degli slot, la stazione e le texture di `gen_placeholders.py`.
  - `docs/compat.md`, numeri nuovi ricontati sui file: 2672 e 2824 facce, 64 e 16 accese, 60 e 14 allo stato 3. `tools/art/README.md`: 128 texel accesi, confermato.
  - Client vero: in `05` i KO di `m4p1` sono `sagoma indossato cella finestra criteri mancino`, i sei ammessi; `oggi` (0 sbagliati) e `telecamera` OK; `cella` 588 al buio e 666 di giorno (78 di rame); riferimento su `piazzato-pesante` 20458 pixel, 0 sbagliati. `log-check.txt` vuoti. Ho guardato `piazzato-pesante`, `finestra`, `cella-giorno`, `anteprima-180`: coerenti con quanto descritto.
- ⚠️ Non verificabile dal diff: build, 514 JUnit per variante, jar e 316 test in mondo sono presi da `task-7-prove/08`, non rifatti (niente Gradle); gli scatti che non ho aperto.

### Strengths

- `HeavyGeometryTest` non ha cicli a vuoto: ogni giro è chiuso da un conto (86 ossa, 60+56 cubi ruotati, 54 copie di stato, 28 ossa destre, 1527 cubi, 4763 e 2602 toppe), e un nome che non trova nulla fa cadere `cubes(bone)` o uno di quei conti.
- La prova della mano pretende l'elenco esatto dei contatti (pezzo, cubo, profondità), non un "al più".
- Lo specchio confronta le scatole entro la tolleranza del brief invece che con una chiave arrotondata, e il motivo è scritto nel Javadoc di `twin`.
- `constantIn` toglie la copia che la seconda prova della scala avrebbe introdotto.
- Il rosso in più sul segno delle rotazioni e il confronto degli scatti con `suit_reference.py` provano più di quanto chiesto.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `src/test/java/com/toxineren/exoframes/client/SuitScaleTest.java` (`heavyMatchesTheArtGenerator`, `constantIn`): la prova può non girare proprio quando serve. `tools/art/heavy_design/checks.py` non è un ingresso dei task `test` (`build.gradle.kts:180-186`) e `org.gradle.caching=true`: un commit che cambia solo quel file può avere `test FROM-CACHE` (visto in `task-7-prove/06`, riga 109). Il difetto c'era già per `exo.py`, e `build.gradle.kts` non è fra i file di questo task: **lo decide chi coordina**. Rimedio: dichiarare i file di `tools/art/` letti dai test come `inputs.files` dei task `test`. Che succeda anche nella CI (`setup-gradle@v5`) è dedotto.
2. `src/test/java/com/toxineren/exoframes/art/GlowMaskTest.java` (`helmetPatches`): rifà il calcolo della toppa di `HeavyGeometryTest.Face.of`, con `getAsInt`, che tronca, invece di `intValueExact`; e un osso `pieceHelmet_*` senza `cubes` darebbe un `NullPointerException` senza messaggio. Oggi non accade in nessuna delle due geometrie. Basta un `has("cubes")`; la copia si può tenere finché sono due.
3. `src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java`, Javadoc di `UNLIT_COLOR`: "su una faccia verticale, come negli scatti, nessun texel fino a 0x46" ha perso il verbo. Meglio "nessun texel conta fino a 0x46".
4. `HeavyGeometryTest.leftAndRightAreMirrored`: confronta le sole scatole (come la prova che sostituisce, e come chiede il brief); che il cubo di sinistra citi le toppe specchiate di quello di destra non lo pretende nessuna prova. La grafica è fissata dal confronto con il generatore, quindi è solo copertura.

### Assessment

**Task quality:** Approved

**Reasoning:** I file del gioco sono quelli che il generatore riscrive, con le impronte approvate, e le prove nuove hanno i numeri del brief, possono cadere e sono state viste rosse. Restano rilievi minori; il primo (cache di Gradle) merita una decisione di chi coordina.
