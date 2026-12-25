# Ultima revisione della 4p-3, ri-revisione della seconda metà delle correzioni

Diff `2ab2aeb..8848d4a`. Il checkout non è stato toccato: le prove sono su cloni e copie in
`<scratchpad>/m4p3/revfix-resto/`. Niente Gradle, client o server. Le righe sono quelle di `8848d4a`.

## Finding Verdicts

**[1]** — ADDRESSED. `build.gradle.kts:183-192`. Con `grep` nelle prove i file letti fuori da `src/` sono proprio i quattro
dichiarati. Gradle non l'ho lanciato: per il rosso e il verde ho letto i log dell'implementatore (`h1-1-*.log`): prima
`UP-TO-DATE` e `FROM-CACHE`, dopo cade `SuitScaleTest` (`expected: <2.9> but was: <1.65>`); per gli altri tre file, tre righe
`has changed`.

**[2]** — ADDRESSED. `GlowMaskTest.java:165` e `:187-189`. Compilata con `javac` la prova vecchia e quella nuova, su copie delle
risorse: con un osso `pieceHelmet_*` senza `cubes` la vecchia cade con `NullPointerException`, la nuova passa (5 su 5); con
una UV spostata di 0,5 la vecchia passa, la nuova cade con `ArithmeticException: Rounding necessary`; senza guasti passano
tutte e due.

**[3]** — ADDRESSED. `SuitRendererImpl.java:236`. Solo il commento.

**[4]** — ADDRESSED. `tools/client/README.md`, riga di `run_checks`: "cinque" (`mira`, `mosso`, `bordo`, `visuale`, `telecamera`,
i cinque `verdict` dello script).

**[5]** — ADDRESSED. README, sotto la tabella di `m4p1_shots.sh`: riquadri, rapporti e conti su una variante; `mira`, `mosso` e
`bordo` sulle quattro; per `visuale` e `telecamera` rimanda alle loro righe, che dicono due varianti.

**[6]** — ADDRESSED. Testate di `m4p1_shots.sh`, `m4p2_shots.sh:42-44`, `m4p3_shots.sh:64-66` e le due voci del README che ne
parlano: è detto come margine. Il paragrafo di `m4p2_shots.sh` nel README non ne parlava, quindi non c'era una terza voce da
correggere. "173" e "128" sono quelli dell'elenco (l'implementatore, con i suoi riquadri, conta 174 e 129).

**[7]** — ADDRESSED. `m4p3_shots.sh:125-133` e la riga del README sulle uscite: "o dove due facce si incrociano" con i due
pixel, "in 200 prove per vista al più 30".

**[8]** — ADDRESSED. `m4p1_shots.sh:243-245` e la riga `accovacciato` del README.

**[9]** — ADDRESSED. `m4p1_shots.sh:338-340` e README. Guardati `china-oggi`, `china-pugno` e `pugno-piccone` delle corse finali
di 1.21.1-fabric: il testo corrisponde.

**[10]** — ADDRESSED. `client_shot.sh:439`: nel file italiano del gioco, in tutte e due le versioni, `options.graphics.fast` è
"Semplice". README: 4,455, 3,4925 e 1,10, come in `FrameBuildTest` e `HeavyReachTest`.

**[11]** — ADDRESSED. `docs/compat.md:313` e `:480`. Con `javap` sui quattro jar: `useOn` comincia con `calculateHitResult`,
`onUseTick` lo rifà e chiama `BrushableBlockEntity.brush`. "tranne il pennello" è diventato una frase sua.

**[12]** — ADDRESSED. `README.md:11`.

**[13]** — ADDRESSED. `arm_measure.sh:154-157` e `:257-265`, `m4p3_shots.sh:210-216`, `m4p2_shots.sh:329-341`. La soglia è il terzo
argomento di `lamp_mask`; il modo stampa `braci=`.
- Autoprova verde. Con la soglia tolta da `measure_braci` è rossa (`braci=1100` invece di 1400); senza il modo nuovo è rossa
  (`misura sconosciuta 'braci'`).
- Variabili ereditate (fra cui `rosso`, `RED`, `min`, a 0.08, 0.01 e 0.9): `luci` e `braci` rispondono sempre uguale.
- Soli controlli, script di `2ab2aeb` e nuovi, su copie degli scatti finali: verdi tutti e due (`m4p3` sulle quattro varianti,
  `m4p2` sulle tre che lo hanno).
- Scatti del difetto nel client e a luce piena: vecchi `ok`, nuovi `KO luci-fronte` (74 e 78), `KO luci-retro` (231 e 230),
  `KO luci-buio` (588). Scatti di giorno al posto di quelli al buio: `KO` con 93 e 236 braci.
- Rosso massimo di quella tinta: 9 negli scatti giusti di `m4p3` (4 nella cella di `m4p2`), fino a 38 nel difetto. "da 21 in
  su" è giusto (0,08 di 255 è 20,4).

**[14]** — ADDRESSED. `client_shot.sh:792-797`, README ("La chiusura", uscite), design §13. La stringa è nel `save` di
`PlayerDataStorage` dei quattro jar, in un `warn` sotto un `catch Exception`. Rosso e verde del log di prova: letti lo script e
l'uscita dell'implementatore (`14-prova-chiusura.sh`, `14-15-chiusura.txt`), coerenti con il codice.

**[15]** — ADDRESSED. `client_shot.sh:785-787`.

**[16]** — ADDRESSED. `docs/compat.md:482`, con tutte le precisazioni. Un conto mio a parte dà 110 celle per i menu e 256 per i
cartelli, dal nono e dal decimo blocco tutti, più in basso dal quinto e dall'ottavo, salita al più di 3 (menu 2). Con `javap`:
cartello a 64,0 dall'angolo su 1.20.1, `canInteractWithBlock(pos, 4.0)` su 1.21.1, menu di Forge `BLOCK_REACH + 3,5`; la
stazione passa da `AbstractContainerMenu.stillValid`.

**[17]** — ADDRESSED. `README.md:11`: "quasi intero".

Comandi veloci rifatti: `client_shot.sh --selftest` `OK passi`, `measure_lib.sh --selftest` `OK measure_lib`,
`suit_reference.py --selftest` `OK suit_reference: 49 casi`, `bash -n` sui cinque script, `git diff --check` pulito,
`git diff --stat` su `tools/art` e `src/main/resources` vuoto.

## New Breakage in the Fix Diff

None.

## Out-of-Scope Observations

Non bloccanti: il "circa 15 s" dell'autoprova di `arm_measure.sh` nel README va rimisurato a macchina libera, e il grafo in
`graphify-out/` è indietro (tutti e due già segnalati dall'implementatore).

## Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
