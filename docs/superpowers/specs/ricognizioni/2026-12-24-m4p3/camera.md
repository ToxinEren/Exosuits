# La telecamera in terza persona più lontana per il pesante

Domanda 9 di §3.12 del design del pesante, "spike 6" di §5.6. Letto sul checkout a `2955447` (ramo `m4p2-banco`, 24/12/2026): i numeri di riga sono di quel commit. "Design" senza altro è `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`.

Segni: **[letto]** file e riga; **[bytecode]** `javap -c -p` sui quattro jar con i nomi leggibili; **[misurato]** con il comando; **[calcolato]** con il conto o lo script (§9); **[dedotto]**.

## 0. In breve

| Domanda | Risposta |
|---|---|
| Dove si decide | `Camera.setup`, che passa 4 blocchi a `Camera.getMaxZoom`; i raggi la accorciano contro i blocchi. 4 su 1.20.1, 4 · scala su 1.21.1, e su NeoForge un evento in mezzo |
| Come si allunga | Un `@ModifyArg` sull'argomento di `getMaxZoom`: lo stesso punto nei quattro jar. Il tipo cambia con la versione (`double` su 1.20.1, `float` su 1.21.1), quindi due classi sottili, una per versione, come `PlayerSize120Mixin` e `PlayerSize121Mixin`. **Non serve un aggancio per loader, né l'evento di NeoForge** |
| Quanto | **6 blocchi**, cioè per 1,5 la distanza che il gioco chiede. Il pesante è **alto** sullo schermo quanto il telaio di oggi in gioco, 318 e 316 pixel su 540; con la grafica vera ne copre però circa metà della superficie (8,3 % dello schermo contro 15,8 %) |
| Chi decide | L'entità che la telecamera segue: se è un giocatore con il torso del pesante nello slot del petto, per 1,5; ogni altra, la distanza del gioco |
| Ammorbidire il salto | No |
| Prove | `SuitCameraTest`, `BuildLookTest`, una riga `Camera dist=` in `AimLog`, un controllo `telecamera` nell'esecuzione C di `m4p1_shots.sh` |
| Quando | Dentro la 4p-3, in un commit suo, prima delle misure. Da sola, dopo, costerebbe altre 48 sequenze nel client vero |

Ostacoli trovati: nessuno.

## 1. Che cosa fanno il gioco e i loader

### 1.1 Dove nasce la distanza [bytecode]

`net.minecraft.client.Camera.setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V`, stesso descrittore nei quattro jar. Mette da parte l'entità e "staccata" (offset 12 e 17), si porta agli occhi (piedi interpolati più l'altezza degli occhi ammorbidita), gira la vista (di fronte: imbardata + 180, inclinazione cambiata di segno), e **solo in terza persona** si allontana:

| | 1.20.1-forge e 1.20.1-fabric | 1.21.1-fabric | 1.21.1-neoforge |
|---|---|---|---|
| Costante | `ldc2_w 4.0d` (124) | `ldc 4.0f` (154) | `ldc 4.0f` (204) |
| Prima dei raggi | nulla | per `LivingEntity.getScale()F` (143), 1 se l'entità non è vivente | `ClientHooks.getDetachedCameraDistance(Lnet/minecraft/client/Camera;ZFF)F` (206), **poi** per la scala (211) |
| Raggi | `getMaxZoom:(D)D` (127) | `getMaxZoom:(F)F` (159) | `getMaxZoom:(F)F` (212) |
| Spostamento | `move:(DDD)V` (133) | `move:(FFF)V` (165) | `move:(FFF)V` (218) |

- `getMaxZoom` è privato e `setup` è il suo solo chiamante, una volta sola. `move` e `setPosition(Vec3)` sono protetti. `getEntity()`, `isDetached()`, `getPosition()` e `getLookVector()` sono pubblici nelle due versioni.
- `setup` lo chiama solo `GameRenderer.renderLevel`, una volta per fotogramma, con `Minecraft.getCameraEntity()` (o il giocatore, se manca).
- L'attributo della scala di 1.21.1 la mod non lo usa: nessun `getScale` in `src/main/java` [misurato: `grep -rn getScale src/main/java`]. Con un attributo di 2,75 il gioco metterebbe la telecamera a 11 blocchi.

### 1.2 I raggi che la accorciano [bytecode]

`getMaxZoom` lancia otto raggi, dagli occhi spostati di ±0,1 sui tre assi, all'indietro per la distanza chiesta. `ClipContext` con `Block.VISUAL`, `Fluid.NONE` e l'entità seguita. Ogni urto più vicino della distanza corrente (misurata dagli occhi) la accorcia, anche per i raggi dopo. Lo scarto di 0,1 non segue la scala. Il corpo è identico fra i loader della stessa versione; fra le due versioni la logica è la stessa, con `float` al posto di `double`.

- Contano **solo i blocchi**, non le entità: la telecamera può finire dentro un telaio piazzato.
- Nessun ammorbidimento e nessun minimo.
- La telecamera **passa attraverso** vetro, lastre di vetro, sbarre di ferro e neve soffice, che hanno la forma visiva vuota.

### 1.3 Che cosa si muove intorno [bytecode]

