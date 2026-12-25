# Lente `vista`

Esito: **with fixes**. La grafica nel gioco è quella approvata: nessuna faccia che sfarfalla, nessun buco, nessuna luce di troppo, nessun pezzo che si stacca. Da correggere c'è solo la frase del 30 %, prima che arrivi al proprietario e nella checklist.

## vista-1 (important, in_this_piece, documento): "Con gli stessi colori il pesante è circa il 30 % più chiaro del telaio di oggi", da dire al proprietario, è falsa: sullo schermo, con i colori del Rottame, è uguale o un po' più scuro

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:1030`

- **Che cosa succede.** Il design (:1030) e il piano (docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md:548) ordinano di dirlo al proprietario nel messaggio di fine parte, e il contesto del Task 13 vuole la stessa frase "detta chiaramente" nella checklist. Lui, o chi prova sul PC, mette un pesante accanto a un telaio di oggi con i pezzi Rottame e cerca un pesante più chiaro di un terzo. Lo vede uguale o un po' più scuro: può credere sbagliata la grafica o chiedere di scurirla.
- **Prove.** 1) Scatti veri, stesso posto, stessa ora, stesse tinte, stato 0 (corse/task7/m4p1/1.21.1-neoforge). Media RGB dei pixel diversi da vuoto.png: piazzato-oggi 60,8 (12762 pixel), piazzato-pesante 56,7 (20456 pixel), cioè il 7 % in meno; L* 26,1 e 24,3. Per zona: p1 59,7 e 57,0; p2 42,1 e 43,7; telaio 77,1 e 75,7.
2) Dai file, con il disegno di suit_reference.py (sullo scatto di oggi dà 0 pixel diversi), 144 viste: 24 direzioni per 6 altezze della telecamera, colori del Rottame. Piastre in media -5 %, da -14 a +7; tuta intera in media -9 %, da -23 a +1.
3) Da dove viene il 30 %: docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/codice.md:285-294 fa la media di tutti i texel p1 e p2 dell'atlante (168 contro 131, 178 contro 137), comprese le facce che nessuno vede. In quello di oggi i texel mai visti sono scuri (media 86 in p1), nel pesante no (157). Sui soli texel che si vedono: p1 187 contro 171 (+9 %), p2 200 contro 173 (+15 %). Sullo schermo la differenza sparisce, perché il pesante mostra più piastre scure p2 (31 % dei pixel contro 17, di fronte) e meno telaio chiaro.
Script da rilanciare in <scratchpad>/m4p3/finale/vista: chiaro2.py <cartella degli scatti>, chiaro4.py, chiaro5.py, texelvisti.py; accanto.png mostra i due telai affiancati.
- **Smentite provate.** Ho provato la luminosità percepita (L*): stesso esito. Ho provato una tinta unica bianca su p1 e p2 di tutti e due, il caso più favorevole alla frase: piastre +4 % in media, tuta intera +10 %, e +29 % solo nella vista estrema. Negli scatti addosso, da dietro, dipinti di magenta: +12 %. "Com'era nell'anteprima che ha approvato" non salva la frase: in accanto.png dell'11/12 il pesante sembra più chiaro perché ha le tinte acciaio e quello di oggi i colori del Rottame. Il conto sugli scatti non usa il mio disegno, solo la differenza da vuoto.png.
- **Rimedio.** Solo parole. In design :1030 e piano :548, e nel contesto del Task 13 prima che scriva la checklist: "con gli stessi colori i due telai hanno circa la stessa chiarezza; con quelli del Rottame il pesante appare anzi un po' più scuro, circa un decimo, perché mostra più piastre scure e meno telaio [misurato su piazzato-oggi e piazzato-pesante: 60,8 contro 56,7]", senza "com'era nell'anteprima". Se le ricognizioni non si toccano, una riga nella §15 dice che il 30 % di codice.md:294 e :358 è la media di tutto l'atlante. Nella stessa riga del contesto del Task 13, "from the ground the red eyes show only when the wearer looks down by about 20 degrees" va detta come nel design: da terra quasi nulla fino a 9 blocchi e al più una decina di pixel oltre; con la testa in giù già da 10 gradi 12-20 pixel a 6-8 blocchi, e 20 è il massimo. Nessuna prova nuova: bastano i due scatti che m4p1_shots.sh prende già.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, important, da correggere prima dell'unione: True. Ho provato a smentirlo con conti miei e non ci sono riuscito: la frase e' falsa, e di segno opposto.

1) Scatti veri (corse/task7/m4p1/1.21.1-neoforge). Media dei pixel diversi da vuoto.png: piazzato-oggi 60,78 su 12762 pixel, piazzato-pesante 56,75 su 20456, cioe' -6,6 %. L* 26,1 contro 24,3. suit_reference.py, non modificato, da' 0 pixel sbagliati su tutti e due, quindi la grafica e' quella finale. Per zona: p1 59,7 e 57,0; p2 42,1 e 43,7; telaio 77,1 e 75,7.

2) 184 viste con i colori del Rottame (da terra fra 4 e 15 blocchi tutto attorno, F5 da dietro e di fronte, dall'alto). Piastre in media -7 %, da -14 a +3; tuta intera in media -11 %, da -26 a -2. Nessuna vista si avvicina a +30 %.

3) Da dove viene il 30 %: 168 contro 131 e 178 contro 137 sono le medie di tutti i texel delle toppe (codice/zone.py), senza guardare se si vedono. Con un atlante che porta le coordinate dei texel, i soli texel visti danno 171 e 187 in p1, 173 e 200 in p2. Quelli mai visti danno 86 e 157 in p1, 73 e 160 in p2. Pesati per pixel di schermo i due atlanti sono pari: 192 e 190 in p1, 194 e 204 in p2.

4) "Com'era nell'anteprima che ha approvato" non regge. La sola immagine con i due telai insieme e' accanto.png dell'11/12, e li' il pesante ha le tinte acciaio (media 85) e quello di oggi il Rottame (57). Con il Rottame, nello stesso visore, il pesante da' 52-53.

5) Nessuna decisione scritta vuole la frase: era un [calcolo, RJ§5]. A cb09c2c stava nel design :1030, nel piano :548 e nel contesto del Task 13, che la voleva "said plainly in the checklist".

Gravita': sono solo parole e non tocca un pixel, ma al proprietario si diceva il contrario del vero e chi prova sul PC avrebbe avuto un'attesa che il gioco non mantiene. E' importante, sul bordo basso.

**Sul rimedio**: Prima meta' (la chiarezza): giusta, piccola, solo parole. Non puo' rompere nulla: nessun sorgente, script o passo della CI legge quel testo. E' gia' sul ramo in 3f034cb (design §14.1 e piano) e nel contesto del Task 13; del 30 % restano solo codice.md:294 e :358, che il design smentisce citando RJ§5. Il "circa un decimo" proposto non torna con i numeri accanto: 60,8 contro 56,7 e' un quindicesimo, come dice il testo entrato; il decimo e' la media girando attorno.

Due precisazioni da aggiungere nella checklist e nella bozza del messaggio:
- "con i colori del Rottame", non "con gli stessi colori": con una tinta sola su p1 e p2, nella stessa vista, la differenza sparisce (da -3 a +1 %), e la 4b-2 fara' verniciare.
- "con i pezzi non rotti": da rotte le piastre del pesante sono piu' chiare di quelle di oggi (di fronte 23 contro 16, in media +59 % da terra a 6 blocchi), perche' il rotto A e' 0,46 e quello di oggi circa 0,31. Il design lo dice fra parentesi ("pezzi di Rottame nuovi"), il contesto del Task 13 e la bozza no.

Seconda meta' (gli occhi da terra): scritta cosi' non va, e ha gia' prodotto un numero sbagliato. "12-20 pixel..., e 20 e' il massimo" voleva dire 20 gradi, il limite della testa (BuildLook.HEAVY, headDownLimitDeg), ma si legge come pixel. task-13-contesto.md:13 e task-13-incarico.md:22 ora dicono "twenty when the wearer looks down (20 degrees is the maximum)", e il Task 13 e' gia' partito con quella riga. A 20 gradi i pixel sono 18 a 5 blocchi, 38 a 6, 44 a 8, 26 a 10, 22 a 12: lo dicono RJ§3.3, RP§5.1, lo script occhi.py del primo lettore e il mio conto rifatto. Inoltre non e' un caso raro: succede ogni volta che chi porta la tuta guarda in faccia chi sta a terra, da 5 blocchi in poi.

Testo migliore, da dare subito a chi fa il Task 13: "da terra, con la testa della tuta dritta, gli occhi non si vedono fino a 5 blocchi e piu' lontano sono al piu' una decina di pixel; se chi la porta guarda in giu', per esempio verso di te, si vedono da 5 blocchi in poi: 18 pixel a 5, una quarantina fra 6 e 8, una ventina a 10-12 (la testa della tuta scende al piu' di 20 gradi) [calcolo]".

Le corse finali non aspettano questo rilievo; la checklist e il messaggio al proprietario si'.

**Come chiarirlo**:

## Minori rimandati


## Visti e lasciati

- Elmo che entra nella barra dell'antenna guardando in su: 0,2 px del modello a 40 gradi, fino a circa 1 px fra 60 e 80. Da circa 70 gradi, visto da dietro, il centro della barra sparisce nell'elmo; a testa nuda al più 0,25 px a 90. Il design (:158) lascia la testa libera in su, e il telaio di oggi fa di peggio: a 60 gradi il suo elmo entra nell'alloggiamento della cella.
- Elmo girato di lato da 30 gradi in su: uno spigolo entra nello spallaccio (pieceTorso_p2#7, #9, #11) fino a 0,55 px. Stessa ragione, e non si apre nulla.
- Facce sullo stesso piano a carponi, mentre le braccia girano: fino a 2,4 px² fra piastre delle braccia e del torso (la più grande fra due p1 dello stesso colore). Succede solo quando il gioco costringe a carponi; il telaio di oggi nella stessa posa arriva a 21 px².
- Testa esattamente a 90 gradi in su: 0,25 px² alla pari fra frameHead#1 e frameBody#9. Un angolo solo, un quadratino di 0,09 blocchi.
- Pixel isolati in pugno-fronte (492,407) e (532,394): spigoli fra due facce, come il pixel già deciso in E12. Toglierli cambierebbe l'atlante approvato.
- fila-retro con 23 pixel sbagliati contro i 20 ammessi: tutti isolati, sugli spigoli, senza gruppi. È arrotondamento, e il design (:1117, §14.9) ammette fino a 35; la soglia è nel Task 11 ancora in corso.
- Accovacciati, senza torso, con la testa girata di almeno 35 gradi: circa 20 pixel del secondo strato della skin fra le lamelle, da dietro, all'altezza di un altro pesante, a 4 blocchi. Senza secondo strato 0. È della stessa famiglia di ciò che §14.13 accetta.
- Fessura sotto la finestra a telaio nudo, "una o due righe" (design :1083): a 960x540 è 1 riga da 4 a 8 blocchi, ma 3 a 3 blocchi e 5 a 2. La finestra lì sopra mostra già il pilota.

## Controllati e giusti

- I tre file nel gioco sono quelli approvati: impronte 3f9fa27f174102e5, 6de9c9050a11c682 e 084f9a230016c2fd, rifatte adesso, uguali al passo 6 (design:1052).
- Scatti della fila con la grafica vera contro i file (tools/client/suit_reference.py): fronte 15 pixel diversi su 99980, retro 23 su 96592, tutti isolati; luci 82 attese e 83 viste davanti, 230 e 231 dietro; occhi 184 e 184, di giorno e al buio.
- Scatti di m4p1 e m4p2 (1.21.1-neoforge) aperti e confrontati con docs/superpowers/specs/anteprime/2026-12-24-m4p3/: stessi pezzi, colori, luci e usura; nulla manca, nulla galleggia.
- Facce sullo stesso piano, a riposo: 63 coppie sotto 0,02 px (92,5 px²), nessuna si vede nemmeno con il solo telaio e i due pezzi della coppia, quindi in nessuna combinazione. I quattro stati hanno la stessa geometria (controlli.md:182, design:1082 e :1138).
- Facce sullo stesso piano fra parti che si muovono: 0 visibili in piedi, camminando, accovacciati, accovacciati in cammino, con la testa di lato 0-75 e da 75 gradi in su a 20 in giù.
- Pittura: ogni faccia disegnata dei quattro stati è dipinta per intero, nessun texel trasparente o di riempimento, nessun texel acceso fuori da una faccia (textures/entity/exoframe_heavy.png e _glowmask.png).
- Facce non disegnate: 620, nessuna lascia un buco, contando solo il telaio e il pezzo dello stesso osso: vale in ogni posa e con ogni pezzo montato da solo (geo/exoframe_heavy.geo.json).
- Spie: con tutti i pezzi si vedono solo gli occhi e la cella; le rosse sono coperte dalla piastra del loro stesso osso, quindi in ogni posa (design:1030). Cella 48 texel su 84 (:1065); spalle e gomiti, 16 texel, mai (:1067).
- Ogni pezzo montato da solo tocca il telaio, nei quattro stati. L'unico cubo che si regge su un altro osso, la trave delle anche (tools/art/heavy_design/upper.py:160), resta attaccato camminando, accovacciati e a carponi.
- Pose con oggetti e colpi (arco, balestra, tridente, scudo, cannocchiale, corno, pugno): nessun braccio si stacca dal busto e nessuno entra nell'elmo. In sella non si sta: SuitTick.java:161-163.
- Testa in giù al più 20 gradi (SuitRendererImpl.java:175-184, BuildLook.java:58): il mento scende un po' nel collare, nulla si apre.
- Pilota senza torso, con la testa dritta davanti al corpo: da dietro 0 pixel in piedi, da 45 gradi in giù a 30 in su, e 0 accovacciato guardando dritto o in giù (design:1147, BuildLook.java:58).
- Occhi (README delle anteprime:26-28, design:1030): da terra praticamente nulla fino a 9 blocchi, 41 % a 15, 56 % a 20, al più 10 pixel; 49 % girando di 20 gradi, 7 % a 45; dall'alto 49 % a 15 gradi e 0 a 45. Le frasi sono vere.
- Telecamera (design:1104): il pesante a 6 blocchi è alto 318 pixel e copre l'8,3 % dello schermo, il telaio di oggi a 4 è alto 316 e copre il 15,8 %. Rifatti, tornano.
- Prima persona (design:1140): braccio 231x170 contro 249x170 del segnaposto, nello stesso posto, 0 pixel sulla barra e sul mirino (log di m4p1, criteri).
- Usura (design:1064): anche sullo schermo ogni stato è più scuro di quello prima, in ogni pezzo e in tre viste; L* delle piastre p1 di fronte 25, 20, 14, 10.

## Non controllati

- Il pesante in movimento con la grafica vera (camminare, accovacciarsi, carponi, arco): non c'è ancora uno scatto, l'ho solo calcolato dal modello e dalle pose del gioco. Lo chiude una prova in F5 sul PC o gli scatti china-* del Task 12.
- Le altre tre varianti: gli scatti con la grafica vera sono solo di 1.21.1-neoforge. Li chiude la fila di m4p3_shots.sh sulle altre tre.
- Elmo rotto con la cella carica: nella fila il rotto è a luci spente. Dal conto si accendono solo i quattro pezzi esterni degli occhi (74 pixel contro 130 a 5 blocchi). Lo chiude uno scatto da vicino con lo stato 3 e la cella piena.
- Chi dorme con il pesante addosso: le parti stanno fra loro come in piedi, ma non l'ho disegnato sul letto. Lo chiude uno scatto.
