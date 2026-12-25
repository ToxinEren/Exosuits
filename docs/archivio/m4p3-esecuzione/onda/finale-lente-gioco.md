# Lente `gioco`

Esito: **with fixes**. Nel codice del gioco non ho trovato difetti: la telecamera, il pilota accovacciato e la grafica vera reggono in tutti i casi seguiti, e il telaio di oggi resta uguale al bit. Prima dell'unione va chiuso il minore 22, i file che i test leggono fuori da src/ non dichiarati a Gradle, perché può dare verde su una cosa rotta.

## Minori rimandati

- 19: **obsolete**. Chiuso alla testa: la Javadoc di PlayerRendererMixin.java:20-24 nomina il sollevamento e lo spostamento di chi è accovacciato, e dice che le due traslazioni spariscono con il pop, com'è il codice; la stessa frase vecchia non è rimasta altrove (PilotPose, SuitLayer, docs/compat.md:295 parlano già di due).
- 22: **fix before merge**. Ancora aperto: tasks.test in build.gradle.kts:180-186 non dichiara i file letti fuori da src/ e gradle.properties:3 accende la cache, quindi un test che dovrebbe cadere resta verde da FROM-CACHE; l'elenco del minore è completo, i file sono quattro (tools/art/exo.py e tools/art/heavy_design/checks.py da SuitScaleTest:30 e :33, tools/art/gui_map.json da GuiMapTest:33, docs/arte/README.md da TierPaletteTest:19) e bastano poche righe di inputs.files.

## Visti e lasciati

- Salto di 2 blocchi della telecamera mettendo o togliendo il pesante, o morendoci dentro, con la terza persona già accesa: voluto (design §14.8, docs/compat.md:316).
- Chi passa a spettatore con il pesante addosso ha la telecamera a 6 blocchi senza tuta disegnata: già visto e giudicato innocuo (ricognizione camera.md:270); SuitSize non guarda la modalità anche per gli occhi.
- Spettatore di un telaio piazzato o di un mob a 4 blocchi: decide l'entità seguita, scritto in docs/compat.md:316.
- Un'altra mod che riscrive Camera.setup ferma il client all'avvio: politica dichiarata dei mixin della mod, provata su due varianti (docs/compat.md:469).
- Mantello, pappagalli sulle spalle e frecce conficcate seguono il pilota e non la tuta, anche con lo spostamento da accovacciato: aperto e dichiarato dal design del telaio di oggi (2026-11-13-m3-telaio-design.md:319 e :368), si decide con le foto al PC.
- Pilota accovacciato che entra fino a 1,03 px nelle anche e nelle cosce della tuta, e testa che esce dalla schiena guardando in su da 35 gradi: misurati e accettati (design §14.13).
- Ombra a terra con il raggio del gioco base per le due corporature: scelta scritta nella Javadoc di ExoframeEntityRenderer.
- Icona del pesante ancora segnaposto nell'inventario e nella scheda creativa: voluto (design §8, §14.14).
- La passata delle luci ridisegna tutti i cubi (il 5,7 % di facce in più): si decide con la prova al PC (design §14.4, §14.11).
- Pixel chiaro isolato (706, 496) in braccio-pesante: ruling E12.
- Nessuna prova dice che le toppe usate sono opache, o che quelle di p1 e p2 sono grigie: una toppa trasparente sarebbe un buco, una colorata prenderebbe la tinta sbagliata. Non è un rilievo: nella grafica di oggi non succede (contato su tutte le toppe usate, scarto dei canali al più 2), il generatore scrive alfa 255 su ogni faccia, le impronte fermano i file e il design §14.6 lascia i toni fuori dai controlli.
- Una rotazione sola con il segno sbagliato, e le toppe specchiate del lato sinistro, non le pretende nessuna prova: già ruling E11 e minore 25.
- Il riquadro di culling di chi indossa il pesante (mezzo lato 1,7 con il margine del gioco) lascia fuori al più 0,04 blocchi di braccio a certi giri del busto: numero del design §3.3, con il segnaposto erano 0,09; si vedrebbe solo sull'ultimo pixel del bordo dello schermo.
- Le rotazioni dei cubi sono le prime della mod (116, il telaio di oggi e il segnaposto non ne avevano), quindi un cammino nuovo di GeckoLib: riletto nei sorgenti delle due versioni, è lo stesso codice.

## Controllati e giusti

