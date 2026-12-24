### Conformità alla specifica

Conforme (commit `5fb8bd3`): negli undici script e nel README cambiano solo testi, ci sono i diciotto scatti, nessuna soglia e nessuna riga di codice toccata. Restano due rilievi Minor sui testi.

Da controllare da parte del coordinatore (non verificabile da questo diff):
- i comandi di fine task (build, 502 JUnit, `check_jars.sh`, 316 test in mondo) non sono stati rifatti da chi ha implementato perché `src/` non cambia: li copre solo la verifica finale;
- lo Step 2 chiede `*_SOLO_CONTROLLI=1` sulle cartelle: rifatto solo su 1.21.1-neoforge, sette sequenze su sette (`task-9-prove/corse-3/controlli.txt`). Basta, perché il codice degli script è identico (punto 3);
- le durate nel `README.md` della radice stanno fuori da questo commit.

**1. Numeri contro le corse** (log e scatti in `corse-3/`, `task-10b-prove/tabella-48.txt`, `diario.txt`). Tutti tornano:

| # | Numero scritto | Riscontro |
|---|---|---|
| 1 | `m3a` 503-599 s | oggi 572, 584, 599 (503 è un minimo di prima); vedi M2 |
| 2 | `m3b` 129-139 s | 135, 129, 139 |
| 3 | `m3c` 116-128 s | 124, 116, 126; 128 in `corse-2` |
| 4 | `m3c_rules` 94-123 s | 123, 95, 94, 99 |
| 5 | `m3c2` massimo 116 s | 116, 89, 88, 97 |
| 6 | `m3d` 234-285 s | 285, 239, 234, 258 |
| 7 | `m3d` magenta inventario: 18822 (Fabric 1.20.1), minimo 10777 (1.21.1) | log di 1.20.1-fabric; `corse/` |
| 8 | `m4a` 173-196 s, esecuzione 158-177 | 196/181/173/173; 177/164/159/158 |
| 9 | `m4b` 193-236 s, esecuzione 166-206 | massimo 236 (206) su 1.20.1-forge, 166 su due Fabric |
| 10 | `m4c` 434-484 s, controlli 86-95 | 484/450/434/478; totale meno esecuzioni 86/95/87/95 |
| 11 | `m4c` vignetta, schermo da 10095 a 10121 | oggi 10121, 10119, 10116, 10119 |
| 12 | `m4d` luci 2771 e 2770, `fronte` 208, `stati` 162 in `25x28+571+363` | log `ok` di 1.20.1-fabric |
| 13 | `m4d` `spenta-giorno` da 17314 a 17598 | 17558, 17513, 17315, 17560; 17314 in `corse/` |
| 14 | `m4p1` `indossato` 284-295 px, 22444-23178, riquadri delle quattro varianti | tabella, identici |
| 15 | `m4p1` `finestra` fino a 8890 | 8886, 8890, 8824, 8885 |
| 16 | `m4p1` `torso`, scatto intero 5378-9071 | 5378, 6466, 9071, 8770 |
| 17 | `m4p2` 237-261 s, controlli 21-27 | 251/246/250/261; 21/25/24/27 |

**2. "Sulle quattro varianti" e intervalli.** Vere per le righe cambiate di `m4p2` (tutte "uguale su tutte" nella tabella), `bordo`, `visuale`, riga all'orizzonte solo sulle due 1.20.1, `m4d` "entro due pixel". Due eccezioni: M1 e M2.

**3. Codice degli script.** Passate con `awk` tutte le righe `+` e `-` di `tools/client/*.sh` nel diff: ognuna è un commento, e nessuna riga nuova supera i 120 caratteri.

**4. S1-S8.** Il testo nuovo di ognuna compare una volta sola nel suo file (`m3c2_shots.sh` due, README cinque, `m3b_shots.sh` una). Il testo vecchio non c'è più (in S5 e S7 resta perché contenuto nel nuovo). Rispetto agli script:
- S1-S3: sette `recipe take` in `m3c2`; stazione, kit e pesante in `m4a:290`, `m4b:303`, `m4p2:225`;
- S4: `client_shot.sh:523-524` copia `server.log` se il comando del server è partito (`spid`);
- S6: `STEPS_ONLY` compare solo in `client_shot.sh`, e la coda di `m3b`, `m3c_rules`, `m3c2` riporta la sua uscita;
- S7: i due test esistono (`ExoframeGameTests.java:2901`, `HeavyFrameGameTests.java:436`), i passi 40 (`m3b`) e 16 (`m4p1`) sono quelli detti;
- S5 e S8: coerenti con quanto descritto; la causa di S8 ("al tick dopo") non l'ho ricontrollata nel codice.

