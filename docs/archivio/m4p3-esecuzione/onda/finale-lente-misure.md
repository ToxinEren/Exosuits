# Lente `misure`

Esito: **with fixes**. Conti, soglie, chiusura e riferimento reggono, e i numeri scritti si ripetono; ma al buio le sequenze direbbero OK anche con le luci di una tuta spenta che brillano, cosa che m4p3 dichiara di rifiutare. Il rimedio è piccolo e già provato in una copia: va messo prima delle corse finali, insieme alla riga del minore 13 e alle correzioni di testo.

## misure-1 (important, in_this_piece, strumento (m4p3_shots.sh, e m4p2_shots.sh per luci-buio): vale nelle corse di tutte e quattro le varianti): Al buio nessun controllo vede le luci di una tuta spenta disegnate a luce piena: m4p3 e m4p2 dicono OK, e la testata promette il contrario

`tools/client/m4p3_shots.sh:209`

- **Che cosa succede.** In SuitRendererImpl.java:259 la luce della passata diventa sempre LightTexture.FULL_BRIGHT, anche a tuta spenta. È una riga che nessun JUnit guarda, e la riaprirà chi farà il rinvio di design §14.4 (saltare i cubi spenti). In una stanza buia un pesante senza cella o a 0 RE mostra cella, occhi e spie rosso scuro, (37,8,5) invece di (3,1,0), su una tuta il cui canale più chiaro è 21: sembra acceso a metà. Di giorno non cambia nulla. Il giocatore lo vede; le corse finali direbbero OK sulle quattro varianti. Lo stesso buco lascia passare tre scatti fatti di giorno al posto di buio-fronte, buio-retro e occhi-buio: nessun controllo guarda che siano al buio.
- **Prove.** Regola: design §12.8 (riga 855) vuole a luci spente due cose, la luce del posto (packedLight) e il colore scuro 0x383838; il codice è SuitRendererImpl.java:239, :259-260. Misura: m4p3_shots.sh:209 chiama `arm_measure.sh luci`, che conta un rosso solo sopra 0,2, cioè da 52 in su (arm_measure.sh:134); `fuori` usa la stessa soglia (suit_reference.py:341-344, :373-380). Con 0x38 una luce spenta a luce piena arriva al più a 38, quindi il conto è zero sempre: i controlli vedono solo la seconda metà della regola. Promessa: m4p3_shots.sh:53, README:294 e la tabella del piano (riga 143) dicono rifiutata «una tuta spenta che brilla»; le prove negative scritte accendono del tutto gli occhi di C o le celle. Prova: ho ridisegnato con suit_reference.py, a luce piena, i texel delle luci di C e D negli scatti veri di 1.21.1-neoforge (78 pixel davanti, 230 dietro; massimo prima (4,1,1), dopo (38,12,6)) e quelli di spento-buio di m4p2 (586 pixel). `M4P3_SOLO_CONTROLLI=1`: cinque ok, `OK 1.21.1-neoforge`. `M4P2_SOLO_CONTROLLI=1`: sei ok, `OK`. Con fila-fronte, fila-retro e occhi-giorno copiati sui tre scatti al buio: cinque ok, `OK`. In m4p1 al buio c'è solo una tuta accesa (cella-buio).
- **Smentite provate.** Di giorno la differenza è 251 contro 252 su 255, quindi fronte e retro non la vedono. Nessun test di src nomina GlowLayer, UNLIT_COLOR o FULL_BRIGHT. m4d, spenta-buio, usa la stessa soglia di 52. README:302 lascia all'occhio «quanto si notano le luci», ma la testata e la tabella dicono che è il controllo a rifiutare. Tra le prove con il guasto fatte nella 4p-2 questo caso non c'è, e nessun ruling lo accetta. Che si veda l'ho guardato mettendo gli scatti fianco a fianco: <scratchpad>/m4p3/finale/misure/alt/off-confronto2.png.
- **Rimedio.** Un modo in più di arm_measure.sh, uguale a `luci` ma con il rosso da 0,08 in su (20 su 255), usato in m4p3_shots.sh:209 per C e D e in m4p2_shots.sh:327 per il solo spento-buio; l'atteso resta zero. Provato in una copia, <scratchpad>/m4p3/finale/misure/rimedio/tools/client: gli scatti giusti restano OK (m4p3 su 1.21.1-neoforge e 1.20.1-forge, m4p2 su 1.21.1-neoforge), con 0 pixel anche abbassando la soglia a 10 su 255; 0 anche su quattro scatti spenta-buio di m4d. Le luci spente a luce piena danno 78, 230 e 586 pixel e cadono luci-fronte, luci-retro e luci-buio; gli scatti di giorno al posto di quelli al buio ne danno 93 e 236 e cadono luci-fronte e luci-retro. Non cambiano né i passi né gli scatti: basta farlo prima delle corse finali. Lo tiene un caso nel --selftest di arm_measure.sh: un rosso (37,8,5) che il modo nuovo conta e `luci` no. Nelle righe luci-* del README va aggiunta la prova negativa.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Ho provato a smentirlo e non ci sono riuscito: il buco c'è.

