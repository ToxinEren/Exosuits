# Strumenti dell'arte e CI: ricognizione per la 4p-3

Stato descritto: ramo `m4p2-banco`, commit `fb45ad6` (24/12). Percorsi relativi al repository; quelli Java che cominciano da `client/`, `compat/` sono relativi al package della mod, i test a `src/test/java/com/toxineren/exoframes/`. `G:n` = riga n di `strumenti/genera.py` del pacchetto, `C:n` = `strumenti/controlla_giunzioni.py`, `V:n` = `strumenti/verifica.py`. "Design" = `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`. "Grafica vera" = geometria, atlante e maschera del pacchetto.

Marche: [letto] con file:riga, [misurato] con il modo, [bytecode], [calcolato] con il conto, [dedotto]. `generatore.md` e `codice.md` sono gli altri rapporti di questa cartella. I tempi "locali" sono secondi di CPU, un programma alla volta sotto `nice -n 19`, Python 3.13.18, numpy 2.5.3, x86-64 a 2,1 GHz, macchina carica. Nulla è stato cambiato nel repository e nel pacchetto: ogni prova gira su copie nella cartella di lavoro `m4p3/strumenti` dello scratchpad.

## 0. I fatti che decidono

1. Il passo del pesante in `tools/check_art.sh` è già generico (tre file, un comando, `cmp` per il JSON e `compare_png.py` per le PNG): il generatore vero ci entra cambiando il nome dello script (§3.4).
2. Il generatore del pacchetto, eseguito con numpy 2.5.3 e la cella spenta, ridà i suoi sette file byte per byte. Dipende dalla CPU in un punto solo, il prodotto di matrici dell'ombra: senza FMA cambiano 4 texel, e si toglie. Costa 18-24 s, quasi tutti di ombra dipinta; scartando i cubi lontani ne costa 8, con gli stessi pixel (§3.1, §3.2). I tempi dipendono dal carico della macchina: 22-26 e 6,6 in `generatore.md`, 15-18 e 5,6 rimisurati; il rapporto, circa un terzo, è sempre lo stesso.
3. `check_art.sh` oggi costa 49-90 s in CI, su 272-400 s di tutto il job. Con il generatore, i suoi controlli e le prove negative: circa +11-20 s con l'ombra veloce, +17-37 con quella del pacchetto (§3.6).
4. Si cancella lo script del segnaposto, si riscrivono il suo test e 3 uscite, si correggono righe in 17 file, più la memoria di chi coordina (§2).
5. Con la grafica vera cadono otto delle nove prove del test del segnaposto: quasi tutte perché il disegno è un altro, una (lo specchio delle braccia) per un arrotondamento di 0,0001 (§2.4).
6. Il controllo dei nomi oggi trova 0 righe in `tools/` e in `src/main/resources*`: può entrare come primo compito, prima del generatore (§4).
7. Il visore di oggi mostra i texel accesi 1,4-1,6 volte più chiari del gioco, non ha la camera del gioco, non ha il buio né le luci spente. Con 39 righe li ha tutti, e la sagoma coincide con il gioco a 2 pixel su 25.822, uguali sulle quattro varianti (§5).
8. I job delle anteprime dell'11/12 sono ricostruiti: stessa immagine a 0-79 pixel su un milione, fuori dalla cella (§5.6, appendice B).
9. Gli occhi sono 5 texel per stato, 20 in tutto: cambiarne il colore non tocca nessun altro texel e non cambia la forma della maschera. Un rosso (255, 40, 28) nel gioco si vede (186, 29, 20) (§3.3).
10. La misura `luci` di `arm_measure.sh` sulla grafica vera conta di giorno anche 58-64 pixel di anelli arancioni dipinti, accesa o spenta che sia la tuta: sul telaio di oggi e sul segnaposto non succede. Il controllo `cella` di `m4p1_shots.sh`, così com'è, fallirebbe sulla grafica giusta (§2.6, §5.5).

## 1. Gli strumenti come sono oggi

### 1.1 I moduli di `tools/art/`

| File (righe) | Che cosa dà | Che cosa prende |
|---|---|---|
| `exo.py` (513) | `TOP_BONES` :22-29, `FACES` :31, `SUIT_SCALE` 1,65 :39, `PILOT_LIFT_PX` :40, limiti :44-47, `PILOT` con i margini 0,5 e 0,25 :53-62, `DENSITY` 2 :76, `ATLAS_SIZE` 512 :77, `ATLAS_REGIONS` :78-85, `face_frame` :108-130, `mirror_name` :139-145, `Box` :160, `Model` :198 (`sym` :255, `pack` :305, `check` :348, `to_geo` :414), `dumps_json` :470-489, `write_png` :492-507, `write_text` :510-513 | nulla della mod |
| `paint.py` (664) | `HashRng` :50-80, `paint_model` :513, `wear` :436, `check_fine` :615, `check_wear` :648 | `exo` |
| `designs/` (4 file) | `load_all`: `frame.py` (telaio), `scrap.py` (pezzi Rottame) | `exo.piece` |
| `build.py` (79) | i quattro file del telaio di oggi; `build_model` :35, `main` :43-75; i controlli prima di scrivere, uscita 1 senza file | `exo`, `paint`, `designs` |
| `heavy_placeholder.py` (383) | i tre file del segnaposto; `child_bones` :173, `geometry` :328-349, `textures` :352-363, `main` :366-379 | da `exo` solo `FACES, TOP_BONES, dumps_json, mirror_name, write_png, write_text` :37 |
| `pixel.py` (229) | `Canvas`, `sprite`, `RAMPS` per stazione e interfaccia | `HashRng` |
| `bench.py`, `station.py`, `station_designs/` | stazione | `exo` (solo gli scrittori), `pixel` |
| `gui.py`, `gui_layout.py`, `gui_officina.py` | schermata, HUD, vignetta, icona del kit | `exo` (solo gli scrittori), `pixel` |
| `selftest.py` (779) | 31 prove negative, numerate 1a, 1b, 1c e 2-29; `CASES` :69, `case` :76, `run` :84, `main` :761-775 | `paint`, `build.build_model`, `exo.Model` in testa :63-66; i moduli dell'interfaccia dentro la prova |
| `compare_png.py` (74) | uscita 0 uguali, 1 diverse, 2 errore: elenco dei blocchi, IHDR, byte filtrati decompressi | solo libreria standard |
| `swing.py` (152) | arti in movimento del telaio di oggi, non è un controllo | `build`, `exo` |

Fatti che contano per un secondo generatore [letto]:
- `exo.Model` non conosce rotazioni né perni dei cubi, ha una scala e un sollevamento fissi, un atlante fisso; `Model.check` :348-406 ragiona solo su scatole dritte.
- `compare_png.py` confronta i byte **filtrati**, non i pixel: due PNG con gli stessi pixel e filtri di riga diversi risultano diverse. Va bene fra uscite di `write_png` (filtro 0), non contro l'atlante del pacchetto (§3.3).
- `build.py`, `selftest.py` e `compare_png.py` si chiamano senza `-I`; `heavy_placeholder.py` e `gen_placeholders.py` con `-I`. Con `-I` la cartella dello script non è in `sys.path`: per questo `heavy_placeholder.py:35` la inserisce da sé.
- Commenti e messaggi di `tools/art` sono tutti in italiano, ASCII con l'apostrofo al posto dell'accento (21 caratteri fuori in 2 file su 21, 20 dei quali in `heavy_placeholder.py`), righe entro 120 [misurato].

### 1.2 `tools/check_art.sh`, passo per passo

| Passo | Righe | Che cosa fa | Tempo locale (s CPU) |
|---|---|---|---|
| Preparazione | :24-29 | elenco dei quattro file, `mktemp -d`, `trap` | 0 |
| Prove negative | :31-36 | `selftest.py`: 31 prove | 42,8 |
| Telaio di oggi | :38-59 | `build.py --out "$tmp"`, poi `cmp` o `compare_png.py` | 41,0 |
| **Pesante** | :61-84 | `heavy_files` :64, `heavy_regen` :65, comando :66, confronto :71-84 | 0,30 + 0,08 |
| Stazione | :86-125 | `station.py --direction officina`, confronto, "nessun file in più" :116-125 | 0,69 |
| Interfaccia | :127-170 | `gui.py --kit --map-json`, confronto, "nessun file in più" :154-162, mappa :163-170 | 0,34 |
| Segnaposto degli oggetti | :172-194 | `gen_placeholders.py` (19 PNG) | 0,06 |
| Esito | :196 | `OK art` | |

`compare_png.py` costa 0,03-0,04 s a file. Le prove del selftest più care costruiscono la tuta intera: 1a 4,4, 1b 5,1, 1c 3,4, 2 4,5, 3 4,9, 7 5,6, 10 6,0; le altre meno di 1,6 [misurato, ogni prova da sola]. Per `geo/` e `textures/entity/` **non** c'è la regola "nessun file in più" che c'è per stazione e interfaccia [letto].

### 1.3 `.github/workflows/build.yml`

- Un job su Ubuntu. Passi: JUnit :18-19, jar :20-21, test in mondo :22-25, `check_sources.sh` :26-27, `setup-python` **3.12** :30-32, `pip install -r tools/art/requirements.txt` (solo `numpy==2.5.3`) :33-34, `check_art.sh` :35-36, `check_data.sh` :37-38, `check_jars.sh` :39-40 [letto]. L'arte la toccano `setup-python`, `pip` e `check_art.sh`. Niente Pillow, niente Node: il visore non gira in CI.
- Tempi [misurato, sei esecuzioni verdi del 24/12]: `check_art.sh` 49, 73, 71, 90, 66, 66 s; `pip` 2-5; `check_sources.sh` 0; `check_data.sh` 0-1; `check_jars.sh` 2; JUnit 68-102; jar 23-33; test in mondo 104-149; job intero 272, 351, 341, 400, 308, 312. Il rapporto CI su locale per `check_art.sh` è 0,57-1,05 [calcolato: 49-90 su 85,8].

### 1.4 Regole sui file Python

