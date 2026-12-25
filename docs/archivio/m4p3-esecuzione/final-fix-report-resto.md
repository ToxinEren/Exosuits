# Ultima revisione della 4p-3, seconda metà delle correzioni: rapporto

**Stato: fatto.** Diciassette voci su diciassette, in sette commit. Tutti i comandi di fine lavoro sono verdi sulle quattro
varianti (516 JUnit e 318 test in mondo), la grafica ha le tre impronte approvate e i quattro jar sono uguali byte per byte a
quelli della BASE.

Checkout `<scratchpad>/m4p3/corregge-resto`, ramo `m4p3-corregge-resto`, BASE
`2ab2aeb519509c3a7a272393563244eecda82517`. Commit non inviati. Le prove citate stanno in `final-fix-resto-prove/`, accanto a
questo file; i file temporanei in `<scratchpad>/m4p3/tfix-resto/`.

## Commit

| Commit | Voci | Che cosa |
|---|---|---|
| `a2f8708` | 1 | build: le prove girano di nuovo quando cambia un file del repository che leggono |
| `17c88c2` | 2 | test: le toppe dell'elmo del pesante si leggono come numeri interi |
| `8478d15` | 3 | compat: nel Javadoc delle luci spente manca una parola |
| `1761411` | 13 | tools, client: al buio si vede anche una luce spenta disegnata a luce piena |
| `e7f378e` | 14, 15 | tools, client: la corsa si ferma anche se non si salva il file del giocatore |
| `91161e6` | 4-10 | tools, client: i testi dei controlli dicono quello che si misura |
| `8848d4a` | 11, 12, 16, 17 | docs: il pennello tenuto premuto, i cartelli e i menu in alto, il pesante quasi intero |

## Da sapere prima di unire

1. **Le braci cominciano da un rosso di 21, non di 20** come dice l'elenco: 0,08 di 255 è 20,4, e un pixel a 20 non conta. I
   testi dicono 21. Negli scatti giusti il rosso di quella tinta arriva a 9, nel difetto a 34 e 38: non cambia nessun esito.
2. **Il README ha due voci, non tre, sull'interfaccia visibile al buio** (voce 6): `m4p1_shots.sh` e `m4p3_shots.sh`. Il
   paragrafo di `m4p2_shots.sh` non ne parla, e non ho aggiunto nulla: lo dice la sua testata.
3. **`arm_measure.sh --selftest` qui ha impiegato da 37 a 52 s**, a macchina occupata; il README dice "circa 15 s", un numero
   preso a macchina libera. Con `braci` la prova fa una misura in più, circa un secondo. Non l'ho cambiato: va rimisurato a
   macchina libera.
4. **Il grafo in `graphify-out/` è indietro** rispetto al codice di questi commit (`GlowMaskTest.texels`, `measure_braci`).

## Voce per voce

### 1. I file del repository che le prove leggono (`build.gradle.kts`)

`tasks.test` dichiara i quattro file come ingressi (`repositoryFiles`, percorso relativo), con un commento che dice quale
prova legge quale file. Con `grep` nelle prove i file letti fuori da `src/` sono questi quattro; `ConfigFileTest`,
`ClientPrefsFileTest` e `RegistryFileTest` leggono solo cartelle temporanee.

Rosso e verde su 1.21.1-neoforge, in un clone usa e getta (`01-ingressi-dei-test.txt`):

| `SUIT_SCALE = 2.9` in `tools/art/exo.py` | Prima | Dopo |
|---|---|---|
| `:1.21.1-neoforge:test` | `UP-TO-DATE`, build passata | gira, `SuitScaleTest > matchesTheArtGenerator() FAILED`, `expected: <2.9> but was: <1.65>` (516 prove, 1 caduta) |
| lo stesso dopo `cleanTest` | `FROM-CACHE`, build passata | |

Rimesso 1.65, verde. Con una riga vuota in fondo agli altri tre file la prova gira, e Gradle dice perché: `Input property
'repositoryFiles' file ... has changed`, tre volte.

### 2. `GlowMaskTest`, le toppe dell'elmo

Un osso `pieceHelmet_*` senza `cubes` si salta; le misure della UV passano da `intValueExact`. Con la geometria guastata in un
clone (`02-toppe-dell-elmo.txt`):

| Guasto | Prima | Dopo |
|---|---|---|
| un osso senza `cubes` | cade con `NullPointerException: Cannot invoke "com.google.gson.JsonArray.iterator()"...` | verde |
| una UV a 8.5 | verde: troncata a 8 | cade con `ArithmeticException: Rounding necessary` |

### 3. `SuitRendererImpl`, il Javadoc di `UNLIT_COLOR`

