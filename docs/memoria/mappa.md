# Mappa

Dove stanno le cose, la storia delle parti e che cosa aspetta il proprietario. I percorsi sono quelli di `main` e del ramo della parte in corso (`LEGGIMI.md` dice quale).

## La mod

- Redstone Exoframes, id `redstone_exoframes`; il repo si chiama Exosuits. Pensata per Modrinth e CurseForge, a milestone, con l'alpha pubblica a M5.
- Quattro varianti: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge.
- Le milestone e il loro "fatto quando": design generale §8 (4 stazione e HUD, 5 alpha pubblica, 6 mondo, 7 release 1.0).

## La grafica che resta da fare

Elenco dato alla sessione che fa i modelli il 2/1/2027, verso le 10:52 UTC, su sua domanda passata dal proprietario. Gli incarichi scritti sono due: quello dei moduli (`docs/superpowers/specs/2027-01-01-m5-moduli-grafica-incarico.md`), chiuso dai due pacchetti dell'1/1, e quello dei punti 1-3 qui sotto (`docs/superpowers/specs/2027-01-02-m5-livelli-grafica-incarico.md`), del 2/1. In ordine:

1. **Livelli 2 e 3** (Industriale, Corazzata), per l'alpha: i sei pezzi nei quattro stati d'usura, per i due telai, con maschera delle luci; quattro icone per livello; anteprime. Oggi usano la grafica Rottame (`client/TierPalette`), e le ossa non portano il livello (`tools/art/README.md`, "Aggiungere un livello").
2. **Icone definitive** al posto dei segnaposto di `tools/gen_placeholders.py`, prima della pubblicazione: l'icona della mod, la cella, i quattro pezzi Rottame, i due telai, i quattro oggetti negli slot dell'armatura, le cinque facce del caricatore.
3. **Decalcomanie**: il disegno è lo stendardo del giocatore; serve solo un'anteprima di posto e grandezza (un riquadro sul petto e uno sul braccio sinistro, già nelle due geometrie).
4. **Torretta e cannone sonico**, dopo il loro progetto (`regole.md`): l'attacco sulla spalla del pesante, il cannone in due versioni, le icone. Le armi di altre mod non si disegnano.
5. **Mondo** (M6): l'Illager nel telaio Industriale riusa i pezzi del livello 2.
6. **1.0** (M7): livelli 4 e 5, gli altri cinque moduli (scanner, respiratore, rilevatore di Sculk, trivella, scudo), le torrette del laboratorio sepolto.

**Deciso il 2/1**: i livelli 2-5 hanno piastre nuove, nella sagoma del Rottame. Ogni livello ha file suoi con dentro solo i pezzi, disegnati dalla base comune dei renderer come i moduli: il codice sceglie il file dal livello di ogni pezzo. **Da decidere con il proprietario**: se gli altri cinque moduli si vedono sulla tuta (consigliato: sì; "tutti e cinque visibili" dell'1/1 vale per quelli dell'alpha).

## Documenti nel repo

- `README.md` (le parti, i comandi del proprietario e degli operatori, gli strumenti) e `LICENSE` (tutti i diritti riservati).
- Design, in `docs/superpowers/specs/`:
  - generale, `2026-11-12-redstone-exoframes-design.md`: §7 decisioni del 12/11, §8 milestone, §10 domande;
  - M3, `2026-11-13-m3-telaio-design.md`: §4.6 divisione del lavoro, §4.7 la tuta più grande e le parole del proprietario sull'arte, §7 scelte da mostrare, §8 domande aperte, §10-11 riporti di 3a e 3b, §12 decisioni della 3c, §13 il braccio della 3d;
  - M4, `2026-11-19-m4-stazione-design.md`: §6 le parti e i "fatta quando", §8 scelte da mostrare, §9 domande (1-16, col valore "intanto"), §10 rischi, §11 tracciabilità (RP-xx), §13-15 riporti di 4a-1, 4c e 4a-2; §16-18 la 4d; §19 le decisioni della 4b-1 e §20 i suoi riporti;
    - §16 lo strato luminoso, §17 i riporti della grafica 4d, §18 i riporti delle luci della 4d (per M5, per le sequenze, per le checklist di prima, il filo rosso sotto la visiera). §16 decisione 5: se una sequenza fallisce su una variante, la parte si ferma e decide chi coordina; nessun task toglie lo strato da solo;
  - il pesante, `2026-12-11-exoframe-pesante-design.md`: §3 le decisioni, con le risposte del proprietario (§3.12), §4.6 le impronte del pacchetto, §6 i pezzi, §10 gli spike, §11 i riporti della 4p-1, §12 le decisioni e §13 i riporti della 4p-2, §14 le decisioni e §15 i riporti della 4p-3 (la grafica vera);
  - il documento di gioco del 4/11, fonte dei requisiti della M4 (stazione, riparazione e kit, verniciatura, preset, HUD, tasti): il file che finisce in `-doc-2026-11-04-redstone-exoframes.md`. Il suo nome contiene un nome vietato: qui si descrive, non si scrive.
