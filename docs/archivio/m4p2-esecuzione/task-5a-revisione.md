### Spec Compliance

- ✅ Conforme. Controllati nel diff (`0e9063b..52bfa4b`), file per file:
  - `FrameRules.java`: tre `switch` esaustivi su `FrameBuild`, nessun `if` sul pesante. Penalità `min(base × m, max(base, 0,75))`; tetto di 30 applicato prima di `penalties.protectionMultiplier()`; consumi in `consumptionMultiplier`, da cui passano tick, moduli, salto e usi. `STANDARD` dà i valori di prima.
  - `ExoframesConfig.Heavy` (tre `double` a 3,0) e `ConfigValidation` (`positive(..., MAX_MULTIPLIER)` dentro `present(input.heavy, "heavy", c)`); Javadoc della classe e di `MAX_MULTIPLIER` aggiornati.
  - `EnergyMeter.tick`: stessa firma, millesimi, somma con il riporto e RE interi in `long`, richiesta alla cella limitata a `Integer.MAX_VALUE`.
  - `FrameBuild.java`: solo il Javadoc della classe.
  - I cinque file di test del brief hanno i loro casi, con i numeri del brief. `heavyDiffersFromTodayOnlyInItsOwnNumbers` non è allentato: controlla i numeri di tutti e due i telai, il bonus della portata, e confronta ancora tutti gli altri componenti di `FrameEffects`.
  - `m4p1_shots.sh`: 5 s, 3 s, 12 s; testata con 0,12 e 0,15 blocchi per tick. `tools/client/README.md` e il paragrafo della config di `README.md` aggiornati, con campi, predefinito, limiti e file di prima.
  - Un solo file fuori elenco, `docs/compat.md`: lo chiede il vincolo "I documenti restano veri".
  - Nessuna riga WARN o ERROR nuova, nessun mixin, pacchetto o evento, niente sotto `graphify-out/`.
- Prove lette in `task-5a-prove/`: il rosso ha i messaggi attesi (contatore 0 e 205 032; 4 JUnit; 2 test in mondo con `frame_armor` 15, 4 992 e 4 985); fine task con 492 JUnit e 310 test in mondo per variante; `m4p1_shots.sh` `OK`. I conti tornano: 485 + 7 = 492, 308 + 2 = 310. Non ho rieseguito nulla.
- ⚠️ Non verificabile dal diff, per chi coordina: testi fuori da questo task che ora sono vecchi, e che vanno assegnati. `README.md:11` e `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` (righe elencate dal rapporto dell'implementatore) spettano ai Task 10a e 10b; `docs/memoria/trappole.md:134` (0,18 e 0,24) a chi coordina.

### Strengths

- Le tre regole stanno ciascuna in un metodo privato piccolo e documentato (`baseSpeedPenalty`, `chargedProtection`, `consumptionMultiplier`); il ciclo della protezione non è toccato.
- I test distinguono gli errori plausibili: valori della config tutti diversi fra loro e da 3, un uso (`SHOCKWAVE`) oltre al salto, la matrice base per moltiplicatore, il terzo caso del contatore per il limite a `Integer.MAX_VALUE`. Diciassette difetti messi apposta, ciascuno con un rosso.
- Il Javadoc di `ConfigValidation` non promette più che i millesimi stiano in un `int`.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `tools/client/README.md:246` (riga `torso`) e `tools/client/m4p1_shots.sh:371-372`: dicono che lo scatto intero va "da 4540 a 9376" pixel, ma la corsa di questo task ne ha 4527 (`task-5a-prove/m4p1-neoforge.txt`, riga `ok torso`). Il numero è informativo e non entra nel controllo, ma l'intervallo scritto non è più vero: portare il minimo a 4527 nei due posti.

### Controlli fuori dal diff

- Rischio: un chiamante di `protectionPointsFor` o di `consumptionMultiplier` che presuma il telaio di oggi. `graphify callers protectionPointsFor` e una ricerca in `src/main/java`: il primo lo chiamano solo i test, il secondo solo `FrameRules`.
- Rischio: un client che valuta le regole con la propria config. `new FrameRules` sta solo in `RedstoneExoframes.java:59` e `:156`, e il diff non aggiunge chiamanti.
- Rischio: una base fuori da 0-1 che renda negativa la velocità. `frame.baseSpeedPenalty` passa da `c.unit` (`ConfigValidation.java:187`).
- In mondo, le asserzioni a 0 RE e senza busto di `heavyModifiersAreThreeTimesTodays` sono state viste solo verdi (lo dice il rapporto). Le stesse regole hanno il loro rosso nei JUnit: non lo conto come rilievo.

### Assessment

**Task quality:** Approved

**Reasoning:** le regole, la config e il contatore fanno ciò che il brief chiede, il telaio di oggi resta invariato e i test verificano il comportamento reale. Resta solo un intervallo informativo da aggiornare nei documenti della sequenza.
