# Lente `design`

Esito: **with fixes**. Il design dice ciò che il pezzo fa: i numeri di §15 sono quelli delle sedici corse e dei rapporti, le voci di §11 e §13 sono chiuse e le risposte del proprietario rispettate. Restano sette correzioni di solo testo, tutte minori: nessuna tocca il gioco, gli strumenti o un pixel.

## design-1 (minor, in_this_piece, documento): §11 dice ancora che la fonte del modello si guarda "prima della pubblicazione", il contrario delle altre righe corrette

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:730`

- **Che cosa succede.** Chi cerca in §11 che cosa resta delle risposte del proprietario legge in fondo alla riga 730 "Prima della pubblicazione: la fonte (domanda 10)" e rimanda la domanda alla M5. §3.11 dice l'opposto, in grassetto. Se il piano era gratuito, il credito manca da un repository pubblico finché qualcuno non legge l'altra riga.
- **Prove.** design:730 contro design:232 ("Non può aspettare la pubblicazione (M5), come si diceva qui"), :522, :1007 ("non aspetta la pubblicazione"), :1223 ("se va citato già adesso") e docs/test-in-gioco/m4p3-grafica-pesante.md:253 ("conta già adesso"). Il commit 3ad9f50 ha corretto :232, :247, :522, :1007, :1223 e la checklist, non :730, che c'era già alla base 465d185. L'elenco delle correzioni dice "§11 punto 11", ma la riga corretta (:522) è il punto 11 di §7: la voce di §11 è rimasta fuori.
- **Smentite provate.** Potrebbe essere storia della 4p-1. Ma nella stessa riga le altre risposte sono state aggiornate in questa parte (due volte "chiusa"), quindi chi legge la prende per lo stato di oggi.
- **Rimedio.** Ultima frase della riga: "La fonte (domanda 10) non aspetta la pubblicazione: chiesta al proprietario il 25 dicembre 2026 (§3.11)." La tiene un grep di "Prima della pubblicazione" nel design, che non deve trovare nulla.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Ho cercato una decisione o una riga che la superasse e non c'è. `design:730` (§11) finisce ancora con «Prima della pubblicazione: la fonte (domanda 10)». §3.11 (:232) dice in grassetto «Non può aspettare la pubblicazione (M5), come si diceva qui», e lo stesso dicono :522, :1007, :1223 e la domanda 4 della checklist. La frase è del 18/12, e `3ad9f50`, che ha corretto gli altri posti, l'ha saltata: `esiti-documenti.md` dà per corretto «§11 punto 11», ma la riga corretta è il punto 11 di §7 (:522). Non è storia da lasciare: la stessa riga è stata aggiornata in questa parte (`a4f30ec`, i due «chiusa»). È l'unica rimasta fra design, checklist e memoria. Minore, perché la domanda al proprietario è già partita e §15 lo dice.

**Sul rimedio**: Giusta, intera e piccola: una frase, solo testo, nessuna corsa. Va tenuto il punto e virgola in fondo, perché è una voce di elenco. Non rompe nulla. Il grep di guardia si fa sul design e non sul piano (:537) né sulle ricognizioni, che lo dicono come storia.

**Come chiarirlo**:

## design-2 (minor, in_this_piece, documento): Le facce più vicine che si vedono stanno a 0,05 pixel, non a 0,0625, e nessun controllo del generatore tiene quel margine

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:1210`

