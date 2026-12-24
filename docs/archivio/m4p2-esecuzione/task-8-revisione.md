### Spec Compliance

- ✅ Conforme. Tutti i file dell'elenco hanno il loro hunk (`m4p2_shots.sh`, `client_shot.sh`, `tools/client/README.md`, `tools/README.md`); `measure_lib.sh` è la correzione chiesta nell'incarico, in un commit suo. Passi 1-9, sei controlli, riquadri e soglie come nelle sezioni comuni; `src` e `graphify-out/` non compaiono nel diff. Due scostamenti, motivati e voluti: 20 s invece di 8 prima di `acceso-giorno`, e `bordi` contro il fondo senza tuta invece che contro `anteprima-0`; `HEAVY_RECT` in `luci-*` è quello dell'incarico.
- ⚠️ Non verificabile dal diff: `1.20.1-forge` e `1.21.1-fabric` non hanno un'esecuzione di questa sequenza (Task 9); i conti 497 JUnit e 312 test in mondo non sono stati rimisurati (`src` invariato secondo `task-8-prove/fine-task.txt`); il `README.md` della radice non elenca `m4p2_shots.sh` (il rapporto lo attribuisce al Task 10b: da controllare lì).

### Strengths

- Ogni passo che cambia il mondo ha la sua condizione sul server, e una che non riesce ferma l'esecuzione (`checked()` di `client_shot.sh`); i due "non c'è" sono stati provati nei due versi nel client vero (`controlli-server.txt`), l'elmo tolto dalla fascia di mezzo ferma al quarto clic (`senza-elmo.txt`).
- `luci-*` accoppia spento e acceso e vuole la differenza tutta in `CELL_RECT`: un pesante assente o spostato è `KO` (`guasti.txt`: 147911 e 7029 pixel).
- `bordi` contro lo sfondo della texture chiude il buco della parte grigia presente a tutti gli angoli, provato lato per lato; un fondo non leggibile dà `KO`.
- `@click ... maiuscole`: il tasto passa da `held_key`, rilasciato su interruzione (`interrotto.txt`); passi giusti e sbagliati nel selftest, visti rossi.
- `unset CLIENT_SHOT` (`measure_lib.sh:79`) con un caso di selftest che senza la correzione è rosso.
- World cancellato a ogni esecuzione (`client_shot.sh:385`, controllato): il passo della ricetta non può riuscire per uno sblocco rimasto da prima.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. **Se i trascinamenti non girano l'anteprima, la sequenza dà `OK`** (plan-mandated: la tabella dei tre controlli non ha un controllo di rotazione). `tools/client/m4p2_shots.sh:250-252` (i tre `@trascina`), `:326-344` (`anteprima`), `:346-366` (`bordi`). `anteprima` chiede a 21, 90 e 180 gradi solo `magenta >= PREVIEW_MIN` e lo stesso numero nella schermata, il riquadro solo a 0; `bordi` chiede solo che non si tocchino le strisce; `scelta` usa solo `anteprima-0`. Prova fatta: copia degli scatti buoni con `anteprima-0` al posto di `anteprima-21`, `-90` e `-180`, `M4P2_SOLO_CONTROLLI=1` → sei `ok` e `OK 1.21.1-neoforge`, uscita 0, con `magenta=15916` e `146x216+615+77` a tutti e quattro. Un trascinamento ignorato (regressione della vista del pesante, passo che non arriva) lascia non guardati il lato più largo e il fianco, cioè quello che `bordi` dice di rifiutare ("una parte grigia che girando tocca il bordo"), senza che nulla lo dica: la rotazione è l'unico passo senza una condizione che fermi o bocci. Come correggere: in `anteprima` (o in `bordi`) volere che ogni angolo differisca nel ritaglio da quello prima di almeno una soglia misurata, come `rotazione` di `m4a_shots.sh`, o almeno il riquadro a 90 gradi molto più stretto di quello a 0 (misurati 75 contro 146); poi il rosso con `anteprima-0` al posto di `anteprima-90`, e la riga nella testata e nella tabella del README.

#### Minor (Nice to Have)

1. `tools/client/m4p2_shots.sh:256`: il passo 8 comincia senza `clear`, e i suoi conti (`matches 1`) presumono l'inventario vuoto lasciato dai passi 6 e 7. Un residuo raccolto dopo `exoframe remove` fermerebbe l'esecuzione con un errore che accusa il clic sbagliato. Un `clear $u` prima di `gamemode survival` lo evita.
2. `tools/client/m4p2_shots.sh:216-217`: `recipe take` non è provato prima del lingotto, quindi il passo distingue "mai sbloccata" ma non "sbloccata da altro" (per esempio all'ingresso). La testata e il README dicono che la sblocca il lingotto: o lo si prova, o la frase si restringe.
3. `task-8-prove/scatti-1.21.1-neoforge/` ha 12 scatti su 13: manca `icona-vuota.png` (sta solo nella cartella temporanea dell'esecuzione). Con la sola cartella delle prove i controlli e i rossi non si rifanno (`mancano gli scatti: icona-vuota`). Da copiare.

Controlli fuori dal diff, per rischio: "dopo il primo clic la mano non è più vuota" (`Handouts.give` riempie la mano per ultima, `frame/Handouts.java`; `mainHandAction` in `frame/FrameInteractions.java`: il rischio non c'è); "una misura fallita passa" (`take_measure`, `val`, `box`, `verdict` in `measure_lib.sh`: non passa); mondo riusato (sopra). Unica esecuzione mia: i soli controlli sulla copia del punto Important 1.

### Assessment

**Task quality:** Needs fixes

**Reasoning:** La sequenza e il passo `@click` sono solidi e le condizioni sul server reggono; ma tre dei quattro angoli dell'anteprima sono verificati solo se la vista ha davvero girato, e nessun controllo lo dice: la prova sulla copia dà `OK`.
