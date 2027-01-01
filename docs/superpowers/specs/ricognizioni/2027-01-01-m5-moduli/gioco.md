# Ricognizione M5: che cosa fanno i cinque moduli nel mondo

1 gennaio 2027, ramo `m5-moduli` (`6f30850`). Sola lettura sul codice; niente client, server o Gradle.

**Segni.** [codice file:riga]; [javap] letto nei quattro jar del gioco; [libreria] letto nei sorgenti di Architectury delle quattro varianti; [dati] letto nei dati del gioco; [misurato] calcolato con script che rifanno il modello di movimento del gioco (`<scratchpad>/m5/ricognizione/gioco-lavoro/*.py`; ridanno le velocità di design pesante §12.5); [dedotto]. **Varianti**: F20 e F21 sono i due Fabric, G20 è Forge 1.20.1, N21 è NeoForge 1.21.1. I percorsi del codice partono da `src/main/java/com/toxineren/exoframes/`.

**In breve**

| Modulo | Come, la mia scelta | Codice nuovo che serve | Mixin nuovi |
|---|---|---|---|
| Servomotori | già attributo del gioco; si paga solo muovendosi | poche righe in `FrameRules.tick` | nessuno |
| Visore | effetto locale sul client, acceso dal server | un indicatore nel pacchetto, una classe client | nessuno |
| Lama | attributo `ATTACK_DAMAGE` +6; si paga il colpo andato a segno | un campo in `FrameEffects`, un aggancio | uno, in `PlayerSuitMixin` |
| Jetpack | spinge il client, e il server rifà la stessa spinta, conta, fa pagare e perdona il "volo" | una regola pura, due pacchetti | uno, classe nuova |
| Onda d'urto | all'atterraggio, sul server, con un tipo di danno suo | una classe, il tipo di danno e i suoi tag | uno, in `PlayerSuitMixin` |

I tre agganci nuovi hanno la stessa firma nei quattro jar: niente condizioni di versione. La classe nuova e i nomi dei bersagli vanno aggiunti a `check_jars.sh` (e2).

## 1. Oggi: movimento, cadute, danno, energia

| Che cosa | Dove gira | Come | Codice |
|---|---|---|---|
| Energia, attributi, avvisi, scatto tolto | server | `TickEvent.PLAYER_PRE`, in testa a `Player.tick` nelle quattro [libreria, javap] | `frame/SuitTick.java:115`, `:138`; consumo `:183-196`; attributi `:197-202`; avvisi `:203-215` |
| Velocità, contraccolpo, armatura, gradino, portata | server, e il gioco li manda al client | modificatori transitori, toccati solo se cambiano | `compat/impl/FrameAttributesImpl.java:77-85`, `:120` |
| Acqua, corrente, nuoto | i due lati, stesso codice, nessun pacchetto | `PlayerSuitMixin` | `mixin/PlayerSuitMixin.java:33-46`, `frame/SuitMovement.java:45-68` |
| Scatto negato sotto il 10 % | client | `LocalPlayerSprintMixin`, con l'indicatore del server | `frame/SuitMovement.java:75` |
| Ingombro e occhi | i due lati, dal segnaposto del torso | mixin della grandezza, `SuitSize.tick` | `frame/SuitSize.java:84`, `:114` |
| Visuale | client | la lentezza la stringe nel telaio di oggi, non nel pesante | `client/SuitFov.java:44-86` |
| Usura | server | in testa a `Player.hurtArmor` | `frame/SuitDamage.java:127`, `:153` |
| Caduta | server | `EntityEvent.LIVING_HURT`, annullata; l'importo consuma le gambe | `frame/SuitDamage.java:92-107`, `:115` |

**Che cosa si manda, e quando.** Al solo proprietario `frame_state_sync`: lo stato intero, con `modules` e i toggle accesi (`active`), più tre indicatori (`compat/impl/FrameStateSyncPacket.java:32-38`). Parte all'ingresso, alla rinascita, a ogni cambio strutturale, di effetti, di stato dell'energia o di condizione di un pezzo; altrimenti al più ogni 5 tick (`SuitTick.java:220-224`). Agli altri arrivano gli attributi del gioco e il riassunto sul segnaposto del torso, che dei moduli non dice nulla (`compat/SuitSummary.java:50`). `client_rules` porta tre numeri della config all'ingresso (`frame/ClientRules.java:40-45`).

**Che cosa c'è già per i moduli.** Le regole pure: `evaluate` (servomotori e toggle accesi), `canActivate`, `tick(..., held)` per i tasti tenuti, `use` per i costi a uso (`core/frame/FrameRules.java:79`, `:156`, `:175`, `:198`). Solo i test chiamano le ultime tre con un modulo: il tick del gioco non passa mai né `held` né il contesto (`SuitTick.java:188`). Tre chiavi di config non le legge nessuno: `jetpackMaxSeconds`, `shockwaveMinFallBlocks`, `bladeBonusDamage` (`core/config/ExoframesConfig.java:92-95`).