- **Che cosa succede.** Chi ritocca l'elmo o una piastra legge che nessuna coppia sta entro 0,03 pixel, che il minimo è 0,0625 e che "lo pretendono i controlli del generatore". Avvicina due facce a un centesimo di pixel, vede i controlli verdi e crede che il margine ci sia ancora. Nel gioco facce così vicine, da lontano, fanno le strisce che questa parte ha tolto.
- **Prove.** design:1210 cita RP§5 (prove.md:349), ma un altro studio della stessa parte lo corregge, controlli.md:205 (RV§3.3): "0,05 px (0,0088 blocchi), le pieghe della cresta dell'elmo, 12 coppie … RP§5 dà 0,0625 come minimo: è 0,05". Rimisurato da me sulla geometria committata: 12 coppie esposte a 0,05 (le pieghe di tools/art/heavy_design/upper.py:58-60), 4 a 0,0625, 46 a 0,125, nessuna sullo stesso piano. Il controllo cerca solo facce sullo stesso piano (surfaces.py:3 e :15, EPS = 1e-6): su una copia, con le pieghe a 0,01, 0,001 e 0,0001 pixel dalla faccia accanto, check(build()) non segnala nulla. HeavyGeometryTest non ha una regola così.
- **Smentite provate.** 0,05 è sopra lo 0,03 della stessa frase, quindi "nessuna coppia entro 0,03" è vera, e le sei viste da vicino non mostrano strisce: la grafica è giusta. Le impronte di check_art.sh fermano un cambio non voluto, non uno voluto.
- **Rimedio.** "la distanza più piccola fra due facce che si vedono è 0,05 pixel, 0,009 blocchi, le pieghe della cresta dell'elmo [calcolo, RV§3.3]. Che nessuna coppia in vista stia sullo stesso piano lo pretendono i controlli del generatore, il margine no; nel client lo dicono le sei viste da vicino qui sopra". Solo testo. Lo tiene la misura di RV§3.3 rifatta sulla geometria committata.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Rimisurato sulla geometria committata (`vicine.py`, nella mia cartella): in tutti e quattro gli stati dei pezzi le facce in vista più vicine stanno a 0,05 pixel, 0,0088 blocchi. Sono 12 coppie, le due pieghe della cresta dell'elmo; a 0,0625 ce ne sono altre 4. Lo dicono già RV§3.3 («RP§5 dà 0,0625 come minimo: è 0,05») e il commento del generatore (`tools/art/heavy_design/upper.py:58`: le pieghe sono larghe 0,05 in più per lato). È falso anche «Lo pretendono i controlli del generatore»: `surfaces.py` rifiuta solo lo stesso piano (`EPS` 1e-6). Su una copia ho portato le pieghe fino a 0,00001 pixel dal piano vicino e `check()` dà 0 problemi; a 0 ne dà 8 (`margine.py`). Neanche `HeavyGeometryTest` guarda le distanze. Minore: oggi nel gioco non si vede nulla, ma chi ritocca un cubo crede di avere una guardia che non c'è.

**Sul rimedio**: Giusta: 0,05 × 3 × 0,9375 / 16 = 0,0088, cioè 0,009 blocchi. Solo testo, nessun pixel cambia. §14.6, checklist:43 e `tools/art/README.md:131` dicono già «nessuna faccia sovrapposta» e restano come sono. Un controllo sul margine sarebbe un cambio agli strumenti: adesso non serve.

**Come chiarirlo**:

