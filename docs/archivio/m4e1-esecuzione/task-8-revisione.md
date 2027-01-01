### Spec Compliance

- ✅ Conforme. Ogni file del brief e dell'incarico ha il suo hunk: checklist nuova, `m3b` (:50, :83, :95, passo 14), `m4p2` (:53-54), design M3 (:109, :206, :239, :328), design del pesante (:35, :525, §12.14, §13, :1001), design M4 (§9 domande 17-18, §23.11), `README.md` (:11 compreso), `docs/compat.md` (voce sullo smontaggio, voce sull'arrivo, voce unica "Il primo istante"). I tre ritocchi sotto `tools/` e in `m4b-riparare-verniciare.md` su `velo-livello` sono quelli chiesti dal secondo giro. Nessun nome, dato personale o terzo aggiunto nelle righe nuove.
- ⚠️ Non verificabile qui: i jar di produzione, che cosa vede un secondo giocatore (passo 15) e le altre mod (16), scritti dal codice e non visti da nessuno, come la pagina dichiara; le frasi "sulle quattro varianti" per le sequenze di prima e il server (al `diario.txt` delle 01:04 UTC su 1.21.1-fabric sono passate `m3b`, `m4b` 23/23, `m3c`; il resto e 1.20.1-fabric mancano); "34 controlli sulla prima, 28 sulle altre" è provato solo per 1.21.1-neoforge e 1.20.1-forge. I tre scatti di `m3b-screenshot/` restano a chi coordina.

### Strengths

- Le attese della checklist tornano con il codice: `client/SuitHands` (cinque tick, mano del gioco nel primo), `client/CellSwapKey` (il conto si ferma con una schermata aperta), `frame/FrameEntry.enter`/`exit`/`onDeath` (ordine annuncio, slot, telaio), `FrameInteractions.unmount` e `Handouts` (`NOT_THE_HAND`, 200 tick), `PortalArrival.settle` (0,4 per asse, 3 blocchi), `PilotPose.hiddenParts`, `StationPaintPanel.drawTierColour` (velo nelle due finestre), `DebugWear.wear` (cambio di corporatura al passo 4 e 13), `EntryHints`. Le stringhe inglesi citate ("Wearing the ...", "Placed a scrap exoframe", "Hold to swap the cell…", "No cell in your inventory holds more energy", "The exoframe sinks...") sono quelle di `en_us.json`.
- I conti tornano: 11 JUnit nuovi (5+2+3+1), 16 test in mondo (11+5), 30 controlli (14 per telaio e 2), 56 ingressi e 48 uscite, 45 442 / 23 893 / 18 075 pixel, 200-300 e 333-450 ms sui film del Task 4 (`step3-tutti-gli-ingressi.txt`), 16 uscite di prima su 24, cinque fotogrammi vuoti, `velo-livello` 320 e 320 nei tre log `m4b` presenti, 28 e 34 controlli del server.
- La checklist segue l'ordine: ogni passo parte dallo stato lasciato dal precedente (telecamera, tuta, modalità, mani). I comandi sono validi su 1.20.1 e 1.21.1; i fogli delle prove guardati (passi 5, 9, 10, 13-14) mostrano ciò che la pagina dice.
- Le frasi sul comportamento di prima sono datate ("con i jar di prima della parte 4e-1", "gli oggi sono quelli di prima"), e tappeto, neve e angolo sono detti allo stesso modo in `compat.md`, design del pesante e `m4p2`.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/client/README.md:492` (e la frase su `m4b` nello stesso paragrafo) e `tools/client/m4b_shots.sh:268-269` dicono ancora "da quattro a cinque minuti" (232-281 s), mentre `README.md:43` dice da quattro a sei: già noto e accettato. Rimedio: "da quattro a sei minuti", con 266-325 s misurati con la parte 4e-1 (ventitré controlli), aggiornando il numero di varianti misurate a corse finite.
2. `docs/test-in-gioco/m4e-animazioni.md`, passo 15, "Lui entra di corsa": "Rifatelo tre o quattro volte" non dice come si torna al punto di partenza. Dopo l'ingresso lui è nella tuta: deve tenere V senza muovere il mouse (se no il telaio si gira, `FrameEntry.exit` usa lo yaw del giocatore, e "verso la tua destra" non torna più) e poi va ridato `/tp <secondo> 0.5 -60 30.5 0 0`. Aggiungere questa riga.
3. Stesso file, passo 2: "La prima volta, dopo ogni ingresso nel mondo, compare in chat" si legge male, perché "ingresso" in tutta la pagina è l'ingresso nel telaio. La riga esce una volta per sessione (`frame/EntryHints`). Proposta: "Al primo ingresso in un telaio da quando sei entrato nel mondo compare in chat...".

### Assessment

**Task quality:** Approved

**Reasoning:** Le frasi controllate sul codice e sui log tornano, la checklist si può eseguire nell'ordine scritto e i documenti concordano; restano tre ritocchi di testo, nessuno che porti chi prova a un esito sbagliato.

Controlli fuori dal diff, con il rischio che coprivano: codice citato sopra (frasi false sul gioco); `corse/diario.txt`, log `m4b` e `m4e`, `server/*/esito.txt`, prove dei Task 1, 4, 8 e dell'ondata (numeri non provati); `tools/client/m3b_shots.sh` e lo scatto `10-uscita-tasto-tenuto.png` ("in questi l'HUD c'è": vero); piano 4e-2 (§23.11 "non parla di due cose": vero); ricerca nelle checklist e in `docs/arte/README.md` di frasi ancora sul comportamento di prima (nessuna trovata). Il diff è stato letto in due parti; nessun Gradle, client o server avviato.
