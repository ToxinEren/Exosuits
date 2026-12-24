# Ultima revisione della 4p-2: l'elenco unico delle correzioni ai documenti

## 1. design-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:224`

- **Perché**: la risposta è del 18/12
- **Oggi**: - **Occhi bianco-azzurri accesi**, come nel pacchetto. Intanto; domanda 2.
- **Testo**: - **Occhi rossi accesi** (risposta del 18/12 alla domanda 2, §3.12); nel pacchetto sono bianco-azzurri.

## 2. design-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:239`

- **Perché**: la regola del 19/11 vuole un sì esplicito, non basta mostrare
- **Oggi**: **Risposta del proprietario (18 dicembre 2026): rossi ("falli rossi").** La 4p-3 li mostra in un'anteprima prima che la grafica entri.
- **Testo**: **Risposta del proprietario (18 dicembre 2026): rossi ("falli rossi").** La 4p-3 li mostra in un'anteprima, e la grafica entra solo dopo un suo sì su quella.

## 3. design-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:496`

- **Perché**: §6.3 dice ancora di aspettare un sì che c'è, e contraddice §13 su che cosa serve per gli occhi rossi
- **Oggi**: - **Aspetta il sì del proprietario** alle anteprime dell'11/12, e con lui le risposte alle domande 1-3, che decidono le opzioni del generatore. Se una risposta chiede una cella più grande o occhi diversi, prima le anteprime nuove e un sì su quelle.
- **Testo**: - **Il sì del proprietario alle anteprime dell'11/12 c'è dal 18/12** (§3.12), con le risposte alle domande 1-3, che decidono le opzioni del generatore: la cella resta grande com'è, gli occhi diventano rossi, i colori sono quelli del pezzo. Il pezzo può cominciare. Gli occhi rossi in quelle anteprime non c'erano: si mostrano al proprietario in un'anteprima nuova, e la grafica entra nel gioco solo dopo un suo sì su quella (§1.4).

## 4. design-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:506`

- **Perché**: come sopra; il ripiego resta, per il sì che manca davvero
- **Oggi**: La 4p-3 viene appena arriva il sì e il pezzo in corso è su `main`. Se a fine 4p-2 il sì non c'è, si passa alla 4b-2 e la 4p-3 si fa quando arriva: nessun pezzo aspetta una risposta. Poi la 4e.
- **Testo**: La 4p-3 viene subito dopo, appena la 4p-2 è su `main`: il sì alle anteprime c'è dal 18/12. Poi la 4b-2 e la 4e. Se a fine 4p-3 manca il sì agli occhi rossi (§6.3) non ci si ferma: si passa alla 4b-2, e la grafica entra quando arriva.

## 5. design-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:508`

- **Perché**: come sopra
- **Oggi**: - **Aspetta il sì del proprietario**: tutta la 4p-3, e le opzioni del generatore che vengono dalle domande 1-3. La 4p-1 e la 4p-2 non aspettano nulla: usano il segnaposto e i valori "intanto". Le risposte
- **Testo**: - **Nessun pezzo aspetta una risposta per cominciare**: la 4p-3 ha il sì alle anteprime dal 18/12, e prima che la sua grafica entri nel gioco le serve il sì all'anteprima con gli occhi rossi (§6.3). Le risposte

## 6. design-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:730`

- **Perché**: come sopra
- **Oggi**: Il sì alle anteprime, con gli occhi rossi: la 4p-3 li mostra in un'anteprima prima che la grafica entri.
- **Testo**: Il sì alle anteprime, con gli occhi rossi: la 4p-3 li mostra in un'anteprima, e la grafica entra solo dopo un suo sì su quella.

## 7. design-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:992`

