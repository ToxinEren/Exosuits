# Task 4u-b: i documenti della prima unione

Questo task non è una sezione del piano: lo scrive chi coordina dalla sezione "Se si divide in due unioni" del piano (`docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md`, in fondo), "La prima unione", e dagli Step 2-6 del Task 10, ristretti a ciò che c'è dopo il Task 4. Chi coordina ha deciso di unire la 4p-1 a `main` in due metà, la prima dopo il Task 4 (design exoframe pesante §6.1); il proprietario è d'accordo. Il Task 4u-a ha fatto le prove sulle quattro varianti e gli scatti di riferimento: i suoi risultati sono in `/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4u-a-report.md`. La seconda unione (Task 5-10) completerà la checklist, gli indici e i riporti.

Valgono i Global Constraints del piano (il piano senza le sezioni dei task sta in `/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/contesto-comune.md`, con "Testi"); le regole delle checklist PC sono quelle di `docs/memoria/come-si-fa.md`, sezione "Checklist PC". Documenti in italiano; le scritte della mod in inglese come stanno in `src/main/resources/assets/redstone_exoframes/lang/en_us.json`, quelle del gioco base in italiano dal file della lingua del gioco (`come-si-fa.md` dice dove), con l'inglese fra parentesi come nelle checklist di prima. Nessun nome di modelli o fornitori di IA, nessun dato personale ("il proprietario", "l'assistente sul PC"), nessun nome di terzi.

Stato del codice: i Task 1a-1d e 2-4 sono committati. Il pesante si indossa con `/exoframe debug wear heavy bare|scrap [stato] [colori]` e si piazza con `/exoframe debug place heavy bare|scrap`; ha la sua grandezza sui due lati (0,8 x 4,95, occhi a 4,455), il tipo `heavy_exoframe`, il riquadro e il culling del telaio piazzato, il primo tick e il riallineamento per tipo, l'uscita con V, la morte, l'ingresso (4,95 liberi), la raccolta che dà l'oggetto "Heavy Exoframe" (`heavy_exoframe`, fuori dalla scheda creativa, senza ricetta) e il suo uso per piazzarlo; il registro salva la corporatura. Il disegno è un segnaposto (design §4.5); il pilota, l'oggetto in mano, il braccio in prima persona, la testa della tuta e la portata hanno ancora le regole e i numeri del telaio di oggi.

## Step 1: la prima checklist, `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`

Nella forma di `docs/test-in-gioco/m4b1-riparare.md` (le sezioni: "Cosa c'è da vedere", "Cosa non c'è ancora (non è un errore)", "Già verificato nella sessione cloud", i passi numerati con le caselle, "Cosa riportare", "Domande per il proprietario") e con la regola del log di `m4d-grafica.md` (tutte le righe `ERROR` e `WARN`, con la loro traccia). È per l'assistente sul PC, che la segue alla lettera e non può fare domande: ogni passo dice il comando, il tasto o l'etichetta, che cosa si deve vedere, e per ogni attesa chi scrive ha trovato la riga di codice che la rende vera (la nomini nel rapporto, passo per passo, con `file:riga`). I jar: l'artefatto `redstone-exoframes-jars` dell'ultima corsa verde della CI su `main` dopo la prima unione della 4p-1 (o su `m4p1-pesante`).

