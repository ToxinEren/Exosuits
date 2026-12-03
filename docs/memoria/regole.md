# Regole e scelte del proprietario

Ogni voce ha la data (2026, ora UTC). Dove due voci si contraddicono vale la più recente. Le voci superate stanno in fondo, solo per capire la storia. Le parole del proprietario sono tra virgolette, con i nomi di modelli e di terzi tolti.

## Come lavorare

- **Autonomia** (12/11 e seguenti): l'assistente costruisce la mod da solo nel cloud. "riprendi" vuol dire continuare da dove si era.
- **Lingua**: rispondere in italiano, semplice e breve. Mentre si lavora, righe di stato brevi.
- **Limite settimanale** (27/11): "ti dò il limite fino al 80% procedi".
  - Ci si ferma vicino a 0,80, a un confine di task.
  - Nessun nuovo implementatore sopra circa 0,75.
  - Conta solo il limite generale dei sette giorni (15/11: "Intendevo solo quello generale"). La sonda è in `come-si-fa.md`.
- **Vicino al limite** (15/11): mettere in pausa i workflow perché non falliscano, e avvisare il proprietario.
- **Modelli** (17/11): "vai con [il modello grande]".
  - Implementatori, revisori e agenti dei workflow usano il modello grande.
  - Il modello grande è oggi anche quello della sessione.
- **Workflow**:
  - Con ultracode attivo si usano per i lavori sostanziali.
  - Per le richieste banali no (17/11): "addirittura un workflow per farmi scaricare un file".
- **EULA** (13/11): "ti do il consenso al eula". Le corse del server di prova nel cloud usano `EXO_ACCEPT_EULA=true`.
- **Permessi**: "consenti tutto tu per me va bene".
- **L'assistente sul PC** (12/11): "collegati con lui dato che gestisce tutto".
  - Coordina il lavoro dal PC del proprietario.
  - Le checklist per il PC (`docs/test-in-gioco/`) sono per lui e per il proprietario.
- **Memoria** (3/12): "scriviti dei file MD così non scordi le cose e le conoscenze acquisite, nuova regola". Questa cartella.
- **Compattazione** (3/12): il proprietario ha portato la compattazione automatica a 1M token ("keep all"). Le compattazioni saranno più rare, ma la memoria resta la regola.

## Licenza, dati, repo

- **Licenza** (13/11): "tutti i diritti riservati", nessuna scadenza. Il repo resta privato.
- **Dati personali**: "l'importante è che non ci siano dati personali sul jar pubblicato su curseforge".
  - Il controllo (g) di `tools/check_jars.sh` lo verifica.
  - Nei documenti si scrive "il proprietario" e "l'assistente sul PC", mai nomi o indirizzi.
  - L'indirizzo email del proprietario non va mai a servizi esterni.
- **Asset**:
  - Niente asset della mod precedente nel repo; del suo codice si può riusare qualcosa, con l'attribuzione.
  - Le immagini di riferimento del proprietario e i fogli di terzi non entrano mai nel repo.
  - Lo stesso vale per la cartella `strumenti/originali/` dello zip dell'exoframe pesante.

## La mod: arte e design

- **Grandezza** (13/11): la tuta è alta almeno 3 blocchi.
- **Piedi** (13/11): "devono essere identici" a quelli dell'immagine di riferimento del proprietario, solo i piedi. Il nucleo di redstone del modello resta.
- **Anti-obiettivo**: nessuna forma riconoscibile di opere di terzi (design §2).
  - Eccezione del proprietario (27/11): l'exoframe pesante (militare, in più rispetto a quelle del design) resta com'è, con la sagoma del suo modello.
  - Va aggiunto il nucleo di redstone che manca, acceso sulla schiena: "Tienila com'è ma aggiungi il redstone core che manca (controlla mi ricordo così)".
- **Prima persona** (17/11): "In prima persona, dentro la tuta, si vede il braccio della tuta."
- **Stazione e HUD** (27/11):
  - Direzione A, "Officina".
  - Stazione senza slot: materiali e tinte dall'inventario, pezzi montati col cursore.
  - Un telaio sbloccato che un altro raccoglie e ripiazza resta del proprietario.
  - HUD in basso, nell'angolo opposto alla mano principale.
  - Barra dell'energia verde, rosso, grigio. L'HUD quasi tutto verde quando tutto è a posto va bene.
  - Le anteprime nello stile A vanno nel gioco.
  - Si tengono il bordo di rame più visibile e la cornice d'acciaio smussata dell'HUD.

## Git e repo (regole di lavoro)

- **Commit**:
  - Li firma l'ambiente. Mai `-c commit.gpgsign=false`, mai `--no-verify`, mai un'identità impostata a mano.
  - In fondo al messaggio, le due righe di attribuzione che indica il promemoria di sistema.
- **Storia**: mai force-push, mai riscriverla. Nessuna pull request se non chiesta.
- **Nomi vietati**: nessun nome di modelli o di fornitori di IA nei documenti e nel codice, nemmeno nei nomi dei file. Fanno eccezione le righe di attribuzione dei commit. Negli archivi i modelli diventano "modello grande" e "modello intermedio", e i percorsi del blocco appunti `<scratchpad>`.
- **Commenti del codice**: Javadoc e commenti in italiano, con apostrofi ASCII. Identificatori, eccezioni e log in inglese. Si cita il design ("design M4 §16"), mai piano, task, registro, revisione o ruling.
- **Spike**: le modifiche usa-e-getta non si committano mai.
- **Hook di stop**:
  - Le modifiche dell'assistente si committano e si pushano.
  - I file a metà di un implementatore no: il suo task lo committa lui.
  - Il push dei commit degli implementatori lo fa chi coordina.
- **Una sola build** Gradle o un solo client vero alla volta (4 core, 15 GB).
- **Rete**: il rifiuto di uno script init Gradle globale (mirror) non si aggira. Con un 429 da Maven si aspetta o si chiede.

## Cosa non scrivere in questa cartella

Prima di ogni commit questo comando non deve stampare niente. L'elenco dei nomi è scritto in ROT13, così la riga stessa non li contiene: modelli e fornitori di IA, i nomi di terzi della direzione artistica, la mod precedente, il nome del proprietario e dell'assistente sul PC, l'email, i percorsi del blocco appunti.

```bash
grep -rniE "$(echo 'pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|veba ?z(n|b)a|snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|/gzc/pynhqr|\.pynhqr/' | tr 'a-zA-Z' 'n-za-mN-ZA-M')" docs/memoria
```

## Voci superate (non valgono più)

- 15/11: agenti dei workflow col modello grande, la sessione con il modello "direttore". Poi 16/11: tutto col "direttore" "per ora". Sostituite dal 17/11.
- Limiti: 50% (15/11), 70% del modello "direttore" (16/11), 95% con ripresa giovedì alle 18 (17/11), 50% (18/11), ripresa il 19 alle 17 (18/11). Sostituiti dall'80% del 27/11.
- 13/11, ispirazione "dalle armature potenziate di un videogioco e dall'armatura di un film": poi diventata l'anti-obiettivo del design §2, con la sola eccezione dell'exoframe pesante.
