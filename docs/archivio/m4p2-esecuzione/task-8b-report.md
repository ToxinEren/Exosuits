# Task 8b, la visuale del pesante (con la correzione A1): rapporto

Ramo `m4p2-banco`, base `216ee81`. Prove citate: `task-8b-prove/`. Cartelle delle esecuzioni:
`<scratchpad>/m4p2/t8b/`.

Stato: FINITO.

| Commit | Che cosa |
|---|---|
| `1cfced5` | A1, `build: nel mondo dei test di Forge 1.20.1 non nascono creature` |
| `5b2eec3` | Task 8b, `fix: nel pesante la lentezza della tuta non stringe piu' la visuale` |

In due righe: nel pesante la visuale e' quella di un giocatore senza tuta da fermo, camminando e a cella vuota, e si
allarga di corsa; il telaio di oggi stringe come prima. Visto nel client vero sulle quattro varianti. Le cose da sapere
sono in §7.

## 1. A1, il mondo dei test di Forge 1.20.1 (commit `1cfced5`)

`build.gradle.kts`, task `cleanGameTestWorld`: la quarta chiave `generator-settings`, con gli strati di sempre e il bioma
`minecraft:the_void`. La forma proposta dalla revisione regge cosi' com'era. Prove in `a1-mondo-forge120.txt`:

| Prova | Esito |
|---|---|
| 1. prima, una corsa sulla testa di partenza | 312 passati; `[main/ERROR] ... No key layers in MapLike[{}]` c'e'; bioma `minecraft:plains` |
| 2. dopo, `bash tools/run_gametests.sh 1.20.1-forge` due volte | `OK 1.20.1-forge: 312 ...` tutte e due; nessuna riga `No key layers` ne' `Unknown biome` |
| 3. `level.dat` dopo ognuna | seme 0, strutture 0, `minecraft:flat`, bedrock 1, dirt 2, grass_block 1, bioma `minecraft:the_void` |
| 4. che cosa nasce nel vuoto | `data/minecraft/worldgen/biome/the_void.json` in `~/.gradle/caches/fabric-loom/1.20.1/forge/1.20.1-47.4.29/client-extra.jar`: gli otto elenchi di `spawners` vuoti, `has_precipitation` falso |
| 5. `:1.20.1-fabric:cleanGameTestWorld :1.21.1-neoforge:cleanGameTestWorld` | i `server.properties` delle altre varianti non cambiano (somma e ora); se mancano non li crea |

In piu':

- le chiavi interne servono tutte e due, provato con due corse: senza `biome` c'e' `Unknown biome, defaulting to plains`,
  senza `layers` c'e' `No key layers`, e in tutti e due i casi il mondo torna in pianura;