**Che cosa manca al client.** Non valuta mai le regole con la sua config, quindi gli servono dal server: i moduli accesi adesso (`FrameEffects.enabledModules`) e quelli usabili adesso (`canActivate`), in `FrameIndicators` (`compat/FrameIndicators.java:13`), e `jetpackMaxSeconds` in `client_rules`. I momenti in cui si sincronizza bastano così: un modulo cambia solo con l'energia, la condizione di un pezzo, un montaggio o il tasto, e per tutti e quattro il pacchetto parte già subito.

**I tre agganci nuovi** [javap], con i nomi nei jar Fabric e Forge (su NeoForge restano i nomi Mojang):

| Bersaglio | Punto | Fabric | Forge |
|---|---|---|---|
| `Player.causeFallDamage(FFLDamageSource;)Z` | `HEAD` | `method_5747` | `m_142535_` |
| `Player.attack(Entity)V` | la sola chiamata a `setLastHurtMob(Entity)V` | `method_7324`, `method_6114` | `m_5706_`, `m_21335_` |
| `ServerGamePacketListenerImpl.tick()V` con il campo `aboveGroundTickCount` (`@Shadow`, come in `LivingEntityCullingMixin`) | `HEAD` | `field_14138` | `f_9737_` |

## 2. Servomotori

**La velocità arriva davvero.** `evaluate` moltiplica per 1,20 dopo la penalità di base (`FrameRules.java:98-101`), `SuitTick` applica `frame_speed`, il gioco lo manda al client, che cammina con quell'attributo [javap, `getFrictionInfluencedSpeed`]. Manca solo il modo di montarli.

| [misurato], blocchi al secondo | Cammino | Corsa | Corsa saltando | Visuale di chi ha scelto 70, cammino e corsa |
|---|---|---|---|---|
| Giocatore senza tuta | 4,32 | 5,61 | 7,07 | 70 e 80,5 |
| Oggi, senza e con servomotori | 3,67 → **4,40** | 4,77 → **5,72** | 6,88 → 7,09 | 64,8 → 70,7; 73,7 → 81,4 |
| Pesante, senza e con | 2,37 → **2,85** | 3,09 → **3,70** | 6,49 → 6,63 | non cambia: `SuitFov` toglie la tuta dal conto |

- Nel telaio di oggi si vede: il malus sparisce (+2 % sul giocatore) e la visuale si apre di 6 gradi, e di altrettanti si stringe quando l'energia scende sotto il 10 %. Nel pesante si sente solo camminando: 100 blocchi in 35 secondi invece di 42.
- **In aria non contano**: lì il gioco usa una spinta fissa, 0,02 (0,026 correndo) [javap, `Player.getFlyingSpeed`]. Chi corre saltando guadagna il 2-3 %.
- Con l'altra gamba rotta (regola di oggi): 3,74 invece di 3,12 nel telaio di oggi, 2,42 invece di 2,02 nel pesante.

**Il costo da fermi.** Un passivo paga a ogni tick, anche fermo (`FrameRules.java:300`). Minuti di una cella, dal pieno al 10 % [misurato]:

| | Fermo | Cammino | Corsa |
|---|---|---|---|
| Oggi, senza e con servomotori | 75 → **21** | 18,8 → 11,5 | 7,5 → 6,0 |
| Pesante, senza e con | 25 → **7** | 6,2 → 3,8 | 2,5 → 2,0 |

Chi sta alla stazione, in un menu o di guardia perde due terzi e più della cella per un modulo che non fa nulla. **Scelta: pagano solo in movimento**, cioè quando l'attività del tick non è `IDLE`. Il documento di gioco lo chiede: i moduli "consumano energia solo quando sono attivi".
- *Come*: in `FrameRules.tick`, che l'attività ce l'ha già, si toglie il loro costo se è `IDLE`.
- *Scartato*: una condizione "in movimento" accanto a `SUBMERGED`. Toglierebbe anche la velocità da fermi: un attributo rimandato a ogni partenza, il primo passo lento e la visuale che balla.
- L'HUD deve mostrare il costo di adesso: `FrameEffects.moduleMilliRePerTick` lo darebbe anche da fermi.

**Una gamba o due.** Nelle regole ne basta una e la seconda non aggiunge nulla (`core/module/ModuleType.java:58`; il test `onlyShockwaveRequiresBothLegs` lo fissa), ma l'incarico della grafica li disegna su tutte e due. Chi ne compra due ne butta uno. **Scelta: una coppia, come l'onda d'urto**: una riga in `requiresBothLegs` e due test. Non toglie nulla a nessuno: con un posto per gamba, l'altro posto resterebbe libero ma inutile, perché l'onda li vuole tutti e due. Una gamba rotta allora li spegne, e nel telaio di oggi si scende a 3,12 blocchi al secondo invece di 3,74 [misurato]. L'alternativa coerente è un modulo solo, su una gamba sola, disegnato solo lì.

**Con i soli pezzi Rottame** ogni gamba ha un posto (`core/armor/PieceSlot.java`): onda d'urto e servomotori si escludono finché non c'è un livello più alto.

