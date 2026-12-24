# Il generatore del pacchetto: `strumenti/genera.py`

Ricognizione per la 4p-3, 24/12/2026. `pacchetto:` è la radice del pacchetto estratto; `:N` senza altro è la riga N di
`pacchetto:strumenti/genera.py` (1943 righe, 101 112 byte, SHA-256 `e0ad5f05…88abb0d`). Marche: [letto], [misurato Mn] con il
comando in fondo (§14), [calcolato], [dedotto]. Il pacchetto e il repository non sono stati toccati.

## 1. In breve

1. Il generatore non legge nessun file, non usa rete né processi, non cancella nulla; scrive 7 file nella cartella sopra
   `strumenti/` (`:34`) [letto; misurato M1].
2. Eseguito su una copia con le opzioni di fabbrica rifà **tutti e 7 i file del pacchetto byte per byte**: 1527 cubi su 1527
   uguali, 0 texel diversi nell'atlante e nella maschera [misurato M2]. numpy installato qui = numpy fissato da
   `tools/art/requirements.txt` = 2.5.3. La condizione del design §4.1 punto 5 è quindi soddisfatta: il flusso di numpy resta.
3. Cella accesa: cambiano **84 texel** dell'atlante e gli stessi 84 della maschera, nient'altro. Occhi rossi: cambiano **20
   texel** dell'atlante e 18 della maschera, nient'altro [misurato M3]. Le due cose non si toccano.
4. **Una trappola**: l'ombra cotta (`bake_ao`) usa il prodotto di matrici di numpy, cioè la libreria BLAS. Su una CPU (o un nucleo
   BLAS) senza FMA un raggio radente cambia esito e **4 texel** dell'atlante (lo stesso nei 4 stati) cambiano, fino a 12 livelli
   [misurato M7, M8]. Si toglie scrivendo il prodotto per componenti: stesso file su tre CPU simulate [misurato M10].
5. Il 90 % del tempo è quell'ombra: 21,6 s di CPU su 24,1. Scartando i cubi lontani scende a 3,9 s con gli stessi conteggi, e
   l'intera corsa da 22-26 s a 6,6 s [misurato M6, M8, M10]; a macchina meno carica, da 15-18 a 5,6 [rimisurato].
6. Le parti morte sono poche: 171 righe. Una copia ridotta a 1772 righe rifà i tre file che servono byte per byte [misurato M9].
7. Le 86 ossa (nomi, genitori, perni, ordine) sono già quelle della mod; all'esportazione cambiano solo identificatore,
   `visible_bounds`, l'elenco vuoto delle ossa senza cubi, la scrittura del JSON e i nomi dei file [misurato M11].

## 2. Mappa del file [letto; righe contate con M5]

| Righe | Che cosa | Note |
|---|---|---|
| 1-24 | docstring | nome di terzi a 3 |
| 25-35 | import, `QUI`, `OUT`, `ORIG` | `sys` e `ORIG` mai usati |
| 37-49 | opzioni e costanti dell'atlante | §3 |
| 51-64 | `FACES`, `SIDES`, `GROUPS` (ossa e perni), `GROUP` (mai usato), `ZONES` | |
| 70-128 | `Cube`, lista globale `CUBES`, `mirror_x`, `mirror_rot`, `B` | `B` aggiunge il cubo e, per braccia, gambe e `sym`, la copia specchiata che riusa l'UV |
| 131-180 | `RB`, `rod_z`, `rod_x`, `lerp`, `sposta` | cubi ruotati su un asse |
| 183-288 | `disco_x`, `meno`, `solo_fuori`, `slab`, `rbox` (mai usata), `fetta` | dischi, scatola meno buchi, fetta ottagonale di 5 scatole |
| 291-299 | scala, piedi del pilota, abitacolo, finestra | le prime due servono solo al controllo delle giunzioni |
| 302-778 | `build()`: testa 303-388, busto 390-541, braccio 543-633, gamba 635-766, decalcomanie 768-778 | 477 righe in una funzione |
| 784-829 | `AX`, `face_rect`, `piece_key` (mai usata), `face_hidden`, `cull` | toglie le facce sepolte |
| 832-1013 | `ingombro`, `campioni`, `angoli_mondo`, `dentro_cubo`, `occultanti`, `esposta`, `zfight_ruotati`, `zfight_stessa_rotazione`, `zfight_report` | facce sovrapposte, anche fra cubi ruotati |
| 1019-1079 | `tx`, `face_dims`, `Shelf`, `pack`, `face_uv_json` | scaffali, ordine stabile per (−altezza, −larghezza) |
| 1085-1145 | `num`, `cube_json`, `bones(kind)`, `write_geo(kind)` | |
| 1151-1296 | tabelle `GRAY` e `RGBM`, `is_gray`, `lowfreq`, `base_face`, `chrome_face`, `dot` (mai usata) | base di ogni faccia |
| 1299-1614 | `feat`: 48 disegni di dettaglio, 40 usati | riceve `rng` e `f` e non li usa |
| 1617-1710 | `ao_occluders`, `rot_matrix`, `slab_hits`, `bake_ao` | ombra cotta: 9 raggi per texel, raggio 1,0 px |
| 1713-1749 | `paint_cube_face` | occhi, cella, dettagli, ombra |
| 1756-1775 | `TONO`, `tono` | curva sui percentili 10, 50 e 90 di **tutti** i texel di `p1`, poi di `p2` |
| 1778-1804 | `paint` | qui nasce il generatore casuale (1779) |
| 1810-1893 | `WEAR`, `walk`, `wear` | stati 1-3 |
| 1897-1943 | `TINTS`, `save_png`, `main` | |

