# Rapporto: l'ondata finale della seconda metà della 4p-1

Stato: DONE_WITH_CONCERNS. Tutte le 14 voci sono fatte e provate, e le prove della sezione D sono verdi; l'HEAD finale è `de6f820`, e i quattro giri nel client vero sono sul commit prima, `13db75e`, da cui cambiano solo cinque righe di due documenti. Il dubbio che conta è il primo dell'ultima sezione. Ramo `m4p1-pesante`, BASE `62fe37bf476b58d568df976090184570a3e6cfb3`. Requisiti: `final-fix-brief-2.md` (questa cartella), con i paragrafi dei due rapporti di revisione che cita. Nessun push, nessun amend, niente in `graphify-out/`, nessun `graphify update`.

Commit:

- `25ab758` client, gametest: la mira del pesante su Fabric 1.20.1 si concatena con quella di altre mod, e il culling del pesante indossato in un test (voci 1, 3, 4, 5; sette file);
- `a1b1004` tools: Xvfb con -noreset in client_shot.sh, una mira oltre la portata sulle entita' in m4p1_shots.sh, e i testi di mosso, del segnaposto e dei README (voci 2, 6, 7, 8, 9, 11, 13; sette file);
- `13db75e` docs: il segno del guasto nei passi 26 e 27 della checklist del pesante, le altre mod sulla mira, il limite dei secchi su Fabric 1.20.1 e i riporti di design §11 (voci 10, 12, 14; tre file);
- `de6f820` docs: la checklist del pesante e design §11 dicono solo cio' che si e' visto nella prova dei soffitti e del secchio (voci 10 e 14; due file).

`<o2>` = `<scratchpad>/ondata2`: le prove usa e getta, fuori dal repository.

## A. Codice

### 1. Il mixin della portata su 1.20.1-fabric

`GameRendererReachMixin.java`: `@ModifyExpressionValue(method = "pick(F)V", at = @At(value = "CONSTANT", args = "doubleValue=9.0"))` al posto di `@ModifyConstant`, e `@Mixin(value = GameRenderer.class, priority = 1500)`; `require` com'era; Javadoc della classe con il perché.

**Nessuna dipendenza nuova.** I file `fabric-loader-<versione>.json` di Fabric elencano MixinExtras 0.3.0 per il loader 0.15.0, 0.4.0 per lo 0.16.0 e 0.5.5 per lo 0.20.1, con cui si compila; per lo 0.14.25 niente. La mod chiede almeno lo 0.16.0.

**La prova**, con una mod usa e getta separata (`<o2>/prova/`, id `prova_mira`, che viene prima di `redstone_exoframes`; `@ModifyConstant` sulla stessa costante dello stesso metodo, priorità predefinita, nessun `require`), il solo client di sviluppo di 1.20.1-fabric, `-Dfabric.debug.disableModShuffle=true` e le classi trasformate esportate (`<o2>/prova/avvio.sh <nome> <jar>`):

| Il nostro mixin | L'altra mod | Il client | Ordine degli agganci (javap della classe esportata) |
|---|---|---|---|
| di prima | `@ModifyConstant` | **non parte** (33 s): `@ModifyConstant conflict. Skipping ... GameRendererReachMixin ...`, poi `Critical injection failure: Constant modifier method exoframes$entityRangeSqr(D)D ... (0/1) succeeded` | — |
| nuovo | `@ModifyConstant` | parte (43 s), schermata del titolo; `check_log.py client` sul log esce con 0: oltre alle due righe note del correttore di dati, nessun WARN o ERROR che nomina la mod o i mixin | sulla costante: l'altro, poi il nostro |
| nuovo | `@ModifyConstant` e `@ModifyVariable` sul double dei blocchi | parte (41 s), come sopra | l'altro, poi il nostro, su tutti e due |
| nuovo | `@ModifyExpressionValue`, `@ModifyVariable`, `@Inject` in coda | parte (43 s), come sopra | sulla costante **il nostro, poi l'altro**; sul double e in coda l'altro, poi il nostro |
| nuovo, con la costante cercata cambiata in 9,5 (provvisorio) | nessuna | **non parte** (24 s): `Critical injection failure: Callback method exoframes$entityRangeSqr(D)D ... (0/1) succeeded` | — |