Le righe che lo provano. In SuitRendererImpl.java:259 la luce della passata spenta è `packedLight`. Se diventa `LightTexture.FULL_BRIGHT`, i rossi scuriti con 0x383838 arrivano al più a 38. `luci` (arm_measure.sh:134) e `fuori` (suit_reference.py:341-344) contano un rosso solo da 52 in su, quindi danno sempre zero.

La misura rifatta da me, sugli scatti veri di 1.21.1-neoforge. Ho ridisegnato le luci spente a luce piena in due modi: con il calcolo, e copiando al buio i pixel che il gioco ha disegnato di giorno nello stesso punto. Cambiano 78 pixel davanti (al più (37,8,5)) e 230 dietro (al più (38,12,6)). `m4p3_shots.sh` dice cinque ok e OK in tutti e due i modi. In `spento-buio` di m4p2, rifatto con il calcolo, i pixel sono 586 e `luci-buio` resta ok. Con `fila-fronte`, `fila-retro` e `occhi-giorno` al posto dei tre scatti al buio: ancora cinque ok.

Su C e D il controllo al buio può cadere solo con le luci accese del tutto, e quello lo vedono già `fronte` e `retro` di giorno. La luce del posto, che solo il buio può mostrare, non la guarda nessuno. La testata (m4p3_shots.sh:53) e il README (riga 294) promettono invece di rifiutare "una tuta spenta che brilla".

Nessuna difesa trovata: nessun test in src/test nomina `GlowLayer`, `UNLIT_COLOR` o `FULL_BRIGHT`; nessun ruling di questa parte né della 4p-2 accetta il buco. Il design §14.11 lascia a occhio quanto le luci "sembrano" spente, ma non dice che il controllo al buio è vuoto.

Perché minore e non importante. Il gioco oggi è giusto: negli scatti veri il rosso più alto di quella tinta, sulle tute spente al buio, è 9. Serve un errore futuro proprio in quella riga. L'effetto è debole: "acceso a metà" è troppo, è circa un quinto del valore del rosso acceso e un ventesimo della sua luce. Inoltre `buio-fronte` e `buio-retro` sono fra gli scatti da guardare a occhio.

Va corretto prima delle corse finali perché è un verde su un controllo vuoto, e costa poche righe. In m4p3 nasce in questa parte; in `luci-buio` di m4p2 e `spenta-buio` di m4d c'era già dalla 4p-2.

**Sul rimedio**: L'idea è giusta e piccola. L'ho rifatta in una copia mia e regge.

Con la soglia a 0,08 gli scatti giusti danno 0: la fila di 1.21.1-neoforge e 1.20.1-forge (cinque ok e OK) e `spento-buio` di 1.21.1-neoforge; 0 anche su uno `spento-buio` di 1.20.1-fabric della parte prima. Le luci spente a luce piena danno 78, 230 e 586. Gli scatti di giorno al posto di quelli al buio danno 93 e 236, e cadono `luci-fronte` e `luci-retro`. Il margine è buono: negli scatti giusti il rosso di quella tinta arriva al più a 9, nel guasto parte da 22. La mano in prima persona non disturba, perché il suo verde è almeno 0,57 del rosso e la regola ne ammette 0,45.

Due cose da cambiare rispetto alla prova del primo lettore:
1. La soglia passa per una variabile `ROSSO` che `lamp_mask` legge anche dall'ambiente. Con `ROSSO=0.9` ereditata, `luci` su `buio-fronte` dà 0 invece di 83: sbaglierebbe ogni sequenza che usa `luci`, e dove l'atteso è zero sarebbe un verde falso. Va passata come terzo argomento di `lamp_mask`, con 0.2 se manca.
2. Il modo nuovo deve stampare il suo nome (`braci=`) e non `luci=`, altrimenti la riga del controllo dice "luci=0" con un'altra soglia. Vanno adeguati il `val` e l'atteso in m4p3_shots.sh:210-211, e lo stesso in m4p2_shots.sh per il solo `spento-buio`.

Per il `--selftest` non serve un'immagine nuova: `buio.png` ha già 300 pixel di (45,5,5). Basta attendere `braci=1400 riquadro=130x110+100+100` dove `luci` dà 1100 (provato: OK arm_measure).