## 3. Visore notturno

**Oggi**: toggle, 3 RE/s, già pagato dal tick se acceso; il toggle sta nello stato del telaio e si salva (`compat/impl/FrameStateCodec.java:80`, `:184-189`). Nessun effetto sulla vista.

**Come vede al buio il gioco** [javap]: `LightTexture.updateLightTexture` chiede a `Minecraft.player` se ha `NIGHT_VISION` e prende `GameRenderer.getNightVisionScale`: 1, oppure fra 0,4 e 1 due volte al secondo quando restano 200 tick o meno. Con durata infinita (`INFINITE_DURATION`, nelle due versioni) non sfarfalla mai. La nebbia chiede la stessa cosa all'entità della telecamera.

| | A. Effetto dato dal server | **B. Effetto locale sul client** | C. Mixin nella luce | D. Gamma |
|---|---|---|---|---|
| Icona nell'HUD | nessuna con `showIcon` falso | nessuna | nessuna | nessuna |
| Elenco nell'inventario | sì, "∞" | sì, "∞" | no | no |
| Pozione o faro già attivi | **si rovinano**: `MobEffectInstance.update` copia `visible` e `showIcon`, quindi l'icona della pozione sparisce; spegnere il visore toglie anche la pozione | intatti: se c'è quello del server non si tocca, e quando finisce si rimette il nostro | intatti | intatti |
| Sfarfallio alla fine | sì se la durata è finita; se è infinita resta nel file del giocatore dopo un arresto brusco | no; solo negli ultimi 10 secondi di una pozione vera | no | no |
| Altre mod e shader | la vedono | la vedono | **gli shader no**: leggono l'effetto [dedotto] | no |
| Latte e comandi sugli effetti | la spengono | nulla | nulla | nulla |
| Chi fa da spettatore a chi la porta | al buio | al buio, come con una pozione | al buio | al buio |
| Primo fotogramma | dopo un'andata e ritorno | al primo tick dopo il pacchetto | uguale | uguale |
| Costo sulle quattro | nessun mixin | nessun mixin, stesso sorgente (`MobEffects.NIGHT_VISION` cambia tipo, non nome) | un mixin; il numero sta in un posto diverso su Fabric e su Forge/NeoForge (locale 8 e 9) | scrive nelle opzioni del giocatore e si ferma a 1 |

**Scelta: B.** Una classe client, a fine tick: se il server dice che il visore è acceso e il giocatore non è spettatore, e non c'è un effetto del server, `forceAddEffect` di un'istanza nostra, infinita, senza particelle né icona; altrimenti toglie **la nostra**, riconosciuta per identità. Su un cambio di dimensione il `LocalPlayer` è nuovo e al tick dopo ce l'ha di nuovo. In giocatore singolo il giocatore del server è un altro oggetto: non si tocca nulla.

**Chi paga e quando**: il server, a ogni tick in cui il modulo è abilitato, giorno o notte, menu aperti compresi; 9 RE/s nel pesante. In creativa nessuno.

**Sotto il 10 % al buio.** `evaluate` toglie tutti i moduli, il pacchetto parte nello stesso tick dell'avviso "energia bassa", che c'è già con il suo suono. Il toggle resta acceso: cambiata la cella il visore torna da solo. Il buio di colpo in una grotta è brusco: **propongo tre secondi di coda**, mettendo al posto dell'istanza infinita una da 60 tick. Il gioco la fa sfarfallare da sé e costa poche righe; sul client gli effetti scaduti non spariscono da soli [javap, `tickEffects`], quindi la togliamo noi.

## 4. Lama idraulica

**Oggi**: `use` toglie 10 RE se il modulo è operativo; vale il braccio che ce l'ha, destro o sinistro, e due lame contano una (`FrameRules.java:139-148`, `:198`). Nessuno la chiama.

**L'ordine del gioco in `Player.attack`** [javap, uguale nelle quattro]: attributo `ATTACK_DAMAGE` → per (0,2 + 0,8 × carica²) → per 1,5 se critico → `hurt` sul bersaglio → solo se `hurt` dà vero: contraccolpo, colpo di striscio sui vicini, `setLastHurtMob`.

| | **Attributo +6** | Evento del danno |
|---|---|---|
| Codice | `FrameAttributes.set` com'è, con un campo nuovo in `FrameEffects` | tre strade: `LivingHurtEvent` su G20, `LivingIncomingDamageEvent` su N21, un mixin sui due Fabric. L'evento comune di Architectury annulla e basta, non cambia l'importo [libreria] |
| Carica dell'attacco | conta: un clic a vuoto di carica rende 1,2 in più, non 6 | ignorata: premia chi martella |
| Critico | +9 | +6, o da rifare a mano |
| Striscio | 1 danno ai vicini come nel gioco; cresce con l'incantesimo | da decidere a mano |
| Arma in mano | si somma: mano nuda 1 → 7, spada di ferro 6 → 12, di diamante 7 → 13 [misurato] | uguale |
| Frecce, tridenti lanciati | fuori, sono proiettili | vanno esclusi a mano |
| Mob e giocatori, portata del pesante | tutto come ogni colpo: 4,5 blocchi nel pesante | uguale |

