# Task 3 — Le pose ferme nel client vero, il cancello: rapporto

**Stato: finito. Il cancello passa: S1-S6, sulle due varianti.** Clone
`<scratchpad>/m4e2/cloni/pose`, ramo `m4e2-pose`, BASE `c053ddc`. Prove in `task-3-prove/`; corse
intere (2,9 GB, quasi tutti film), conti e la copia per i difetti in `<scratchpad>/m4e2/t3/`.

| Commit | |
|---|---|
| `2555d00` | tools: m4e_shots.sh, le tute ferme a metà dell'apertura |
| `7aa6969` | docs: le pose ferme di m4e_shots.sh, che cosa guardano e che cosa le fa cadere |
| `64b8b1b` | tools: m4e_shots.sh, i tempi della sequenza intera |
| `010d7cf` | docs: le pose ferme, il telaio che il primo difetto apre da solo (dopo la revisione) |

## L'esito

| | 1.21.1-neoforge | 1.20.1-forge | Atteso |
|---|---|---|---|
| **S1** a riposo | **passa**: uguali al byte | **passa**: uguali al byte | uguali al byte |
| **S2** aperte e ferme accanto | **passa**: fermi 0; aperti al più 5 sbagliati | **passa**: 0; al più 4 | 0; al più 10 |
| **S3** senza elmo, stato 2, nudo | **passa**: al più 4 | **passa**: al più 3 | al più 10 |
| **S4** le luci al buio | **passa**: `fuori=0 mancanti=0` | **passa**: lo stesso | 0 e 0, `attesi` ≥ 10: 30 da davanti, 29 dall'alto |
| **S5** il braccio, propria tuta a 50 e telaio a 100 | **passa**: 0, nelle due corporature | **passa**: lo stesso | 0 |
| **S6** l'anteprima, lo stesso | **passa**: 0, nelle due corporature | **passa**: lo stesso | 0 |

**La strada scelta è pulita**: nessun osso e nessuna strada da riportare al Task 2. `src/` non è toccato.

La sequenza intera, con i film della 4e-1, passa sulle due: **46 controlli su 46**, 570 s su neoforge e 621 su forge
(`sequenza-intera-*.txt`). Le immagini: `file-*.png`, `propria-tuta-*.png`, `buio-100-1.21.1-neoforge.png`.

## Che cosa c'è

- **`m4e_shots.sh`, esecuzione `pose`**: 25 scatti, 16 controlli, tre minuti e mezzo per variante; da sola con `M4E_SOLO_POSE=1`.
  Quattro telai per corporatura, stessa vista e stessa luce di `m4p3_shots.sh`.
- **La fila è più larga** di quella di `m4p3_shots.sh`: lì un pesante aperto arriva nelle colonne di quello accanto (calcolato). Così
  lo scatto si divide in quattro strisce, una per telaio, che lo coprono tutto: nessun pixel resta fuori dal conto.
- **S3, S5 e S6 con tutte e due le corporature**, e un telaio di oggi nudo a 100, che non si deve muovere (Review Focus 3).
- **S4 guarda due elmi**, lo stato visivo 0 e il 2, da un posto in mezzo.
- S5 e S6 non passano a vuoto: lo stesso controllo vuole lì il braccio dipinto, il telaio in vista aperto e la propria tuta aperta.
- La riga che toglie i film di una corsa di prima usa adesso `${out:?}`: si ferma se la cartella è vuota.

## La soglia, e i 28-29 pixel che qui non ci sono

Il massimo misurato è 5 (neoforge, pesante, B a 100) e 4 su forge: la soglia è il doppio, **10**. Il piano si aspettava su
1.20.1-forge 28-29 pixel già a riposo: in questa vista non ci sono. Sono due facce delle gambe sullo stesso piano, una striscia
sottile: con la precisione di profondità del gioco, scambiandole cambiano 28-29 pixel dalla vista del Task 2 (inclinazione 8) e da 2
a 5 da questa (10) (`facce-sullo-stesso-piano.txt`).

