# Lente `requisiti`

Esito: **with fixes**. Ogni promessa di §14 è fatta nel codice ed è tenuta da un test, da un controllo sugli scatti o dal generatore, oppure è dichiarata come cosa da guardare; nessun ruling è contraddetto e nulla delle parti prima si è rotto in silenzio. Resta una frase falsa nel README della radice, ripetuta in tre checklist, che si corregge con poche parole; l'unione resta legata alle corse finali del Task 12.

## requisiti-1 (minor, in_this_piece, documento (la frase riguarda tutte e quattro le varianti)): Il README dice che a 6 blocchi il pesante "si vede intero, piedi compresi": guardando dritto i piedi restano tagliati dal bordo dello schermo

`README.md:11`

- **Che cosa succede.** Chi legge il README indossa il pesante, preme F5 e guarda dritto davanti a sé, cioè la prima cosa che fa chiunque: il pesante è tagliato in basso, con le punte dei piedi fuori dallo schermo. Con F5 due volte, di fronte, il taglio è un po' più grande. Se ne accorge chi confronta il README con il gioco. La stessa frase sta in tre checklist, dove serve a riconoscere i jar: docs/test-in-gioco/m4p3-grafica-pesante.md:5 ("la vedi intera, piedi compresi. Con i jar di prima ... i piedi restano fuori dallo schermo: allora questa checklist non si fa") e :17, m4p1-pesante-dentro-e-fuori.md:33, m4p2-pesante-banco-e-stazione.md:11. Nessuna dice di guardare in giù, quindi con i jar giusti uno dei tre segni sembra quello dei jar vecchi.
- **Prove.** README.md:11: "in terza persona la telecamera ... sta a 6 blocchi invece dei 4 del gioco, così il pesante si vede intero, piedi compresi". Conto con la geometria vera (geo/exoframe_heavy.geo.json, scala 3, occhi a 4,455, campo visivo 70, 960x540, client/BuildLook.java:57 fattore 1,5): da dietro a 0 gradi la tuta va dalla riga 240 alla 592 su 540, quindi mancano 52 pixel su 352 (0,31 blocchi di piedi); a 5 gradi in giù ne mancano 32, a 10 gradi 13, e sta tutta dentro solo da 14 gradi in giù (riga 538). Di fronte a 0 gradi arriva alla riga 605, e ci sta solo guardando in su di 18 gradi. Nel client vero è lo stesso: lo scatto a inclinazione 0 su 1.21.1-neoforge (m4p3/t13/viste/viste-1.21.1-neoforge/03-rientro.png, nel blocco appunti) mostra i piedi tagliati dal bordo, e così l'immagine mandata al proprietario (docs/superpowers/specs/anteprime/2026-12-24-m4p3/telecamera.png). Lo contraddicono anche il design §14.12, riga 1140 ("lo vede quasi intero"), e tools/client/README.md, che dice che i piedi ci stanno da circa 15 gradi.
- **Smentite provate.** Il campo visivo del gioco è verticale, quindi la misura della finestra non cambia nulla; solo un campo visivo più largo di quello predefinito li farebbe entrare. Anche il telaio di oggi a 4 blocchi ha i piedi tagliati a 0 gradi (riga 563 su 540): il numero 6 è quello voluto e non va cambiato, è sbagliata solo la frase. Il passo 2 della checklist nuova guarda 20 gradi in giù, e lì è vera. Pistoni, spallacci e dita bastano a riconoscere i jar, perciò resta minore. Non è fra i minori 1-40 né fra le voci di final-fix-brief-resto.md: la voce 12 tocca la stessa riga 11, ma per il mixin della portata.
- **Rimedio.** Solo testo, insieme alla voce 12, che tocca la stessa riga. README.md:11: "così il pesante si vede quasi intero, e intero, piedi compresi, guardando un po' in giù". Nelle checklist, dove la frase riconosce i jar: "premi F5 e guarda un po' in giù (una ventina di gradi)"; alla riga 17 di m4p3-grafica-pesante.md "si vede quasi intero", come nel design §14.12. Nessun test da aggiungere.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Non sono riuscito a smentirlo. Ho riletto `Camera.setup` e `getProjectionMatrix` nei jar di 1.20.1-forge e 1.21.1-neoforge: occhi, rotazione (di fronte imbardata + 180 e inclinazione cambiata di segno), passo indietro della distanza chiesta, campo visivo verticale. Poi ho rifatto la proiezione con uno script mio sulla geometria del repository. Con il campo visivo predefinito, 70, e lo sguardo dritto, la tuta va dalla riga 240 alla 591,6 su 540 da dietro, e fino alla 605,4 di fronte. Ci sta tutta solo da 14 gradi in giù da dietro, e da circa 17 in su di fronte.