**Scelta: l'attributo.** Il modificatore c'è finché `canActivate` dice sì, lo mette e lo toglie `SuitTick` come gli altri. L'attributo non va al client [javap: `ATTACK_DAMAGE` non è sincronizzato]: il suggerimento della spada non mostrerà il +6.

**Pagare solo il colpo che fa qualcosa.** L'aggancio è sulla sola chiamata a `setLastHurtMob` in `attack`, che gira anche sul client: conta solo un `ServerPlayer`. Non ci si arriva, quindi non si paga, con: bersaglio invulnerabile o in creativa, finestra di invulnerabilità, scudo che para tutto, evento annullato da un'altra mod [javap, `LivingEntity.hurt`]. Un colpo di striscio si paga una volta. Le spine dell'avversario feriscono come sempre. Una cella dà circa 900 colpi, 300 nel pesante (30 RE l'uno, stessi 6 danni).

**Quale braccio.** Il gioco colpisce solo con la mano principale, che può essere la sinistra. **Scelta: la lama vale da qualunque braccio, due non si sommano** e la seconda è di scorta se il primo braccio si rompe; lo dica il suggerimento dell'oggetto. Legarla al braccio che colpisce la farebbe montare dalla parte sbagliata, senza effetto e senza una spiegazione. Nel disegno, se sono due, esce quella della mano principale.

**Un tick di ritardo**: quando l'energia scende sotto il 10 % proprio con un colpo, il modificatore resta fino al tick dopo. Al più un colpo gratis, accettabile.

## 5. Jetpack

### 5.1 Che cosa fa il gioco

- **La posizione la decide il client.** Il server accetta ogni salita che non urta: confronta solo l'orizzontale, perché lo scarto verticale lo azzera sempre [javap, `handleMovePlayer`].
- **Ma caccia chi galleggia.** `ServerGamePacketListenerImpl.tick` conta i tick "sospesi": oltre 80, disconnesso. Su 1.21.1 il limite è `ceil(80 × max(0,08/gravità, 1))`, cioè 80 con la gravità di tutti. Un blocco che tocca il riquadro del giocatore, o sta fino a mezzo blocco sotto i piedi, azzera il conto.
- **Su G20 e N21 conta anche chi cade.** I due Fabric guardano lo spostamento verticale del pacchetto (soglia −0,03125); nelle classi di Forge e NeoForge quella variabile non c'è più e il confronto è con un numero che è sempre 0 [javap sui quattro jar; le patch dei due loader non toccano quella riga, quindi è un effetto della ricompilazione]. Lì una caduta libera di più di 160 blocchi basta a farsi cacciare, anche senza la mod [misurato].
- **In singolo e in LAN il controllo è spento** (`IntegratedServer` chiama `setFlightAllowed(true)`); un server dedicato ce l'ha, se non cambia `allow-flight`.
- **Il server rifà la fisica del giocatore** a ogni tick, dalla posizione accettata, e poi la butta. Se non sa della spinta, la sua velocità scende lo stesso: dopo 4 secondi vale circa −3,1 blocchi a tick [misurato]. È quella che manda al client quando il giocatore viene colpito [javap, `ClientboundSetEntityMotionPacket`, `knockback`]: una freccia in volo lo scaglierebbe a terra a 60 blocchi al secondo. Quindi **la spinta va applicata sui due lati**.

Un volo intero, quattro secondi di spinta e la discesa, dura 117 tick nel telaio di oggi e 110 nel pesante (con i numeri di 5.3): G20 e N21 li contano tutti, i due Fabric 90 e 88 [misurato]. **Tutte e quattro le varianti caccerebbero il giocatore.**

### 5.2 Le strade

| | **Spinge il client, il server rifà e conta** | Effetto Levitazione dal server | Velocità mandate dal server |
|---|---|---|---|
| Risposta al tasto | subito | un'andata e ritorno, e un'altra per smettere | a scatti |
| Controllo del volo | va risposto (5.4) | il gioco lo esenta già | va risposto |
| Altre mod | nulla | effetto visibile e cancellabile; si mescola con gli shulker | lotta con ogni altra spinta |
| Fiducia | quella che il gioco dà già al client | tutta del server | tutta del server |

**Scelta: la prima.** Le altre due si sentono male appena c'è ritardo.

### 5.3 Il percorso

