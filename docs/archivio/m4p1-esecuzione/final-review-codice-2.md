# Revisione finale della seconda metà della 4p-1: area codice e build

Base `8594e14` (`main`), head `62fe37b`. I percorsi Java sono relativi alla radice dei package della mod, come nel piano; i JUnit sotto `test/`.

**Come ho letto.** Il pacchetto `final-review-codice-2.diff` per intero, in quattro passate: disegno (pilota, mano, braccio, testa), portata (attributi, `HeavyReach`), registrazione e `AimLog`, test. I file di build, i mixin e le loro configurazioni non cambiano in questa metà (`git diff --stat` vuoto). Non ho rifatto suite: i 481 JUnit per variante li ho riletti nei rapporti XML già su disco, senza fallimenti; i 296 test in mondo vengono dal rapporto del Task 10.

**Fuori dal pacchetto ho aperto, ciascuno per un rischio preciso:**

- `mixin/client/fabric/GameRendererReachMixin.java`, `docs/compat.md:302-308` e `:448-452`: la scelta sulla priorità del mixin, che design §11 lascia a questa revisione.
- `frame/SuitTick.java`, `frame/WornState.java`, `frame/SuitSize.java`, `client/SuitLayer.java`, `client/BuildLook.java`: chi mette e toglie la portata, e da dove il client legge la corporatura.
- Le classi del gioco (javap, 1.20.1 e 1.21.1, con le patch di Forge e NeoForge) e le sorgenti di GeckoLib 4.8.4 e 4.9.3: le regole della distanza, e il limite della testa nelle due passate.
- `tools/client/m4p1_shots.sh:567-581` e il passo 24 della checklist: che cosa prova il percorso sulla portata.

**Quattro avvii del client**, per un dubbio a cui nessuna esecuzione rispondeva (Important 1): solo 1.20.1-fabric, senza server, in un worktree temporaneo su `62fe37b`, poi tolto. Il checkout, l'indice, HEAD e i rami sono com'erano. Log e mod di prova nel blocco appunti della sessione, cartella `rev2/` (`probe/`, `evidence/`).

### Strengths

1. **La portata segue la corporatura senza casi speciali.** È un campo degli effetti, quindi la regola di oggi che rimette gli attributi quando gli effetti cambiano la mette e la toglie da sola. Con bonus 0 `setBonus` non chiede nemmeno l'istanza dell'attributo: su Forge 1.20.1 chi ha solo il telaio di oggi non riceve e non salva nulla di nuovo, e `reachModifiersFollowTheBuild` lo controlla prima del primo pesante, l'unico momento in cui il controllo può fallire.
2. **Le regole di `HeavyReach` sono funzioni pure con prove che fallirebbero una per una**, compreso un blocco che solo gli occhi accovacciati scartano e il caso a 8 esatti dai piedi. Ho rifatto quei conti e tornano. I punti d'ingresso sono sottili, non lanciano, e senza il pesante restituiscono il valore ricevuto.
3. **Il telaio di oggi è quello di prima.** Le forme senza tabella passano da `BuildLook.STANDARD` con le stesse espressioni; `BuildLookTest` e `FrameBuildTest` fissano quei numeri senza tolleranza. Mixin, pacchetti, registro, oggetti e risorse di oggi non compaiono nel diff.
4. **Il limite della testa vale davvero nelle due passate.** Nelle due versioni di GeckoLib `reRender` richiama `preRender`, che chiama `applyBaseTransformations` senza condizioni. `SuitRendererImplTest` prova il metodo vero del renderer, non solo la formula.
5. **DEC-23 rispettato**: sul client la corporatura viene solo dalla vista del segnaposto, da `SuitSize.build` o dal tipo dell'entità.
6. **`AimLog`** senza la proprietà non registra nessun ascoltatore: nessun costo per tick. Le righe di log nuove sono solo i due ERROR nei `catch` previsti dal piano.
7. **`HeavyPlaceholderGeometryTest`** ora vuole la forma esatta di ogni osso: un buco, un cubo di troppo o un rientro mancato lo fanno fallire, e l'eccezione della zona `n` è per nome e con il valore preciso.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

**1. Su 1.20.1-fabric il client non si avvia se un'altra mod usa la stessa costante di `GameRenderer.pick`, e l'errore nomina la nostra.**

