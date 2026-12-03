# Come si fa

Procedure provate in questo progetto. Per i dettagli di build, controlli e client vero fanno fede i README in `tools/` e i Global Constraints del piano in corso.

## Sonda del limite settimanale

1. Con lo strumento remoto `send_message` si manda "ok" alla sessione sonda `session_018Fcbc1oFbWHGMWWvo3nVsZ`. Il proprietario la conosce come la chat "sonda uso".
2. Si legge l'ultimo evento con `list_events(session_id=<quella>, kinds=["rate_limit_event"], limit=100)`:
   - `unifiedWindows.seven_day.utilization` è l'uso (0,30 = 30%);
   - `resetsAt` è l'azzeramento in secondi epoch (1796918400 = 10/12 alle 16:00 UTC).
3. Con `kinds` il filtro si applica dopo aver letto la pagina, quindi serve `limit=100`: con 12 o 30 la pagina può non avere eventi. Subito dopo l'invio l'evento nuovo può non esserci ancora; si rilegge dopo un'altra azione.
4. Quando sondare: prima di ogni nuovo implementatore e prima di un workflow grande. Il valore va scritto nel registro.

## Una parte, dall'inizio alla fine

1. **Ricognizioni e verifica dei fatti** (workflow), poi l'aggiunta al design in `docs/superpowers/specs/`, poi il piano in `docs/superpowers/plans/`, in italiano, con la skill writing-plans.
2. **Esecuzione** con la skill subagent-driven-development, come sotto.
3. **Revisione finale di tutto il ramo**, un'ondata di correzioni, poi l'avanti veloce di `main`: `git push origin <sha>:refs/heads/main`.
4. **Archivio dei fascicoli**:
   - La cartella del registro va sul ramo `archivio/m3c-fascicoli`, in `docs/archivio/<parte>-esecuzione/`, con un `LEGGIMI.md`.
   - Si lavora in un worktree a parte.
   - Prima si ripuliscono il nome del proprietario, i nomi dei modelli e dei fornitori, il nome dell'assistente sul PC, i percorsi del blocco appunti e i link delle sessioni.
   - Poi si cancella la cartella del registro.

## Esecuzione di un piano (subagent-driven-development)

- **Script e testi**: la cartella della skill si trova con `find / -type d -path '*subagent-driven-development/scripts' 2>/dev/null`.
  - Script: `sdd-workspace PLAN`, che stampa la cartella del registro; `task-brief PLAN N`; `review-package PLAN BASE HEAD [OUT]`.
  - Testi accanto: `implementer-prompt.md`, `task-reviewer-prompt.md`, `re-review-prompt.md`.
  - In `references/`: `fix-loop.md` (va riletto prima di ogni giro), `handling-reports.md`, `cannot-verify.md`, `final-review.md`, `preflight.md`, `resuming.md`.
- **La cartella del registro** è `.superpowers/sdd/<piano>/`, ignorata da git. Contiene:
  - `progress.md`, il registro: prima riga `# SDD ledger — plan: <piano>`;
  - `contesto-comune.md`, il piano senza le sezioni dei task, da rigenerare a ogni modifica del piano;
  - `task-N-brief.md`, `task-N-report.md`, `task-N-dispatch.md`;
  - i pacchetti di revisione.
- **Prima di ogni implementatore**: BASE = `git rev-parse HEAD`, scritto nel registro. Implementatori uno alla volta.
  - L'implementatore lavora sul ramo, committa e non pusha. Il push lo fa chi coordina.
  - Rapporto completo nel file, risposta breve.
- **Revisione di un task** (workflow):
  - Due lenti indipendenti, per esempio spec e qualità, e misure e rischi.
  - Poi due confutatori per ogni problema Critical o Important.
  - Il pacchetto si costruisce solo sui file del task (`-- tools/` o i percorsi del task), senza i commit di documenti di chi coordina.
