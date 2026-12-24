## 14. Le decisioni della 4p-3

Scritte la sera del 24 dicembre 2026, prima del piano, su sei letture fatte quel giorno, che stanno in `ricognizioni/2026-12-24-m4p3/` con le mappe di file e righe. Qui sono citate per paragrafo: RG è `generatore.md`, RV `controlli.md`, RS `strumenti.md`, RJ `codice.md`, RP `prove.md`, RC `camera.md`. Qui stanno decisioni, valori e nomi; i nomi che non ci sono li sceglie il costruttore (§8). "Oggi" è il telaio di oggi (`STANDARD`). [calcolo]: un conto rifatto da una delle letture sui file veri, non una misura nel gioco.

**Chi ha deciso che cosa.**

- **Il proprietario** (18/12, §3.12): la forma del pacchetto; la cella com'è; gli occhi rossi, da vedere in un'anteprima; i colori di partenza del Rottame; la telecamera più lontana.
- **Il coordinatore**: di quanto la telecamera si allontana, il rosso preciso, che cosa si fa prima della risposta e che cosa dopo, quali corse finali si rifanno, e le altre decisioni qui sotto.

**Sezioni superate da questa, senza essere riscritte**: §1.3, §3.4 (ultimo punto), §3.12 domanda 9 e §5.6, sulla telecamera fuori dai piani, un aggancio per loader e lo spike 6 (§14.8); §1.4, dove dice che le differenze per versione "crescono solo" di Fabric (§14.8); §3.10 e §4.1 punto 8, sugli occhi bianco-azzurri e sulle opzioni per le domande 1 e 2 (§14.4); §4.1 punto 2, i messaggi in inglese (§14.2); §4.5, "la 4p-3 cambia solo i tre file e gli scatti di riferimento" (§14.7, §14.9); §6.3, sulla luce delle spie al buio, sul pilota e sul braccio in `m4p3_shots.sh` (§14.9); §12.8 e §13, sul colore spento che "può arrivare a 0x3A" (§14.4). Dove una riga qui contraddice una sezione sopra, vale questa.

### 14.1 Che cosa si fa prima del sì, e che cosa dopo

- **La regola** (proprietario, 19/11): la grafica entra nel gioco solo dopo il suo sì esplicito all'anteprima con gli occhi rossi. Il silenzio non è un sì.
- **Prima del sì**, perché non dipende da lui: il generatore ripulito con il suo cancello e i suoi controlli (§14.2, §14.3, §14.6), la telecamera (§14.8), il confronto e la sequenza nuova, provati sul segnaposto (§14.9), le correzioni rimandate agli script.
- **Dopo il sì**: i tre file al posto del segnaposto, i test che li leggono, le soglie, gli scatti di riferimento, la checklist, i documenti.
- **Se il sì tarda**, la prima metà resta sul ramo e non si unisce da sola: le soglie si misurerebbero due volte. Intanto si prepara la parte dopo (§6.4). Se la risposta chiede un altro rosso o altri occhi, cambia una costante del generatore (§14.4) e si rifà l'anteprima.
- **Con l'anteprima si dice a lui** ciò che non si vede in un'immagine: da terra gli occhi non si vedono, perché stanno in fondo a una fessura alta 4,5 blocchi da terra (a 5 blocchi di distanza si vedono tutti da un punto alto 4,5, un quarto da 3,5, nessuno da terra, salvo quando chi porta la tuta guarda in giù) [calcolo, RJ§3.3, RP§5.1]; sulla tuta armata le spie rosse sono coperte dalle piastre; con gli stessi colori il pesante è circa il 30 % più chiaro del telaio di oggi, com'era nell'anteprima che ha approvato [calcolo, RJ§5].

### 14.2 Il generatore