576 cubi: 381 disegnati e 195 specchiati; 44 ruotati (24 su x, 20 su z); 1812 facce dipinte [misurato M2, M4, M6].

## 3. Opzioni, ingressi, uscite, chiamate

Nessuna opzione da riga di comando; solo costanti [letto]:

| Riga | Nome | Predefinito | Che cosa fa |
|---|---|---|---|
| 39 | `SCALA` | 2 | 2: atlante 1024, 4 texel per pixel; 1: atlante 512 |
| 40 | `ROTAZIONI` | `True` | `False`: cubi dritti a gradini |
| 41 | `OCCHI_LUMINOSI` | `True` | `False`: occhi scuri e spenti. **Non è un interruttore innocuo** (§7) |
| 42 | `CELLA_ROSSA` | `False` | `True`: cella rossa e accesa |

- **Legge**: niente. **Scrive** in `OUT`: `exoframe-pesante-{vuoto,corazzato,completo}.geo.json` (1143-1144), `exoframe-pesante.png`,
  `-acciaio.png`, `-rottame.png`, `_glowmask.png` (1905, con Pillow).
- **Chiamate pericolose**: nessuna. Un controllo dell'albero sintattico trova solo gli import `json`, `math`, `os`, `sys`, `numpy`,
  `PIL` e due scritture; niente rete, processi, `eval`, `exec`, cancellazioni [misurato M1].
- **Un errore che non ferma**: se trova facce sovrapposte stampa un avviso ed esce con 0 (1934-1937). Oggi non ne trova.
- Gli `assert` (79, 80, 84, 124, 1793) spariscono con `python3 -O`: nella mod vanno scritti come errori.

## 4. I numeri casuali [letto; misurato M4]

Un solo oggetto: `np.random.default_rng(1234)` (`:1779`, PCG64), passato a `paint` e poi a `wear`. Una "uscita" è un numero grezzo da 64
bit del flusso. Pittura: uscite 0-142 075; usura: 142 076-145 441.

| Riga | Dove | Metodo | Chiamate | Uscite | Quando |
|---|---|---|---|---|---|
| 1210 | `base_face` | `normal(0, noise, (h, w, 1))` | 1812 | 69 974 | sempre, anche con `noise` 0 (gli occhi) |
| 1185 | `lowfreq` | `normal(0, 1, …)` | 1741 | 24 336 | se il materiale ha `mott` |
| 1214 | `base_face` | `random((h, w))` | 952 | 40 130 | se ha `speck` |
| 1239 | `base_face` | `normal(0, 1, …)` | 976 | 7 552 | se ha `checker` |
| 1732 | faccia sud della cella | `random()` | 84 | 84 | per colonna, poi per riga; uscite 11 019-11 102 |
| 1856-1857 | graffi | `choice`, `integers` | 3 + 122 | 119 | stati 1, 2, 3 |
| 1817-1825 | `walk` | `choice`, `random` | 2002 | 1671 | dentro ogni graffio e ogni crepa |
| 1860 | ammaccature | `choice` | 3 | 306 | stati 1, 2, 3 |
| 1866-1867 | crepe | `choice`, `integers` | 2 + 50 | 50 | stati 2, 3 |
| 1870, 1875 | bruciature | `choice`, `random` | 2 + 1184 | 1220 | stati 2, 3 |

- **Ordine**: i cubi nell'ordine di dichiarazione (gli specchiati e le decalcomanie non estraggono), le facce visibili nell'ordine
  di `FACES`, e dentro una faccia 1210, 1185, 1214, 1239. Poi, per ogni stato, graffi, ammaccature, crepe, bruciature.
- **Per parte**: testa 0-8 378 (182 facce), busto 8 379-84 554 (811), braccio 84 555-106 172 (343), gamba 106 173-142 075 (476).
- **Per materiale**: `plate`, `trim`, `trim_liscio` le quattro estrazioni; `f_arancio` 1210, 1185, 1239; `f_dark`, `f_steel`, `f_joint`,
  `f_ottone` 1210 e 1185; `trim_angolo`, `chrome`, `cell`, `n_dark`, `eye` solo 1210.
- L'ombra, i dettagli, il tono e la maschera non estraggono nulla. I nomi dei cubi non entrano nel flusso: rinominarli non
  cambia nulla [provato, §10.6].
- L'uscita 11 019 del design §10.1 è confermata.

## 5. Ripetibilità

**Con le opzioni di fabbrica** [misurato M2]: i 7 file sono uguali byte per byte a quelli del pacchetto.

| Che cosa | Qui | Fissato o CI |
|---|---|---|
| numpy | 2.5.3 | 2.5.3 (`tools/art/requirements.txt`) |
| Python | 3.13.18 | 3.12 (`.github/workflows/build.yml:32`), non provato |
| Pillow | 13.0.0 | assente nella CI: si usa `exo.write_png` |

