### Spec Compliance

- ✅ Spec compliant (commit `b3b22f3`, letto nel clone). Ventisette posti applicati su trentatre' (contati), lasciati i quattro in attesa del proprietario e i due di `tools/client/README.md`; applicati `d13-unione`, `d13-revisione`, `d13-tempi`; fatte le tre osservazioni. Sette file di soli documenti, niente in `src/`, `tools/`, `graphify-out/`, `docs/memoria/`.
- ⚠️ Non verificabile da questo diff (dipende dal commit del Task 9, che deve andare su `main` insieme):
  - la cartella `docs/test-in-gioco/m4p2-screenshot/`, nominata in `README.md:65` e nella checklist della 4p-2. I nomi citati corrispondono ai diciotto file gia' prodotti;
  - in `tools/client/README.md`: i tempi (stessi numeri di `README.md:43` e del §13), la spia dell'avambraccio, la frase sugli scatti di riferimento;
  - il nuovo punto del design (`...exoframe-pesante-design.md:983`) dice che le correzioni dell'ultima revisione sono "gia'" nelle testate degli script: controllare che a unione fatta sia vero.

Controlli eseguiti:

1. Numeri contro `tabella-48.txt`, riga per sequenza e variante:
   - `README.md:43`: i dodici intervalli contengono le durate delle corse che contano (es. `m3c2` 88-116 s, `m3d` 234-285, `m4b` 194-236, `m4c` 434-484, `m4d` 383-411, `m4p1` 466-507); le tre escluse sono quelle cominciate prima del rimedio.
   - design `:956`: 2247 e 2249, 2771 e 2770 (1.20.1-fabric), 600, zeri da spente sulle quattro. Il rosso della cella non e' nella tabella: misurato di nuovo sugli scatti `m4p2` di `corse-3`, (145,22,15) sulle due 1.20.1, (146,22,15) sulle due 1.21.1, spento (32,5,3) su tutte.
   - design `:959`: 237-261, 375-411 (A 232-256, B 109-121), 466-507 (A 195-219, B 89-99, C 149-164); il minimo gia' scritto resta dove vale ancora.
   - design `:962`: le 25 luci all'orizzonte sono sulle due 1.20.1 e 0 sulle due 1.21.1.
   - design `:1001` e `m3b-entrare-e-uscire.md:93`: guardati gli scatti `06-entrato-subito` del 24/12. In `corse-3` il giocatore e' senza tuta sulle due Fabric, in `corse-2` su 1.21.1-neoforge: tre varianti, 1.20.1-forge no.
2. "Sulle quattro varianti":
   - le sei righe di `docs/compat.md` nominano controlli di `m4p2`/`m4a`, usciti con 0 sulle quattro; nessuna parla del PC o dei jar di produzione;
   - `README.md:11` lascia al PC i jar di produzione;
   - checklist 4p-2 `:58`: dodici sequenze per quattro, 48; `m4d` e `m4p1` hanno due controlli in piu' di `main` ciascuno (`spenta-giorno`/`spenta-buio`, `bordo`/`visuale`); le soglie numeriche delle undici sequenze di prima, confrontate con `main`, non cambiano (solo variabili nuove); i server dedicati sono girati con `src/` di `644ba24` (`task-9-report.md`, fase 2);
   - checklist 4p-2 `:56` ("gli altri su tutte e quattro"): controllato nelle prove del Task 8b, rischio che il cammino del telaio di oggi mancasse su 1.21.1-neoforge. C'e': la sequenza della prova rossa li' lo fa camminare (`rosso-1.21.1-neoforge/uscita.txt`), e il difetto messo toccava il solo pesante.
3. Testi che dicono ancora di aspettare le corse: cercati in `README.md`, `docs/compat.md`, checklist `m4*`, design del pesante; nessuno. Le frasi "arriva in una parte dopo" rimaste nella checklist della 4p-1 (`:55-56`, `:320-321`) descrivono i jar della 4p-1, e la nota in testa dice che cosa cambia con quelli nuovi.
4. Le tre osservazioni, lette con i passi:
   - §1.4 (design `:40`): l'ultima riga di §12.13 elenca le differenze del telaio di oggi, anche quelle di §12.14, e §2.6 le due eccezioni. La frase ora e' vera.
   - passo 22: la checklist chiede "annota" solo con una finestra piu' larga di 16:9 e se la spia si vede; `:296` dice lo stesso. La "Scala" del punto di preparazione e' gia' nella voce delle versioni di §13.
   - 4p-1 `:54` e `:322`: "con la 4p-3", senza rimandi a sezioni che qui non ci sono.
5. Nient'altro e' cambiato: il diff parola per parola ha solo le modifiche richieste, piu' due strette su valori misurati (rosso della cella, luci all'orizzonte sulle 1.20.1) e il messaggio di commit, coerente.

### Strengths

- Il testo preparato per `d13-finestra` diceva piu' del misurato (il controllo a 32 e' solo di 1.21.1-neoforge) ed e' stato stretto a "nelle corse finali".
- I valori fuori posto sono scritti con la loro variante, e quelli che sono misure datate sono lasciati e dichiarati nel rapporto.
- Il rapporto corrisponde al diff in ogni punto controllato; le due righe `KO` di `controlla_diff.py` sono falsi positivi spiegati.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

- `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:962`: "Per questo accesa ne ha 2247 e non i 2771 di §6.2" resta secco, mentre `:956` ora dice "da 2247 a 2249, secondo la variante e la corsa". Le due frasi stanno nello stesso §13; chi legge la seconda crede a un valore unico. Basta "ne ha circa 2247 (`:956` sopra)" o "da 2247 a 2249".

### Assessment

**Task quality:** Approved

**Reasoning:** I numeri scritti tornano con la tabella e con gli scatti, le frasi sulle quattro varianti sono vere per la cosa che nominano, e il perimetro e' rispettato. Resta una sola frase gemella da allineare, e l'unione va fatta insieme al commit del Task 9.