- **Perché**: come sopra
- **Oggi**: - **la 4p-3, l'arte del pesante**, che non aspetta più nulla: il sì alle anteprime c'è dal 18/12 (§3.12; gli occhi rossi si mostrano in un'anteprima prima che la grafica entri) e il pacchetto è tornato (§4.6).
- **Testo**: - **la 4p-3, l'arte del pesante**, che può cominciare: il sì alle anteprime c'è dal 18/12 (§3.12) e il pacchetto è tornato (§4.6); la grafica entra nel gioco solo dopo un sì del proprietario all'anteprima con gli occhi rossi (§6.3).

## 8. design-2: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:946`

- **Perché**: l'ingresso guarda la cella, mai i pezzi: non serve l'ultimo
- **Oggi**: in piedi, chi mette la cella o l'ultimo pezzo a un telaio carico ci entra.
- **Testo**: in piedi, chi mette la cella carica, o un pezzo qualunque quando la cella carica c'è già, ci entra.

## 9. design-2: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:1002`

- **Perché**: i test non sono due
- **Oggi**: un'attesa dopo il clic farebbe fallire i due test in mondo che montano e smontano un pezzo nello stesso tick (`unlockedFrameIsOpenToAll` e `unmountedPieceKeepsDurabilityAndColours`), da spostare di qualche tick;
- **Testo**: un'attesa dopo il clic farebbe fallire almeno questi test in mondo, che nello stesso tick mettono qualcosa e poi cliccano a mano vuota: `unlockedFrameIsOpenToAll`, `unmountedPieceKeepsDurabilityAndColours`, `mountAndUnmountPlayTrapdoorSounds` e, per il caricatore, `twoPlayersOneCell`, da spostare di qualche tick, e `survivalFromCraftingToRecharging`, che fa tutta la partita in un tick solo;

## 10. design-4: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:136`

- **Perché**: §2.6 conta solo le due chieste dal proprietario: manca il rimando all'elenco intero
- **Oggi**: la differenza è attesa, e non si rifanno.
- **Testo**: la differenza è attesa, e non si rifanno. Le altre differenze, nate con le correzioni al codice e con la visuale del pesante, sono in §12.13.

## 11. design-4: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:918`

- **Perché**: all'elenco ne mancavano due
- **Oggi**: - **Il telaio di oggi** è quello di prima, salvo la ricetta della stazione, le luci che si spengono, il rientro a cella vuota, lo smontaggio da dentro il riquadro e l'arrivo da un'altra dimensione a ridosso di un ostacolo (§12.14).
- **Testo**: - **Il telaio di oggi** è quello di prima, salvo la ricetta della stazione, le luci che si spengono e, da §12.14, il rientro a cella vuota, lo smontaggio da dentro il riquadro, l'arrivo da un'altra dimensione a ridosso di un ostacolo e il telaio riletto dal disco, che ha subito il suo aspetto. Uscendo, poi, la visuale si riallarga al più due tick prima (§12.7).

## 12. compat-1: `docs/compat.md:472`

- **Perché**: metà del limite non esiste: il conto usava `PortalShape.getRelativePosition`, che conserva lo scarto dal piano, ma per chi è vivo il gioco lo azzera; e nel client vero, con il pesante entrato a 0,75 dal piano, si arriva sul piano (`task-10a-prove`, z 24,75 → 200,5)
- **Oggi**: Può succedere:
  - **con un teletrasporto in un'altra dimensione**, con le due corporature, se si arriva con il centro del corpo a meno di 0,4 da un muro: per esempio con `/tp` verso un giocatore che ci sta appoggiato, a 0,3;
  - **nei portali del Nether, con il pesante**, se si arriva a più di 0,1 dal piano di mezzo del portale verso l'ostacolo. Si sale di due blocchi se l'interno del portale è alto almeno 4, di tre se è alto almeno 5. Il telaio di oggi, nei portali, di solito lo sposta di lato il gioco.

- **Testo**: Può succedere a chi arriva con il centro del corpo a meno di 0,4 da un ostacolo, con le due corporature:
  - **con un teletrasporto in un'altra dimensione**: per esempio con `/tp` verso un giocatore appoggiato a un muro, a 0,3. Solo su 1.21.1 anche con una perla dell'Ender che cade in una dimensione diversa da quella di chi l'ha lanciata, per esempio perché ha attraversato un portale (`ThrownEnderpearl.onHit` [javap]);
  - **tornando dall'End, solo su 1.21.1 e dopo la prima volta**, se accanto al letto il gioco sceglie un posto con una scala a pioli o una botola aperta: lo cerca per un corpo largo 0,6. La prima volta, e sempre su 1.20.1, il ritorno è una rinascita, e la regola non guarda.

  Con i portali del Nether no: il gioco rimette il giocatore sul piano di mezzo del portale d'arrivo (`LivingEntity.getRelativePortalPosition`, sulle quattro varianti [javap]), e da lì il riquadro non arriva ai blocchi accanto. Fa eccezione una barca rimasta nel portale d'arrivo, per esempio mandata avanti prima di passare: per il gioco è un ostacolo, e ci si ritrova sopra, un blocco più su.


## 13. compat-1: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:23`

- **Perché**: come sopra: non succede
- **Oggi**:  (Se accanto al portale un tappeto, una lastra o un gradino gli toglie il posto, arriva un blocco più su.)
- **Testo**:

## 14. compat-1: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:262`

- **Perché**: come sopra: si arriva in mezzo, non sul bordo; il `/tp` del passo resta
- **Oggi**:  (Qui non si entra con W: dal bordo del portale nuovo il gioco può spingerti subito fuori, e ti troveresti in piedi lì davanti.)
- **Testo**:

## 15. compat-1: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:35`

- **Perché**: come sopra
- **Oggi**: - **Arrivare in un'altra dimensione accanto a un ostacolo.** Chi ha un telaio addosso e arriva a ridosso di qualcosa alto 2 o 3 blocchi, per esempio un muretto, può ritrovarcisi sopra. Non perde vita, e può scendere (`docs/compat.md`, "Limiti noti e rinvii"). Nei passi dal 24 al 26 accanto ai portali non c'è nulla.
- **Testo**: - **Teletrasportarsi in un'altra dimensione accanto a un ostacolo.** Chi ha un telaio addosso e arriva con `/tp` a ridosso di qualcosa alto 2 o 3 blocchi, per esempio un muretto, può ritrovarcisi sopra. Non perde vita, e può scendere (`docs/compat.md`, "Limiti noti e rinvii"). Con i portali del Nether non succede: si arriva sempre in mezzo al portale.

## 16. compat-1: `README.md:11`

- **Perché**: come sopra
- **Oggi**: chi arriva da un'altra dimensione a ridosso di un ostacolo alto 2 o 3 blocchi può ritrovarcisi sopra
- **Testo**: chi si teletrasporta in un'altra dimensione a ridosso di un ostacolo alto 2 o 3 blocchi può ritrovarcisi sopra

## 17. compat-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:931`

- **Perché**: come sopra
- **Oggi**: Chi è affondato di più di un blocco trova il pavimento solo alla seconda: la terza serve quando accanto al portale un tappeto, una lastra o un gradino tocca il suo riquadro.
- **Testo**: Chi è affondato di più di un blocco trova il pavimento solo alla seconda. Nei portali del Nether la terza serve solo se in quello d'arrivo è rimasta una barca, che per il gioco è un ostacolo: senza la terza, chi è affondato di più di un blocco lì resterebbe nel pavimento. I blocchi accanto al portale non contano: il gioco rimette il giocatore sul piano di mezzo (`LivingEntity.getRelativePortalPosition`, sulle quattro varianti [javap]), e da lì il riquadro a carponi non ci arriva.

## 18. compat-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:935`

- **Perché**: come sopra
- **Oggi**: tocchi qualcosa: chi arriva con i piedi già sul pavimento ma a ridosso di un ostacolo alto 2 o 3 blocchi, o contro il muro di una stanza alta 2 con il soffitto spesso un blocco, finisce lì sopra. Vale per le due corporature.
- **Testo**: tocchi qualcosa: chi arriva in un'altra dimensione con i piedi già sul pavimento ma a ridosso di un ostacolo alto 2 o 3 blocchi, o contro il muro di una stanza alta 2 con il soffitto spesso un blocco, finisce lì sopra. Vale per le due corporature. Capita con un teletrasporto e, solo su 1.21.1, tornando dall'End dopo la prima volta, con una scala a pioli o una botola aperta accanto al letto: lì il gioco sposta lo stesso giocatore, mentre la prima volta, e sempre su 1.20.1, lo fa rinascere, e la regola non guarda. Non capita con i blocchi accanto a un portale del Nether, da cui si arriva sul piano di mezzo.

## 19. compat-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:974`

- **Perché**: come sopra
- **Oggi**: restava nel pavimento se accanto al portale c'era un tappeto, una lastra o un gradino: ora si provano tre altezze, non due;
- **Testo**: restava nel pavimento se accanto al portale c'era un tappeto, una lastra o un gradino: ora si provano tre altezze, non due. L'ultima revisione ha poi trovato sbagliato quel conto: con i portali del Nether non poteva succedere, perché si arriva sul piano di mezzo (§12.14). La terza altezza resta: lì serve solo con una barca rimasta nel portale d'arrivo;

## 20. compat-1: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:981`

- **Perché**: come sopra
- **Oggi**:   - chi arriva da un'altra dimensione con i piedi già a terra, ma a ridosso di un ostacolo alto 2 o 3 blocchi, ci finisce sopra:
- **Testo**:   - chi si teletrasporta in un'altra dimensione con i piedi già a terra, ma a ridosso di un ostacolo alto 2 o 3 blocchi, ci finisce sopra:

## 21. compat-1, design-5, ultimi lettori: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:995`

- **Perché**: il rimedio di prima era per un caso che non esiste, e la prima riscrittura di questa voce ne rompeva due che oggi vanno bene: l'ha trovato l'ultimo lettore, eseguendo le classi del gioco
- **Oggi**: le altezze aggiunte dalla seconda rilettura solo a chi ha dentro un blocco la striscia centrale del corpo, larga 0,2: `boolean inside = !level.noCollision(player, crawling.makeBoundingBox(feet).inflate(-0.3, 0.0, -0.3));`, con il ciclo fino a `inside ? above + 2.0 : Math.ceil(feet.y) + 1.0`. Nei conti, chi si teletrasporta a 0,3 da un muro non si sposta più, a chi è affondato non cambia quasi nulla, e le misure del test di oggi danno gli stessi risultati. Restano fuori due cose, e va bene così: il blocco in più accanto a un ostacolo alto 1; e, nei portali, il pesante che arriva a più di circa 0,4 dal piano di mezzo, perché lì la striscia tocca l'ostacolo e si sale ancora, ma il corpo è quasi tutto dentro. Peggiore la variante più semplice, non spostare chi ha libera la striscia: con il terreno accanto al portale più basso di 1 o 2 blocchi non solleva più chi oggi viene sollevato. Due casi nuovi per `arrivalInsideTheFloorIsLiftedOntoIt`, tutti e due senza spostamento: i piedi sul pavimento a 0,3 da una colonna alta 2, e contro il muro di una stanza alta 2 con il soffitto spesso un blocco;
- **Testo**: al posto delle tre altezze, cercare il posto libero più vicino per il riquadro a carponi, fino a 0,4 di lato e a 3 blocchi più su, con il metodo che il gioco usa per chi esce da un portale ed è alto al più 4 (`CollisionGetter.findFreePosition`, uguale nei quattro jar [javap]). Con `box` il riquadro a carponi dove sta il giocatore, `w` e `h` la sua larghezza e la sua altezza: se `level.noCollision(player, box.deflate(1.0E-7))` non si fa nulla; se no `level.findFreePosition(player, Shapes.create(AABB.ofSize(box.getCenter(), w, 0.0, w).expandTowards(0.0, 3.0, 0.0).inflate(1.0E-6)), box.getCenter(), w, h, w)`. Il punto che torna è il centro del riquadro, i piedi stanno `h / 2` più sotto: lì `teleportTo`, `resetPosition()` e la posa a carponi, come oggi, anche quando è il posto dov'era già (la ricerca guarda solo i blocchi, e una barca nel portale non la vede). Nei conti, con le classi del gioco di 1.21.1, chi arriva affondato da un portale del Nether va nello stesso punto di oggi, in tutti i 276.480 arrivi provati e in altri 26.654 con i portali a coordinate qualunque; chi si teletrasporta a 0,3 da un muro va 0,1 più in là, invece di salirci. Non è provato nel gioco. Scartata la via più corta, guardare solo la striscia centrale del corpo, larga 0,2: per chi è affondato dà gli stessi risultati, ma chi tocca un muro di fianco ci resta a cavallo e, siccome a carponi non entra, il gioco gli lascia la posa che aveva (`Player.updatePlayerPose`). Con il telaio di oggi, contro il muro di una stanza alta 2, gli occhi restano nel soffitto e si perde mezzo cuore ogni mezzo secondo finché non ci si scosta; oggi ci si ritrova sul tetto, illesi. In `arrivalInsideTheFloorIsLiftedOntoIt` cambiano le due misure con il tappeto (sul pavimento e 0,1 di lato, non un blocco più su), e si aggiungono due casi, con le due corporature: i piedi sul pavimento a 0,3 da una colonna alta 2, e contro il muro di una stanza alta 2 con il soffitto spesso un blocco. In tutti e due si resta sul pavimento, 0,1 più in là, con gli occhi fuori dai blocchi. Con l'occasione si correggono due Javadoc: quello di `settle`, che dà la terza altezza per necessaria accanto a un portale con un tappeto, una lastra o un gradino (§12.14), e quello di `SuitTick`, che mette ogni ritorno dall'End fra gli oggetti nuovi (su 1.21.1 solo il primo);

## 22. task-9, domanda 2: `README.md:39`

- **Perché**: chi gestisce un server le vede a ogni avvio e apre questo file, che non ne parla
- **Oggi**: Configurazione: `config/redstone_exoframes.json` nella cartella del gioco o del server
- **Testo**: Sulle due varianti Fabric il gioco scrive a ogni avvio, sul server e sul client, due righe `ERROR` che nominano la mod: `No data fixer registered for exoframe` e `No data fixer registered for heavy_exoframe`. Sono innocue (`docs/compat.md`).

Configurazione: `config/redstone_exoframes.json` nella cartella del gioco o del server

## 23. strumenti-1/2/3: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:1007`

- **Perché**: i rimedi devono stare nel repository: le carte del registro non sono in git
- **Oggi**:   - **ciò che le sequenze non vedono**, per chi le riapre o scrive una checklist.
- **Testo**:   - **tre difetti degli script di prova**, trovati dall'ultima revisione, tutti di prima della 4p-2: non cambiano ciò che le corse hanno provato, e si correggono con la 4p-3, che riapre comunque le sequenze. In `client_shot.sh`, dopo l'ultimo comando nessuno guarda più il server: se muore durante i tre scatti finali, o sbaglia a salvare il mondo, l'esecuzione può finire con 0 (il rimedio: `save-all flush` e un secondo d'attesa prima di leggere i log, e il server vivo fra le condizioni di ogni scatto). E se la build fallisce, nella cartella finisce il `server.log` dell'esecuzione di prima (il rimedio: togliere i due `latest.log` all'avvio, insieme al mondo). Con `EXO_SHOT_STEPS_ONLY` rimasta nell'ambiente, poi, `m3a`, `m3b`, `m3c_rules` e `m3c2` dicono OK senza avviare nulla (il rimedio: toglierla con le altre variabili, lì e in `m3c`). Il salvataggio con la tuta addosso a un giocatore oggi non lo guarda nessuna corsa: con `save-all flush` si vede anche quello;
  - **ciò che le sequenze non vedono**, per chi le riapre o scrive una checklist.