1. **Il tasto.** Il client legge `Options.keyJump.isDown()` senza schermate aperte; non `input.jumping`, che il salto automatico accende da solo [javap, `LocalPlayer.aiStep`].
2. **Quando parte.** In aria con il tasto giù, e: si è smesso di salire, oppure il tasto è stato ripremuto in aria. Così un salto corto resta un salto, chi tiene premuto da terra parte dal punto più alto, e chi cade da un bordo lo accende subito.
3. **La spinta**, in una funzione comune ai due lati, su `PLAYER_PRE`, cioè prima del passo di quel tick: se `vy < vmax`, `vy = min(vy + a, vmax)`. Chi sale già più svelto, per uno slime o un'esplosione, non viene frenato.

   | [misurato] | a | vmax | Salita | In 4 secondi | Di fianco, cammino e corsa |
   |---|---|---|---|---|---|
   | Oggi | 0,12 | 0,30 | 6 blocchi/s | 25 blocchi | 4,4 e 5,7 blocchi/s |
   | Pesante | 0,10 | 0,20 | 4 blocchi/s | 17 blocchi | uguale: in aria corre più che a terra (2,4) |

   I numeri stanno in `FrameBuild`, come ogni numero che serve uguale ai due lati, non nella config.
4. **I quattro secondi.** Una regola pura (`core/module/JetFuel`, JUnit): `jetpackMaxSeconds × 20` tick, meno uno per tick di spinta, più uno per tick a terra; un secondo a terra rende un secondo di volo. La stessa classe gira sui due lati, ciascuno con il suo conto.
5. **Verso il server**: un pacchetto con un sì o un no, a ogni cambio e ogni 10 tick finché spinge. Senza notizie da 20 tick il server lo considera spento. Il file che lo registra deve leggere `Compat.frameState()` (regola 5 di `check_sources.sh`).
6. **Il server decide se vale** (`canActivate(JETPACK)`, le condizioni di 5.6, conto maggiore di zero) e allora: passa `held = {JETPACK}` a `FrameRules.tick`, che toglie 3 RE a tick (9 nel pesante) ed è già scritto e provato; rifà la spinta; azzera la caduta; scala il conto.

**I due che devono andare d'accordo.** Il ritardo sposta accensione e spegnimento insieme, quindi le durate coincidono a meno di due o tre tick, e ogni ricarica completa azzera la differenza. Se il conto del server finisce prima, il server smette di far pagare e di mostrare la fiamma: non corregge nulla. Nessuna sincronizzazione del conto.

**Quanto costa un volo intero**, attività e salto compresi: circa 300 RE, 900 nel pesante. Una cella ne fa 30, o 10 [misurato].

### 5.4 Il controllo del volo, senza un buco

| | Che cosa fa | Il buco |
|---|---|---|
| Chiedere `allow-flight=true` nel README | nulla | ogni server lo spegne per tutti |
| Azzerare il conto a ogni tick di spinta | nessun onesto cacciato, salvo le cadute lunghissime qui sotto | un impulso ogni 79 tick tiene in aria **5 minuti** per ricarica |
| **Togliere 2 dal conto a ogni tick di spinta pagata** | lo stesso che azzerare | al più 240 tick, 12 secondi |

**Scelta: la terza**, in `HEAD` di `tick()`, con una chiamata sola a codice comune. Provata su 630 modi di dosare il getto per famiglia di loader, partendo da 0 a 140 blocchi di quota [misurato]: sui due Fabric nessuno è cacciato; su G20 e N21 con 1 in meno lo sono 150, con 2, 3 o azzerando 34, tutti cadute libere di oltre 155 blocchi dopo la fine del getto. Lì il gioco caccia da 160 in su anche chi la mod non ce l'ha.

**La ricarica la verifica il server.** `onGround` lo dice il client, e quello del server lo sporca il suo passo di fisica: a terra vuol dire anche che c'è un blocco entro 0,1 sotto i piedi (`noCollision` su una fetta del riquadro). Un client che mente in aria non ricarica. Uscendo e rientrando in volo il conto riparte da zero; da terra, pieno.

### 5.5 La caduta

Salendo il gioco azzera già la distanza di caduta; scendendo piano no [javap]. **Scelta: mentre il getto spinge si azzera**, sui due lati, come fa il gioco con Caduta lenta e Levitazione. Quindi atterrare sul getto non consuma le gambe e non fa partire l'onda d'urto; spegnerlo in alto sì. Il pilota non prende mai danno, nemmeno se l'energia finisce in volo; le gambe sì: da 25 blocchi circa 6,6 punti l'una su 180.

### 5.6 Quando non si accende

| Caso | Regola | Perché |
|---|---|---|
| A terra | no | è il salto |
| In acqua o in lava | no | con la tuta in acqua non si salta nemmeno; resta la regola di oggi |
| Su una scala a pioli (`onClimbable`) | no | il salto lì arrampica |
| Su un veicolo | no | la tuta scende già al primo tick (`SuitTick.java:162`) |
| Volo in creativa (`abilities.flying`) | no | in creativa il primo clic accende il getto e il secondo, entro 7 tick, il volo del gioco: accettato |
| Elitre | non capita: lo slot del petto è del torso | per sicurezza `isFallFlying` lo spegne |
| Accovacciati, Caduta lenta, Levitazione | nessuna regola | si sommano senza danni |
| Soffitto basso | resta acceso e consuma | spegnerlo sfarfallerebbe; il pesante, alto 4,95, in una stanza da 6 sale di un blocco |
| Spettatore, morto, torso rotto, sotto il 10 % | no | |

