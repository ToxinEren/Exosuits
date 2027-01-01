# Task 5 — Smontare da dentro non riempie la mano: rapporto

Checkout: `<scratchpad>/m4e1/cloni/smonta`, ramo `m4e-smonta`, BASE `8376c5d60f7b0309b1fcd23996b7bfe9d8e6cf7e`.
Prove: `/home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-5-prove/`.

**Stato: DONE.** La riserva del primo giro è chiusa con la decisione di chi coordina: ciò che cade da dentro non si raccoglie per dieci secondi. Cinque commit firmati, non mandati, albero pulito:

- `11a29dd` frame: smontare un telaio da dentro il suo riquadro lascia la mano vuota
- `18c2212` compat: il Javadoc di FrameAttributes, su 1.21.1 solo il primo ritorno dall'End da' un giocatore nuovo
- `202bf48` docs: smontare un telaio da dentro, il tasto si lascia quando il telaio e' in mano
- `b2f1e0a` frame: cio' che cade smontando un telaio da dentro non si raccoglie per dieci secondi (**il secondo giro**)
- `679c851` test: cio' che cade smontando da dentro si raccoglie al duecentesimo tick, ne' prima ne' dopo (**la revisione, giro 1**, in fondo)

**Un numero mio da correggere.** Avevo scritto che resta fuori "chi fa un clic ogni due secondi e mezzo": era il passo che avevo provato, non la soglia. La soglia è **dieci secondi in tutto**, dal primo oggetto che cade: 1,2 s a clic con un'armatura custodita, 1,4 senza [misurato]. I testi dicono "più di dieci secondi", non i due e mezzo del messaggio. Il design M4 §23.3 non dà un passo, quindi va bene com'è.

## Che cosa c'è

- **`frame/Handouts`**: l'enum `Room` (`ANY_SLOT`, `NOT_THE_HAND`) e `give(player, stack, room)`; `give(player, stack)` resta, con `ANY_SLOT`. Con `NOT_THE_HAND` lo slot in mano vuoto si salta, e ciò che non entra altrove va a terra; una pila uguale con spazio vale ancora. **Ciò che così va a terra non si raccoglie per 200 tick** (`SPARED_HAND_PICKUP_DELAY`), in un punto solo, dentro `give`: vale per l'armatura, il pezzo e la cella. `ANY_SLOT` e `dropStill` restano a 40.
- **`frame/FrameFitting`**: le due firme lunghe del piano. Le corte restano, con `ANY_SLOT`: le usano la stazione e i test.
- **`frame/FrameInteractions.unmount`**: `Room` si sceglie una volta in testa, con `FrameEntry.eyesInside`, e vale per l'armatura, il pezzo e la cella. Il telaio va con `give(player, item)`. Del file ho toccato solo `unmount` e il suo Javadoc.
- **I documenti**: design del pesante §12.14 e §13, `docs/compat.md`, `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:53`.
- **A parte**, il Javadoc di `compat/FrameAttributes`.

## Che cosa provano i test

Tutti con le due corporature. Il secondo giro non aggiunge metodi: il conto resta 358.

| Test | Che cosa |
|---|---|
| `unmountFromInsideSparesTheHand` | inventario pieno tranne la mano; telaio intero, con e senza armatura custodita; nove clic, o otto, **a due ritmi: ogni 4 tick (tasto tenuto) e ogni 10**. Dopo ogni clic tranne l'ultimo la mano è vuota, l'ultimo dà il telaio; a terra ogni oggetto una volta sola, con i suoi dati, ai piedi |
| `unmountFromInsideFillsTheOtherSlotsFirst` | lo stesso con tre posti liberi, uno prima della mano e due dopo: si riempiono per primi. In più, una zucca intagliata custodita va sulla sua pila |
| `outsideAndStationStillUseTheHand` | il pezzo e la cella finiscono in mano, e nulla a terra: a mano da fuori, e con i pulsanti 17 e 22 con gli occhi nel riquadro. **In più, ciò che cade da fuori si raccoglie al quarantesimo tick, non prima** |

I 40 tick da fuori non li diceva nessun test: quelli di prima provano solo che nei primi 5 l'oggetto resta a terra. I tick fra i clic sono dati a mano, con la raccolta del gioco, quindi il limite dei 100 tick non c'entra.