## 24. altri-2: `docs/superpowers/specs/2026-11-12-redstone-exoframes-design.md:138`

- **Perché**: la risposta del proprietario del 24/12, già in §10 e alla riga sopra
- **Oggi**: Il repo resta **privato**.
- **Testo**: Il repo è **pubblico** (§10; il 13 novembre qui c'era scritto privato).

## 25. altri-7: `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md:36`

- **Perché**: manca la colonna del Task 8e
- **Oggi**: | Task 8c | Task 8d | Task 9 | Task 10a | Task 10b |
- **Testo**: | Task 8c | Task 8d | Task 8e | Task 9 | Task 10a | Task 10b |

## 26. altri-7: `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md:37`

- **Perché**: come sopra
- **Oggi**:   |---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
  | JUnit | 481
- **Testo**:   |---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
  | JUnit | 481

## 27. altri-7: `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md:38`

- **Perché**: come sopra
- **Oggi**: | 501 | 502 | 502 | 502 | 502 | 502 |

- **Testo**: | 501 | 502 | 502 | 502 | 502 | 502 | 502 |


## 28. altri-7: `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md:39`

- **Perché**: come sopra
- **Oggi**: | 312 | 315 | 315 | 315 | 315 | 315 |
- **Testo**: | 312 | 315 | 315 | 316 | 316 | 316 | 316 |

## 29. altri-11: `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md:151`

- **Perché**: il pacchetto è tornato
- **Oggi**: il pacchetto del pesante non c'è (cercato sul disco, nel blocco appunti e nella cartella dei caricamenti).
- **Testo**: il pacchetto del pesante non c'è (cercato sul disco, nel blocco appunti e nella cartella dei caricamenti; è tornato il 24/12, P§4.6).

## 30. altri-11: `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md:292`

- **Perché**: era sbagliato già allora
- **Oggi**: L'uscita con V non guarda l'energia (`frame/FrameEntry.exit`), quindi nessuno resta bloccato dentro.
- **Testo**: L'uscita con V non guarda l'energia (`frame/FrameEntry.exit`), quindi nessuno resta bloccato dentro. **Smentito il 24/12**: in un pozzo largo uno chi esce resta con gli occhi nel riquadro del telaio, e a cella vuota non ci rientrava più; corretto, P§12.14.

## 31. altri-11: `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md:415`

- **Perché**: come sopra
- **Oggi**: danno il pacchetto del pesante nel blocco appunti: non c'è.
- **Testo**: danno il pacchetto del pesante nel blocco appunti: non c'era; è tornato il 24/12 (P§4.6).

## 32. minore 29: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:24`

- **Perché**: le altre voci senza un passo lo dicono
- **Oggi**: Prima, finché non ti avvicinavi, si vedeva senza pezzi e con le luci accese.
- **Testo**: Prima, finché non ti avvicinavi, si vedeva senza pezzi e con le luci accese. (Qui non c'è un passo: lo prova un test in mondo, `reloadedFrameShowsItsRecordBeforeAnyTick`.)

## 33. minore 31: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:58`

- **Perché**: dice con esattezza che cosa si è provato
- **Oggi**: (dati dalla console del server, non scritti in chat; ai passi 4, 5 e 9 gli oggetti con `/item` invece di `/give`)
- **Testo**: (dati dalla console del server, non scritti in chat; gli oggetti dei passi 4, 5 e 9 e la cella carica dei passi 10 e 21 con `/item`, invece che con `/give` o dalla scheda creativa; mai mandati `/difficulty peaceful`, che il server aveva già, `/gamerule naturalRegeneration true` e il conto della redstone del passo 5)

## 34. minore 28: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:201`

- **Perché**: "Annota i tuoi numeri" non diceva quali
- **Oggi**: poi tieni premuti insieme Ctrl, W e Spazio per **dieci secondi**. Il pesante
- **Testo**: poi tieni premuti insieme Ctrl, W e Spazio per **dieci secondi**. Fermati e leggi la X nella riga `XYZ:` di F3 (circa 369 nel telaio di oggi, circa 365 nel pesante) e la percentuale nell'HUD. Il pesante

## 35. minore 30: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:251`

- **Perché**: lo dicono già `m4d-grafica.md` e `docs/compat.md`
- **Oggi**: con il telaio nudo, solo su 1.20.1-forge, dando un colpo e con una mappa in due mani).
- **Testo**: con il telaio nudo, solo su 1.20.1-forge, dando un colpo e con una mappa in due mani). Con una finestra più larga di 16:9 nessuno l'ha guardata: se lì la vedi, annota se è accesa.

