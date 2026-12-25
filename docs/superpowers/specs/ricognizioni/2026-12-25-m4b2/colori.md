# 4b-2 "Verniciare", ricognizione: i colori

Letto il ramo `m4b2-lettura` al commit `a8d3322`.

**Come leggere i riferimenti.**
- `M4` = `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`; `P` = `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`; `ART` = `docs/arte/README.md`; `C4` = `docs/superpowers/specs/ricognizioni/2026-12-04-m4b1-codice.md`. Il numero dopo i due punti è la riga.
- I percorsi Java senza altro stanno sotto `src/main/java/com/toxineren/exoframes/`, quelli con `test:` sotto `src/test/java/com/toxineren/exoframes/`.
- [C nome] = numero uscito da uno script di questa ricognizione: `dati/nome.py`, con la sua uscita in `uscite/nome.txt` (elenco al §8).
- Segni: [letto] con file e riga, [bytecode] dal gioco, [misurato], [calcolato], [dedotto], [a occhio] sulle immagini.
- "Oggi" = il telaio di oggi (`FrameBuild.STANDARD`, scala 1,65); "pesante" = `FrameBuild.HEAVY` (scala 3). `p1`, `p2`, `n` = zona primaria, secondaria, neutra di un pezzo.
- `dE` = distanza fra due colori come la vede l'occhio (dE2000): sotto 3 quasi non si nota, sotto 10 i due colori si confondono da lontano.

## 0. In breve

1. **La tabella delle sedici tinte (M4:230-239) è giusta cifra per cifra**, uguale sulle quattro varianti. Sbagliata è solo la frase che dice da dove viene (§5.1).
2. **Il colore dipinto è una moltiplicazione**: grigio del texel × tinta × luce della faccia. Il disegno rifatto con questa formula è uguale agli scatti veri della stazione su circa nove pixel dipinti su dieci o più, sui due telai (§3.2). Quindi i fogli valgono per il gioco.
3. **Tutto ciò che serve al colore è già disegnato** nella texture approvata della stazione e nei due telai, anche la zona secondaria delle gambe del pesante. Nessun disegno nuovo (§6).
4. **Le gambe del pesante hanno la zona secondaria**, 20 cubi per gamba, quelle di oggi nessuno. Di fronte è il 40 % di tutto il secondario che si vede. La regola delle regioni deve chiedere anche la corporatura (§2.7).
5. **Il grigio è il secondario del livello**: `474F52` contro `4A4F55`, dE 1,8 sulla tuta. Chi lo compra per il secondario paga e non vede quasi nulla.
6. **Il nero cancella le crepe** del pezzo rotto su tutti e due i telai; grigio, blu, viola, rosso e marrone le lasciano deboli. Sul rosso e sull'arancione le luci si leggono male di giorno; al buio si vedono con ogni tinta (§3.4, §3.5).
7. **La tavolozza rompe quattro controlli** appena si disegna, tre in `m4a_shots.sh` e uno in `m4p2_shots.sh`: magenta e viola contano come `magenta`, 560 pixel. Il rimedio più piccolo è un numero: 0,45 diventa 0,30 nella regola del magenta (§4.5).
8. **Il rosso è il terzo colore scomodo**, e i documenti non lo nominano: entra in `luci` e `braci` (§4.1).
9. **Per provare una tinta basta la misura `colore` che c'è già**: lime sul primario e blu sul secondario non toccano nessun'altra regola, e negli scatti veri quei colori non ci sono, tranne il blu sott'acqua (**corretto nella verifica**: §4.6, che ha anche i colori da cercare e quanti pixel aspettarsi).
10. **Un pezzo dipinto, come oggetto, non mostra nulla**: né icona né suggerimento dicono il colore (§2.8).

## 1. Le sedici tinte

### 1.1 I valori

`DyeColor` ha lo stesso costruttore sulle quattro varianti: `(int, String, int, MapColor, int, int)` = indice, nome, **colore delle texture**, colore della mappa, colore dei fuochi, colore dei testi [bytecode, C dyes: i sedici blocchi sono identici sui quattro jar]. La classe vera, caricata da tre dei quattro jar, dà gli stessi sedici valori [misurato, C Tinta]; per la quarta, `1.20.1-forge`, vale il bytecode (§1.5).

| # | nome nel gioco | `getName()` | texture (la scelta del design) | fuochi | testi |
|---|---|---|---|---|---|
| 0 | White | `white` | `F9FFFE` | `F0F0F0` | `FFFFFF` |
| 1 | Orange | `orange` | `F9801D` | `EB8844` | `FF681F` |
| 2 | Magenta | `magenta` | `C74EBD` | `C354CD` | `FF00FF` |
| 3 | Light Blue | `light_blue` | `3AB3DA` | `6689D3` | `9AC0CD` |
| 4 | Yellow | `yellow` | `FED83D` | `DECF2A` | `FFFF00` |
| 5 | Lime | `lime` | `80C71F` | `41CD34` | `BFFF00` |
| 6 | Pink | `pink` | `F38BAA` | `D88198` | `FF69B4` |
| 7 | Gray | `gray` | `474F52` | `434343` | `808080` |
| 8 | Light Gray | `light_gray` | `9D9D97` | `ABABAB` | `D3D3D3` |
| 9 | Cyan | `cyan` | `169C9C` | `287697` | `00FFFF` |
| 10 | Purple | `purple` | `8932B8` | `7B2FBE` | `A020F0` |
| 11 | Blue | `blue` | `3C44AA` | `253192` | `0000FF` |
| 12 | Brown | `brown` | `835432` | `51301A` | `8B4513` |
| 13 | Green | `green` | `5E7C16` | `3B511A` | `00FF00` |
| 14 | Red | `red` | `B02E26` | `B3312C` | `FF0000` |
| 15 | Black | `black` | `1D1D21` | `1E1B1B` | `000000` |

Il colore della mappa è quello omonimo (`COLOR_*`), tranne `SNOW` per il bianco e `COLOR_LIGHT_GREEN` per il lime [bytecode].

**Dove si legge.**
- 1.20.1: solo `float[] getTextureDiffuseColors()`. L'intero non resta in nessun campo.
- 1.21.1: `int getTextureDiffuseColor()`, ARGB opaco.
- I `float` di 1.20.1 per 255, arrotondati, ridanno esatti tutti e 48 i canali [calcolato, C dyes].

### 1.2 Perché il colore delle texture