**Tempo e memoria** [misurato M2, M3, M6]: 22-26 s di CPU (15-18 a macchina meno carica, rimisurato), 242 MiB di picco (27-32 s di orologio nei casi migliori, 206 s nel peggiore,
con la macchina occupata). Fasi, in secondi di CPU: ombra 21,6; resto della pittura 0,9; facce sovrapposte 1,3; usura 0,1; tutto il
resto sotto 0,3. `check_art.sh` di oggi ne usa circa 72 su questa macchina [misurato M12].

**Su altre CPU** [misurato M7], simulate con `OPENBLAS_CORETYPE` e `NPY_DISABLE_CPU_FEATURES` (con numpy 2.5.3 i nomi delle istruzioni sono a gruppi,
`X86_V3 X86_V4 AVX512_ICL AVX512_SPR`, separati da spazi; le impronte non cambiano né senza AVX-512 né senza il gruppo `X86_V3` [rimisurato]):

| Nucleo BLAS | FMA | numpy | Atlante |
|---|---|---|---|
| quello di qui, SkylakeX | sì | AVX-512 | del pacchetto |
| Haswell, Zen | sì | AVX2 | del pacchetto |
| Haswell | sì | senza AVX2 | del pacchetto |
| Nehalem | no | AVX-512; senza AVX2 | 4 texel diversi, scarto fino a 12 |
| Sandybridge | no | AVX-512 | gli stessi 4 |

- **La causa** [misurato M8]: un solo conteggio di raggi, 3 contro 4 su 9, nella faccia ovest del cubo `piastra piede` (`:751`), UV
  (868, 316, 22, 2). Texel (riga, colonna) (317, 873), (509, 873), (701, 873), (893, 873). Il raggio sfiora lo spigolo del cubo
  ruotato `punta int pendenza` (`:757-758`): entrata e uscita distano 7e-16, e decide l'ultima cifra del prodotto `@` a `:1708`. Gli altri `@`
  (`:1694-1695`) e la norma (`:1691`) hanno la stessa debolezza, ma oggi non cambiano nessun conteggio.
- **Il resto è solido**: fra una CPU e l'altra i valori prima dell'arrotondamento differiscono al più di 8,5e-14; i 13 che cadono
  su ,5 sono prodotti esatti (per esempio 225 × 0,82 = 184,5) e il più vicino degli altri ne dista 7,8e-7.
- **Il rimedio** [misurato M10]: prodotto per componenti e `math.sqrt` al posto di `@` e `np.linalg.norm` dentro `bake_ao`. Il file è
  identico su tre CPU simulate (AVX-512; Zen; Nehalem) e differisce dal pacchetto solo in quei 4 texel (149→137, 119→109, 89→82, 51→46).
- Arrotondare origini e direzioni dei raggi a 9 cifre non conviene: sposta 471 conteggi [misurato M8].

## 6. La cella accesa [misurato M3]

- Cambia **solo** il rettangolo UV (357, 25) 14x6 (righe 25-30, colonne 357-370): cubo 22 di `frameBody`, faccia sud. 84 texel
  nell'atlante e 84 nella maschera; geometria identica. Texel accesi da 44 a 128.
- Colori: spenta R 27-38, G 27-38, B 30-41; accesa R 159-239, G 24-73, B 14-35, media (199, 48, 25). Sono i numeri del design §10.1.
- È nella banda del telaio, quindi l'usura non cambia. Le 84 estrazioni avvengono prima della scelta del colore (`:1732`).
- Costo dell'accensione: la riga 42, oppure nel codice pulito il solo ramo 1734-1735.

## 7. Le luci

Tutti i texel accesi della maschera, con la cella accesa [misurato M5]. Le facce sono quelle del file `.geo.json`; `[n]` è la
posizione del cubo nel suo osso. Due facce nella stessa riga condividono i texel (copia specchiata).

| Luce | Osso, cubo, faccia | Rettangolo UV | Accesi (riga; colonne) | Colori |
|---|---|---|---|---|
| Sensore | `frameHead`[1] nord | (760, 0, 10, 11) | 2 (4; 761 e 768) | (230, 50, 30) |
| Spia busto | `frameBody`[71] ovest | (351, 0, 17, 14) | 4 (2-3; 359-360) | (186, 40, 24) |
| Spia busto | `frameBody`[72] est | (368, 0, 17, 14) | 4 (2-3; 376-377) | (186, 40, 24) |
| Spia busto, davanti | `frameBody`[77] nord | (490, 0, 3, 14) | 4 (2-3; 490-491) | da (215, 47, 28) a (230, 50, 30) |
| Spia busto, davanti | `frameBody`[78] nord | (502, 0, 3, 14) | 4 (2-3; 502-503) | da (225, 49, 29) a (230, 50, 30) |
| Spia avambraccio | `frameRightArm`[11] est, `frameLeftArm`[11] ovest | (846, 0, 12, 10) | 4 (1-2; 851-852) | (143, 31, 19) |
| Spia stinco | `frameRightLeg`[20] est, `frameLeftLeg`[20] ovest | (86, 0, 7, 17) | 4 (2-3; 88-89) | da (201, 44, 26) a (220, 48, 29) |
| Cella | `frameBody`[22] sud | (357, 25, 14, 6) | 84 (tutti) | §6 |
| Occhio interno | `pieceHelmet_s*_n`[0] e [1] nord | (346, 322 + 192 s, 2, 1) | 2 per stato, 0 in s3 | sotto |
| Occhio esterno | `pieceHelmet_s*_n`[2] e [3] nord | (348, 322 + 192 s, 2, 1) | 2 per stato | sotto |
| Coda dell'occhio | `pieceHelmet_s*_n`[4] e [5] nord | (409, 322 + 192 s, 1, 1) | 1 per stato | sotto |