## 36. ultimi lettori: `docs/test-in-gioco/m3b-entrare-e-uscire.md:83`

- **Perché**: negli scatti del 24/12 il giocatore senza tuta si vede, per al più un tick
- **Oggi**: quindi conta solo quello a 0,5 s); che non succeda mai lo dice il passo 14 |
- **Testo**: quindi conta solo quello a 0,5 s); quando può succedere, e per quanto, lo dice il passo 14 |

## 37. ultimi lettori: `docs/test-in-gioco/m3b-entrare-e-uscire.md:93`

- **Perché**: come sopra
- **Oggi**: Non è il giocatore alla misura normale. Lo si vede in `m3b-screenshot/1.21.1-neoforge-entrato-subito.png`.
- **Testo**: Non è il giocatore alla misura normale. Lo si vede in `m3b-screenshot/1.21.1-neoforge-entrato-subito.png`. Ancora prima, per al più un tick del server, al posto del telaio si può vedere proprio il giocatore, senza tuta: negli scatti del 24 dicembre 2026 succede su 1.21.1-neoforge e su 1.20.1-fabric.

## 38. ultimi lettori: `docs/test-in-gioco/m3b-entrare-e-uscire.md:126`

- **Perché**: diceva "mai", e chi segue il passo avrebbe segnato un difetto
- **Oggi**: per un istante la tuta può vedersi di lato mentre il corpo finisce di girarsi, mai il giocatore alla misura normale, e nessun salto indietro alla posizione di prima.
- **Testo**: per un istante la tuta può vedersi di lato mentre il corpo finisce di girarsi. Appena cliccato, per non più di un ventesimo di secondo, al posto del telaio puoi vedere il tuo personaggio alla misura normale, senza tuta: il server manda gli slot dell'armatura al tick dopo, e non è un errore. Passato quell'attimo mai più, e nessun salto indietro alla posizione di prima.