### 5.7 Gli altri

Un pacchetto ai client vicini (entità, acceso o spento), a ogni cambio e ogni 10 tick finché spinge: chi arriva a metà lo vede entro mezzo secondo, e senza notizie da 15 tick il client lo spegne. Si manda con `SuitMotion.sendNear` (`frame/SuitMotion.java:99`, che si vede solo dal package `frame`). *Scartato*: una bandierina nel riassunto del torso. Arriverebbe anche a chi comincia a guardare, ma riscriverebbe uno slot dell'armatura a ogni colpetto, con gli eventi di cambio dell'equipaggiamento di Forge e NeoForge. Va bene invece per ciò che cambia di rado: moduli montati, visore acceso.

**Il suono** lo suona ogni client, in ciclo, come le elitre del gioco. Costanti che sono un `SoundEvent` semplice nelle due versioni: `FIRECHARGE_USE` per l'accensione; `BLASTFURNACE_FIRE_CRACKLE`, `FIRE_AMBIENT`, `BLAZE_BURN`, `ELYTRA_FLYING` per il ciclo.

**Integrato e dedicato**: stesso codice. Cambiano il controllo del volo, che in singolo non c'è, e il ritardo.

**Client in ritardo.** Con 200 ms di rete chi vola non se ne accorge, gli altri lo vedono tutto un decimo dopo. Un client bloccato a tasto giù paga al più un secondo. Un server a 10 tick al secondo fa pagare la metà, come per ogni altro consumo di oggi.

## 6. Onda d'urto

**L'atterraggio.** `Player.causeFallDamage(distanza, moltiplicatore, sorgente)`: la distanza è il primo argomento, il punto è quello appena accettato, e si chiama una volta per atterraggio, dal blocco su cui si cade (`Block.fallOn`) [javap].

| Aggancio | Perché sì o no |
|---|---|
| **`HEAD` di `Player.causeFallDamage`** | una volta sola; prima dell'usura, quindi la caduta che rompe la gamba dà ancora la sua onda; vale anche con la regola `fallDamage` spenta e in creativa |
| `LIVING_HURT`, dove oggi si annulla la caduta | prende anche la perla dell'Ender; con la regola `fallDamage` spenta non arriva, su nessuna variante (`ServerPlayer.hurt` esce prima) |
| Eventi dei loader (`LivingFallEvent`) | solo Forge e NeoForge |

Lo slime dà moltiplicatore 0, un letto dimezza la distanza, fieno e miele danno 0,2, la neve polverosa non chiama nulla, l'acqua azzera prima [javap]. **Regola: distanza sopra 6 e moltiplicatore sopra 0.** La distanza parte dal punto più alto: saltando da un gradino alto 5 si arriva a 6,25.

**Chi è colpito.** Il gioco ha due precedenti: il ruggito del devastatore (6 danni a tutti entro 4 blocchi, nelle due versioni) e la mazza di 1.21.1, che dice chi risparmiare [javap].
- **Dove**: cilindro attorno ai piedi; in altezza da un blocco sotto a due sopra (tre nel pesante), così chi sta in cantina o vola non c'entra.
- **Muri**: `Explosion.getSeenPercent` dal punto d'impatto, pubblico nei quattro jar: 0 vuol dire coperto.
- **Mai**: chi la indossa, gli spettatori, i compagni di squadra, i propri animali (`isAlliedTo` nei due versi e `OwnableEntity.getOwnerUUID`, che prende anche i cavalli), i supporti per armature.
- **Oggetti a terra, cornici, quadri, barche, telai piazzati**: fuori da sé, non sono `LivingEntity`.
- **Altri giocatori**: con il PvP spento o il fuoco amico spento li protegge già `ServerPlayer.hurt`, se l'attaccante è il giocatore [javap].
- **Terreni protetti da altre mod**: il danno passa dagli eventi di ogni loader con il giocatore come autore. **Si spinge solo chi è stato ferito davvero**, così ciò che è protetto non si muove.
- **Villici**: come nel gioco, colpiti come tutti (domanda 4 in fondo).

**Quanto** (da provare in mano):

| | Danno | Raggio | Spinta in più | Dove finisce un mob | Costo |
|---|---|---|---|---|---|
| Oggi | 6 | 4 | 0,8, metà sul bordo | circa 5 blocchi | 200 RE |
| Pesante | 9 | 6 | 1,2, metà sul bordo | circa 7 blocchi | 600 RE |