"nessun texel conta fino a 0x46". Due righe al posto di due, quindi nemmeno la tabella delle righe del bytecode si muove.

### 4. `run_checks`

I controlli sui log di `m4p1_shots.sh` sono cinque (`mira`, `mosso`, `bordo`, `visuale`, `telecamera`), come dice già lo script.

### 5. Su quale variante sono misurate le misure del pesante

"I riquadri, i rapporti e i conti dei pixel del pesante, qui e accanto alle soglie, sono misurati su quella variante; i cinque
controlli sui log no: `mira`, `mosso` e `bordo` sulle quattro, e di `visuale` e `telecamera` lo dice la loro riga."

### 6. L'interfaccia visibile al buio

È un margine, detto così nelle tre testate e nelle due voci del README. I colori dei veri scatti, contati (`06-colori.txt`):
`cella-buio` 423, 174 fuori dall'interfaccia; `spento-buio` 341, 129 fuori; i tre di `m4p3_shots.sh` da 466 a 517, da 256 a 326
fuori. Un colore in più o in meno viene dai riquadri con cui si taglia l'interfaccia: ho tenuto i 173 e 128 dell'elenco, e per
`m4p3` scritto "più di 200".

### 7. Gli arrotondamenti di `REF_MAX`

"o dove due facce si incrociano (in retro 189;381 e 770;381)" e "in 200 prove per vista al più 30". Controllato sugli scatti veri
di tre varianti (`07-pixel-isolati.txt`: 15 e 23, 16 e 24, mai due vicini) e con il conto delle distanze (`07-incrocio.txt`):
in quei due pixel due facce perpendicolari stanno a 0,00004 blocchi una dall'altra, e lo spigolo più vicino è a 2 pixel. La
regola "un pixel dentro una faccia è un difetto" adesso aggiunge "e lontano da dove ne incrocia un'altra", nello script e nel
README. Ho adattato anche la riga `fronte` della tabella, che dava la stessa ragione.

### 8. `accovacciato`

Dice che da dietro passa anche un pilota rimasto in piedi, se Maiusc si perde in quella sola vista, e che la tuta china si guarda
in `china-retro`.

### 9. `china-oggi`

Dice ciò che si vede (guardato negli scatti di `task10` e in quelli finali di 1.21.1-fabric): spada e piccone escono dal fondo
degli avambracci, che coprono quasi tutti i pugni. `china-pugno` ha il suo confronto in piedi, `pugno-piccone`.

### 10. "Semplice", e gli occhi del pesante

Nel file italiano del gioco, uguale nelle due versioni, `options.graphics.fast` è "Semplice". Le tre altezze del README tornano con
`FrameBuild.HEAVY` (2,75 per 1,62, 1,27 e 0,4) e con le prove.

### 11. Il pennello (`docs/compat.md`, due posti)

Riletto `BrushItem` nei due jar di Fabric: comincia da un clic su un blocco mirato, poi a ogni tick rifà il suo raggio e spazzola il
blocco che quello colpisce; sul server nessuna distanza. "tranne il pennello" è diventato una frase sua.

### 12 e 17. `README.md` nella radice, riga 11

La mira la allunga un mixin del client, "e dalla parte 4p-3, qui sotto, anche secchi, barche e gli altri oggetti con un raggio loro
arrivano lontano come la mira"; e "così il pesante si vede quasi intero".

### 13. Le luci di una tuta spenta al buio: `braci`

`arm_measure.sh braci` è `luci` con il rosso da 0,08; la soglia è il terzo argomento di `lamp_mask`, e una variabile ereditata non
cambia né `luci` né `braci` (`13-ambiente.txt`). Lo usano `luci-fronte` e `luci-retro` di `m4p3_shots.sh`, e `luci-buio` di
`m4p2_shots.sh` per il solo `spento-buio`. I testi: le due testate, nel README le righe `luci-*`, la tabella dei modi, la
definizione, la riga d'uso e quella dei tempi.

- **Selftest.** Rosso con la sola riga attesa: `ERRORE: misura sconosciuta 'braci'` (`13-selftest-rosso.txt`). Verde: `OK arm_measure`.
- **Client vero, una volta, 1.21.1-neoforge**, con `int light = LightTexture.FULL_BRIGHT;` in un clone usa e getta (`13-client-vero.txt`).
  Script nuovo, uscita 1:

  ```
  KO luci-fronte: ... C e D, in 480x540+0+0, braci=74 riquadro=246x159+144+204 (atteso ... C e D braci=0)
  KO luci-retro: ... C e D, in 480x540+480+0, braci=231 riquadro=235x13+566+268 (atteso ... C e D braci=0)
  FAIL 1.21.1-neoforge: controlli falliti: luci-fronte luci-retro
  ```

  Script della BASE su una copia degli stessi scatti: cinque `ok`, uscita 0.