- la piattaforma di pietra del vuoto non c'e' (letti i blocchi salvati attorno all'origine);
- fra le righe WARN ed ERROR di prima e di dopo cambia solo `No key layers`;
- i quattro jar sono identici.

Testi: cambia solo il commento sopra il task. Restano vere, e non toccate, la `description`, la voce di `docs/compat.md`
(parla del terreno, che e' lo stesso), `tools/run_gametests.sh` (non descrive il mondo) e la riga su `No key layers` di
`tools/client/README.md` (e' il server di `client_shot.sh`, un altro).

## 2. Task 8b, che cosa c'e' (commit `5b2eec3`)

- **`mixin/client/AbstractClientPlayerFovMixin`**, uguale sulle quattro varianti, nella sezione `client` delle due
  configurazioni comuni: prende il valore appena il gioco lo ha moltiplicato per (velocita' / cammino + 1) / 2 e lo passa
  a `SuitFov.onSpeedApplied`. Bersaglio ricontrollato con javap prima di usarlo (`javap-visuale.txt`): nei quattro jar la
  terza scrittura del primo float locale e' il passo della velocita'.
- **`client/SuitFov`**: la formula di design §12.7. Non lancia mai: un errore va nel log una volta per avvio, e resta il
  valore del gioco. Senza torso toglie comunque la lentezza rimasta.
- **`BuildLook.slownessNarrowsView`**: vero nel telaio di oggi, falso nel pesante. In `SuitFov` nessun `if` sul nome di
  una corporatura.
- **`FrameAttributes.speedChange(player)`**: l'importo di `frame_speed`, 0 se non c'e'.
- **`AimLog`**: la terza riga, `View fov=<valore>`.
- **`m4p1_shots.sh`**: il passo *visuale* in fondo alla C (circa 8 s) e il controllo `visuale`.
- **`check_jars.sh` (e2)**: cinque classi ammesse, con i nomi del bersaglio nuovo per loader.
- **Testi**: `docs/compat.md`, `tools/client/README.md`, le testate di `m4p1_shots.sh`, `client_shot.sh` e
  `shot.init.gradle`.

## 3. Rosso e verde

| Prova | Rosso | Verde |
|---|---|---|
| JUnit, prima del codice (`:1.21.1-neoforge:compileTestJava`) | 8 errori, solo i tre nomi che mancavano | |
| JUnit sui valori, con i nomi nuovi che fanno come il gioco di oggi (`:1.21.1-neoforge:test`) | 501 test, 4 falliti: `View fov=0,9250` con la lingua italiana, il pesante che stringe, 0,775 invece di 1, 0,8525 invece di 1,1 | 501 su ognuna delle quattro |
| la guardia di `withoutSuit` tolta per prova | `walking speed 0 ==> expected: <0.775> but was: <NaN>` | rimessa, passa |
| in mondo, `speedChange` che da' sempre 0 (`run_gametests.sh 1.21.1-fabric 1.20.1-fabric`) | cade solo `heavy_modifiers_are_three_times_todays`: `speedChange 0.0 with six pieces and 5 000 RE, expected -0.45` | 312 su tutte e due |
| `check_jars.sh` sui jar nuovi | quello di prima rifiuta la quinta classe nei quattro jar; quello nuovo rifiuta la voce tolta, i nomi Mojang nei jar Fabric 1.20.1 e Forge, e la classe che manca | `OK jars` |

I rossi erano attesi: i nomi non c'erano, e poi il codice faceva ancora il conto del gioco. Prove: `junit.txt`,
`speedchange-in-mondo.txt`, `check-jars-visuale.txt`.

## 4. Nel client vero

| Esecuzione | Righe `View` | Esito |
|---|---|---|
| `m4p1_shots.sh 1.21.1-neoforge`, intera: A 195 s, B 89 s, C 155 s, 466 s in tutto | `1.0000 0.9250 1.0000` | `OK`, sedici controlli `ok`, i tre `log-check.txt` vuoti |
| sequenza breve su 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric (85-111 s l'una) | `1.0000 0.9250 1.0000` su tutte e tre | uscita 0, `log-check.txt` vuoto |
| **il rosso**: il pesante che stringe, sequenza breve su 1.21.1-neoforge | `1.0000 0.7750 0.5825 1.0000 0.9250 1.0000` | |
| **il rosso** nella sequenza intera | le stesse sei | `FAIL`: di sedici controlli cade solo `visuale` |
| otto entrate e uscite dal pesante, codice giusto | `1.0000`, una riga sola | |
| le stesse senza la regola "senza torso" | `1.0000 0.7750 1.0000 0.7750 1.0000` | la visuale scatta in 2 uscite su 8 |
| di corsa, su 1.20.1-fabric (in piu', non chiesta) | pesante `1.1500`, telaio di oggi `1.0525` | |
| l'aggancio su un punto che non c'e', su 1.21.1-neoforge e 1.20.1-fabric (in piu', non chiesta) | | il client si ferma prima del menu: `Critical injection failure ... (0/1) succeeded` |

`visuale` rifiuta anche, su copie della cartella buona: nessuna riga, il telaio di oggi che non stringe, un salto uscendo
dal pesante, un valore che non e' un numero. Ogni difetto messo per prova e' stato tolto, con la somma del file uguale a
prima. Prove: `m4p1-1.21.1-neoforge.txt`, `visuale-tre-varianti-e-corsa.txt`, `rosso-visuale.txt`,
`uscite-senza-torso.txt`, `visuale-copie.txt`, `aggancio-mancante.txt`.

## 5. Comandi di fine task (`fine-task.txt`)

| Comando | Esito |
|---|---|
| `build` e `collectJar` delle quattro varianti | `BUILD SUCCESSFUL` |
| JUnit per variante | 501, 501, 501, 501 |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| `arm_measure.sh`, `client_shot.sh`, `measure_lib.sh` con `--selftest` | `OK arm_measure`, `OK passi`, `OK measure_lib` |
| `run_gametests.sh` | `OK 1.20.1-forge: 312 ...`, `OK 1.20.1-fabric: 312 ...`, `OK 1.21.1-fabric: 312 ...`, `OK 1.21.1-neoforge: 312 ...` |
| `git diff main` sull'elenco dei log e sulle configurazioni dei mixin | solo la voce nuova in `client`, una per ciascuna delle due configurazioni comuni |

## 6. File cambiati

- **Nuovi**: `client/SuitFov.java`, `mixin/client/AbstractClientPlayerFovMixin.java`, `client/SuitFovTest.java`.
- **Codice**: `client/BuildLook.java`, `client/AimLog.java`, `compat/FrameAttributes.java`,
  `compat/impl/FrameAttributesImpl.java`, `gametest/EnergyGameTests.java`, le due `redstone_exoframes.mixins.json`.
- **Test**: `AimLogTest`, `BuildLookTest`, `PilotPoseTest`.
- **Strumenti e testi**: `tools/check_jars.sh`, `tools/client/m4p1_shots.sh`, `tools/client/client_shot.sh`,
  `tools/client/shot.init.gradle`, `tools/client/README.md`, `docs/compat.md`.

**Rilettura del diff.** Corretti prima del commit: la testata di `m4p1_shots.sh` dava al salto in uscita il valore della
cella carica, ma li' il pesante si toglie a 0 RE; `client_shot.sh` diceva "sempre" 1.0000 con la vista piatta, ma il
cannocchiale stringe anche li'. Le righe oltre i 120 caratteri rimaste nei file toccati c'erano gia'.

## 7. Da sapere

1. **`PilotPoseTest.java` non era nell'elenco dei file.** Costruisce un `BuildLook` a mano, e senza l'argomento nuovo non
   compila. E' cambiato solo quello.
2. **`visuale` puo' non vedere un salto uscendo dal pesante.** La C esce dal pesante una volta sola, e senza la regola il
   salto c'e' in 2 uscite su 8. Per il resto (il pesante che stringe, a cella carica o vuota) il controllo e' sicuro.
   Otto entrate e uscite in piu' nella C, circa 3 s l'una, lo vedrebbero circa nove volte su dieci [calcolo, con 2 su
   8]: non le ho aggiunte, perche' il piano fissa la sequenza.
3. **Il telaio di oggi di corsa misura 1,0525**, non 1,0600 come calcolato nell'incarico. Il design e' giusto: 70 gradi per
   1,0525 fa i suoi 74.
4. **La sequenza intera e' girata solo su 1.21.1-neoforge**, come chiede il piano; sulle altre tre quella breve.
5. **Le cartelle di `m4p1_shots.sh` fatte prima di questo commit** danno `KO visuale` con `M4P1_SOLO_CONTROLLI=1`: non
   hanno le righe `View`.
6. **Restano ai Task 10a e 10b** la riga 41 di `README.md` e la riga 48 di `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`: non nominano la visuale e dicono che i controlli di `m4p1_shots.sh` sono quattordici. Erano gia' quindici,
   con `bordo`, e ora sono sedici.
7. **Il grafo del codice e' indietro**: mancano `SuitFov`, `AbstractClientPlayerFovMixin`, `SuitFovTest`, `speedChange` e
   `AimLog.view`.