**5. Sei scatti.** Nessun testo di debug, nome di giocatore o percorso; ognuno mostra ciò che il nome dice.
- `1.20.1-forge-icona-pesante`: erba e barra, con l'icona del pesante nel secondo posto.
- `1.20.1-forge-pesante-sulla-stazione`: pesante grigio di spalle, senza pezzi, in piedi sulla stazione; fra le gambe, lontano, l'altro.
- `1.20.1-forge-acceso-buio`: scatola buia, pesante appena visibile, cella rossa accesa.
- `1.21.1-neoforge-anteprima-90`: schermata della stazione, anteprima del pesante di fianco, intera, magenta; torso scelto.
- `1.21.1-neoforge-spento-giorno`: pesante di spalle di giorno, cella rosso scurissimo.
- `1.21.1-neoforge-oggi-accesa-giorno`: tuta di oggi magenta da dietro, cella e spie accese, HUD al 100%.

In più, sui diciotto PNG: 960x540, chunk solo `IHDR`, `PLTE`, `IDAT`, `IEND`.

**6. README e teste degli script.** Stesse durate per le undici sequenze toccate; numero di controlli coerente (14, 9, 9, 17, 11, 16, 6).

**Server dedicati.** Partite le quattro varianti: 17 avvii (5 su 1.20.1-forge, 4 sulle altre), `OK` con 34/28/28/28 controlli, poi un riavvio in più ciascuna con 12 (`corse-3/server.txt`, `server-<v>.log`, `riletti-<v>.log`). Nei `latest.log` conservati in `task-9-prove/server/<v>/`: un `Done (` ciascuno, nessuna riga `Config file`; le righe ERROR sono due per avvio sulle due Fabric, zero altrove; sha256 del config vecchio `fce5a785...`. Secondo il rapporto, dopo il riavvio i due telai erano le stesse entità, con 85 valori su 85 uguali nel registro riscritto; questa rilettura non l'ho decodificata di nuovo. Fra i quattro commit delle corse del client `src/` e `tools/` non cambiano (`git diff 9228bf9 0007205`, vuoto).

### Punti di forza

- Confronto completo dei valori con le quarantotto corse, con i fuori intervallo dichiarati uno per uno.
- Il riavvio in più che costringe il server a riscrivere il registro rende falsificabile la rilettura.
- Le esclusioni dalle durate e il controllo rifatto su una sola variante sono detti apertamente nel rapporto.

### Rilievi

#### Critical
Nessuno.

#### Important
Nessuno.

#### Minor

- **M1. `tools/client/README.md:212` (riga `vignetta`): manca 1958.** Su 1.21.1-fabric l'angolo in basso a destra ha dato 1958 (totale 10116). La riga presenta 1961, con le sole eccezioni di 1.20.1-forge. Il totale 10116 sta nell'intervallo, l'angolo no, e 1958 non compare in nessun testo (`m4c_shots.sh:249-251` parla delle due esecuzioni per variante della parte 4d, e resta vero come storia). La frase del rapporto "Ora sono tutti nei testi" è quindi inesatta per questo valore. Rimedio: aggiungere "e 1958 in una corsa su 1.21.1-fabric".
- **M2. `tools/client/README.md:350`: intervalli senza le tre corse escluse, non detto.** Le corse di oggi su 1.20.1-forge hanno dato `m3a` 662 s, `m3b` 257, `m3c` 250 (server fino a 54 s, ingresso del client fino a 111 s). Il paragrafo scrive "503-599 s sulle quattro varianti", "13-28 s" e "16-45 s", e attribuisce le corse a "lavori leggeri" accanto. L'esclusione ha una ragione, ma sta solo nel rapporto. Rimedio: una mezza frase (tre corse su 1.20.1-forge sotto carico pesante non contate), oppure togliere "sulle quattro varianti" per `m3a`.

### Giudizio

**Qualità del task:** Approved

**Motivo:** i numeri controllati tornano con le corse, il codice degli script non è toccato, correzioni, scatti e server reggono alla verifica. I due rilievi sono di precisione dei testi e si possono chiudere con due frasi.
