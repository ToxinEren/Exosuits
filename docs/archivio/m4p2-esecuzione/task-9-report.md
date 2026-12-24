# Task 9, le quattro varianti: rapporto

**Stato, 24 dicembre, 20:35 UTC: finito.** Il commit è `c41f56e`, firmato, nel clone `<scratchpad>/m4p2/clone-tempo3` (ramo `m4p2-banco`). Non l'ho portato da nessuna parte.

- **Corse del client:** quarantotto su quarantotto escono con 0, con tutti i controlli dichiarati. Nessuna soglia è cambiata.
- **Valori fuori dai testi nuovi:** nessuno delle quarantotto corse.
- **Scatti:** nessuno è sbagliato. Un solo dubbio, risolto: `m3a/08-sdraiato` su 1.21.1-neoforge.
- **Resta al coordinatore:** portare il commit sul ramo, correggere sei durate nel `README.md` della radice (elenco nella fase 3) e aggiornare il grafo.

| Fase | Che cosa | Stato |
|---|---|---|
| 1 | gli strumenti, senza la macchina | fatta |
| 2 | i server dedicati sulle quattro varianti, con un riavvio in più ciascuna | fatta: diciassette avvii, 166 controlli, nessun KO |
| 2 | le corse del client, lette appena finiscono | fatta: 48 su 48 |
| 3 | i valori, i diciotto scatti, i controlli, il commit | fatta: `c41f56e` |

Non ho avviato Gradle, client o server. I file tracciati li ho cambiati solo nel clone. Le prove sono in `task-9-prove/`.

## Decisioni del coordinatore

- Le durate si aggiornano anche nelle teste di `m3b`, `m3c_rules`, `m3c2`, `m4a` e `m4b_shots.sh`: solo l'intervallo, nella fase 3.
- La frase nel `README.md` della radice sulle due righe ERROR di Fabric la scrive il coordinatore.
- I secondi dei controlli di `m4c` si scrivono (86-95), e nella testa di `m4b_shots.sh` va "da tre a quattro minuti".
- La fase 3 si fa nel clone, perché nel checkout girava la verifica finale.
- Nella fase 3 porto anche i suoi testi per gli strumenti (`onda/correzioni_strumenti.py`), dopo i miei. La lista è chiusa, otto voci. Le ho provate su una copia: si applicano, gli script restano validi, e nessuna tocca una riga che cambio io.

## Fase 1: che cosa c'è

### `server.sh <variante>`: lo Step 3, più i due telai

Avvia il server più volte sulla stessa variante, ogni volta fino a `Done (` e poi `stop`:

1. `nuova` (solo sulla prima variante che si prova): senza mondo e senza config. Dal file che il server scrive si ricava quello vecchio.
2. `vecchia`: il file di config vecchio e il mondo tolto. È lo Step 3 del piano.
3. `telai`: lo stesso mondo con due telai piazzati nei chunk dello spawn, uno di oggi e uno pesante, ciascuno con sei pezzi e una cella; poi salva e si ferma.
4. `riletti`: ancora lo stesso mondo, con in più una voce del vecchio schema nel registro, aggiunta a server fermo; i due telai devono esserci, riletti dal disco, e il server deve riscrivere il registro da ciò che ha in memoria.

`server.sh <variante> riletti` rifà solo l'ultimo avvio, sul mondo che lo script ha lasciato.

**Né il comando né `summon` piazzano un telaio dalla console.** `exoframe debug place` vuole un giocatore (`getPlayerOrException`), e un'entità di `summon`, che non ha il suo record nel registro, si elimina al primo tick (`ExoframeEntity.alignToRecord`). Lo script scrive quindi i due record nel registro a server fermo (`telai.py`), e le entità le crea il riallineamento del mod entro 200 tick (`FrameRealign`). La console mette alle due un'etichetta, che le distingue dopo il riavvio: un'entità riletta dal disco ce l'ha, una rifatta dal riallineamento no.

**Il file di config vecchio** lo fa `config-vecchia.py`, togliendo la sezione `heavy` da un file nuovo. Il risultato è uguale byte per byte al file che il codice del 22 dicembre, prima del Task 5a, aveva scritto da sé sulle quattro varianti: `server/config-22-12.json`, 1955 byte, sha256 `fce5a785...`. A mano si controlla con `git show 0e9063b:src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java`.

Fallisce da solo in tutti i casi dell'incarico: una riga `Config file`, il file di config cambiato, una riga che `check_log.py` rifiuta (in `latest.log` e nella console, su tutte le varianti), un telaio che manca dopo il riavvio, un server che non arriva a `Done (` in 900 s. In più rifiuta un telaio rifatto o doppio, un registro che il server ha cambiato, un altro file del mod accanto alla config e un server che non si ferma in 300 s. Non parte se un gioco o un server lavora già in `versions/`.

