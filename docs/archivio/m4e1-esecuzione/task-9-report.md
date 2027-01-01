# Task 9 — Il velo sul colore del livello, alla stazione: rapporto

Checkout: `<scratchpad>/m4e1/cloni/velo`, ramo `m4e-velo`, BASE `db465a4a5f0bae277e908e2fca2296be3ca33c51`.
Prove: `/home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-9-prove/`.

**Stato: DONE.** Un commit, `478b803` "client, tools: il colore del livello ha il velo quando alla stazione non c'e' nulla da dipingere", firmato, non mandato. Albero pulito.

## Che cosa c'è

- **Il codice** (`client/StationPaintPanel.java`). `drawTierColour` riceve `veiled`, cioè `!StationPaintRules.paintable(view)`, e dopo la cornice disegna `TINTA_SPENTA` nell'angolo di ognuna delle due finestre di `tierColourWindow`. L'anello e il velo non ci sono mai insieme: senza nulla da dipingere `ring` è già null. Il commento della classe, che diceva "resta come da acceso", è corretto. Nessuna texture, nessun testo, nessuna regola nuova, nessun test in più.
- **La sequenza** (`tools/client/m4b_shots.sh`). Passo nuovo, "9 bis", fra il kit sul telaio e il kit nella tuta: in creativa (il passo 9 lo è già), a mano vuota, un clic destro apre la stazione sull'elmo, `@clic 222 260` sceglie la cella, il puntatore va nel punto neutro, scatto `cella-scelta`, Escape. Controllo nuovo, `velo-livello`. Ventidue scatti e ventitré controlli.
- **I documenti**: `tools/client/README.md` (il paragrafo di `m4b_shots.sh`, la riga del controllo, gli scatti da guardare), `docs/test-in-gioco/m4b-riparare-verniciare.md` (la casella più grande, il paragrafo e la tabella dei controlli, il passo 30) e **una frase di `docs/compat.md`** (vedi "Da sapere").

## Perché il passo sta lì

La scelta vive nel menu aperto (`StationMenu.selection`, che ogni apertura fa ripartire da `StationView.initialSelection`) e la regione nella schermata: chiusa la stazione si perdono tutte e due. Fra il passo 9 e il 10 la modalità è già creativa, quindi nessun `gamemode` in più e nessuna riga in chat; il passo 10 rimette da sé il kit in mano, la modalità e la posizione. Prova: nella corsa rossa e in quella verde le righe degli altri ventidue controlli sono uguali fra loro e alle misure scritte in testa allo script, al pixel, salvo `addosso`, che cambia un poco a ogni corsa.

## Il controllo `velo-livello`

Fra `cella-scelta` e `tutto` (lo stesso telaio, con l'elmo scelto):

- almeno `VEIL_MIN` = 160 pixel diversi in `24x20+552+216` e in `24x18+552+238`. È la metà dei 320 che cambiano in una tinta accesa quando prende lo stesso velo (la lime, fra `tinta-prima` e `colore-livello`, nel riquadro `20x16+468+216`), misurati su 1.21.1-neoforge;
- in tutta la vaschetta, `256x48+324+212`, tanti quanti nelle due finestre insieme. L'incarico non lo chiedeva: l'ho aggiunto perché senza passerebbe anche uno scatto in cui la schermata non si è aperta (480 e 432 pixel nelle due finestre, più del velo). Dice anche che le sedici tinte hanno il velo in creativa.

## TDD

**Rosso**, sul codice di oggi (`git diff --stat -- src` vuoto), `1.21.1-neoforge`:

    EXO_ACCEPT_EULA=true bash .../modelli/posto.sh bash tools/client/m4b_shots.sh 1.21.1-neoforge <cartella>

    KO predefinito-spento: cella-scelta contro tutto: primario pixel=0 riquadro=0x0+0+0; secondario pixel=0 riquadro=0x0+0+0; vaschetta pixel=0 riquadro=0x0+0+0 (atteso pixel >= 160 in 24x20+552+216 e in 24x18+552+238: ...)
    FAIL 1.21.1-neoforge: controlli falliti: predefinito-spento

Atteso: con la cella scelta il colore del livello si disegnava come acceso, quindi 0 pixel, come dice l'incarico. Gli altri ventidue `ok`. (In quella corsa il controllo si chiamava `predefinito-spento`; poi l'ho rinominato `velo-livello`, che è più corto e dice di che cosa parla. Misure e soglie sono le stesse.) Prove: `rosso/corsa.log`, `rosso/cella-scelta.png`.

**Verde**, con il codice nuovo, stesso comando:

    ok velo-livello: cella-scelta contro tutto: primario pixel=320 riquadro=20x16+554+218; secondario pixel=320 riquadro=20x16+554+240; vaschetta pixel=640 riquadro=20x38+554+218
    OK 1.21.1-neoforge: scatti in ...

Ventitré `ok` su ventitré, `log-check.txt` vuoto. Prove: `verde/corsa.log`, `verde/cella-scelta.png`. Dopo la corsa nello script sono cambiati solo i commenti; i soli controlli, rifatti con lo script del commit sugli stessi scatti, danno le stesse righe.

**Il controllo rifiuta** tre copie della cartella con un difetto messo apposta (`M4B_SOLO_CONTROLLI=1`; gli scatti in `difetti/`), e ogni volta cade solo lui:

| Difetto | Primario | Secondario | Vaschetta |
|---|---|---|---|
| lo scatto è il mondo, la schermata non c'è | 480 | 432 | 9596 |
| il velo nella sola finestra alta | 320 | 0 | 320 |
| la lime accesa in creativa anche con la cella | 320 | 320 | 960 |

## Lo scatto accanto alla A

Guardato (`verde/A-sopra-scatto-sotto.png`: sopra il disegno approvato, sotto lo scatto) e confrontato punto per punto dell'interfaccia con `accanto.py`, la vaschetta intera, 128x26 punti:

| Scatto | contro "1 A" | contro "1 B" |
|---|---|---|
| verde | **0 punti diversi**, scarto massimo 1/255 | 160 punti (le due finestre) |
| rosso | 160 punti | 0 punti diversi |

Il velo copre x 195-204, y 90-97 e y 101-108 della schermata: 10x8 punti in ogni finestra, come misurato sul disegno; nella finestra bassa arriva fino all'ultima riga, e la cornice non cambia.

## Comandi di fine task

| Comando | Esito |
|---|---|
| `./gradlew ... :build ... :collectJar` (quattro varianti) | `BUILD SUCCESSFUL in 1m 32s` |
| JUnit | 589 per variante, 0 falliti (589 prima) |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |
| `python3 -I tools/client/film.py --selftest` | saltato: `film.py` in questo checkout non c'è |
| `bash tools/run_gametests.sh` | quattro righe, qui sotto (`gametest.txt`) |

    OK 1.20.1-forge: 353 test obbligatori passati, nessun avviso fuori elenco
    OK 1.20.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-neoforge: 353 test obbligatori passati, nessun avviso fuori elenco

`git diff origin/main --stat -- src/main/resources ':(glob)src/main/resources-*/**'` è vuoto; `tools/log_allowlist.txt` e `graphify-out/` non cambiano.

## File cambiati

| File | Righe |
|---|---|
| `src/main/java/com/toxineren/exoframes/client/StationPaintPanel.java` | +18 −7 |
| `tools/client/m4b_shots.sh` | +54 −14 |
| `tools/client/README.md` | +4 −3, tutte nella parte di `m4b_shots.sh` |
| `docs/test-in-gioco/m4b-riparare-verniciare.md` | +4 −3 |
| `docs/compat.md` | +1 −1 |

## Autorevisione

- Riletta tutta la differenza. L'anello e il velo: una tinta con il velo l'anello ce l'ha (quando mancano le tinte), il colore del livello no; il commento del metodo lo dice così, senza generalizzare.
- Il nome del controllo e la terza misura sono scelte mie, dette sopra.
- Nessuno degli scatti di riferimento già nel repository mostra la schermata senza nulla da dipingere (cercati con uno script fra tutti quelli da 960x540 con la tavolozza: in ognuno il colore del livello è acceso): nessuno diventa vecchio per questo cambio. Nessuna immagine aggiunta o cambiata.
- Lo slot vuoto e "All" senza pezzi prendono il velo dalla stessa regola (`paintable`, provata da `StationPaintRulesTest.offPaintWidgetsSendNothing`), ma nel client vero si è vista solo la cella.

## Da sapere, per chi coordina

1. **`docs/compat.md` non era fra i file del task.** La riga 271 diceva "il predefinito resta come da acceso": i vincoli globali del piano danno la correzione a chi cambia il comportamento, quindi ho cambiato quella sola frase.
2. **Dopo le corse sulle quattro varianti** vanno aggiornate tre frasi che oggi dicono, com'è vero, che `velo-livello` è provato solo su 1.21.1-neoforge: in testa a `m4b_shots.sh` la fine del paragrafo sulla durata, nel README del client il paragrafo delle soglie, nella checklist la riga sopra la tabella dei controlli. Il commento di `VEIL_MIN` e la riga della tabella del README nominano la variante accanto alla misura: restano veri comunque.
3. **Se `cella-scelta` diventa uno scatto di riferimento** va aggiunto all'elenco della checklist ("Gli scatti di riferimento") e a quello del README ("OK non dice che..."): non l'ho fatto, perché l'immagine non c'è ancora.
4. **La checklist dice da quali jar vale** (dalla parte 4e-1): è per i jar della 4b-2, dove il colore del livello resta acceso.
5. **Le durate non le ho toccate.** Il passo aggiunge circa cinque secondi. La corsa verde è durata 302 s in tutto: 226 `client_shot.sh`, dentro i 191-243 scritti, e 76 i controlli, contro i 38-45 del README. Il controllo nuovo ne costa meno di uno: anche lo script della BASE, sugli stessi scatti, ci mette 101 s con un altro lavoro accanto. Vanno rilette con le corse sulle quattro varianti.
6. **`addosso`** ha dato 17904 e 17986 pixel: il secondo è poco sopra il massimo scritto per 1.21.1-neoforge (17946). La soglia (8940) non ne risente, e non ho toccato quel testo.
7. **Il grafo** è indietro su `StationPaintPanel.java`: `drawTierColour` ha un parametro in più.
8. Sulla macchina gira un `ffplay` senza più un padre (PID 18457), che non ho avviato io: l'ho lasciato stare.
