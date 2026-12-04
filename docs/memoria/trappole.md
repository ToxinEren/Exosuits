# Trappole già viste

Ogni voce dice cosa succede e come si evita.

## Strumenti dell'assistente

- **Script dei workflow**:
  - Uno script con un carattere come ⚠️ (U+FE0F) scritto letterale viene rifiutato. Si scrive con l'escape: `'\u26A0\uFE0F'`.
  - Attenzione: nei parametri degli strumenti la sequenza barra rovescia, u e quattro cifre esadecimali diventa il carattere. Per scriverla come testo in un file la si costruisce con `chr(92)` in Python.
  - Il blocco `meta` dev'essere un letterale puro.
  - Niente `Date.now()`, `Math.random()` o `new Date()` senza argomenti.
- **Riavvio del contenitore**: i lavori in background (workflow e agenti) si fermano senza risultato e senza ripresa automatica. I file su disco restano: repo, cartella del registro, blocco appunti, il promemoria fuori dal repo in `/home/user`.
  - I risultati già arrivati di un workflow si recuperano dal suo `journal.jsonl` (righe `type: result`, con `agentId` e `result`), nella cartella `subagents/workflows/<run>/` della sessione.
  - Il resto si rilancia.
- **Workflow lenti su questa macchina**: con 4 CPU il tetto è 2 agenti alla volta (min(16, CPU-2)), quindi un workflow di 9 agenti dura ore. Conviene tenerli corti, o usare agenti singoli in parallelo.
- **Ultracode spento** (lo dice un messaggio di sistema): niente strumento Workflow senza una richiesta del proprietario. Si lavora con agenti singoli (Agent), con i prompt lunghi scritti in un file che l'agente legge.
- **Cartella corrente**: dopo molti comandi la shell torna a `/home/user`. Conviene usare percorsi assoluti o `cd /home/user/exosuits &&` in testa.
- **Edit dopo la compattazione**: un file letto prima della compattazione va riletto prima di modificarlo, altrimenti lo strumento rifiuta.
- **Uscite lunghe**: il file di uscita di un agente in background non si legge, perché riempie il contesto. Si aspetta la notifica.
- **Notifiche dei workflow**: il risultato arriva in un file `.output` (JSON). Si legge con uno script Python che stampa solo le parti utili.

## Processo

- **Minor nel giro di correzione**: non ci vanno (fix-loop.md). Una volta avevo scritto nel registro "da piegare nel prossimo giro", ed era sbagliato. I Minor restano nel registro per la revisione finale. Si può piegarne uno nel task dopo, se quel task riscrive comunque la stessa riga.
- **Revisori pre-giudicati**: mai scrivere a un revisore "non segnalare X" o "al massimo Minor". Un problema discutibile si decide dopo, con un ruling.
- **Verifiche divise** (un confutatore smentisce, l'altro conferma):
  - Si pesano le prove: una misura o una proiezione tarata vale più di un caso sintetico.
  - Se il problema tocca il testo del piano, decide chi coordina con un ruling, prima di correggere.
- **Implementatore e hook di stop**: mentre un implementatore lavora, l'hook vede i suoi file non committati. Non vanno committati da chi coordina.

## Client vero e misure

- **Giravolta da fermo**: dopo un `tp` di 180° il corpo resta girato fino a una cinquantina di gradi rispetto alla testa. Si raddrizza solo camminando o colpendo, quindi `@tieni w 0.8` e di nuovo lo stesso `tp`.
- **Telecamera di fronte (F5 due volte)**: sta a quattro blocchi dal giocatore e può finire dentro un telaio piazzato. Prima si sposta il giocatore.
- **WARN innocuo**: "Shader rendertype_entity_translucent_emissive could not find sampler named Sampler2". Esce due volte per corsa (all'avvio e dopo F3+T) su entrambe le versioni. Non è della mod e sta tra i messaggi innocui del README del client.
- **Prima persona**:
  - Il mirino ha circa 260 pixel chiari, quindi `chiari` si misura solo in terza persona.
  - L'HUD della tuta ha 32 pixel rosso lampada: la cella, in `4x8+142+486` dentro `176x70+4+466`. `prima` li toglie.
- **Spia dell'avambraccio**: nella posa di riposo in prima persona resta sotto il bordo dello schermo. La si guarda solo nella checklist PC (mappa a due mani, colpo a mano vuota).

## GeckoLib e disegno

- **Strato luminoso**: mai `AutoGlowingGeoLayer` o `AutoGlowingTexture` su questo renderer. Lo strato è `GlowLayer` in `SuitRendererImpl`, l'ultimo:
  - prende tipo e colore dal renderer;
  - chiama `endBatch` solo con un `MultiBufferSource.BufferSource`.
  Vedi design M4 §16.
- **Errori di disegno**: un errore dentro un disegno della tuta lo prendono `SuitDraw` e `FirstPersonArm`. Lo scrivono una volta sola nel log, "Suit rendering failed…".

## Rete, build, git

- **Mirror Gradle**: uno script init Gradle globale è rifiutato dal classificatore. Non si aggira. Con un 429 da Maven si aspetta.
- **Push**: "This repository moved" è innocuo. Il riferimento `origin/<ramo>` non si aggiorna da solo (vedi `come-si-fa.md`, Git).
- **Memoria**: una sola build o un solo client alla volta. Fra un client e una build, `./gradlew --stop` se la memoria non basta.