- **Copie degli scatti salvati** (`13-copie-m4p3.txt`, `13-copie-m4p2.txt`), script della BASE e script nuovi:

  | Scatti | BASE | Nuovi |
  |---|---|---|
  | quelli giusti | `OK` | `OK` |
  | `m4p3`, le luci spente a luce piena | `OK` | `KO luci-fronte` (78), `KO luci-retro` (230) |
  | `m4p3`, i tre scatti di giorno al posto di quelli al buio | `OK` | `KO luci-fronte` (93), `KO luci-retro` (236) |
  | `m4p2`, la cella spenta a luce piena | `OK` | solo `KO luci-buio` (588) |

  `occhi` passa ancora con uno scatto di giorno: lo tengono gli altri due, che stanno nella stessa scatola.
- **Verde sulle quattro varianti** (`13-varianti.txt`), i soli controlli su copie: `m4p3` e `m4p2` sugli scatti finali di
  1.21.1-fabric, 1.20.1-fabric e 1.20.1-forge. Quelli finali di 1.21.1-neoforge non c'erano ancora: lì ho usato gli scatti del
  Task 11 (`m4p3`) e del Task 7 (`m4p2`), anche loro con la grafica vera. `m4p1`, dove cambiano solo commenti: 1.21.1-fabric.

### 14. Il file del giocatore che non si salva

Dopo il secondo d'attesa `client_shot.sh` cerca `Failed to save player data for` nel log del server, e se c'è si ferma. Con il
README ("La chiusura" e i due paragrafi sulle uscite) e il design §13. Nei log salvati la riga non c'è mai: 1289 `gradle-server.log`,
513 `latest.log`, 1382 `server.log`; la hanno solo i due campioni fatti apposta il 24/12 (`14-15-chiusura.txt`).

Rosso e verde con un log di prova, che è quello di una corsa vera con la riga aggiunta (`14-prova-chiusura.sh`):

```
script vecchi  log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti          uscita 0
script nuovi   ERRORE: il file del giocatore non si e' salvato: "Failed to save player data for"
               in …/giocatore/gradle-server.log                                                  uscita 1
script nuovi, il log giusto                                                                      uscita 0
```

### 15. "dopo gli scatti il server non risponde..."

Adesso finisce con "(risposta in …/rcon.log, log del server in …/gradle-server.log)" (`14-15-chiusura.txt`).

### 16. Cartelli e menu dei blocchi molto in alto (`docs/compat.md`)

Una voce sua in "Limiti noti e rinvii", subito dopo quella degli oggetti con un raggio loro, con le quattro precisazioni.
L'ho ricontrollata nel bytecode delle quattro varianti (`16-bytecode.txt`) e con un conto mio (`16-conto.py`, `16-conto.txt`), che dà
gli stessi numeri dei due lettori: 110 celle con il menu che si chiude (dall'ottavo blocco, tutte dal decimo; si sale di 1 o 2), 256
cartelli già posati (dal quinto, tutti dal nono; di 1, 2 o 3) e 194 appena posati, che si riaprono salendo al più di tre.

## Comandi di fine lavoro

Su `8848d4a`, tutti in `99-comandi-di-fine.txt`:

| Comando | Esito |
|---|---|
| la build e i `collectJar` delle quattro varianti | `BUILD SUCCESSFUL in 1m 23s` |
| il conto dei JUnit | 516, 516, 516, 516; nessuno caduto o saltato |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh` | `OK sources`, `OK jars`, `OK data` |
| `check_art.sh` | `OK art`, con `3f9fa27f174102e5`, `6de9c9050a11c682`, `084f9a230016c2fd` |
| `arm_measure.sh --selftest` | `OK arm_measure` |
| `client_shot.sh --selftest` | `OK passi` |
| `measure_lib.sh --selftest` | `OK measure_lib` |
| `suit_reference.py --selftest` | `OK suit_reference: 49 casi` |
| `run_gametests.sh` | quattro volte `318 test obbligatori passati, nessun avviso fuori elenco` |
| `bash -n` sui cinque script cambiati, `git diff --check` | puliti |
| `git diff --stat 2ab2aeb -- tools/art src/main/resources` | vuoto |

**I jar non cambiano** (`98-jar.txt`, fatto con `98-jar.py`): costruiti dalla BASE in un clone suo e da qui, i quattro file sono
uguali byte per byte, da 515 a 528 voci ciascuno.