Testi da tenere in pari: in arm_measure.sh l'elenco dei modi, l'uso, "ventuno uscite note" e il messaggio "misura sconosciuta"; le testate di m4p3_shots.sh (righe 51-54) e m4p2_shots.sh (riga 86); nel README le righe 279, 294, 295 e la tabella dei modi, con la prova negativa nuova.

Che cosa resta fuori, e può restarci: `occhi` passa ancora con uno scatto di giorno, ma la scatola di pietra è una sola per i tre scatti, quindi se manca cadono gli altri due controlli. `spenta-buio` di m4d ha lo stesso buco, ma la riga di codice è la stessa e la terrebbero m4p2 e m4p3; volendo basta una parola anche lì (0 pixel sugli scatti salvati che ho misurato).

Rischi: nessuno per il gioco. I controlli si riprovano sugli scatti salvati con `M4P3_SOLO_CONTROLLI=1` e `M4P2_SOLO_CONTROLLI=1`, senza client. Per la fila su Fabric non ho misurato scatti: lo dirà la corsa finale.

Alternativa scartata: `arm_measure.sh colore` con 210704 vede il guasto senza codice nuovo (74, 230, 586), ma la mano resta fuori per un solo livello.

Se non si vuole toccare lo strumento, il minimo è correggere la promessa: "una tuta spenta con le luci accese" al posto di "una tuta spenta che brilla", e scrivere che al buio le luci spente disegnate a luce piena (rosso al più 38, `luci` conta da 52) non le vede nessun controllo.

**Come chiarirlo**:

## Minori rimandati

- 13: **fix before merge**. È il solo modo rimasto, fra quelli trovati, in cui il salvataggio va male e la corsa dice OK: il gioco ingoia l'eccezione e scrive solo quel WARN [javap, 1.20.1-forge e 1.21.1-neoforge]; basta una riga prima di check_log.py, senza falsi allarmi (0 volte in 2605 log del server), e con lei cambiano README:394, design §13 e trappole.md:91.
- 14: **fix before merge**. Una riga di testo, client_shot.sh:788, nello stesso punto del 13: è il solo di quei messaggi che non dice quale log aprire.
- 26: **fix before merge**. README, ora riga 313: i controlli sui log della C sono cinque, come dicono m4p1_shots.sh:1034 e run_checks checks 19; una parola.
- 27: **can stay**. Il telaio di oggi al posto del pesante lo rifiutano le righe di WORN_RECT (221 e 451 contro 234 e 459), e testata e README lo dicono.
- 28: **fix before merge**. README, ora riga 269: mosso, bordo e mira sono misurati sulle quattro varianti; la frase si riscrive comunque con i numeri delle corse finali.
- 29: **can stay**. In pugno-retro.png davanti al pugno c'è proprio l'avambraccio; gli spallacci coprono il braccio più in alto: la frase regge.
- 30: **fix before merge**. Solo testo, ma il motivo scritto è falso, soprattutto in m4p3_shots.sh:62: fuori dall'interfaccia gli scatti al buio hanno da 126 a 326 colori, sopra i 64 richiesti; è un margine, non una necessità.
- 31: **fix before merge**. Chi legge un KO chiamerebbe difetto due pixel giusti: (189;381) e (770;381) ci sono in retro su tutte e due le varianti misurate, dove due facce si incrociano.
- 32: **fix before merge**. Stesso commento del 31: 30 è il massimo di 200 prove a caso per vista, non un limite; se una variante nuova desse 31 il testo farebbe cercare un difetto che non c'è.

## Visti e lasciati

- Pilota in piedi senza testa: `finestra` passerebbe (1259 pixel restanti contro PILOT_MIN 1220), ma lo fermano `accovacciato`, il cui riquadro comincia dalla testa, e PilotPoseTest.
- Pilota accovacciato che scende e non arretra: può passare, ma testata e README:255 lo dicono e lo ferma PilotPoseTest.
- Coppia china-retro scattata con Maiusc perso: è già il minore 33.
- Luci accese al 50-70 % della luce giusta, al buio: passano cella e luci-buio (e luci-* fino al 60 % circa), ma nessuna riga del codice può darle; README:302 lascia all'occhio quanto si notano.
- Errori nei file della grafica, che gioco e riferimento leggono uguali; stati visivi 1 e 2; facce sullo stesso piano; tuta indossata: dichiarati in m4p3_shots.sh, README:302 e README:395, e i file li guardano i JUnit e check_art.sh.
- Pesante indossato, i suoi colori e le sue luci: misurati solo sagoma e righe; i testi dicono di guardare gli scatti.
- REF_MAX 30 con 24 misurati: margine stretto ma voluto, perché gli occhi di C accesi ne danno 35 e 36; un KO per arrotondamenti si riconosce con --out.
- Uscita del giocatore e arresto del server che nessuno guarda, tasti F1 e F5 persi: dichiarati in README:380 e README:394.
- Client che si chiude nei due secondi dopo l'ultimo scatto senza nominare la mod: raro, e gli scatti sono già salvati.
- Un controllo valutato due volte mentre un altro salta farebbe tornare il conto: serve un errore scritto a mano nello script, non un guasto durante la corsa.
- Design §14.9 (riga 1116) dà a m4p3 «circa 190 secondi»: è la previsione, i misurati sono 144 e 149 s nella testata e nel README; il testo del design è del Task 13.

