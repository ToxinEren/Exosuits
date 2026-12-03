# Milestone 4, parte 4d — Le luci della tuta: piano di implementazione

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** sulle quattro varianti la cella, le spie e il vetro della visiera della tuta si vedono accesi anche al buio, in ogni disegno della tuta (indossata in terza persona e nell'inventario, il braccio in prima persona, il telaio piazzato, l'anteprima della stazione), con uno strato della mod che ridisegna la tuta con la maschera luminosa a luce piena; la sequenza nuova del client vero `m4d_shots.sh` lo misura di giorno, al buio, dopo F3+T e di notte; le sequenze di prima che disegnano la tuta restano verdi; la checklist per il PC `m4d-grafica.md` chiude la parte 4d.

**Architecture:** `compat/impl/client/SuitRendererImpl`, l'unico renderer della tuta, aggiunge nel costruttore uno strato di GeckoLib, la classe annidata `GlowLayer` (`GeoRenderLayer<SuitModelItem>`). GeckoLib chiama gli strati dentro `defaultRender`, dopo il disegno della tuta, con lo stesso modello già in posa; `reRender` rifà `preRender`, quindi le ossa si decidono di nuovo con la `SuitView` e il braccio del disegno in corso, che `draw` azzera solo nel `finally`. Lo strato ridisegna il modello con la maschera `textures/entity/exoframe_glowmask.png`, con il tipo di disegno e il colore che il renderer dà alla tuta (`getRenderType` con la maschera, cioè `RenderType.armorCutoutNoCull`; `getRenderColor`, bianco) e la luce piena (`LightTexture.FULL_BRIGHT`, `OverlayTexture.NO_OVERLAY`): dove la maschera è accesa ridisegna alla stessa profondità, quindi sopra, i colori dell'atlante a luce piena; altrove non disegna nulla. Subito dopo disegna il suo lotto (`endBatch`): arriva così alla scheda subito dopo la tuta e con lo stesso stato (design §16, decisione 1). La sola condizione di versione sono gli argomenti del colore di `reRender`. Due misure nuove di `arm_measure.sh`, `luci` (pixel rosso lampada) e `chiari` (pixel con luminosità oltre 40/255), e la sequenza `tools/client/m4d_shots.sh` provano lo strato nel client vero.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, GeckoLib 4.8.4 (1.20.1) e 4.9.3 (1.21.1), JUnit 5 con `javax.imageio`, bash con xdotool e ImageMagick 6 per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, vincolante: §16 (le due prove e le decisioni 1-7), §6 (la riga 4d e i suoi pezzi 3 e 4), §5.19 (la forma della checklist), §7 (le soglie), §9 (domande 12 e 13, con i valori di oggi), §11 (RP-14). La seconda prova del §16 è il riferimento delle misure: i suoi numeri sono in "Le misure della prova", e le sue cartelle di scatti, una con lo strato e una senza, le dà chi coordina. Dove il design tace o va precisato decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** la maschera, l'atlante e il loro generatore (`tools/art/`, decisione 2 del §16: `bash tools/check_art.sh` → `OK art` a ogni task); `SuitBoneRules`, `SuitView` e le regole delle ossa; config e preferenze (nessuna chiave, decisione 5); la grafica della stazione e dell'HUD (la prima metà della 4d, già su `main`); la 4b; le animazioni (4e); moduli e decalcomanie (M5); i pacchetti di shader (decisione 6).

**Le domande del proprietario su questa parte** (design §9, aperte; si segue il valore di oggi):

| Domanda | Valore seguito | Dove sta (un cambio è piccolo) |
|---|---|---|
| 12, il vetro della visiera acceso | sì, con cella e spie, come vuole la maschera da M3 | `tools/art/paint.py`: `paint_model` copia nella maschera i texel dei materiali di `GLOWING` (riga 413); lo strato non cambia |
| 13, luci senza energia | sempre accese, anche sul telaio nudo, senza cella o a 0 RE | `SuitRendererImpl.GlowLayer.render` disegna sempre; spente senza energia vorrebbero l'energia nella `SuitView` |

## Global Constraints