Contiene:
- **I passi del proprietario che già valgono** (design §6, riga 4p-1, ristretta alla prima metà): `/exoframe debug wear heavy scrap`; camminare sotto soffitti alti 5 e meno (dove passa in piedi, dove va accovacciato o a carponi: dai numeri di `FrameBuild`); uscire con V e trovare il pesante piazzato; rientrare (con meno di 4,95 liberi l'ingresso è rifiutato, con il messaggio di `ExoframeItem.NO_ROOM` da `en_us.json`); morire e ritrovarlo piazzato con tutto dentro; raccoglierlo vuoto e avere un "Heavy Exoframe", e piazzarlo di nuovo con quell'oggetto; `/exoframe debug wear scrap` per vedere che il telaio di oggi è quello di prima; `/exoframe debug place heavy bare` e `heavy scrap`.
- **Due prove che chi coordina ha mandato alla checklist** (le decisioni dei Task 1a e 1d): (a) con il pesante addosso, il segnaposto del torso nella casella del petto è quello del pesante; se un comando ci mette quello del telaio di oggi, la guardia degli slot lo rimette (come e in quanto tempo: dal codice di `SlotGuard` e dei segnaposto), e la tuta resta grande come il pesante, senza scatti; (b) guardare da vicino l'incavo dietro la cella, sulla schiena, e il fianco esterno delle braccia: due facce sullo stesso piano si vedrebbero a strisce che cambiano muovendosi (design §4.5); nel cloud non si sono viste.
- **Ciò che il cloud non prova**, ristretto alla prima metà: i jar di produzione; il mixin di Fabric 1.20.1 nel jar finale (c'è e non cambia ancora nulla: il gioco parte senza errori di mixin); un secondo giocatore che vede il pesante (indossato e piazzato); l'anteprima del giocatore nell'inventario del gioco base con il pesante addosso (la lascia com'è il gioco: il pesante vi è alto circa 148 pixel dell'interfaccia, quindi su 1.20.1 la cima esce dallo schermo e su 1.21.1 se ne vede solo il mezzo [stima]).
- **"Cosa non c'è ancora"**: il pilota segue ancora la regola di oggi (senza torso ma con l'elmo è senza testa); l'oggetto in mano, il braccio in prima persona e la testa della tuta del pesante hanno ancora i numeri del telaio di oggi (il braccio può stare fuori dalla mano e toccare la barra); la portata è quella del gioco (il pavimento attorno è quasi tutto fuori portata, design §3.4); il segnaposto non ha ancora mano, abitacolo e finestra; la ricetta, la scheda creativa e l'icona propria del pesante; le sue fasce del clic (un pesante piazzato si clicca con quelle di oggi: gambe sotto 1,1, testa da 2,2); l'anteprima della stazione a 22 (fino alla 4p-2 la stazione disegna il pesante come un telaio di oggi, a 32, e il record resta un pesante); il piazzare dall'oggetto è provato nel cloud in un caso solo (Decisione 17 del piano); la grafica, che è un segnaposto.
- **"Già verificato nella sessione cloud"**: dal rapporto del Task 4u-a (le prove sulle quattro varianti, il server dedicato) e dai conti (462 JUnit, 295 test in mondo per variante), con la data.
- **"Domande per il proprietario"**: le domande 4, 5, 6, 9 e 11 del design (§3.12), ciascuna con il suo valore "intanto"; per la 5, la 6 e la 11 una riga dice che si vedranno con la seconda metà.

## Step 2: le checklist vecchie

Run: `grep -ln 'debug wear\|debug place\|exoframe_torso\|Exoframe Torso' docs/test-in-gioco/*.md` e si legge ogni passo trovato: un passo cambia solo se con i jar della prima metà della 4p-1 dà un risultato diverso da quello scritto (design §2.6: il telaio di oggi è quello di prima). Per ogni checklist con un passo che cambia, una nota in testa con i passi che cambiano (i passi non si rinumerano); nel rapporto l'elenco dei passi letti e la decisione per ciascuno.

## Step 3: `README.md` e `tools/README.md`

- `README.md`: in "Stato", un paragrafo sulla prima metà del pesante (che cosa fa, come si prova, che è verificata nel cloud sulle quattro varianti e aspetta il PC con la checklist nuova), nella forma dei paragrafi delle parti di prima; "oggi 281 test" diventa "oggi 295 test"; la riga dei comandi (`/exoframe debug place …`, `/exoframe debug wear …`) con le forme `heavy` del pesante; in "Scatti dal client vero" la riga di `m4p1_shots.sh` (che cosa fa, la durata dal rapporto del Task 4u-a); in "Documenti" la checklist nuova con i suoi scatti di riferimento in `m4p1-screenshot/`.
- `tools/README.md`: gli indici che la prima metà rende incompleti; e alla riga di `check_jars.sh` (oggi la riga 13) il controllo (e3) va spostato in fondo all'elenco o separato con un punto e virgola, perché oggi ciò che lo segue ("risorse, dati della sola versione del jar, privacy") si legge come parte di (e3) (un rilievo della revisione del Task 1d).
- Controlli: `grep -c '281 test' README.md` → 0; `grep -n '295 test' README.md` → una riga; `grep -rn 'm4p1_shots' README.md tools/README.md` → almeno una riga in ciascuno; `grep -n 'm4p1-pesante-dentro-e-fuori' README.md` → una riga.

## Step 4: §11 del design, "Riporti della 4p-1"

In `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, dopo §10, nella forma di §20 del design M4 (`docs/superpowers/specs/2026-11-19-m4-stazione-design.md`): un §11 "Riporti della 4p-1", con una riga in testa che dice che questa è la prima metà e che la seconda lo completa. Dentro:
- i fatti misurati: i riquadri e le soglie fissati da `m4p1_shots.sh` (`SIL_RECT`, `WORN_RECT`, `CELL_RECT`, `CELL_MIN`, con i valori), le inclinazioni degli scatti (indossato 36, cella -15 con l'interfaccia visibile) e perché, la tolleranza 4 della riga in fondo della sagoma; i tempi delle esecuzioni sulle quattro varianti (dal rapporto del Task 4u-a);
- la deviazione dalla lettera del design, una riga: "`FramePlacement.groundBelow` resta con il riquadro di oggi, che §3.3 elenca fra i posti con il riquadro della corporatura: con la stessa larghezza il risultato è lo stesso" (Decisione 19 del piano), più: se la domanda 4 cambia la larghezza del pesante, `groundBelow` passa al riquadro della corporatura;
- due righe per le parti dopo: (1) lo scheletro delle sequenze del client (il verdetto finale, `run()` e `close()`) è copiato in sei sequenze, con copie che già divergono; una parte che riapre le sequenze lo porta in `tools/client/measure_lib.sh`; (2) il client legge lo stato dei telai con `readTrusted` senza prendere l'eccezione dell'id di corporatura sconosciuto: con le stesse versioni sui due lati non succede; chi aggiunge una terza corporatura prende l'eccezione nel client o fa rifiutare il collegamento fra versioni diverse.
Nessun nome di modelli, nessun dato personale.

## Step 5: i controlli e il commit

`git diff --check`; nei file cambiati nessun nome di modelli o fornitori di IA e nessun dato personale. Poi:

```bash
git add docs/test-in-gioco README.md tools/README.md docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md
git commit -m "docs: la prima checklist del pesante, gli indici e i riporti della prima metà della 4p-1"
```

(solo i file cambiati, per nome). Nessun file di codice cambia.

## Il rapporto

Per la checklist, passo per passo: le attese e la riga di codice che rende vera ciascuna (`file:riga`); le parole prese da `en_us.json` e dal file della lingua del gioco; ciò che hai provato o ragionato e come. Per le checklist vecchie l'elenco dei passi letti e la decisione. I controlli dello Step 3 con le loro uscite.