## design-3 (minor, in_this_piece, documento): Se cambia la distanza della telecamera cade anche `accovacciato`: §14.8 dice due controlli, §15 uno solo

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:1111`

- **Che cosa succede.** Il proprietario risponde alla domanda 1 della checklist ("la vuoi più vicina o più lontana? Costa un numero"). Chi cambia `cameraFactor` rifà `m4p1_shots.sh` e, oltre a `telecamera` e `indossato`, vede `KO accovacciato`. §14.8 non lo prevede, §15 dice che cade la sola `telecamera`, e §14.9 dice che ogni KO non previsto "è un difetto da capire, non una soglia da spostare": cerca un guasto nel pilota accovacciato che non c'è.
- **Prove.** design:1111: "Con le costanti nuove cadrebbero `telecamera` e `indossato`; `finestra` no" (42885fa, 24/12). design:1190, al presente: "Con `cameraFactor` del pesante a 1 cade la sola `telecamera`"; è vero solo per la corsa del 24/12, fatta con le costanti di 4 blocchi (rapporto del Task 9, righe 85-93). Il controllo `accovacciato` è arrivato dopo (8aeb419, 25/12): `china-fronte` è in terza persona, e tools/client/m4p1_shots.sh:886-905 vuole ogni lato del riquadro entro 2 pixel (ROW_TOL, :500) da CROUCH_RECT 50x47+455+306 (:471), misurato a 6 blocchi. Portato ad altre distanze e tagliato su TORSO_RECT [calcolo mio]: a 4 blocchi circa 66x53+447+324, a 5 circa 60x56+450+313; con uno scarto di 0,2 blocchi il fondo è già fuori dai 2 pixel. Che `indossato` cada con le costanti di oggi lo dice anche m4p1_shots.sh:209-210.
- **Smentite provate.** La frase di §14.8 è una previsione scritta prima del controllo, e quella di §15 racconta una corsa vera. Ma tutte e due si leggono come lo stato di oggi, si contraddicono fra loro, e la distanza è una domanda ancora aperta. Ho cercato un avviso altrove (README degli strumenti, testata dello script, checklist, compat): nessuno dice di rimisurare CROUCH_RECT.
- **Rimedio.** :1111 → "Con le costanti nuove cadrebbero `telecamera`, `indossato` e `accovacciato` (§14.13)", più "chi cambia la distanza rimisura `CAMERAS`, `WORN_RECT` con i due rapporti, `WINDOW_RECT` con `PILOT_MIN`, e `CROUCH_RECT`". :1190 → "Con `cameraFactor` del pesante a 1, e le costanti ancora di 4 blocchi, cadeva la sola `telecamera`". Per vederlo dal vero basta una corsa di `m4p1_shots.sh` su una variante con il fattore a 1: tre KO, quei tre.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. `accovacciato` misura `china-fronte`, che è in terza persona, e vuole ogni lato entro 2 pixel da `CROUCH_RECT` 50x47+455+306, misurato a 6 blocchi (`m4p1_shots.sh:471`, :886-905). Ho rifatto il conto con il disegnatore degli studi (`distanze.py`, nella mia cartella). A 6 blocchi ridà il riquadro esatto; a 4 viene 64x36+448+327, a 5 60x55+450+314, e già a 5,8 e a 6,2 un lato è fuori di 3. Quindi con le costanti nuove cadono in tre, e a :1111 manca `accovacciato`: la frase è del 24/12, il controllo è entrato il 25. A :1190 «cade la sola `telecamera`» è al presente, ma quella corsa aveva le costanti di 4 blocchi ed era prima di `accovacciato` (task-9-report.md:85). In più §15 vince su §14, quindi fra le due frasi che si contraddicono vince quella sbagliata. La distanza è la domanda 1 al proprietario: chi la cambia troverebbe un `KO` che il design non annuncia e cercherebbe un difetto del pilota che non c'è.

**Sul rimedio**: Giusta e di solo testo. È giusto lasciare fuori `finestra`: a 4 blocchi nel suo riquadro restano 2640 pixel, contro un minimo di 1220 (cadrebbe solo molto più lontano: a 8 blocchi 1102). A :1190 aggiungerei «e prima che ci fosse `accovacciato`». L'elenco di ciò che si rimisura basta in un posto solo, §14.8. Per essere intero gli mancano i due JUnit con i numeri scritti (`BuildLookTest:59`, `SuitCameraTest`) e gli scatti di riferimento in terza persona: o si aggiungono, o si scrive che l'elenco è delle sole costanti di `m4p1_shots.sh`.

**Come chiarirlo**:

## design-4 (minor, in_this_piece, documento): La checklist promette per la 4e ginocchia, gomiti e pistoni che si muovono, che nessun progetto prevede

`docs/test-in-gioco/m4p3-grafica-pesante.md:27`

- **Che cosa succede.** Il proprietario legge che ginocchia e gomiti non si piegano, i pistoni non scorrono e qualche pezzo ne attraversa un altro, e che le animazioni "Arrivano con la parte 4e". Al passo 15 (:184) lo prende per atteso e aspetta dalla 4e ciò che la 4e non fa: se va bene porta l'apertura all'ingresso e la posa di ingresso, e se la sua prova non riesce slitta alla M5.
- **Prove.** docs/superpowers/specs/2026-11-19-m4-stazione-design.md:457: 4e = prima una prova da buttare, poi "animazione di apertura all'ingresso e posa di ingresso (ANI-01)… e se ci stanno C-09 e ANI-06", "se lo spike non riesce, M5"; :544 "può non riuscire". C-09 è il cambio della cella, ANI-06 le braccia del pilota (ricognizioni/2026-11-19-m4-requisiti.md:123 e :325). I pezzi che si attraversano sono ANI-04 e ANI-05: M4:568 li fa aspettare Q-02, e :597 dice che Q-02 resta aperta, "non M4"; in M3 (:327) sono due strade, a scelta del proprietario. Nessun documento prevede ginocchia, gomiti o pistoni. Il modello non ha ossa per muoverli: 86, una per arto e per zona di pezzo, e checks.py, HeavyGeometryTest e l'impronta `ossa` di check_art.sh vogliono proprio quelle. Frase nata in 44cb7fa.
- **Smentite provate.** Le checklist di prima dicono "Le animazioni della tuta (parte 4e), come quella di apertura quando ci si entra" (m4a-stazione.md:118): promessa giusta, più stretta. m3a-vedere-il-telaio.md:106 dava gli attraversamenti per previsti con la milestone 4, ma il design di M4 li ha poi rimandati.
- **Rimedio.** "La parte 4e, se la sua prova riesce, porta l'apertura quando ci si entra; ginocchia, gomiti e pistoni che si muovono non sono previsti in nessuna parte." E in §15, "Per le parti dopo", una voce per la 4e, che oggi manca (c'è solo §7 punto 12, design:525): le 86 ossa sono le stesse dei due telai, nessuna è per un ginocchio, un gomito o un pistone; muoverli chiede ossa nuove nei due generatori, i test delle 86 ossa e l'impronta `ossa`. Solo testo.
- **Cambia un pixel**: False. **Fiducia**: medium

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. La riga 27 elenca ginocchia e gomiti che non si piegano, pistoni che non scorrono e pezzi che si attraversano, e chiude con «Arrivano con la parte 4e». Il passo 15 (:184) ripete che gli attraversamenti sono attesi perché «le animazioni arrivano con un'altra parte». Nessun documento lo prevede. Il design M4 (:457) dà alla 4e una prova da buttare e, se riesce, l'apertura e la posa d'ingresso, più il cambio cella e le braccia del pilota se ci stanno; :544 dice che può non riuscire; :568 e :597 lasciano le piastre che si attraversano a una domanda aperta, «non M4». I due telai hanno le stesse 86 ossa: sei seguono il giocatore (testa, busto, braccia, gambe) e nessuna è per ginocchia, gomiti o pistoni. In `docs/memoria` non c'è una richiesta del proprietario, e le checklist di prima (m4a:118, m4b1:52, m4d:63) dicono solo «le animazioni (parte 4e)». Minore, ma lo legge il proprietario, ed è una promessa che nessuno ha fatto.

**Sul rimedio**: La frase per la riga 27 è giusta. Va corretto anche il passo 15, per esempio: «è atteso: la tuta muove gli arti come il giocatore, e se cambiarlo lo decide il proprietario, anche da ciò che annoti qui». La voce in più in §15 non serve: §7 punto 12 nomina già la 4e, e descrivere ossa nuove per una cosa che nessuno ha chiesto è un desiderio, non una correzione. `m3a-vedere-il-telaio.md:106` ha una promessa simile sulle piastre, ma è di novembre e fuori da questa parte.

**Come chiarirlo**:

## design-5 (minor, in_this_piece, documento): La cella accesa: 586 pixel dati per misurati in §10.1 e §13, ma nel gioco sono 588

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:578`