Somma: telaio 26, occhi 5 + 5 + 5 + 3 = 18, cella 84; 128. La maschera copia i colori dell'atlante e altrove è tutta zero, come vuole
`GlowMaskTest` [misurato M5]. Spie e sensore nascono tutti (230, 50, 30) (`:1597`, `:1611`); li scurisce l'ombra cotta.
Le dichiarazioni: sensore 305-307, spie 431-432, 566 e 678-679, cella 423, occhi 382-384.

### Gli occhi

- **Cubi** (`:382-384`): tre, `sym=True`, zona `n`, materiale `eye`, in fondo alla tasca (`:326-332`) fra le piastre della faccia (`:374-381`).
  A 4 texel per pixel le facce nord sono 2x1, 2x1 e 1x1.
- **Formula** (`:1719-1727`): colore piatto (225, 240, 255) e `glow = True`. La riga 1723 (fila di sotto più scura) non scatta mai, perché
  l'altezza è 1 texel. Il colore di base a 1174 viene coperto. Niente ombra (1740), niente tono (zona `n`).
- **Il caso**: l'unica estrazione è quella di `base_face` con `noise` 0, 5 uscite (7 758-7 762). I valori non servono, ma le uscite si
  consumano: la chiamata a `base_face` deve restare, altrimenti cambia il rumore di tutto ciò che viene dopo.
- **Stati** (`:1840`, `:1881-1888`): il colore si moltiplica per 0,91, 0,82 e 0,703; in s3 i primi 2 texel (gli occhi interni) scendono
  ancora a 0,45 e si spengono.

### Rossi

Si cambia **solo il valore a 1721** (e, per pulizia, 1174; 1722-1723 si tolgono). `glow` resta `True` e il resto non si tocca.
Con (230, 50, 30), il rosso di spie e sensore [misurato M3]:

| Stato | Accesi | Prima | Dopo |
|---|---|---|---|
| s0 | 5 | (225, 240, 255) | (230, 50, 30) |
| s1 | 5 | (205, 218, 232) | (209, 46, 27) |
| s2 | 5 | (184, 197, 209) | (189, 41, 25) |
| s3, accesi | 3 | (158, 169, 179) | (162, 35, 21) |
| s3, spenti (898, 346-347) | 0 | (71, 76, 81) | (73, 16, 9) |

**Prova**: contro il pacchetto cambiano 20 texel dell'atlante e 18 della maschera, tutti nei rettangoli degli occhi; geometria identica. Con
la cella accesa, contro la sola cella accesa, ancora 20 e 18. Tutti gli altri texel sono uguali [misurato M3].

**Controprova**: `OCCHI_LUMINOSI = False` non cambia solo gli occhi. I texel accesi non si usurano, quindi spegnerli allunga l'elenco dei
texel usurabili (`:1843-1844`) e sposta le scelte dell'usura: 825 texel in s1, 2016 in s2, 3595 in s3, compresi i 5 degli occhi
[misurato M3]. Per rifare gli occhi si cambia il colore, mai `glow`.

Tutti questi rossi, anche i due spenti di s3, sono "rosso lampada" per `lamp_mask` (`tools/client/arm_measure.sh:134`, la regola in parole a :51:
r > 0,2, g e b < 0,45 r) [calcolato].

**Scelti dopo questo studio** (design §14.4): occhi (255, 40, 32) e, in s3, i due spenti a (48, 18, 14), che per quella regola non è rosso.
Nell'atlante: (255, 40, 32), (232, 36, 29), (209, 33, 26), e in s3 tre accesi (179, 28, 22) e due spenti (48, 18, 14) [ricalcolato]. Le tabelle qui
sopra, con (230, 50, 30), restano la prova del metodo: texel e conteggi sono gli stessi. Impronte al §10.5.

### Luminosità delle zone nell'atlante

Media di R, G, B sui texel opachi, con le opzioni di fabbrica [misurato M13]; gli stati 1-3 scuriscono, le tinte del gioco moltiplicano.

| Zona | Texel | s0 | s1 | s2 | s3 |
|---|---|---|---|---|---|
| `p1` | 27 659 | 168, 168, 166 | 134, 134, 132 | 100, 100, 98 | 56, 56, 54 |
| `p2` | 12 531 | 178, 178, 176 | 142, 142, 140 | 106, 106, 104 | 59, 59, 57 |
| `n` | 684 | 46, 48, 51 | 42, 43, 47 | 37, 39, 41 | 32, 33, 35 |
| telaio | 27 595 | 83, 80, 78 | come s0 | come s0 | come s0 |

## 8. Nomi di terzi e somiglianze [misurato M5]

- **Nomi di terzi**, 11 righe: 3, 308, 314 (due nomi), 321, 335, 369, 504, 732, 1234, 1528, 1755.
- **Blocchi di commento da riscrivere interi**, perché il nome sta dentro una frase di più righe: 308-321, 335-338, 369-373, 503-505, 732,
  1234-1235, 1752-1755; più la docstring (3) e il commento a fine riga 1528.