- **Che cosa.** `tools/art/heavy.py` (l'ingresso) con il pacchetto `tools/art/heavy_design/` accanto, come `station.py` con `station_designs/`; i moduli e le responsabilità sono quelli di RG§10.2. Una sola opzione, `--out`: scrive solo lì. Via ciò che non serve (171 righe morte, le due geometrie che la mod non usa, le anteprime tinte, Pillow; RG§10.1), i nomi di terzi e i commenti che dicono a che cosa somiglia una parte (RG§8). Identificatori in inglese, commenti e messaggi in italiano, come il resto di `tools/art`.
- **Il caso resta quello del pacchetto** (§4.1, punto 5): con il numpy fissato il generatore del pacchetto rifà i suoi sette file byte per byte [misurato, RG§5], quindi il flusso unico di numpy resta, come eccezione scritta nel README. Chi aggiorna numpy rigenera e guarda.
- **L'ombra cotta senza la libreria BLAS.** Il prodotto di matrici di numpy dà, su una CPU senza FMA, un raggio diverso in un punto: 4 texel dell'atlante. Il prodotto si scrive per componenti; il file è lo stesso su tre CPU simulate e differisce da quello del pacchetto solo in quei 4 texel, di 5-12 livelli [misurato, RG§5]. Nella stessa funzione si scartano i cubi troppo lontani per fare ombra: stesso risultato, da 22-26 secondi a meno di 7.
- **Gli errori fermano.** Le facce sovrapposte, che nel pacchetto stampano solo un avviso, fanno uscire con 1; gli `assert` diventano errori veri.
- **Gli smussi si tengono** (§4.1, punto 3): sono tre funzioni generiche, scritte nello stile del resto del pacchetto, senza traccia di codice d'altri (RG§9). Si riscrivono i loro commenti.
- **Scartati**: `exo.Box`, `exo.Model` e i materiali di `paint.py`, che darebbero un altro aspetto (RG§10.3); stringere l'atlante, che sposterebbe ogni UV e farebbe perdere il confronto con il pacchetto.

### 14.3 Il cancello: cinque passi, ognuno con la sua impronta

Il generatore si pulisce prima e si cambia dopo, un passo per commit, e ogni passo cambia solo i texel previsti. L'impronta è lo SHA-256 dei byte RGBA 1024x1024 (qui le prime sedici cifre), che non dipende da chi scrive il PNG [misurato il 24/12 sul generatore del pacchetto; i primi due passi da due lettori separati]:

| Passo | Atlante | Maschera | Texel cambiati |
|---|---|---|---|
| 1. Ripulito e diviso, cella spenta, occhi del pacchetto | `5caac925c04597d7` | `a180d51b711839c5` | 0 e 0 |
| 2. Cella accesa | `dfbf02ca0efba0f3` | `db28a252c3489267` | 84 e 84 |
| 3. Ombra senza BLAS, cubi lontani scartati | `ca9360f48acdb0c0` | `db28a252c3489267` | 4 e 0 |
| 4. Occhi rossi (255, 40, 32) | `5740dc08cda5e78f` | `016865452245d9c5` | 20 e 18 |
| 5. Occhi rotti (48, 18, 14) | `91c13e01dd6a9ac4` | `016865452245d9c5` | 2 e 0 |

- I primi tre passi non dipendono dalla risposta del proprietario. Se chiede un altro rosso cambiano solo gli ultimi due, e le loro impronte si rifanno sul generatore del pacchetto prima che su quello ripulito.
- La geometria è quella di `pacchetto:exoframe-pesante-completo.geo.json` cubo per cubo in tutti e cinque (le ossa scritte con le chiavi in ordine e senza spazi: `bbc83fe5f6c50ea1`), salvo l'identificatore, i limiti visibili e l'elenco vuoto delle ossa senza cubi (§14.5).
- Ogni ritocco della forma verrebbe ancora dopo, perché da lì il confronto con il pacchetto non vale più.
- Se un'impronta non torna si cerca la causa; non si riscrive l'impronta.

### 14.4 Le luci e i colori

- **Occhi: (255, 40, 32)** (coordinatore), il più netto fra quattro rossi provati nel visore di giorno, al buio e di lato: quello delle spie, (230, 50, 30), accanto alle piastre color rame tira al mattone. È quello dell'anteprima. Si cambia il solo colore, mai lo stato acceso: spegnere e riaccendere quei texel sposterebbe l'usura di migliaia di altri (RG§7). Negli stati di usura il pacchetto lo moltiplica per 0,91, 0,82 e 0,70.
- **A luci spente** gli occhi scendono a (56, 9, 7), e la misura `luci` conta un pixel da 52 in su. Su una faccia verticale la luce del gioco è al più 0,83, quindi negli scatti non contano mai; conterebbero solo con la faccia girata verso l'alto (a nuoto, o guardando dritto in su), che nessuna sequenza guarda.
- **Occhi rotti: (48, 18, 14)**, la spia morta del telaio di oggi (`tools/art/paint.py:508`). Nello stato 3 il pacchetto spegne due occhi su sei moltiplicandoli per 0,45 e togliendoli dalla maschera; in rosso verrebbero (115, 18, 14), cioè, a luci spente, il doppio di quelli sani.
- **La cella** com'è nel pacchetto, accesa (§4.4). Fra le lamelle se ne vedono 48 texel su 84.
- **Il colore delle luci spente resta 0x383838**, uno per le due corporature (§12.8), e non si schiarisce: con la maschera vera il margine della misura è finito. Si riscrivono i numeri nel Javadoc di `SuitRendererImpl`.
- **Le spie che non si vedono mai** (spalle e gomiti, 16 texel) restano: toglierle non cambia nulla di visibile e allontana l'atlante dal pacchetto.
- **Fuori da questo pezzo: saltare nella passata delle luci i cubi spenti** (M4 §16, decisione 6). Il pesante costa il 5,7 % di facce più del telaio di oggi [calcolo, RJ§4.3]; è codice comune, che vorrebbe rifare tutte le sequenze di oggi. Lo decide la misura con venti telai sul PC (§14.11).

### 14.5 I file che entrano

- **I tre file** di §4.2, con gli stessi nomi del segnaposto, scritti con `exo.dumps_json` ed `exo.write_png`: identificatore `geometry.exoframe_heavy`, limiti visibili del segnaposto (4, 6, [0; 3; 0]), `cubes: []` nelle ossa senza cubi. `tools/art/heavy_placeholder.py` sparisce, con il suo passo in `check_art.sh`.
- **Il peso**: ogni jar cresce di circa 306 KB, un quarto. Quasi tutto è l'atlante. La memoria video è quella che il segnaposto usa già.
- **Il codice Java non cambia nessun numero**: ingombro, palmo, impugnatura, anteprima, fasce del clic valgono già per la geometria vera (RJ§1).

### 14.6 I controlli della grafica

[da completare con RV e RS]

### 14.7 I test Java

- **`HeavyGeometryTest` al posto di `HeavyPlaceholderGeometryTest`**, con le regole di RJ§2.4: le 86 ossa; i cubi ruotati, su un asse, con il perno al centro; l'ingombro di §4.5 con le rotazioni applicate, entro 0,001; gli stati, con le UV spostate di 192 righe; lo specchio entro 0,001; regioni e toppe dell'atlante; cella, mano, avambraccio, abitacolo (soffitto a 22,75) e finestra. `ExoframeGeometryTest` non si tocca.
- **Il segno delle rotazioni** si prova con due vertici scritti a mano (RJ§2.4, punto 3): l'ingombro non se ne accorge, perché ogni cubo gira attorno al proprio centro.
- **`GlowMaskTest`** prende una regola: nessun texel dell'elmo fuori dalla maschera è rosso per la misura `luci`. È ciò che prova gli occhi rotti di §14.4.
- **`PilotPoseTest`** dice in più che nella mano non ci sono cubi ruotati, perché il suo conto li ignora.
- Nessun test in mondo nuovo per la grafica.

### 14.8 La telecamera più lontana

- **Che cosa.** In terza persona, davanti e dietro, chi porta il pesante ha la telecamera a **6 blocchi invece di 4**. Il proprietario l'ha chiesta "più lontana" senza un numero; 6 è la distanza a cui il pesante, in gioco, è alto sullo schermo quanto il telaio di oggi (318 e 316 pixel su 540) [calcolo, RC§3]. Gli si manda il confronto insieme agli occhi rossi, ma non si aspetta una risposta su questo: cambiarla costa un numero.
- **Come.** La distanza che il gioco chiede si moltiplica per 1,5, prima che il gioco la accorci contro i blocchi: così si somma a ciò che chiedono il gioco stesso, un loader o un'altra mod. Il numero è un dato del solo disegno, `cameraFactor` in `client/BuildLook`, 1 nel telaio di oggi e 1,5 nel pesante. L'aggancio è un `@ModifyArg` sull'argomento di `Camera.getMaxZoom` dentro `Camera.setup`, lo stesso punto nei quattro jar [javap]; il tipo cambia con la versione, quindi due classi sottili, `mixin/client/CameraDistance120Mixin` e `CameraDistance121Mixin`, e la logica comune in `client/SuitCamera`. È un'eccezione in più a §1.4: una coppia di classi client per versione.
- **Chi decide** è l'entità che la telecamera segue: un giocatore con il torso del pesante. Vale anche per lo spettatore che guarda un compagno. Un telaio piazzato, un mob e l'entità finta di un'altra mod tengono la distanza del gioco.
- **Il salto di 2 blocchi** quando si entra e si esce non si ammorbidisce: succede nello stesso fotogramma in cui la tuta compare o sparisce, e il gioco stesso fa saltare la telecamera a ogni spigolo. Rimedio pronto, se dà fastidio sul PC: metà dello scarto a tick, come l'altezza degli occhi.
- **Accettato.** In una stanza alta 5 la distanza più lunga si sente solo guardando quasi dritto. I propri suoni sono più bassi di 1,6 decibel, perché l'orecchio è la telecamera. Con la cecità il proprio pesante è tutto nero.
- **Le prove**: `SuitCameraTest`, `BuildLookTest`, una riga `Camera dist=` in `client/AimLog`, letta dalla telecamera vera, e un controllo `telecamera` nell'esecuzione C di `m4p1_shots.sh`, che vuole `6.0000 4.0000`: prova insieme il pesante e il telaio di oggi.
- **Scartati**: l'evento di NeoForge con due mixin per gli altri loader, che sono due strade per la stessa regola; fissare 6 invece di moltiplicare; `@ModifyConstant` e `@Redirect`, che escludono un'altra mod sullo stesso punto (RC§2.2).

### 14.9 Le sequenze del client

- **Un riferimento calcolato, non una sagoma.** `tools/client/heavy_reference.py` (Python con il numpy della grafica) legge la geometria, l'atlante e la maschera del repository, disegna la scena come la disegna il gioco e la confronta con lo scatto. Sul segnaposto ridà lo scatto vero con **0 pixel diversi** su 25 822 [misurato, RP]. Vede forme, UV, colori, stati, ordine di profondità e luci; non ha soglie che un ritocco dell'arte rompe. Un pixel è sbagliato se nessuno dei nove vicini ha il suo colore entro il 4 %; ne sono ammessi 20. La ricetta è RP§2.6. **Scartate** le regioni marcate di §10.1: vogliono un pacchetto di risorse in più e vedono meno.
- **`tools/client/m4p3_shots.sh`**: quattro pesanti in fila (nudo acceso, armato acceso, armato rotto e spento, nudo spento), davanti e dietro, di giorno e al buio, e gli occhi da vicino, da un pilastro alto 3. Otto scatti, cinque controlli (`fronte`, `retro`, `luci-fronte`, `luci-retro`, `occhi`), circa 190 secondi. Scena, comandi e prove negative in RP§2. Se manca numpy lo dice prima di aprire il gioco.
- **Il pilota, il torso, il braccio, la mappa, il mancino e la cella restano in `m4p1` e `m4p2`**, che li provano già: si rimisurano lì. Le spie si guardano sul telaio nudo.
- **`cella` si corregge**: di giorno la misura `luci` si prende dentro `CELL_RECT`, perché gli anelli color rame degli avambracci sono rossi per lo strumento e non sono luci.
- **Le soglie**: nove costanti di `m4p1_shots.sh` e cinque di `m4p2_shots.sh`, con i valori attesi in RP§1. Si misurano una volta sola, con la telecamera e la grafica dentro. Un KO diverso da quelli previsti è un difetto da capire, non una soglia da spostare.
- **Le correzioni rimandate dalla 4p-2** (§13) le porta il primo compito che apre gli script.
- **Gli scatti di riferimento**: 22 dei 24 della 4p-1, 12 dei 18 della 4p-2, i 12 nuovi, e 4 del pugno con gli oggetti interi (RP§3).

### 14.10 Le corse finali

- **Che cosa** (coordinatore): sulle quattro varianti `m4p1`, `m4p2`, `m4p3` e `m4d`; le altre nove sequenze di oggi non si rifanno. Un'ora e mezza invece di quattro.
- **Perché si può** (§2.6 le vorrebbe tutte): la 4p-3 non cambia una riga del codice che disegna il telaio di oggi. Porta file che solo il pesante legge, e un aggancio sulla telecamera che per il telaio di oggi e per chi non ha una tuta restituisce lo stesso numero, uguale al bit (`SuitCameraTest`), cosa che `telecamera` rivede sulle quattro varianti. La grafica di oggi la confronta `check_art.sh`. `m4d` resta perché è la sola che misura la tuta di oggi in terza persona.
- **Se durante il pezzo cambia codice comune del disegno** (`SuitRendererImpl`, `SuitDraw`, `SuitBoneRules`, `exo.py` nei file di oggi), la scelta cade e si rifanno tutte.
- **Server dedicato** sulle quattro varianti, come sempre.

### 14.11 La checklist e i venti pesanti

- **`docs/test-in-gioco/m4p3-grafica-pesante.md`**, con i passi di RP§4.1, e le note in testa a quelle della 4p-1, della 4p-2 e della 4d (RP§4.3).
- **I fotogrammi al secondo** (M4 §16, decisione 6): venti pesanti contro venti telai di oggi, con gli stessi jar e dallo stesso punto, più il posto vuoto. Un quinto in meno riporta in evidenza il salto dei cubi spenti (§14.4). Nessun esito di prima è mai arrivato dal PC, quindi si misura anche il telaio di oggi. Per non scrivere ottanta comandi c'è un pacchetto di dati pronto, uno per le due versioni.
- **Ciò che resta a occhio**: le animazioni, le due strisce ai lati della testa del pilota accovacciato (§10.3), gli oggetti nel pugno, quanto le luci "sembrano" spente.

### 14.12 Che cosa vede un giocatore

- **Il pesante ha la sua grafica**: pistoni, piastre, cella rossa accesa dietro le lamelle sulla schiena, occhi rossi nella fessura dell'elmo, l'usura in quattro stati. Le strisce del segnaposto non ci sono più: nella geometria vera nessuna faccia esposta sta sullo stesso piano di un'altra [calcolo, RP§5].
- **In terza persona** lo vede quasi intero.
- **In prima persona** il braccio è un po' più stretto di prima, accanto alla barra.
- **Senza cella o a 0 RE** le luci si spengono, come già oggi.
- **Il telaio di oggi** non cambia.