L'ultima riga prova che `defaultRequire` 1 della configurazione vale anche per l'annotazione di MixinExtras, cioè che la politica di design §3.4 resta.

**Nel gioco**, l'esecuzione C di `m4p1_shots.sh` (da sola, `<o2>/solo-c.sh`) su 1.20.1-fabric: `ok mira` con le quattordici mire. La stessa con l'altra mod caricata, che porta la mira a 7,0 sui blocchi e a 5,0 sulle entità: `ok mira`, le stesse quattordici, quindi il pesante tiene 5,75 e 4,5.

`check_jars.sh`: `OK jars`; nel jar di 1.20.1-fabric l'annotazione porta `method_3190(F)V`, il bersaglio `class_757`, la priorità 1500.

### 3. Il culling del pesante

`HeavyFrameGameTests.heavyWearerHasTheHeavyBoxAndEyes`: dopo le asserzioni sulla grandezza, `SuitSize.cullingBox` uguale al riquadro allargato di 0,8 per lato in orizzontale, alla stessa altezza; una frase nel Javadoc. Con `0f` al posto di `0.8f` in `FrameBuild.HEAVY` (provvisorio), `bash tools/run_gametests.sh 1.21.1-neoforge`:

```
redstone_exoframes:heavy_wearer_has_the_heavy_box_and_eyes failed at ...! heavy culling box not widened by 0.8 on the sides: AABB[...]
2 required tests failed :(
FAIL 1.21.1-neoforge: Gradle e' uscito con 1
```