- **Dove:** `mixin/client/fabric/GameRendererReachMixin.java:27` (priorità predefinita) e `:34` (`@ModifyConstant` sul 9,0). Il file è della prima metà, quindi è già su `main`; questa metà non lo peggiora, ma design §11 lascia qui la decisione sulla priorità.
- **Che cosa.** `@ModifyConstant` è esclusivo: se due mod lo mettono sulla stessa costante, una perde. A parità di priorità perde chi si applica dopo, e Fabric Loader applica le mod in ordine alfabetico di id. Se l'altra viene prima di `redstone_exoframes`, il nostro aggancio si scarta e il nostro `require` 1 ferma il gioco.
- **Provato**, con una mod di prova separata (`reach-probe`: stessa costante, priorità predefinita, nessun `require`) e l'ordine delle mod di produzione:

  | Il nostro mixin | Il client | L'aggancio dell'altra mod |
  |---|---|---|
  | com'è | **non parte**: `Critical injection failure ... exoframes$entityRangeSqr ... GameRendererReachMixin from mod redstone_exoframes` | applicato |
  | `priority = 1500` | parte | scartato con un WARN, per tutti, anche senza il pesante |
  | `@ModifyExpressionValue` al posto di `@ModifyConstant` | parte, nessun WARN | applicato, il nostro dopo il suo |
  | tutte e due le modifiche, e la mod di prova che prende anche il double della portata sui blocchi | parte, nessun WARN | applicati tutti e due, i nostri per ultimi |

