### Spec Compliance

- ✅ Spec compliant. Ogni voce di "Files" del brief ha il suo hunk (20 file); firme, annotazioni dei mixin, sezioni delle configurazioni, distanze dei test in mondo, passo della barca e testi sono quelli del brief e di §14.15.
- Extra, dichiarato: `"@attendi 1"` in `hit_floor` fra il blocco rimesso e il clic destro (`tools/client/m4p1_shots.sh:591`). Accettabile: cambia solo il percorso di prova, il motivo e' misurato (3 clic persi su 60 senza nessuna barca, 0 su 30 con l'attesa, prova 11) e sta nel commento.
- ⚠️ Non verificabile qui:
  - build, JUnit, jar, test in mondo e corse del client: letti dalle prove 01-14, non rifatti; le uscite citate ci sono e coincidono con il rapporto (516 JUnit e 318 test per variante, 18 `ok` su `1.20.1-fabric` e `1.21.1-neoforge`, rosso fermo sul passo della barca);
  - che il jar di produzione di `1.20.1-fabric` parta con i due agganci: resta al passo 1 della checklist;
  - `README.md` (righe 11 e 35: il mixin del client, "316 test") non e' di questo compito: va al Task 13. Il grafo e' indietro rispetto al codice: lo rifa' chi coordina.

### Strengths

- `frame/SuitReach` e' la sola regola: `HeavyReach.onBlockRange` la chiama e la copia e' uscita con le sue tre asserzioni, passate in `SuitReachTest`. `null`, entita' non giocatore, giocatore senza pesante e in creativa tornano il numero ricevuto (`SuitReach.java:40-57`); log una volta sola con `AtomicBoolean`; nessun riferimento al package client oltre al nome nei Javadoc.
- I due mixin: descrittori completi, una sola chiamata, nessuna logica; gestore statico per il bersaglio statico; `require = 4` spiegato; `index = 2`; nessun MixinExtras nella classe che carica Forge 1.20.1. I nomi di produzione e le quattro costanti sono nella prova 07; il fermo con `require = 5` (`4/5`) e con un nome che non c'e' (`0/1`) nella prova 05.
- `build.gradle.kts` e le configurazioni concordano: ogni classe e' compilata solo dove una configurazione la elenca, e la voce solo di Fabric e' scritta con la cartella.
- `check_jars.sh`: la riga tolta da (e2) ("non elencato") non lascia buchi, perche' ogni nome di `TARGETS` sta in `COMMON` o in `CLIENT`; i tre difetti del brief danno un `FAIL` ciascuno e quelli di prima sono ancora presi (prova 06).
- Test in mondo: premessa sulla distanza asserita, pulizia in `finally`, telaio di oggi provato davvero, rossi per il motivo giusto (prove 02 e 04), con la barca vista cadere anche da sola.
- La causa della corsa caduta e' stata misurata invece di rilanciare finche' passava.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `docs/compat.md:313` e `docs/compat.md:480`: sul pennello le due frasi dicono piu' di quanto e' vero. La 313 dice che gli scarti della mira "valgono anche per lui"; la 480 dice che al bordo succede con gli altri oggetti, "tranne il pennello, il server non lo rifiuta". Gli scarti valgono solo per **cominciare** (il clic sul blocco mirato). Tenendo premuto, `BrushItem.onUseTick` chiama `calculateHitResult` e spazzola il blocco colpito da quel raggio (`getBlockPos`), non quello mirato (verificato con `javap` sul jar di `1.20.1-fabric`), e nemmeno li' il server controlla distanze. Quindi con il pennello gia' in uso si spazzola anche un blocco senza contorno, fra quelli che la mira scarta, entro 5,75 lungo il raggio. Il comportamento e' coerente con §14.15; va corretto il testo, per esempio: "il pennello comincia solo da un blocco mirato; tenendolo premuto il suo raggio puo' passare anche su un blocco senza contorno".

### Assessment

**Task quality:** Approved

**Reasoning:** La regola e' una, gli agganci sono sottili e con i bersagli verificati, e controlli e test sono stati visti rossi per il motivo giusto. Resta solo un'imprecisione di documentazione sul pennello, da correggere con due frasi.

Controlli fuori dal diff, ognuno per un rischio: `javap` di `BrushItem` (il pennello segue il blocco mirato o il suo raggio?); `grep` di testi superati su "mira", "solo di Fabric" e "5 blocchi" in `docs/compat.md`, checklist, `tools/` e `src/main/java` (nessuna frase dice piu' che il mixin della mira e' il solo della configurazione solo di Fabric); §14.15 del design. Le righe lunghe di `docs/compat.md` e della testa di `m4p1_shots.sh`, troncate nella lettura del diff, sono state rilette dal checkout.