## TDD

Tutto il rosso è su `1.21.1-neoforge`, con `bash .../modelli/posto.sh bash tools/run_gametests.sh 1.21.1-neoforge`.

**Primo giro, rosso sul codice di prima** (`rosso-1.21.1-neoforge.txt`): `2 required tests failed`, i primi due come chiede il brief; il terzo è una guardia.

- `unmount_from_inside_spares_the_hand`: `STANDARD with stowed armor, 0 free slots besides the hand: after click 1 the hand holds 1 minecraft:iron_helmet, 0 items are in the free slots and 3 on the ground, expected an empty hand and 4 items…`
- `unmount_from_inside_fills_the_other_slots_first`: `…3 free slots besides the hand: after click 1 the hand holds 1 minecraft:iron_boots, 3 items are in the free slots and 0 on the ground…`

**Secondo giro, rosso con il ritardo a 40** (`rosso-ritardo-1.21.1-neoforge.txt`), i test nuovi sul codice di `202bf48`: `1 required tests failed`.

- `unmount_from_inside_spares_the_hand`: `STANDARD with stowed armor, 0 free slots besides the hand, a click every 10 ticks: after click 5 the hand holds 1 minecraft:iron_helmet, 0 items are in the free slots and 6 on the ground, expected an empty hand and 8 items…`

**Un difetto alla volta** (`difetti.sh`, `ritardo.sh` e le loro uscite). Per queste corse i test raccolgono gli errori di tutti i giri; poi i sorgenti sono tornati com'erano, con le stesse impronte.

| Difetto | Che cosa cade |
|---|---|
| codice di prima | i primi due, in tutti i giri: due corporature, con e senza armatura |
| anche da fuori `NOT_THE_HAND` | il terzo, a mano, pezzo e cella; e `fullInventoryOverflowStaysOnTheGround` |
| le firme corte di `FrameFitting` con `NOT_THE_HAND` | il terzo, alla stazione, pezzo e cella |
| senza la regola l'armatura; il pezzo della fascia; la cella; il primo pezzo rimasto (quattro corse) | i primi due, ogni volta al clic giusto |
| con `NOT_THE_HAND` tutto a terra | il secondo, posti liberi e pila; e `frameUnderYourFeetComesApartFromInside` |
| **da dentro 40 tick invece di 200** | il primo, nei quattro giri a un clic ogni 10 tick; quelli del tasto tenuto passano |
| **200 tick anche da fuori** | il terzo: `the boots dropped by a click from outside were picked up after 200 ticks, expected 40` |

**Verde**: 358 su 1.21.1-neoforge nei due giri, poi le quattro varianti, qui sotto.

## Che cosa resta

Misurato con una simulazione mai committata sul server dei test, a piedi e con la tuta, uguale per le due corporature (`ritardo-…`), e con un modello che ripete le 22 corse senza armatura (`modello.py`, `modello.txt`):

| Con la sola mano libera | Che cosa succede |
|---|---|
| tasto tenuto, due clic al secondo, un clic al secondo | finisce: 8 clic, 9 con l'armatura |
| più di dieci secondi in tutto | non finisce a quel passo. Da lì bastano due clic al secondo o il tasto tenuto; a uno al secondo non sempre. Con la tuta e un pezzo d'armatura in mano serve anche Q |
| tasto tenuto oltre la fine | posa di nuovo il telaio vuoto e lo riprende, per dieci secondi; poi ricomincia a rimontare i pezzi |

Nulla si perde, in sopravvivenza. Lo dicono `docs/compat.md` e il design del pesante §12.14 e §13.

## Fine task

Sull'albero di `b2f1e0a`, con la stessa impronta prima, dopo e nel commit (`fine-task-ritardo.txt`; il primo giro è in `fine-task.txt`):

- build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`;
- JUnit: 589 su ognuna delle quattro varianti, 0 falliti, girati in quella build;
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`, `OK film`;
- `bash tools/run_gametests.sh`:

      OK 1.20.1-forge: 358 test obbligatori passati, nessun avviso fuori elenco
      OK 1.20.1-fabric: 358 test obbligatori passati, nessun avviso fuori elenco
      OK 1.21.1-fabric: 358 test obbligatori passati, nessun avviso fuori elenco
      OK 1.21.1-neoforge: 358 test obbligatori passati, nessun avviso fuori elenco