- Tenute dai piani precedenti, invariate: condizioni Stonecutter solo in `compat/impl/` (sottocartelle comprese), `platform/`, `compat/Ids.java`; GeckoLib nominato solo in `compat/impl/`; `bash tools/check_sources.sh` → `OK sources` (qui contano la regola 4, `compat.impl` nominato solo da file di `compat/`, e la 7 e la 8: codice client e `net.minecraft.client`/`com.mojang.blaze3d` solo nei quattro package client e nei tre entrypoint client di `platform/`, anche in un commento e anche nei test); identificatori, eccezioni, messaggi delle asserzioni e log in inglese, Javadoc e commenti in italiano con apostrofi ASCII; nei commenti si cita il design (per esempio "design M4 §16"), mai piano, task, registro o revisione; nessun asset della mod precedente e nessuna forma riconoscibile di opere di terzi (design §2); nessun dato personale nei jar (controllo (g) di `check_jars.sh`) né nei documenti ("il proprietario", "l'assistente sul PC"); nessun nome di modelli o di fornitori di IA nei documenti e nel codice; commit firmati come fa l'ambiente (mai `--no-verify`, mai un'identità impostata a mano).
- **Lo strato** sta tutto in `compat/impl/client/SuitRendererImpl.java`: nessuna cucitura nuova (è dentro l'implementazione di `SuitRenderer`), nessun mixin (gli elenchi esatti di `tools/check_jars.sh` non cambiano), nessuna classe fuori da quel file, nessuna voce di config. La sola condizione di versione nuova è negli argomenti del colore di `reRender`, nella forma del file (`//? if >=1.21 {` … `//?} else {` … `*///?}`).
- **Numero dei test JUnit**, uguale sulle quattro varianti (girano dentro `build`): oggi 407; Task 2: +4 (`GlowMaskTest`). Si conta così: `for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do printf '%s ' "$v"; cat "versions/$v/build/test-results/test/"TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc; done`.

  | Dopo | oggi | Task 1 | Task 2 | Task 3 |
  |---|---|---|---|---|
  | N | 407 | 407 | 411 | 411 |

- **Test in mondo:** nessuno nuovo (nessun test in mondo vede un disegno, design §5.19); `bash tools/run_gametests.sh` → quattro righe `OK <variante>: 256 test obbligatori passati, nessun avviso fuori elenco`. `tools/log_allowlist.txt` non cambia: ogni riga WARN o ERROR nuova che nomina la mod fa fallire il task.
- **Client vero** (`tools/client/client_shot.sh`), come nelle parti di prima: config e preferenze predefinite (la sequenza toglie `EXO_SHOT_SERVER_CONFIG` e `EXO_SHOT_CLIENT_PREFS`), `Exo` in creativa, finestra 960×540, scala 2; `EXO_ACCEPT_EULA=true` vuol dire accettare l'EULA di Minecraft per il server locale di prova, come fanno gli script che ci sono, con il consenso del proprietario per le esecuzioni nel cloud. Regole degli scatti misurati: il primo almeno 12 s dopo il primo passo; nessun oggetto dato al giocatore (niente ricette sbloccate, niente avvisi); nessun `gamemode`. Ogni soglia è la metà, arrotondata per difetto alla decina e mai sotto 10, del valore misurato su `1.21.1-neoforge`, scritta in testa allo script con il valore accanto; ogni controllo dice dove (il riquadro esatto), non solo quanti pixel. Una sola esecuzione di Gradle o del client vero alla volta su questa macchina (4 core, 15 GB); i comandi lunghi in primo piano; `./gradlew --stop` fra un'esecuzione del client e una build se la memoria non basta.
- Ogni task termina con (comandi esatti): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` → `BUILD SUCCESSFUL`; il conto dei JUnit della tabella; `bash tools/check_sources.sh` → `OK sources`; `bash tools/check_jars.sh` → `OK jars`; `bash tools/check_data.sh` → `OK data`; `bash tools/check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` → `OK passi`; `bash tools/run_gametests.sh` → le quattro righe con 256; commit sul ramo `m4-stazione`. Il push lo fa chi coordina.

## Review Focus

1. **Un osso nascosto che si accende.** La passata delle luci deve vedere solo le ossa del disegno in corso: il braccio solo in prima persona (non la cella della schiena o le spie del petto davanti alla camera), il telaio nudo senza visiera né feritoie dell'elmo, un pezzo rotto con le sue spie spente, uno slot vuoto senza nulla. Task 1 e 2: i controlli `ossa`, `stati` e `prima` di `m4d_shots.sh`; Task 3: il passo della checklist con la mappa in mano, al buio.
2. **Altre mod di grafica e molti telai nella scena.** Con le mod che un giocatore ha spesso (Sodium o Embeddium, ImmediatelyFast, Entity Texture Features, OptiFine su 1.20.1-forge, Iris od Oculus con gli shader spenti) e con venti telai in vista, le luci di ogni tuta restano accese e i fotogrammi non crollano: il lotto delle luci deve arrivare alla scheda subito dopo quello della tuta e con lo stesso stato, e la tuta si disegna due volte. Task 2: l'`endBatch` dello strato e il suo Javadoc; Task 3: i passi della checklist con venti telai e con le mod del proprietario (nel cloud non ci sono).
3. **Una ricarica delle risorse a gioco avviato** (F3+T, un pacchetto di risorse aggiunto o tolto), con la tuta addosso e un telaio piazzato: le luci restano accese, nessun errore nel log; un pacchetto che ridipinge la tuta senza la sua maschera ha un comportamento scritto. Task 1 e 2: il controllo `ricarica`; Task 2: la regola per chi ridipinge la tuta in `compat.md` e `tools/art/README.md`; Task 3: il passo della checklist con un pacchetto di risorse cambiato.
4. **Nebbia ed effetti:** sott'acqua, cecità, l'effetto Oscurità, il bordo della distanza di disegno: le luci spariscono nella nebbia con il resto della tuta, senza buchi né luci sospese; con Oscurità si abbassano con il mondo (accettato, decisione 6 del §16). Task 3: i passi della checklist (nel cloud non si misura).
5. **La luce del mondo che cambia:** di notte all'aperto, nella scatola buia e di giorno le luci hanno lo stesso colore (la luce piena non dipende dall'ora), e di giorno la tuta con lo strato cambia rispetto a quella senza solo nei texel accesi, di al più un livello su 255 (sotto la soglia di `differenza`, 4% per canale). Task 1 e 2: i controlli `luci` (buio contro giorno) e `notte`; Task 3: le sequenze di prima, che fotografano la tuta di giorno, verdi sulle quattro varianti, e l'anteprima della stazione uguale al pixel agli scatti di riferimento.

---

## Nomi, numeri e testi comuni

I percorsi Java sono relativi alla radice dei package della mod (la cartella di `RedstoneExoframes.java` sotto `src/main/java/`); i JUnit sotto `src/test/java/`. Le risorse comuni sono sotto `src/main/resources/assets/redstone_exoframes/`.

### Fatti di GeckoLib e del gioco (sorgenti di GeckoLib 4.8.4 e 4.9.3, javap; design §16)

- `GeoRenderLayer<T>` (`software.bernie.geckolib.renderer.layer`) e `BakedGeoModel` (`software.bernie.geckolib.cache.object`) hanno lo stesso package nelle due versioni; il costruttore dello strato vuole il `GeoRenderer<T>`, e `render(PoseStack, T, BakedGeoModel, RenderType, MultiBufferSource, VertexConsumer, float partialTick, int packedLight, int packedOverlay)` ha la stessa firma (in 4.9 `RenderType` e `VertexConsumer` sono `@Nullable`).
- `reRender(BakedGeoModel, PoseStack, MultiBufferSource, T, RenderType, VertexConsumer, float partialTick, int packedLight, int packedOverlay, …)` finisce con quattro `float` del colore in 4.8 e con un `int` in 4.9. `defaultRender` dà alla passata della tuta il colore di `getRenderColor(animatable, partialTick, packedLight)`: in 4.8 i quattro float del `Color` (`getRedFloat()`, `getGreenFloat()`, `getBlueFloat()`, `getAlphaFloat()`), in 4.9 `argbInt()`. Lo strato della mod passa a `reRender` lo stesso colore, chiesto a `getRenderer()`.
- `getRenderType(T, ResourceLocation, MultiBufferSource, float partialTick)` e `getRenderColor(T, float partialTick, int packedLight)` hanno la stessa firma nelle due versioni. In `GeoArmorRenderer` il primo dà `RenderType.armorCutoutNoCull(texture)`, il secondo il bianco (in 4.9 un altro colore solo per uno stack nel tag `ItemTags.DYEABLE`, dove l'oggetto modello della tuta non è).
- `reRender` rifà `preRender` con `isReRender` vero: le trasformazioni del modello di base si riapplicano (le scale del piccolo e del disegno no, e le animazioni non si rifanno), e per un'entità che non è un animabile di GeckoLib si richiama `applyBoneVisibilityBySlot`, cioè la visibilità della `SuitView` e del braccio del disegno in corso; le tinte delle ossa (`getColorForBone`) restano quelle del disegno. `defaultRender` chiama gli strati prima di tornare, quindi dentro il `try` di `SuitRendererImpl.draw`.
- `RenderType.armorCutoutNoCull(ResourceLocation)` c'è sulle due versioni (`Sheets.armorTrimsSheet` lo usa per le finiture delle armature, una seconda passata sullo stesso modello); `LightTexture.FULL_BRIGHT` (15728880, blocchi e cielo a 15) e `OverlayTexture.NO_OVERLAY` anche.
- `MultiBufferSource.BufferSource.getBuffer` di un altro tipo non fisso disegna subito il lotto di prima (1.20.1 con `lastState`, 1.21.1 con `lastSharedType`; Forge e NeoForge hanno lo stesso codice del gioco base, e l'`armorCutoutNoCull` della tuta non è fra i buffer fissi): chiedere il buffer delle luci disegna la tuta. `endBatch(RenderType)` disegna subito un lotto, nelle due versioni. Con il contorno dell'effetto `minecraft:glowing` lo strato riceve un `OutlineBufferSource`, che non è un `BufferSource`. Dopo la richiesta del buffer delle luci quello della tuta che GeckoLib tiene è chiuso (1.21.1) o è diventato quello delle luci (1.20.1); GeckoLib non ci scrive più dopo gli strati (`postRender` e `renderFinal` non disegnano nulla in `GeoArmorRenderer` e `DyeableGeoArmorRenderer`).
- `F3+T` ricarica le risorse e scrive in chat, quindi in `client.log`, la riga `[Debug]: Reloaded resource packs` (vista nella prova su 1.20.1-forge e 1.21.1-neoforge).

### Le misure della prova (design §16, seconda prova; 960×540, scala 2)

Pixel "rosso lampada" (`luci`) nel riquadro della scena `960x440+0+0` (sopra la barra degli oggetti e l'HUD della tuta) e pixel chiari (`chiari`) nel riquadro della visiera `80x12+440+266` (la visiera dell'elmo integro, vista di fronte); "n21" è 1.21.1-neoforge, "f20" 1.20.1-forge:

| scatto | che cosa | luci n21 / f20 | chiari nella visiera |
|---|---|---|---|
| `luce-retro` | di giorno, da dietro, tuta integra | 2771 / 2771 (`152x125+404+310`) | — |
| `buio-retro` | nella scatola chiusa, da dietro | 2771 / 2771 (`152x125+404+310`) | — |
| `buio-fronte` | nella scatola, di fronte | 209 / 209 (`22x24+556+349`) | 30 / 30 |
| `buio-prima` | nella scatola, in prima persona | 0 / 0 | — |
| `buio-fronte-rotto` | stato 3, di fronte | 160 / 160 (`24x28+571+363`) | 0 / 0 |
| `buio-fronte-nudo` | telaio nudo, di fronte | 449 / 452 (fra le corse 445-452) | 0 / 0 |
| `ricarica-retro`, `ricarica-fronte` | dopo F3+T | 2771 e 209, come prima | 30 / 30 |
| `buio-telaio` | il telaio piazzato, a 6 blocchi, in prima persona | 72 / 72 (`12x14+524+273`) | — |

Senza lo strato (`main`, provato su 1.21.1-neoforge), nella scatola: 0 luci e 0 chiari in ogni scatto della tuta in terza persona, e nessun pixel spento sopra 20,7/255 di luminosità. Negli scatti in prima persona restano i 260 pixel chiari del mirino, che il gioco disegna solo in prima persona: per questo `chiari` si misura solo su scatti in terza persona. Di giorno i conti delle luci sono gli stessi con e senza lo strato. Soglie che ne vengono, provvisorie fino alla misura del Task 2: `LUCI_RETRO_MIN` 1380 (2771), `LUCI_FRONTE_MIN` 100 (209), `NUDO_MIN` 220 (449), `TELAIO_MIN` 30 (72), `OSSA_MIN` 10 (30).

### Le due misure nuove di `arm_measure.sh` (Task 1)

- `luci <scatto.png> [<LxA+X+Y>]` → `luci=<N> riquadro=<LxA+X+Y>`: i pixel "rosso lampada", con i canali fra 0 e 1: r > 0,2, g < 0,45 r e b < 0,45 r. Il magenta dei pezzi dipinti (FF00FF) non lo è, e nemmeno cielo, erba e pietra. Di giorno, da dietro, il conto della tuta integra è quello delle sole luci (2771, come al buio); il telaio nudo di fronte, di giorno, ne ha di più (1519-1530 contro 445-452 al buio), perché di giorno contano anche texel del telaio che non sono luci.
- `chiari <scatto.png> [<LxA+X+Y>]` → `chiari=<N> riquadro=<LxA+X+Y>`: i pixel con 0,299 r + 0,587 g + 0,114 b > 40/255.
- Nella forma di `magenta`: una maschera per misura (`lamp_mask`, `bright_mask`, come `magenta_mask`), il rettangolo facoltativo controllato da `check_rect`, il riquadro da `bbox`, uscite ed errori come le altre misure, la riga nell'uso e il paragrafo nel commento in testa.
- Selftest: una quinta immagine, `buio.png`, 960×540 di `rgb(10,10,12)` con `rgb(220,40,30)` in `rectangle 100,100 139,119` (rosso lampada e chiaro), `rgb(90,10,10)` in `rectangle 200,100 229,109` (rosso lampada scuro: luminosità 33,9) e `rgb(120,220,230)` in `rectangle 300,100 319,109` (chiaro, non rosso). Cinque uscite nuove, e il commento in testa dice "cinque immagini di prova e venti uscite note":

  | comando | uscita |
  |---|---|
  | `luci buio.png` | `luci=1100 riquadro=130x20+100+100` |
  | `luci buio.png 100x30+150+95` | `luci=300 riquadro=30x10+200+100` |
  | `luci con.png` (il magenta e il grigio non sono rosso lampada) | `luci=0 riquadro=0x0+0+0` |
  | `chiari buio.png` | `chiari=1000 riquadro=220x20+100+100` |
  | `chiari buio.png 100x100+250+50` | `chiari=200 riquadro=20x10+300+100` |

### La sequenza `tools/client/m4d_shots.sh` (Task 1)

Un'esecuzione di `client_shot.sh` in creativa, con i passi della seconda prova del §16 e gli stessi nomi degli scatti (così i controlli si provano sulle cartelle della prova), più la notte. `W` sta per `execute as Exo run exoframe debug wear`, `F` per `@tieni F5 0.2` (la telecamera passa da prima persona a da dietro, poi di fronte, poi di nuovo prima persona). Il giocatore parte in 0,5 −60 0,5 rivolto a sud.

1. **attesa:** `@attendi 12`.
2. **giorno:** `W rottame 0`, `@attendi 5`; `F`, `@attendi 4`, `@scatto luce-retro`; `F`, `@attendi 3`, `@scatto luce-fronte`; `F`, `@attendi 1`; `W rottame 3`, `@attendi 5`; `F`, `F`, `@attendi 3`, `@scatto luce-fronte-rotto`; `F`, `@attendi 1`; `W nudo`, `@attendi 5`; `F`, `F`, `@attendi 3`, `@scatto luce-fronte-nudo`; `F`, `@attendi 1`.
3. **buio:** `fill -6 -61 -6 6 -54 6 minecraft:stone hollow` (una scatola di pietra chiusa attorno al giocatore: luce 0 dentro), `@attendi 8`; `W rottame 0`, `@attendi 5`; `F`, `@attendi 4`, `@scatto buio-retro`; `F`, `@attendi 3`, `@scatto buio-fronte`; `F`, `@attendi 2`, `@scatto buio-prima`; `W rottame 3`, `@attendi 5`; `F`, `F`, `@attendi 3`, `@scatto buio-fronte-rotto`; `F`, `@attendi 1`; `W nudo`, `@attendi 5`; `F`, `F`, `@attendi 3`, `@scatto buio-fronte-nudo`; `F`, `@attendi 1`.
4. **ricarica:** `W rottame 0`, `@attendi 5`; `@tieni F3+t 0.3`, `@attendi 30` (la ricarica finisce e la riga della chat sparisce); `F`, `@attendi 4`, `@scatto ricarica-retro`; `F`, `@attendi 3`, `@scatto ricarica-fronte`; `F`, `@attendi 1`.
5. **telaio:** `tp Exo 0.5 -60 4.5 180 0`, `execute as Exo run exoframe debug place rottame`, `tp Exo 0.5 -60 -1.5 0 8`, `@attendi 4`, `@scatto buio-telaio`.
6. **notte:** `fill -6 -60 -6 6 -54 6 minecraft:air` (pareti e tetto via, il pavimento resta), `time set midnight`, `tp Exo 0.5 -60 -1.5 180 15` (rivolto a nord, con l'inclinazione di partenza di `client_shot.sh`: il telaio piazzato resta alle spalle della telecamera da dietro), `@attendi 4`; `F`, `@attendi 4`, `@scatto notte-retro`; `F`, `F`, `@attendi 1`.
7. **fine:** `time set noon`, `tp Exo 0.5 -60 0.5 0 0`, `@attendi 4` (i tre scatti finali di `client_shot.sh` partono dalla prima persona, di giorno).

I controlli (`SCENE_RECT` = `960x440+0+0`, `VISOR_RECT` = `80x12+440+266`), nell'ordine:

| controllo | misure | atteso | su `main` |
|---|---|---|---|
| `giorno` | `luci` di `luce-retro` in `SCENE_RECT` | ≥ `LUCI_RETRO_MIN`: la tuta si disegna | ok |
| `luci` | `luci` di `buio-retro` e di `luce-retro` in `SCENE_RECT` | buio ≥ `LUCI_RETRO_MIN` e \|buio − giorno\| ≤ giorno / 20 | KO |
| `fronte` | `luci` di `buio-fronte` in `SCENE_RECT` | ≥ `LUCI_FRONTE_MIN` | KO |
| `stati` | `luci` di `buio-fronte-rotto` e di `buio-fronte` in `SCENE_RECT` | 0 < rotto < integro: nello stato 3 alcune spie sono spente | KO |
| `ossa` | `chiari` di `buio-fronte` e di `buio-fronte-nudo` in `VISOR_RECT`; `luci` di `buio-fronte-nudo` in `SCENE_RECT` | integro ≥ `OSSA_MIN`, nudo = 0 (senza elmo nessuna visiera accesa); luci del nudo ≥ `NUDO_MIN` (le luci del telaio) | KO |
| `prima` | `luci` di `buio-prima` in `SCENE_RECT` | = 0: il disegno del braccio solo non accende altre ossa (la spia dell'avambraccio resta fuori dall'inquadratura, §16) | ok |
| `ricarica` | righe con `Reloaded resource packs` in `client.log`; `luci` di `ricarica-retro` e di `buio-retro` in `SCENE_RECT`; `chiari` di `ricarica-fronte` in `VISOR_RECT` | una riga; ricarica ≥ `LUCI_RETRO_MIN` e \|ricarica − buio\| ≤ buio / 20; chiari ≥ `OSSA_MIN` | KO |
| `telaio` | `luci` di `buio-telaio` in `SCENE_RECT` | ≥ `TELAIO_MIN` | KO |
| `notte` | `luci` di `notte-retro` in `SCENE_RECT` | ≥ `LUCI_RETRO_MIN` | KO |

Righe `ok <nome>: …` / `KO <nome>: … (atteso …)` da `verdict` di `measure_lib.sh`, poi `OK <variante>: scatti in <cartella>` (uscita 0) o `FAIL <variante>: <motivi>` (uscita 1), come `m4a_shots.sh`, compresi gli scatti mancanti e gli avvisi in `log-check.txt`; uscita 2 per un uso sbagliato. `M4D_SOLO_CONTROLLI=1` salta l'esecuzione e rifà i controlli sugli scatti che la cartella ha già. Da guardare, non misurati: `luce-*` (la tuta di giorno, come prima), `buio-*` e `ricarica-*` (le luci al loro posto: cella e spie rosse, il vetro della visiera verde scuro), `notte-retro`.

---

### Task 1: Le misure delle luci e la sequenza della 4d, che su `main` fallisce

**Files:**
- Modify: `tools/client/arm_measure.sh` (le misure `luci` e `chiari`, l'uso, il commento in testa, il selftest)
- Create: `tools/client/m4d_shots.sh`
- Modify: `tools/client/measure_lib.sh` (il commento in testa: anche `m4d_shots.sh`)
- Modify: `tools/client/client_shot.sh` (il selftest: `"@tieni F5 0.2"` e `"@tieni F3+t 0.3"` fra i passi giusti)
- Modify: `tools/client/README.md` (le righe d'uso di `m4d_shots.sh` e delle due misure; il paragrafo di `m4d_shots.sh`, nella forma di quello di `m4a_shots.sh`; `measure_lib.sh` e i tasti del selftest)

**Interfaces:**
- Produces: `bash tools/client/arm_measure.sh luci|chiari <scatto.png> [<LxA+X+Y>]` con le righe di "Le due misure nuove"; `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>` con i nove controlli della tabella e `M4D_SOLO_CONTROLLI=1`; in testa allo script `SCENE_RECT`, `VISOR_RECT` e le cinque soglie con il valore della prova accanto, che il Task 2 rimisura.

- [ ] **Step 1: le cinque uscite nuove nel selftest.** In `selftest()` di `arm_measure.sh` la costruzione di `buio.png` e le cinque righe `expect` della tabella.
- [ ] **Step 2: il selftest fallisce.** Run: `bash tools/client/arm_measure.sh --selftest` — Expected: uscita 1, con `misura sconosciuta 'luci'` fra le uscite trovate.
- [ ] **Step 3: le due misure** in `arm_measure.sh`, nella forma di `magenta`.
- [ ] **Step 4: il selftest passa.** Run: `bash tools/client/arm_measure.sh --selftest` — Expected: `OK arm_measure`.
- [ ] **Step 5: `m4d_shots.sh`.** Testa con l'uso, i passi numerati come in "La sequenza" e i controlli descritti come in `m4a_shots.sh` (che cosa misura ciascuno e perché); `unset EXO_SHOT_SERVER_CONFIG EXO_SHOT_CLIENT_PREFS`; le misure con `measure_lib.sh` (`measure` impostato prima del `source`); il conto delle righe di `client.log` con `grep -c`.
- [ ] **Step 6: i controlli sulle cartelle della prova, senza client.** Per ciascuna delle due cartelle che dà chi coordina, una copia in una cartella temporanea, con `buio-retro.png` copiato anche come `notte-retro.png` (la prova non ha la notte). Run: `M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh 1.21.1-neoforge <copia>` — Expected: con lo strato nove `ok` e `OK 1.21.1-neoforge`, con le misure della tabella; senza lo strato `ok giorno`, `ok prima`, gli altri sette `KO` e `FAIL 1.21.1-neoforge: controlli falliti: luci fronte stati ossa ricarica telaio notte`, uscita 1.
- [ ] **Step 7: il client vero su `main`, la prova che fallisce.** Run: `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-neoforge <cartella>` — Expected: come la cartella senza strato dello Step 6, con `luce-retro` 2771 e `buio-retro` 0, nessun avviso in `log-check.txt` e una riga `Reloaded resource packs` in `client.log`.
- [ ] **Step 8: i documenti e il selftest dei passi.** `client_shot.sh --selftest` con i due passi nuovi; `README.md` e il commento di `measure_lib.sh`. Run: `bash tools/client/client_shot.sh --selftest` — Expected: `OK passi`.
- [ ] **Step 9: i comandi di fine task** (Global Constraints), poi il commit:

```bash
git add tools/client/arm_measure.sh tools/client/m4d_shots.sh tools/client/measure_lib.sh tools/client/client_shot.sh tools/client/README.md
git commit -m "test: le luci della tuta nel client vero (misure luci e chiari, sequenza m4d_shots.sh, rossa su main)"
```

### Task 2: Lo strato luminoso sulle quattro varianti

**Files:**
- Modify: `src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java` (lo strato e il Javadoc della classe)
- Modify: `src/main/java/com/toxineren/exoframes/compat/client/SuitRenderer.java` (il Javadoc di `render`: non più "una sola passata")
- Create: `src/test/java/com/toxineren/exoframes/art/GlowMaskTest.java`
- Modify: `docs/compat.md` (la sezione di `SuitRenderer`: la passata delle luci, le differenze chiuse, la condizione, i limiti della decisione 6 del §16; la riga di `SuitRenderer` nella tabella delle differenze)
- Modify: `docs/arte/README.md` (la riga della maschera), `tools/art/README.md` (la maschera è per lo strato della mod, non per `AutoGlowingGeoLayer`; la regola per chi ridipinge la tuta)
- Modify: `tools/client/m4d_shots.sh` (le soglie misurate), `tools/client/README.md` (i numeri misurati)
- Create: `docs/test-in-gioco/m4d-screenshot/` (dodici scatti di riferimento)

**Interfaces:**
- Consumes: `m4d_shots.sh` e le misure `luci` e `chiari` del Task 1.
- Produces: in `SuitRendererImpl`, `private static final ResourceLocation GLOW_TEXTURE = Ids.of("textures/entity/exoframe_glowmask.png")` e la classe annidata `private static final class GlowLayer extends GeoRenderLayer<SuitModelItem>`, aggiunta nel costruttore con `addRenderLayer(new GlowLayer(this))` subito dopo `super(new SuitModel())`.

- [ ] **Step 1: `GlowMaskTest`**, accanto a `ExoframeGeometryTest` (che legge lo stesso atlante), con le due PNG lette dal classpath con `ImageIO` (`/assets/redstone_exoframes/textures/entity/exoframe.png` e `.../exoframe_glowmask.png`):
  - `maskHasTheAtlasSize`: larghezza e altezza della maschera uguali a quelle dell'atlante (512×512);
  - `maskAlphaIsZeroOrOpaque`: l'alfa di ogni texel della maschera è 0 o 255;
  - `litTexelsCopyTheOpaqueAtlas`: per ogni texel della maschera con alfa 255, il texel dell'atlante nello stesso posto ha alfa 255 e lo stesso RGB (il messaggio nomina il primo texel sbagliato, u e v);
  - `maskLightsSomeTexels`: almeno un texel con alfa 255.
- [ ] **Step 2: i quattro test passano già.** Run: `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.art.GlowMaskTest'` — Expected: `BUILD SUCCESSFUL`, 4 test. Tengono ferme le proprietà su cui lo strato conta, che la maschera di oggi ha (848 texel accesi); la prova che fallisce di questa parte è `m4d_shots.sh` del Task 1.
- [ ] **Step 3: lo strato** in `SuitRendererImpl`. `GlowLayer.render`: se `renderType` è null GeckoLib non ha disegnato la tuta, e lo strato non disegna; altrimenti `RenderType glow = getRenderer().getRenderType(animatable, GLOW_TEXTURE, bufferSource, partialTick)`, poi `getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glow, bufferSource.getBuffer(glow), partialTick, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, …)` con il colore di `getRenderer().getRenderColor(animatable, partialTick, packedLight)` (`argbInt()` su `>=1.21`, i quattro float nel ramo commentato, come in "Fatti di GeckoLib"), poi `if (bufferSource instanceof MultiBufferSource.BufferSource batch) batch.endBatch(glow);`. Javadoc di `GlowLayer`, in poche righe: perché funziona (maschera con i colori dell'atlante e trasparenza 0 o 255, il tipo di disegno della tuta e quindi la stessa profondità, luce piena); la precondizione (il lotto delle luci arriva alla scheda dopo quello della tuta e con lo stesso stato: il gioco base disegna la tuta alla richiesta del buffer delle luci, e `endBatch` disegna subito le luci); perché è l'ultimo strato (dopo la sua richiesta il buffer della tuta non si usa più: uno strato nuovo va aggiunto prima e chiede il suo buffer); perché non `AutoGlowingGeoLayer` né `AutoGlowingTexture`, nemmeno in futuro (la maschera ha il nome che `AutoGlowingTexture` cerca; design M4 §16); un'eccezione nella passata delle luci arriva, come una del disegno della tuta, ai chiamanti del renderer (`SuitDraw`, `FirstPersonArm`), che la scrivono una volta nel log (`Suit rendering failed`). Nel costruttore, sopra `addRenderLayer`, una riga: resta l'ultimo strato. Nel Javadoc della classe il paragrafo "Comportamento" dice le due passate e "Differenze chiuse" aggiunge il colore di `reRender`.
- [ ] **Step 4: le quattro varianti compilano e i JUnit passano.** Run: il comando di build dei Global Constraints — Expected: `BUILD SUCCESSFUL`; 411 JUnit per variante.
- [ ] **Step 5: la sequenza su 1.21.1-neoforge e le soglie.** Run: `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh 1.21.1-neoforge <cartella>` — Expected: nove `ok`, `OK 1.21.1-neoforge`, misure uguali a quelle della prova. Ogni soglia si riscrive dal valore misurato (con la regola dei Global Constraints) e il valore va accanto; un valore diverso dalla prova va nel rapporto, con lo scatto.
- [ ] **Step 6: le altre tre varianti.** Run: la stessa sequenza su `1.20.1-forge`, `1.20.1-fabric`, `1.21.1-fabric`, una alla volta — Expected: nove `ok` e `OK <variante>` su ciascuna. Se una variante fallisce, il task si ferma e lo riporta con gli scatti e il log: togliere lo strato da una variante (decisione 5 del §16) lo decide chi coordina, non il task.
- [ ] **Step 7: gli scatti di riferimento.** Da `1.20.1-forge` e da `1.21.1-neoforge`: `buio-retro`, `buio-fronte`, `buio-fronte-rotto`, `buio-fronte-nudo`, `buio-telaio`, `notte-retro`, copiati in `docs/test-in-gioco/m4d-screenshot/<variante>-<scatto>.png`; guardati uno per uno (le luci al loro posto, il telaio nudo senza visiera).
- [ ] **Step 8: i documenti.** `compat.md`, `SuitRenderer.java`, `docs/arte/README.md`, `tools/art/README.md` e il paragrafo di `m4d_shots.sh` nel `README.md` del client, con i numeri misurati sulle quattro varianti. In `compat.md` la decisione 1 del §16 (tipo e colore dal renderer, `endBatch`, ultimo strato) e i limiti della decisione 6, con le mod che riordinano i disegni e i pacchetti di risorse che ridipingono la tuta; in `tools/art/README.md` la regola per chi ridipinge la tuta: la sua maschera, della stessa grandezza, con i texel accesi copiati dal suo atlante e trasparenza 0 o 255. Nessun file dica più "una sola passata" o che la maschera è per lo strato luminoso di GeckoLib: `grep -rn 'una sola passata\|strato luminoso di GeckoLib' src docs/compat.md docs/arte tools` non trova nulla, e `grep -rn 'AutoGlowing' src docs/compat.md docs/arte tools` trova solo il Javadoc di `GlowLayer` dello Step 3 e, al più, una frase di `compat.md`: dove si dice perché non si usa.
- [ ] **Step 9: i comandi di fine task**, poi il commit:

```bash
git add src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java src/main/java/com/toxineren/exoframes/compat/client/SuitRenderer.java src/test/java/com/toxineren/exoframes/art/GlowMaskTest.java docs/compat.md docs/arte/README.md tools/art/README.md tools/client/m4d_shots.sh tools/client/README.md docs/test-in-gioco/m4d-screenshot
git commit -m "feat: le luci della tuta accese al buio, con uno strato della mod sulle quattro varianti"
```

### Task 3: Le sequenze di prima sulle quattro varianti, il server dedicato e la checklist della 4d

**Files:**
- Create: `docs/test-in-gioco/m4d-grafica.md`
- Modify: `docs/test-in-gioco/m4c-hud.md` (riga 11: il percorso giusto è Opzioni... → Grafica... → Scala, Options... → Video Settings... → GUI Scale; "Scala dell'interfaccia" non c'è nel gioco in italiano)
- Modify: `tools/client/README.md` (solo se un numero delle sequenze di prima cambia)

**Interfaces:**
- Consumes: lo strato del Task 2 e `m4d_shots.sh` con le sue soglie.

- [ ] **Step 1: le sequenze che disegnano la tuta** (design §16, decisione 7), sulle quattro varianti, una esecuzione alla volta: `m3a_shots.sh`, `m3b_shots.sh`, `m3c_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`, `m4c_shots.sh`. Expected: il riepilogo di `m3a_shots.sh` tutto `OK`; `m3b_shots.sh` e `m3c_shots.sh` `OK <variante>: scatti in <cartella>`; per le altre tre ogni controllo `ok` e `OK <variante>`. Un controllo che cambia esito o un numero che cambia di più dell'arrotondamento fra due esecuzioni ferma il task: va nel rapporto, con gli scatti; nessuna variante perde lo strato in questo task (decisione 5 del §16: lo decide chi coordina).
- [ ] **Step 2: l'anteprima della stazione, uguale al pixel.** Per `1.20.1-forge` e `1.21.1-neoforge`, per `stazione-aperta`, `scelta-torso`, `smontato` e `rinforzato`. Run: `bash tools/client/arm_measure.sh differenza <cartella>/<scatto>.png docs/test-in-gioco/m4a-screenshot/<variante>-<scatto>.png 184x232+596+74` — Expected: `pixel=0 riquadro=0x0+0+0` negli otto confronti (nell'interfaccia la tuta è già a luce piena: la seconda passata ridisegna gli stessi colori).
- [ ] **Step 3: il server dedicato**, avviato e fermato sulle quattro varianti, una alla volta: `eula=true` in `versions/<v>/run/eula.txt` (l'accettazione dell'EULA di Minecraft per il server locale di prova); prima di ogni avvio `rm -rf versions/<v>/run/world` (fuori dal repository); poi `./gradlew --console=plain :<v>:runServer` fino a `Done (`, e `stop` — Expected: arriva a `Done (`; `python3 -I tools/check_log.py client --variant <v> versions/<v>/run/logs/latest.log` non stampa nulla ed esce con 0 (lo strato è codice client: il server non lo carica).
- [ ] **Step 4: la checklist `docs/test-in-gioco/m4d-grafica.md`**, nella forma di `m4c-hud.md` (§5.19 del design), da seguire alla lettera dall'assistente sul PC, che non può fare domande: ogni passo dice il comando, il tasto o l'etichetta esatta, che cosa si deve vedere e che cosa annotare quando il risultato non è noto in anticipo.
  - Intestazione: per l'assistente sul PC, i quattro jar di produzione della parte 4d (ramo `m4-stazione`, o `main` dopo l'unione), e come riconoscerli: al buio la cella sulla schiena della tuta è accesa, rossa.
  - "Cosa c'è da vedere": la cella, le spie e il vetro della visiera accesi al buio e di notte, sulla tuta indossata, sul telaio nudo (le sue spie), sul telaio piazzato, nel braccio in prima persona (la spia dell'avambraccio si vede solo in qualche posa: il passo 7 lo chiede) e nell'anteprima della stazione (che è già a luce piena); sempre accese, anche senza cella o a 0 RE (domanda 13); alcune spie spente nei pezzi critici e rotti; il vetro della visiera verde scuro anche acceso; le facce rivolte in basso più scure (l'ombreggiatura del gioco base).
  - "Cosa non c'è ancora (non è un errore)": la 4b (riparazione, kit, verniciatura, preset); le animazioni (4e); moduli e decalcomanie (M5); le luci su supporti per armature e icone degli oggetti, che non disegnano la tuta.
  - "Già verificato nella sessione cloud": i quattro `GlowMaskTest`; la tabella dei nove controlli di `m4d_shots.sh` con l'esito sulle quattro varianti; le sei sequenze di prima (3a, 3b, 3c, 3d, 4a, 4c) verdi e l'anteprima della stazione uguale al pixel; il server dedicato; e ciò che il cloud non prova (una scheda grafica vera, i jar di produzione, i pacchetti di shader, le altre mod di grafica, i fotogrammi al secondo, la nebbia e gli effetti, le altre scale dell'interfaccia, un pacchetto di risorse, un secondo giocatore).
  - "0. Preparazione" come in `m4c-hud.md`, ripetuta e non rimandata, con un punto in più prima di sostituire i jar: con i jar che le istanze hanno ora, se sono di una parte dalla 3b in poi (senza lo strato; altrimenti quelli di `main` prima dell'unione di questa parte, presi come al punto A), un mondo di prova nuovo e piatto, di notte (`/time set midnight`, `/gamerule doDaylightCycle false`), venti telai piazzati con `/exoframe debug place rottame` tutti in vista da un punto; annotare coordinate e direzione (F3) e i fotogrammi al secondo dopo un minuto fermi. Il passo 13 rifà la stessa misura con i jar nuovi.
  - I passi, in quest'ordine: (1) avvio, e nel log nessuna riga con `Suit rendering failed` o `Suit geometry has no bones` (il `Select-String` di `m4c-hud.md`); (2) di giorno, la tuta indossata in terza persona (F5): uguale a prima; (3) al buio, in una stanza chiusa scavata sottoterra o costruita con `/fill` come nella sequenza, con la luminosità del gioco predefinita (Opzioni... → Grafica... → Luminosità: "Predefinita", come negli scatti): la tuta integra da dietro e di fronte, da confrontare con `m4d-screenshot/<variante>-buio-retro.png` e `-buio-fronte.png`; (4) `/exoframe debug wear rottame 3`: meno spie, come `-buio-fronte-rotto.png`; (5) `/exoframe debug wear nudo`: le spie del telaio, nessuna visiera, come `-buio-fronte-nudo.png`; (6) il telaio piazzato al buio (`/exoframe debug place rottame`), come `-buio-telaio.png`; (7) il braccio in prima persona al buio: a mano vuota, colpendo l'aria a mano vuota e con una mappa tenuta a due mani; nessuna luce sospesa davanti alla camera; annotare se la spia dell'avambraccio si vede e, se si vede, se è accesa; (8) F3+T, poi un pacchetto di risorse attivato e disattivato: le luci restano accese; (9) di notte all'aperto (`/time set midnight`), come `-notte-retro.png`; (10) sott'acqua di notte, con la cecità (`/effect give @s minecraft:blindness 30`) e con l'effetto Oscurità (`/effect give @s minecraft:darkness 30`), in terza persona: le luci spariscono nella nebbia con la tuta, senza buchi; con Oscurità si abbassano con il mondo (accettato); (11) in terza persona, al buio: con `/effect give @s minecraft:invisibility 30` la tuta resta, come un'armatura del gioco base su un giocatore invisibile, e le luci con lei (poi `/effect clear @s`); con `/gamemode spectator` né tuta né luci, nessuna luce sospesa (il gioco base non disegna gli strati di uno spettatore; poi di nuovo `/gamemode creative`); (12) le scale dell'interfaccia 1, 3 e 4 (Opzioni... → Grafica... → Scala, Options... → Video Settings... → GUI Scale): l'anteprima della stazione e la tuta nell'inventario, nessun bordo spostato attorno alle luci; (13) nel mondo della preparazione, dallo stesso punto e con la stessa direzione, di notte: i fotogrammi al secondo (F3) dopo un minuto fermi, annotati accanto a quelli dei jar di prima, e se le luci di tutti i venti telai sono accese; un calo di un quinto o più è da riportare (decisione 6 del §16); (14) la stazione: i fotogrammi al secondo da un punto con venti stazioni posate in vista (`/give @s redstone_exoframes:station 20`), annotati accanto a quelli dello stesso punto prima di posarle; poi una stazione posata a cavallo del bordo di un chunk (F3+G mostra i bordi), guardata da vicino da ogni lato, di giorno e al buio: nessun puntino di luce o di cielo lungo la base e fra le due metà, nessuna fessura (uno screenshot per lato); (15) con le mod di grafica che il proprietario usa di solito, se ci sono sul PC (Sodium o Embeddium, ImmediatelyFast, Entity Texture Features ed Entity Model Features, OptiFine su 1.20.1-forge, Iris od Oculus con gli shader spenti): i passi 3 e 13 con tutte insieme; se una tuta o un telaio ha le luci spente, di nuovo con una mod alla volta, annotando per ciascuna accese o spente; senza quelle mod, "non provato"; (16) con un secondo giocatore, se c'è: la sua tuta al buio, accesa; altrimenti "non provato"; (17) alla fine, il comando del log del passo 1.
  - "Cosa riportare" (anche i fotogrammi al secondo dei passi 13 e 14, le mod del passo 15, con la versione, e per ciascuna luci accese o spente) e "Domande per il proprietario": la 12 (il vetro della visiera acceso) e la 13 (luci senza energia), con i passi che le mostrano; per la grafica di stazione e HUD della prima metà della 4d valgono le note in testa a `m4a1-banco.md`, `m4a-stazione.md` e `m4c-hud.md`.
- [ ] **Step 5: i comandi di fine task**, poi il commit:

```bash
git add docs/test-in-gioco/m4d-grafica.md
git commit -m "docs: checklist della parte 4d (m4d-grafica.md): le luci della tuta sul PC"
```

---

## Decisioni del piano (dove il design tace o va precisato)

1. **Lo strato è una classe annidata di `SuitRendererImpl`**, non un file a sé: è una passata del renderer della tuta, nomina tipi di GeckoLib (solo in `compat/impl/`) e usa la vista del disegno in corso, che sta nel renderer.
2. **Con `renderType` null lo strato non disegna.** GeckoLib passa null quando non ha disegnato la tuta; lo strato luminoso di GeckoLib fa lo stesso controllo sul proprio tipo. Con il renderer della tuta non succede (il tipo dell'armatura non è mai null): è una guardia, non un caso provato.
3. **Tipo di disegno e colore della passata delle luci li dà il renderer** (`getRenderType` con la maschera, `getRenderColor`), come `defaultRender` per la tuta: oggi `armorCutoutNoCull` e bianco nelle due versioni; se un giorno la passata della tuta cambia, quella delle luci la segue (design §16, decisione 1). Le tinte dei pezzi arrivano dalle ossa come nel disegno della tuta.
4. **La maschera tiene il nome `exoframe_glowmask.png`**, anche se nessuno la cerca più per nome: cambiarlo toccherebbe generatore, `check_art.sh` e documenti per nulla.
5. **`m4d_shots.sh` usa i nomi degli scatti della prova**, così i suoi controlli si provano senza client sulle cartelle della prova, con e senza lo strato (Task 1, Step 6), prima di provarli sul client vero.
6. **La notte è nuova rispetto alla prova:** la luce piena satura la tabella delle luci alla luce dei blocchi 15, a qualunque ora, quindi di notte all'aperto il conto è quello del buio; prova le luci fuori dalla scatola, con un cielo vero. Se il Task 2 misura altro, il numero va nel rapporto.
7. **`prima` controlla il braccio in prima persona solo per assenza** (nessun rosso lampada sullo schermo): la spia dell'avambraccio non entra nell'inquadratura (§16), quindi la presenza delle luci in quel disegno la guarda la checklist (passo 7, in pose che alzano l'avambraccio). Se non si vede in nessuna posa, saltare lo strato nel disegno del braccio risparmierebbe una passata: è una scelta del proprietario, non di questa parte.
8. **`GlowMaskTest` sta in `art/`**, accanto a `ExoframeGeometryTest`, e non nomina lo strato: la regola 4 vieta `compat.impl` fuori da `compat/`, e il percorso della maschera è un contratto fra il generatore e lo strato, provato dal client vero.
9. **Sei scatti di riferimento per variante**, di 1.20.1-forge e 1.21.1-neoforge come nelle parti di prima: quelli che la checklist confronta.
10. **Le domande 12 e 13 restano aperte** con il valore di oggi; la checklist le porta al proprietario con i passi che le mostrano.
11. **Lo strato disegna il suo lotto subito dopo `reRender`** (`endBatch`, solo se il buffer è un `MultiBufferSource.BufferSource`; con il contorno dell'effetto `minecraft:glowing` è un `OutlineBufferSource` e resta l'ordine del gioco base). Nel gioco base il numero dei disegni non cambia; si toglie il caso di un'altra mod che, fra la tuta e la richiesta di buffer successiva, cambia lo stato prima che le luci arrivino alla scheda (design §16, decisione 1).
12. **Nessuno scatto con due tute nello stesso disegno.** Ogni disegno della tuta finisce i suoi due lotti prima di tornare (la richiesta del buffer delle luci disegna la tuta, `endBatch` le luci), quindi nel gioco base due tute non si mescolano; i venti telai della checklist lo guardano sul PC (passo 13), anche con le altre mod (passo 15). Uno scatto così cambierebbe gli scatti della prova del §16, su cui si provano i controlli senza client (Task 1, Step 6).
13. **`GlowLayer` è l'ultimo strato del renderer** (design §16, decisione 1): lo dicono il Javadoc e la riga sopra `addRenderLayer`, per chi aggiungerà gli strati di M5.
14. **Il costo dello strato si misura contro i jar di prima, con una soglia** (design §16, decisione 6): la stessa scena di notte con venti telai, prima con jar senza lo strato e poi con quelli nuovi; un calo di un quinto o più fa del salto dei cubi senza texel accesi il primo task della parte dopo. I passi 11 (invisibilità e spettatore) e 14 (venti stazioni, una stazione a cavallo del bordo di un chunk) prendono le prove sul PC che le unità della grafica della 4d avevano lasciato aperte (design §17).
