# Task 10b, last half

## Context

The message with which the coordinator resumed the author of the documents, once the forty-eight client runs had ended (the rules of `task-10b-incarico.md` stay in force):

L'ultima metà dei tuoi documenti può partire: le quarantotto corse sono finite (48 su 48 uscita 0, l'ultima alle 19:58:24 UTC del 24/12) e la verifica finale è verde su `0bf3899` (20:03 UTC: 502 JUnit e 316 test in mondo per variante, nessun avviso fuori elenco).

**Dove.** Il clone `<scratchpad>/m4p2/clone-documenti`: ramo nuovo `m4p2-ultima-meta` dalla testa di `origin/m4p2-banco` (`e8f658d`; il checkout è l'origine). Non toccare `/home/user/exosuits`.

**In parallelo** l'agente del Task 9 sta scrivendo il suo tempo 3 in un altro clone: `tools/client/**` e `docs/test-in-gioco/m4p2-screenshot/**`. Sono suoi: se uno dei tuoi posti ci cade, lascialo e scrivimelo. Tutto il resto dei documenti è tuo.

**La tabella** la sto facendo io: `task-10b-prove/tabella-48.txt` nella cartella del registro. Non rilanciare `tabella.sh` (dura minuti e la macchina è già carica): aspetta che il file finisca con `OK tabella: 48 corse`, e intanto fai il punto 1.

1. **Le tre osservazioni** di `task-10b-prove/osservazioni.md`: si cerca per contenuto, i numeri di riga sono vecchi.
2. **`ultima_meta.py`** come dice `ultima-meta.md` ("Come si finisce"): prima il controllo, poi i posti "da confermare", poi `--scrivi`.
   - La cartella `docs/test-in-gioco/m4p2-screenshot` nel tuo clone non c'è ancora: creala vuota (git non la vede), così lo script passa. I nomi dei diciotto scatti sono in `task-9-prove/tempo3.py`: ogni rimando a uno scatto deve usare uno di quei nomi.
   - Posti "se": **sì** a `d13-unione` (la parte arriva su `main` in una volta sola) e a `d13-revisione`; il valore di `revisione.esito`: "Nessun difetto critico o importante nel codice. Le correzioni, di soli testi, sono già in questo documento, nelle checklist, in `docs/compat.md` e nelle testate degli script; i difetti piccoli rimandati che servono alle parti dopo stanno in questi riporti." `d13-tempi` sì, se le durate sono in linea secondo la tua regola. Nessuna risposta del proprietario su secchi, salita, clic e protezione: quei quattro restano come sono.
   - Durate: contano le corse cominciate dopo le 16:28 UTC (le tre di `tempi.esclusi` restano fuori) e quelle di `corse-2`; se un minimo già scritto vale ancora non si alza.
3. **"Già verificato"** nella checklist della 4p-2, e le frasi gemelle altrove: adesso sono fatti, rileggi che dicano il vero (corse di chiusura, 502 e 316, la data 24 dicembre 2026, i jar di `644ba24`).
4. Controlli: `git diff` riletto per intero, `check_sources.sh`, `check_data.sh`, `check_art.sh`, `git diff --check`, `controlla_diff.py`, niente in `src/` e in `tools/`, nessun nome vietato, nessun percorso di questa macchina. I comandi pesanti con `nice -n 19`; niente Gradle, client o server.
5. Un commit solo, firmato dall'ambiente, con il messaggio della parte 5 di `ultima-meta.md` e le due righe di attribuzione. Niente push: lo porto io.

Rispondi con: stato, sha, posti applicati e lasciati con il motivo, valori fuori posto se ce ne sono, i controlli. Il rapporto intero in coda a `task-10b-report.md`, com'eri rimasto.