- **Commenti che dicono a che cosa somiglia o da dove viene una parte, senza nomi**, fuori da quei blocchi: 41, 292, 460, 478, 558, 582, 585, 598,
  613, 639, 663, 682, 698, 717, 742, 750, 1243, 1481, 1725, 1736. Nessun controllo di parole li trova: si rileggono a mano.
- **Rimandi al modello di oggi della mod** (innocui, da riscrivere come fatti): 14-19, 37, 40, 313, 427, 769, 771, 1569, 1753, 1801.
- **Costante della cartella esclusa**: riga 35, mai letta.
- I nomi stanno solo nella docstring e nei commenti: nessuna altra stringa e nessun identificatore li contiene, quindi la pulizia non può
  cambiare le uscite.

## 9. Le funzioni che tagliano gli spigoli

- **Nessuna funzione di `genera.py` porta il nome di quella dell'altra mod**: il nome compare solo nel commento a 335 [letto]. Il taglio lo
  fanno tre funzioni generiche: `RB` (131-135, cubo ruotato attorno al suo centro), `rod_z` (138-151) e `rod_x` (154-166), che mettono una lastra
  fra due punti; con `off_up` la faccia esterna passa per la linea dei due punti.
- **Dove servono da smusso**: solo l'elmo, 4 chiamate su 20: le lastre a 45 gradi dei fianchi (339), i tappi sottili 1/16 ai loro capi
  (341-343; costanti a 324) e le due pieghe della cresta (358-359): 8 cubi ruotati su 44. Le altre 16 chiamate sono pistoni, spallacci,
  sperone e cunei dei piedi [misurato M6].

| Chiamata | Righe | Cubi ruotati |
|---|---|---|
| lastre dei fianchi | 339-340 | 2 |
| tappi ai capi | 341-343 | 4 |
| pieghe della cresta | 354-359 | 2 |

- Gli altri tagli non ruotano nulla: `fetta` (251-288, ottagono di 5 scatole), `slab` (226-236, blocco a due scatole), `disco_x` (183-194).
- **Sembrano scritte dal pacchetto** [letto, giudizio]: stessi commenti in italiano, stesse firme (`group, zone, …, mat, name, sym, det`), stesso
  uso di `B` e `CUBES`, nessun cambio di stile, nessuna nota di licenza o di autore. La matematica è quella di base (punto medio, angolo,
  normale). Nessuna traccia di codice copiato.
- **Che cosa dicono le note del pacchetto**: la tecnica viene dalle note di un'altra mod, e il suo codice "non era leggibile dalla sessione"
  (`pacchetto:docs/2026-11-19-testa-<servizio>-design.md:8-13`). Una nota più tarda aggiunge che i **tappi** sono rifatti guardando il file di
  geometria prodotto da quella mod (`pacchetto:docs/2026-11-19-tuta-grande-design.md:28-31`, `pacchetto:LEGGIMI.txt:74-77`, `:335-338`): il risultato, non il codice.
  Quell'altra mod sembra un progetto dello stesso proprietario [dedotto dalle stesse note].
- **Se andasse riscritto qualcosa**, sono le righe 324 e 333-359: le quattro chiamate, non le tre funzioni.

## 10. Portarlo in `tools/art/`

### 10.1 Che cosa muore

Una copia ridotta in modo meccanico, 1772 righe invece di 1943 (1459 di codice), rifà byte per byte geometria completa, atlante e
maschera del pacchetto; la stessa con cella accesa e occhi rossi rifà quelli del §7 [misurato M9]. Tolto:

| Che cosa | Righe |
|---|---|
| Mai usati: `sys`, `ORIG`, `GROUP`, `TESTA`, `rbox`, `piece_key`, `dot` | 28, 35, 63, 461, 239-248, 794-796, 1290-1296 |
| Opzioni e rami spenti di `ROTAZIONI` | 37-42; 344-350, 360-368, 412-417, 514-521, 591-594, 608-612, 660-662, 689-692, 737-739, 763-766 |
| Rami spenti di occhi e cella | 1722-1723, 1725-1727, 1736-1737 |
| Dettagli mai disegnati | 1369-1371, 1443-1446, 1484-1487, 1494-1495, 1546-1547, 1551-1553, 1565-1567, e il primo nome a 1424 |
| Ramo `notch` di `fetta` | 255, 268-272 |
| Geometrie `vuoto` e `corazzato`, anteprime tinte | 1112-1114, 1897-1900, 1917, 1919-1924 |
| Metà dell'intestazione (il resto va riscritto) | 5-21 |

In più muoiono, senza contarli nelle 171 righe: i parametri mai passati (`RB` `piv`; `disco_x` `rot`, `piv`, `det_extra`; `slab` `sym`, `detb`; `fetta`
`notch`, `sym`; `feat` `f`, `rng`) e Pillow (31, 1903-1906). `SCALA_TUTA` e `PILOTA_PIEDI` (294-295, tolte dalla copia)
vanno nei controlli. Il generatore non contiene codice di confronto con materiale di terzi [letto; misurato M6].