- **Che cosa succede.** Chi rimisura la cella o tocca CELL_MIN confronta il suo 588 con §10.1 ("586 in 50x20 [calcolo, RP§1.1; misurato, §15]") o con §13 (:956, "con la grafica vera sono 586, §14.9") e cerca due pixel che non sono un difetto.
- **Prove.** design:578 e :956 contro design:1121 ("586 … [calcolo…; misurati 588, nello stesso riquadro]") e :1188 ("588 pixel in 50x20+455+229, i 586 del riferimento e due di bordo"), tools/client/m4p1_shots.sh:439, tools/client/m4p2_shots.sh:170, tools/client/README.md:252, :278, :279 e :354 ("586 luci attese e 588 viste"); 588 nelle corse finali delle quattro varianti. Le due frasi sono nate in questa parte (a4f30ec).
- **Smentite provate.** "misurato, §15" potrebbe voler dire "il misurato sta in §15". Ma a :956 non c'è nemmeno quel rimando, e 586 è dato come il valore della grafica vera.
- **Rimedio.** :578 → "588 in 50x20 [misurato, §15; 586 nel riferimento calcolato, RP§1.1]"; :956 → "con la grafica vera sono 588, §15". Lo tiene un grep di 586 nel design: resta solo accanto alla parola calcolo o riferimento.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. 586 è il numero calcolato, 588 quello misurato. Nei log delle corse finali `cella`, `luci-giorno` e `luci-buio` danno 588 in 50x20+455+229 su tutte e quattro le varianti. `design:578` mette «misurato, §15» accanto a 586, ma §15 (:1188) dice 588, «i 586 del riferimento e due di bordo». `design:956`, fra i fatti misurati nel client vero, dà 586 e rimanda a §14.9, che dice «misurati 588». Nessuna decisione vuole 586: l'incarico del Task 13 lo chiedeva, ma aggiungeva che i valori misurati delle corse finali vincono (task-13-contesto.md:10). Le due frasi sono nate in questa parte (`a4f30ec`). Minore: due pixel, lontani dalla soglia di 290.