(l'altro è `placed_heavy_has_its_box_and_culling`, che somma 0,5 allo stesso numero).

### 4. `HeavyReach.java`

Dopo "nemmeno quando il server vede un cambio di posa prima del client": "tranne nel tick o due in cui il server e' gia' a carponi e il client ancora in piedi (design exoframe pesante §10.2)".

### 5. I Minor rimandati

- `PilotPose.java`, Javadoc di `hiddenParts`: "il proprietario lo vuole cosi', domanda 6 di §3.12"; via "ancora aperta" e "sempre nascosto sarebbe una riga".
- `HeavyPlaceholderGeometryTest.java`, Javadoc di `forearmIsNoWiderThanTheRealOne`: "verso la barra degli oggetti il braccio in prima persona non e' piu' grosso; verso destra lo resta, 249 pixel contro 231".
- `PilotPoseTest.java`, `heavyHandShiftUsesTheHeavyScaleAndRaise`: i sei perni contro la formula di oggi scritta con `SuitScale.S` e `SuitScale.PILOT_RAISE_PX` (la stessa di `4d3749a`), per la forma con la tabella `STANDARD` e per quella senza tabella; il Javadoc lo dice. Che ora possa fallire: con la formula riordinata (`raise - k * 24 + k * y`, provvisoria) fallisce solo questo test, su un bit (`expected: <Shift[x=-3.25, y=1.3000002, z=0.0]> but was: <Shift[x=-3.25, y=1.3, z=0.0]>`); il ciclo di prima confrontava il metodo con se stesso.
- I tre messaggi in inglese (`PilotPoseTest`, due; `FirstPersonArmTest`, uno). In più della lettera: anche il messaggio due righe sopra, nello stesso metodo ("mano di ... non trovata").

## B. Strumenti

### 2 e 7. `m4p1_shots.sh`

**La mira oltre la portata sulle entità.** Un secondo supporto per armature in 0,5 −60 4,5 (etichetta `far`), mirato in piedi con `0.0 31.7887`, raggio 4,765. Il suo punto più vicino sta a 4,749 dagli occhi (fra 4,6 e 5,7), e dietro di lui il raggio tocca terra solo a 8,457. Attesa `MISS` sulle quattro varianti; due clic di seguito, e sul server il supporto deve esserci ancora. Il calcolo ridà i numeri del supporto e del coniglio che ci sono già (`-90.0 42.3876`, 3,723; `90.0 68.8509`, 4,241). È nella testa dello script (bersagli, passo 2, tabella degli esiti, che cosa prova), in `AIM_TARGETS` e nei passi.

- Con il codice giusto, l'esecuzione C da sola: `oltre STANDING MISS` e `ok mira` su 1.20.1-fabric, 1.21.1-neoforge, 1.20.1-forge e 1.21.1-fabric.
- Che possa fallire, su 1.20.1-fabric con 5,0² al posto di 4,5² in `HeavyReach` (provvisorio): i due clic rompono il supporto, l'esecuzione si ferma (`comando rifiutato o non riuscito: "execute if entity @e[type=minecraft:armor_stand,tag=far]"`), e `KO mira` con `oltre STANDING MISS, non ENTITY minecraft:armor_stand`. Prova anche che il raggio incontra davvero il supporto.

**Il testo di `mosso`**: una guardia su uno scarto oltre 0,25 blocchi in un tick, non la grandezza del client, che da fermo prova `mira`. Ho riletto `handleMovePlayer` con javap sulle due versioni: soglia 0,0625 sul quadrato, scarto verticale azzerato, mai in creativa; velocità 0,2158 e 0,2806 per 0,85 = 0,18 e 0,24. Il paragrafo sul riquadro in movimento ora vale per le tre esecuzioni.

**"Non prova"**: secchi, barche, ninfee e bottiglie su 1.20.1-fabric.

**`SAME_FACTOR`**: 976 pixel uguali su 18075 contro i 903 ammessi, e 7003 per `nudo`, da rimisurare nella 4p-3. Rifatto il conto componendo le due braccia su una copia della cartella di 1.21.1-neoforge e rilanciando i soli controlli: `KO solo-tuta: sagoma=18075 uguali=976`, `KO nudo: ... uguali=7003`.

### 6. `client_shot.sh`

`-noreset` all'avvio di Xvfb. Alla prova dei tasti, se `xdotool` esce con un errore (con un tasto sconosciuto esce con 0) il messaggio è quello dello schermo. Provati tutti e due:

```
ERRORE: lo schermo :0 di Xvfb non risponde alla prova del tasto 'w' (Error: Can't open display: (null); vedi .../xvfb.log)     uscita 2
ERRORE: tasto sconosciuto per xdotool: 'Pippo' ((symbol) No such key name 'Pippo'. Ignoring it.)                                uscita 2
```

(il primo con un `xdotool` finto nel `PATH`, che cade alla prova dei tasti). Il giro sotto carico, tutto su un processore occupato (`taskset -c 0 bash <o2>/xvfb_giri.sh <giri> 1 [opzioni]`):

```
opzioni [], 1 processi: 299 errori in 900 giri, 103 s; giro 2: Error: Can't open display: (null)
opzioni [-noreset], 1 processi: 0 errori in 200 giri, 7 s
opzioni [-noreset], 1 processi: 0 errori in 900 giri, 36 s
```

"Xvfb che non parte o non risponde" anche nell'elenco delle uscite, nella testa dello script e nel README.

### 8 e 9. I commenti

- `m3d_shots.sh`: 10779 al posto di 10782; `m4c_shots.sh`: "da sei a otto minuti", con i tempi del 22/12 come nel README.
- `heavy_placeholder.py`: il sì c'è dal 18/12 e la grafica arriva con la 4p-3; "non e' piu' grosso" solo verso la barra. `bash tools/check_art.sh` → `OK art`: i tre file generati sono uguali.

## C. Documenti

### 10. La checklist

- **Passo 26:** il segno del guasto è sullo schermo. Con F3 aperto, al bordo dei tappeti e con W tenuto la riga dice sempre `XYZ: 23.600 / -60.00000 / 10.500`; se la vista trema, torna indietro di scatto o la riga non sta ferma il passo non è OK. La ricerca di "moved wrongly" resta: una riga presente non è OK, una riga assente non prova nulla.
- **Passo 27:** lo stesso, e lì "non è la latenza"; la riga da annotare sugli scatti vale lontano dai soffitti.
- L'elenco diceva "la X di F3 che si ferma al bordo dei tappeti" fra i segni del guasto: è il segno buono, come nel rapporto di revisione, e l'ho scritto così.
- **L'ho provato nel client di sviluppo** prima di scriverlo (usa e getta, `<o2>/prova_soffitti.sh`; in più di ciò che la sezione D chiede), in sopravvivenza, nove scatti con F3: sei con W tenuto, due con Ctrl e W, uno subito dopo:

  | Client | X di F3 al bordo | Controllo sul server a quel bordo | "moved wrongly" |
  |---|---|---|---|
  | 1.20.1-fabric | 23.600 in tutti e nove | superato | 0 |
  | 1.21.1-neoforge | 23.600 in tutti e nove | superato | 0 |
  | 1.20.1-fabric, con il solo client all'altezza del telaio di oggi (provvisorio) | 23.683, 23.600, 23.620, 23.683, 23.683, 23.620, 23.708, 23.620, 23.600; Y −59.93750 quando sta sul tappeto | superato | 0 |

  La terza riga conferma l'Important 1 degli strumenti: il guasto si vede sullo schermo, e né il log né il controllo di quel punto lo dicono.
- **Passo 14:** quattro strisce. **Passo 22:** la spada spunta a sinistra dal pugno lontano, in basso c'è un pezzo del piccone, ed è giusto così; la stessa mezza riga per il piccone, che è lo specchio (riguardati i due scatti della prova di allora).
- **Passo 24 e "La portata":** il limite dei secchi su 1.20.1-fabric, "non è un difetto da segnalare". Visto nel client di 1.20.1-fabric: sul terzo blocco (inclinazione 56) il contorno c'è e il secchio non versa nulla; sul secondo (66) sì.
- **"Già verificato":** quattordici mire; la riga `mosso` detta per quello che è; le prove qui sopra.

### 11 e 13. I README degli strumenti

Le voci dell'elenco: bersagli e mira nuova, righe `mira` e `mosso`, la virgola fra `indossato-*` e `cella-*`, "Non prova", "No data fixer registered" per i due tipi; in `tools/art/README.md` il sì del 18/12, le facce davanti dell'avambraccio (n −2, p1 −1,95, p2 −1,75) e l'eccezione di `n`.

### 12. `docs/compat.md`

- L'annotazione e la priorità nuove, con da dove viene MixinExtras.
- "Verifica": `mosso` detto per quello che è, `mira` fra ciò che prova il mixin nel client di sviluppo, i passi 1, 24 e 25 fra quelli che lo provano nei jar.
- "Limiti noti e rinvii": la voce su `GameRenderer.pick` riscritta con ciò che ho misurato (tabella della voce 1); la politica; il limite dei secchi. I suoi numeri li ho rifatti: 5,0 su Fabric 1.20.1, `blockInteractionRange()` su 1.21.1, portata più 0,5 su Forge 1.20.1 [javap]; 2,27, 3,63 e 4,23 in orizzontale, 37 blocchi mirabili di cui 12 solo con il contorno [calcolo].

### 14. Design

- §4.5: titolo e prima frase (il sì c'è, la grafica arriva con la 4p-3); la cima della gamba "solo senza il pezzo del torso".
- §11: le quattordici mire; il riquadro del client in movimento, con `m3c_shots.sh` e il controllo vero da fare; la composizione con altre mod; il limite dei secchi.
- **Due ritocchi fuori dalla lettera** ("nessun'altra parte del design cambia"), perché le voci 3 e 6 rendevano false due righe di §11: "nessun test prova il culling di chi indossa il pesante" (ora resta solo il passo fuori) e "Can't open display, di causa non trovata" (ora trovata).

## D. Le prove

Tutte sull'HEAD finale `de6f820`, e prima su `13db75e`, con lo stesso esito; `m4p1_shots.sh` solo su `13db75e`.

- Build e `collectJar` delle quattro varianti, con i JUnit rifatti (`cleanTest`, senza la cache di build): `BUILD SUCCESSFUL in 39s`, nessun avviso; 481 JUnit per variante, 0 fallimenti.
- `bash tools/run_gametests.sh`, uscita 0:

```
OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 296 test obbligatori passati, nessun avviso fuori elenco
```

- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`.
- Nei quattro jar nessuna delle modifiche provvisorie delle prove (guardato con javap).
- `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>` sulle quattro varianti, una alla volta, su `13db75e` con l'albero pulito (uscite in `<o2>/d/m4p1/<variante>.txt`):

| Variante | Esito | Controlli | In tutto | A, B, C |
|---|---|---|---|---|
| 1.20.1-fabric | `OK`, uscita 0 | 14 ok, 0 KO | 498 s | 237, 100, 130 s |
| 1.21.1-neoforge | `OK`, uscita 0 | 14 ok, 0 KO | 541 s | 255, 113, 144 s |
| 1.20.1-forge | `OK`, uscita 0 | 14 ok, 0 KO | 584 s | 271, 121, 156 s |
| 1.21.1-fabric | `OK`, uscita 0 | 14 ok, 0 KO | 506 s | 247, 95, 135 s |

  I dodici `log-check.txt` sono vuoti. `mira` dà le quattordici mire attese su ogni variante, con `oltre STANDING MISS`; `mosso` 0.
- `git diff --check` muto; diciassette file, tutti dell'elenco, nessuno in `graphify-out/` o `.superpowers/`; i quattro commit firmati, con le due righe di attribuzione. Nelle righe aggiunte il comando dei nomi di `docs/memoria/regole.md` non stampa niente.

## Dubbi per chi coordina

1. **"Il nostro passa per ultimo" ha un'eccezione, e l'elenco non la prevede.** Se anche l'altra mod usa `@ModifyExpressionValue` sulla costante 9,0, alla priorità predefinita, l'ultima parola sulle entità è la sua: MixinExtras mette ogni aggancio subito dopo la costante, quindi quello applicato dopo, il nostro, viene per primo (letto nella classe trasformata; l'effetto nel gioco non l'ho provato). Il client parte, senza avvisi. Ho tenuto la decisione dell'elenco, perché la priorità 1500 serve al double dei blocchi e agli scarti, e ho scritto l'eccezione nel Javadoc, in `docs/compat.md` e in design §11. Se la vuoi chiudere, le strade che vedo, non provate, sono l'attributo `order` dell'annotazione (c'è nella 0.5.5; nella 0.4.0 non ho guardato) o un mixin a parte, a priorità bassa, per la sola costante.
2. **Due righe di design §11 cambiate fuori dalla lettera** (voce 14): il culling e "Can't open display".
3. **Altre piccole aggiunte fuori dalla lettera:** il messaggio in inglese in più in `PilotPoseTest`; la riga `mosso` nella tabella "Già verificato" della checklist; "Xvfb che non parte o non risponde" fra le uscite; la mezza riga del piccone al passo 22.
4. **Client avviati oltre la sezione D**, tutti usa e getta: cinque avvii con o senza la mod di prova (voce 1), sei volte la sola esecuzione C (quattro varianti, una con l'altra mod, una con la portata sbagliata) e tre prove dei soffitti (voce 10).
5. **I tempi scritti sono più corti di quelli di oggi.** `m4p1_shots.sh` ha preso 498-584 s a cache calde, contro i 419-426 s e "circa sette minuti e mezzo" di script, README e design §11. La mira nuova aggiunge pochi secondi; la causa del resto non l'ho cercata. Nessuna soglia ci si appoggia, e non ho toccato i testi.
6. **Un numero informativo fuori dall'intervallo scritto:** nel controllo `torso` la differenza sullo scatto intero, le braccia che oscillano, è stata 4394 su 1.21.1-neoforge, contro "da 4540 a 9376". La soglia guarda il solo riquadro, che resta a 0.
7. **Il mixin nuovo nel jar di produzione** resta da provare sul PC (passi 1, 24 e 25): qui ho provato il client di sviluppo, e del jar i nomi e le annotazioni.
8. **Il grafo è indietro** rispetto a questi commit: non l'ho toccato.