## 39. ultimi lettori: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:999`

- **Perché**: un fatto visto che non stava scritto da nessuna parte
- **Oggi**:     - il lampo allo scambio dei torsi (§11): nessuna parte l'ha in carico, e un rimedio sta solo nel client;
- **Testo**:     - il lampo allo scambio dei torsi (§11): nessuna parte l'ha in carico, e un rimedio sta solo nel client;
    - l'attimo senza tuta all'ingresso, sui due telai: il server toglie il telaio e sposta il giocatore subito, ma manda gli slot dell'armatura al tick dopo (`ServerPlayer.tick` chiama `broadcastChanges`), quindi per al più un tick il client disegna il giocatore alla sua misura, senza tuta e senza telaio. C'è dalla 3b; visto il 24/12 in due scatti `06-entrato-subito` di `m3b_shots.sh` e scritto nel passo 14 di `docs/test-in-gioco/m3b-entrare-e-uscire.md`. Il rimedio da provare, quando si riapre `FrameEntry.enter`: `player.inventoryMenu.broadcastChanges()` subito dopo `dress`;

## 40. ultimi lettori: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:32`

- **Perché**: la risposta del 18/12 la toglie dai non obiettivi
- **Oggi**: - La distanza della telecamera in terza persona (domanda 9, §5.6).
- **Testo**: - La distanza della telecamera in terza persona, fino alla 4p-2: il proprietario l'ha chiesta più lontana il 18/12 (domanda 9), ed entra con la 4p-3 (§5.6).