`tools/check_sources.sh` (128 righe) non ne ha: le regole 1-8 leggono solo `src/main/java` e `src/test/java`, non usa Python e gira prima di `setup-python` [letto]. Non cerca nomi. `tools/check_jar_privacy.py` guarda nei jar finali percorsi locali, e-mail, blocchi di testo delle PNG, commenti degli OGG, autore degli NBT e le parole di una variabile d'ambiente, non i nomi di terzi [letto]. `tools/check_jars.sh` non nomina i file del pesante: li provano i JUnit dal classpath. Le convenzioni dei file Python sono quindi solo quelle di fatto di §1.1.

## 2. Che cosa toglie o sostituisce la 4p-3

### 2.1 File interi

| File | Che cosa succede |
|---|---|
| `tools/art/heavy_placeholder.py` (383 righe) | si cancella |
| test `art/HeavyPlaceholderGeometryTest.java` (circa 810 righe) | diventa `HeavyGeometryTest`: tiene le regole che restano vere e prende quelle della grafica vera (§2.4, §2.5) |
| `src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json` (157.468 byte, 86 ossa, 287 cubi) | riscritto dal generatore vero: circa 712 KB, 86 ossa, 1527 cubi [misurato] |
| `.../textures/entity/exoframe_heavy.png` (4.201 byte) | riscritto: circa 264 KB [misurato] |
| `.../textures/entity/exoframe_heavy_glowmask.png` (4.168 byte) | riscritto: circa 4,3 KB [misurato] |

I percorsi e l'identificatore `geometry.exoframe_heavy` non cambiano: `SuitModel.java:13,28,32`, `SuitRendererImpl.java:95`, `BuildLook.java:43-44`, `FirstPersonArm.java:25,155,185`, `PilotPose.java:25,204` restano come sono [letto].

