### Spec Compliance

- ✅ Spec compliant per la prima metà (Step 1 fino al primo commit). I quattro file della lista hanno il loro hunk; nulla in `src/`, `graphify-out/`, `docs/memoria/`.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - L'unione di `tools/client/README.md` con gli altri due rami: sono toccate righe lunghe che esistevano già (numpy in "Cosa serve", le righe delle variabili `EXO_SHOT_*`, "Quanto dura", "La grafica giusta..." in "Cosa non copre"). Al cherry-pick va controllato che resti il testo di tutti i rami. Nessun paragrafo di quel file è stato rimpaginato; in `tools/README.md` e nella testa di `measure_lib.sh` sono rimandate a capo poche righe.
  - I numeri della grafica vera (99980, 96592, 82, 230, 184 pixel, `EYES_RECT`): vengono dal calcolo e da scatti finti fatti con lo stesso riferimento; li conferma la seconda metà. Le altre tre varianti non sono state corse (non richiesto qui).
  - I conti 502/316: non rifatti, coerenti con un diff senza `src/`.

### Strengths

- Ogni controllo ha il suo minimo e cade da solo: `daylight` vuole `pixel >= REF_*_MIN` e `sbagliati` fra 0 e `REF_MAX` (`tools/client/m4p3_shots.sh:190-193`), `lit` vuole `attesi >= 1` (`:183`); `val` dà -1 e `verdict` fa fallire `misura-non-riuscita`.
- Le camere `FRONT`, `BACK`, `EYES` sono scritte una volta e servono sia ai `tp` sia a `--camera` (`:111-113`, `:193`, `:198`, `:212`).
- numpy chiesto prima di tutto, come in `m4p1_shots.sh` (`:102`); il rosso in `rosso-numpy.txt` è convincente (senza la riga il client parte, con la riga uscita 2 e nessuna cartella).
- Regole degli scatti misurati rispettate: `@attendi 12` come primo passo, F1 due volte, nessun F5, nessuno scatto misurato di giorno dopo la scatola, interfaccia visibile al buio (`:145-165`). I quattro `execute if entity` (`:154`) coprono `debug place` e un `V` perso; `energy 0` lo guardano `retro` e `luci-retro`, e in `rcon.log` risponde "Cell charge set to 0 RE".
- `EXO_SHOT_SERVER_CONFIG` e `EXO_SHOT_CLIENT_PREFS` tolte, le altre quattro imposte, come in `m4p2_shots.sh`.
- Messaggi in italiano, commenti che citano solo il design, `README` al presente con ciò che la sequenza non prova.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `tools/client/m4p3_shots.sh`, testa (dopo il blocco dei controlli, circa `:54-61`): manca la voce "Da guardare, non misurati:" che il modello `m4p2_shots.sh` (e `m4p1`, `m4d`) ha; l'incarico chiede le stesse voci. Il contenuto c'è solo nel README ("si guarda in `fila-*`..."). Rimedio: due righe prima di "Le regole degli scatti misurati" (`fila-*` e `occhi-giorno`: come sta il pesante; `buio-*` e `occhi-buio`: quanto si notano le luci).
2. `tools/client/m4p3_shots.sh:108-109`, `:127-128`, `:131-151`: z 30,5, y -60 e imbardata 180 della fila sono scritti in `ROW`, in `stand` e in `placed`, e i pilastri (`:133`, `:144`) ripetono x e z di `FRONT`, `BACK`, `EYES`. Non sono copie libere (una che non torna fa cadere `placed`, `fronte`, `retro` o `occhi`), ma spostare la scena vuol dire cambiare tre o quattro righe. Rimedio possibile: due variabili `ROW_Y` e `ROW_Z` usate dalle tre.

### Verifiche fatte

- **I tre `KO` del segnaposto hanno le ragioni dichiarate.** Rifatti i soli controlli su una copia degli scatti: stesse cinque righe del rapporto (`fronte` ok con 6, `retro` 182, `luci-fronte` e `occhi` con `attesi=0 luci=0`, `luci-retro` 464/464). Per `retro`, `pixel-sbagliati.txt` elenca 147 pixel su C e 29 su B, tutti con un pareggio di profondità del colore dello scatto, e 6 isolati senza pareggio: 176 + 6 = 182. RP ne prevedeva 147; i 29 di B sono dello stesso genere.
- **Scatto mancante** (tolto `occhi-buio.png`): `FAIL ... mancano gli scatti`, uscita 1.
- **Scatti senza tute** (`vuota-*` al posto di `fila-*` e `buio-*`, senza `log-check.txt`): cadono tutti e cinque, più la ragione del log.
- **PNG vuoto o corrotto**: `misura-non-riuscita`, `KO`.
- **Riferimento vuoto** (copia usa e getta dello script con la fila spostata fuori vista): `fronte` dà `pixel=0 sbagliati=0` ed è `KO`. Questo rosso del minimo di pixel non era fra le prove del rapporto.
- **Scatti di un'altra corsa**: `fresh` toglie gli otto scatti e `log-check.txt` prima di correre (`:172`).
- Nessun Gradle, client o server; le cartelle di prova sono state tolte; nessun file cambiato oltre a questo rapporto.

### Assessment

**Task quality:** Approved

**Reasoning:** La sequenza fa ciò che la prima metà chiede, ogni controllo può fallire e dice dove guarda, e sul segnaposto dà l'esito annunciato per le ragioni annunciate. Restano due rifiniture che non bloccano.