**Sul rimedio**: Giusta e piccola, solo testo. A :578 conviene lasciare in vista che cambia il riquadro (50x21 nello spike, 50x20 adesso) e che nel riferimento sono 586: con 588 in tutti e due i posti la frase sembrerebbe dire che non è cambiato nulla. :1121 e :1188 sono già giuste. Piano e ricognizioni restano, perché dicono il calcolo di allora.

**Come chiarirlo**:

## design-6 (minor, in_this_piece, documento): §3.11 non dice che con il piano gratuito va cambiata anche LICENSE, mentre la memoria lo dice citando §3.11

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:232`

- **Che cosa succede.** Il proprietario risponde "gratuito". Chi ha solo il design aggiunge la riga nei crediti del README.md e si ferma. LICENSE continua a riservare tutti i diritti su ogni modello e texture e a vietarne le opere derivate, anche per le parti che vengono da un modello CC BY 4.0: due file del repository pubblico si contraddicono.
- **Prove.** design:232 nomina solo la riga nei crediti (così la checklist :253); la parola LICENSE nel design non c'è. docs/memoria/mappa.md:136 invece elenca "una riga nei crediti di README.md…, una riga in LICENSE, e l'eccezione alla regola dei nomi" e rimanda a "design del pesante §3.11". Il secondo lettore della lente mancante aveva chiesto proprio l'eccezione in LICENSE. LICENSE: la licenza copre "all of its game assets (textures, models…)" e vieta le opere derivate; README.md:75 dice lo stesso.
- **Smentite provate.** Se il piano era a pagamento non cambia nulla, e forse la riga in LICENSE non è obbligatoria. Ma la memoria la dà per decisa e la attribuisce a un paragrafo che non la nomina, e la memoria la legge solo chi coordina.
- **Rimedio.** In §3.11, dopo "modificato, rifatto a cubi": "e una riga in `LICENSE`, che oggi riserva tutti i diritti su ogni modello e texture". Lo tiene un grep di LICENSE nel design.
- **Cambia un pixel**: False. **Fiducia**: medium

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: False. §3.11 dice che cosa entra se il piano era gratuito e nomina solo i crediti del `README.md`; lo stesso fa la domanda 4 della checklist. `docs/memoria/mappa.md:136`, scritta nello stesso momento (`20a1c6b` e `3ad9f50`), elenca anche «una riga in `LICENSE`» e rimanda a §3.11, che non la dice. `LICENSE:4-6` copre «all of its game assets (textures, models...)» e vieta le opere derivate: chi seguisse §3.11 alla lettera lascerebbe due file pubblici che si contraddicono. Quella riga viene dalle precisazioni accettate di `mancante-1`, quindi è una dimenticanza e non una scelta. Minore e non urgente: conta solo se la risposta è «gratuito», chi la riceve legge prima la memoria, che è completa, e per il credito in sé alla licenza CC BY 4.0 basta la riga nel README.

**Sul rimedio**: Giusta e piccola; se i testi si correggono comunque prima dell'unione, può entrare nello stesso commit. La riga in `LICENSE` può rimandare ai crediti del README senza scrivere il nome del servizio, così l'eccezione alla regola dei nomi resta una sola. Metterei la stessa aggiunta nella domanda 4 della checklist, perché `LICENSE` è un testo del proprietario e cambiarlo vuole la sua parola. Non rompe nulla.

**Come chiarirlo**:

## design-7 (minor, in_this_piece, documento): §13 dà tre righe al controllo `visuale`, che da questa parte ne vuole cinque

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:957`