Gli scatti veri tornano:
- a 20 gradi in giù la tuta finisce alla riga 515 (calcolata 516);
- a 0 gradi tocca il bordo con i piedi tagliati su tutte e due le versioni: `03-rientro.png` su 1.21.1-neoforge (65 pixel di tuta nell'ultima riga) e `12c-torso-retro.png` su 1.20.1-forge (69);
- con il telaio nudo di fronte, `12-piedi-fronte.png`, i piedi non si vedono per niente.

Nessuna decisione vuole quella frase, e tre testi del repository la contraddicono:
- `camera.md:259`, il documento che ha scelto il 6: "Da 7 in su se si vogliono i piedi nello schermo guardando dritto (a 6 ci stanno da circa 15 gradi in giù)";
- `tools/client/README.md:245`: "ci stanno da circa 15";
- il design §14.12, riga 1140: "quasi intero".

Il numero 6 è giusto e non va toccato: anche il telaio di oggi a 4 blocchi ha i piedi tagliati guardando dritto (riga 563, o 594 con gli effetti sul campo visivo accesi). La frase manca dai minori 1-40, dalle voci di `final-fix-brief-resto.md` e dalla revisione del Task 13, e sul ramo di lavoro (54165cd) c'è ancora in tutti e quattro i file.

Resta minore. Nelle tre checklist è il primo controllo che si fa, e un mondo nuovo comincia con lo sguardo dritto. Però pistoni, spallacci, dita e il peso dei jar bastano a riconoscerli, e il passo 2 (20 gradi, con F1) è giusto.

Una correzione al rilievo: i "0,31 blocchi di piedi" non mi tornano. Ne mancano 0,72 alla profondità dei talloni e 0,25 al centro della tuta. Non cambia il giudizio, ma quel numero non va copiato nei documenti.

**Sul rimedio**: La direzione è giusta (solo testo, il 6 non si tocca), ma le frasi proposte vanno cambiate, perché introdurrebbero due errori nuovi.

1. **README.** "Intero, piedi compresi, guardando un po' in giù" è vero solo da dietro. Di fronte guardare in giù peggiora il taglio: il fondo passa dalla riga 605 alla 680 a 20 gradi, e in `12c-torso-fronte.png`, a 15 gradi in giù, sono tagliati anche gli stinchi. Lì bisogna guardare in su.

2. **Checklist.** "Premi F5 e guarda in giù una ventina di gradi" non basta con l'interfaccia visibile. La barra degli oggetti comincia alla riga 496 e i piedi a 20 gradi finiscono alla 515, quindi ne copre la parte bassa (`09-notte-accesa-retro.png`). Lo dice la checklist stessa, riga 84. Senza F1 servono circa 26 gradi, e da 33 in su i piedi si vedono anche con i jar di prima: la finestra utile è stretta.

Correzione migliore, e più piccola:
- **`README.md:11`**: "così il pesante si vede quasi intero", le parole del design §14.12, senza angoli. Si fa insieme alla voce 12, che tocca la stessa riga.
- **`m4p3-grafica-pesante.md:17`**: "si vede quasi intero (guardando dritto i piedi restano tagliati dal bordo, come nel telaio di oggi)".
- **Le tre frasi che riconoscono i jar** (`m4p3-grafica-pesante.md:5`, `m4p1-pesante-dentro-e-fuori.md:33`, `m4p2-pesante-banco-e-stazione.md:11`): togliere "e la vedi intera, piedi compresi", e nella prima anche "e i piedi restano fuori dallo schermo". Pistoni, spallacci e dita contro scatole lisce bastano, e la telecamera la prova già il passo 2, con F1 e l'angolo giusto. Se si vuole tenere il segno dei piedi: "F1, F5 e guarda in giù di 20-30 gradi".

Altri posti da cambiare non ne ho trovati: `prove.md:250` e il passo 2 danno l'angolo, e lì la frase è vera.

Non può rompere nulla: nessuno script e nessun test legge queste frasi. Va fatto prima di `main`, perché il README è pubblico e le checklist si usano sul PC subito dopo. Le corse finali non devono aspettarlo e non c'è niente da rifare. `m4p3-grafica-pesante.md` la tiene chi coordina, quindi quelle due righe vanno con la ripresa del Task 13.

**Come chiarirlo**:

## Minori rimandati


## Visti e lasciati

- docs/compat.md:318, "guardando dritto se ne vede la metà di sopra" con la telecamera a 4 blocchi: il conto dà fra il 54 e il 66 per cento; è un arrotondamento a parole e non inganna nessuno.
- Le impronte approvate dal proprietario non le confronta più nessun controllo automatico: tools/check_art.sh le stampa e confronta i file con il generatore. È deciso e scritto (design §14.6, M4p3-24, E11).
- Telecamera che salta di 2 blocchi quando si entra e si esce, tuta tutta nera con la cecità, propri suoni più bassi di 1,4 decibel: accettati e dichiarati in design §14.8.
- Testa del pilota che esce dalla schiena guardando molto in su, cosce davanti alla finestra da accovacciati, fessura di 0,25 pixel davanti al pavimento dell'abitacolo: accettati in design §14 e nei ruling, e scritti nella checklist.
- Il pennello, che la domanda del proprietario non nominava: deciso con E15 e scritto in design §14.15, con i limiti in creativa e al bordo dichiarati in docs/compat.md.
- Le nove sequenze delle parti prima non rifatte con la grafica nuova: scelta di §14.10. Il diff la regge, perché SuitDraw, SuitBoneRules, exo.py ed ExoframeGeometryTest non sono toccati, e il telaio di oggi è confrontato al pixel dal controllo oggi.
- L'icona dell'oggetto pesante ancora segnaposto (content/ModItems.java:25) e "texture provvisorie" in README.md:31: parlano delle icone e delle facce del caricatore, non della grafica del pesante (design §8).
- Codice del pezzo non chiesto da una frase del design: metodi senza chiamanti tolti da PilotPose, piccole correzioni degli script, @attendi 1 in hit_floor per una gara vecchia. Nulla che un giocatore veda, e chi mantiene ci guadagna.
- Bozza del messaggio finale (fuori dal repository): dice tutto ciò che §14.1 vuole, tranne che con una tinta sola sulle due zone la differenza di luce fra i due telai sparisce. È solo una nota per chi coordina.

## Controllati e giusti

- §14.1-14.4, la grafica approvata: heavy.py rieseguito nella mia cartella ridà i tre file del gioco byte per byte; impronte 3f9fa27f174102e5, 6de9c9050a11c682, 084f9a230016c2fd. La tengono tools/check_art.sh:76-92 e la CI (.github/workflows/build.yml:34).
- §14.4, occhi rossi, occhi rotti spenti e cella accesa: GlowMaskTest.java:113, HeavyGeometryTest.java:376 e il controllo occhi di tools/client/m4p3_shots.sh.
- §14.5-14.6, nomi di terzi: names.py --selftest dà OK su 47 casi; nessun nome in tools e in src/main/resources; le 12 PNG nuove non hanno metadati.
- §14.7, ossa, perni, ingombri, 116 cubi ruotati, atlante 1024 e quattro stati: rifatti i conti sul file; li tengono HeavyGeometryTest.java:174-470 e SuitScaleTest.java:125.
- §14.8, la telecamera: SuitCamera.java:42 e :61, BuildLook.java:57 (1,5) e :42 (1 per il telaio di oggi), i due CameraDistance12*Mixin; li tengono SuitCameraTest.java:18 e :26, BuildLookTest.java:19 e :43, i controlli telecamera e indossato di m4p1_shots.sh.
- §14.13, il pilota accovacciato: PilotPose.java:128 lo sposta e SuitLayer.java:55-60 lo toglie alla tuta; l'oggetto resta nel pugno; nel telaio di oggi lo spostamento è zero e la posa non si tocca. Lo tengono PilotPoseTest.java:202, :224 e :252 e il controllo accovacciato.
- §14.15, la portata: SuitReach.java:40-58 è una regola sola, chiamata da HeavyReach.java:67, ItemReachMixin.java:33 (require = 4) e BrushReach120Mixin.java:25; la tengono SuitReachTest.java:17 e :26, HeavyFrameGameTests.java:1333 e :1346 e il passo della barca di m4p1_shots.sh.
- §14.15 e docs/compat.md, i 61 blocchi del secchio e i 37 mirati al bordo su Fabric 1.20.1: rifatto il conto, tornano.
- §2.6, il telaio di oggi: FrameAttributes, SuitRendererImpl, PlayerRendererMixin e GameRendererReachMixin cambiano solo nei commenti; BuildLook.STANDARD ha i valori neutri; lo tengono i controlli oggi e china-oggi.
- Configurazioni dei mixin, build.gradle.kts:213-230, tools/check_jars.sh:117-303 e la sezione Mixin di docs/compat.md nominano le stesse classi, variante per variante.
- Atlante in tools/art/README.md (righe 0..223, 224..255, 256..447 e i tre stati sotto; 45 e 67 righe usate): uguale al file.
- Facce e luci in docs/compat.md:217 e design §7.10 (2672 e 2824 facce, 64 e 16 texel accesi per il telaio e per i pezzi): ricontate sul file.
- Conteggi dei test (516 JUnit, 318 in mondo) in README, checklist e design: tornano con il sorgente.
- Punto 3: nessun ruling (M4p3-1..30, E1..E23) è contraddetto dal codice finito, e nessun costo si è rivelato un altro.
- Punto 4: stazione, inventario, HUD, suoni e config non hanno codice cambiato; gli effetti indiretti della telecamera (suoni propri, cecità) sono dichiarati in §14.8.
- Punto 5: in codice, strumenti, README e docs/compat.md nulla chiama ancora segnaposto la grafica del pesante, né dà la telecamera del pesante a 4 blocchi o i secchi fermi a 5,0.
- Attese dei quattordici task del piano confrontate con rapporti e registro: raggiunte, salvo i numeri del Task 12 ancora in corso.
- Nota: la mia prima esecuzione di heavy.py (02:31 UTC) ha lasciato nel clone fermo due cartelle ignorate da git, tools/art/__pycache__ e tools/art/heavy_design/__pycache__. Non le ho tolte; nessun file seguito da git è cambiato.

## Non controllati

- Uno spettatore che segue un altro giocatore nel pesante (telecamera a 6 blocchi, §14.8): lo tiene solo la lettura di SuitCamera.java:42 con SuitCameraTest; tools/client/README.md lo dichiara non provato. Lo chiude uno scatto con due client.
- La portata di secchi e pennello in creativa nel client vero (§14.15): la regola è provata da SuitReachTest, il gioco no. Lo chiudono un secchio e un pennello usati in creativa al bordo della mira su 1.20.1-forge e 1.20.1-fabric.
- Le sequenze finali sulle altre tre varianti e i server dedicati: è il Task 12 in corso. Ho visto solo 1.21.1-fabric, tutta verde (m4p1 19 controlli, m4p2 6, m4p3 5).
- I fotogrammi al secondo con venti pesanti in vista e la fluidità in movimento (§6.3, §7.10): nel cloud il disegno è software. Lo chiude il passo 18 della checklist nuova sul PC.
- L'avvio dei quattro jar di produzione con i mixin nuovi: qui ho letto il codice e tools/check_jars.sh. Lo chiude il passo 1 della checklist.