## Controllati e giusti

- measure_lib.sh:131, :142, :199: un controllo che muore a metà (errore aritmetico, return, divisione per zero) dà «controlli valutati N, attesi M» e uscita 1: provato in m4p3 (2 di 5) e in m4p1 (9 e 15 di 19); una misura che manca dà KO, un log della C vuoto dà FAIL.
- m4p1_shots.sh:1035 (19, cioè 14 e 5), m4p2_shots.sh:391 (6), m4p3_shots.sh:230 (5): uguali ai controlli valutati, alle testate e al README; gli scatti sono 33, 13 e 8. La modalità solo controlli usa le stesse righe di quella normale.
- m4p1_shots.sh:413-506, m4p2_shots.sh:163-193, m4p3_shots.sh:128-139: i controlli rifatti sugli scatti veri danno i numeri scritti accanto alle soglie; cambiano di qualche pixel solo quelli delle braccia che oscillano.
- m4p1_shots.sh:462, CROUCH_RECT: il riquadro è chiuso sui quattro lati dai pezzi della tuta (collare, piastra del ventre, montanti), quindi l'oscillazione delle braccia non lo sposta; uguale in due corse, con 1499 e 1500 pixel.
- m4p1_shots.sh:417 e README:250: `oggi` ha 12762 pixel e nessuno diverso nemmeno di un livello; ripetute le prove negative: tinte scambiate 9055, scala 1,64 477, atlante spostato di un texel 3984.
- README:292: gli occhi di C accesi danno 35 pixel su 1.21.1-neoforge e 36 su 1.20.1-forge, sopra REF_MAX.
- suit_reference.py:143 e :223-230: specchiare o togliere un verso di faccia alla volta fa cadere almeno uno fra fronte e retro; luce per direzione, texel trasparenti e camera del riferimento tornano con gli scatti.
- m4p3_shots.sh:120-127: pixel sbagliati 15 e 23, 16 e 24, tutti isolati, mai uno accanto all'altro.
- Numeri [calcolo] della testata di m4p1 rifatti: pesante a 2,75 rapporto 1,45; con l'inclinazione -20 la cella finisce davvero sotto il mirino; il braccio destro letto come mancino dà HUD 6116.
- client_shot.sh:385-417, :549, :804: toglie per nome solo i file che scrive e il mondo della sua cartella; :503-526 ferma solo i suoi processi e le JVM con il suo tag.
- client_shot.sh:657-672 e :788-806: server e client vivi prima di ogni passo e di ogni scatto, save-all flush riuscito, log-check.txt non vuoto o controllo dei log non riuscito danno uscita 1; measure_lib.sh:118 fa lo stesso in solo controlli.
- README:359-370, variabili d'ambiente: confrontate con ciò che le tredici sequenze tolgono e impostano; EXO_SHOT_STEPS_ONLY ereditata non dà mai OK (uscita 2 in cinque sequenze, 1 nelle altre).
- Le prove --selftest di suit_reference.py (49 casi), measure_lib.sh, client_shot.sh, arm_measure.sh e names.py (47 casi) passano; bash -n pulito su tutti gli script di tools/client.
- tools/README.md:5-11: l'elenco delle sequenze e dei tre strumenti con --selftest è giusto.

## Non controllati

- CROUCH_RECT, WORN_RECT, SIL_RECT e REF_MAX con la grafica vera sulle varianti non ancora girate: lo dicono le righe accovacciato, indossato, sagoma, fronte e retro delle corse finali. Mi aspetto gli stessi riquadri: con il segnaposto le righe di indossato e il riquadro di sagoma erano uguali su 1.20.1-forge e 1.21.1-neoforge.
- La regressione della luce piena a tuta spenta l'ho simulata sugli scatti con il disegno del repository, non nel client vero: la conferma è una corsa di m4p3 con SuitRendererImpl.java:259 cambiata, attesa OK oggi e KO luci-fronte e luci-retro con il rimedio.
- README:386 dice «circa 15 s» per il --selftest di arm_measure.sh; qui 44-50 s, con la macchina carica: lo chiude una prova a macchina libera.
