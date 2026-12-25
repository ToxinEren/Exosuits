# Task 11, prima metà: la sequenza della fila, `m4p3_shots.sh`, sul segnaposto. Rapporto

**Stato: finito.** Un commit, `13b6ef7`, sul ramo `m4p3-fila` (BASE `a06f013`), non pubblicato. `m4p3_shots.sh 1.21.1-neoforge` sul segnaposto dà ciò che il brief annuncia: `fronte` e `luci-retro` `ok`; `retro`, `luci-fronte` e `occhi` `KO`, per le ragioni previste e verificate sugli scatti. Nessun altro `KO`. Gli Step 2-5 e la corsa con la grafica vera non sono di questa metà.

- Checkout: `<scratchpad>/m4p3/fila`
- Prove citate: `task-11-prove/`, accanto a questo file
- Scatti: `<scratchpad>/m4p3/corse/task11/1.21.1-neoforge/` (`passi/` la corsa dei soli passi, `m4p3/` quella della sequenza)
- Script usa e getta: `<scratchpad>/m4p3/t11/`

## Che cosa c'è adesso

| File | Che cosa |
|---|---|
| `tools/client/m4p3_shots.sh` (nuovo, eseguibile) | la fila di quattro pesanti: otto scatti, cinque controlli, `M4P3_SOLO_CONTROLLI=1` per i soli controlli. Stessa struttura di `m4p2_shots.sh` |
| `tools/client/measure_lib.sh` | solo il commento in testa: la sequenza nuova fra chi lo carica |
| `tools/client/README.md` | la sezione della sequenza con la tabella dei cinque controlli, la riga in "Uso", i tempi, "Cosa non copre", e il nome negli elenchi delle variabili |
| `tools/README.md` | il nome nell'elenco delle sequenze |

I passi sono quelli di RP§2.3, uguali uno per uno (53 fra comandi e passi del client; confrontati con quelli provati prima nel gioco). I controlli sono quelli della tabella comune del brief. Tre scelte da sapere:

- **C e D a zero** è una misura a parte (`arm_measure.sh luci` nella metà dello schermo dove stanno). `fuori=0` la implicherebbe già, ma così la riga lo dice e non dipende dal solo riferimento.
- **`occhi`** misura nel riquadro 72x30+444+267 tutte e due le volte, come nella tabella del brief (RP§2.4 lo vuole solo di giorno: al buio, fuori, ci sono le 126 luci di A).
- **I minimi della fila** sono 49990 e 48290, la metà di 99980 e 96592. Li ho ricalcolati sulla grafica approvata: tornano al pixel.

## Le corse nel client (1.21.1-neoforge, due)

1. **I soli passi**, prima di scrivere un controllo: `EXO_SHOT_STEPS_ONLY=true` → `OK passi: 26`; poi per davvero, uscita 0 in 183 s (compilava la variante). Ho guardato tutti gli scatti (gli otto, più i tre finali): quattro tute al loro posto, celle rosse su A e B e scure su C e D, pilastri rimasti nella scatola, interfaccia visibile solo al buio.
2. **La sequenza**, uscita 1 come deve, 145 s (139 il client, 6 i controlli), log senza avvisi del mod. Gli otto scatti differiscono da quelli della prima corsa di 0 pixel.

```
ok fronte: fila-fronte contro il riferimento pixel=133018 sbagliati=6 riquadro=399x192+193+189
KO retro: fila-retro contro il riferimento pixel=127228 sbagliati=182 riquadro=659x146+190+260 (atteso almeno 48290 pixel della fila, al piu' 20 sbagliati)
KO luci-fronte: buio-fronte attesi=0 luci=0 fuori=0 mancanti=0; C e D, in 480x540+0+0, luci=0 riquadro=0x0+0+0 (atteso attesi >= 1, fuori=0, mancanti=0; C e D luci=0)
ok luci-retro: buio-retro attesi=464 luci=464 fuori=0 mancanti=0; C e D, in 480x540+480+0, luci=0 riquadro=0x0+0+0
KO occhi: in 72x30+444+267, occhi-buio attesi=0 luci=0 fuori=0 mancanti=0; occhi-giorno attesi=0 luci=0 fuori=0 mancanti=0 (atteso in tutti e due gli scatti attesi >= 1, fuori=0, mancanti=0)
FAIL 1.21.1-neoforge: controlli falliti: retro luci-fronte occhi
```

(`m4p3-1.21.1-neoforge.log`; gli otto scatti in un foglio solo: `otto-scatti-segnaposto.png`. Dopo la corsa nello script sono cambiati solo commenti.)

**Il tempo è più corto di quello del brief**: 145 s a cache calde, non 180-200. Il README dice quello misurato.

**Perché cadono i tre `KO`** (`pixel-sbagliati.txt`, `sbagliati-retro.png`):