- Ricognizioni, in `docs/superpowers/specs/ricognizioni/`: M3 GeckoLib e agganci dei loader, M3 GameTest (con patch e script della struttura vuota), 3b grandezza reale (con patch), 3c movimento e dati (con patch), M4 requisiti, codice e piattaforma, 4b-1 codice, pesante, 4p-2, 4p-3 (`2026-12-24-m4p3/`: generatore, controlli, codice, camera, prove, strumenti).
- Anteprime per il proprietario, in `docs/superpowers/specs/anteprime/`:
  - `2026-11-19-m4/`, quelle del design, con `anteprime.py`;
  - `2026-11-27-m4d/`, le tre direzioni della stazione e il confronto;
  - `2026-11-27-m4d-grafica/`, schermata, HUD, vignetta e icona del kit;
  - `2026-12-11-pesante/`, quelle del pesante;
  - `2026-12-24-m4p3/`, la grafica vera del pesante con gli occhi rossi, l'usura e il rotto scelto ("Rotto A"), con le risposte del proprietario;
  - L'arte della M3: `docs/arte/README.md` (direzione artistica, colori del Rottame) e `docs/arte/anteprime/`.
- Piani, in `docs/superpowers/plans/`, uno per parte (`.md`):
  - `2026-11-13-m1-setup`, `-m2a-core`, `-m2b-compat`, `-m3a-vedere-il-telaio`, `-m3b-entrare-e-uscire`, più `2026-11-13-m3-note-dalla-revisione-m2b`;
  - `2026-11-15-m3c1-consumare`, `2026-11-16-m3c2-ricaricare`, `2026-11-17-m3d-braccio-prima-persona`;
  - `2026-11-19-m4a1-il-banco`, `2026-11-20-m4c-hud`, `2026-11-27-m4a2-il-banco-al-lavoro`, `2026-12-03-m4d-luci-della-tuta`.
  - `2026-12-04-m4b1-riparare`, `2026-12-11-m4p1-pesante-dentro-e-fuori`, `2026-12-24-m4p2-fabbricarlo-e-la-stazione`, `2026-12-24-m4p3-l-arte-del-pesante`, `2026-12-25-m4b2-verniciare`.
  - Forma: un titolo che non comincia con "Milestone N" (`come-si-fa.md`; per esempio "Verniciare alla stazione (milestone 4, parte 4b-2): piano di implementazione"); Goal, Architecture, Tech Stack, Spec; Global Constraints (con i conti JUnit e GameTest), Review Focus, "Nomi, numeri e testi comuni" (con i fatti del gioco letti con javap), i task, e in fondo "Decisioni del piano" (così negli ultimi due piani). Si copia l'ultimo.