- È il colore che il gioco stesso moltiplica su una texture grigia, cioè ciò che fa la nostra tuta. Un cuoio mai tinto, tinto una volta, prende proprio quel valore: `DyeableLeatherItem.dyeArmor` su 1.20.1, `DyedItemColor.applyDyes` su 1.21.1. Anche i disegni degli stendardi si tingono con lui (`BannerRenderer`) [bytecode].
- Le altre due colonne servono ad altro (fuochi, scritte sui cartelli) e cambierebbero le tinte: il verde dei testi è `00FF00`, il lime dei fuochi `41CD34`.
- La pecora scurisce: usa `E6E6E6` per il bianco e tre quarti del valore per le altre [bytecode]. Quindi la tuta ha il colore del cuoio tinto e degli stendardi, non quello della pecora.

### 1.3 Accanto ai colori del livello

Primario `8A6F52`, secondario `4A4F55`, uguali per i cinque livelli e per i due telai [letto, `client/TierPalette.java:13,15,21-32`; `ART:103`; P:240].

| coppia, colori piatti [C distanze] | dE | che cosa vuol dire |
|---|---|---|
| Gray e secondario del livello | 2,8 | differiscono di 3, 0 e 3 livelli su 255: la stessa vernice |
| Brown e primario del livello | 10,7 | vicini, il marrone è più rosso |
| Black e secondario del livello | 16,1 | si distinguono |
| Light Gray e primario del livello | 20,1 | si distinguono |

Il bianco `F9FFFE` sta entro il 4 % dal bianco puro `FFFFFF`: la misura `colore FFFFFF` lo conta (§4.4).

### 1.4 Riconoscere una tinta e chiamarla

- `getItem() instanceof DyeItem` e `getDyeColor()` ci sono su tutte e quattro [bytecode]. `DyeColor.getColor(ItemStack)` e `getTag()` ci sono solo su `1.20.1-forge` e `1.21.1-neoforge`: non usarli.
- I nomi inglesi sono già nel gioco: `item.minecraft.<nome>_dye` ("Light Gray Dye") per l'oggetto, `color.minecraft.<nome>` ("Light Gray") per il colore [letto nei due jar fabric; negli altri due il file delle lingue non c'è: dedotto uguale]. Nessuna chiave nuova.
- Anche il suono `SoundEvents.DYE_USE` c'è su tutte e quattro [bytecode].

### 1.5 Che cosa legare con i test

- `DyePaletteTest` (M4:428) fissa sedici valori e nomi, ma da solo non si accorge se il gioco è diverso. Serve un confronto con `DyeColor`: su 1.20.1 i tre `float` × 255 arrotondati, su 1.21.1 l'ARGB senza alfa.
- **Il confronto va in un test in mondo**, non in un JUnit. Senza avviare il gioco la classe si carica sui due fabric e su `1.21.1-neoforge`, ma su `1.20.1-forge` lancia "Not bootstrapped": lì il costruttore crea anche i tag della tinta [misurato, C Tinta].
- Le tinte sono già copiate in `tools/art/gui_layout.py:203-206` (nomi italiani, per le anteprime) e i colori del livello a `:207`: nessun test le confronta con il codice.

## 2. Dal colore al pixel

### 2.1 La catena

1. **Il dato.** `core/armor/Appearance.java:10-34`: `(primary, secondary, decals)`, 24 bit o `UNPAINTED` = −1. Nessun metodo cambia un colore solo: chi dipinge deve ricopiare le decalcomanie, `new Appearance(p, s, vecchio.decals())`. `FrameState.setAppearance` (`core/frame/FrameState.java:206`) lancia se lo slot è vuoto [letto].
2. **La vista.** `compat/client/SuitView.java:54-65` mette il colore del livello al posto di `UNPAINTED` (`resolve`, `:81-83`) e lo stato visivo dalla condizione (`:72-79`). La stazione fa lo stesso in `client/StationLayout.java:421-434` [letto].
3. **L'osso.** Ogni pezzo ha dodici ossa, `piece<Slot>_s<0-3>_p1|_p2|_n`; se ne vede uno stato solo. `compat/client/SuitBoneRules.java:147-158` dà all'osso il primario, il secondario, o bianco se è neutro o del telaio [letto].
4. **Il disegno.** `compat/impl/client/SuitRendererImpl.java:187-195` passa quel colore al vertice, e il gioco lo moltiplica per il texel [letto].

**Non c'è una maschera dei colori.** La regione è l'osso; l'unica immagine-maschera è quella delle luci. Le toppe di `p1` e `p2` sono grigie nell'atlante: scarto massimo fra i canali 7 livelli oggi, 2 nel pesante [misurato, C misure].

### 2.2 La luce delle facce

Colore sullo schermo = texel × tinta × faccia × luogo.
- **Faccia** [calcolato dalle costanti del gioco, `tools/client/suit_reference.py:225-228`, provate pixel per pixel]:

| | in su | davanti e dietro | fianchi | in giù |
|---|---|---|---|---|
| nel mondo | 1,000 | 0,740 | 0,497 | 0,400 |
| nell'anteprima della stazione | 1,000 | 0,820 (mai oltre 0,83 se verticale) | 0,48 e 0,52 | 0,400 |

- **Luogo**: di giorno 251/255, nella scatola chiusa 25/255, nell'anteprima 252/255.

Per questo una tinta si vede a metà della sua luce: il bianco (249, 255, 254), di fronte e di giorno, sulla tuta è in media (134, 138, 135) oggi e (129, 132, 130) nel pesante [C distanze]. **La stessa tinta è quasi uguale sui due telai**, a pezzi interi.

### 2.3 Le regioni, pezzo per pezzo

Per stato; i quattro stati hanno le stesse forme. Texel distinti dell'atlante, area in blocchi quadrati, luce media del grigio (0-255) negli stati 0/1/2/3 [misurato sui due `geo` e sui due atlanti, C texel].

**Oggi** (atlante 512²):

| pezzo | zona | cubi | texel | area | luce 0/1/2/3 |
|---|---|---|---|---|---|
| elmo | p1 | 6 | 2687 | 7,48 | 133/107/80/42 |
| | **p2** | 2 | 646 | 1,34 | 144/114/83/45 |
| | n | 5 | 226 (102 accesi) | 0,42 | 51/40/34/27 |
| torso | p1 | 33 | 7442 | 22,41 | 128/99/71/40 |
| | **p2** | 17 | 1446 | 4,44 | 134/101/74/40 |
| | n | 7 | 340 (42 accesi) | 1,29 | 59/46/33/25 |
| ogni braccio | p1 | 4 | 1073 | 2,26 | 142/108/75/40 |
| | **p2** | 4 | 350 | 0,74 | 134/104/71/36 |
| ogni gamba | p1 | 77 | 4522 | 4,52 | 131/102/74/41 |
| | **p2** | **0** | **0** | **0** | — |

