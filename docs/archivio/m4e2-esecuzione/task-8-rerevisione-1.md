### Esito dei rilievi

- **1. Come si riconoscono i jar in m3b** — RISOLTO. `docs/test-in-gioco/m3b-entrare-e-uscire.md:50`: ora il comando è "scritto con la tuta addosso" e la risposta attesa è "Suit opening back to normal", la stringa di `en_us.json:35`. Con la tuta addosso `suitToOpen` trova il giocatore (`ExoframeCommand.java:431`), quindi i jar nuovi non possono rispondere in rosso.
- **2. Passo 3, "Guardandoti intorno"** — RISOLTO. `docs/test-in-gioco/m4e-animazioni.md:117`: `/tp @s 0.5 -60 0.5 180 0` viene prima di V. Il telaio resta in 0.5/0.5 voltato a nord; da dietro, un F5 porta di fronte; da `0.5 -60 -1.5 0 10` il telaio è davanti e la telecamera frontale lo vede di spalle. "F5 due volte (da dietro)" resta giusto, e il passo 4 parte come prima.
- **3. Quando finisce la prova** — RISOLTO. `docs/test-in-gioco/m4e-animazioni.md:35` e `README.md:37`: aggiunti morte, cambio di dimensione e uscita dal mondo. "(o `play`)" corrisponde a `DebugOpening.java:86-90`.

### Guasti nuovi nel diff della correzione

- **Minor** — `docs/test-in-gioco/m4e-animazioni.md:155`, passo 10, la parentesi aggiunta ("rimettilo: scegli la sua casella, clic destro sul telaio"). Se il clic di troppo ai pitch 0 porta via il secondo braccio, rimetterlo con la mira lasciata dal `/tp` lo monta dall'altra parte: al centro `right` vale 0, che conta come lato sinistro del telaio (`ClickZones.onRightSide`, e `clickedSideFirst` con tutti e due i posti liberi), cioè a destra per chi guarda. Il braccio che doveva restare stava a sinistra per chi guarda. Il controllo dopo, "si scosta solo la piastra del braccio rimasto, a sinistra per chi guarda", vedrebbe la piastra a destra, e chi prova lo segnerebbe come difetto. Succede solo sul ramo di recupero. Rimedio, mezza riga: "se è il secondo braccio, rimettilo mirando appena a sinistra del petto". Per elmo, cella e torso la parentesi è giusta: il pezzo e la cella si montano anche con Maiusc premuto, e in creativa l'oggetto resta nella casella senza toccare la casella 1.

Nient'altro. Controllati posto, sguardo e telecamera dei comandi e delle frasi aggiunte:
- passo 4 di corsa: `20.5 -60 0.5 180 0`, poi un F5 da dietro porta di fronte, come vuole il passo 5;
- passo 6: da `40.5 -60 0.5 180 35` in prima persona la barca a tre blocchi a nord è nel campo visivo, e il V del passo 7 lascia il telaio dritto;
- passo 12: il `/tp` viene dopo `/clear @s` e prima di V;
- passo 15: ogni V di lui parte da `0.5 40.5` o `0.5 60.5` voltato a nord; i rientri da 3.5 e da 10.5 guardano a ovest verso il telaio; nello scambio dei ruoli il telaio in cui è morto è in 0.5/40.5, chi ospita in creativa con i trucchi lo può usare, e chi guarda da 34.5 lo ha di fronte;
- passo 16: da dietro, due F5 portano in prima persona; "comincialo dalla torcia" salta il V, che senza tuta non servirebbe;
- passi 5 e 9, e la premessa prima dei passi: coerenti. "Solo quattro `/tp`" vale per i passi 1-14, ed è giusto (3, 4, 6, 12).

### Osservazioni fuori ambito

Nessuna.

### Prove di chi ha corretto

Il rapporto nomina i controlli (`giro.py`, `comandi.py`, `scritte.py`, `nomi.sh`, `OK sources`, `git diff --check`) e dice che non c'è stata nessuna corsa del client. Le uscite di `giro.py` sono in `task-8-prove/giro-1/` (24 segni prima, 0 dopo, riletta la coda dei due file); degli altri controlli non ho visto l'uscita. Non ho rifatto nessuna prova: revisione di sola lettura, con diff, sorgenti e grep.

### Verdetto

**Giro di correzioni:** tutti e tre i rilievi risolti, nessun guasto Critical o Important nuovo. Resta, non bloccante, il Minor del passo 10.