- Checklist PC, in `docs/test-in-gioco/<parte>.md`, con gli scatti di riferimento in `<parte>-screenshot/`:
  - `m1-setup.md`, `m2b-compat.md`, `m3a-vedere-il-telaio.md`, `m3b-entrare-e-uscire.md`;
  - `m3c-giocarci.md` (tutta la 3c, 113 passi; `m3c1-consumare.md` rimanda lì), `m3d-braccio.md`;
  - `m4a1-banco.md` (resta come storia), `m4a-stazione.md` (tutta la 4a), `m4c-hud.md`;
  - `m4d-grafica.md`, le luci della 4d, con i suoi scatti in `m4d-screenshot/`. Chiede tutte le righe ERROR e WARN del log (`trappole.md`).
  - `m4b-riparare-verniciare.md` (tutta la 4b; `m4b1-riparare.md` è solo un rimando), `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md`;
  - `m4p3-grafica-pesante.md`, la grafica del pesante, la telecamera, il pilota accovacciato e i secchi, con il pacchetto di dati dei venti telai in `m4p3-venti-telai/`;
  - `m4e-animazioni.md`, tutta la 4e: il primo istante e la tuta che si apre.
- `docs/compat.md`: le cuciture fra versioni e loader (voci DEC-nn), i mixin, le cuciture client, i GameTest, i limiti noti e i rinvii.
- `docs/audit/`: un solo file, l'audit della mod precedente (cosa riusare, con l'attribuzione). Anche il suo nome contiene un nome vietato.
- `docs/memoria/`: questa cartella, solo sul ramo fino all'avanti veloce (un clone nuovo parte da `main`: `LEGGIMI.md`, "In un contenitore nuovo").

## Strumenti

- `tools/README.md`: i controlli `check_sources.sh`, `check_jars.sh` (con `check_jar_privacy.py`), `check_data.sh`, `check_art.sh`, `check_log.py`, e `run_gametests.sh`.
- `tools/client/README.md`: `client_shot.sh` e i suoi passi, le sequenze, le misure (`arm_measure.sh`, `measure_lib.sh`), le variabili `EXO_SHOT_*`, i messaggi innocui, quanto dura.
  - Sequenze: `m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`, `m3d`, `m4a` (la stazione; fino alla 4a-2 si chiamava `m4a1_shots.sh`), `m4c` (l'HUD), `m4d` (le luci), `m4b` (riparare, verniciare, i preset), `m4p1` (il pesante, dentro e fuori), `m4p2` (il pesante al banco e alla stazione), `m4p3` (quattro pesanti in fila contro i loro file), `m4e` (gli ingressi e le uscite filmati, e le tute tenute ferme a metà dell'apertura; quarantotto controlli, undici minuti).
  - `film.py`: guarda un film fotogramma per fotogramma e dice che cosa c'è in ognuno (`ingresso`, `uscita`, `mani`), con `--selftest`.
  - `suit_reference.py`: disegna una tuta dai suoi file e la confronta con uno scatto, pixel per pixel (`compare`, `lights`).
  - `preset_file.py`: scrive e controlla il file dei preset di un mondo di prova (`EXO_SHOT_PRESET_FILE`), con `--selftest`.
- `tools/server/`, raccontata in `tools/README.md`: il server dedicato vero su una variante (`server.sh`) o su tutte (`quattro.sh`), e la prova dello script (`prova.sh`, contro un server finto). `tools/nbt.py` legge e scrive i file NBT.
- `tools/art/README.md`: i generatori.
  - La tuta: `build.py` e `paint.py` (`GLOWING`: spie, vetro, cella).
  - Il pesante: `heavy.py` con il pacchetto `heavy_design/` (forma, pittura, controlli) scrive geometria, atlante e maschera; `check_art.sh` li rifà, li confronta e vuole le tre impronte approvate. `names.py` cerca i nomi di terzi in `tools/` e nelle risorse.
  - La stazione: `station.py` con `bench.py`; le direzioni in `station_designs/`, la scelta è `officina`.
  - L'interfaccia: `gui.py`, `gui_layout.py`, `gui_officina.py` e `gui_map.json`, la mappa degli sprite che `GuiMapTest` confronta col codice.
- `tools/gen_data.py`: i dati per versione (ricette, sblocchi, bottino, tag). `tools/gen_placeholders.py`: i segnaposto di M3, che restano fino alla grafica definitiva.
- `tools/log_allowlist.txt`: gli avvisi ammessi, ognuno con una riga di commento.
- CI: `.github/workflows/build.yml`, con l'artefatto `redstone-exoframes-jars`.

## Codice da sapere