Mai eseguiti ma **vivi**, perché sono i rami che trovano gli errori: 890, 900-903, 911, 938, 965, 1010, 1012, 1042; il resto di 881-911 e di
1010-1012 gira già con il modello buono [rimisurato con `sys.monitoring`: 88 righe eseguibili su 1502 non girano mai]. Vanno coperti con prove
negative. Così anche le difese: 179, 266, 1685, 1765, l'avviso 1935-1937 e il `raise KeyError` a 1614, che ferma il generatore se una parola di
`det` non è fra quelle di `feat`.

### 10.2 Moduli proposti

Come la stazione: un punto d'ingresso e un pacchetto accanto (`station.py` + `station_designs/`). Righe contate sulla copia ridotta
[misurato M9]; in tutto **1 850-1 950** con intestazioni e import [calcolato].

| File | Responsabilità | Contenuto | Righe |
|---|---|---|---|
| `tools/art/heavy.py` | ingresso: `--out`, ordine delle fasi, si ferma sugli errori | `main` | ~60 |
| `tools/art/heavy_design/shapes.py` | cubo, specchio, forme composte; nessun colore | 51-288 | ~210 |
| `…/upper.py` | testa, busto, decalcomanie | 303-541, 768-778 | ~220 |
| `…/limbs.py` | braccio, gamba | 543-766 | ~200 |
| `…/surfaces.py` | facce sepolte e facce sovrapposte | 784-1013 | ~230 |
| `…/atlas.py` | misure delle facce, scaffali, UV | 1019-1079 | ~75 |
| `…/export.py` | ossa e geometria | 1085-1145 | ~60 |
| `…/materials.py` | tabelle dei materiali, base di ogni faccia | 1151-1287 | ~145 |
| `…/details.py` | i 40 dettagli dipinti | 1299-1614 | ~300 |
| `…/shade.py` | ombra cotta e tono | 1617-1710, 1756-1775 | ~130 |
| `…/paint.py` | una faccia, tutto l'atlante, maschera | 1713-1749, 1778-1804 | ~65 |
| `…/wear.py` | stati 1-3 | 1810-1893 | ~90 |

- Il controllo delle giunzioni del pacchetto usa 18 nomi: `CUBES`, `Cube`, `build`, `rot_matrix`, `ingombro`, `dentro_cubo`, `face_dims`, `feat`, `RGBM`, `TPX`,
  `ABITACOLO`, `FINESTRA`, `ROTAZIONI` e le tre funzioni `zfight_*` [misurato, `grep -o 'G\.…'`], più `SCALA_TUTA` e
  `PILOTA_PIEDI` letti con `getattr` (C:392), che quel `grep` non vede. Riconosce i cubi **dal nome**: chi li traduce traduce anche i controlli.
- `pacchetto:strumenti/verifica.py` non usa il generatore e legge la cartella esclusa (riga 13): non si porta.
- `CUBES` globale diventa un oggetto passato fra le fasi, così le prove negative costruiscono modelli piccoli.
- Lingua, come `tools/art`: identificatori in inglese, commenti e messaggi in italiano (`tools/art/exo.py:99`, `:154`, `:212`).

### 10.3 Che cosa si riusa senza cambiare il risultato

| Da `tools/art` | Prova |
|---|---|
| `exo.write_png` | pixel uguali, blocchi IHDR, IDAT, IEND; atlante 264 KB [misurato M11] |
| `exo.dumps_json`, `exo.write_text` | valori uguali; il JSON passa da 1 367 062 a 711 806 byte (48 KB compressi) con identificatore, limiti e gli 8 `cubes: []` della mod; 711 705 se cambia il solo identificatore [misurato M11, rifatto] |
| `exo.TOP_BONES` + `heavy_placeholder.child_bones` | le stesse 86 ossa, stesso ordine, stessi perni [misurato M4] |
| `exo.FACES`, `exo.mirror_name` | stesso ordine; nomi dei lati |
| percorsi e nomi dei file di `heavy_placeholder.py` | gli stessi tre file |
| `compare_png.py`, lo schema di `selftest.py` | confronto e prove negative |

`child_bones` e le sue costanti (`heavy_placeholder.py`) vanno spostati nel nuovo `export.py`: il segnaposto sparisce.

**Non si riusano** [letto]: `exo.Box` e `exo.Model` (quarti di pixel su ogni cubo, 2 texel per pixel, atlante 512, nessuna rotazione);
`heavy_placeholder.subtract` (taglia x, y, z; `meno` taglia x, z, y e dà altri cubi); `paint.HashRng` e i materiali di `paint.py` e `pixel.py` (altro
rumore, altro aspetto).

### 10.4 Esportazione: pacchetto contro mod [misurato M11]