### `tabella.sh <cartella delle corse>`: i numeri

Per ogni variante e sequenza stampa l'uscita, i secondi, le righe `ok` contro quelle dichiarate e i log puliti. Poi mette ogni valore citato dagli script o dal README accanto a quello delle corse: `*` se è fuori da ciò che è scritto, `+` se per quella variante non c'è scritto nulla. Otto valori non stanno in nessuna riga di log, e li misura sugli scatti di `m4d`: fra questi la riga all'orizzonte della 6b, che il comando ritrova sugli scatti di 1.20.1-forge di allora (25 luci in `78x1+443+192`). Con quattro varianti queste misure prendono circa un minuto.

Funziona anche su una cartella a metà. Esce con 0 se tutte le corse attese ci sono e sono buone, con 3 (`PARZIALE`, con l'elenco di quelle che mancano) se quelle finite sono buone, con 1 se una non lo è. I segni non cambiano l'uscita.

### `durate.py`: gli intervalli da scrivere

`python3 -I durate.py <corse-3> <corse-2> --minimo <corse>` applica la regola del coordinatore: per ogni sequenza l'intervallo che copre le quattro varianti, senza le corse che non contano. Il minimo già scritto, o quello della mattina, resta solo se vale ancora: dal minimo toglie i passi di oggi, e ciò che avanza deve bastare ad avviare server e client (27 s, il più breve visto oggi). Così cadono per esempio i 343 s di `m4c` e i 196 di `m3d`, presi quando le sequenze erano più corte. Alla fine dice anche quanto durano i soli controlli di ogni sequenza.

### `scatti.sh <cartella delle corse> <cartella di uscita>`: lo Step 4

Prende l'ultima corsa buona di ogni sequenza, toglie i metadati, controlla i chunk, la misura, l'uguaglianza al pixel con la sorgente e che non ci siano due scatti uguali. Senza altre indicazioni prende 1.20.1-forge e 1.21.1-neoforge: diciotto file. Scrive nella cartella di uscita solo se vanno bene tutti; se una delle due varianti non ha finito, non scrive nulla e lo dice. I dieci nomi di file che la bozza della checklist cita sono fra i diciotto.

### `dove.md`, `dove.py` e `tempo3.py`: i testi

`dove.md` elenca sessanta posti che cambiano, con il testo di oggi e quello nuovo, e cinquantatré da confermare, ognuno con la riga di `tabella.sh` che dà il numero. Nel testo nuovo, al posto dei valori, ci sono delle graffe con il nome della riga. `python3 -I dove.py` dice se i testi di oggi stanno ancora alle loro righe.

`python3 -I tempo3.py <checkout> controlla | applica` mette i valori delle corse nelle graffe, scrive i posti, poi applica le otto voci del coordinatore. Lavora su una copia e porta i file nel checkout solo se torna tutto. Si ferma, senza scrivere nulla, se:

- un testo di partenza non è al suo posto, una volta sola: dei miei, di `ultima-meta.md` (i due testi che mi hai dato) o delle otto voci;
- la tabella non dice quarantotto corse, o è più vecchia delle corse;
- un valore delle corse non è fra quelli che i testi nuovi dicono, o una parola non è più vera ("circa otto minuti", "sulle quattro varianti");
- negli script è cambiato altro che i commenti, o una riga nuova passa i 120 caratteri;
- una sequenza sta girando.

`--prova` usa le tre varianti finite e, per 1.21.1-neoforge, le corse di `corse-2/`; sul checkout vero si rifiuta.

### `controlli.sh <checkout> <cartella delle corse>`: i soli controlli, rifatti

Per ogni variante rifà i controlli delle sette sequenze da `m3d` in poi con gli script di quel checkout (`*_SOLO_CONTROLLI=1`). Ogni riga `ok` deve essere identica a quella che la corsa ha lasciato nel suo log. L'esito è nella fase 3.

## I diciotto scatti di riferimento

Nove per 1.20.1-forge e nove per 1.21.1-neoforge, dalle corse di `corse-3/`, in `docs/test-in-gioco/m4p2-screenshot/`. Li ho guardati uno per uno ingranditi (200 %, l'icona 400 %), le due varianti accanto: **ognuno mostra ciò che il nome promette**, e fra una variante e l'altra non si vede differenza. Quattro cose da sapere:

- in `pesante-sulla-stazione` si vede anche l'altro pesante, lontano, fra le gambe del primo, e un piede sporge dalla stazione, perché il telaio è al centro della metà principale;
- `anteprima-*` e `oggi-*` sono dipinti di magenta, il colore che i controlli contano; la bozza della checklist lo dice già;
- i due `oggi-*` differiscono anche nelle braccia, che oscillano;
- l'icona è di 32x32 pixel nella barra, piccola ma chiara.

## Le prove

| Che cosa | Comando | Esito |
|---|---|---|
| `server.sh`, con un server finto | `finti/prova.sh` | 42 casi su 42: le quattro varianti giuste, un caso per ogni guasto, il riavvio da solo, gli usi sbagliati, la macchina e la porta occupate, l'interruzione |
| `tabella.sh`, su copie guaste di una corsa buona | `finti/prova-tabella.sh` | 21 su 21, anche su una cartella a metà e con le durate che non contano; rifatta alle 20:26 UTC sulla versione finale |
| `scatti.sh`, allo stesso modo | `finti/prova-scatti.sh` | 13 su 13, anche con le due varianti insieme (18 file) e con una sola pronta (nessun file) |
| `tempo3.py` (e `dove.py`, che usa) | `finti/prova-tempo3.sh` | 25 su 25, rifatta alle 20:22 UTC sulla versione finale: il controllo, l'applicazione in prova e quella con quarantotto corse; una seconda applicazione rifiutata; un caso per ogni guasto dell'elenco qui sopra, e in nessuno un file cambiato |
| `telai.py` | a mano | i record hanno le stesse chiavi e gli stessi tipi di sei record veri; tre registri veri letti e riscritti restano uguali; la voce aggiunta prima del riavvio mette quattro valori e non ne toglie nessuno, su copie dei quattro registri veri |

**Rosso e verde.** Ogni guasto dei casi finti fa fallire il controllo che lo deve vedere, e solo quello che ci si aspetta. Per le misure sugli scatti la prova è venuta prima: `KO senza-scatto: uscita 0`, `KO vetro: il segno`, `FAIL tabella.sh: 2 casi su 17`, perché `tabella.sh` non guardava ancora gli scatti; poi `OK tabella.sh: 17 casi, tutti come attesi`. Nel mezzo la stessa prova ha trovato un errore mio: un nome usato due volte faceva dire "1 corse" invece di 12 all'ultima riga.

Nella fase 2 altre tre volte, sempre con il caso scritto prima:

- `tabella.sh` su una cartella a metà: si fermava con un errore di Python se nessuna corsa era finita, e dava per guaste quelle ancora da fare. Cinque casi KO, poi cinque ok.
- `server.sh`, l'ultimo controllo che non poteva fallire: vedi la fase 2.
- `tabella.sh`, le durate che non contano: `KO lenta: la cella`, poi ok.

Le uscite sono in `finti/prova.txt`, `finti/prova-tabella.txt`, `finti/prova-scatti.txt`, `finti/prova-tempo3.txt` e `corse-2/`.

## Che cosa dicevano le corse di prima

`corse-2/` è di codice più vecchio e serve solo per confronto. Le dodici sequenze di 1.21.1-neoforge sono uscite con 0, con tutte le righe `ok` dichiarate. Questi valori erano già fuori da ciò che era scritto, e in `corse-3/` è successo lo stesso:

| Valore | Scritto | In `corse-2/` |
|---|---|---|
| `m4p1` `torso`, scatto intero | da 5263 a 8986 | 3219 |
| `m4p1` `finestra` | da 8722 a 8884, da x 434 | 8887, da x 435 |
| `m4p1` `indossato`, riquadro | `291x308+334+215` | `295x308+331+215` |
| `m4d` `spenta-giorno`, magenta | 17598 | 17597 |
| durate | | più lunghe in `m3c`, `m3d`, `m4b`, `m4d`, `m4p1`, `m4p2` |

Nessuno di questi tocca una soglia.

## Fase 2: i server dedicati

Li ha avviati il coordinatore con `server.sh`, uno dopo l'altro:

- dalle 15:59 alle 16:09 UTC tredici avvii: 34, 28, 28 e 28 controlli, nessun KO;
- dalle 17:12 alle 17:16 un riavvio in più per variante, quello che mancava (sotto): 12 controlli ciascuno, nessun KO.

I commit di queste prove sono diversi, e anche quelli delle corse del client (sotto), ma fra l'uno e l'altro cambiano solo documenti: `src/` è sempre quello di `644ba24`, e `tools/` è lo stesso per tutte le corse.

Qui c'è che cosa dicono i file grezzi; dove non è detto altro vale per tutte e quattro le varianti. Registri ed entità li ho decodificati con un secondo lettore, che non ha codice in comune con `telai.py` (`server/lettura/`).

| Domanda | Risposta |
|---|---|
| Il file di config vecchio è accettato in silenzio e resta com'era? | sì |
| Dopo il riavvio i due telai sono le stesse entità, non rifatte? | sì |
| Hanno gli stessi pezzi, durata, cella e proprietario? | sì, 85 valori su 85, anche riscritti dalla memoria del server riavviato |
| Di chi sono le righe WARN ed ERROR? | 122 in diciassette avvii: 106 del gioco, dei loader o delle librerie; 16 nostre, già ammesse |
| Che cosa chiederebbe chi gestisce un server? | le due righe ERROR a ogni avvio su Fabric |

### Il file di config vecchio

- **In silenzio:** nessuno dei diciassette `latest.log` ha una riga `Config file`, che il mod scrive per ogni problema del file.
- **Letto davvero:** il silenzio da solo non basterebbe. Ma dove il mod non trova il file ne scrive uno, e i server non ne hanno creato nessun altro in tutta la macchina: ogni loader ha quindi letto quello.
- **Com'era:** sha256 `fce5a785...` prima e dopo. Anche l'ora di modifica è rimasta quella della copia fatta dallo script prima dell'avvio (16:00:50, 16:03:27, 16:05:48, 16:07:44), e lo è ancora dopo il riavvio delle 17: nessuno l'ha riscritto, neanche uguale.

### I due telai dopo il riavvio

**Sono le stesse entità.**

- La console le trova con il loro UUID, nel loro punto e con l'etichetta `riletto`, una sola per tipo, entro 7,3 s da `Done (`. Il riallineamento non può rifare un telaio prima di 200 tick, cioè 10 s, e uno rifatto non avrebbe l'etichetta. Dopo altri 240-242 tick ci sono ancora.
- Nei chunk salvati alla fine ci sono due telai soli, tutti e due con l'etichetta (fra 120, 70, 14 e 8 entità).
- Su 1.20.1 c'è anche una prova indipendente: il gioco salva `PortalCooldown`, un contatore che su un telaio scende di uno per tick vissuto. Dopo il primo riavvio è -399, i 100 tick del primo server più i 299 del secondo (senza giocatori il gioco fa vivere le entità solo per i primi 300); dopo il secondo riavvio è -698, altri 299. Un telaio rifatto sarebbe ripartito da zero.
- Fra i due riavvii quel contatore è l'unica cosa cambiata nelle entità salvate. Su 1.21.1, dove resta a 0, non è cambiato nulla.

**Pezzi, durata, cella e proprietario sono gli stessi.** I due record hanno in tutto 85 valori: sei pezzi Rottame a testa (durata da 171 a 176 su 180), la cella a 7777 RE su 10000, il proprietario `9a000000-...-00ff`, il posto, l'orientamento e, per il pesante, la corporatura.

**Il riavvio in più serviva a questo.** Il mod riscrive il registro solo se cambia. Nella prima prova il server riavviato non ne aveva motivo, quindi il controllo rileggeva il file del server di prima e non poteva fallire. Ora, a server fermo, lo script aggiunge al registro una voce del vecchio schema 1: il server la deve convertire, e quindi riscrive tutto il file da ciò che ha in memoria.

| Variante | `Done` | Registro riscritto | Valori dei due telai: prima, con l'aggiunta, dopo |
|---|---|---|---|
| 1.20.1-forge | 17:13:05 | 17:13:38 | 85, 85, 85, tutti uguali |
| 1.20.1-fabric | 17:14:01 | 17:14:33 | 85, 85, 85, tutti uguali |
| 1.21.1-fabric | 17:14:52 | 17:15:23 | 85, 85, 85, tutti uguali |
| 1.21.1-neoforge | 17:15:42 | 17:16:13 | 85, 85, 85, tutti uguali |

La voce aggiunta è diventata su tutte e quattro un telaio indossato dello schema di oggi: è la prova che il file è nuovo, e anche che la conversione funziona su un server dedicato. Il controllo sa fallire: con un server finto che perde un pezzo dopo il riavvio dice `KO riletti, registro`.

### Le righe WARN ed ERROR

Nessun FATAL, nessuna eccezione, e `check_log.py` non rifiuta nulla in nessuno dei diciassette avvii. I quattro riavvii delle 17 hanno le stesse righe di quelli di prima.

| Variante | Righe per avvio | Che cosa sono | Di chi |
|---|---|---|---|
| 1.20.1-forge | 4 | `... is missing mods.toml file`, su quattro librerie di Forge | loader, solo in sviluppo |
| | 2 | `Assets URL 'union:...'` | gioco, solo in sviluppo |
| | 10, solo con un mondo nuovo | `forge-server.toml is not correct. Correcting` e le sue nove chiavi | loader: il file nasce lì, e all'avvio dopo non ci sono più |
| 1.20.1-fabric | 2 ERROR | `No data fixer registered for exoframe` e `... heavy_exoframe` | **nostre**, ammesse in `tools/log_allowlist.txt` |
| 1.21.1-fabric | 2 ERROR | le stesse due | **nostre**, ammesse |
| | 1 | `Reference map 'geckolib.refmap.json' ... could not be read` | GeckoLib, solo in sviluppo |
| 1.21.1-neoforge | 1 e 1 | il `refmap` di GeckoLib; `JarSelector` su `mixinextras` | librerie e loader |
| | 5 | `Ambiguity between arguments [teleport, ...]` | gioco |
| | 2 | `Assets URL 'union:...'` | gioco, solo in sviluppo |
| | 4 | `SERVER IS RUNNING IN OFFLINE/INSECURE MODE!` | gioco: il `server.properties` di quella cartella di prova ha `online-mode=false` |

### Che cosa chiederebbe chi gestisce un server

1. **Su Fabric, due righe ERROR con il nome del mod a ogni avvio.** Sono innocue: il gioco cerca un convertitore di dati per ogni entità che non è sua. Lo spiegano `docs/compat.md` e le checklist, ma non `README.md`, l'unico documento che chi gestisce un server aprirebbe. Proposta: una frase accanto al paragrafo della configurazione. `README.md` non è fra i file di questo task.
2. **Dopo l'aggiornamento il file di config non mostra la sezione `heavy`**, e il log non lo dice. È voluto, e `README.md` lo spiega già (il file non si riscrive, la sezione si aggiunge a mano).

Per il resto nulla: nessun `Can't keep up`, e a ogni arresto il mondo è salvato per intero. Su 1.20.1 chi legge l'NBT di un telaio vede `PortalCooldown` negativo e in discesa. Non ha effetti: il mod risponde sempre "in attesa" perché nessun portale porti via il telaio, e il gioco intanto conta.

## Le corse del client

**Quarantotto sequenze su quarantotto escono con 0**, con tutti i controlli dichiarati (14, 9, 9, 17, 11, 16 e 6 da `m3d` in poi) e ogni `log-check.txt` vuoto. Nessuna soglia è toccata, e ogni scatto mostra ciò che il nome promette. `tabella.sh` dice `OK tabella: 48 corse, 4 varianti` (`task-9-prove/corse-3/tabella.txt`).

| Variante | Commit | Scatti | Chi li ha guardati |
|---|---|---|---|
| 1.20.1-forge | `9228bf9` | 223 | io, tutti |
| 1.20.1-fabric | `e0ea0cb` | 223 | io i 106 di `m4c`, `m4d`, `m4p1` e `m4p2`; un altro lettore i 117 da `m3a` a `m4b` |
| 1.21.1-fabric | `fb45ad6` | 223 | io, tutti |
| 1.21.1-neoforge | `0007205` | 223 | io, tutti |

Il registro dei telai che i server hanno lasciato l'ho riletto con `telai.py` anche sulle due varianti 1.21.1. Esce con 0 su tutti i riavvii (con una e con due voci aggiunte dallo script); i due telai hanno i loro sei pezzi, da 171 a 176, e la cella a 7777 RE. Con un numero di voci sbagliato dice `KO`.

### I valori fuori dal testo di prima

Si scostano dal valore scritto più vicino di poco più dell'1 % al massimo, e nessuno è vicino alla sua soglia. Ora sono tutti nei testi. In grassetto ciò che era fuori.

| Valore | Scritto prima | 1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric | 1.21.1-neoforge | Soglia |
|---|---|---|---|---|---|---|
| `m3d` `inventario`, magenta | 18633-18831 su Forge 1.20.1, 18712-18810 su Fabric 1.20.1, 10779-10880 su 1.21.1 | 18753 | **18822** | 10782 | 10797 | nessuna |
| `m3d` `inventario`, larghezza e x | 166-176 da 318-323, 166-174 da 319-323, 98 da 356 | 166 da 323 | **176 da 318** | 98 da 356 | 98 da 356 | largo almeno 70 |
| `m4c` `vignetta`, schermo intero | 10119; 10095 su 1.20.1-forge | **10121** | 10119 | **10116** | 10119 | 160 per angolo |
| `m4c` `vignetta`, in basso a destra | 1961 | 1961 | 1961 | **1958** | 1961 | 160 |
| `m4d` luci da dietro (`giorno`, `luci`, `ricarica`) | 2771 | 2771 | **2770** | 2771 | 2771 | 1380 |
| `m4d` `fronte` | 209 | 209 | **208** | 209 | 209 | 100 |
| `m4d` `stati`, luci dei pezzi rotti | 160 in `24x28+571+363` | uguale | **162** in **`25x28+571+363`** | uguale | uguale | meno di `fronte` |
| `m4d` luci accese della B | 2247, 2248 | 2247 | **2249** | 2247 | 2247 | 1380 |
| `m4d` `spenta-giorno`, magenta | 17598; 17461 su 1.20.1-forge | **17558** | **17513** | **17315** | **17560** | 8790 |
| `m4p1` `indossato`, magenta | 22630-23153 | 23044 | **23178** | **22444** | 22948 | nessuna |
| `m4p1` `indossato`, larghezza | 285-295 | 292 | 295 | **284** | 295 | nessuna |
| `m4p1` `indossato`, riquadro | uno per variante | **`292x308+333+215`** | **`295x308+331+215`** | **`284x308+337+215`** | **`295x308+331+215`** | si contano le altezze |
| `m4p1` `finestra` | 8722-8884 | **8886** | **8890** | 8824 | **8885** | 4430 |
| `m4p1` `torso`, scatto intero | 5263-8986 | 5378 | 6466 | **9071** | 8770 | nessuna: conta il riquadro, 0 |

**Anche le corse di prima, dello stesso giorno, su 1.21.1-neoforge** (`corse/` e `corse-2/`). Ho messo contro i testi nuovi ogni valore di tutte le corse di oggi, 1056 (`tutte.py`, uscita in `corse-3/tutte.txt`). Sei uscivano:

- tre li ho fatti entrare nell'intervallo: il magenta dell'inventario (10777), quello di `spenta-giorno` (17314) e il riquadro della finestra (`91x121+435+314`);
- tre restano fuori perché la frase parla di altre corse: 453 luci di `ossa`, dove il testo dice "da 445 a 452" di una prova precisa; un riquadro di `indossato`, dove dice "nell'ultima"; e 3219 pixel di `torso`, dove dice "in una corsa per variante".

**Perché, su 1.21.1-fabric.** I sei valori fuori stanno in quattro controlli:

- `spenta-giorno` (-0,8 % dal minimo scritto), `indossato` (-0,8 %, e un pixel di larghezza) e `torso` (+0,9 %) seguono le braccia, che oscillano da ferme. In `indossato` le altezze (308 e 231), il rapporto 1,33 e le righe 215 e 522 sono quelle scritte.
- Nella vignetta mancano 3 pixel del braccio, che stanno proprio sulla soglia della misura: cambiano di 10 su 255 invece di 11, perché il loro colore di partenza differisce di un'unità (`876D51` contro `886D51`).

**La riga all'orizzonte c'è solo sulle due varianti 1.20.1**: 25 luci in `78x1+443+192`, con la tuta accesa e spenta. Sulle due 1.21.1 sono 0. È una riga di un pixel dove finisce il terreno, e si vede anche senza tuta (`m4p1` `vuoto`): non è del mod. `m4d_shots.sh:168` la dava solo a 1.20.1-forge: ora dice le due varianti.

**I totali della vignetta tornano**: ognuno è la somma dei quattro angoli della sua corsa. Il 10095 scritto prima era di una corsa precedente su 1.20.1-forge.

**Il resto è come era scritto**, `m4p2` compresa: le sue sei righe `ok` sono identiche sulle quattro varianti. Il vetro della visiera ha 30 pixel, 0 con i pezzi rotti e sul telaio nudo.

### I controlli fatti nel gioco

I comandi `execute if` fra i passi non hanno una riga `ok`, quindi li ho contati in `rcon.log`: tutti `Test passed`, nessun rifiuto. Sono 178 su 1.20.1-forge, su 1.21.1-fabric e su 1.21.1-neoforge: 62 in `m3b`, 13 in `m3c`, 6 in `m3c_rules`, 11 in `m3c2`, 13 in `m4a`, 17 in `m4b`, 36 in `m4p1` e 20 in `m4p2`. Su 1.20.1-fabric 177, perché `m4p1` ha una mira in meno.

Fra questi la **portata da terra** di `m4p2`, venti su venti: su 1.20.1-forge e su 1.21.1-fabric si vedeva per la prima volta. Da terra si smontano il busto, le braccia, l'elmo, la cella, le gambe e il telaio vuoto, e l'elmo si prende anche mirando alla testa.

**Su 1.20.1-fabric il pesante mira a meno blocchi**, ed è voluto: il blocco a media distanza, quello lontano da accovacciati, quello in alto, il pulsante e quello a carponi danno `MISS`, perché il server di quella versione li rifiuterebbe (design exoframe pesante §3.4). Lo script si aspetta proprio questo. Sulle due 1.21.1 le mire sono quelle di 1.20.1-forge.

### Gli scatti di 1.21.1-fabric

**Li ho guardati tutti e 223, e nessuno è sbagliato.**

- **62 accanto a quelli di 1.20.1-forge**, all'80 % della grandezza: i 56 che `confronta.py` dà come più diversi e altri 6 con una differenza piccola ma tutta in un posto (`m3c/hud-energia-bassa`, `m3b/11-uscito`, `m4a/stazione-posata`, `m4a/telaio-tolto`, `m4b/chiusa`, `m4p1/percorso/back`).
- **161 in fogli da sedici**, al 40 %: tutti gli altri.
- **I nove di riferimento** anche ingranditi al 200 % (l'icona al 400 %), presi con `scatti.sh` in una cartella di prova.

Che cosa cambia rispetto a 1.20.1-forge, e perché:

- **Il momento dello scatto.** Le braccia oscillano; un avviso del gioco o una riga di chat c'è o è già sparita (`m3b/01`, `m3b/11`, `m3c/vasca-spazio`, `m3c2/caricatore-*`, `m3c_rules/regole-barra`; in `m4a/telaio-tolto` cambia solo l'icona dell'avviso); in `m3b` il corpo è girato di qualche grado; gli oggetti a terra di `percorso/*` cadono a caso; `m3b/10` dice 55 % invece di 60 %; il triangolo dell'energia bassa in `m3c/hud-energia-bassa` lampeggia ogni mezzo secondo, come vuole il design §5.12, e qui è acceso.
- **La versione.** 1.21.1 ritaglia l'anteprima della tuta nel suo riquadro (`m3d/inventario`, `m3c/barre-inventario`). `m3d_shots.sh` lo dice già.
- **Il loader.** Il fianco dei cassetti della stazione è più scuro su Forge e NeoForge che su Fabric (`m4a/stazione-posata`, `m4a/nessun-telaio`, `m4b/chiusa`). Lì le due Fabric sono uguali fra loro, e il modello è un normale modello di blocco: l'ombra la calcola il loader, non c'è nulla da correggere.
- **L'istante già noto.** In `m3b/06-entrato-subito` il giocatore è senza tuta e senza telaio; mezzo secondo dopo la tuta c'è. È successo anche su 1.20.1-fabric.

**La spia dell'avambraccio** resta fuori dallo schermo anche qui. In `m3d/mappa` lo strumento conta 122 pixel rosso lampada in più dei 32 della cella, ma sono il bordo di rame dell'HUD sopra il magenta della manica, gli stessi sulle tre varianti.

### Gli scatti di 1.21.1-neoforge

**Li ho guardati tutti e 223, e nessuno è sbagliato**: 47 accanto allo scatto più vicino di 1.21.1-fabric o di 1.20.1-forge, e gli altri 176 in fogli da sedici. Il più diverso cambia nel 3 % dell'immagine, e cambia solo il momento: le braccia, l'icona di un avviso, la chat che sfuma, gli oggetti a terra.

**Un dubbio, risolto.** In `m3a/08-sdraiato` le braccia hanno un'altra inclinazione solo su 1.21.1-neoforge, identica in due corse: sembrava dipendere dal loader. Ma negli scatti di riferimento della parte 3a, dei primi di dicembre, le due pose sono scambiate (quella alzata è su 1.20.1-forge). È la fase della bracciata in quell'istante, non il loader.

`m3b/06-entrato-subito` qui prende l'istante prima di entrare, come su 1.20.1-forge.

### Gli scatti da spiegare, su 1.20.1-fabric

Li ho messi in ordine con lo script di confronto dell'altro lettore, e ho aperto a grandezza piena, accanto a quelli di 1.20.1-forge, i quindici che cambiano di più; gli altri li ho visti in fogli unici. Anche qui cambia solo il momento: le braccia (`pugno-*`, `front`, `luce-*`, `terza`) e gli oggetti caduti a terra, che se cadono vicini si uniscono (`percorso/*`).

In `messaggio-vignetta` di 1.20.1-forge, e in `vignetta-effetti` di 1.21.1-fabric, c'è una particella dell'effetto fortuna che il passo dà al giocatore: il colore è il suo, `59C106`, appena in ombra (`58BE06`).

**I nove scatti di riferimento** li ha presi `scatti.sh` anche qui, in una cartella di prova. Li ho guardati ingranditi: sono giusti, compresa l'icona.

### I tempi

**A variare è solo l'avvio.** I passi durano lo stesso su tutte le varianti, entro 4 s (8 in `m3b`). Il server è pronto dopo 13-28 s e il client entra dopo altri 16-45, su 115 esecuzioni. Il README diceva 15-35 e 25-50.

**Gli intervalli scritti**, in secondi (`durate.py`: le quattro varianti di oggi, la corsa di 1.21.1-neoforge in `corse-2/` e i minimi di prima ancora validi):

| Sequenza | Scritto prima | 1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric | 1.21.1-neoforge | Scritto ora | Esecuzioni | Controlli |
|---|---|---|---|---|---|---|---|---|
| `m3a` | 503-589 | 662, non conta | 572 | 584 | 599 | **503-599** | | |
| `m3b` | 115-132 | 257, non conta | 135 | 129 | 139 | **129-139** | | |
| `m3c` | 107-127 | 250, non conta | 124 | 116 | 126 | **116-128** | | |
| `m3c_rules` | 95-128 | 123 | 95 | 94 | 99 | **94-123** | | |
| `m3c2` | 80-100 | 116 | 89 | 88 | 97 | **80-116** | | |
| `m3d` | 196-225, 232 | 285 | 239 | 234 | 258 | **234-285** | 106-139, 84-107 | 33-39 |
| `m4a` | 175-201 | 196 | 181 | 173 | 173 | **173-196** | 158-177 | 14-19 |
| `m4b` | 193-208 | 236 | 194 | 195 | 217 | **193-236** | 166-206 | 28-38 |
| `m4c` | 343-492 | 484 | 450 | 434 | 478 | **434-484** | 157-178, 101-116, 89-104 | 86-95 |
| `m4d` | 375-376 | 410 | 383 | 392 | 411 | **375-411** | 232-256, 109-121 | 32-40 |
| `m4p1` | 466 | 507 | 466 | 483 | 507 | **466-507** | 195-219, 89-99, 149-164 | 26-30 |
| `m4p2` | 237-240 | 251 | 246 | 250 | 261 | **237-261** | 216-234 | 21-27 |

`m3a`, `m3b` e `m3c` di 1.20.1-forge non contano, perché sono partite prima della correzione delle 16:27: `m3b` e `m3c` avevano impiegato il doppio, quasi tutto nell'avvio, con i fili del client al lavoro per 71 s e in attesa di un processore per 378. Per questo le teste di `m3b` e `m3c` non dicono "sulle quattro varianti". Rifarle su 1.20.1-forge a macchina libera costa circa cinque minuti: direi di no, il numero serve solo a sapere quanto aspettare.

**In `m3c2_shots.sh` ho cambiato anche le parole**, non solo l'intervallo: 116 s smentiscono "circa un minuto e mezzo", e ora dice "da uno e mezzo a due minuti".

## Fase 3: i numeri, gli scatti, il commit

Fatta nel clone, avanzato in avanti veloce fino a `e8f658d`, un commit di sola memoria sopra la BASE `0bf3899`. Nessuna sicurezza di `tempo3.py` ha dovuto essere adattata. Intanto il ramo è andato avanti di un altro commit di sola memoria (`5566622`): il mio si unisce senza conflitti.

**Che cosa c'è nel commit:** i sessanta posti di `dove.md`, le otto voci chieste dal coordinatore, i suoi due testi e i diciotto scatti. Negli undici script cambiano solo commenti.

| Controllo | Esito |
|---|---|
| ogni numero dei testi nuovi contro le quarantotto corse (`corse-3/tabella-dopo.txt`) | nessuno fuori. Le misure sugli scatti di `m4d` sono quelle già prese per `tabella.txt`, con lo stesso `arm_measure.sh` |
| il codice degli undici script, senza i commenti, prima e dopo | identico |
| `*_SOLO_CONTROLLI=1` con gli script nuovi, le sette sequenze di 1.21.1-neoforge (`corse-3/controlli.txt`) | 7 su 7: tutti i controlli dichiarati (14, 9, 9, 17, 11, 16 e 6), con le stesse righe `ok` della corsa |
| `check_sources.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK data`, `OK art` |
| i tre `--selftest` | `OK passi`, `OK measure_lib`, `OK arm_measure` |
| `bash -n` sugli undici script, `git diff --check` | puliti |
| `git diff --stat 0bf3899 -- src` | vuoto: build, JUnit, `check_jars.sh` e test in mondo non si rifanno |
| il diff, riletto per intero | numeri e frasi giusti |

**I soli controlli non li ho rifatti sulle altre tre varianti.** Il codice è identico a quello che le ha appena misurate, e con la macchina occupata servivano altri tre quarti d'ora.

**Per il `README.md` della radice, riga 43.** Sei durate non reggono più:

| Sequenza | Dice | Con gli intervalli nuovi |
|---|---|---|
| `m3c2` | circa un minuto e mezzo | da uno e mezzo a due minuti |
| `m3d` | circa tre minuti e mezzo | da quattro a cinque minuti |
| `m4b` | poco più di tre minuti | da tre a quattro minuti |
| `m4c` | da sei a otto minuti | da sette a otto minuti |
| `m4d` | circa sei minuti | da sei a sette minuti |
| `m4p1` | da sette a otto minuti | circa otto minuti |

Le altre sei sono giuste. Gli altri documenti tracciati (ho tenuto fuori `docs/superpowers/` e `docs/memoria/`) non citano le durate delle sequenze.

**Il grafo** non l'ho aggiornato: nel clone sono cambiati solo commenti e un README.

## File cambiati

`tools/client/README.md` e undici script di `tools/client/`: `m3b`, `m3c`, `m3c_rules`, `m3c2`, `m3d`, `m4a`, `m4b`, `m4c`, `m4d`, `m4p1` e `m4p2_shots.sh` (94 righe aggiunte, 96 tolte). Diciotto PNG nuovi in `docs/test-in-gioco/m4p2-screenshot/`, 1,5 MB.