- Il disegno della tuta, in `src/main/java/…/`:
  - `compat/impl/client/SuitRendererImpl`, l'unico renderer per i quattro percorsi, e sotto la base `GeoSuitRenderer` (dall'1/1/2027), con dentro `GlowLayer` (lo strato luminoso): ridisegna solo i cubi con un texel acceso, e con un dato per osso la tuta costa al processore un terzo di prima;
  - `compat/client/SuitRenderer` (l'interfaccia) e `compat/client/SuitView` (l'anteprima della stazione);
  - `client/ExoframeEntityRenderer` (il telaio piazzato) e `mixin/client/PlayerRendererMixin` (il braccio in prima persona);
  - `client/SuitDraw` e `client/FirstPersonArm` prendono gli errori di disegno.
- La maschera luminosa: `src/main/resources/assets/redstone_exoframes/textures/entity/exoframe_glowmask.png`. `GlowMaskTest` ne fissa le regole.
- Test in mondo: `gametest/GameTestKit.java` (il Javadoc ha le regole del giocatore finto) e `compat/GameTests.java`.

## Rami

- Sul server: `main`, `m4-stazione` (la M4, nato il 18/11 da `b82a8da`; fermo a `2de7530` mentre si fa il pesante), `m4p1-pesante` (il pezzo 4p-1 del pesante, nato l'11/12 da `m4-stazione`), `m4p2-banco` (il pezzo 4p-2, nato il 23/12 da `m4p1-pesante`), `m4p3-arte` (il pezzo 4p-3, nato il 24/12 da `main`), `m4b2-verniciare` (il pezzo 4b-2, nato il 25/12 da `m4p3-arte`), `m4p3-generatore` e `m4p3-preparazione` (superati, tutto è in `m4p3-arte`), `archivio/m3c-fascicoli`, e i rami delle parti chiuse `m1-setup`, `m2a-core`, `m2b-compat`, `m3-telaio`, `m3b-entrare-uscire`, `m3c-giocarci`, `m3d-braccio`. Si tengono finché una checklist PC li usa per i jar della CI.

## Ramo d'archivio `archivio/m3c-fascicoli`

- Non si unisce mai a `main`. Si legge dal server (`trappole.md`). Cartelle in `docs/archivio/`:
  - `m3c-fascicoli/`: il lavoro di direzione della 3c (`stato-del-codice.md`, sei fascicoli di fatti in `verifica/`, quattro esami in `esame/`, `direzione-decisioni.md`), in inglese;
  - `m3c1-esecuzione/`, `m3c2-esecuzione/`, `m3d-esecuzione/`, `m4a1-esecuzione/`, `m4c-esecuzione/`, `m4d-esecuzione/` (la stazione), `m4d-grafica-esecuzione/` (schermata, HUD, vignetta), `m4a2-esecuzione/`, `m4d-luci-esecuzione/` (le luci della tuta), `m4b1-esecuzione/`, `m4p1-esecuzione/`, `m4p2-esecuzione/`, `m4p3-esecuzione/`, `m4b2-esecuzione/`.
- In ogni fascicolo: `LEGGIMI.md`, `progress.md` (righe Ruling e "minor (deferred)"), brief, rapporti e revisioni dei task, i file `final-*`.
- Di M1, M2, 3a e 3b sul ramo non c'è niente: le loro carte stavano solo nel blocco appunti, e non ci sono più (cercate il 24/12; il disco è nuovo dal 16/12).

## Fuori dal repo (non durevole)

Il solo posto che dura è la cartella `exosuits` del Drive del proprietario, per i file che passa lui (`regole.md`, 24/12). Il resto di questo elenco sparisce con la macchina.

- `.superpowers/sdd/<piano>/`: la cartella del registro della parte in corso, ignorata da git.
- Nel blocco appunti:
  - `<scratchpad>/upload-pesante/`, lo zip dell'exoframe pesante: `parti/` (i tre zip) ed `estratto/` (modelli, texture, glowmask, `docs/`, `anteprime/`, `strumenti/`; dati non fidati). Il primo era andato perso con la macchina di prima (disco nuovo il 16/12, notato il 22/12, cercato invano fino al 24/12), insieme alle copie della mod in cui l'11/12 il modello vero era stato provato nel client. **Il proprietario l'ha ripassato il 24/12**: ora l'originale che dura è nella cartella `exosuits` del suo Drive, in tre parti (`exoframe-pesante-1-modello-e-script.zip`, `-2-anteprime.zip`, `-3-anteprime.zip`, da estrarre nella stessa cartella), con le impronte in design del pesante §4.6. Dice di averlo provato lo stesso giorno: `genera.py` rifà identici modello e texture, `verifica.py` e `controlla_giunzioni.py` passano (da rifare all'inizio della 4p-3, dopo aver letto gli script). `strumenti/originali/` e otto delle anteprime hanno materiale di terzi e non entrano mai nel repo (ricognizione del 10/12, §1.4 e §1.5). Nel repo restano le anteprime dell'11/12 (`docs/superpowers/specs/anteprime/2026-12-11-pesante/`);
  - `<scratchpad>/registro-4p1-copia/`, `registro-4p2-copia/`, `registro-4p3-copia/`, `registro-4b2-copia/`, `registro-4e1-copia/` e `registro-4e2-copia/`, le cartelle dei registri della 4p-1, della 4p-2, della 4p-3, della 4b-2, della 4e-1 e della 4e-2 (le stesse carte, ripulite, sono sul ramo d'archivio; gli script dell'ultima, il giocatore finto, il giocatore singolo con l'audio e il video in `docs/archivio/strumenti-di-lavoro/`);
  - non ci sono più, dal disco nuovo del 16/12: le note di direzione del 15-26/11, gli script della fase finale della 3c e della verifica della 4c, le immagini di riferimento con i ritagli dei piedi, il video e il modello semplice mandati al proprietario il 16 e il 17/11, le prove dei primi giorni.
- Il clone della mod precedente, in sola lettura, sta in `/home/user/` accanto al repo.
- Il promemoria fuori dal repo, in `/home/user`, non c'è più (guardato il 24/12). Il suo posto l'ha preso il file di istruzioni alla radice del repo, che l'ambiente carica da solo e manda a questa cartella; con lui si è persa la legenda dei nomi neutri.

## Storia delle parti

| Parte | Su `main` | Data | Fascicoli |
|---|---|---|---|
| M1 impianto | `4cf1411` | 13/11 | perse il 16/12 |
| M2a core | `81731dc` | 13/11 | perse il 16/12 |
| M2b compat | `9660c87` | 13/11 | perse il 16/12 |
| 3a vedere il telaio | `a934811` | 13/11 | perse il 16/12 |
| 3b entrare e uscire | `2e35aa6` | 15/11 | perse il 16/12 |
| 3c-1 consumare | `aef637d` | 16/11 | `m3c1-esecuzione` (`6c33b18`) |
| 3c-2 ricaricare | `e064c9e` | 16/11 | `m3c2-esecuzione` (`27c4ee6`) |
| 3d il braccio in prima persona | `b82a8da` | 17/11 | `m3d-esecuzione` (`b005cfa`) |
| 4a-1 il banco | `f6da189` | 20/11 | `m4a1-esecuzione` (`0c5ec2e`, ripulito in `f5e5e77`) |
| 4c l'HUD | `ef53e6f` | 26/11 | `m4c-esecuzione` (`4e0514d`) |
| 4d la stazione A, "Officina" | `e90e46d` | 27/11 | `m4d-esecuzione` (`9993cad`) |
| 4d schermata, HUD e vignetta | `f5b3ac8` | 27/11 | `m4d-grafica-esecuzione` (`7f93415`) |
| 4a-2 il banco al lavoro | `3133512` | 27/11 | `m4a2-esecuzione` (`478b590`) |
| 4d le luci della tuta | `dcbd1f4` | 4/12 | `m4d-luci-esecuzione` (`9c5ff39`) |
| 4b-1 riparare | `a8d1235` | 11/12 | `m4b1-esecuzione` (`3ec0454`) |
| 4p-1, prima metà (il pesante: corporatura, tipo, grandezza, entrare, uscire, morire, raccogliere) | `8594e14` | 18/12 | con la seconda metà |
| 4p-1, seconda metà (il segnaposto intero, il pilota, l'oggetto e il braccio, la testa, la portata, il percorso nel client vero, la checklist) | `383a0e4` | 22/12 | `docs/archivio/m4p1-esecuzione/` (`76ba73b`) |
| 4p-2 (fabbricarlo, la stazione, le tre regole per tre, le luci spente, niente zoom, i rientri) | `465d185` | 24/12 | `docs/archivio/m4p2-esecuzione/` (`bc13234`) |
| 4p-3 (la grafica vera del pesante, gli occhi rossi, la telecamera a 6 blocchi, il pilota accovacciato, i secchi su 1.20.1) | `ee948df` | 25/12 | `docs/archivio/m4p3-esecuzione/` (`a7b279c`) |
| 4b-2 (verniciare alla stazione, il colore in prova, i tre preset, "Max: N") | `9e1bc38` | 25/12 | `docs/archivio/m4b2-esecuzione/` (`92f3048`) |
| 4e-1 (il primo istante dell'ingresso e dell'uscita, le mani, smontare da dentro, l'arrivo accanto a un muro, il velo della stazione) | `83ef076` | 1/1/2027 | `docs/archivio/m4e1-esecuzione/` (`4318599`) |
| 4e-2 (la tuta che si apre e si richiude addosso a chi entra, il colpo di chiusura, l'ingresso in un pacco solo) | `50b983d` | 1/1/2027 | `docs/archivio/m4e2-esecuzione/` (`f566c3c`) |

- La data è quella dell'arrivo su `main` (reflog di `main` e di `origin/main`); il commit della 3b è del 14/11. Il lavoro di direzione della 3c è in `m3c-fascicoli` (`44bd1e7`, 15/11).

## Che cosa aspetta il proprietario

- **Domande del design M4 §9**, ognuna col valore "intanto" che il lavoro segue. Le 8, 9 e 11 hanno avuto risposta il 27/11, tutte le altre il 18/12 (in grassetto in §9; le undici del pesante in design del pesante §3.12). Erano aperte:
  - 1 riparazione del Rottame, 2 ricetta del kit, 3 costo della verniciatura, 4 costo di un preset, 7 ricetta della stazione;
  - 5 effetto di rinforzato, 6 secondo colore delle gambe, 10 vignetta, 12 vetro della visiera acceso, 13 luci senza energia.
  - La 12 e la 13 hanno avuto risposta il 18/12: il vetro resta acceso con le luci; le luci si spengono senza cella o a 0 RE, fatto con la 4p-2 per i due telai (design del pesante §12.8).
- **Dove la stazione mostra i suoi messaggi**: nella riga dei costi della schermata, per circa 3 s, dalla 4b-1 (design M4 §19.3). È la domanda 14 di §9: con la risposta del 18/12 resta così.
- **Domande più vecchie**: design M3 §8 (punti 3-12) e in fondo alle checklist (`m3b` §7, `m3c` §22, `m3d` §5, `m4a1` §6, `m4a` §7, `m4c` §6).
  - Fra queste il clic destro tenuto sul caricatore (domanda 13 di `m3c-giocarci.md`, passo 113): nessuna correzione finché non risponde.
- **Gli strati del gioco base sopra o sotto HUD e vignetta** (ruling R20 della 4c): su NeoForge 1.21.1 stanno sopra, su Fabric 1.21.1 e su 1.20.1 l'HUD li copre. Il design la tiene come differenza voluta (M4 §10 e §14); la guarda la prova sul PC.
- **Esiti delle checklist PC**: da M1 in poi non ne è arrivato nessuno. Dal 18/12 c'è anche `m4p1-pesante-dentro-e-fuori.md`, dal 22/12 per tutta la 4p-1 (i jar della CI di `main` a `383a0e4`); dal 24/12 `m4p2-pesante-banco-e-stazione.md`, per la 4p-2 (i jar della CI di `main` a `465d185`); dal 25/12 `m4p3-grafica-pesante.md`, per la 4p-3 (i jar della CI di `main` a `ee948df`), e `m4b-riparare-verniciare.md`, per tutta la 4b (i jar della CI di `main` a `9e1bc38`): 52 passi, i nuovi dal 26; dall'1/1/2027 `m4e-animazioni.md`, per tutta la 4e (i jar della CI di `main` a `50b983d`): 17 passi, il più importante è il 15, con un secondo giocatore, e quattro domande (le mani che scendono, il colpo di braccio che non c'è più, quale colpo di chiusura, la velocità dell'apertura: design M4 §9, 17-20). Il colpo lo può scegliere anche dal video che gli è stato mandato l'1/1.
- **Pulizia dei documenti storici** e nome del file del documento iniziale (ruling R23 della 4c): la domanda al proprietario forse non è mai stata fatta. Finché non decide, i nomi restano (`regole.md`).
  - Il 4/12 su `main`: il suo nome in 8 documenti storici di `docs/superpowers/`; quello dell'assistente sul PC in 2 documenti storici e in testa a cinque checklist vecchie; due nomi di file (il documento iniziale e l'audit); il suo handle è anche il nome del pacchetto Java.
- **Domande della 3a** (13/11): se i piedi vanno bene, l'oscillazione degli arti, l'ingombro 0,8, i tubi di scarico, i vecchi commit non firmati (consigliato di lasciarli). Nelle fonti nessuna risposta. Quella sul colore secondario delle gambe è chiusa dal 18/12 (design M4 §9, domanda 6), fatta con la 4b-2.
- **Le quattro domande del 25/12** (fonte del modello del pesante, due disegni della stazione, ingresso animato, chi lavora per primo dal 31/12) hanno avuto risposta il 27/12: `regole.md`.
- **Un prezzo diverso sul pesante** lo può volere il proprietario: dipingere la tuta intera in due colori costa 12 tinte sul pesante e 10 sul telaio di oggi (design M4 §21.11).
- **Exoframe pesante**: la 4p-1 (22/12), la 4p-2 (24/12) e la 4p-3 (25/12, la grafica vera con gli occhi rossi, approvata il 24/12: `regole.md`) sono su `main`; i riporti per dopo nel suo design, §15. Dopo è venuta la 4b-2, su `main` dal 25/12.
  - L'usura l'ha scelta il 24/12 alle 20:11 UTC ("Rotto A"): la grafica è approvata in tutti e quattro gli stati.
  - **La fonte del modello**: chiusa il 27/12, non si cita (`regole.md`, "Asset"; design del pesante §3.11).
- **L'ordine dopo la 4d**, deciso a fine 4d con la regola del 19/11 (`regole.md`): prima la 4b; poi la 4e, dietro il suo spike (dal 25/12 è in due pezzi, e solo il secondo aspetta lo spike e il sì: design M4 §23.1); l'exoframe pesante dopo la M4. Confermato dal proprietario il 4/12 alle 11:54 UTC ("Tieni l'ordine"), cambiato il 10/12 ("Anticipalo", `regole.md`): dopo la 4b-1 l'exoframe pesante, poi la 4b-2 e la 4e. Dall'1/1/2027 ci sono tutte: la milestone 4 è finita, e dopo viene la 5.
- **Soglia dei fotogrammi** (design M4 §16, decisione 6): se la checklist della 4d trova, con venti telai, un calo di almeno un quinto rispetto ai jar della parte prima, il filtro dei cubi diventa il primo task della parte dopo.

## Rinvii già scritti

- Design M4 §17: le facce della giuntura della stazione senza cullface (`tools/art/bench.py`, a M5 o alla prima parte che cambia quel generatore), `findInRepository` doppio fra `GuiMapTest` e `SuitScaleTest`.
- Solo nell'archivio (`m4d-grafica-esecuzione/anteprime-report.md`, "Concerns" punto 2): con la soglia di prima (0,45) il magenta `C74EBD` e il viola `8932B8` della tavolozza contavano come magenta per `arm_measure.sh`. Fatto nella 4b-2 (`be227fd`): la soglia è 0,30, le sedici tinte ne sono fuori, e i controlli sulle corse archiviate della 4p-3 restano verdi.
- Per la 4b: l'icona del kit la scrive `gui.py --kit`, e `check_art.sh` la confronta dalla 4b-1. Nello sfondo sono cotti solo i cinque riquadri di `GuiMapTest.BACKGROUND_ONLY`; il riquadro del materiale, "Repair", "All" e la riga dei costi li disegna il codice.