- **Smistamento** (fix-loop.md):
  - I Minor vanno nel registro come `Task N: minor (deferred): …` e non entrano nel giro di correzione. Li smista la revisione finale.
  - Un problema in conflitto col testo del piano lo decide chi coordina, con un ruling nel registro prima di agire. Si corregge il piano e si rigenera `contesto-comune.md`.
  - Ogni voce "non si può verificare dal diff" si chiude da sé o entra nel giro.
- **Giro di correzione**:
  - Giri 1-3: si riprende lo stesso implementatore (SendMessage all'id) con i problemi copiati alla lettera.
  - Giri 4-5: un implementatore nuovo, più capace.
  - Ogni giro finisce con una ri-revisione mirata, con il pacchetto da FIX_BASE, la testa vista dalla revisione prima.
  - Al quinto giro si decide da sé, con un ruling per ogni voce aperta.
- **Righe fisse del registro**:
  - `Ruling Pnn: <cosa> — <perché> — <costo se sbagliato>`
  - `Task N: fix round R/5 (<X> addressed, <Y> open — …; commits a..b)`
  - `Task N: complete (commits <base7>..<head7>, review clean)`

## Git in questo ambiente

- **Avviso del server**: il push stampa "This repository moved" (il repo ha cambiato maiuscole). È innocuo.
- **Riferimento locale vecchio**: il remote non ha la refspec di fetch, quindi dopo un push `origin/<ramo>` resta vecchio e l'hook di stop dice "unpushed commits".
  - Controllo: `git ls-remote origin <ramo>`.
  - Allineamento: `git update-ref refs/remotes/origin/<ramo> <sha>`.
- **Firma**: `git log --format=%G?` dà N, perché manca `allowedSignersFile`. Si guarda l'intestazione: `git cat-file -p <sha> | grep -c ^gpgsig` deve dare 1.
- **Documenti di chi coordina** (piani, design, memoria): commit con i percorsi espliciti, `git commit -F - -- <percorsi>`, mai `git add -A`.

## Build, controlli, client vero

- **Fine di ogni task**: i comandi esatti sono nei Global Constraints del piano. In breve:
  - la build e il `collectJar` delle quattro varianti con `./gradlew --console=plain`;
  - il conto dei JUnit;
  - `tools/check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh`;
  - i selftest di `tools/client/arm_measure.sh` e `client_shot.sh`;
  - `tools/run_gametests.sh`, 256 test per variante.
- **Le quattro varianti**: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge.
  - GeckoLib 4.8.4 su 1.20.1, 4.9.3 su 1.21.1.
  - Stonecutter: condizioni solo in `compat/impl/`, `platform/` e `compat/Ids.java`, nella forma `//? if >=1.21 {` … `//?} else {` `/*…*/` `*///?}`.
- **Client vero**:
  - Lo pilota `tools/client/client_shot.sh` con passi come `@attendi N`, `@scatto nome`, `@tieni w 0.8`, `F`, `F5`, `F3+t`.
  - Le sequenze `m3a…m4d_shots.sh` fanno scatti e controlli; le misure sono in `arm_measure.sh` e i verdetti in `measure_lib.sh`.
  - Finestra 960×540, scala 2, `EXO_ACCEPT_EULA=true`. Una corsa m4d dura circa 4 minuti.
  - `M4D_SOLO_CONTROLLI=1` rifà i controlli su una cartella che ha già gli scatti.
- **Soglie degli scatti**: la metà del valore misurato su 1.21.1-neoforge, arrotondata per difetto alla decina e mai sotto 10. Va scritta in testa allo script con il valore misurato accanto, e ogni controllo dice il riquadro.

## Parlare col proprietario

- In italiano, frasi brevi, senza gergo. Prima la cosa importante.
- Le domande con scelte (AskUserQuestion) hanno l'opzione consigliata per prima. Si chiede solo quello che spetta a lui.
- I file da guardare (immagini, video, modelli) si mandano con SendUserFile, senza workflow.
