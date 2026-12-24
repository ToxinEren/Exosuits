### Spec Compliance

- ✅ Spec compliant (con i quattro scostamenti decisi da chi coordina, tutti presenti).
  - Step 1: i due test in `gametest/CellGameTests.java:515` e `:553`, registrati, con i passi del brief (compreso il torso di prima senza `unlit` a 0 RE); rossi con il difetto del brief e con due difetti aggiunti, messaggi citati in `task-6b-prove/luci-in-mondo.txt`, poi 312 verdi.
  - Step 2: seconda esecuzione in `<cartella>/spenta` con vista piatta, passi e scatti come nel brief (`tools/client/m4d_shots.sh:245`, `:283`); `spenta-giorno` e `spenta-buio` (`:399`, `:406`); `SPENTA_RECT=960x240+0+200` con la ragione (`:173`); `giorno` con chiari >= 350 e colore del vetro >= 10 (`:322`); `unset EXO_SHOT_MAIN_HAND` (`:137`), variante sconosciuta con uscita 2, `log-check.txt` in "solo controlli" per A e B; testata con le tre frasi chieste (`:66`, `:82`). Le soglie di prima non cambiano.
  - `arm_measure.sh`: tre rettangoli e le uscite attese del brief; ogni condizione di `luci` tolta fa fallire (`selftest-arm_measure.txt`).
  - Step 3: `OK` con undici controlli su 1.21.1-neoforge e 1.20.1-forge (righe finali di `m4d-neoforge.txt` e `m4d-forge.txt`); le tre copie guaste danno `KO` sul controllo giusto.
  - Step 4: `docs/compat.md`, `tools/client/README.md`, `m4d-grafica.md` (punto B e passo 15), "Sofisticata" nei tre file; i due commenti (`SuitRenderer.java`, `DebugWear.java`) ora sono veri.
  - Mondo di Forge 1.20.1 in un commit a parte (`build.gradle.kts:126-136`), con il messaggio chiesto. Nessun file di `graphify-out/` nel diff; i commenti nuovi citano il design.
- ⚠️ Cannot verify from diff:
  - `README.md:41` dice ancora "nove controlli" e "circa quattro minuti". Il file è del Task 10b, ma il suo Step 2 nel piano non nomina questa frase: chi coordina la aggiunga all'incarico.
  - I numeri della B sulle due Fabric mancano (Task 9); le luci spente sulle Fabric non sono provate nel client. La testata e il README lo dicono.
  - Conti (497 JUnit, 312 in mondo), build e script di controllo: letti in `fine-task.txt`, non rifatti.

### Strengths

- Ogni controllo nuovo è provato rosso due volte: su copie guaste e, meglio, con due difetti veri nel codice (senza strato delle luci; luci sempre accese), con esiti diversi e spiegati.
- La debolezza della sola misura dei chiari (il vetro nero passava, 689 >= 350) è stata trovata, mostrata con il vecchio script e chiusa; le copie con `luce-fronte-nudo` e `buio-fronte` provano che le due metà di `giorno` servono entrambe.
- `wornTorsoLightsFollowTheCell` asserisce le premesse (0 RE, `frame_armor` 8) prima dell'esito, e l'ultimo passo usa davvero uno stack nuovo: il secondo difetto lo fa diventare rosso.
- La correzione del mondo di Forge ha rosso riprodotto con il seme cattivo, due verdi, lettura di `level.dat` e la prova da una cartella che non c'è ancora.
- Documenti coerenti con il codice nei punti controllati fuori dal diff: `StationLayout.suitView` (luci dalla cella, `cell.stored() > 0`), `SuitSummaryTags` (`unlit` assente o non numerico = acceso), `GameTestKit.cell(int)` (capacità della config).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `build.gradle.kts:134`: con il mondo piatto il log dei test di Forge 1.20.1 ha ora una riga ERROR del gioco base, `No key layers in MapLike[{}]` (detta nel rapporto). Non nomina la mod e non fa fallire nulla, ma è rumore nuovo nell'uscita. Si può provare a toglierla scrivendo anche `generator-settings` con gli strati del piatto; altrimenti basta che resti nota.
2. `build.gradle.kts:134`: su Forge restano accesi difficoltà facile e nascita delle creature (`mondo-forge120.txt`: `doMobSpawning=true`), a differenza delle altre tre varianti. Rischio dedotto, non osservato: in un mondo piatto a y -60 possono nascere slime fra i test e rifare un rosso intermittente. `spawn-monsters=false` nello stesso file lo eviterebbe senza cambiare la difficoltà; non è richiesto dall'incarico.

### Verifiche fatte

- Diff letto per intero, in più passate perché lungo. Nessun test rieseguito: nessun dubbio di lettura che le prove salvate non coprano.
- Rischio "il `doLast` di un task `Delete` saltato quando non c'è nulla da cancellare": la prova da cartella assente in `mondo-forge120.txt` mostra il file scritto.

### Assessment

**Task quality:** Approved

**Reasoning:** I test in mondo e i due controlli nuovi verificano il comportamento vero e sono visti rossi per le ragioni giuste; le soglie di prima non si muovono e i documenti toccati sono veri. Restano due note minori sul mondo dei test di Forge e una frase di `README.md` da affidare al Task 10b.