**Da non confondere**: gli oggetti "segnaposto" degli slot armatura (`frame/Placeholders.java`, `content/ModItems.java:25,60`, `exoframe_heavy_torso`, l'icona `heavy_exoframe.png` di `tools/gen_placeholders.py`) non c'entrano e restano.

### 2.2 Righe che nominano il segnaposto della grafica o dipendono da lui [letto, righe valide a `fb45ad6`]

| File | Righe | Che cosa cambia |
|---|---|---|
| `tools/check_art.sh` | :7-8 (testata), :61-63 (commento), :65 (`heavy_regen`), :66 (comando), :68 (messaggio) | il nome dello script; `heavy_files` :64 e il confronto :71-84 restano |
| `tools/README.md` | :3-4, :16, :67-69 ("per ora un segnaposto") | script e parole; :14, :26-28, :47, :54-59 parlano d'altro e restano |
| `compat/impl/client/SuitRendererImpl.java` | :231-234, Javadoc di `UNLIT_COLOR` (il rosso (214, 36, 24) della cella, la soglia 0,24) | i numeri della maschera vera, che ha rossi fino a 239; il codice no (§5.5) |
| `tools/art/README.md` | sezione :359-390, nome a :364, :383, :385, :389 | sostituita dalla sezione vera (§3.7) |
| `README.md` | :11 ("disegnato per ora con un segnaposto a scatole grigie"), :31 (comando e "finché la sua grafica non arriva con la parte 4p-3") | riscrivere le due frasi; i gruppi di `check_art.sh` restano cinque |
| test `art/GlowMaskTest.java` | :19, :37 (coppia e comando di rigenerazione) | il comando |
| test `client/PilotPoseTest.java` | :38-39 (`HEAVY_GEO`), :43, :49 (taglio della mano 14,25), :199-202 | solo i commenti: la mano vera ha gli stessi 12 cubi, y massima ≤ 14,25 [misurato] |
| test `client/FirstPersonArmTest.java` | :49, :66 | solo i commenti |
| test `client/HudLayoutTest.java` | :71, :125, :486 | i numeri del braccio in prima persona, se la rimisura li cambia |
| test `art/ExoframeGeometryTest.java` | nessuna, se il pesante ha il suo test (§2.5) | resta la guardia del telaio di oggi |
| `tools/client/m4p1_shots.sh` | commenti :6-7, :176, :180, :189, :192, :201, :293, :349-350, :407-409, :417-419; soglie :352-420 | §2.6 |
| `tools/client/m4p2_shots.sh` | soglie :169-190 | §2.6 |
| `tools/client/README.md` | :242, :246, :248-252, :265 | gli stessi numeri e i nomi dei test |
| `docs/compat.md` | :209 ("il segnaposto di design exoframe pesante §4.5"), :210 ("che nel segnaposto accende la sola faccia dietro della cella") | riscrivere; :216 resta vero; :217 (2672 facce, 64 con texel accesi) vale per il telaio di oggi, il pesante vero ne ha 2824 e 16 (`codice.md` §4.3) |
| `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` | :44, :60, :64 (nomi dei test), :198-211 (passo 14, le strisce), :225, :236 | nota in testa: la grafica è cambiata, il passo 14 non vale più (regola in `docs/memoria/come-si-fa.md:155`) |
| `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md` | :22, :29, :237 | come sopra |
| `docs/arte/README.md` | nessuna riga sul pesante | sezione nuova (§6) |
| `docs/memoria/regole.md` | :143-149 | il comando dei nomi chiama lo script nuovo (§4) |
| memoria di chi coordina | la voce "Che cosa dà" di `LEGGIMI.md`, la riga della 4p-1 in `mappa.md`, la voce "Facce complanari" di `trappole.md` (le righe si spostano a ogni aggiornamento) | storia: si aggiorna solo lo stato |

Storici, da non toccare: il piano `docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md` e il design §4.5.

### 2.3 Che cosa del segnaposto serve ancora

- `child_bones()` (`heavy_placeholder.py:173`) scrive le 86 ossa con i nomi, i genitori, i perni e l'ordine della mod. La geometria vera ha le stesse ossa nello stesso ordine [misurato], quindi il controllo "ossa contro `geo/exoframe.geo.json`" (design §4.1, punto 7) si fa leggendo quel JSON, non copiando la funzione.
- La cella del segnaposto ha un colore solo, (200, 30, 20) :153-156; quella vera ha 84 colori: R 159-239, G 24-73, B 14-35 (design §10.1). Ogni prova che cerca quel colore esatto va riscritta con un intervallo.

### 2.4 Le regole di `HeavyPlaceholderGeometryTest` sulla grafica vera [misurato, le stesse regole riscritte in Python]

| Regola (riga del test) | Grafica vera | Che cosa farne |
|---|---|---|
| 86 ossa, nomi, genitori, perni, ordine; nessun osso ruotato (:232) | passa | tenere |
| nessun cubo ruotato | **no**: 116 su 1527; nel telaio in `frameBody`, braccia, gambe | ammessi nel pesante, ognuno su un asse solo e con il suo perno (passa) |
| atlante 1024, UV dentro (:246) | passa su 7365 facce | tenere |
| copie dei quattro stati uguali, UV comprese (:278) | **no** per gli UV, spostati di 192 righe per stato; origine, misura, perno e rotazione uguali | confrontare solo la forma, e gli UV a meno di 192·stato |
| sinistra specchio della destra (:299) | **no** in `frameRightArm`, 2 cubi ruotati per braccio (perni (4,3125, 20,75, −3,125) e (5,325, 21,2, −3,125)): 0,0001 di differenza, perché il pacchetto arrotonda dopo lo specchio; 12 facce su 2094 | tolleranza 0,001 su origine, misura, perno, rotazione |
| ingombri del design §4.5 (:337) | **no** com'è scritta, perché ignora le rotazioni (le scatole scendono a y −0,82); con le rotazioni applicate passa, scarto 0,0004: armato x ±9,5, y 0..28, z −5..4,75; nudo y 0..26,75, z −4..4,75 | tenere, con le rotazioni e tolleranza 0,001; cade "le scatole riempiono tutto" |
| cubo della cella e sua faccia a (357, 25), 14x6 (:387) | passa; spenta nella maschera del pacchetto | il generatore della mod la accende |
| nulla dietro la cella | **no**: le sei lamelle di `frameBody` | al suo posto: solo le sei lamelle, 43% coperto |
| 12 cubi della mano con y massima ≤ 14,25 (:430) | passa | tenere |
| nessun cubo dei pezzi entra nella mano | **no**: un cubo di `pieceRightArm_s0..3_p2` (x −8,5..−5,75, y 12,75..13,75, z −1,75..−1,5) | togliere la regola, o nominare quel cubo |
| avambraccio non più largo di quello vero (:479) | passa | la regola cade: è quello vero |
| pezzi sotto il gomito non oltre z −2 | **no**: 8 cubi `_n` per lato, 4 fino a z −2,75 e 4 fino a −2,25 | cade; decide `ARM_RECT` (design §10.4) |
| abitacolo vuoto (:519) | cubi dritti: passa. **No** per i ruotati: `pieceTorso_s0..3_p2` 11 e 12 entrano di 0,147 px negli angoli in alto; il pilota resta libero (§3.5) | il controllo del pilota libero, con le quattro scatole e i margini: con il soffitto a 22,75 un test che confronta gli ingombri segnala gli stessi 4 cubi per stato, che a quell'altezza non entrano (controlli §2.6) |
| finestra del telaio libera; un solo cubo `p1` la chiude | **no** tutte e due: 4 sbarre; più lastre | al loro posto i raggi del controllo delle giunzioni (§3.5) |
| fasce dell'atlante, un rettangolo per faccia o per coppia specchiata, nessuna sovrapposizione | passa: telaio 0-223, decalcomanie 224-255, stati da 256 a passi di 192; 191.483 texel usati (191.091 opachi e i 392 trasparenti delle due decalcomanie), 0 opachi fuori | tenere, con le fasce del telaio di oggi moltiplicate per 2 |
| decalcomanie: una scatola piatta trasparente | passa | tenere |
| griglia dei quarti per i cubi dritti | passa; al più 4 decimali ovunque | tenere |
| `GlowMaskTest` | passa: 44 accesi = 26 nel telaio + 5, 5, 5, 3 negli stati | tenere |

Otto ossa sono vuote, le `piece{Right,Left}Leg_s0..3_n` [misurato]: un test che pretende scatole in ogni osso fallisce.

La regola di `paint.check_wear` (ogni zona di ogni pezzo più scura a ogni stato) passa anche sulla grafica vera, 11 zone su 11, e schiarendo lo stato 2 di una zona dà un problema, per ognuna delle 11 [rimisurato con l'atlante del passo 5]: entra nei controlli senza cambiare la grafica. **È la regola che si riusa, non la chiamata**: la funzione legge `model.boxes`, `bone.state`, `bone.name`, `mirror_of` e `faces` come dizionario, che i cubi del pacchetto non hanno (`AttributeError: 'Cube' object has no attribute 'bone'`), e lì gli stati non sono cubi, sono le stesse facce 192 righe più giù. Serve un adattatore di una decina di righe (un sostituto per cubo e per stato), o la regola riscritta in `heavy_design`.

### 2.5 Dove vanno le regole dei test

Due strade per "i test della geometria per corporatura" (design §6.3):
- **un test solo del pesante**, `HeavyGeometryTest`, dal segnaposto con le regole di §2.4. `ExoframeGeometryTest` non si tocca: vieta i cubi ruotati, vuole l'atlante a 512 e lo specchio a chiave esatta, tutto giusto per il telaio di oggi. Da lui il pesante copia tre regole che il segnaposto non ha: le fasce dell'atlante (:274, raddoppiate), i rettangoli senza sovrapposizioni, le decalcomanie (:328);
- **`ExoframeGeometryTest` a parametri**: percorso, identificatore, limiti con le rotazioni, cubi ruotati ammessi, lato dell'atlante, fattore delle fasce, tolleranza dello specchio. Toccherebbe :118, :137, :181, :274, :328, :358, :396.

La prima è più piccola e non allenta la guardia del telaio di oggi. Le regole con i numeri sono in `codice.md` §2.4, compresi i due vertici scritti a mano che fissano il segno degli angoli: gli ingombri non lo provano, perché con i segni invertiti sono gli stessi.

### 2.6 Soglie delle sequenze: che cosa ci si aspetta

Il visore con la camera e la luce del gioco (§5) dà i numeri prima del client. Sulla grafica vera con la cella accesa e gli occhi rossi, 960x540 [misurato nel visore]:

| Soglia | Oggi, sul segnaposto | Attesa sulla grafica vera |
|---|---|---|
| `SIL_RECT` (`m4p1_shots.sh:352`) | 154x226+403+120, 25.822 pixel | armato 152x224+404+123, 20.458; nudo 138x211+411+132, 15.384 |
| `CELL_RECT` 66x28+447+221 e `CELL_MIN` 300 (`m4p1_shots.sh:364,368`, `m4p2_shots.sh:169-170`) | 600 pixel in 50x12+455+229 | 584 (586 rifacendo il conto con un altro disegnatore) in 50x20+455+229, armato e nudo, giorno e buio; spento 0. `CELL_MIN` regge, ma con la regola della metà arrotondata per difetto alla decina diventa 290. Il riquadro tiene **senza margine** (l'ultima riga accesa, 248, è la sua ultima): con 8 pixel per lato come oggi diventa 66x36+447+221 |
| `cella`, giorno contro buio (`m4p1_shots.sh:728-742`) | 600 e 600, scarto ammesso un ventesimo | **fallirebbe**: 648 di giorno (584 + 64 pixel di anelli arancioni; 72 con un altro disegnatore, 78 in `prove.md`: sono colori a ridosso della soglia) contro 584 al buio, scarto almeno 64 contro 32-33 ammessi. `luci` di giorno va contata dentro `CELL_RECT` |
| `PREVIEW_RECT`, `PREVIEW_MIN` 3410, `ROT_MIN` 4970 (`m4p2_shots.sh:182-190`) | misurate nel client | da rimisurare nel client: il visore non disegna la schermata |
| `ARM_RECT` 249x170+670+370 (`m4p1_shots.sh:420`) | segnaposto | 231x170+670+370, misura dello spike 4 sulla geometria vera (design §10.4) |
| `WORN_RECT`, `WINDOW_RECT`, `PILOT_MIN`, `CONTROL_MIN` | misurate | da rimisurare: la tuta indossata ondeggia e il pilota ha la skin del gioco |

## 3. Come si innesta un secondo generatore

### 3.1 `genera.py` in numeri

1943 righe (la più lunga è 122), 70 fra funzioni e classi, 231 commenti, 5 `assert`, 0 caratteri non ASCII [misurato]. I nomi dei cubi scritti a mano in italiano: 151 testi diversi dopo `name="`, cioè 148 nomi, il prefisso `elmo ` (:342) e i **due nomi di ossa** delle decalcomanie (:772, :776), che non si traducono; più 24 formati con numeri o sigle (`botte {y0}`, `dito {i} alto`, `tallone {tag} riempimento`…) e 4 nomi passati a `disco_x` (`disco anca`, `disco gomito`, `ruota ginocchio`, `snodo caviglia`). Nel modello diventano 298 nomi diversi, senza contare l'asterisco dei gemelli [rimisurato]. Importa `json, math, os, sys, numpy, PIL` (G:25-31). Scrive solo con `open(p, "w")` (G:1143) e `Image.save` (G:1903-1906); niente rete, processi, `eval` [letto tutto].

| Parte | Righe | CPU |
|---|---|---|
| costanti, `Cube`, specchi, primitive (`B`, `RB`, `rod_*`, `disco_x`, `slab`, `rbox`, `fetta`) | G:39-288 | 0 |
| `build` (477 righe: i cubi) | G:302-778 | 0,01 |
| `cull` e facce coperte | G:787-829 | 0,01 |
| facce sovrapposte: `zfight_ruotati` :915, `zfight_stessa_rotazione` :942, `zfight_report` :969 | G:832-1013 | 1,3 |
| `pack` (a scaffali: telaio, decalcomanie, uno stato ripetuto quattro volte) | G:1019-1070 | 0 |
| JSON: `num` :1085, `cube_json`, `bones`, `write_geo` :1129 | G:1073-1145 | 0,1 |
| pittura: `base_face` :1195, `feat` :1299 (316 righe), `bake_ao` :1667, `paint_cube_face` :1713, `tono` :1759, `paint` :1778 | G:1149-1804 | **19,6**, il 96% in `bake_ao` |
| usura `wear` :1830, `WEAR` | G:1807-1893 | 0,12 |
| PNG, tinte (`TINTS` :1897-1900), `main` :1909-1939 | G:1896-1943 | resto |

Totale 24,0 s con le uscite del pacchetto (tre geometrie, quattro PNG); 18,0 con la sola geometria completa e gli scrittori della mod, a macchina meno carica [misurato]. 576 cubi in memoria, 381 disegnati e 195 specchiati; nel file 1527 con le copie degli stati.

Che cosa manca per la mod [letto]:
- `CUBES` è una lista globale che `build`, `cull` e `pack` modificano: una prova negativa non può iniettare un difetto in un modello nuovo. Serve `build()` che restituisce un modello.
- Le verifiche sono `assert`: spariscono con `-O` e danno una traccia invece di un messaggio.
- `main` stampa le facce sovrapposte e **scrive lo stesso**.
- Nessun `--out`; identificatore `geometry.exoframe_pesante`; i nomi di file del pacchetto.
- Pillow (che la CI non ha) per scrivere le PNG.
- `ORIG` (G:35) mai usata; `ROTAZIONI`, `SCALA`, `OCCHI_LUMINOSI`, `CELLA_ROSSA` (G:39-42) da ridurre a costanti (design §4.1, punto 8).
- Righe con nomi di terzi: G:3, 308, 314, 321, 335, 369, 504, 732, 1234, 1528, 1755; C:260, 290, 311, 384; `verifica.py` 0 [misurato con l'elenco]. Commenti che dicono a che cosa somiglia una parte o rimandano alle tavole, che **l'elenco dei nomi non trova**: G:9, 14, 37, 40, 41, 291-293, 369, 460, 478, 558, 582, 585, 598, 613, 639, 663, 682, 717, 769, 771, 1481, 1725, 1736, 1753, 1801; C:2, 114, 387-388, 393, 503-504; V:2, 30, 36, 44, 107, 109, 113 [letto].

### 3.2 È ripetibile

- Eseguito sulla copia con numpy 2.5.3 e la cella spenta, i sette file escono **uguali byte per byte** a quelli del pacchetto [misurato, sha256].
- **Una dipendenza dalla CPU, e si toglie.** `bake_ao` usa il prodotto di matrici di numpy (`@`, G:1694-1695, :1708) e `np.linalg.norm` (G:1691), cioè la libreria BLAS, che sceglie il suo codice secondo il processore. Con un nucleo senza FMA, l'istruzione che moltiplica e somma con un arrotondamento solo (`OPENBLAS_CORETYPE=Nehalem`), cambiano 4 texel, righe 317, 509, 701 e 893 alla colonna 873, per esempio 149 → 137 [misurato]. Scritto per componenti e con `math.sqrt`, l'atlante è lo stesso con tre nuclei (quello di qui, Haswell, Nehalem) e differisce dal pacchetto solo in quei 4 texel [misurato].
- Le istruzioni che sceglie numpy da sé non contano: con AVX512 spente, o con tutto dal livello AVX2 in su spento (`NPY_DISABLE_CPU_FEATURES`), cambiano le ultime cifre in virgola mobile, ma l'atlante e la maschera a 8 bit no: 0 texel [misurato].
- **L'ombra si accorcia senza cambiare un pixel.** Se per ogni faccia si scartano i cubi più lontani della lunghezza dei raggi (`AO_RAGGIO`), la pittura scende da 16,6-21,6 a 6,2-6,4 s e tutto il generatore a 8,0, con gli stessi pixel della versione per componenti [misurato].
- Il flusso del caso è `np.random.default_rng(1234)`: una sola sequenza per tutta la pittura e l'usura (G:1779, G:1830-1893). numpy non garantisce la stessa sequenza fra versioni (testo della classe `Generator`): ogni cambio di `requirements.txt` va seguito dal confronto dell'atlante.
- **Le 84 estrazioni della cella**: la prima è all'uscita 11.019 del flusso; `np.random.PCG64(1234).advance(11019)` dà proprio quello stato [misurato]. Ci si arriva in 1,0 s: è un controllo economico di "il flusso fino alla cella è quello del pacchetto" (design §10.1).
- Accendere la cella cambia 84 texel, tutti in x 357-370, y 25-30, e porta la maschera da 44 a 128 [misurato].
- La geometria non dipende dal caso: bastano 0,02 s per rifarla [misurato].

### 3.3 Occhi rossi e scrittori della mod

**Occhi** [misurato, sulla copia]: tre facce di `pieceHelmet_s*_n`, a (346, 322) 2x1, (348, 322) 2x1, (409, 322) 1x1, più le specchiate: 5 texel per stato. Sono alte un texel, quindi il secondo colore, G:1722-1723 (la riga in basso), non si usa mai. Dipinti di (255, 40, 28): cambiano 20 texel in tutto, 0 fuori dagli occhi, e la maschera ha gli stessi texel accesi. La maschera porta i colori dell'atlante, quindi vi cambiano di colore i 18 texel accesi. L'usura li scurisce: (255, 40, 28), (232, 36, 25), (209, 33, 23), e nello stato 3 tre accesi a (179, 28, 20) e due spenti a (81, 13, 9). Nel gioco le facce verso nord o sud si vedono al 73% (§5.3): il rosso della prova diventa (186, 29, 20), quello delle spie (230, 50, 30) diventerebbe (168, 37, 22), quello della mod `PAL['red']` (214, 36, 24, `tools/art/paint.py:43`) (156, 26, 18) [calcolato]; la cella (200, 30, 20) diventa (146, 22, 15) su 1.21.1 [misurato] e (145, 22, 15) su 1.20.1 [letto negli scatti]. **Scelti dopo**: (255, 40, 32) e, nello stato 3, i due spenti a (48, 18, 14) (design §14.4): nell'atlante (255, 40, 32), (232, 36, 29), (209, 33, 26), (179, 28, 22); a schermo, di fronte, (186, 29, 23) [ricalcolato]. Stanno sull'osso `_n`, che non si tinge: i colori dei pezzi non li toccano [letto, `SuitRendererImpl.java:192`].

**Scrittori** [misurato]:

| File | Pacchetto | Con `exo.dumps_json` e `exo.write_png` |
|---|---|---|
| geometria | 1.367.062 byte (`indent=1`) | 711.705 (16.923 righe, la più lunga 121; 47.972 compressi) cambiando il solo identificatore; uguale dopo la rilettura. Con i limiti e gli 8 `cubes: []` della mod il file è di 711.806 byte |
| atlante | 297.372 | 264.466, stessi pixel |
| maschera | 4.356 | 4.283, stessi pixel |

`compare_png.py` dice **diverse** le due versioni dell'atlante, perché il pacchetto usa filtri di riga (711 righe senza filtro, 51, 27 e 235 con i filtri 1, 2 e 4): il confronto "texel per texel" del cancello (design §6.3) va fatto sui pixel decodificati, o sulla loro impronta SHA-256 (byte RGBA 1024x1024: atlante del pacchetto `5caac925c04597d7…`, maschera `a180d51b711839c5…` [misurato]). Nella CI il confronto resta quello di oggi, fra due uscite di `write_png`.

### 3.4 L'innesto proposto

```
tools/art/heavy.py          ingresso: --out <dir>, obbligatorio (design §14.2); uscite 0, 1 (controlli falliti, nessun file), 2 (argomenti)
tools/art/heavy_design/     package, come designs/ e station_designs/
    cubi e specchi, facce sepolte e sovrapposte, atlante, esportazione, materiali, dettagli, ombra, pittura, usura
    checks.py               i controlli, un messaggio per problema
```

- È la forma della stazione (`station.py` e `station_designs/`). In un package `heavy_design.paint` e `paint` convivono; una cartella messa in `sys.path` farebbe prendere un `paint` o un `build` per l'altro. La divisione in moduli, con le righe di ognuno, è in `generatore.md` §10.2.
- Contratto: `build() -> model` nuovo ogni volta, perché le prove negative ci iniettano il difetto; `check(model) -> [str]`; `paint(model) -> (atlante, maschera)`.
- `python3 -I` non mette la cartella dello script in `sys.path`: `heavy.py` la inserisce da sé, come `heavy_placeholder.py:35`.
- Da `exo.py` prende solo `TOP_BONES`, `FACES`, `mirror_name`, `dumps_json`, `write_png`, `write_text`. `exo.py` non cambia, quindi il telaio di oggi non cambia di un byte.
- Ordine di `main`: costruire, controllare la geometria, impacchettare, dipingere, controllare la pittura, scrivere. I controlli prima della pittura fanno fallire in meno di 5 s.
- Uscite, relative a `--out` (obbligatorio, senza valore predefinito: design §14.2): `geo/exoframe_heavy.geo.json`, `textures/entity/exoframe_heavy.png`, `textures/entity/exoframe_heavy_glowmask.png`; identificatore `geometry.exoframe_heavy`. `visible_bounds*`: i valori del segnaposto (4, 6, [0, 3, 0]) coprono la tuta alta 4,92 blocchi, quelli del pacchetto (3, 3, [0, 1,25, 0]) arrivano a 2,75; il gioco non li legge, stanno solo nella classe grezza `ModelProperties` di GeckoLib, nelle due versioni [bytecode].
- In `check_art.sh` cambiano otto righe: il comando :66, il testo per rigenerare :65, il messaggio :68 e i commenti :7-8, :61-63. Il resto del passo è già quello giusto: scrive in `$tmp/heavy`, poi confronta i tre file con quelli committati, `cmp` per il JSON (:80) e `compare_png.py` per le PNG (:76).
- (Superato: il sì è arrivato il 24/12 alle 18:56 UTC.) **Prima del sì del proprietario agli occhi rossi** i tre file del gioco non cambiano, e il generatore può entrare lo stesso: un passo in più di `check_art.sh` lo esegue in un'altra sottocartella e pretende uscita 0, mentre il segnaposto si confronta come oggi. `heavy.py` stampa l'impronta dei pixel, come `build.py:75` stampa le sue misure: la prima corsa in CI dice già se l'atlante è lo stesso con Python 3.12. Dopo il sì, un commit solo: i tre file riscritti, via lo script del segnaposto, `HeavyGeometryTest` al posto del suo test, e il passo confronta i file veri.
- Facoltativo: la regola "nessun file in più" per `geo/exoframe*.geo.json` e `textures/entity/exoframe*.png`, come :116-125.

### 3.5 Controlli e prove negative

Il controllo delle giunzioni del pacchetto (`controlla_giunzioni.py`, 689 righe) gira sulla copia: 98 controlli passati, 0 errori, 16,6 s. L'80% del tempo è la misura dei volumi (C:483-501), che alla mod non serve; il resto costa al più 3,4 s [calcolato: 16,6 x 6,5 / 32,1, dal profilo]. Molte sue verifiche (posizioni delle singole parti, piani dell'elmo, volumi, toni) riguardano il progetto del pacchetto, non la mod.

| Controllo (design §4.1, punto 7) | Da dove | Prova negativa |
|---|---|---|
| ossa: nomi, genitori, perni, ordine come `geo/exoframe.geo.json` | nuovo | un perno spostato di 0,25; due ossa scambiate |
| pilota libero a S 3, piedi a y 12 del modello, margini 0,5 testa e 0,25 busto e braccia; assi separatori anche per i cubi ruotati | C:387-427 (`entra` :404) | un cubo dritto nella testa; un cubo ruotato che entra **solo** con la rotazione |
| lo stesso con la testa girata di 20 gradi: **lo stesso margine**, 0,5 px del giocatore. Lo 0,34 del design (§10.3, :660) è in px del modello e in verticale; la distanza vera è 0,89 px del giocatore (controlli §3.5) | nuovo | la testa della tuta girata di 25 gradi (il margine si perde a 24,3) |
| chiuso con il torso montato | raggi, C:431-461; meglio il riempimento a celle (controlli §2.3) | tolta una piastra del torso: con i raggi se ne accorgono solo 9 su 98, quindi va nominata (per esempio "cintura" o "botte 17.0 M", con le celle) |
| telaio nudo chiuso dietro, ai lati, sopra, sotto; davanti almeno 6 raggi liberi (la finestra) | C:463-481 | tolta la lastra dietro; una lastra sulla finestra |
| facce sullo stesso piano: cubi dritti, ruotati, con la stessa rotazione | G:915-1013, C:510-538 | le quattro del pacchetto: visibile, coperta (non deve scattare), striscia di 0,05, obliqua a 45 e −135 gradi |
| griglia dei quarti per i cubi dritti | C:503-508 | una coordinata a 0,1 |
| telaio tutto collegato | C:544-587 (`tocca`, `componente`) | un cubo staccato |
| cubi ruotati su un asse solo, con il perno | V (campi dei cubi) | due angoli diversi da zero |
| fasce dell'atlante piene, UV sovrapposti | G:1049-1070, `assert` in `paint` | un cubo troppo largo; due rettangoli uguali |
| ogni zona più scura a ogni stato | la regola di `paint.check_wear`, con un adattatore (§2.4) | schiarito lo stato 2 |
| `heavy.py` si ferma | come le prove 10, 13, 23 | controllo che fallisce: uscita 1 e cartella vuota |

Le prove entrano in `tools/art/selftest.py` dalla 30 in poi, con gli `import` dentro la prova come fa l'interfaccia: `check_art.sh` le esegue già, e il README di oggi lo pretende (:124). Devono lavorare **sulla geometria**: dipingere costa 6-20 s a volta. I rami del pacchetto che segnalano un errore con il modello buono non si eseguono mai (`generatore.md` §10.1): le prove negative sono la sola cosa che li esercita. Quella della pittura (stato più chiaro) si fa ritoccando un atlante già scritto, letto da `geo/` e `textures/`.

### 3.6 Costo per la CI

| Voce | Secondi locali |
|---|---|
| generatore con gli scrittori della mod | 8,0 con l'ombra veloce; 18-24 con quella del pacchetto [misurato]; a macchina meno carica 5,6 e 15-18 [rimisurato] |
| controlli della geometria | al più 3,4 [calcolato] |
| una dozzina di prove negative sulla geometria | circa 8 [stima] |

In CI, con il rapporto di §1.3 (i tempi della CI non sono stati riletti da chi ha riverificato: le corse non erano raggiungibili): +11-20 s con l'ombra veloce, +17-37 con quella del pacchetto [calcolato]. `check_art.sh` passerebbe da 49-90 s a circa 60-110 nel primo caso, su un job di 272-400. Se pesasse ancora: `check_art.sh` non usa nulla dei passi prima di lui, tranne `pip`, e può stare in un job a parte, in parallelo [dedotto].

### 3.7 Che cosa scrivere in `tools/art/README.md`

| Punto di oggi | Che cosa diventa |
|---|---|
| :11-29 Comandi | due righe per `python3 -I tools/art/heavy.py --out <dir>` e una per il controllo dei nomi |
| :31-43 File generati | i tre file del pesante: 86 ossa, 1527 cubi di cui 116 ruotati, atlante 1024, 128 texel accesi |
| :51-61 "Stesso input, stessi byte" | l'eccezione: il pesante usa il generatore di numpy, con la ragione (l'aspetto resta quello approvato, provato texel per texel); a ogni cambio di numpy si riconfronta l'atlante. "I byte sono gli stessi su x86-64" (:55-56) resta vero solo con l'ombra per componenti (§3.2) |
| :63-83 Controlli | quelli del pesante. **La :78 è giusta e non si tocca**: l'elenco :66-79 è quello dei **difetti** che fermano `build.py` ("si ferma se il modello non passa i controlli", :63-64), quindi "la luminosità media … non cala" è il difetto, ed è quello che `paint.check_wear` segnala (`tools/art/paint.py:648-664`) [riletto: la prima stesura la dava per sbagliata] |
| :85-124 Prove negative | le prove 30 e seguenti; :120-124 dice quali verificano prima la loro premessa |
| :126-130 i JUnit della geometria | `HeavyGeometryTest` al posto di `HeavyPlaceholderGeometryTest` |
| :136-149 Struttura | `heavy.py` e `heavy_design/` |
| :239-257 Atlante | la tabella delle fasce del pesante: telaio 0-223, decalcomanie 224-255, stati 256-447, 448-639, 640-831, 832-1023; 4 texel per pixel di modello |
| :275-283 Orientamento | :280 "Le rotazioni (non usate dal telaio)" non è più vero: il pesante le usa sui cubi |
| :285-336 Anteprime | camera, luce e spostamenti nuovi (§5.4), i job del pesante (appendice B) |
| :359-390 Segnaposto | sostituita da "Telaio pesante": comandi, da dove viene l'aspetto senza nomi di terzi, moduli, opzioni fisse, fasce, controlli, tempo, `-I`, numpy nell'interprete |

## 4. Il controllo dei nomi (design §4.2)

### 4.1 L'elenco di oggi

Sta in `docs/memoria/regole.md:143-149`, in ROT13, dentro un comando `grep -rniE` da lanciare a mano prima di ogni commit, solo su `docs/memoria` [letto]. Nessuno script e nessun passo della CI lo eseguono. È l'unica copia nel repository; gli script di chi coordina, fuori da git, ne hanno altre, e una è già diversa [misurato]. Sono 21 alternative di 4-13 caratteri. Le ultime due sono pezzi di percorso; alcune usano la sintassi delle espressioni regolari (`?`, parentesi, `|`, `\.`), che ROT13 non tocca. **L'alternativa 15 è anche una parola inglese comune**: nel generatore non va usata come identificatore.

### 4.2 Che cosa trova oggi [misurato, righe valide a `fb45ad6`; solo file e righe]

| Dove | Righe |
|---|---|
| `tools/`, `src/main/resources`, `src/main/resources-mc1.20.1`, `src/main/resources-mc1.21.1`, `src/test`, `.github`, `docs/memoria`, file di Gradle | **0** |
| `src/main/java/com/toxineren/exoframes/gametest/ExoframeGameTests.java` | 166, 1677: falso positivo dell'alternativa 15 dentro un identificatore |
| `docs/arte/README.md` | 7 (alternative 13 e 14): nomi di terzi veri |
| `docs/compat.md` | 321 (alternativa 16) |
| `README.md` | 13, 67, 77 (a `0007205`: 13, 69, 79) |
| `docs/test-in-gioco/`: `m1-setup.md`, `m2b-compat.md`, `m3a-vedere-il-telaio.md`, `m3b-entrare-e-uscire.md`, `m3c-giocarci.md` | 3 in ognuno (alternativa 17) |
| `docs/test-in-gioco/m3a-screenshot/1.21.1-neoforge-armata-fronte.png` | un file binario, per caso |
| `docs/superpowers/` | 122 righe in 19 file e il nome di un file: storia |
| `docs/audit/` | 162 righe in un file, e il suo nome: storia |
| `.gitignore` | 33, 42 |
| istruzioni dell'assistente (cartella nascosta e un file alla radice) | 16 righe in 6 file e il nome del file |
| pacchetto, per confronto | `genera.py` 11 righe, `controlla_giunzioni.py` 4, `verifica.py` e le tre geometrie 0 |

Quindi il controllo può nascere su `tools/` e sulle tre cartelle delle risorse senza eccezioni; **non** su `src/main/java`, `docs/`, `README.md`.

### 4.3 Come scriverlo

`tools/art/names.py`, circa 110 righe, solo libreria standard, chiamato da `check_art.sh` con `python3 -I`; provato sulla copia [misurato]:
- l'elenco è nel file, un'alternativa per riga, in ROT13; si decodifica in memoria con `codecs.decode(a, 'rot13')` e si compila come espressione su **byte**, senza badare a maiuscole;
- legge i file come byte: un file Latin-1 si cerca come gli altri; un byte 0 vuol dire binario, e si salta;
- cerca anche nei **nomi** dei file; salta `node_modules`, `out`, `__pycache__`;
- stampa **solo** `file:riga`, e per il nome di un file solo la sua cartella: i registri della CI sono pubblici;
- uscite: 0 pulito, 1 trovato, 2 nulla da controllare (cartella assente o vuota, file illeggibile): una cartella rinominata non passa in silenzio.

Perché non un `grep` in `check_art.sh` [misurato, GNU grep 3.11]: in una lingua UTF-8 `grep -I` salta senza dirlo un file Latin-1; senza `-I` un binario stampa una riga e basta; con una cartella assente l'uscita è 2 anche se ha trovato qualcosa; e stampare il testo della riga metterebbe il nome nel registro.

Una lista sola: `docs/memoria/regole.md` chiama lo script (`python3 -I tools/art/names.py docs/memoria`) invece di tenere la sua copia. Il passo in `check_art.sh`:

```bash
if ! python3 -I tools/art/names.py --selftest || ! python3 -I tools/art/names.py \
        tools src/main/resources src/main/resources-mc1.20.1 src/main/resources-mc1.21.1; then
    echo "FAIL: un nome dell'elenco (file e riga sopra), o il controllo non ha potuto leggere" >&2; exit 1
fi
```

Costo: 0,04 s la prova, meno di mezzo secondo la ricerca sui 181 file delle quattro cartelle, che oggi dà 0 righe [misurato].

### 4.4 La prova negativa

`--selftest`, in una cartella temporanea [misurato: passa]: per ognuna delle 21 alternative si ricava una parola che le corrisponde, si scrive in un file alla riga 2, minuscola e maiuscola (42 casi), e si pretende **proprio** quella riga; poi un file pulito con accenti Latin-1 (0 righe), un nome in un file Latin-1, un nome nel nome di un file, una cartella assente e una vuota (errore). Controprova su dati veri: su `genera.py` del pacchetto dà le 11 righe di §3.1 ed esce con 1.

### 4.5 Che cosa non vede

- I commenti "somiglia a", i rimandi alle tavole, le descrizioni: l'elenco di §3.1 è fatto a occhio, e va rifatto a occhio sul generatore ripulito.
- Un nome spezzato, con caratteri diversi, o in un'immagine.
- I binari: per le PNG basta `compare_png.py`, che vieta i blocchi di testo. Cercare nei byte compressi darebbe falsi positivi: circa lo 0,28% per un file di 300 KB [calcolato], e uno c'è già (§4.2).

## 5. Il visore `tools/art/preview/`

### 5.1 Che cosa prende oggi [letto]

- `shot.js` (133 righe): `--assets`, `--views`, `--jobs`, `--state`, `--colors` (:32-38). Le viste standard sono fisse sul telaio di oggi: `MODEL` :51-52 usa `exoframe.*`, S è letta da `exo.py` :42-48 e il sollevamento è 24(S − 1) :49, che a S 3 darebbe 48 e non 36. **Il pesante passa solo da `--jobs`**.
- Serve due sole cartelle: `/preview/` e `/model/` = `--assets` (:94). Per il pesante accanto al telaio di oggi i file devono stare nella stessa cartella.
- Un job è `{name, cfg, width, height}`; l'immagine è `width` x `height` a `deviceScaleFactor` 2 fisso (:116): **480x270 per avere 960x540**, byte per byte la stessa immagine che si avrebbe a fattore 1 [misurato]. Si ferma se la pagina dà errori o se la PNG ha altri blocchi (:126-127).
- `cfg` (`scene.html:7-32`): `models` (`geo, tex, glow, S, dx, dy, dz, pose, p1, p2, state`; stato −1 = nudo), `pilots` (`dx, dz, raise, legs`), `floor`, `doors`, `boxes`, `dir`, `fit`, `pad`, `ambient`, `key`, `blocks`, `antialias`, `background`. Camera **ortografica** (:221-237).
- `geo.js` (144): `bakeGeo` :102 applica perni e rotazioni di ossa e cubi come GeckoLib; `pose` aggiunge rotazioni, non spostamenti.
- `render.js` + `index.html`: un modello solo, senza scala, tutti gli stati insieme: non serve al pesante. `station.js` e `gui_preview.py`: altro.
- Vuole `three` 0.169.0 (`npm ci`) e Playwright globale (`NODE_PATH=$(npm root -g)`). Non è in CI. 180 immagini 960x540 costano 3 min 24 s con la macchina carica [misurato].

### 5.2 Come disegna il pesante oggi

- **Tinte**: le ossa `_p1`/`_p2` per i colori del job, predefiniti quelli del Rottame, come `getColorForBone` [letto].
- **Maschera**: è un'emissiva **sommata** al colore illuminato (:53-83), mentre il gioco **ridisegna** quei texel sopra (`GlowLayer`, `SuitRendererImpl.java:229-272`).
- **Luce**: ambiente e due faretti con gestione del colore, non quella del gioco. Il README delle anteprime dell'11/12 (:46) lo dice già: lì gli occhi "arrivano al bianco pieno"; nel gioco, di fronte, sarebbero (164, 175, 186) [calcolato]. La cella (200, 30, 20) si vede (236, 37, 25), e (201, 30, 20) con le luci quasi spente; nel gioco (146, 22, 15), di giorno e al buio: **1,4-1,6 volte più chiara** [misurato].
- **Buio**: non c'è. L'11/12 si è usata una copia dell'atlante per 0,22 e uno sfondo scuro.
- **Luci spente**: non ci sono.

### 5.3 La luce del gioco [bytecode e sorgenti degli shader, 1.20.1-forge e 1.21.1-neoforge, uguali]

colore = texel x tinta x min(1, 0,4 + 0,6 (l0 + l1)) x luce del posto, con l0 e l1 i prodotti scalari positivi della normale con (0,2, 1, −0,7) e (−0,2, 1, 0,7) normalizzati (`Lighting.setupLevel`; `rendertype_armor_cutout_no_cull`, `light.glsl`). Le direzioni sono fisse nel **mondo**.

| Faccia | Quota di luce |
|---|---|
| sopra | 1,000 |
| nord, sud | 0,740 |
| est, ovest | 0,497 |
| sotto | 0,400 |

- L'ombra delle facce vale anche per le luci accese: a luce piena un texel acceso verso nord si vede al 73% (0,740 x 252/255).
- Luce del posto: 252/255 di giorno e nella passata a luce piena; 25/255 nella scatola chiusa, con la gamma predefinita [misurato negli scatti].
- Luci spente: maschera x luce del posto x `0x383838` (0,2196).
- Camera: `perspective(campo visivo verticale, larghezza/altezza, 0,05, distanza x 4)`; occhi a 1,62 blocchi; −z in avanti a imbardata 180.
- Il modello: scala 0,9375, S attorno a `FEET_Y` 1,501 (`client/SuitDraw.java`), mentre GeckoLib trasla di 1,5: le suole stanno 0,016·S pixel della scena sopra il pavimento (0,048 a S 3). Le gambe sono spostate di 0,1 px verso il centro (`applyBaseTransformations`, design §10.1).

### 5.4 Che cosa ci vuole

39 righe aggiunte o cambiate, commenti compresi: `scene.html` 35 (da 240 a 271), `geo.js` 4 (da 144 a 146); `shot.js` non cambia [misurato sul prototipo, codice nell'appendice A]:

| Opzione nuova | Effetto |
|---|---|
| `cfg.camera: {pos, yaw, pitch, fov}` | camera in prospettiva; `pos` = occhi in blocchi dall'origine della scena, angoli come in `/tp`, campo visivo 70; `dir`, `fit`, `pad` non si usano |
| `cfg.game: {light, lit}` | tuta con la formula di §5.3: `light` luce del posto (predefinita 252/255), `lit: false` luci spente |
| `models[].move` | spostamento di un osso in pixel; per le gambe `{"armorRightLeg":[0.1,0,0],"armorLeftLeg":[-0.1,0,0]}` |

Con `dy` 0,016·S, `antialias: false` e lo sfondo di un colore che la tuta non ha. Senza le opzioni nuove nulla cambia: `fronte`, `testa` e `porta` escono byte per byte uguali a quelle del visore di oggi [misurato]. Pilota, pavimento e porte restano con la luce di prima.

Posizioni delle viste delle sequenze [letto]: `piazzato-*` da `tp 0.5 -60 -8.5 0 0` con la tuta a (0,5, −60, 0,5), cioè `pos [0, 1.62, -9]`, `yaw 0`; `cella-*` da `tp 0.5 -60 35.5 180 -15` con la tuta a z 30,5, cioè `pos [0, 1.62, 5]`, `yaw 180`, `pitch -15`.

### 5.5 Le prove che è giusto

**Sagoma** (scatto meno lo scatto `vuoto`, contro il visore) e **colori** dei pixel in comune, 960x540 [misurato]:

| Scatto | Pixel gioco / visore | Solo gioco / solo visore | Colori uguali, a 1, oltre 8 |
|---|---|---|---|
| `piazzato-pesante`, le quattro varianti (stessi numeri) | 25.822 / 25.820 | 2 / 0 | 25.459, 167, 194 |
| `piazzato-oggi`, le quattro varianti (stessi numeri) | 12.762 / 12.750 | 13 / 1 | 7.841, 4.511, 318 |
| controprova: gambe senza lo spostamento | | 18 / 90 | oltre 8: 718 |
| controprova: `dy` 0 | | 0 / 111 | |

I pixel "oltre 8" stanno sui bordi dei texel. Con una tolleranza di un pixel (il colore cercato anche negli otto vicini) scendono a 0 per il segnaposto e a 91 per il telaio di oggi, e cercando nel verso opposto a 43 e 137 [misurato]. La grafica vera ha texel quasi grandi come quelli del telaio di oggi: ci si aspetta il suo rumore, circa il 2,5% dei pixel, non quello del segnaposto [dedotto].

**Luce e cella** (la schiena a 5 blocchi, 74.953 pixel; nudo 70.925) su 1.21.1-neoforge:

| Scena | Pixel uguali | Cella |
|---|---|---|
| giorno, accesa | 73.483 | 600 su 600, (146, 22, 15) |
| buio, accesa | 71.082 (altri 3.308 a 1) | 600 su 600, (146, 22, 15) |
| nudo, giorno, spenta | 70.910 | identica, (32, 5, 3) |
| nudo, buio, spenta | 62.423 (altri 8.487 a 1) | identica, (3, 0, 0) |

Su 1.20.1-forge la sagoma e la cella coincidono allo stesso modo; di giorno la schiena ha 38.545 pixel uguali e 35.702 a 1 [misurato].

**Che cosa predice per la grafica vera**, con gli occhi (255, 40, 28) e la cella accesa [misurato nel visore]:
- la cella: 584 pixel in 50x20+455+229, uguale armato e nudo, giorno e buio (lo spike ne contava 588 da un altro punto). Senza lo scarto delle suole di §5.3 sarebbero 616 in 50x21, il numero di `codice.md` §3.5: nel gioco lo scarto c'è, lo prova la controprova `dy` 0;
- gli occhi da `pos [0, 4.5, -5]`: 122 pixel cambiano fra acceso e spento (116 con un altro disegnatore), in 44x11+458+264, tutti (186, 29, 20), cioè (186, 29, 23) con il rosso scelto. Senza lo scarto delle suole, 108. Dal nudo, dalla stessa posizione, le spie: 129 pixel;
- **la misura `luci`** (`arm_measure.sh:134`: r > 0,2, g e b < 0,45 r) vede gli occhi rossi, che da bianco-azzurri non avrebbe visto. Ma di giorno conta anche gli **anelli arancioni** delle braccia: 38 texel di `frameRightArm` e `frameLeftArm`, a schermo colori come (150, 67, 0), e 4 texel morti dell'elmo nello stato 3. Sono 58 pixel da `pos [0, 4.5, -5]` (0 dal punto di `piazzato-*`, a 9 blocchi) e 64 da dietro **anche a luci spente** (72 con un altro disegnatore: colori a ridosso della soglia); nella scatola buia 0. I 38 texel sono 19 dell'atlante, gli stessi per le due braccia; i 4 dell'elmo, con gli occhi rotti a (48, 18, 14), non contano più [rimisurato]. Sul telaio di oggi e sul segnaposto non ce n'è nessuno. Le luci della tuta intera, di giorno, si contano quindi per differenza fra acceso e spento, o in un rettangolo;
- a luci spente nessun texel della maschera vera passa la soglia di `luci`: 0 su 154 texel di facce, rosso più alto 42 contro 51, per ogni verso della tuta. Nessuna faccia accesa guarda in alto, dove un rosso sopra 235 tornerebbe a contare [calcolato: 51 / (0,2196 x 252/255)]. È il conto che il design §13 lascia alla 4p-3.

### 5.6 Le viste dell'11/12

I job di allora non sono nel repository e non si trovano più. Ricostruiti dalle immagini committate, con il visore di oggi **non modificato** e la grafica del pacchetto [misurato, pixel diversi su 1.032.000 per vista]:

| Vista | Pixel diversi |
|---|---|
| armato: fronte, lato, tre quarti | 0, 16, 18 |
| nudo: fronte, lato, tre quarti | 2, 25, 79 |
| armato e nudo da dietro | 3.075 e 3.546, tutti nel riquadro della cella |
| `accanto` armati e nudi (3.120.000 pixel) | 5 e 8 |
| `cella-da-vicino`, da dietro, armato e nudo | 0 fuori dalla cella |

La cella è diversa perché l'11/12 i suoi texel venivano da un altro caso (README delle anteprime). I job sono nell'appendice B. Così la richiesta del design §4.2, "con le stesse viste dell'11/12, accanto a quelle dell'11/12", diventa anche un controllo: fuori dalla cella, dagli occhi e dai 4 texel dell'ombra (se cambia, §3.2) le immagini devono coincidere. Non ricostruite: le viste al buio (sfondo (14, 16, 20), atlante per 0,22: meglio la luce del gioco) e quella dal basso (25 gradi, centro y circa 55: torna solo a meno di un pixel).

### 5.7 I cubi ruotati: come si prova che il client li disegna giusti

Nella tuta armata allo stato 0 ce ne sono 44: 20 nel telaio, 6 nel torso, 8 nell'elmo, 10 nelle gambe [misurato]. Girato il segno di un cubo alla volta (i 31 di destra e del centro), quattro viste a 9 blocchi, armato e nudo, 960x540 [misurato nel visore]:

| Cambia almeno | in una vista qualunque | nella sola sagoma |
|---|---|---|
| 1 pixel | 31 su 31 | 28 |
| 20 pixel | 26 | 18 |
| 50 pixel | 26 | 11 |
| 100 pixel | 19 | 4 |

- La sagoma da sola non basta, come dice il design §10.1; e nel JUnit nemmeno gli ingombri: il segno lo fissano due vertici scritti a mano (§2.5). Nemmeno il conto dei pixel diversi su tutta l'immagine: il rumore (circa 300-600 pixel) copre il segnale (50-700).
- **Un verdetto per cubo**, senza soglie: si disegnano nel visore la versione giusta e quella con il segno cambiato, si prendono solo i pixel dove differiscono di più di 16, e si guarda a quale delle due è più vicino lo scatto. Con lo scatto simulato spostando la camera di 0,3 pixel, per 26 cubi su 31 la quota a favore del segno giusto è 0,75-1,00 su 34-678 pixel; con il segno sbagliato sarebbe il complemento [misurato, dedotto]. Soglia: più della metà, con almeno 30 pixel.
- I cinque che restano sono piccoli cubi dell'elmo (`pieceHelmet_s0_p2`, indici 21-25: 1,06 x 0,75 x 2,5 e 0,71 x 0,75 x 0,06 px). Un primo piano a 3,5 blocchi, occhi a 4,4, risolve il 21 (48 pixel, quota 1,00); i quattro da 0,06 px cambiano al più 12 pixel e non si giudicano. Hanno lo stesso asse e gli stessi angoli (±135) dei cubi 20 e 21, quindi la stessa matematica [dedotto].

### 5.8 Rischi del visore

- Vale per una tuta **piazzata** che guarda a nord e per i due posti misurati (giorno pieno, scatola chiusa). Girando la tuta cambiano le ombre; quella indossata ondeggia.
- Il rasterizzatore è quello di Chromium in software: un altro Chromium può spostare qualche pixel di bordo.
- Senza prova in CI può invecchiare: la sagoma dei due telai contro gli scatti committati (`docs/test-in-gioco/m4p1-screenshot/`) è la sua prova, ma lì manca lo scatto `vuoto`, che le sequenze fanno già.

## 6. I documenti sull'arte

| Documento | Che cosa dice oggi del pesante | Che cosa serve |
|---|---|---|
| `tools/art/README.md` (603 righe) | solo il segnaposto, :359-390 | §3.7; più il controllo dei nomi fra i comandi e le prove |
| `tools/README.md` | :3-4 e :67-69 lo chiamano segnaposto, :16 elenca il suo passo di `check_art.sh` | nome dello script, "la grafica del pesante", il passo dei nomi. :14, :26-28, :47, :54-59 parlano della mira, dei log, delle icone e del segnaposto del torso: restano |
| `docs/arte/README.md` (167 righe) | **nulla** | una sezione "Telaio pesante"; una riga in "Dove sta cosa" :161-167; una frase in "Colori predefiniti del Rottame" :101-103, che valgono anche per lui (domanda 3) |

`docs/arte/README.md:103` porta i due colori che `TierPaletteTest` legge: la riga non va riscritta. La riga :7 ha nomi di terzi: il controllo di §4 non può coprire `docs/arte/` finché resta.

**Contenuto della sezione nuova di `docs/arte/README.md`** (numeri [misurato] o del design):
- misure, con il fattore 3 x 0,9375 / 16 = 0,1758 blocchi per pixel di modello: armato 28 px = 4,92 blocchi, largo 19 px = 3,34, profondo 9,75 px = 1,71; nudo 26,75 px = 4,70; pilota sollevato di 36 px = 2,11 blocchi (nel giocatore, 1 px = 0,0586 blocchi);
- grana: 4 texel per pixel di modello, un texel 0,044 blocchi; il telaio di oggi 0,048;
- 86 ossa come il telaio di oggi, 1527 cubi (576 senza le copie degli stati), 116 ruotati, nessun osso ruotato;
- luci: 26 texel nel telaio (sensore e spie rosse), 5 negli occhi per stato (3 nello stato rotto), 84 nella cella, 0,62 x 0,26 blocchi dietro sei lamelle che ne coprono il 43%; accese e spente come il telaio di oggi (design §12.8);
- colori: zone `p1` e `p2` neutre, che prendono i colori del pezzo; telaio, anelli arancioni e ottone fissi;
- come si vedono nel gioco: la tabella di §5.3, e la regola che un rosso pieno di fronte arriva a 186;
- usura: quattro stati, ogni zona più scura del precedente; nello stato 3 si spengono due texel degli occhi su cinque.

## 7. Decisioni da prendere, con la raccomandazione

1. **Dove sta il generatore**: `tools/art/heavy.py` e il package `tools/art/heavy_design/`, la forma della stazione. Dentro un package i nomi non si scontrano con `build.py` e `paint.py`; 1943 righe in un file sono due volte e mezzo il più lungo di oggi (779).
2. **Quanto condividere**: solo gli scrittori e le tabelle delle ossa di `exo.py`. Il suo modello non ha rotazioni, e toccarlo mette a rischio i byte del telaio di oggi.
3. **Il caso**: tenere il flusso di numpy, come eccezione scritta. L'atlante è identico byte per byte; il generatore della mod cambierebbe ogni texel e vorrebbe un sì nuovo. In cambio, a ogni cambio di numpy si riconfronta l'atlante.
4. **Il confronto del cancello**: si fa due volte. Prima con la cella spenta e gli occhi del pacchetto: geometria, atlante e maschera uguali. Poi con la cella accesa e gli occhi rossi: devono cambiare 84 + 20 texel dell'atlante e 84 + 18 della maschera, nient'altro (§3.2, §3.3). Vuole una CPU con FMA. Basta l'impronta SHA-256 dei pixel (§3.3): nessun file del pacchetto entra nel repository. `compare_png.py` direbbe "diverse" due PNG con gli stessi pixel.
5. **L'ombra**: per componenti, senza BLAS, e scartando i cubi lontani, in un passo a parte dopo il primo confronto riuscito. Costa 4 texel di differenza dal pacchetto, al più 12 livelli su 255; toglie la sola dipendenza dalla CPU e porta il generatore da 18-24 s a 8.
6. **Controlli e prove negative**: controlli della geometria prima della pittura, uscita 1 senza file; prove in `tools/art/selftest.py`, dalla 30, che è già il primo passo di `check_art.sh`.
7. **Il controllo dei nomi**: script Python con l'unica lista, chiamato anche da `docs/memoria/regole.md`; cartelle `tools` e `src/main/resources*`; solo file e riga in uscita. Come primo commit della 4p-3, prima che il generatore entri: così prova anche la pulizia.
8. **Lingua**: identificatori in inglese; messaggi e commenti in italiano ASCII, correggendo la frase del design §4.1, punto 2. La sua ragione è "come il resto del codice", e in `tools/art` messaggi e commenti sono tutti in italiano; `check_art.sh` li stampa insieme. I nomi dei cubi (§3.1) sono identificatori, ma **il disegno non dipende da loro**: cambiandoli tutti, salvo i due delle decalcomanie, atlante e maschera restano uguali [provato]; `.name` si legge solo nei messaggi (:938, :965, :1012, :1793), in `pack` (:1067) e in `bones` (:1125) per le due decalcomanie, che portano il nome del loro osso. A scegliere il disegno sono le **parole dei dettagli** passate in `det` (`rivetti`, `pannello`, `sensore`…): `feat` ne confronta 48 in 47 confronti e il modello ne usa 40; una tradotta in un posto solo ferma il generatore (`raise KeyError`, :1614), non cambia i texel in silenzio. Nomi e parole si traducono in un commit a parte, dopo il primo confronto riuscito, e il confronto si rifà; i controlli e le prove che nominano un cubo si traducono insieme.
9. **`visible_bounds`**: quelli del segnaposto, che coprono l'altezza vera. Il gioco non li legge.
10. **La camera e la luce del gioco nel visore**: sì, e prima dell'anteprima con gli occhi rossi. (Deciso poi: non in questo pezzo; il sì è arrivato, e luce e camera del gioco le ha il riferimento calcolato, design §14.6 e §14.9.) Con il visore di oggi il rosso si vedrebbe 1,4-1,6 volte più chiaro che nel gioco, e il sì del proprietario riguarderebbe un colore che nel gioco non c'è. Costa 39 righe già provate, e serve comunque a `m4p3_shots.sh`.
11. **Le anteprime nuove**: con i job dell'appendice B per il confronto con l'11/12, più le stesse tute con `cfg.game` per il colore vero, di giorno, al buio, spente, con gli occhi presi di fronte da 4,5 blocchi di altezza. La grafica entra nel gioco solo dopo un sì esplicito a quell'anteprima; fino ad allora il generatore gira in CI senza toccare i tre file (§3.4).
12. **I test**: `HeavyGeometryTest` al posto di quello del segnaposto, `ExoframeGeometryTest` com'è (§2.5); tolleranza 0,001 nello specchio. Non correggere lo 0,0001 nel generatore: il cancello vuole la geometria uguale a quella del pacchetto.
13. **I cubi ruotati nel client**: un verdetto per cubo contro il visore (§5.7), non una soglia di pixel diversi.
14. **Le luci in `m4p3_shots.sh`**: contate per differenza fra acceso e spento, o in un rettangolo. La misura `luci` su tutta la tuta di giorno conta gli anelli arancioni.
15. **Facoltativo**: la regola "nessun file in più" anche per `geo/` e `textures/entity/`.

## 8. Rischi

- **numpy**: una versione nuova può cambiare il flusso. `requirements.txt` è fissato; la CI se ne accorge, ma rigenerare senza confrontare con l'atlante approvato cambierebbe l'aspetto in silenzio.
- **CPU**: finché l'ombra usa BLAS, una macchina senza FMA dà 4 texel diversi e `check_art.sh` fallisce solo lì.
- **CI più lunga** di 11-20 s con l'ombra veloce, di 17-37 con quella del pacchetto; se le prove negative dipingessero, di altri 6-20 s l'una.
- **L'elenco dei nomi non basta**: i commenti che dicono a che cosa somiglia una parte passano. Serve una rilettura a occhio del generatore ripulito, con le righe di §3.1.
- **Il falso rosso arancione** nelle misure di `luci` (§5.5): il controllo `cella` della 4p-1, o una soglia "0 luci da spento" su tutta la tuta, fallirebbe sulla grafica giusta.
- **Il visore fuori dalla CI**: invecchia se nessuno lo confronta con gli scatti.
- **Soglie della 4p-1 e della 4p-2**: `CELL_RECT` resta senza margine; `SIL_RECT` cambia di 1-3 pixel per lato e di 5.400 pixel di conto; `PREVIEW_*`, `ROT_MIN`, `WORN_RECT` vanno rimisurate nel client.
- **Il segno di quattro cubetti dell'elmo** non si può provare con gli scatti (§5.7).
- **Stato 3**: con gli occhi rossi, due texel su cinque diventerebbero (81, 13, 9), un rosso scuro che si confonde con quello delle spie morte. Deciso poi (48, 18, 14) (design §14.4); si vedono in `usura-davanti.png`, mandata al proprietario il 24/12 alle 19:32 UTC.
- **Peso**: circa 0,3 MB in più per jar (atlante 264 KB, geometria 48 KB compressa) [calcolato].

## 9. Frasi sbagliate o non più vere

| Dove | Frase | Vero |
|---|---|---|
| design §4.1, punto 2 | "identificatori e messaggi in inglese, come il resto del codice" | in `tools/art` commenti e messaggi sono in italiano ASCII |
| design §4.2 (:275) | "nessun controllo automatico cerca quei nomi fuori da `docs/memoria`" | nemmeno in `docs/memoria`: è un comando da lanciare a mano |
| design §4.2 | le PNG confrontate "per blocchi, IHDR e pixel" | `compare_png.py` confronta i byte filtrati: fra uscite di `write_png` è lo stesso, contro il pacchetto no |
| design §10.1 | "Il riferimento prospettico … stanno nel suo clone" | sulla macchina non si trovano più; il prototipo è nell'appendice A |
| design §4.1, punto 5 | il confronto con l'atlante del pacchetto "con la cella spenta" | dal 18/12 anche con gli **occhi del pacchetto**: con quelli rossi differiscono 20 texel (§3.3) |
| design §12.8 (:855) | `SuitRendererImpl.java:223-254` | `GlowLayer` è a :229-272 |
| design §13 (:956) | "la cella del pesante piazzato 600" | è il segnaposto; quella vera 584-586 in 50x20 (§5.5) |
| ricognizione 10/12, :279, :295 | `check_art.sh:22-24, :36, :147-163` | oggi :24-26, :31-36, :38-59, :61-84, :86-125, :127-170, :172-194 |
| ricognizione 10/12, :580 | "`genera.py` così com'è non è ripetibile byte per byte" | con numpy 2.5.3 lo è: sette file su sette; senza FMA cambiano 4 texel, e fra versioni numpy non garantisce il flusso |
| ricognizione 10/12, :421 | "il retro al buio, o con la sola maschera, perché si veda quanto è accesa la cella" | il visore di oggi la mostra 1,4-1,6 volte più chiara del gioco: serve la luce di §5.4 |
| ricognizione 10/12, :531 | "Intanto: 512 con le rotazioni" | 1024 con le rotazioni (design §3.9) |
| ricognizione 10/12, :537 | "Le luci sono sempre accese" | dal 24/12 si spengono senza una cella carica (design §12.8) |
| ricognizione 10/12, :292 | l'elenco dei test che leggono la geometria o il braccio | oggi anche `HudLayoutTest.java:71,125,486` e `HeavyPlaceholderGeometryTest` |
| `tools/art/README.md:55-56` | "i byte sono gli stessi su x86-64 con il numpy fissato" | per il pesante solo con l'ombra per componenti (§3.2) |
| ~~`tools/art/README.md:78`~~ | la luminosità media "non cala" | **la frase è giusta**: sta nell'elenco dei difetti che fermano `build.py` (§3.7). Da non correggere |
| `tools/art/README.md:280` | "Le rotazioni (non usate dal telaio)" | falso appena entra il pesante |

## 10. Aperto

| Che cosa | L'osservazione che lo chiude |
|---|---|
| l'atlante è identico sulla macchina della CI con Python 3.12, e quanto costa davvero | la prima esecuzione di `check_art.sh` con il generatore, in CI: l'impronta stampata e il tempo del passo |
| il rumore del visore con la grafica vera, nei colori | la prima corsa di `m4p3_shots.sh`: i pixel oltre 8 fuori dai bordi dei texel |
| se un altro Chromium dà la stessa sagoma | le due viste `piazzato-*` rifatte dopo un cambio di Playwright |
| la misura vera delle dodici prove negative | il tempo di `selftest.py` quando ci sono |

## Appendice A. Camera e luce del gioco nel visore (39 righe, provate)

Applicate così come sono scritte qui a una copia del visore di oggi, danno le stesse immagini del prototipo, byte per byte, e lasciano uguali `fronte`, `testa` e `porta` [misurato]. I numeri di riga sono quelli dei file di oggi.

`geo.js`: `bakeGeo(json, pose = {}, move = {})` a :102, e al posto della riga `const local = …` (:112):

```js
    const d = move[b.name] || [0, 0, 0];
    const local = mul(trans(-d[0], d[1], d[2]), pivotRotation([-p[0], p[1], p[2]], [rad(-r[0]), rad(-r[1]), rad(r[2])]));
```

`scene.html`, dopo :52, prima del ciclo sui modelli:

```js
// come rendertype_armor_cutout_no_cull (light.glsl, Lighting.setupLevel) con la passata delle luci di GlowLayer
function gameMaterial(map, glow) {
  for (const t of [map, glow]) if (t) t.colorSpace = THREE.NoColorSpace;
  const full = 252 / 255, place = cfg.game.light ?? [full, full, full], lit = cfg.game.lit ?? true;
  return new THREE.ShaderMaterial({
    uniforms: { map: { value: map }, glow: { value: glow || null }, glowing: { value: glow ? 1 : 0 },
      place: { value: new THREE.Vector3(...place) },
      lamp: { value: lit ? new THREE.Vector3(full, full, full) : new THREE.Vector3(...place).multiplyScalar(0x38 / 255) } },
    vertexShader: `varying vec2 vUv; varying vec3 vCol; void main() { vUv = uv; vec3 n = normalize(mat3(modelMatrix) * normal);
      float l = max(0.0, dot(normalize(vec3(0.2, 1.0, -0.7)), n)) + max(0.0, dot(normalize(vec3(-0.2, 1.0, 0.7)), n));
      vCol = color * min(1.0, l * 0.6 + 0.4); gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0); }`,
    fragmentShader: `uniform sampler2D map, glow; uniform float glowing; uniform vec3 place, lamp; varying vec2 vUv; varying vec3 vCol;
      void main() { vec4 t = texture2D(map, vUv); if (t.a < 0.1) discard; vec4 g = glowing * texture2D(glow, vUv);
      gl_FragColor = vec4(vCol * (g.a > 0.1 ? g.rgb * lamp : t.rgb * place), 1.0); }`,
    vertexColors: true, side: THREE.DoubleSide });
}
```

Nel ciclo: `bakeGeo(json, md.pose || {}, md.move || {})` a :56; le due tinte `new THREE.Color().setHex(colore, cfg.game ? THREE.LinearSRGBColorSpace : THREE.SRGBColorSpace)` a :58; il materiale `cfg.game ? gameMaterial(tex, opts.emissiveMap) : new THREE.MeshLambertMaterial(opts)` a :77. Per i faretti `...(cfg.dir ?? [0, 0, -1])` a :215. Le righe :221-238 (camera ortografica) vanno nell'`else` di `if (cfg.camera) { … }`, che contiene:

```js
  const { pos, yaw = 0, pitch = 0, fov = 70 } = cfg.camera, y = yaw * Math.PI / 180, p = pitch * Math.PI / 180, B = 16 / 0.9375;
  const cam = new THREE.PerspectiveCamera(fov, innerWidth / innerHeight, 0.05 * B, 256 * B);
  cam.position.set(...pos.map(v => v * B));
  cam.lookAt(cam.position.clone().add(new THREE.Vector3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p))));
  renderer.render(scene, cam);
```

Un job come lo scatto `piazzato-pesante` (960x540):

```json
{"name": "piazzato", "width": 480, "height": 270, "cfg": {"antialias": false, "background": 65280, "game": {},
 "camera": {"pos": [0, 1.62, -9], "yaw": 0, "pitch": 0},
 "models": [{"geo": "model/geo/exoframe_heavy.geo.json", "tex": "model/textures/entity/exoframe_heavy.png",
  "glow": "model/textures/entity/exoframe_heavy_glowmask.png", "S": 3, "dy": 0.048, "state": 0,
  "move": {"armorRightLeg": [0.1, 0, 0], "armorLeftLeg": [-0.1, 0, 0]}}]}}
```

Al buio `"game": {"light": [0.098, 0.098, 0.098]}` (25/255); luci spente `"lit": false`; telaio nudo `"state": -1`.

## Appendice B. I job delle anteprime dell'11/12 (visore di oggi, senza modifiche)

B = 16 / 0,9375 = 17,0667; t = tan 9° = 0,158384; q = 0,707107; h = 54,06 / cos 9° = 54,7339.

- **Viste intere** (`width` 430, `height` 600): `fit [[0, 39 − h, 0], [0, 39 + h, 0]]`, `pad` 1; `dir` fronte `[0, t, −1]`, retro `[0, t, 1]`, lato destro `[1, t, 0]`, tre quarti `[q, t, −q]`; `floor {block: B, from: −2,5B, to: 2,5B, zfrom: −2,5B, zto: 2,5B}`; modello S 3, `p1` 0xADABA6, `p2` 0xB8B5B0, `state` 0 o −1; nudo: `pilots [{raise: 36, legs: false}]`. Per i colori del Rottame, senza `p1` e `p2`.
- **Accanto** (`width` 1300, `height` 600): `dir` e `fit` del fronte; pavimento `from` −6,5B `to` 6,5B; pesante `dx` 4B, telaio di oggi `dx` 0, S 1,65; giocatore `{dx: −3B, raise: 0}`; `doors [{dx: −5B, w: B, h: 2B, z: 0}]`; nudi: anche i piloti `{dx: 4B, raise: 36, legs: false}` e `{dx: 0, raise: 15.6, legs: false}`.
- **Cella da vicino, da dietro** (`width` e `height` 500): `dir [0, 0, 1]`, `fit [[0, 28.5, 0], [0, 81.5, 0]]`, `pad` 1, senza pavimento.