## 41. ultimi lettori: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:417`

- **Perché**: diceva di aspettare una richiesta che c'è dal 18/12
- **Oggi**: ### 5.6 Spike 6: la distanza della telecamera, fuori dai piani

Non si pianifica e non si esegue finché il proprietario non chiede una telecamera più lontana (domanda 9); se la chiede, lo spike si progetta allora, con la distanza che vuole e gli agganci per loader rivisti con javap (un evento su NeoForge, un mixin su Fabric e su Forge 1.20.1, `ricognizioni/2026-11-13-m3b-grandezza-reale.md`, §7). Fino ad allora la distanza resta quella del gioco. Scelta del coordinatore: senza la richiesta del proprietario non c'è una distanza da provare.
- **Testo**: ### 5.6 Spike 6: la distanza della telecamera, con la 4p-3

Il proprietario l'ha chiesta il 18/12 (domanda 9, §3.12): più lontana per il pesante, senza dire quanto. Entra con la 4p-3, prima delle sue misure, perché cambia gli scatti della tuta vista da dietro, che quel pezzo rifà comunque. La distanza la propone il design di quel pezzo, e gli agganci si rivedono con javap (nelle note di prima: un evento su NeoForge, un mixin su Fabric e su Forge 1.20.1, `ricognizioni/2026-11-13-m3b-grandezza-reale.md`, §7). Fino ad allora la distanza resta quella del gioco.

## 42. ultimi lettori: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:559`

- **Perché**: come sopra
- **Oggi**: domande 5 e 9, spike 2; spike 6 fuori dai piani |
- **Testo**: domande 5 e 9, spike 2; spike 6 con la 4p-3 |

## 43. ultimi lettori: `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:1005`

- **Perché**: come sopra
- **Oggi**:     - la telecamera più lontana: lo spike 6, in una parte dopo (domanda 9 di §3.12).
- **Testo**:     - la telecamera più lontana: con la 4p-3 (domanda 9 di §3.12, §5.6).

## 44. ultimi lettori: `docs/superpowers/specs/2026-11-13-m3-telaio-design.md:443`

- **Perché**: su 1.21.1 `EndPortalBlock.entityInside` chiama `showEndCredits` solo se `seenCredits` è falso; dopo passa da `ServerPlayer.changeDimension`, che non crea un giocatore nuovo [javap]
- **Oggi**: un oggetto nuovo (ingresso nel server, rinascita, ritorno dall'End) non ha record
- **Testo**: un oggetto nuovo (ingresso nel server, rinascita, ritorno dall'End; su 1.21.1 solo il primo, quello con i titoli di coda: dopo, il gioco sposta lo stesso oggetto) non ha record
