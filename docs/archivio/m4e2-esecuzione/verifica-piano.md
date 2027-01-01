# Verifica del piano della 4e-2

Ho letto il piano com'è su disco il 1° gennaio 2027 alle 00:20 UTC: quello di `a21f465` più due righe già corrette (Task 1 passo 4, decisione 6). Nessuna build, nessun client, nessun server.

**[misurato]**: un conto, un disegno o un programma fatto adesso; fra parentesi lo script, nel blocco appunti dell'incarico. **[bytecode]**, **[letto]**: nei jar, nel codice. La tuta che disegno vista da dietro, a riposo, ha i bordi dentro l'intervallo in cui ondeggiano nei filmati veri della 4e-1, e la stessa cima (righe 226 e 240): per questo mi fido dei numeri dei rilievi 1 e 5.

**Rilievi: 4 fermano, 6 importanti, 6 minori.** Il terzo tocca il Task 1, che sta per partire.

## Fermano

**1. Task 5, passi 1 e 2 (S7): con il codice giusto `ms` non può valere 600.**
- *Che cosa non va.* `apre` guarda solo i due bordi laterali, con 14 pixel di tolleranza. Le braccia rientrano in quei 14 pixel ben prima della fine, e gli ultimi tick li fa il solo elmo, che di lato non si vede.
- *Prova* [misurato, `ms.py`]. L'ultimo `apre` cade a 375-475 ms dall'inizio del conto nel telaio di oggi e a 337-512 nel pesante (dipende dall'ondeggio delle braccia), più 0-50 ms di attesa del primo tick. Il piano vuole 533-667. Con una corsa sbagliata di 18 tick il pesante dà invece 600: verde.
- *Al suo posto.* `ms` va dal primo fotogramma con la tuta all'ultimo con la **cima** della vernice almeno 2 righe sopra quella del riposo: 590 ms oggi e 570 nel pesante, più 0-50. Si può fare: nei filmati veri la telecamera finisce di salire entro 400 ms, poi la cima sta ferma entro una riga (`cima_vera.py`). Le altre richieste di S7 reggono: nessun "altro", e `largo` passa.

**2. Task 3, passo 2 (S2, S3): "al più il doppio dei pixel sbagliati dello stesso telaio a riposo" boccia il codice giusto.**
- *Che cosa non va.* Il telaio di oggi a riposo ne ha zero, e il doppio di zero è zero. Quei pixel sono arrotondamenti: non crescono con quelli del riposo.
- *Prova.* `m4p1_shots.sh:427`: "misurati 0 sbagliati su 12762 sulle quattro varianti"; rimisurato adesso su uno scatto archiviato, 0. Nella fila vera di `m4p3`, tuta per tuta, da 1 a 10. Con ossa girate il gioco vero ne ha dati 37 su 43 005 e 71-72 su 17 490 (`prove.md`, T15). Se S2 cade per questo si consumano i "due tentativi" e si abbandona la strada scelta.
- *Al suo posto.* Una soglia fissa a tuta, misurata alla prima corsa pulita e sotto 74: tanti ne dà, a 8 blocchi, il più piccolo osso dimenticato che si vede (`pieceRightArm_s2_n` del pesante a 50 [misurato, `osso_in_meno.py`]; con il limite 100 passerebbe). Il difetto "un osso in meno" nomini un osso grande: `pieceHelmet_s*_n` del pesante, gli occhi, dà solo 4-17 pixel e lo vede solo S4.

**3. Task 3, passo 2 (S3): il telaio senza elmo non si può confrontare.**
- *Che cosa non va.* `suit_reference.py` disegna tutti i pezzi o nessuno (`:386`, `bare|armed`). Il Task 1 gli aggiunge solo l'apertura, e il Task 3 non ha quel file fra i suoi.
- *In più.* Il Review Focus 3 dice che i pezzi mancanti li prova `OpeningBonesTest`, ma `OpeningBones` non sa quali pezzi ci sono; e nessuno scatto ha un pesante nudo, il solo caso in cui il braccio del telaio si muove senza pezzi.
- *Al suo posto.* Nel Task 1, da subito, anche i pezzi che mancano (per esempio `armed-helmet`); in S3 si aggiunge un pesante `bare`, che lo strumento sa già disegnare.

**4. Task 4, passo 5: azzerare `swimAmount` e `swimAmountO` non basta.**
- *Che cosa non va.* Al tick dopo l'annuncio la posa è ancora `SWIMMING`, e il gioco rialza il campo di 0,09.
- *Prova* [bytecode, quattro varianti]. `LivingEntity.tick` chiama `updateSwimAmount`, che legge la posa, prima che `Player.tick`, in fondo, chiami `updatePlayerPose`. Per chi entra sono due tick con il corpo chinato fino a 8 gradi (12 se guarda in giù di 40) e le braccia che si muovono fino a 16. Per chi guarda è peggio: `RemotePlayer.updatePlayerPose` è vuoto, la posa giusta arriva dal server 50-100 ms dopo, e intanto `PlayerRenderer.setupRotations` (`isVisuallySwimming` → `translate(0, -1, 0.3)`) abbassa la tuta di un blocco. La prova del passo guarda solo chi entra, e il Task 6 non fa entrare nessuno a nuoto.
- *Al suo posto.* Insieme ai due campi `player.setPose(Pose.STANDING)`, che è pubblico: se in piedi non ci sta, al tick dopo il gioco rimette la posa da sé. La prova guardi i primi dieci fotogrammi, non il primo.

## Importanti

**5. Task 5, passo 4: l'orologio che parte un tick prima non fa cadere nessun filmato.** Sposta tutto di 50 ms: quanto il caso (0-50 ms di attesa del primo tick) e meno della tolleranza, ±67. Nel primo fotogramma i bordi sono fuori di 13 pixel al più, a pari ondeggio: ancora `dopo` [misurato, `film_apre.py`]. Lo prende già `EntryClockTest`. *Al suo posto:* un orologio che parte quattro tick prima, oppure si toglie dall'elenco.

**6. Task 5, passo 3 (S10): tre filmati su quattro non possono cadere.**
- *Slot del petto*: con l'inventario aperto il suo riquadro copre il 100 % delle luci della schiena [misurato sul riferimento vero, le due corporature], e `apre` vuole le luci.
- *Rinascita*: chi muore lascia la tuta (`FrameEntry.java:257`); il rinato è senza.
- *Cambio di dimensione*: nel Nether il 95 % dei texel della netherrack conta come "luce" per `film.py` [misurato].
- *Tutti e quattro*: `apre=0` è vero anche se la tuta non c'è mai.
- *Al suo posto:* "almeno un `dopo`, e da lì in poi tutti `dopo`"; il cambio di dimensione si filma tornando nell'Overworld; slot e rinascita restano a `slotRepairAnnouncesNothing` e al conto infinito dopo `respawn`, che ci sono già.

**7. Task 4, passo 3: `closes` è vera quando `adesso` è infinito.** `closes(0, ∞, 12)` dà vero. Se chi il giro dei tick vede per la prima volta parte da 0, ogni tuta che compare (login, chi arriva in vista) fa il colpo di chiusura. Il piano non dice quanto vale `prima` la prima volta, nessun test lo prova, e nel cloud il suono non si sente. Negli altri casi (pausa, un tick saltato, `play`, chi resta senza annuncio) la regola regge. *Al suo posto:* "falsa se `adesso` non è finito", con il suo caso in `SuitClosingTest`. Nota: `noClosingWithoutTheSuit` passa un valore vuoto, non prova che il giro salti chi non ha la tuta.

**8. Casi di §23.4 e del Review Focus 2 senza una prova.** La pausa vera (nel cloud il server è sempre dedicato: Esc non ferma nulla), la morte e l'uscita a metà dell'apertura, il login con la tuta addosso. I JUnit provano il conto, e la checklist del Task 8 non li nomina. *Al suo posto:* quattro righe nella checklist, in giocatore singolo.

**9. Task 8, passo 1: la checklist che c'è diventa falsa, non solo corta.** In `m4e-animazioni.md` (ancora nel clone dei documenti) l'introduzione e i passi 2 e 15 vogliono la tuta "ferma e con le braccia giù" e chiamano difetto "un braccio alzato"; il passo 4 rimanda al 2; il passo 11 la vuole coricata; "Cosa non c'è ancora" dice che compare chiusa. Chi la segue segnerebbe il movimento nuovo come errore. *Al suo posto:* il passo nomini queste righe, da riscrivere.

**10. Task 6: il giocatore finto può stare nel mondo del client vero, ma mancano tre cose.**
- `debug place` e `debug wear` danno il telaio a chi fa il comando, e bloccato: al finto `FrameEntry.enter` dice di no (`FramePermissions.canUse`). Serve `/exoframe unlock`, o il finto operatore in creativa.
- `mockPlayer` è privato e vuole un `GameTestHelper`, di cui usa solo `getLevel()`.
- Nessuno chiama `doTick()` per lui, perché la sua connessione non è fra quelle del server: non cambia posa da sé, e a farlo camminare è il comando, a ogni tick.
- Inoltre due che entrano con corporature diverse usano due renderer diversi. Il rischio sono le ossa in comune: servono due della **stessa** corporatura, a cinque tick di distanza.

## Minori

**11. Task 3, passo 3 (S4): sui pezzi mossi misura quasi niente.** Le 102 luci dell'elmo di oggi sono verdi (il vetro), e `lights` conta i rossi: su quell'elmo non dice niente. Nel pesante, da davanti alla sua altezza, a 100 resta una sola luce attesa (31 a riposo); dall'alto, con 30 gradi, sono 48 [misurato, `luci.py`, `luci2.py`]. *Al suo posto:* a 100 si guarda dall'alto, e si vuole anche `attesi` almeno 10.

**12. Task 3, passi 2 e 3: due rimandi sbagliati.** La fila di `m4p3_shots.sh` si guarda da davanti e da dietro (`:121-122`), non di tre quarti. Nella scatola di `m4d_shots.sh` (`:222`, da −6 a 6) la fila, da −5,5 a 6,5, non entra, e `hollow` toglie anche i pilastri. Quella giusta è `m4p3_shots.sh:176`, `outline`.

**13. Task 3, passo 1 (S1): manca un telaio di oggi piazzato.** `m4p3` e `m4p2` hanno il pesante; in `m4a` il telaio di oggi sta dietro la schermata. Lo scatto c'è, `piazzato-oggi` di `m4p1`, uguale al byte in 46 corse su 46 su tre varianti (`prove.md`, T9).

**14. Task 2 passo 5 e Task 4 passo 2: "dopo dodici tick" sono tredici.** `EntryClock.start` mette l'inizio a `tickCount + 1`: dodici tick dopo l'annuncio il conto dice 11, e la tuta non è ancora a riposo.

**15. `docs/compat.md`.** "Non ha animazioni" è alla riga 97, non 95: meglio citare il testo. E l'elenco "Canali registrati oggi" (riga 47) diventa falso nel Task 2, che registra `debug_opening`, non nel 4.

**16. Task 4, passo 5: è il primo `@Shadow` della mod, e `tools/check_jars.sh` non lo guarda.** Se il nome non fosse rimappato, i jar Fabric e Forge non partirebbero e nel cloud non lo vedrebbe nessuno. Ho provato il rimappatore della build: funziona (`ombra/`). *In più:* in `TARGETS`, alla voce del mixin del culling, `field_6243` su Fabric, `f_20931_` su Forge, `swimAmount` su NeoForge; e il Javadoc di quel mixin non è più "senza logica".

## Che cosa ho controllato, e torna

- **Numeri** [misurato, `passo4.py`]: la tabella JSON è quella approvata in ogni estremo; la formula dà gli stessi valori di `curve.py` a ogni quarto di tick (scarto 0); al tick 5 tutto è al massimo nelle due corporature; il salto più grande fra due quarti di tick è 0,234 del massimo, sotto il quarto chiesto. Task 1 passo 4, come corretto: lo scarto vero è al più 0,0068 px.
- **Le 39 ossa**: 12 + 12 + 13 + 2 nei due file, nessuna girata, padri e perni quelli del piano.
- **Segni, ordine, cerniera** [misurato con la matrice vera della libreria, nelle due versioni]: braccio destro `rotZ` positiva, sinistro negativa, x degli spostamenti invertita, elmo indietro con `rotX` positiva. Un punto sull'asse dell'elmo pesante si sposta di 0,000002 px.
- **Task 2, passo 3**: scrivere in coda ad `applyBaseTransformations` basta; `preRender` la chiama nelle due passate, prima del passo delle animazioni, nelle quattro librerie.
- **Il test senza costruttore, come si fa** [provato nelle due versioni, `ossaprova/`]: `getGeoModel()` lì è nullo; si mette per riflessione il campo `model` di `GeoArmorRenderer` con `new SuitModel(build)` e si registra l'osso padre, con i figli, con `getAnimationProcessor().registerGeoBone(...)`. Anche il campo della posa nasce nullo: i tre test di oggi vanno preparati allo stesso modo, altrimenti cadono.
- **Chi disegna la tuta**: i tre chiamanti di `SuitDraw` e `FirstPersonArm`, nessun altro.
- **Riquadro di scarto** [misurato]: la tuta aperta, ferma, arriva a 1,80 e 2,20 blocchi dal centro, proprio i limiti che danno 0,40 e 0,50; in alto resta dentro.
- **Nelle pose di prova** le facce sullo stesso piano si contendono al più 2 pixel [misurato].
- **Conto dei test**: 600 `@Test` oggi; +13, +5, +7 e +1 tornano con i nomi elencati.
- **Interfaccia comune e mixin del client**: su un server dedicato nessuno la realizza e il gestore passa oltre; le regole di `check_sources.sh` sono rispettate.
- **§23.11**, che il piano cita, oggi non è sul ramo: arriva con i documenti della 4e-1 (clone `documenti`).
- **Firme**: `playLocalSound`, i due suoni, `onScale` (che ha il `partialTick` e viene prima degli strati) e il registratore dei pacchetti sono come dice il piano.