- `retro`: 176 dei 182 pixel sono le strisce dell'incavo della cella, 147 su C e 29 su B. Lì più facce del segnaposto stanno alla stessa distanza, e il gioco ne disegna una, il riferimento un'altra. RP ne calcolava 147: sono quelli di C. Gli altri 6 sono isolati.
- `luci-fronte` e `occhi`: zero pixel attesi, e zero luci in tutto lo scatto. Il segnaposto ha accesa solo la cella della schiena.

**I 12 pixel isolati** (6 davanti, 6 dietro) stanno ognuno sul bordo di una faccia: il centro del pixel ne dista meno di 1/256 di pixel. Sono arrotondamento, non un difetto.

## Il rosso e il verde

**numpy** (`rosso-numpy.txt`), con un `python3` finto senza numpy davanti nel `PATH`:

- Rosso, su una copia della sequenza senza la riga che lo chiede e con un `client_shot.sh` finto: il client parte, poi cinque `KO` con `misura-non-riuscita`, uscita 1.
- Verde, la sequenza vera: `ERRORE: manca numpy: python3 -m pip install -r tools/art/requirements.txt …`, uscita 2, nessuna cartella degli scatti, nessun processo del gioco. Lo stesso con `M4P3_SOLO_CONTROLLI=1`.

**I due controlli che sul segnaposto passano**, visti rossi su copie degli scatti veri (`rosso-controlli-segnaposto.txt`):

| Guasto | Che cosa cade |
|---|---|
| la fila manca; spostata di 2 pixel; scatto da dietro al posto di quello davanti | `fronte`: 133018, 23544 e 81240 sbagliati |
| cella di A spenta; di C accesa; di D accesa; nessuna luce | `luci-retro`: 188 mancanti; 276 e 188 fuori, con C e D non a zero; 464 mancanti |

**I tre che sul segnaposto possono solo cadere** potevano nascondere un errore che li tiene rossi per sempre. Li ho provati con la grafica approvata in una copia usa e getta e scatti finti: la fila disegnata dal riferimento sugli sfondi veri (`verde-e-rosso-grafica-approvata.txt`).

- Senza guasti sono `ok` tutti e cinque, con i numeri del brief: 99980 e 96592 pixel, 82, 230 e 184 luci.
- Undici guasti, uno alla volta: cade ogni volta il controllo giusto, e solo quello.
- Gli scatti veri del segnaposto contro la grafica approvata: cadono tutti e cinque.

Questa prova dice che i controlli funzionano, non che il gioco disegni bene la grafica vera: gli scatti finti li fa lo stesso riferimento. Lo dirà la corsa della seconda metà.

## Comandi di fine task (`fine-task.txt`)

`git diff --stat a06f013 -- src` è vuoto, quindi niente build, JUnit, `check_jars.sh` e test in mondo. I conti restano 502 e 316 perché `src/` non cambia: non li ho rifatti.

| Comando | Uscita |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |

## Rilettura del diff

Trovato e corretto prima del commit: l'aiuto che chiama il riferimento cambiava gli spazi in virgole anche nei percorsi, quindi una cartella con uno spazio nel nome avrebbe rotto tutti i controlli. Ora lo fa solo per la camera.

## Per la seconda metà

- **Testi da togliere o rifare** quando entra la grafica: il paragrafo "Finché nel gioco c'è il segnaposto" (testa dello script e README), i numeri fra parentesi accanto a `REF_MAX`, i "Provato su copie della cartella" del README, i tempi.
- **Al buio l'interfaccia non copre nessuna luce della grafica approvata**: il pixel più vicino è del mirino, a 8 da un occhio (`interfaccia-vignetta-bordi.txt`).
- **La vignetta non disturba**: la cella di A arriva a 0,88 del suo colore, e `luci` vedrebbe le luci vere fino a 0,52.
- **Un pixel sul bordo può avere un colore che nessuna faccia ha lì**: 5 dei 12 isolati prendono il texel accanto alla toppa. Con la grafica vera può succedere lo stesso; resta arrotondamento se è isolato.

## Da sapere per chi coordina

- **Unione di `tools/client/README.md`**: ho toccato anche righe che c'erano già, e i due altri rami possono averle cambiate. Sono la riga di numpy, l'elenco in testa a `measure_lib.sh`, le sei righe da `EXO_SHOT_SERVER_CONFIG` a `EXO_SHOT_AIM_LOG`, "Quanto dura" e "La grafica giusta…" in "Cosa non copre". La sezione nuova sta fra quella di `m4p2_shots.sh` e quella di `measure_lib.sh`.
- **Una tabella delle sequenze nel README non c'è**: ne fa le veci il blocco dei comandi in "Uso", e la riga è lì.
- **`README.md` alla radice** elenca le sequenze (riga 43) e non ha la nuova: è del Task 13.
- **`suit_reference.py` non l'ho aperto per cambiarlo**: resta il traceback noto per una UV oltre l'atlante. Non gli mancava nulla per questo lavoro; `--help` non è un'opzione (stampa l'uso con una riga `ERRORE:` ed esce con 2).
- **Il grafo è indietro**: non conosce `m4p3_shots.sh`.