Con 10 la misura vede più di quanto il piano chiedeva:

- **un osso dimenticato**, uno alla volta, per tutte le ossa che la fila mostra: almeno 104 pixel, salvo gli occhi del pesante, 20 e 17
  (`calcolo-osso-dimenticato.txt`). Il client vero conferma il conto: 1136, 1094 e 1854 calcolati, 1139, 1097 e 1857 misurati;
- **un'apertura sbagliata di tre punti su cento**: almeno 70, a 33 e a 66 (`apertura-sbagliata-di-poco.txt`).

## Il rosso, e il verde

**Rosso**: `bash <copia>/tools/client/m4e_shots.sh 1.21.1-neoforge <cartella>` con `M4E_SOLO_POSE=1`, un difetto alla volta in una copia,
mai nel clone; tolto dopo ognuno, e `git status` lo conferma (`rosso-quattro-difetti.txt`, `difetti-1-2.png`, `difetto-1-braccio.png`,
`difetto-3.png`, `difetto-4.png`). Il primo è rifatto con lo script consegnato: vedi in fondo.

| Difetto | Cade | Misura |
|---|---|---|
| 1. le ossa scritte solo se la posa non è a riposo | **S2**, e S5 | un telaio fermo prende la posa di quello accanto: 4982-5598 pixel, 9037-10 926 nel pesante |
| 2. `pieceRightArm_s0_p1` fuori dall'elenco | **S2** | 965-1857 sbagliati, 1418-2516 nel pesante; in C, che è nello stato 2, nessuno in più |
| 3. le luci senza la posa | **S4**, e S2 di giorno | `mancanti=58 fuori=6`; di giorno 62-66 nel telaio di oggi, che S4 non guarda |
| 4. la posa letta da `renderArm` | **S5** | 44 193 pixel nel braccio, 36 238 nel pesante |

E 12 scatti sbagliati ma plausibili, messi uno alla volta in una copia della cartella (`scatti-falsati.txt`): ogni volta è caduto il
controllo che doveva.

**Verde**: `bash tools/client/m4e_shots.sh <variante> <cartella>` dal clone pulito, 46 `ok` e nessun `KO` sulle due.

**Un errore mio, trovato guardando le immagini.** Alla prima corsa S5 del pesante passava a vuoto: la prova di `debug opening` è del
giocatore, non della tuta, e quella messa al telaio di oggi era rimasta. Lo scatto "a riposo" era già a 50. Adesso la prova si toglie,
e il controllo vuole che l'elmo della propria tuta cambi fra i due scatti: rifatto su quella corsa, cade (27 pixel, ne vuole 520).

## S1, nel dettaglio

Ogni scatto delle quattro sequenze, prima e dopo, sulle due varianti: `s1-1.21.1-neoforge.txt`, `s1-1.20.1-forge.txt`.

- **Uguali al byte**, sulle due: `fila-fronte`, `fila-retro`, `piazzato-oggi`, `piazzato-pesante`, `stazione-aperta` e tutti gli
  altri della stazione aperta, `anteprima-*`; e anche `occhi-giorno`, `braccio-pesante`, `braccio-nudo` e `mappa`.
- **Non al byte, ma 0 pixel di `differenza`**, nessuno di quelli del cancello: su neoforge `buio-fronte`, `buio-retro`,
  `acceso-buio`, `acceso-giorno`, `spento-buio`; su forge `occhi-buio`, `cella-buio`; su tutte e due `pesante-sulla-stazione` e i
  quattro in prima persona del mancino. È la vignetta del gioco che sfuma: un livello su 255, sempre dello stesso segno, ai bordi.
  I quattro di `m4p2` cambiano allo stesso modo fra due corse del codice di prima.