- **Perché conta.** Cambiare quella costante è un modo normale di allungare la portata su Fabric 1.20.1, che non ha attributi. Ho letto la sorgente pubblica di una libreria che lo fa: stesso metodo, stessa costante, priorità predefinita, nessun `require`, id prima del nostro. Altre mod la portano nel proprio jar [quanto è diffusa non l'ho misurato]. Chi la installa insieme a noi non arriva al menu, anche se non indossa mai il pesante.
- **`docs/compat.md:449` dice il contrario.** Secondo quella deduzione, con un'altra mod senza `require` e di priorità non superiore vincerebbe il nostro valore. A parità di priorità è falso quando l'altro id viene prima.
- **La politica di design §3.4 resta.** `defaultRequire` 1 serve a fermare il client quando un'altra mod riscrive `pick` e il punto non c'è più. Qui il punto c'è: il conflitto nasce dal tipo di aggancio che abbiamo scelto.
- **Come sistemare: sì alla priorità, ma insieme all'aggancio componibile.** Due righe, con `require` 1 com'è:
  - `:34`: `@ModifyExpressionValue(method = "pick(F)V", at = @At(value = "CONSTANT", args = "doubleValue=9.0"))`. Fabric Loader porta con sé l'annotazione dalla 0.15 e la mod chiede almeno la 0.16. Compila senza dipendenze nuove, e `remapJar` scrive `method_3190(F)V` e `class_757`, come vuole (e3).
  - `:27`: `@Mixin(value = GameRenderer.class, priority = 1500)`. Chiude anche il caso silenzioso di `docs/compat.md:450`: il 5,75 del pesante resta, e senza il pesante passa il valore dell'altra mod.
  - Poi il Javadoc della classe, `docs/compat.md:449-452` e la riga di design §11.
- **Se si vuole toccare una riga sola**, la sola priorità evita il crash con mod senza `require`, ma spegne la loro portata sulle entità per tutti.
- **Che cosa non ho provato:** la mira nel gioco con l'aggancio nuovo; ho guardato l'avvio e la classe trasformata. Dopo la modifica servono la build di 1.20.1-fabric, `check_jars.sh` e `m4p1_shots.sh 1.20.1-fabric` (l'esecuzione C legge la mira).

**2. Su Fabric 1.20.1, con il pesante, secchi, barche, ninfee e bottiglie non arrivano dove arriva la mira, e nessun documento lo dice.**

- **Dove:** `client/HeavyReach.java:119-121` porta la mira a 5,75, ma questi oggetti non usano il blocco mirato. Rifanno un raggio proprio dagli occhi, sui due lati, in `Item.getPlayerPOVHitResult`, che il mixin non tocca.
- **Che cosa** [javap]. Quel raggio è `blockInteractionRange()` su 1.21.1 e `BLOCK_REACH` + 0,5 su Forge 1.20.1, quindi 5,75 e 6,25 con il pesante. Su Fabric 1.20.1 è la costante 5,0.
- **L'effetto** [calcolo, non provato nel client]. Sul pavimento un secchio arriva a 2,27 blocchi in orizzontale, contro 3,63 su 1.21.1 e 4,23 con il telaio di oggi sulla stessa variante. Dal centro di un blocco si mirano 37 blocchi del pavimento; su 12, tutti quelli a tre blocchi, si vede il contorno ma il secchio non fa nulla, in silenzio.
- **Perché conta.** È un gesto comune, e il contorno promette qualcosa che non succede: proprio ciò che gli scarti di design §3.4 vogliono evitare. Al proprietario, con la domanda 5, sono stati detti il cerchio più piccolo e gli 8 blocchi dai piedi, non questo.
- **Come sistemare.** Prima dell'unione basta scriverlo: `docs/compat.md` ("Limiti noti e rinvii"), design §11 e una riga per 1.20.1-fabric nel passo 24 della checklist. Il rimedio vero è un secondo mixin, comune ai due lati, su quella costante; design §1.4 e §3.4 oggi ne ammettono uno solo, quindi è una scelta del proprietario per una parte dopo.

#### Minor (Nice to Have)

1. **Con 4,5 il percorso non ha più un bersaglio oltre la portata sulle entità.** Prima il coniglio in piedi, a 4,241, era il caso negativo di 3,85; ora tutti i bersagli vivi si colpiscono (`tools/client/m4p1_shots.sh:567-581`, fuori dal mio pacchetto). Sulle tre varianti con gli attributi il 4,5 esatto lo prova il test in mondo. Su Fabric 1.20.1 il client vero prova solo che la portata è almeno 4,241; il limite in alto resta alla funzione pura di `HeavyReachTest`. Basta una mira in più su un'entità fra 4,6 e 5,7, attesa `MISS`. Conviene farlo con l'Important 1, che cambia proprio quell'aggancio.
2. **Il culling di chi indossa il pesante (0,8) non ha ancora una prova.** La revisione della prima metà la chiedeva al primo task che riapriva `HeavyFrameGameTests`; il Task 7 l'ha riaperta senza aggiungerla, e design §11 (riga 680) la manda alla 4p-2. Se l'ondata rifà i test in mondo è un'asserzione in `heavyWearerHasTheHeavyBoxAndEyes`; altrimenti può aspettare.
3. **`client/HeavyReach.java:30-31` promette troppo.** "Nemmeno quando il server vede un cambio di posa prima del client" non vale se il server è già a carponi e il client ancora in piedi, come dicono design §10.2 e `docs/compat.md:304`. Mezza frase.
4. **`compat/impl/client/SuitRendererImpl.java:6` è il primo import da `compat/` verso `client/`** (`BuildLook`): ora i due package dipendono l'uno dall'altro. Lo impone il piano e non ha effetti nel gioco; nessuna azione ora. Se il renderer avrà bisogno di altri numeri, `BuildLook` va spostata accanto a `SuitView`.

### Deferred minors of the task reviews (your area)

| Minor rimandato | Verdetto | Ragione |
|---|---|---|
| Task 10: `client/PilotPose.java:77-78`, la domanda 6 "ancora aperta" | **fix before merge** | È falso dal 18/12: il proprietario ha scelto che il pilota si veda. Togliere anche "sempre nascosto sarebbe una riga". |
| Task 6: `HeavyPlaceholderGeometryTest.java:472-473`, "il braccio in prima persona non e' piu' grosso" | **fix before merge** | È falso: 249 pixel contro 231. Vale solo per il bordo verso la barra, come dice ora design §4.5. |
| Task 6: `PilotPoseTest.java:165-169`, il ciclo che non può fallire | **fix before merge** | Confronta un metodo con quello che lui stesso chiama, e il Javadoc (`:156`) dice "al bit". Basta confrontare con la formula di oggi scritta con `SuitScale.S` e `SuitScale.PILOT_RAISE_PX`. |
| Task 6: messaggi delle asserzioni in italiano (`PilotPoseTest.java:190`, `:260`; `FirstPersonArmTest.java:168`) | **fix before merge** | La regola del piano li vuole in inglese e le righe sono state riscritte qui. Tre stringhe, in file che l'ondata apre comunque. |
| Task 6: `PilotPose.beforeHandTransform` e `afterHandTransform` senza chiamanti (`:177`, `:214`) | can stay | Nessun effetto, e le vuole il piano. Anche `raise(PoseStack)` (`:131`) è senza chiamanti: se si tolgono, si tolgono tutte e tre. |
| Task 7: il ramo di `setBonus` "bonus 0 con il modificatore presente" senza una prova | can stay | Oggi nessun percorso ci arriva: la corporatura di un record non cambia, e ogni cambio di telaio passa da `clear`. |
| Task 7: `setBonus`, `applyReach` e `clearReach` quasi uguali nei due rami | can stay | È il costo delle direttive in un file solo; i due rami prendono tipi diversi. |
| Task 7: `failureLogged` non volatile | can stay | Lo tocca solo il thread di disegno; nel caso peggiore, una riga di log in più. |
| Task 7: colpo rifiutato in silenzio con pose diverse e occhi a carponi (Fabric 1.20.1) | can stay | Dura uno o due tick, non si perde nulla e il colpo si ripete. Uno scarto toglierebbe colpi buoni nella posa stabile. È scritto in design §11 e nel passo 27. |
| Task 5: la griglia di `assertFillsItsShape` senza i piani rientrati | obsolete | Corretto in `a7d487f`: `insetEnvelope` è nella griglia (`:561`) e il Javadoc lo dice (`:545`). |
| Task 5: righe di 121 e 122 caratteri in `HeavyPlaceholderGeometryTest` | obsolete | Nessuna riga del file supera più i 120 caratteri. |
| Task 8: `AimLog` cita "DEC-39" | obsolete | Tolto in `cba5995`. |

**Ruling dell'area.** D'accordo con T6-0 (i tre switch restano: sono esaustivi, e una corporatura nuova non compila senza i suoi file), con T6-2 per `PilotPose.applies` (nessun chiamante, e la condizione dei punti d'ingresso è la stessa) e con T7-1 (4,5 e 20,25 sono coerenti in codice, test e Javadoc). Gli altri ruling non sono di quest'area.

### Declined to judge

- In creativa su Fabric 1.20.1 il pesante mira a 5,0, quindi sul pavimento a 2,27 blocchi, con gli scarti attivi: lo sceglie design §3.4.
- Su Fabric 1.20.1 gli occhi in piedi contano anche da accovacciati, quindi dal bordo non si scava il secondo strato sotto i piedi: lo sceglie design §3.4, contro i cambi di posa.
- Su Forge 1.20.1 un contenitore con il centro oltre 9,25 blocchi dai piedi si apre e si richiude subito [javap: distanza dai piedi, portata + 3,5]: è una regola del loader, e serve un contenitore a più di nove blocchi d'altezza.
- Uno spettatore con il pesante su Fabric 1.20.1 mira a 5,75: con gli attributi succede anche sulle altre varianti, e uno spettatore non cambia nulla nel mondo.
- Mantello, pappagalli e frecce che seguono il pilota e non la tuta: questione aperta da M3, con lo stesso codice del telaio di oggi.
- Il braccio accanto alla barra con altre scale dell'interfaccia, finestre o campi visivi: design §10.4 lo dà per non provato.
- Le strisce delle facce sullo stesso piano (T5-1, T5-3) e la testa del pilota da accovacciati: scelte sul segnaposto, che la 4p-3 sostituisce.
- Il mixin nel jar di produzione di 1.20.1-fabric: lo prova il PC (passi 1, 24 e 25).
- Geometria generata, PNG, script, README e checklist: sono dell'altra area. Ne ho letto solo ciò che ho nominato sopra.

### Assessment

**Ready to merge:** With fixes

**Reasoning:** Il codice della seconda metà fa ciò che design e piano chiedono, con prove che possono fallire e il telaio di oggi intatto. Prima dell'unione vanno decisi e chiusi l'avvio di 1.20.1-fabric accanto a un'altra mod sulla stessa costante (due righe, già provate) e il limite dei secchi su quella variante (da scrivere), insieme ai quattro ritocchi rimandati.