- `Camera.tick` porta l'altezza degli occhi verso quella dell'entità di metà dello scarto a tick; la distanza invece cambia di colpo.
- Il campo visivo segue "FOV Effects" anche in terza persona: `GameRenderer.getFov` non guarda il tipo di telecamera. L'opzione vale 100 % per predefinito (`Options.fovEffectScale`, `dconst_1`). Quindi in gioco il telaio di oggi si vede a 70 · 0,925 = 64,75 gradi e il pesante a 70 (§12.7).
- Il mirino si disegna solo in prima persona, e la mira parte dagli occhi, non dalla telecamera: mirare e scavare non cambiano.
- F5 funziona anche da spettatore: il tasto si legge prima di ogni controllo sulla modalità.

### 1.4 Che cosa aggiungono i loader

| | Distanza | Altro |
|---|---|---|
| NeoForge 1.21.1 | `net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent` (`getCamera()`, `isCameraFlipped()`, `getEntityScalingFactor()`, `getDistance()`, `setDistance(F)`), su `NeoForge.EVENT_BUS`, a ogni fotogramma in terza persona. La distanza è quella prima della scala [bytecode] | |
| Forge 1.20.1 | **nulla** [bytecode] | `ViewportEvent.ComputeCameraAngles`, solo angoli, dopo `setup` |
| Fabric API, nelle due versioni | **nulla**, né eventi né mixin sulla telecamera [misurato: `scanlibs.py`] | |
| Architectury e GeckoLib, nei quattro jar | **nulla**: GeckoLib la telecamera la legge soltanto [misurato: `scanlibs.py`] | |

### 1.5 Nomi nei jar di produzione

| | Classe | `setup` | `getMaxZoom` |
|---|---|---|---|
| Fabric, nelle due versioni | `net/minecraft/class_4184` | `method_19321` | `method_19318`, `(D)D` su 1.20.1 e `(F)F` su 1.21.1 |
| Forge 1.20.1 | nome Mojang | `m_90575_` | `m_90566_` |
| NeoForge 1.21.1 | nome Mojang | `setup` | `getMaxZoom` |

[letto: le tabelle dei nomi di Loom]

### 1.6 Che cosa cambia insieme alla distanza