- **Che cosa succede.** Chi ripassa `visuale` con il design in mano legge `1.0000 0.9250 1.0000` "sulle quattro varianti"; nel log ne trova cinque, con un 1.1000 che il design non spiega da nessuna parte.
- **Prove.** design:957 contro tools/client/m4p1_shots.sh:512 (`VIEWS="1.0000 1.1000 1.0000 0.9250 1.0000"`, cambiato in 48eb908, la telecamera di questa parte) e tools/client/README.md:266, che spiega 1.1000: da spettatore si vola. Il piano (:431) lo dice, §14 e §15 no. Nella stessa sezione questa parte ha aggiornato la riga accanto, :956.
- **Smentite provate.** §13 racconta la 4p-2, e allora le righe erano tre: per questo è l'ultimo dei rilievi. Ma la frase è al presente, e la sezione è stata aggiornata dove la 4p-3 ha cambiato un numero.
- **Rimedio.** Aggiungere dopo l'elenco: "(dalla 4p-3 cinque, `1.0000 1.1000 1.0000 0.9250 1.0000`, perché la C passa da spettatore per `telecamera`, §14.8)". Lo tiene il confronto con `VIEWS` di m4p1_shots.sh.
- **Cambia un pixel**: False. **Fiducia**: medium

**Secondo lettore**: refuted, none, da correggere prima dell'unione: False. `design:957` sta in §13, «Riporti della 4p-2», fra i fatti misurati in quelle corse, dove le righe erano davvero tre. Il piano della 4p-3 (:537) ha deciso: «In §11 e §13 solo il segno delle voci chiuse», e i fatti nuovi in §15. Anche la voce sopra, :955, tiene i numeri di allora (`PREVIEW_MIN` 3410, `ROT_MIN` 4970, la cella a 600). Chi lavora a `visuale` legge lo script e il suo README, corretti nello stesso commit che ha cambiato la lista (`48eb908`): `m4p1_shots.sh:312-320` e :510-512, `tools/client/README.md:266`, con il perché dell'1.1000. Non sono riuscito a seguire la frase fino a qualcuno che sbaglia. Resta vero che né §14 né §15 dicono che la lista è cambiata (RC§5.4 prevedeva di no): è un'aggiunta utile, non un difetto.

**Sul rimedio**: Non necessaria, e la parentesi in §13 andrebbe contro la decisione del piano. Se §15 si riapre per `design-3`, il posto giusto è la voce sulla telecamera (:1190), con mezza frase: «il passaggio da spettatore cambia anche le righe di `visuale`, ora `1.0000 1.1000 1.0000 0.9250 1.0000`».

**Come chiarirlo**:

## Minori rimandati


## Visti e lasciati

- design:1024 attribuisce a §3.4 la frase sul package della configurazione di Fabric, che sta solo in §10.2 (:628): rimando innocuo, §14.15 dice la cosa giusta
- docs/arte/README.md:7 "Due eccezioni" contro §1.4 "L'unica eccezione": §1.4 parla del solo pesante, punto già giudicato
- §14.8 "(e2) di check_jars.sh, che oggi vuole esattamente cinque classi client": istruzione datata per il compito, ora sono sei
- §14.9 "da due a tre minuti" per m4p3_shots.sh contro 133-196 secondi misurati: arrotondamento, i numeri sono in §15
- §15, soglie di m4p2 "stessi valori sulle quattro varianti": vero per i valori citati
- §14.4 "16 texel" (disegnati) e docs/arte/README.md "26 texel" (distinti): due modi di contare, giusti tutti e due
- client_shot.sh cambiato dopo l'inizio delle corse finali: solo il controllo del file del giocatore, ripassato sulle copie degli scatti (ruling E21)
- §15 non racconta la lettura `mancante`: §14.6 ha già il testo giusto, nessuno ne resta ingannato
- docs/arte/README.md:9 "scatole allineate agli assi" contro i 116 cubi ruotati del pesante: è la direzione generale, la sezione del pesante lo dice
- §3.11 "nel repository dal 24 dicembre": le anteprime c'erano dall'11/12, ma sono immagini e non il modello
- design:187, :190, :347, :419, :498, :501, :656, :659-660 lasciate com'erano: stanno nell'elenco delle sezioni superate in testa a §14 (:1024), voluto

## Controllati e giusti