Con `LivingEntity.knockback`, che rispetta la resistenza (un'altra tuta ne fa la metà). Servono tre chiavi di config nuove, danno, raggio e spinta, e un fattore nella sezione `heavy`: 1,5 su tutti e tre.

**Il tipo di danno.** Uno nostro, `redstone_exoframes:shockwave`, nel registro a dati: stesso percorso e stesso formato nelle due versioni (`data/<mod>/damage_type/`) [dati]. Si costruisce con `new DamageSource(holder, giocatore)`, perché `DamageSources.source` su G20 è privato. Con il danno da attacco del gioco i supporti per armature si romperebbero, e la morte direbbe "slain by".
- Tag da aggiungere: `avoids_guardian_thorns`, o i guardiani pungono chi la indossa; su 1.21.1 anche `panic_causes`.
- Non `is_explosion`: romperebbe i supporti e cambierebbe il contraccolpo fra le due versioni.
- Morte: `death.attack.<id>` e la stessa con `.item`, che il gioco usa se l'attaccante tiene un oggetto rinominato. Testo: "%1$s was flattened by %2$s".

**Particelle e suono.** All'atterraggio il gioco fa già la polvere del blocco. In più un anello disegnato dal client, da un pacchetto solo, lo stesso che fa scendere i martelli del modello. Suono da `FrameSounds`: `RAVAGER_STUNNED`, `IRON_GOLEM_DAMAGE`, `ZOMBIE_ATTACK_IRON_DOOR` sono semplici nelle due versioni; `GENERIC_EXPLODE` no, su 1.21.1 è un `Holder`.

**Il costo si paga una volta**, prima di colpire, e anche se intorno non c'è nessuno, perché l'onda parte lo stesso. In un solo `mutate`; se `mutate` o `use` dicono no, non succede nulla. In creativa basta `canActivate`.

**Con il jetpack.** È il ciclo più comodo: su di 6 blocchi, spento, giù, ricarica. Circa 3 secondi e 275 RE, 32 onde per cella; nel pesante 3,8 secondi e 910 RE, 9 o 10 onde [misurato]. Una cella costa 20 polveri nel caricatore: è giusto, e chi lo usa per una fabbrica di mob paga più di una spada.

**L'usura della caduta**: il documento di gioco dice che l'onda "sostituisce" il danno da caduta. Oggi la caduta consuma le gambe; con l'onda la lascerei com'è, da 7 blocchi sono 4 punti in tutto.

## 7. Insieme

| Che cosa succede | Servomotori | Visore | Lama | Jetpack | Onda d'urto |
|---|---|---|---|---|---|
| Il pezzo si rompe | via al tick dopo | spento, il toggle resta | via, se l'altro braccio non ne ha una | spento, si scende senza danno | quella che rompe parte ancora |
| Sotto il 10 % | via | coda di 3 s, poi buio | via | spento | non parte, non si paga |
| Cambio cella (tasto tenuto 2 s) | un solo passaggio: nessun buco (`frame/CellSwap.java:99`) | uguale | uguale | uguale, anche in volo | uguale |
| Uscita dal telaio | `clear` li toglie | il client lo toglie con lo stato assente; il toggle resta nel telaio, e chi rientra lo trova acceso | `clear` deve imparare il nuovo modificatore | spento, e agli altri va detto | — |
| Morte | oggetto giocatore nuovo | uguale | uguale | uguale; il conto riparte | — |
| Altra dimensione | resta | rimesso al tick dopo | resta | il conto resta | la caduta la gestisce il gioco |
| Uscita e rientro nel gioco | al primo tick | dal toggle salvato | al primo tick | in volo il conto riparte da zero | la distanza di caduta la salva il gioco |
| Spettatore | — | spento | non attacca | no | no |
| Creativa | gratis | gratis | gratis | gratis, con i 4 secondi | gratis |
| Registro in sola lettura | nessun telaio indossato: nulla funziona, nulla si paga | | | | |
| Due giocatori | tutto per giocatore | ognuno il suo | | ognuno vede la fiamma dell'altro | si feriscono a vicenda, se il PvP è acceso |

**Un buco nuovo: V a mezz'aria.** Già oggi chi esce in aria lascia il telaio sul suolo e cade senza protezione (`frame/FrameEntry.java:213-241`, `:506`). Con il jetpack capita a 25 blocchi, ed è morte. **Propongo** che V non conti finché il getto spinge: una condizione in `client/ExitKey.java`.

## 8. Che cosa vedono i test

**JUnit**: il conto del getto, quando parte, chi è colpito e quanto, il costo dei servomotori da fermi, i codec dei pacchetti, i valori nuovi di `client_rules`.

**In mondo**, sulle quattro varianti, con i giocatori finti. Non ricevono `PLAYER_PRE` e non fanno fisica da soli, quindi si chiamano a mano `SuitTick.tick` e `doTick`, come nei test di oggi (`gametest/GameTestKit.java:142-146`).
- **Servomotori**: `frame_speed` a +0,02 e −0,34 con `frameModifier`; energia fermo e in moto.
- **Visore**: toggle, −3 RE/s, sincronizzazione a ogni cambio, spento sotto il 10 % e riacceso con la cella nuova. L'effetto sul client no: lì un `LocalPlayer` non c'è.
- **Lama**: `attack` su un mob e su un altro giocatore finto, dopo qualche `doTick` per la carica: danno, 10 RE, 0 RE con scudo, invulnerabilità e bersaglio in creativa.
- **Jetpack**: pagamento, 80 tick, ricarica, condizioni; la spinta sul server; e **il controllo del volo vero**: nel server dei test `allow-flight` è spento [javap], e `connection.handleMovePlayer` con `connection.tick()` in un ciclo deve cacciare il giocatore senza getto e non quello con il getto. Serve un aiuto in `GameTests` che confermi il teletrasporto d'ingresso, o il gioco ignora i movimenti.
- **Onda d'urto**: `causeFallDamage` a mano, come fa già `DamageGameTests.java:278`: chi è colpito, chi no, muro in mezzo, slime, gamba rotta, 200 RE una volta.

**Nel client vero**, sulle quattro varianti. Il server delle sequenze non scrive `allow-flight`, quindi vale falso: la prova del controllo è già quella giusta. `@tieni space 5` e la posizione letta dal server danno altezza e durata; le distanze in 2 secondi i servomotori; la riga `View` di `client/AimLog.java` la visuale; due scatti in una scatola chiusa il visore; `@filma` fiamma e onda.

**Resta a una persona sul PC**: come si sente la spinta, i suoni, un server lontano, due giocatori veri, gli shader con il visore, il gioco in singolo (le sequenze usano solo un server dedicato), i jar di produzione, i controlli di volo di altri programmi per server.

---

## Decisioni del proprietario

| # | Domanda | Intanto |
|---|---|---|
| 1 | Da terra, tenendo premuto Spazio, il getto parte da solo in cima al salto, o serve ripremere in aria? | parte da solo; ripremendo parte subito |
| 2 | Quanto si sale in quattro secondi? | 25 blocchi; 17 nel pesante |
| 3 | Quanto ci mette a ricaricarsi a terra? | un secondo per ogni secondo di volo |
| 4 | L'onda d'urto: quanto forte, e ferisce anche i villici? | 6 danni entro 4 blocchi, 9 entro 6 nel pesante; sì, come gli altri attacchi del gioco; mai i propri animali e i compagni |
| 5 | I servomotori: una coppia sulle due gambe o uno su una gamba sola? | una coppia, come l'onda d'urto |
| 6 | Atterrare sul getto acceso fa partire l'onda d'urto? | no: si spegne in alto per farla partire |

Le altre scelte di questo documento sono del costruttore: servomotori pagati solo in movimento, due lame che non si sommano, coda del visore, V fermo mentre il getto spinge.

## Rischi da provare prima di costruire

1. **Il jetpack**, client vero e server dedicato, quattro varianti. È la prova che conta: (a) senza l'aggancio si viene davvero cacciati, e su G20 e N21 anche cadendo soltanto; (b) con l'aggancio mai; (c) un colpo in volo non scaglia a terra, con la spinta rifatta sul server e senza, per vedere la differenza; (d) altezza, durata, nessun `moved wrongly`; (e) un minuto in mano, per i due numeri della spinta.
2. **Il visore con l'effetto locale**, una 1.20.1 e una 1.21.1: una pozione vera bevuta sopra e lasciata finire, il cambio di dimensione, l'elenco nell'inventario, la luce misurata in una scatola chiusa. Gli shader si provano sul PC.
3. **L'atterraggio**: una caduta vera su pietra, slime, fieno e letto, con mob attorno e uno dietro un muro. Basta il server dei test, se l'aiuto per i movimenti si scrive per primo.

## Dove codice o gioco smentiscono i documenti

1. **"Un server senza `allow-flight` caccia chi resta in aria più di 80 tick"** (`docs/memoria/LEGGIMI.md`): vero alla lettera solo su Forge e NeoForge; sui due Fabric chi cade non conta.
2. **"I moduli consumano energia solo quando sono attivi"** (documento di gioco): i servomotori pagano anche da fermi.
3. **"Velocità +20 %, annulla il malus del telaio"** (documento di gioco): solo nel telaio di oggi (1,02); nel pesante si resta a 0,66. E in aria non vale per nessuno dei due.
4. **Servomotori su "le due gambe"** (incarico della grafica): per le regole ne basta una.
5. **Onda d'urto e servomotori sulla stessa gamba** (incarico della grafica): con i pezzi che esistono oggi non si può, c'è un posto per gamba. Il caso va provato, ma nessun giocatore lo vedrà prima di un livello più alto.
6. **"Nessun danno da caduta (sostituito dall'onda d'urto se c'è il modulo)"** (documento di gioco): oggi la caduta consuma i pezzi, e il modulo non cambia nulla finché non lo si decide.
7. **`docs/compat.md`, riga `MobEffect` → `Holder<MobEffect>` senza cucitura**: per il visore non serve, il sorgente è lo stesso se non si nomina il tipo.
8. **`moduleOperational` non guarda la famiglia del modulo** (`FrameRules.java:143`): un jetpack scritto su un braccio con `/give` funziona finché il server non rilegge il registro, che lo scarta. Innocuo, ma i test non lo diano per impossibile.