Conto: 355 + 3 = 358, come atteso. Risorse, `tools/` e `graphify-out/` non cambiano.

## File cambiati

`frame/Handouts.java`, `frame/FrameFitting.java`, `frame/FrameInteractions.java`, `gametest/HeavyFrameGameTests.java`, `compat/FrameAttributes.java`, `docs/compat.md`, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`. Il grafo è indietro rispetto a questi file.

## Rilettura del mio diff

Corretti prima dei commit: un aiuto dei test con lo stesso nome di uno di `ExoframeGameTests`; una frase ambigua nel Javadoc di `unmount`; "non si perde nulla" in `docs/compat.md`, che in creativa con l'inventario pieno non è vero; "basta andare più svelti", che il modello ha smentito a un clic al secondo.

## Da sapere

- **Per il Task 8**: `README.md:11` dice ancora "servono otto posti liberi nell'inventario, mano compresa". Il passo della checklist nuova può chiedere clic brevi; se chiede il tasto tenuto, dice di lasciarlo quando il telaio è in mano.
- **I pezzi caduti aspettano dieci secondi anche per gli altri giocatori**, non solo per chi smonta: il ritardo è dell'oggetto.
- **Il Javadoc di `FrameEntry.eyesInside`** elenca a che cosa serve stare dentro il riquadro, e non dice della mano. Resta vero; non l'ho toccato, perché il file è di un altro task.
- **Non visto nel client vero**: il brief non lo chiede.

## Revisione, giro 1

**Il rilievo** [Importante]: nessun test fissava i 200 tick di ciò che cade da dentro. È giusto: fra il primo oggetto a terra e l'ultimo clic del ritmo più lento passano 80 tick, quindi un ritardo di 100 passava, e anche uno molto più lungo di 200.

**Che cosa cambia**, commit `679c851`, solo `gametest/HeavyFrameGameTests.java`: `assertPickedUpAsThrown` diventa `assertPickedUpAfter(…, inside)` e serve i due lati. Il clic lascia a terra degli stivali con la mano come unico posto libero; a mano vuota il gioco prova a raccoglierli a ogni tick, e ci deve riuscire al tick 200 esatto da dentro, 40 da fuori. I due numeri sono scritti nel test, non letti dalle costanti. Il giro da dentro sta in `unmountFromInsideSparesTheHand`, con le due corporature; quello da fuori resta in `outsideAndStationStillUseTheHand`. Nessun metodo di test in più, nessun cambio al codice della mod.

**Rosso e verde**, `bash .../modelli/posto.sh bash .../task-5-prove/fissa200.sh`, che su 1.21.1-neoforge lancia `bash tools/run_gametests.sh 1.21.1-neoforge` (`fissa200-1.21.1-neoforge.txt`; poi i sorgenti sono tornati com'erano, con le stesse impronte):

| Ritardo da dentro | Esito |
|---|---|
| 200 | `All 358 required tests passed` |
| 100 | `1 required tests failed`: `STANDARD with a click from inside: after 100 ticks the hand holds 1 minecraft:iron_boots, expected the dropped boots after exactly 200`, e lo stesso con `HEAVY` |
| 1000 | `1 required tests failed`: `…after 300 ticks the hand holds 0 minecraft:air, expected the dropped boots after exactly 200`, con le due corporature |

Nei due rossi cade solo l'asserzione nuova: i due ritmi passano, come diceva il rilievo.

**I test che coprono, sulle quattro varianti** (`giro1-quattro-varianti.txt`), `bash .../modelli/posto.sh bash tools/run_gametests.sh`:

      OK 1.20.1-forge: 358 test obbligatori passati, nessun avviso fuori elenco
      OK 1.20.1-fabric: 358 test obbligatori passati, nessun avviso fuori elenco
      OK 1.21.1-fabric: 358 test obbligatori passati, nessun avviso fuori elenco
      OK 1.21.1-neoforge: 358 test obbligatori passati, nessun avviso fuori elenco

`bash tools/check_sources.sh` → `OK sources`. I testi segnalati dalla revisione non li ho toccati, come chiesto.