| Voce | Pacchetto | Mod (segnaposto di oggi) | Da fare |
|---|---|---|---|
| Identificatore | `geometry.exoframe_pesante` (1134) | `geometry.exoframe_heavy` | cambiare |
| Ossa: nomi, genitori, perni, ordine | 86 | 86, uguali anche a `exoframe.geo.json` | niente |
| Stati | s0-s3, stessi cubi, UV +192 righe | uguali | niente |
| Texture | 1024x1024 | 1024x1024 | niente |
| `visible_bounds` | 3, 3, [0; 1,25; 0] | 4, 6, [0; 3; 0] | valori del segnaposto |
| Ossa senza cubi | 14, senza chiave `cubes` | 14; gli 8 `piece*Leg_s*_n` con `cubes: []` | scrivere `[]` |
| Numeri | 4 decimali, interi se tondi | uguali dopo `dumps_json` | niente |
| Cubi | 1527, di cui 116 con `pivot` e `rotation` su un asse; niente `inflate` | 287, nessuno ruotato | i test accettino le rotazioni |
| Facce | 7365, di cui 2602 con `uv_size` negativo (copie specchiate) | 1722 | niente: la tuta di oggi ne ha già 2765 |
| Decalcomanie | un cubo, una faccia (nord; ovest), UV (0, 224) e (14, 224) 14x14 trasparenti | trasparenti | niente |
| Fine del JSON | senza a capo, `indent=1` | con a capo | `dumps_json` |

L'atlante usa il 18 % dei texel (telaio fino alla riga 45 su 224, ogni stato 67 righe su 192). Stringerlo sposterebbe ogni UV e farebbe
perdere il confronto con il pacchetto: non conviene farlo nella 4p-3.

### 10.5 Ordine dei lavori, con la prova di ogni passo

Impronta = SHA-256 dei byte RGBA grezzi 1024x1024 (`np.asarray(immagine).tobytes()`), indipendente dallo scrittore PNG [misurato M10].

| Passo | Atlante | Maschera | Texel cambiati |
|---|---|---|---|
| 1. Pulito e diviso, cella spenta, occhi di fabbrica | `5caac925c04597d7` | `a180d51b711839c5` | 0 e 0 |
| 2. Cella accesa | `dfbf02ca0efba0f3` | `db28a252c3489267` | 84 e 84 |
| 3. Occhi (230, 50, 30) | `1fe1cb24f4159764` | `6a62dabe9d9c6651` | 20 e 18 |
| 4. Ombra senza BLAS, cubi lontani scartati | `4ce55b72a1a26058` | `6a62dabe9d9c6651` | 4 e 0 |

Alla fine, contro il pacchetto: 108 texel dell'atlante e 102 della maschera. I primi tre passi vogliono una CPU con FMA. Le ossa
(`json.dumps` con chiavi in ordine, senza spazi) danno `bbc83fe5f6c50ea1` in tutti e quattro **se le ossa vuote non hanno la chiave `cubes`**, come nel
pacchetto; lette dal file che la mod scrive, con gli 8 elenchi vuoti di §10.4, danno `084f9a230016c2fd` [ricalcolato].

**Ordine e colori decisi dopo** (design §14.3): ombra prima degli occhi, occhi (255, 40, 32), poi occhi rotti (48, 18, 14). Ricalcolati qui da capo, i passi
3-5 danno `ca9360f48acdb0c0` / `db28a252c3489267`, `5740dc08cda5e78f` / `016865452245d9c5`, `91c13e01dd6a9ac4` / `016865452245d9c5`: gli stessi del design.

Ogni correzione della forma (per esempio una faccia sovrapposta) viene **dopo**, perché da lì il confronto con il pacchetto non vale più.

### 10.6 Che cosa sposta che cosa

| Si cambia | Cambia nell'atlante |
|---|---|
| Il colore di un texel di zona `n` o del telaio | solo quello (nelle zone `n`, con le sue copie negli stati) |
| Il colore di un texel `p1` o `p2` | può spostare i percentili di `tono`, quindi tutti i texel di quella zona |
| Lo stato acceso di un texel dei pezzi | l'usura di s1-s3 |
| Misura, numero, ordine o materiale di un cubo | il rumore di tutte le facce dopo, l'usura, le UV, l'ombra dei vicini, il tono |
| Il nome di un cubo, un commento | niente [provato: 574 nomi cambiati, stesse impronte]. Fanno eccezione i due delle decalcomanie (772, 776): sono nomi di ossa (1125) e chiavi di `DECAL_UV` (49, 1067), e non si traducono |
| La parola di un dettaglio dipinto (`det` in `build`; `feat` ne conosce 48, il modello ne usa 40) | è lei che sceglie il disegno: tradotta in un posto solo dà `KeyError` (1614) |

## 11. Decisioni per chi progetta

1. **Il flusso di numpy resta**, come eccezione scritta nel README: il risultato è quello del pacchetto, byte per byte. Un numpy nuovo può
   cambiarlo: allora si rigenera e si guarda.
2. **Ombra senza BLAS**: sì. Costa 4 texel, il più lontano da 149 a 137, e toglie l'unica dipendenza dalla CPU che si è trovata.
3. **Scarto dei cubi lontani nell'ombra**: sì. Stesso risultato, circa un terzo del tempo.
4. **Rosso degli occhi (230, 50, 30)**: è quello di spie e sensore e non muove altro. In alternativa il rosso della mod, `PAL['red']` (214, 36, 24)
   (`tools/art/paint.py:43`): stesso costo. Deciso poi: (255, 40, 32), quello delle immagini approvate (§7).
5. **Gli occhi interni spenti in s3**: tenerli, è il comportamento del pacchetto; vanno mostrati nell'anteprima.
6. **Nessuna opzione**, solo `--out`: le domande 1 e 2 hanno risposta.
7. **Le funzioni degli smussi si tengono**; si riscrivono i loro commenti (308-321 e 335-338).
8. **Le facce sovrapposte fermano il generatore**, con uscita 1.
9. **Struttura del §10.2**; l'atlante e le sue bande non si toccano.