- src/main/java/com/toxineren/exoframes/mixin/client/CameraDistance120Mixin.java:24-29 e CameraDistance121Mixin.java:25-30: nel bytecode dei quattro jar Camera.setup mette da parte l'entità prima di ogni conto e chiama getMaxZoom una volta sola, solo in terza persona, dopo il ribaltamento della vista da davanti; il fattore vale quindi una volta sola da dietro, da davanti, accovacciati, a carponi, a nuoto, in sella, in volo con le elitre e morendo; a letto in prima persona la chiamata non c'è.
- src/main/java/com/toxineren/exoframes/client/SuitCamera.java:42-61: decide l'entità seguita; nessuna delle due versioni smorza la distanza, quindi non c'è un mezzo passaggio da sbagliare; muri, soffitti bassi e stanza della stazione la accorciano come sempre, perché gli otto raggi del gioco vengono dopo il fattore.
- docs/compat.md:313-316, 369, 469-471: su NeoForge l'evento della distanza e l'attributo della scala vengono prima del fattore, su Forge 1.20.1 e Fabric nessun evento la tocca; le frasi sulle altre mod (ModifyArg, ModifyConstant, Redirect) reggono con il modo in cui Mixin sceglie l'argomento.
- src/main/resources-mc1.20.1/redstone_exoframes.mixins.json:16 e src/main/resources-mc1.21.1/redstone_exoframes.mixins.json:16: ogni versione elenca solo il suo mixin della telecamera, nella sezione client; il server dedicato non lo carica.
- src/main/java/com/toxineren/exoframes/client/PilotPose.java:128, 170-187, 273-282: 4,931 e 5,753 rifatti dai numeri di HumanoidModel.setupAnim letti nei jar (0,5 radianti; busto 3,2; testa 4,2; braccia 5,2); la condizione è player.isCrouching(), la stessa con cui il gioco prepara il modello, per chi gioca e per gli altri giocatori.
- src/main/java/com/toxineren/exoframes/client/SuitLayer.java:55-60: la tuta toglie lo stesso spostamento con gli stessi argomenti nello stesso disegno, e SuitDraw.draw non lancia, quindi il pop arriva sempre.
- src/main/java/com/toxineren/exoframes/client/PilotPose.java:151-156 e 303-312: l'oggetto resta nel pugno della tuta, (±10; -6,531; -5,753) da accovacciati, come dice docs/compat.md:296; il cannocchiale all'occhio segue la testa del pilota.
- Disegno del giocatore (LivingEntityRenderer.render nei jar): armatura, oggetto in testa, mantello, elitre, pappagallo, frecce, pungiglioni, giro del tridente e riflesso stanno dentro la posa del pilota e si spostano con lui; nome, fuoco e ombra stanno fuori e restano dove sono. Vale uguale per gli altri giocatori e per la schermata dell'inventario.
- src/main/java/com/toxineren/exoframes/client/SuitPreview.java:66-88: anteprima della stazione e telaio piazzato non hanno un pilota e non passano dal codice nuovo; l'ingombro della grafica vera è identico a quello del segnaposto (±9,5 px, alta 28, da -5,25 a 4,75), quindi i 22 pixel per blocco e il ritaglio valgono ancora.
- src/main/java/com/toxineren/exoframes/client/BuildLook.java:42-45, PilotPose.java:183-187, SuitCamera.java:61: per il telaio di oggi si moltiplica per 1,0, si sottrae zero e non si chiama translate; il push in più copia la matrice e SuitDraw la ricopia: uguale al bit (design §2.6).
- src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json: 86 ossa con i perni della mod; nelle quattro condizioni nessuna delle 1787 facce tolte lascia un buco, nemmeno con le membra che si muovono; nessun cubo staccato; nessuna coppia di piani visibili sotto 0,05 px.
- Cubi ruotati e UV con larghezza negativa: BakedModelFactory e rotateMatrixAroundCube sono uguali in GeckoLib 4.8.4 (1.20.1) e 4.9.3 (1.21.1), quindi quello che si è visto su 1.21.1-neoforge vale anche per le varianti 1.20.1.
- src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:150 e 201: ogni disegno rimette la visibilità di tutte le ossa, quindi uno stato non lascia pezzi accesi nel disegno dopo; le decalcomanie restano nascoste, come oggi.
- src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:229-275: maschera con alfa 0 o 255 e colori uguali all'atlante, 128 texel accesi nel pesante e 848 oggi, due facce degli occhi spente nello stato 3; i limiti scritti accanto a UNLIT_COLOR tornano.
- src/main/java/com/toxineren/exoframes/client/FirstPersonArm.java:210-230: in prima persona il gioco prepara un modello non accovacciato, quindi lo spostamento non entra nel braccio; il palmo cade sul cubo del palmo della geometria vera.
- src/main/java/com/toxineren/exoframes/compat/impl/client/SuitModel.java:27-32: percorsi espliciti per corporatura; GeckoLib rilegge il modello a ogni disegno e ricollega le ossa quando l'oggetto cambia, quindi un pacchetto di risorse che sostituisce i tre file e una ricarica funzionano.
- src/test/java/com/toxineren/exoframes/art/HeavyGeometryTest.java:174-470, GlowMaskTest.java:53-113, client/PilotPoseTest.java:202-252, SuitCameraTest, BuildLookTest, AimLogTest, SuitScaleTest: ogni prova può cadere per il difetto che nomina e nessun giro è a vuoto; restano solo i minori 22, 23 e 25 e il ruling E11.
- docs/compat.md, tutte le righe aggiunte (197, 209, 217, 257, 259, 263, 269, 285, 295, 296, 313-321, 369, 469-471) contro il codice della testa: nessuna falsa.
- Resti del segnaposto: del pesante ne parlano ancora solo tools/client (in riscrittura) e i documenti datati; src/, docs/compat.md, tools/art, tools/README.md e README.md no.

## Non controllati

- Il pesante accovacciato con un oggetto in mano nel client vero, cioè la terza chiamata a isCrouching(): lo decide lo scatto china-pugno della seconda metà del Task 10.
- Telecamera e pilota accovacciato nel client vero sulle due varianti Fabric, che finora hanno solo la compilazione, i nomi nei jar e il bytecode: lo decidono i controlli telecamera e accovacciato nelle corse finali sulle quattro varianti.
- La grafica vera con i cubi ruotati nel client di 1.20.1: letta solo nel codice di GeckoLib 4.8.4; lo decide uno scatto del pesante piazzato su 1.20.1-forge o 1.20.1-fabric.
- Pacchetto di risorse che sostituisce i tre file e ricarica con F3+T: letti nel codice di GeckoLib, non provati; lo decide una ricarica nel client con un pacchetto di prova.
- Quanto pesa la passata delle luci con venti pesanti a schermo: lo decide la prova al PC già prevista.
- JUnit, jar e test in mondo non rifatti da me, perché Gradle era vietato: li decide la CI, verde su cb09c2c secondo il registro.
