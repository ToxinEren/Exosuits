### Spec Compliance

- ❌ Due passi o note non funzionano come sono scritti (dettagli sotto, Important). Per il resto il pacchetto fa ciò che chiedono il brief e l'incarico: i 13 file del diff sono solo documenti; la checklist ha tutte le voci del Task 8 (ingresso piano e di corsa, due telai, senza elmo e nudo, testa girata, scudo, inventario, Esc, morte, uscita e rientro, `play`, due giocatori, i due `playsound`, domande 3 e 4); i tre resti dei testi (`docs/compat.md` su chi apre la tuta e sul nuoto, `README.md`, righe della checklist) e le correzioni di design M4 §23.3, §23.5, §23.7, §23.8 con la nuova §23.13 ci sono.
- File fuori dall'elenco del brief (`m3b`, `m4a`, `m4b`, `m4d`, `m4p3`, design del pesante, README delle anteprime): le modifiche servivano, perché ciascuna riga diceva che l'apertura non c'era o, in `m3b`, avrebbe fatto segnare come difetto un braccio che si scosta.
- ⚠️ Il limite dei 16 blocchi (`docs/compat.md:48` e `:563-566`, design M4 §23.3, §23.12, §23.13) non è nel codice di questo clone (`SuitMotion.accept` sposta il giocatore locale sempre): da confrontare con l'ondata, insieme al nome del test nuovo e ai 48 controlli di `m4e_shots.sh`.
- ⚠️ Le misure di §23.13 e di "Già verificato": controllate a campione contro i rapporti dei task 5, 6 e 9 (195 ingressi, 2 958 fotogrammi, 1 224 ingressi, 150-188 pixel, 490/470 ms), non una per una. I `@@` non sono rilievi.
- ⚠️ Delle righe di proposta §9 che stanno nel design M4 (r.465, 565-599) non ho riletto ogni riga: il diff tocca §6 e §11, e una ricerca di "4e-2", "nuotando" e "non si sposta" non trova più frasi false.

### Strengths

- Le promesse principali della checklist hanno la loro riga nel codice (controllate):
  - il colpo cade una volta, non in pausa, mai a chi compare vestito o muore prima: `client/SuitClosing.java` (`closes` e `tick`), volume 0,6 e tono 1,2 come nel `playsound` del passo 1;
  - l'elmo per ultimo, il telaio di oggi nudo che non si muove e non suona, il pesante nudo che sì: `core/frame/SuitOpening.closesAt` e i due `Movement`;
  - chi muore con la tuta aperta lascia un telaio chiuso: `client/ExoframeEntityRenderer.java:75` (solo `DebugOpening.pose`, altrimenti `REST`);
  - `play` rifà l'ingresso senza pistone e senza lasciare una prova: `frame/DebugOpening.accept` e `SuitMotion.replay`;
  - a nuoto la tuta è in piedi: `frame/SuitMotion.accept` (`Pose.SWIMMING` e `SwimPose`);
  - l'elmo smontato non finisce nella mano che deve restare vuota al passo 10: `frame/Handouts` (la mano per ultima).
- I conti dei test citati tornano contro i sorgenti: `SuitOpeningTest` 6, `OpeningBonesTest` 3, `DebugOpeningPacketTest` 2, `DebugOpeningGameTests` 5, `SuitMotionGameTests` 12 (11 della 4e-1 più `cullingBoxIsWiderWhileTheSuitOpens`).
- Il passo 15 ora mette chi guarda davanti al telaio, con coordinate coerenti (telaio rivolto a nord, chi corre da est, fuori schermo).
- La catena delle telecamere F5 nei passi 2-5 torna passo per passo.
- I limiti nuovi di `docs/compat.md` (elmo nella spalla, planata, affondo del tridente) sono dichiarati con il loro grado di prova.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. `docs/test-in-gioco/m3b-entrare-e-uscire.md:50`, come si riconoscono i jar della 4e-2: "quelli con cui `/exoframe debug opening off` non risponde una riga rossa". Senza una tuta addosso e senza un telaio entro 8 blocchi anche i jar nuovi rispondono in rosso: `command/ExoframeCommand.opening` chiama `sendFailure("...opening.no_frame")` anche per `off`. Chi lo prova così crede di avere i jar di prima e segna come difetto il movimento dell'ingresso. Correzione: dire "con la tuta addosso", come fa `m4e-animazioni.md`, oppure "risponde 'Suit opening back to normal' o 'You are not wearing an exoframe...'".

2. `docs/test-in-gioco/m4e-animazioni.md`, passo 3, voce nuova "Guardandoti intorno": comincia con "Tieni premuto V" e poi `/tp @s 0.5 -60 -1.5 0 10`, cioè presume che il telaio resti in `0.5 -60 0.5` rivolto a nord. La voce prima ("Di corsa") permette di tenere ancora W: "la tuta si mette in cammino dalla parte opposta... è giusto". Quella direzione va proprio verso `z -1.5`; anche il mouse mosso dopo l'ingresso cambia l'imbardata che il telaio prende all'uscita. Il telaio può restare altrove o girato, e il clic va a vuoto o non si vede "di spalle". La corsa nel cloud non lo mostra, perché lì W si lascia subito. Correzione: prima di V, `/tp @s 0.5 -60 0.5 180 0`.

#### Minor (Nice to Have)

1. `docs/test-in-gioco/m4e-animazioni.md`, "Cosa non c'è ancora", voce "I comandi di prova", e la frase analoga in `README.md` (comandi degli operatori): "vale anche per quella che ti metti dopo, finché non scrivi `off`". La prova è legata all'oggetto entità del client (`DebugOpening.TRIALS`, chiavi deboli per identità): finisce anche morendo, cambiando dimensione o rientrando nel mondo. I passi non ne dipendono; basta aggiungere "finché resti in vita nello stesso mondo".

### Assessment

**Task quality:** Needs fixes

**Reasoning:** I documenti sono coerenti con il codice nei punti controllati e coprono ciò che il brief chiede; restano due istruzioni che possono portare chi prova a un esito sbagliato, tutte e due da una riga. Nessun comando pesante è stato lanciato; il diff è stato letto per intero, a pezzi e con un confronto parola per parola per le righe lunghe di `README.md`, `compat.md` e design.