- **Diversi, e non c'entra il disegno della tuta**: il giocatore vivo in terza persona, che ondeggia (fra due corse del codice di
  prima gli stessi scatti cambiano di altrettanto, 5000-26 000 pixel negli stessi riquadri); e su forge, in `telaio-tolto`, l'icona
  che gira nell'avviso delle ricette, diversa anche fra due corse di prima.

## Comandi di fine task

`src/` non cambia (`git diff --stat c053ddc -- src` vuoto, e il suo albero è quello che il Task 2 ha costruito e provato,
`9b13089`): restano **613** JUnit e **374** test in mondo per variante, e per la regola del piano build, `check_jars.sh` e test in mondo
non si rifanno. Il resto, su `64b8b1b` (`fine-task.txt`): `OK sources`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK
measure_lib`, `OK suit_reference: 96 casi`, `OK film`.

## File cambiati

`tools/client/m4e_shots.sh`, `tools/client/README.md`. Nessun altro.

## Rilievi

1. **Le due varianti Fabric non le ho provate**: le prova il Task 7, con la stessa soglia.
2. **Per il Task 5**: una tuta nuova eredita la prova del giocatore; dopo `debug opening 100` ci vuole `off` prima di ogni altro scatto.
3. `pose` non vede le ossa degli stati visivi 1 e 3, il dietro del telaio aperto, né una tuta indossata contro il riferimento: le ossa le
   copre il JUnit dell'elenco.
4. In testa a `measure_lib.sh` `m4e_shots.sh` è ancora fra chi controlla "i film": adesso misura anche scatti. Non era nel mio elenco.
5. Il grafo è indietro: le funzioni nuove di `m4e_shots.sh` e i capoversi del README.

## Correzione dopo la revisione: il rosso del difetto 1

**Il rilievo** (Importante): la prova del difetto 1 veniva da una versione della sequenza con le soglie vecchie (70, 6880, 10), e il README
la dava per quella dello script consegnato. Giusto: l'avevo lanciato prima di fissare le soglie, e non rifatto.

**Che cosa ho fatto.** La copia portata a `64b8b1b`, lo script consegnato; il difetto 1 di nuovo, e solo quello; `pose` da sola su
1.21.1-neoforge, dal posto pesante (04:51-04:54 UTC), e nello stesso turno la prova dello scheletro.

| Comando | Esito |
|---|---|
| `M4E_SOLO_POSE=1 bash <copia>/tools/client/m4e_shots.sh 1.21.1-neoforge <cartella>` | `FAIL`, uscita 1: cadono `0-100`, `100-0`, `pezzi` e `braccio` nelle due corporature, e nessun altro |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `git status` della copia, tolto il difetto | pulita |

**Le misure sono le stesse, al pixel**, con le soglie di adesso: fermi che cambiano di 4982-5598 pixel e di 9037-10 926 nel pesante;
nel braccio 46 191 e 47 552. Le due corse hanno gli stessi 220 passi. `rosso-quattro-difetti.txt` porta la corsa nuova; i difetti 2, 3
e 4 hanno gli stessi passi e le stesse soglie, ricontrollati.

**La causa dello zero non era l'errore di S5.** In `pesante-braccio` il telaio in vista cambia di 0 pixel anche adesso, e senza il difetto
lo stesso controllo passa (13 179). Nel log della prima corsa la prova era già tolta al giocatore prima degli scatti del pesante. È il
difetto stesso (`difetto-1-braccio.png`):

- il pesante sulla stazione, che nessuno ha aperto, nello scatto a riposo è già aperto: uguale al pixel a quello giusto a 100, perché
  prende la posa di quello della fila che gli sta dietro, il solo a 100;
- il braccio a riposo è quello giusto, 0 pixel di differenza nelle due corporature: i 46 191 e i 47 552 non partono da uno scatto
  falsato.

Il README, nella riga del difetto 1, adesso lo dice. Dei tre rilievi minori non ho toccato nulla.