- §14.1 e §14.4: usura e luce media rifatte sull'atlante committato (design:1030, :1065); stati 1-3 = 64,2 % dei texel dipinti
- Luci: 84 della cella, 18 degli occhi, 26 delle spie; 16 texel mai visibili; 32 cubi accesi su 1527 (design:1066-1068, :1220; docs/arte/README.md:187-189)
- Impronte di §14.3 come nei rapporti; le tre approvate uguali in tools/check_art.sh:78-92, e §14.6 con tools/art/README.md:90-95 e :138 dicono ciò che lo script fa
- §14.2 e §14.6: comandi, uscite e controlli come in tools/art/heavy.py e tools/art/heavy_design/checks.py; 42 prove negative in selftest.py
- Modello: 86 ossa, 1527 cubi, 116 ruotati, 7365 facce, 4763 toppe (design:1073, :1197)
- §14.7, §14.8 (aggancio), §14.13, §14.15 come nel codice: BuildLook.java:38, SuitCamera.java:56-62, PilotPose, SuitLayer, SuitReach, ItemReachMixin, BrushReach120Mixin
- §14.9: dieci costanti cambiate in m4p1_shots.sh e cinque in m4p2_shots.sh, con i valori di §15 (design:1121, :1188-1189)
- §14.10: sedici corse su sedici a 0, circa un'ora e mezza in tutto; 50 scatti di riferimento, 26+12+12 (design:1123, eb6774a)
- §15, fatti nel client, uguali ai log delle corse finali sulle quattro varianti (design:1186-1196)
- §15, fatti fuori dal client: 516 JUnit, 318 test in mondo, +320 KB per jar, check_art.sh da 62 a 97 secondi (design:1197-1200, con i rapporti del Task 13 e delle correzioni)
- Rilettura e ultima revisione raccontate come nei verdetti (design:1206-1207); gara del setblock 3 su 60, poi 0 su 30 (design:1208, rapporto del Task 14:90-91)
- Voci di §11 e §13 lasciate a questa parte chiuse una per una (design:1209-1217), salvo l'ultima frase di :730
- 39 righe del visore: scene.html e geo.js non toccati dalla parte, l'appendice A di RS è ancora applicabile (design:1222)
- Tutti i rimandi RG, RV, RS, RJ, RP, RC di §14 e §15 portano a un paragrafo che esiste
- Correzioni di chi coordina (e7de786, 3ad9f50): coerenti fra loro in design:232, :247, :522, :1007, :1089, :1223, checklist:253 e docs/arte/README.md:7; il nome del servizio non compare
- Risposte del proprietario: §3.12 domande 1, 2, 3, 6, 9, 11 fatte, 10 aperta e scritta come ancora da fare; la frase "a lui si dice" di §14.1 è nella bozza del messaggio; M4 §9 non promette altro a questa parte
- Checklist: i passi 3, 6, 9, 12, 18, 20 citati dal design e le quattro domande in fondo esistono e dicono quello; il passo 2 torna con la geometria (a 20 gradi i piedi stanno alla riga 562 a 4 blocchi, fuori, e alla 485 a 6 [calcolo])
- Da dove cominciano le parti dopo: 4b-2 da §7 punto 12 (design:524) e §15 (:1219); 4e da §7 punto 12 (:525), M4:457 e M3 §10
- Ingressi del task test dichiarati in build.gradle.kts:187: il buco della cache segnalato nel rapporto del Task 7 è chiuso
- Modifiche agli altri design lette per intero: nessun errore trovato

## Non controllati

- I termini della licenza del servizio esterno come li riporta §3.11: li chiude una rilettura della sua guida
- Le 39 righe del visore non riapplicate da me: le chiude la prossima anteprima, che vuole un browser
- Che cadano proprio i tre controlli `telecamera`, `indossato` e `accovacciato` con la distanza cambiata è un calcolo mio: lo chiude una corsa di m4p1_shots.sh su una variante con cameraFactor a 1
- L'esito dei server dedicati nella frase della checklist: lo controlla chi coordina
- Gli "11-20 secondi in più in CI" di §14.6 sono un calcolo: li chiude il tempo del passo check_art.sh nei registri della CI prima e dopo
- Quanto le luci sembrano spente, i fotogrammi con venti pesanti e il salto della telecamera: solo il PC, passi 9, 18 e 3