**Pesante** (atlante 1024²):

| pezzo | zona | cubi | texel | area | luce 0/1/2/3 |
|---|---|---|---|---|---|
| elmo | p1 | 12 | 772 | 1,76 | 139/110/82/63 |
| | **p2** | 35 | 1884 | 4,04 | 122/97/73/55 |
| | n (gli occhi) | 6 | 5 (tutti accesi negli stati 0-2, 3 su 5 nello stato 3: **corretto nella verifica**) | 0,02 | 103/94/85/57 |
| torso | p1 | 71 | 15501 | 30,60 | 172/137/102/77 |
| | **p2** | 26 | 7111 | 23,16 | 185/147/110/83 |
| | n | 1 | 610 | 1,18 | 45/41/36/34 |
| ogni braccio | p1 | 22 | 4248 | 8,20 | 152/121/90/68 |
| | **p2** | 7 | 1008 | 1,95 | 188/150/110/84 |
| | n | 2 | 69 | 0,13 | 55/50/45/42 |
| ogni gamba | p1 | 32 | 7138 | 13,78 | 172/137/102/77 |
| | **p2** | **20** | **2528** | **4,83** | 196/155/116/88 |

- Sommando i quattro stati, come fa M4:243, i cubi secondari sono: oggi 8, 68, 16, 0; pesante 140, 104, 28, 80 (elmo, torso, braccio, gamba).
- Arto destro e sinistro usano le stesse toppe (100 %) [C texel].
- Sull'elmo del pesante il secondario è più grande del primario (4,04 contro 1,76 blocchi quadrati): chi dipinge solo il primario cambia poco quell'elmo.