| | 4 | 6 | 6,67 | |
|---|---|---|---|---|
| Volume dei propri suoni, guardando dritto (l'orecchio è la telecamera, il suono nasce ai piedi di chi gioca, raggio 16, attenuazione lineare) | 0,63 | 0,53 | 0,50 | −1,4 dB a 6, −2,0 a 6,67 [bytecode: `LocalPlayer.playSound` passa la posizione del giocatore; calcolato: 1 − d/16, con d = √(distanza² + 4,455²) = 5,99, 7,47 e 8,02] |
| Nebbia della cecità sulla schiena del pesante (da 1,25 a 5 blocchi dalla telecamera) | 51 % | **100 %** | 100 % | da circa 5,8 blocchi in poi, con la cecità, il proprio pesante in terza persona è tutto nero [bytecode, calcolato] |

## 2. L'aggancio

### 2.1 La proposta

Due classi, senza direttive, con la priorità predefinita, nella sezione `client` della configurazione comune della loro versione. Su 1.20.1:

```java
@Mixin(Camera.class)
abstract class CameraDistance120Mixin {
    @ModifyArg(
            method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"))
    private double exoframes$cameraDistance(double distance) {
        return SuitCamera.onDistance(((Camera) (Object) this).getEntity(), distance);
    }
}
```

`CameraDistance121Mixin` è uguale con `getMaxZoom(F)F`, `float` e un cast a `float` sul risultato. La logica sta in una classe comune, `client/SuitCamera`, sul modello di `client/SuitFov`:

- `onDistance(Entity, double)`: se l'entità è un `Player`, `forBuild(SuitSize.build(player), distance)`, altrimenti `distance`. Non lancia: una `RuntimeException` va nel log una volta e resta il valore del gioco.
- `forBuild(Optional<FrameBuild>, double)`: funzione pura, `distance` per `BuildLook.of(build).cameraFactor()`; senza torso `distance`.
- Un campo nuovo in `client/BuildLook`, `cameraFactor`: 1 in `STANDARD`, 1,5 in `HEAVY`. È un numero del solo disegno, quindi non va in `FrameBuild`. Vale per le due viste di F5, che nel gioco hanno la stessa distanza.

**Non scrivere `index` nell'annotazione.** Senza, Mixin cerca l'unico argomento del tipo giusto e lo trova anche quando un'altra mod ha sostituito la chiamata; con `index = 0` su Mixin 0.8.5, quello di Forge, in quel caso fallirebbe [bytecode di `ModifyArgInjector`].

`setup` ha già messo da parte l'entità quando arriva a `getMaxZoom` (offset 12), quindi `getEntity()` è quella giusta [bytecode].

**Moltiplicare, non fissare 6.** Così la distanza segue la scala di 1.21.1, l'evento di NeoForge e ciò che chiede un'altra mod, e i raggi del gioco lavorano dopo, sulla distanza nuova. Un "almeno 6" darebbe la distanza sbagliata a un giocatore rimpicciolito con l'attributo.

### 2.2 Le alternative

| Strada | Perché no |
|---|---|
| Evento su NeoForge, mixin altrove (design §3.4, §5.6) | Tre pezzi invece di due: l'ascoltatore, un mixin solo per 1.21.1-fabric e uno per 1.20.1. Sono "due strade per la stessa regola", scartate per la visuale (§12.7) |
| Una classe sola per le quattro varianti | Il tipo dell'argomento cambia. Le direttive fuori da `compat/impl/` e `platform/` le rifiuta `tools/check_sources.sh` (regole 2 e 6). Due agganci nella stessa classe, uno dei quali a vuoto, farebbero stampare a `remapJar` "Cannot remap", il messaggio di un bersaglio sbagliato vero (`build.gradle.kts:208-211`) |
| `@Inject` in coda a `setup` che rifà i raggi e chiama `setPosition` | È la sola classe davvero comune, ma copia una ventina di righe del gioco. Ripiego se il resto non andasse |
| `@ModifyConstant` sul 4 | Due mod con lo stesso aggancio si escludono, e il nostro può essere quello scartato: provato sulla portata (`docs/compat.md`, "Limiti noti") |
| `@Redirect` su `getMaxZoom` | Esclusivo anche lui |
| `@ModifyExpressionValue` | Vuole MixinExtras, che Forge 47.4.29 non porta [letto: `version.json` dell'installatore, solo `org.spongepowered:mixin:0.8.5`] |
| `@ModifyArgs` | Firma comune, ma genera una classe a esecuzione, mai provata su Forge |

### 2.3 Accanto a un'altra mod che cambia la stessa distanza

Le prime quattro righe sono dedotte dal bytecode di Mixin 0.8.5 e 0.8.7, non provate; il concatenarsi degli agganci è provato sulla portata (`docs/compat.md`, "Limiti noti").

| L'altra mod | Che cosa succede |
|---|---|
| `@ModifyArg` sulla stessa chiamata | Tutti e due, in fila: ognuno riceve il valore del precedente. Se l'altra fissa un numero e passa dopo, vince il suo; se passa prima, il pesante sta a 1,5 volte quel numero |
| `@ModifyConstant` sul 4, o l'evento di NeoForge | Prima il suo valore, poi per 1,5 |
| `@Redirect` su `getMaxZoom` | Riceve la distanza già moltiplicata |
| Sposta la telecamera dopo `setup` | Vince lei |
| Riscrive `setup` per intero | Il client si ferma all'avvio con un errore di mixin (`defaultRequire` 1): la politica della mod, da scrivere in "Limiti noti" accanto alle voci di `pick` e di `getFieldOfViewModifier` |

### 2.4 Le regole del design

- §1.4 [letto :43] ammette un mixin per la telecamera "solo se il proprietario la chiede, progettato allora", e l'ha chiesta il 18/12 (§3.12, :246). La stessa frase dice però che le differenze per versione "crescono solo della configurazione dei mixin solo di Fabric e della sua classe": qui cresce una coppia di classi per versione, quindi la frase va aggiornata.
- Una chiamata sola per aggancio, senza stato, un'uscita che non lancia, `defaultRequire` 1 (`docs/compat.md`, "Mixin").
- Né l'aggancio né i metodi chiamati portano il nome di un bersaglio: (e2) di `check_jars.sh` cerca i nomi in tutta la classe.

### 2.5 I file da toccare

| File | Che cosa |
|---|---|
| `mixin/client/CameraDistance120Mixin`, `CameraDistance121Mixin`, `client/SuitCamera`, `SuitCameraTest` | nuovi |
| `client/BuildLook`, `BuildLookTest`, `PilotPoseTest.java:224` | il campo nuovo (il test costruisce un `BuildLook` a mano) |
| `client/AimLog`, `AimLogTest` | la riga `Camera` |
| `build.gradle.kts:212-213` | la classe dell'altra versione fuori dalla compilazione, come per la grandezza |
| `src/main/resources-mc1.20.1/` e `-mc1.21.1/redstone_exoframes.mixins.json` | la sesta voce di `client` |
| `tools/check_jars.sh` (e2), da :115 | `CLIENT` a sei, con la classe della versione; `TARGETS`: `setup(` e `getMaxZoom(` su NeoForge, `m_90575_(` e `m_90566_(` su Forge, `method_19321(` e `method_19318(` su Fabric; `setup(` e `getMaxZoom(` in `MOJANG`; l'altra classe assente dal jar |
| `tools/client/m4p1_shots.sh`, `tools/client/README.md`, le righe di aiuto di `client_shot.sh:104-112` e `shot.init.gradle:7` | §5 |
| `docs/compat.md` | voce in "Mixin", "Configurazione" (da cinque a sei), nomi, bersagli verificati, "Limiti noti" |
| Design, checklist, `docs/memoria/` | §7 |

Per misura, la visuale del pesante, lo stesso tipo di lavoro, ha toccato 19 file, +360 e −77 righe [misurato: `git show --stat 5b2eec3`].

## 3. Il numero

### 3.1 I conti tornano con gli scatti

Proiezione della geometria (`exoframe_heavy.geo.json`, `exoframe.geo.json`) con la telecamera di §1.1, a 960x540:

| Scatto | Calcolato | Misurato |
|---|---|---|
| `indossato-pesante`, 36, da dietro, magenta | righe 215-522, alto 308 | 215-522, 308 [letto: `m4p1_shots.sh:355-361`] |
| `indossato-oggi`, stesso scatto | alto 231 | 231 |
| `pugno-retro`, 35, da dietro | riga 216, alto 312 | 216, 312 [misurato: `arm_measure.sh magenta` sugli scatti di riferimento] |
| `pugno-fronte`, −35, di fronte | dalla riga 216, fondo tagliato dal bordo | riga 215, fondo al bordo [misurato, idem] |
| `piazzato-pesante`, area della sagoma | 25 916 pixel | 25 818-25 822 [letto: README delle sequenze, `sagoma`] |

### 3.2 Quanto è alto, campo visivo 70 [calcolato: `proj.py`, `fovs.py`]

Il fuoco è 270 / tan 35° = 385,6 pixel. "Scatola" è l'ingombro (4,95 e 2,97 blocchi, occhi a 4,455 e 2,673); "disegnato" è il telaio armato, righe e altezza intera anche se esce dallo schermo. La riga in fondo allo schermo è la 539. Nelle prime due tabelle la geometria del pesante è quella del segnaposto; la terza lo rifà con la grafica vera, che ha lo stesso ingombro (design §4.5, :318): le righe cambiano al più di 3, la sagoma è circa un quinto più piccola.

**Da dietro.**

| | Scatola, incl. 0 | Disegnato, incl. 0 | Disegnato, incl. 15 | Disegnato, incl. 36 | Sagoma, incl. 0 |
|---|---|---|---|---|---|
| Oggi a 4, negli scatti (70 gradi) | 286 px, 53 % | 226-562, 337 | 226-516, 291 | 221-451, 231 | 13,3 % dello schermo |
| Oggi a 4, in gioco (64,75 gradi) | **316 px, 59 %** | 221-593, 373 | 221-542, 322 | 216-470, 255 | 15,8 % |
| Pesante a 4 | 477 px, 88 % | 223-782, 560 | 223-650, 428 | 215-522, 308 | 18,5 % |
| Pesante a 5 | 382 px, 71 % | 233-664, 432 | 233-581, 349 | 225-486, 262 | 13,2 % |
| **Pesante a 6** | **318 px, 59 %** | 239-590, 352 | 239-533, 295 | 232-459, 228 | 10,2 % |
| Pesante a 6,67 | 286 px, 53 % | 242-554, 313 | 242-509, 268 | 236-445, 210 | 8,8 % |
| Pesante a 7 | 273 px, 50 % | 244-539, 296 | 243-498, 256 | 237-438, 202 | 8,1 % |
| Pesante a 8 | 239 px, 44 % | 247-503, 257 | 247-471, 225 | 241-421, 181 | 6,1 % |

**Di fronte.**

| | Disegnato, incl. 0 | Disegnato, incl. 15 | Disegnato, incl. −35 | Sagoma, incl. 0 |
|---|---|---|---|---|
| Oggi a 4 (70 gradi) | 225-577, 353 | 223-616, 394 | 210-467, 258 | 13,5 % |
| Pesante a 4 | 218-818, 601 | 216-1053, 838 | 216-543, 328 | 19,2 % |
| Pesante a 5 | 230-685, 456 | 228-792, 565 | 227-503, 277 | 13,6 % |
| **Pesante a 6** | 237-604, 368 | 236-661, 426 | 235-473, 239 | 10,4 % |
| Pesante a 6,67 | 241-565, 325 | 240-605, 366 | 239-457, 219 | 9,0 % |
| Pesante a 7 | 242-549, 308 | 241-583, 343 | 240-450, 211 | 8,4 % |
| Pesante a 8 | 246-510, 265 | 245-530, 286 | 244-432, 189 | 6,4 % |

**Con la grafica vera** [calcolato: `fatti-b/s/telecamera.py`].

| | Da dietro, incl. 0 | incl. 15 | incl. 36 | Sagoma, incl. 0 | Di fronte, incl. 0 | incl. 15 | incl. −35 | Sagoma, incl. 0 |
|---|---|---|---|---|---|---|---|---|
| Pesante a 4 | 225-783, 559 | 225-651, 427 | 217-522, 306 | 15,2 % | 220-819, 600 | 219-1055, 837 | 218-543, 326 | 15,6 % |
| Pesante a 5 | 234-664, 431 | 234-582, 349 | 227-486, 260 | 10,9 % | 231-686, 456 | 230-793, 564 | 229-503, 275 | 11,1 % |
| **Pesante a 6** | 240-590, 351 | 240-534, 295 | 234-459, 226 | 8,3 % | 238-604, 367 | 237-662, 426 | 236-473, 238 | 8,6 % |
| Pesante a 6,67 | 243-555, 313 | 243-509, 267 | 238-445, 208 | 7,1 % | 241-566, 326 | 241-606, 366 | 239-457, 219 | 7,4 % |
| Pesante a 7 | 244-540, 297 | 244-498, 255 | 239-438, 200 | 6,6 % | 243-549, 307 | 242-583, 342 | 241-450, 210 | 6,9 % |
| Pesante a 8 | 247-503, 257 | 247-471, 225 | 243-422, 180 | 5,0 % | 246-510, 265 | 246-531, 286 | 245-432, 188 | 5,2 % |

A 4 blocchi e sguardo dritto si vedono 317 delle 560 righe del pesante: la metà di sopra.

### 3.3 A che distanza sembra grande come il telaio di oggi [calcolato: `equiv.py`]

| Misura uguale | Contro gli scatti (70 gradi) | Contro il gioco (64,75 gradi) |
|---|---|---|
| Scatola e occhi, guardando dritto | 6,67 (4 · 2,75 / 1,65, e vale a ogni inclinazione) | **6,04** |
| Riga dei piedi, da dietro a 0 / 15 / 36 | 6,51 / 6,46 / 6,36 | 5,96 / 5,80 / 5,56 |
| Altezza disegnata, da dietro a 0 / 15 / 36 | 6,23 / 6,09 / 5,90 | 5,70 / 5,47 / 5,18 |
| Larghezza disegnata, da dietro a 0 / 15 / 36 | 5,01 / 4,85 / 4,65 | 4,59 / 4,43 / 4,23 |
| Area della sagoma, da dietro a 0 / 15 / 36 | 4,97 / 5,09 / 4,95 | 4,44 / 4,42 / 4,39 |

Le righe sono calcolate sul segnaposto. Con la grafica vera l'altezza torna a 6,23 / 6,08 / 5,84 negli scatti e a 5,70 / 5,46 / 5,13 in gioco; la sagoma solo a 4,33 / 4,36 / 4,25 e a 3,89 / 3,80 / 3,75 [calcolato: `fatti-b/s/uguale.py`].

Il pesante è più slanciato: largo 0,68 volte la sua altezza, il telaio di oggi 0,84. Con un altro campo visivo scelto dal giocatore la prima riga, in gioco, resta fra 6,15 (30 gradi) e 5,74 (110); di corsa, a 70, è 5,90.

### 3.4 Stanze, corridoi, aperto [calcolato: `rays.py`, gli otto raggi di §1.2]

Distanza vera della telecamera da dietro. Inclinazione positiva: si guarda in giù. Di fronte i segni si scambiano.

| Dove | Sguardo | 4 | 6 | 6,67 |
|---|---|---|---|---|
| Soffitto a 5 | 3 in giù | 4,00 | 6,00 | 6,67 |
| | 5 in giù | 4,00 | 5,02 | 5,02 |
| | 7 in giù | 3,57 | 3,57 | 3,57 |
| | 10 in giù | 2,49 | 2,49 | 2,49 |
| | 20 in giù | 1,25 | 1,25 | 1,25 |
| Soffitto a 6 | 15 in giù | 4,00 | 5,51 | 5,51 |
| | 30 in giù | 2,86 | 2,86 | 2,86 |
| Soffitto a 7 | 20 in giù | 4,00 | 6,00 | 6,67 |
| | 30 in giù | 4,00 | 4,86 | 4,86 |
| Corridoio largo 3, alto 5 | 10 gradi dall'asse | 4,00 | 6,00 | 6,67 |
| | 20 gradi dall'asse | 4,00 | 4,04 | 4,04 |
| | 30 gradi dall'asse | 2,77 | 2,77 | 2,77 |
| Corridoio largo 1 | 5 gradi dall'asse | 4,00 | 4,50 | 4,50 |
| | 10 gradi dall'asse | 2,23 | 2,23 | 2,23 |
| Aperto | in giù, o in su fino a 40 | 4,00 | 6,00 | 6,67 |
| | 60 in su (la ferma il pavimento) | 4,00 | 5,07 | 5,07 |

- In una stanza alta 5, la misura minima per il pesante, la distanza più lunga serve solo guardando quasi dritto. Oltre circa 6 gradi in giù la telecamera sta dove sta oggi, perché gli occhi sono a mezzo blocco dal soffitto. È il gioco, non la mod: a 10 gradi il telaio di oggi in una stanza alta 3 ha la telecamera a 1,24 e un giocatore in un corridoio alto 2 a 1,54.
- **La distanza più lunga non la porta mai sensibilmente più vicina di oggi**: in 51 268 mondi di cubi a caso a 6 è più lontana che a 4 in 27 978, e più vicina in 86, al più di 0,09 blocchi (è l'ordine degli otto raggi agli spigoli). Il limite del conto è 0,17: un raggio parte al più a tanto dagli occhi (0,1 sui tre assi) e, se a 4 non urtava nulla, urta oltre i 4 blocchi [calcolato].

### 3.5 Il valore consigliato: 6 blocchi, fattore 1,5

1. **In gioco il pesante è alto sullo schermo come il telaio di oggi**, la cui vista il proprietario non ha chiesto di cambiare: 318 e 316 pixel da fermi e camminando, 263 e 268 di corsa; i piedi sulla stessa riga, 590 e 593 guardando dritto, 533 e 542 a 15 gradi. "Come il telaio di oggi" si misura con gli effetti sul campo visivo accesi, che sono il predefinito.
2. **6,67 è l'uguaglianza dei nostri scatti**, che quegli effetti li spengono. In gioco il pesante sarebbe più basso del telaio di oggi (286 pixel contro 316): sembrerebbe il più piccolo dei due. **La superficie non aiuta a scegliere**: con la grafica vera la sagoma è il 7,1 % dello schermo a 6,67 e l'8,3 % a 6, contro il 15,8 % del telaio di oggi, e lo pareggia solo sotto i 4 blocchi (§3.3). A 6 l'uguaglianza è di altezza, non di superficie.
3. 6 è il limite alto delle misure fatte in gioco (§3.3) e sta in mezzo a quelle fatte sugli scatti.
4. Con 1,5 il conto è esatto nei due tipi: 4 diventa 6,0 senza arrotondamenti.
5. I passi delle checklist restano veri. Per esempio la cella vista da dietro a −15 (`m4p2-pesante-banco-e-stazione.md:237`): la cella sta a 3,15 blocchi da terra, la telecamera a 2,90 (oggi 3,42) [calcolato].

**Alternative.** 6,67 se chi gioca tiene "FOV Effects" a 0. Da 7 in su se si vogliono i piedi nello schermo guardando dritto (a 6 ci stanno da circa 15 gradi in giù). Cambiare idea costa un numero in `BuildLook` e le misure di §5.4. Il proprietario ha chiesto "più lontana" senza un numero: con le immagini degli occhi rossi gli sono stati detti i 6 blocchi come valore seguito se non dice altro, e non ha detto altro (`registro.md`, ruling M4p3-18).

## 4. Chi decide, e che cosa succede nei passaggi

**L'entità** è quella che la telecamera segue, `Camera.getEntity()`:

| Chi | Distanza | Dato |
|---|---|---|
| Sé stessi | del proprio torso | lo slot del petto, `SuitSize.build` [letto: `frame/SuitSize.java:66-71`]: lo stesso dato dell'ingombro e degli occhi |
| Un giocatore guardato da spettatore | del torso **suo** | il suo slot del petto, che il gioco manda a chi lo vede [letto: `frame/Placeholders.java:110-116`]: lo stesso da cui si disegna la tuta (`client/SuitLayer.java:111`). Se la tuta si vede, la distanza è giusta |
| Un mob, un telaio piazzato, l'entità finta di una mod che stacca la telecamera | del gioco | non è un `Player` con il torso |
| Chi passa a spettatore con il pesante addosso | 6 | gli occhi restano a 4,455 (`SuitSize` non guarda la modalità), la tuta non si disegna: il gioco salta gli strati degli spettatori [bytecode]. Innocuo |

Il costo è un confronto fra due oggetti per fotogramma (`Placeholders.torsoBuild`, :99-108). Nessun pacchetto e nessun dato nuovo.

| Momento | Che cosa vede chi è in terza persona |
|---|---|
| Entra | Il server veste gli slot, porta il giocatore sul telaio, toglie l'entità (`frame/FrameEntry.java:164-169`). La tuta compare e la distanza passa a 6 nello stesso fotogramma, perché leggono lo stesso slot [dedotto]; gli occhi salgono in circa 5 tick: 1,62, 3,04, 3,75, 4,10, 4,28, 4,37 [calcolato: metà dello scarto a tick] |
| Esce | Segnaposto via, un passo fuori dal telaio (:218-224): la tuta sparisce e la distanza torna a 4 nello stesso fotogramma, gli occhi scendono |
| Muore | Segnaposto via in testa alla morte (:239-245): di nuovo 4, entro un tick o due [dedotto]; gli occhi vanno a 1,62, quelli del gioco per chi muore [bytecode] |
| Cambia torso (un `/item replace`) | La guardia lo rimette al tick dopo: per un attimo 6, 4, 6, insieme alla tuta che sparisce e torna. La checklist della 4p-1 lo dice già (passo 13, :197: "la telecamera salta") |
| Passa dal pesante al telaio di oggi (solo in debug) | 6, poi 4 |
| Si accovaccia, striscia | Sempre per 1,5: il rapporto con gli occhi non cambia |

**Il salto sarebbe brutto?** Consiglio: lasciarlo.

- È di 2 blocchi in un fotogramma, nello stesso istante in cui compare o sparisce una tuta alta 5 blocchi e la vista sale di 2,8.
- La distanza del gioco non è mai ammorbidita: salta con F5 e a ogni spigolo.
- Ammorbidirla vuole uno stato aggiornato a ogni tick, e l'aggancio smetterebbe di essere una funzione pura.

Se sul PC dà fastidio, il rimedio è una quindicina di righe: metà dello scarto a tick, come gli occhi.

## 5. Le prove

### 5.1 JUnit

- `SuitCameraTest`: senza torso e con `STANDARD` il valore torna uguale al bit (4, 2, 11); con `HEAVY` 4 dà 6, 2 dà 3, 8 dà 12.
- `BuildLookTest`: 1 e 1,5 nelle due righe.
- `AimLogTest`: il formato della riga nuova.
- Test in mondo: nessuno, è tutto client.

### 5.2 La riga nel log

`Camera dist=6.0000`, la quarta di `client/AimLog`, con le regole delle altre (a fine tick, solo quando cambia, solo con `EXO_SHOT_AIM_LOG=true`), scritta solo se `Camera.isDetached()`. Il valore si legge **da fuori**, dalla telecamera vera dell'ultimo fotogramma, quindi prova il mixin e non la funzione:

distanza = lunghezza orizzontale di (`getPosition()` − posizione dell'entità) / lunghezza orizzontale di `getLookVector()`

- Misurare dagli occhi darebbe una quindicina di righe a ogni cambio di tuta, perché l'altezza degli occhi è ammorbidita e un fotogramma può durare più tick. In orizzontale l'altezza non entra.
- A quattro decimali è stabile: con i `float` del gioco lo scarto massimo è 3 · 10⁻⁶ su 40 000 pose [calcolato: `logline.py`].
- Vale da fermi e non guardando a piombo. Nella C basta, con una regola: mentre la telecamera è fuori niente `tp`, e il bersaglio di uno `/spectate` va alle stesse x e z del giocatore, perché `ServerPlayer.setCamera` porta lì anche lui (`teleportTo`). Il client legge i pacchetti, fa i tick e poi disegna: a fine tick la telecamera è ancora quella dell'ultimo fotogramma e la posizione è già la nuova, e uscirebbe una riga con un numero sbagliato [bytecode: `Minecraft.runTick`, `runAllTasks` prima di `tick` prima di `GameRenderer.render`, dove sta `Camera.setup`; uguale su 1.20.1 e 1.21.1].

### 5.3 Il controllo `telecamera`

Nell'esecuzione C di `m4p1_shots.sh`, passo 6 (:629): lì il giocatore ha già il pesante, poi nulla, poi il telaio di oggi, poi nulla. Si aggiungono un `tp` all'aperto e un F5 all'inizio, due F5 alla fine. Atteso, in tutto il log: `6.0000 4.0000`. Il telaio di oggi a una distanza diversa da 4 scriverebbe altre righe, quindi il controllo prova anche che oggi non cambia. I tre scatti finali di `client_shot.sh` sono a 4 anche loro, senza tuta e all'aperto, e non aggiungono righe [dedotto]. I controlli passano da 16 a 17 (:913-914).

**Controllo negativo**, su una variante: `cameraFactor` del pesante a 1. Attesi `telecamera` `KO` con `4.0000`, e `indossato` `KO` con le righe di 4 blocchi: 215 e 522 con il segnaposto, 217 e 522 con la grafica vera.

### 5.4 Scatti e soglie che cambiano

Solo `m4p1_shots.sh` guarda da fuori il pesante **indossato**. I numeri a 6 blocchi sono calcolati e servono a riconoscere una misura sbagliata. Si misura una volta sola, con la grafica e la telecamera dentro: vale l'ultima colonna, uguale a `prove.md` §1.1 [calcolato: `fatti-b/s/indossato.py`, `finestra.py`].

| Riga | Costante | Oggi | A 6 blocchi, segnaposto | A 6 blocchi, grafica vera |
|---|---|---|---|---|
| 361 | `WORN_RECT` (contano le righe in cima e in fondo) | 288x308+336+215: 215 e 522 | 232 e 459, alto 228 | **234 e 459**, alto 226 |
| 375-376 | `WORN_RATIO_MIN`, `WORN_RATIO_MAX` | 126 e 145 (1,33) | circa 93 e 107 (0,99) | 93 e 107 (0,98) |
| 379 | `WORN_BOTTOM_MAX` | 537 (misurata 522) | vero, ma non stringe più (459) | come a sinistra |
| 388 | `WINDOW_RECT` | 99x129+430+310 | circa 64x82+448+296 (le colonne fra i bracci da 370-589 a circa 409-551) | **66x73+447+304** (pilota 58x65+451+308) |
| 391 | `PILOT_MIN` | 4430 (misurati 8871) | circa 1830 (circa 3670) | circa **1220** (circa 2450) |
| derivata | `TORSO_RECT` | 99x439+430+0 | circa 64x378+448+0 | 66x377+447+0 |

- Scatti: `indossato-pesante` (:483), `finestra` e `finestra-invisibile` (:496), `torso` e `torso-invisibile` (:497), `pugno-retro` (:514), `pugno-fronte` (:515), `pugno-tre-quarti` (:517).
- Scatti di riferimento: 12 file su 24 in `docs/test-in-gioco/m4p1-screenshot/`, sei nomi (`indossato-pesante`, `finestra`, `torso`, i tre `pugno-*`) per due varianti.
- **`indossato` rifiuta ancora tutto ciò che rifiuta oggi.** Con la grafica vera: il pesante a 2,75 (cima 256, rapporto 0,87); la testa senza il limite dei 20 gradi (cima 238 invece di 234: 4 righe, `ROW_TOL` è 2); in più la distanza sbagliata (a 5,75 il fondo è 465, a 6,25 è 454).
- Testi: `m4p1_shots.sh:47-50` e i commenti attorno alle costanti; README delle sequenze, righe 247, 249, 250.

**Non cambiano.** `indossato-oggi`; `piazzato-*` e `cella-*` (osservatore in prima persona); il braccio, la mappa e il mancino (prima persona); `VIEWS`; i tre scatti finali; tutto `m4p2_shots.sh`, dove il pesante si indossa solo in prima persona (:254) e si lascia subito; le dieci sequenze di oggi, che non hanno il pesante [misurato: `grep heavy` su `m3*`, `m4a*`, `m4b*`, `m4c*`, `m4d*`, nessuna riga] e restano a 4 per 1.

**Per `m4p3_shots.sh`.** Le luci (cella, occhi, spie) conviene contarle sul pesante **piazzato**, da un osservatore, come `cella-*` oggi: quei conti non dipendono dalla telecamera. Sul pesante indossato, a 6 blocchi, una luce ha 0,44 volte i pixel che avrebbe a 4 [calcolato: (4/6)²].

### 5.5 Sul PC

Nella checklist della 4p-3, sulle quattro varianti: F5 con il pesante all'aperto (tuta intera, alta come il telaio di oggi), in una stanza alta 5, entrando e uscendo in terza persona (il salto), e uno spettatore che guarda un compagno nel pesante. È la sola prova del mixin nel jar di produzione.

## 6. Con la grafica o da sola

È indipendente dalla grafica: si prova con il segnaposto e si toglie da sola. Consiglio: **dentro la 4p-3, in un commit suo, prima delle misure**, come dice il ruling M4p3-1.

| | Nella 4p-3, prima delle misure | Da sola, dopo |
|---|---|---|
| Codice, test, documenti | gli stessi | gli stessi |
| Prova sua | `m4p1_shots.sh` su una variante, due volte: buona, e con il fattore a 1 (466-507 s l'una) | idem |
| `m4p1` e `m4p2` sulle quattro varianti | già previste (§6.3) | da rifare: da 47 a 51 minuti |
| Le dieci sequenze di oggi (§2.6) | già previste | da rifare: 40 corse, da 2 ore e 43 a 3 ore e 21 |
| Soglie di §5.4 e 12 scatti di riferimento | misurati una volta | misurati due volte |
| Checklist, server dedicato, revisione | quelli del pezzo | un altro giro |

[calcolato dai tempi misurati il 24/12 sulle quattro varianti (`prove.md` §6.1): per variante `m4p1` da 466 a 507 s, `m4p2` da 243 a 251, le dieci di oggi da 2439 a 3019; `tools/client/README.md:350` dà di meno, da 2182 a 2578]. È la stessa ragione per cui la visuale entrò nella 4p-2 (§12.7: "una parte a sé, che costerebbe da sola quelle quaranta esecuzioni").

## 7. Frasi sbagliate o vecchie

| Dove | Dice | Vero |
|---|---|---|
| Design §1.3, :32 | la distanza della telecamera è fuori dagli obiettivi | il proprietario l'ha chiesta il 18/12 (§3.12) |
| Design §1.4, :43 | le differenze per versione "crescono solo" della configurazione solo di Fabric e della sua classe; nessun mixin oltre a quello e alla visuale | cresce anche una coppia di classi client, una per versione |
| Design §1.4, :43 | le classi per versione si scelgono in `build.gradle.kts:184-190` | oggi 212-213 (e 218 per la cartella solo di Fabric) |
| Design §3.4, :190 | "vuole un evento su NeoForge e un mixin su Fabric e su Forge 1.20.1"; fuori dai piani | l'evento non serve: lo stesso bersaglio c'è nei quattro jar, e basta un mixin per versione; è nei piani |
| Design §3.12 domanda 9, :246 | "un aggancio per loader"; "serve lo spike 6" | un aggancio per versione; lo spike è questa ricognizione più il primo giro nel client |
| Design §5.6, :417-419 | fuori dai piani, un evento su NeoForge | come sopra |
| Design §11, :704 | con l'inclinazione 30 o 32 i piedi del pesante escono, a 34 ci stanno | vero a 4 blocchi; a 6 ci stanno da circa 15 gradi |
| Design §13, :1005 | "in una parte dopo" | nella 4p-3 (ruling M4p3-1) |
| Ricognizione del 10/12, :467 e :589 | un evento su NeoForge, un mixin su Fabric e su Forge 1.20.1; "se il design la vuole" | come sopra |
| Ricognizione del 13/11, :352-355 e :385 | idem, per loader | come sopra. Il resto (4, 4 · scala, gli occhi ammorbiditi, i raggi a ±0,1) è giusto |

Diventano vecchie quando la telecamera entra: `docs/memoria/trappole.md:76` ("sta a quattro blocchi dal giocatore"); `docs/memoria/come-si-fa.md:103` ("nessuna modifica a `tools/log_allowlist.txt` e ai mixin rispetto a `main`": vuole l'eccezione); `docs/memoria/LEGGIMI.md:34`; le note `m4p1-pesante-dentro-e-fuori.md:54` e :322 e `m4p2-pesante-banco-e-stazione.md:30`; gli scatti citati ai passi 3, 19 e 22 della checklist della 4p-1.

## 8. Che cosa resta da vedere

| Domanda | L'osservazione che la chiude |
|---|---|
| Il salto è brutto a fotogrammi veri? | Sul PC, entrare e uscire in terza persona con il jar |
| Gli agganci si concatenano come in §2.3? | La mod usa e getta già usata per la portata, con un `@ModifyArg`, un `@Redirect` e un `@ModifyConstant` sulla stessa chiamata, su 1.20.1-fabric; e l'evento su 1.21.1-neoforge: si legge `Camera dist=` |
| I nomi nei jar finali sono riscritti anche nel bersaglio `INVOKE`? Per un altro mixin della mod sì (`docs/compat.md:315`, `class_591.method_17087` e `m_6973_`) | (e2) di `check_jars.sh` alla prima build |
| Si applica nel Forge 1.20.1 di produzione, con Mixin 0.8.5? | Sul PC, F5 con il pesante |
| I numeri veri delle soglie | La prima corsa di `m4p1_shots.sh` con la grafica e la telecamera |
| Il proprietario tiene "FOV Effects" al 100 %? Se è a 0, l'uguaglianza con il telaio di oggi è a 6,67 | Il valore in Opzioni, Accessibilità |

## 9. Rifare i conti

Gli script stanno in `<scratchpad>/m4p3/camera/tools/` e si lanciano con `python3 -I`: `proj.py` (proiezione e tabelle di §3.2), `equiv.py` (§3.3), `rays.py` (§3.4), `fovs.py` (campi visivi, suono, nebbia), `shots.py` e `six.py` (§5.4), `placed.py` (l'area della sagoma), `logline.py` (§5.2), `scan.py`, `decl.py` e `scanlibs.py` (chi nomina la telecamera nei jar). Leggono la geometria dal checkout e non scrivono nulla. Le uscite di `javap` sono accanto, `cam-<variante>.txt` e `gr-<variante>.txt`. I conti con la grafica vera sono di `<scratchpad>/m4p3/fatti-b/s/`: `telecamera.py` (§3.2), `uguale.py` (§3.3), `indossato.py` e `finestra.py` (§5.4).