## 12. Frasi da correggere nel design e nella ricognizione

`D` = `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, `R` = `docs/superpowers/specs/ricognizioni/2026-12-10-pesante.md`.

| Dove | Che cosa dice | La verità |
|---|---|---|
| `R:580` | `genera.py` com'è non è ripetibile byte per byte | lo è: 7 file su 7, con numpy 2.5.3; senza FMA cambiano 4 texel (§5) |
| `R:209` | non riprodotte le uscite di `genera.py` | riprodotte: quelle di fabbrica e quelle con la cella accesa; il controllo delle facce sovrapposte trova 0 casi; la luminosità delle zone è al §7; restano non provate `SCALA = 1` e `ROTAZIONI = False`, che non servono |
| `R:145` | la regola sta a `docs/memoria/regole.md:58` | oggi è alla riga 72 |
| `R:361` | un cubo in più sposta il rumore di tutti quelli dopo | è di più: anche il tono di tutti i texel di zona, prima e dopo, le UV, l'ombra e l'usura (§10.6) |
| `R:145`, `D:263` | gli smussi sono rifatti "dalle note" | la tecnica sì; i tappi vengono dal file di geometria prodotto dall'altra mod (§9) |
| `R:398` | riscrivere la tecnica se `genera.py` ne contiene una copia | non ne contiene: sono tre funzioni generiche (§9) |
| `D:262` | identificatori **e messaggi** in inglese, come il resto del codice | in `tools/art` gli identificatori sono in inglese, i messaggi e i commenti in italiano |
| `D:265` | se è identico il flusso resta, se no il ripiego | è identico: il ripiego del seme per faccia non serve |
| `D:224`, `D:268` | occhi bianco-azzurri, intanto; opzioni per le domande 1 e 2 | risposte del 18/12 (`D:238-239`): occhi rossi, cella com'è; nessuna opzione |
| `D:527` | le cifre in virgola mobile cambiano su un'altra architettura | anche su x86-64 senza FMA, finché l'ombra usa BLAS (§5) |
| `tools/art/README.md:55-56` | stessi byte su x86-64 con il numpy fissato | per il pesante è vero solo con l'ombra senza BLAS |

Giuste e confermate: 11 righe con nomi (`D:262`), uscita 11 019 e colori della cella (`D:582`), 84 estrazioni comunque fatte (`D:266`), 44 + 84 = 128
(`D:289`), `ORIG` mai usata.

## 13. Punti aperti

| Che cosa | Che cosa lo decide |
|---|---|
| Lo stesso file con Python 3.12 e la CPU della CI | la prima corsa di `check_art.sh` nella CI |
| Il flusso con un altro numpy | una corsa con un'altra versione, confrontando le impronte del §10.5 |
| Architettura ARM | una corsa su ARM |
| L'altra mod della tecnica è del proprietario? | una domanda a lui |
| Come si vedono 5 texel rossi per occhio nel gioco | l'anteprima, di fronte all'altezza della visiera |

## 14. Comandi delle misure

Cartella di lavoro `L` = `<scratchpad>/m4p3/generatore` (temporanea, fuori dal repository), script in `L/strumenti-miei`, copie del
generatore in `L/copia/<nome>/strumenti/genera.py`. Tutto con `nice -n 19 python3 -I`.

| Sigla | Comando | Che cosa dà |
|---|---|---|
| M1 | `audit.py genera.py` | import, scritture, chiamate vietate |
| M2 | `corri.py python3 copia/predefinito/…`; `confronta.py pacchetto copia/predefinito` | corsa, tempo, memoria, confronto |
| M3 | `varianti.py`, `corri.py`, `differenze.py` su `cella`, `occhi-rossi`, `occhi-spenti`, `cella-e-occhi` | texel cambiati |
| M4 | `flusso.py`, `flusso2.py` | estrazioni per riga, parte, materiale; ossa |
| M5 | `luci.py`, `nomi.py`, `morti.py` | luci, righe con nomi, tabella delle funzioni |
| M6 | `fasi.py`, `usati.py`, `usi.py` | tempi delle fasi, righe mai eseguite, chiamate |
| M7 | `margini.py` con `OPENBLAS_CORETYPE` e `NPY_DISABLE_CPU_FEATURES` | altre CPU, margini di arrotondamento |
| M8 | `raggi.py`, `raggi2.py`, `raggio.py` | conteggi dei raggi nelle forme provate |
| M9 | `riduci.py`, `corri.py`, `confronta.py`, `moduli.py` su `ridotto` e `ridotto-mod` | copia ridotta |
| M10 | `corri.py`, `confronta.py`, `impronte.py` su `veloce` | ombra senza BLAS, impronte |
| M11 | `riuso.py`; lettura dei tre `.geo.json` | funzioni di `tools/art`, differenze di esportazione |
| M12 | `tempo.py` su una copia di `tools/` e `src/main/resources` | tempo di `check_art.sh` (due FAIL attesi: mancava `resources-mc1.20.1`) |
| M13 | `zone.py copia/predefinito` | luminosità delle zone, righe usate dell'atlante |

Pronti per l'anteprima: `L/copia/cella-e-occhi/` (cella accesa e occhi rossi, resto identico al pacchetto).