**Quanto se ne vede**, pixel in uno scatto 960 × 540 [C tuta; per l'anteprima C extra]:

| vista | p1 | p2 | neutro | telaio nudo |
|---|---|---|---|---|
| oggi, di fronte a 6 blocchi (29 892) | 60 % | 16 % | 4 % | 20 % |
| oggi, da dietro | 27 % | 6 % | 2 % | 65 % |
| pesante, di fronte a 9 blocchi (20 458) | 48 % | 30 % | 1 % | 21 % |
| pesante, da dietro | 50 % | 20 % | 0 % | 30 % |
| oggi, nell'anteprima della stazione (26 210) | 56 % | 15 % | 4 % | 25 % |
| pesante, nell'anteprima della stazione (18 902) | 49 % | 27 % | 1 % | 23 % |

Da dietro, il telaio di oggi mostra poco colore: due pixel su tre sono metallo, spie o vetro.

### 2.4 I quattro stati

L'usura è dipinta nel grigio, quindi la tinta la moltiplica. Sulle zone tinte può essere solo più scura o più chiara: ruggine e metallo nudo stanno solo nella zona neutra [letto, `tools/art/paint.py:393-395`].

| | luce media p1, stati 0/1/2/3 | rotto su intero | come |
|---|---|---|---|
| oggi | 130/102/74/40 | × 0,31 | sporco × 0,70 e carbone (44, 42, 40) su gran parte della faccia (`tools/art/paint.py:397-410`) |
| pesante | 168/134/100/76 | × 0,45 | piastre × 0,80, 0,60, 0,46, più bruciature × 0,55 (`tools/art/heavy_design/wear.py:27-29,61,94`) |

Il telaio di oggi rotto lascia alla tinta un terzo della luce: è lì che i colori scuri si perdono (§3.4).

### 2.5 Le decalcomanie

Due facce per telaio, `pieceTorso_decal` e `pieceLeftArm_decal`, trasparenti e sempre nascoste [letto, `compat/client/SuitBoneRules.java:72-76`; C texel: 49 texel oggi, 196 nel pesante, nessuno opaco]. La 4b-2 non le disegna: deve solo non cancellarle dal dato (§2.1).

### 2.6 Le luci

- Le ridisegna `GlowLayer` (`compat/impl/client/SuitRendererImpl.java:229-275`) dopo la tuta: accese a luce piena, spente con `0x383838` e la luce del posto.
- **Anche quella passata moltiplica per il colore dell'osso**: un texel acceso sotto un osso `p1` o `p2` prenderebbe la tinta.
- Oggi non succede in nessuno dei due telai: 0 texel accesi sulle zone tinte, in tutti gli stati [misurato, C texel].
- Il pesante ha un test che lo tiene (`test:art/HeavyGeometryTest.java:470-479`, `lightStaysOffRotatedAndPaintedCubes`). **Il telaio di oggi no**: `test:art/GlowMaskTest.java` non guarda le regioni.

### 2.7 Le gambe e la domanda 6

**Che cosa dice la risposta.** Il proprietario ha scritto "fai tu per me è uguale" il 18/12; "solo il primario" è la scelta di chi coordina (M4:523), fatta quando il pesante non aveva ancora la sua grafica (24/12). Il design del pesante lascia la decisione a questo pezzo (P:524, P:1219). La regola scritta in M4 è un'altra cosa ancora: le gambe non hanno il secondario **finché le loro ossa `_p2` non hanno cubi** (M4:243, M4:508).

| | oggi | pesante |
|---|---|---|
| cubi secondari per gamba, per stato | 0 | 20 su 52 |
| parte dell'area di una gamba | 0 | 26 % |
| parte della gamba che si vede di fronte | 0 | 38 % (1233 px su 3248); 14 % da dietro |
| parte di tutto il secondario che si vede di fronte | 0 | 40 % (2466 px su 6192) |
| lo stesso, nell'anteprima della stazione | 0 | 38 % (1944 px su 5140) |

**Se il secondario resta spento anche sul pesante**, ginocchia, griglie degli stinchi e stivali restano `4A4F55` per sempre, mentre petto e braccia cambiano. Con un secondario chiaro la tuta sembra lasciata a metà [a occhio, `dati/gambe-fronte.png`: quattro coppie, a sinistra le gambe spente, a destra accese].

**Se segue i cubi**, cioè acceso sul pesante e spento oggi:
- la regola chiede la corporatura: `PaintRegions.hasSecondary(build, slot)`. Il server ha `FrameState.build()` (`core/frame/FrameState.java:66`), il client `StationView.build()` (`core/station/StationView.java:54`), che viaggia già (`station/StationViewCodec.java:89`) [letto];
- il JUnit la lega a **tutte e due** le geometrie;
- cambiano i conti delle tinte [calcolato, una per regione]:

| | oggi | pesante, gambe accese | pesante, gambe spente |
|---|---|---|---|
| "All", primario | 6 | 6 | 6 |
| "All", secondario | 4 | 6 | 4 |
| preset intero | 10 | 12 | 10 |

- lo stesso pezzo gamba va su tutti e due i telai: un secondario dato sul pesante resta nell'oggetto e sul telaio di oggi non si vede, senza perdersi;
- un preset salvato dal telaio di oggi tiene per le gambe il secondario che c'è nel dato, di solito il colore del livello: applicato al pesante riporta lì le gambe, gratis.

### 2.8 Dove il colore non si vede

- **Come oggetto**: nessun gestore dei colori degli oggetti nella mod (`grep` di `ItemColor`, `tintindex` in `src/main`: 0), icone fisse, e il suggerimento (`content/PieceItem.java:132-140`) dice solo la durata. Un braccio rosso e uno blu sono uguali nell'inventario e nel pannello del telaio, che pure passa l'aspetto all'icona (`client/StationFramePanel.java:183-190`) [letto].
- **Nell'HUD**: la sagoma ha i colori della condizione, non quelli dei pezzi [letto, `client/HudModel.java:141-150`].
- **In prima persona** il braccio dipinto si vede (`compat/client/SuitBoneRules.java:115-132`) [letto].

## 3. Come si vedono

### 3.1 I fogli

Sedici tute per foglio, nell'ordine della tavolozza, primario = la tinta, secondario = quello del livello, di fronte. Sull'immagine c'è solo il nome inglese della tinta.

| file | che cosa |
|---|---|
| `foglio-oggi-interi.png`, `foglio-pesante-interi.png` | pezzi interi, luce del gioco di giorno. **I due per il proprietario** |
| `foglio-oggi-rotti.png`, `foglio-pesante-rotti.png` | pezzi rotti, stessa luce |
| `foglio-oggi-interi-visore-di-oggi.png`, `foglio-pesante-interi-visore-di-oggi.png` | gli stessi interi con il visore del repository senza modifiche: stesse forme e tinte, 12-16 livelli di differenza di luce in media, spie più vive del vero |
| `dati/gambe-fronte.png`, `dati/gambe-retro.png` | le gambe del pesante, spente e accese (§2.7) |
| `dati/tavolozza.png` | la tavolozza con la texture approvata, accesa sopra e velata sotto |
| `dati/confronto-livello.png` | livello, Brown, Light Gray, Gray sui due telai |

Il visore del repository non ha un README nella sua cartella: le istruzioni sono in `tools/art/README.md:414-490`. Il visore disegna le facce con una luce sua; i fogli "luce del gioco" usano una copia con quella del §2.2.

### 3.2 Quanto sono fedeli

La stessa formula, con la proiezione dell'anteprima della stazione (`client/SuitPreview.java:66-88`), contro scatti veri già nel repository [misurato, C anteprima, C anteprima_livello]:

| scatto vero | tinta | pixel dipinti | uguali (entro 1 livello) | uguali a un pixel vicino (entro il 4 %) |
|---|---|---|---|---|
| `m4a` stazione-aperta, `1.20.1-forge` e `1.21.1-neoforge` | `FF00FF` | 18 659 | 17 711 | 18 541 |
| `m4a` stazione-colori-suoi, `1.20.1-forge` | livello | 18 659 | 17 720 | — |
| `m4b` rotto, `1.20.1-forge` (stato 3) | livello | 18 659 | 17 612 | — |
| `m4p2` anteprima-0, `1.20.1-forge` e `1.21.1-neoforge` | `FF00FF` | 14 342 | 13 017 | 14 249 |
| `m4p2` anteprima-90, `1.20.1-forge` | `FF00FF` | 8 008 | 7 195 | 7 953 |

Nel mondo, la copia del visore usata per i fogli dà gli stessi pixel di `tools/client/suit_reference.py`, che è a zero errori contro il gioco (P:1187): 19 932 uguali su 20 458 per il pesante, 29 250 su 29 892 oggi [C controllo].

### 3.3 Tinta per tinta

Crepe = stacco di luce (L\*, da 0 a 100) fra il fondo della crepa e la piastra, pezzo rotto, di fronte, di giorno [C crepe]. Luci = dE fra la spia accesa e la piastra accanto, di giorno, pezzi interi: fessure del petto (oggi), occhi e cella (pesante) [C fessure, C luci]. Velo = dE fra il riquadro acceso e quello velato nella tavolozza [C velo].

| tinta | crepe oggi / pesante | luci: fessure / occhi / cella | velo | si confonde con (dE sulla tuta intera) |
|---|---|---|---|---|
| White | 11,8 / 19,2 | 32 / 30 / 31 | 38 | — |
| Orange | 6,2 / 11,6 | **15 / 22 / 13** | 36 | — |
| Magenta | 4,1 / 8,7 | 29 / 33 / 30 | 26 | Purple 8,8 |
| Light Blue | 6,5 / 12,1 | 47 / 46 / 46 | 36 | — |
| Yellow | 9,7 / 16,5 | 33 / 33 / 31 | 39 | — |
| Lime | 7,5 / 13,5 | 50 / 48 / 47 | 38 | — |
| Pink | 7,0 / 12,7 | 20 / 26 / 20 | 37 | — |
| **Gray** | **2,2** / 3,9 | 30 / 36 / 30 | 12 | **secondario del livello 1,8**; Black 8,3 |
| Light Gray | 5,9 / 11,5 | 28 / 31 / 27 | 32 | il metallo nudo [a occhio] |
| Cyan | 4,7 / 10,0 | 45 / 45 / 43 | 29 | — |
| Purple | 2,6 / 5,2 | 35 / 37 / 35 | 19 | Magenta 8,8 |
| Blue | **2,2** / 4,2 | 38 / 40 / 38 | 16 | — |
| Brown | 2,7 / 5,4 | 22 / 30 / 21 | 19 | primario del livello 7,0 |
| Green | 3,4 / 7,5 | 42 / 43 / 40 | 23 | — |
| **Red** | 2,7 / 5,2 | **15 / 25 / 15** | 20 | — |
| **Black** | **0,8 / 1,4** | 33 / 38 / 33 | **3** | Gray 8,3; secondario del livello 8,4 |
| (livello) | 3,6 / 7,7 | 24 / 31 / 23 | — | Brown 7,0 |

Le altre coppie, a pezzi interi, sono sopra 10. Sul pesante le stesse tre coppie scendono di quattro decimi al più; il grigio sta a 2,0 dal secondario del livello.

### 3.4 Pezzi rotti

- **Oggi**: 53 coppie su 136 sotto 10. Le peggiori: Gray-Black 1,3, Brown-livello 1,5, Light Gray-livello 2,9 (**corretto nella verifica**: mancava), Gray-Light Gray 3,2, Light Blue-Cyan 3,9, Magenta-Purple 4,2, Pink-Red 4,3, White-Light Gray 4,7, Purple-Blue 6,6, Lime-Green 7,3 [C distanze]. La tuta è quasi nera, il bianco sembra grigio scuro [a occhio].
- **Pesante**: 17 coppie sotto 10, le stesse ma più larghe (Gray-Black 2,4, Brown-livello 3,5, Magenta-Purple 4,7). Resta leggibile [a occhio].
- **Le crepe**: il nero le cancella; grigio e blu quasi, sul telaio di oggi. Nove tinte le mostrano meglio del primario del livello: White, Yellow, Lime, Pink, Light Blue, Orange, Light Gray, Cyan e, di poco, Magenta.
- **Critico (stato 2)**: solo il nero le nasconde (1,9 e 1,6); tutte le altre stanno sopra 6.
- Non è un difetto da correggere nella tinta: lo stato di un pezzo si legge comunque dalla barra e dalle scritte della stazione e dall'HUD.

### 3.5 Le luci

- **Rosso**: di giorno le tre fessure del petto di oggi quasi spariscono; sul pesante le barre della cella si confondono con le piastre attorno. Gli occhi da vicino si leggono, da lontano si perdono [a occhio].
- **Arancione**: sulle fessure di oggi la spia ha la stessa luce della piastra (stacco di 2 su 100) e resta solo la differenza di tinta; sulla cella del pesante è la peggiore delle sedici.
- **La cella di oggi** sta in mezzo al telaio nudo: nessuna tinta la tocca.
- **Al buio** ogni luce stacca: dE da 32 a 40 con tutte le tinte, a pezzi interi. Le tinte invece quasi non si riconoscono: nella scatola chiusa metà delle coppie sta sotto 3 e la più lontana, Lime e Purple, a 8 [C extra].
- **Spente** sono scure con tutte; su piastre rosse rotte spariscono, e va bene così.

### 3.6 La tavolozza

- Riquadro **nero** acceso e velato: dE 3,3. Chi guarda non capisce se la tinta ce l'ha. Il grigio è a 12, tutti gli altri sopra 16.
- Il riquadro **grigio** è uguale alla metà bassa del "predefinito" accanto (`474F52` contro `4A4F55`).
- I riquadri accesi più vicini fra loro sono Purple-Blue (14,5) e Magenta-Purple (14,9): si distinguono.

## 4. Le misure degli scatti

### 4.1 Le regole e le tinte piatte

Canali fra 0 e 1 [letto, `tools/client/arm_measure.sh:51-62,137,143`]:
- `magenta`: r > 0,2, b > 0,2, g < 0,45 r, g < 0,45 b;
- `luci`: r > 0,2, g < 0,45 r, b < 0,45 r; `braci`: la stessa con r > 0,08;
- `chiari`: luce sopra 40/255; `colore`: ogni canale entro il 4 %.

| tinta | g/r | g/b | b/r | entra in |
|---|---|---|---|---|
| Magenta | 0,392 | 0,413 | 0,950 | `magenta` |
| Purple | 0,365 | 0,272 | 1,343 | `magenta` |
| **Red** | 0,261 | 1,211 | 0,216 | **`luci` e `braci`** |
| Orange | 0,514 | 4,414 | 0,116 | nulla (g/r sopra 0,45) |
| Pink | 0,572 | 0,818 | 0,700 | nulla |
| Brown | 0,641 | 1,680 | 0,382 | nulla |
| Blue | 1,133 | 0,400 | 2,833 | nulla (g/r) |

Le altre nove, e i due colori del livello, sono lontane da tutte e tre le regole [calcolato, C misure].

### 4.2 Dipinte, faccia per faccia

Parte dei texel del primario che entra nella regola, in percento, pezzo intero / rotto, di giorno [calcolato, C misure]:

| | in su | anteprima, davanti | davanti | fianco | in giù |
|---|---|---|---|---|---|
| **oggi** Magenta | 66 / 8 | 62 / 5 | 60 / 3 | 45 / 0 | 32 / 0 |
| Purple | 60 / 3 | 54 / 1 | 50 / 1 | 25 / 0 | 4 / 0 |
| Red in `luci` | 65 / 7 | 61 / 4 | 59 / 3 | 42 / 0 | 29 / 0 |
| Red in `braci` | 97 / 64 | 95 / 57 | 94 / 51 | 74 / 15 | 65 / 7 |
| **pesante** Magenta | 97 / 62 | 94 / 27 | 92 / 15 | 76 / 0 | 40 / 0 |
| Purple | 92 / 15 | 87 / 0 | 82 / 0 | 24 / 0 | 6 / 0 |
| Red in `luci` | 96 / 54 | 93 / 19 | 91 / 11 | 70 / 0 | 29 / 0 |
| Red in `braci` | 100 / 97 | 100 / 94 | 100 / 93 | 98 / 79 | 96 / 54 |

L'ombra toglie texel, mai ne aggiunge: scurire non cambia i rapporti fra i canali, solo il minimo di 0,2. Le altre tredici tinte danno 0 su ogni faccia, a pezzi interi e rotti.

### 4.3 Una tuta intera dipinta

Tutte e due le zone della stessa tinta, di giorno, pixel [misurato sul disegno, C pixel]:

| | Magenta | Purple | Red in `luci` | Red in `braci` | `FF00FF` |
|---|---|---|---|---|---|
| oggi, fronte, intera | 21 528 | 18 324 | 21 502 | 22 592 | 22 127 |
| oggi, fronte, rotta | 1 283 | 305 | 1 139 | 18 516 | 2 819 |
| oggi, schiena, intera | 8 788 | 7 483 | 9 952 | 10 918 | 9 174 |
| pesante, fronte, intera | 14 479 | 12 892 | 14 257 | 15 992 | 15 628 |
| pesante, fronte, rotta | 5 656 | 292 | 4 700 | 14 434 | 10 741 |
| pesante, schiena, intera | 13 153 | 11 621 | 13 150 | 14 372 | 13 895 |

- Con i colori del livello `magenta` è 0 e `luci` è 65 (oggi, fronte), 1 364 (oggi, schiena), 0 e 192 (pesante): **una tuta rossa sommerge ogni conto delle luci fatto di giorno**.
- Nella scatola chiusa nessuna tinta entra in nessuna misura: lì una tuta di qualunque colore è innocua.

### 4.4 La tavolozza sullo schermo

A scala 2 ogni riquadro è 24×20 pixel, l'angolo del riquadro `i` è a (326 + 28·(i mod 8), 214 + 24·(i div 8)) [calcolato, C tavolozza, con la texture del mod].

| pixel in tutta la schermata | tutti accesi | tutti velati | senza tavolozza |
|---|---|---|---|
| `magenta` | **560** (280 Magenta + 280 Purple) | **320** | 0 |
| `luci`, `braci` | 280 (Red) | 184 | 0 |
| `colore FFFFFF` | 280 (White) | 0 | 0 |
| `colore 8A8A8A`, il grigio del pezzo rotto (`client/HudModel.java:50`) | 0 | 188 (White velato) | 0 |

Chi conta il bianco dei testi o il grigio del pezzo rotto deve quindi restare nel suo rettangolo, come fa già `m4b_shots.sh`. Una casella dei preset è 5×8, quindi 160 pixel; dodici per riga. I tre colori della legenda (`55FF55`, `FFFF55`, `FF5555`) non li tocca nessuna tinta.

**I quattro controlli che si rompono.** Vogliono che il magenta di tutta la schermata sia quello del ritaglio dell'anteprima, e nella schermata ora c'è anche la tavolozza:
- `tools/client/m4a_shots.sh`: `anteprima` (:371-378), `rotazione` (:380-390), `smontaggio` (:400-409);
- `tools/client/m4p2_shots.sh`: `anteprima` ai quattro angoli (:345-349).

Provato con lo script vero, incollando la tavolozza su quattro scatti veri, ritaglio / schermata: 18 582 / 19 142, 8 728 / 9 288, 14 146 / 14 706, 8 009 / 8 569 con la tavolozza accesa; velata, 320 di troppo. Tutti falliti [misurato, C incolla].

Non cambiano: le altre misure di `m4a` (differenze, con la tavolozza dentro `PANELS_RECT`), quelle di `m4b` (rettangoli della barra, del materiale e dei numeri), `luci` e `braci`, mai misurate con la stazione aperta [letto]. Nota: `m4a` e `m4p2` aprono la stazione in creativa, dove la tavolozza è sempre accesa; `m4b_shots.sh:316` in sopravvivenza.

### 4.5 Che cosa cambiare

**Consiglio: 0,45 diventa 0,30 nella regola del magenta**, dappertutto.

- `FF00FF` ha il verde a zero: passa qualunque sia il numero. Dove nulla la copre, una tuta dipinta così non perde un pixel [calcolato]. **Corretto nella verifica**: vista attraverso la barra degli oggetti ne perde, 15 in quattro scatti di `m4p2` (sotto) e 219-221 su circa 23 500 in `terza-persona` di `m3d`; nei 944 scatti archiviati delle ultime corse non cambia altro, e nessun controllo ne dipende [misurato].
- Le tinte: il rapporto più basso che un texel raggiunge, arrotondamenti compresi, è 0,403 per il magenta e 0,349 per il viola [C misure]. 0,30 sta sotto tutti e due.
- Con 0,30 la tavolozza dà 0 accesa e 0 velata, e i quattro scatti incollati tornano uguali (18 582 / 18 582 e così via). `luci` e `braci` non cambiano. Una copia dello strumento con 0,30 passa il suo `--selftest` [misurato, C incolla].
- Sui 176 scatti nel repository, 56 hanno del magenta: 52 danno lo stesso numero, 4 (`m4p2` oggi-accesa-giorno e oggi-spenta-giorno, due varianti) perdono 15 pixel di una riga dell'HUD, e lì nessun controllo conta il magenta [misurato, C soglia].
- 0,25 è troppo basso: lascerebbe fuori il mondo scurito dietro la schermata, (52, 13, 52), 1 272 pixel.

**I posti, da cambiare insieme:**

| posto | che cosa |
|---|---|
| `tools/client/arm_measure.sh:137` | la regola |
| `tools/client/arm_measure.sh:51-54` | il commento: con 0,30 i nomi di rarità epica (`FF55FF`, rapporto 0,333) non sono più magenta; il titolo dell'avviso delle ricette (`500050`) e il viola scuro dei testi (`AA00AA`) sì |
| `tools/client/README.md:334` | la stessa frase |
| `tools/art/gui.py:58-61` | la copia per i disegni |
| `test:client/SpriteSheet.java:151-157` | la copia Java; `test:client/StationLayoutTest.java:869-875` e `test:client/HudModelTest.java:238-244` sono altre due copie uguali: basta usare `SpriteSheet.magenta`, stesso pacchetto |
| `test:client/StationLayoutTest.java:298-311` | `noScreenColourIsMagentaForTheChecks` guardi anche i sedici colori di `DyePalette`: con 0,30 passano, con 0,45 no |

Da non toccare: la regola della lampada (`arm_measure.sh:143`, `tools/client/suit_reference.py:344`, `test:art/GlowMaskTest.java:131`), che ha lo stesso 0,45 ma è un'altra cosa; il disegno vecchio di `docs/superpowers/specs/anteprime/2026-11-19-m4/`.

Così restano vere le frasi che dicono "nessun colore della schermata è magenta" (`client/StationLayout.java:38-40`, `tools/client/m4a_shots.sh:111-114`); con 0,45 diventerebbero false.

**Alternativa**: nei quattro controlli togliere dal conto il rettangolo della tavolozza (220×44+326+214). Più righe da cambiare, e non copre le strisce dei preset, dove magenta e viola tornano.

**Il rosso** non chiede cambi di regola: basta non dipingere di rosso, né scattare con la stazione aperta, nei controlli di `luci` e `braci`.

### 4.6 Come provare una tinta

**I colori della prova: primario lime, secondario blu.** Non entrano in `magenta`, `luci`, `braci`; sono lontani fra loro e dai colori del livello; negli scatti veri non ci sono, con un'eccezione. **Corretto nella verifica**: il lime dà 0 in tutti i 176 scatti del repository, il blu dipinto c'è nei due sott'acqua dei Fabric, `vasca-spazio` di `m3c` (`282E70` 11 414 e 12 023 pixel, `282D71` 11 443 e 11 947, `2D337F` 6 693 e 6 296, `232862` 310 e 373) [misurato]. Il blu quindi non si cerca in uno scatto sott'acqua; nel ritaglio della stazione resta 0. Da evitare: White, Gray, Light Gray, Brown e Black (il mondo e la schermata ne hanno a migliaia), Light Blue nel mondo (4 448 pixel in uno scatto), Red, Orange, Magenta, Purple (regole di sopra o pixel veri).

Il colore da dare a `colore` non è quello della tinta: è quello che ne resta sulle piastre. Zona sola dipinta, pezzi interi [C anteprima_colore, C colore]:

| dove | telaio | Lime sul primario | Blue sul secondario |
|---|---|---|---|
| anteprima della stazione, `184x232+596+74`, angolo 0 | oggi | `538214`: 6 143 (solo il torso 3 409) | `282E70`: 1 815 (torso 933) |
| | pesante | `619717`: 2 506 (torso 604, sole gambe 1 278) | `2D337F`: 2 112 (torso 1 020, sole gambe 784) |
| nel mondo, di fronte, di giorno, a 6 e 9 blocchi | oggi | `497211`: 7 909 | `232862`: 2 064 |
| | pesante | `578715`: 2 766 | `282D71`: 2 294 |

**Corretto nella verifica**, per non confondere due scene: i numeri del mondo valgono con i piedi del telaio alla quota di chi guarda. Con il telaio di oggi sopra la stazione, un blocco più in alto, `497211` a 6 blocchi dà 7 341, la scena di prove.md §3.4, passo 20 [misurato con `tools/client/suit_reference.py`].

Con i colori del livello tutte e otto danno 0. Negli scatti veri: 0 nel ritaglio dei 30 della stazione per le quattro dell'anteprima, 0 negli 81 di `1.20.1-forge` per le quattro nel mondo.

**Tre controlli che si possono scrivere senza misure nuove:**
1. *In prova*: puntatore sul riquadro lime, senza clic: `colore` nel ritaglio da 0 a più della metà del numero della tabella; puntatore via: di nuovo 0.
2. *Pagato*: clic, puntatore via: il numero resta.
3. *Tavolozza*: `colore <RRGGBB della tinta>` nel suo riquadro 24×20 dà almeno 240 se è accesa e 0 se è velata; in un riquadro acceso di un'altra tinta al più 40. Prova l'ordine dei sedici e il velo. Vale per quindici tinte; **il nero no** (280 acceso, 196 velato) [C velo].

**Il telaio piazzato**, pixel per pixel: `tools/client/suit_reference.py` ha i colori fissi (`TINTS`, :130, usati a :193). Con due colori in più nella descrizione della tuta proverebbe tutte e due le zone, sui due telai, con lo stesso metodo che oggi dà zero errori.

## 5. Che cosa manca o è sbagliato

### 5.1 Nel design M4

| riga | dice | è |
|---|---|---|
| 31 | fra i non obiettivi "colore secondario delle gambe" | vale per il telaio di oggi; sul pesante è già disegnato |
| 146 | "Secondario" spento per le gambe | solo sul telaio di oggi |
| 153, 245 | "Costo: 1 Tinta rossa…", "Ti manca: 2 Tinta nera" | la mod parla solo inglese (M4:942): "Cost: 1 Red Dye", "You need: 2 Black Dye". Le chiavi ci sono già, `gui.redstone_exoframes.station.cost` e `.missing` (`en_us.json:104,107`) |
| 228 | "i valori RGB del primo intero del costruttore" | è il **secondo** intero; il primo è l'indice 0-15 [bytecode] |
| 228 | "Su 1.20.1 il gioco li tiene anche come tre `float`" | li tiene **solo** così: la tabella degli interi va legata al gioco con un test in mondo (§1.5) |
| 241 | il secondario del livello `4A4F55` | giusto; manca che la tinta grigia è quasi lo stesso colore |
| 243 | "oggi il pezzo delle gambe ha solo la regione primaria"; `hasSecondary(slot)`; "elmo 8 cubi, torso 68, ogni braccio 16, ogni gamba 0" | vero per un telaio su due; sul pesante 140, 104, 28, 80. La regola vuole la corporatura |
| 245 | "i colori restano sull'oggetto" | vero, ma nessuno li vede finché il pezzo non è montato (§2.8) |
| 252 | applicare: "il secondario salvo le gambe" | "dove la corporatura ha quella zona" |
| 366 | `.no_secondary`: "Legs have no secondary colour yet" | falso sul pesante, e "yet" promette ciò che nessuno ha chiesto |
| 428 | `PaintRegionsTest`: "le ossa `_p2` delle gambe senza cubi" | due geometrie, due attese |
| 508 | scelta 28: le gambe senza secondario finché le ossa non hanno cubi | sul pesante la condizione è già caduta |
| 796 | "il magenta e il viola della tavolozza per `arm_measure.sh`" | anche il rosso, per `luci` e `braci` |

**Manca in §5.9** ciò che chi costruisce chiederà: l'effetto del grigio sul secondario; che una copia dell'aspetto deve tenere le decalcomanie; che cosa si vede di un colore su un pezzo rotto; come si prova una tinta negli scatti; che la vista con il colore in prova tenga corporatura e luci (sta in P:994, non in M4).

### 5.2 In docs/arte/README.md

| riga | problema |
|---|---|
| 17-19 | una sola anteprima dipinta, del telaio di oggi (`armata-fronte-colori-3A6EA5-D9D9D9.png`), con colori che nessuna tinta fa. Del pesante nessuna |
| 25 | "Braccia e gambe non hanno parti neutre", "Il pezzo delle gambe ha solo la regione primaria": vero oggi; le braccia del pesante hanno 2 cubi neutri per stato, le gambe 20 secondari |
| 25 | "se dare di nuovo alle gambe una regione secondaria lo decide il proprietario": ha risposto il 18/12 (M4:523) |
| 101-105 | "Colori predefiniti del Rottame": giusta, uguale al codice (la tiene `TierPaletteTest`). Ma **delle sedici tinte non c'è una riga** in tutto il file |
| 180 | "qui sotto in 'Colori predefiniti del Rottame'": la sezione sta **sopra**, a :101 |

Da aggiungere, consigliato dopo :105: una sezione "Le sedici tinte" con i valori, i due fogli interi, e tre avvisi: il grigio è il secondario del livello, il nero cancella le crepe, rosso e arancione tolgono stacco alle luci di giorno.

### 5.3 Nella mappa del codice del 4/12

| riga | dice | oggi |
|---|---|---|
| 94 | `StationScreen.java` 387 righe, `StationLayout.java` 606 | 470 e 914; `StationView.java` 344, `StationAction.java` 141 [misurato, `wc -l`] |
| 97-102 | lo sfondo cuoce sei rettangoli della 4b | cinque: `pannello.preset`, `tavolozza`, `predefinito`, `preset.0`, `preset.1` (`test:client/GuiMapTest.java:42-43`); `riga.costi` è passata al codice |
| 543 | `PaintRegions` "con il JUnit sulla geometria" | sulle due geometrie |
| 548 | "il magenta e il viola"; `docs/memoria/mappa.md:134` | anche il rosso; la riga è `:143` |
| 354 e le altre larghezze | misure dei testi italiani | la mod è solo in inglese |
| 404, 567 | "Le sequenze girano in creativa" | `m4b_shots.sh:316,338` passa in sopravvivenza |
| 261 | l'icona del kit fuori da `check_art.sh` | c'è dentro (`tools/check_art.sh:150-155`) |

### 5.4 Nel codice

- Nessun test vieta un texel acceso su una zona tinta del telaio di oggi (§2.6).
- `DyePalette`, `PaintRegions`, `ColorPreset`, `PresetPlan`, il suono `PAINT` e i testi `.primary`, `.secondary`, `.tier_colour`, `.no_secondary` non esistono ancora. I numeri 32-48, 64-80, 96-98 e 100-102 si decodificano già (`core/station/StationAction.java:58-63`) e il server li ignora (`station/StationActions.java:246-247`) [letto].

## 6. I disegni

Per i colori **c'è tutto nella texture approvata** (`textures/gui/station.png`, nella mappa di `tools/art/gui_layout.py`): cornice della tinta, velo, anello del mouse, predefinito e il suo anello, striscia dei preset piena e vuota, i due pulsanti delle regioni, "applica" e "salva" nei quattro stati [letto; le costanti sono già in `client/StationLayout.java`]. L'anteprima approvata il 27/11 (`docs/superpowers/specs/anteprime/2026-11-27-m4d-grafica/schermata-960x540.png`) mostra tavolozza e preset. Il colore dei riquadri lo mette il codice, sotto la cornice.

Chiederebbero un sì nuovo solo: un velo diverso per il nero, un'icona colorata dei pezzi. Questa ricognizione non li consiglia.

## 7. Decisioni, rischi, punti aperti

**Decisioni**
1. **Gambe del pesante: acceso.** Regola per corporatura e slot, spento solo sul telaio di oggi. È la regola già scritta (M4:508) applicata ai due telai, e non chiede disegni; senza, un pesante dipinto resta a metà. Poiché la risposta alla domanda 6 è registrata come "solo il primario", chi coordina lo scriva apertamente nel design; se vuole il parere del proprietario basta mostrargli `dati/gambe-fronte.png`.
2. **Magenta a 0,30**, con i posti del §4.5 in un commit solo, **prima** di quello che disegna la tavolozza.
3. **Prove con lime e blu**, misura `colore`, numeri del §4.6; niente misure nuove.
4. **I sedici valori del gioco restano come sono**, grigio compreso: sono quelli che un giocatore conosce dal cuoio tinto e dagli stendardi. Dire al proprietario del grigio, del nero e del rosso, con i due fogli interi.
5. **`DyePalette` legata al gioco da un test in mondo**, oltre al JUnit.
6. **Un test sul telaio di oggi**: nessun texel acceso sulle zone tinte.
7. **Il colore di un pezzo come oggetto**: consigliata una riga grigia nel suggerimento con i nomi delle due tinte (solo testo, nomi dal gioco); se no, scriverlo fra i limiti noti.
8. **La sezione "Le sedici tinte"** in `docs/arte/README.md`, con i due fogli dopo il sì del proprietario.

**Rischi**
- Quattro controlli esistenti falliscono dal primo commit con la tavolozza, se la soglia non cambia prima.
- Chi compra il grigio per il secondario paga e non vede quasi nulla.
- Pezzi rotti dipinti di scuro: stato poco leggibile a occhio, soprattutto sul telaio di oggi.
- Un'icona velata e una accesa del nero sono quasi uguali: il conto delle tinte e "You need" devono dirlo a parole.
- Decalcomanie perse se chi dipinge rifà l'aspetto da due colori soli: nessuno se ne accorge fino a M5.
- La regola del magenta vive in cinque copie: se ne cambia una sola, test e scatti dicono cose diverse.

**Aperti**

| che cosa | che cosa lo chiude |
|---|---|
| 0,30 sugli scatti che non sono nel repository | un giro delle sequenze con il magenta (`m3d`, `m4a`, `m4d`, `m4p1`, `m4p2`) dopo il cambio: stessi numeri di prima |
| i numeri del §4.6 nel client vero | il primo scatto dell'anteprima con il primario lime: `colore 538214` vicino a 6 143 sul telaio di oggi |
| i nomi inglesi delle tinte nei due jar senza file delle lingue | uno scatto con il suggerimento di una tinta su `1.20.1-forge` |
| il secondario delle gambe del pesante | una riga di chi coordina nel design, o un sì del proprietario alle quattro coppie |

## 8. I file di questa ricognizione

Cartella `colori/`: i sei fogli `foglio-*.png`; `dati/` con script e immagini di servizio; `uscite/` con l'uscita di ogni script.

| script | che cosa dà |
|---|---|
| `dyes`, `Tinta` (in Java) | le sedici tinte dal bytecode dei quattro jar, e dalla classe vera caricata senza avviare il gioco |
| `texel` | cubi, facce, texel, area e luce di ogni zona, stato e telaio |
| `tuta`, `controllo` | il disegno nel mondo e il confronto con `suit_reference.py` |
| `distanze`, `crepe`, `fessure`, `luci` | dE fra le tinte, crepe, spie contro piastre |
| `misure`, `pixel`, `soglia`, `incolla` | le tinte nelle regole di `arm_measure.sh`; 0,45 contro 0,30 sugli scatti veri, anche con la tavolozza incollata (immagini in `prova-soglia/`) |
| `tavolozza`, `velo` | la tavolozza con la texture approvata |
| `anteprima`, `anteprima_livello`, `anteprima_colore` | l'anteprima della stazione rifatta, il confronto con gli scatti veri, i colori da cercare |
| `colore` | i colori da cercare nel mondo |
| `extra` | buio, quote dell'anteprima, luce delle facce nell'interfaccia |
