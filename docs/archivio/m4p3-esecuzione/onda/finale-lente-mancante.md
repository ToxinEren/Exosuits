# Lente `mancante`

Esito: **with fixes**. Nel gioco, nella grafica, nelle immagini e nei messaggi dei commit non ho trovato nulla che fermi l'unione, e la parte non pubblica dati personali. Prima di main servono le tre correzioni di testo qui sopra, i due giri di correzioni già in corso e le corse con gli scatti del Task 12; insieme va chiesto al proprietario, in parole semplici, da quale piano del servizio esterno viene il modello, perché è già pubblico.

## mancante-1 (important, in_this_piece, documento): La fonte del modello del pesante è rimandata a "prima di pubblicare la mod", ma il repository è pubblico e il modello c'è già: al proprietario non lo dice nessuno

`docs/test-in-gioco/m4p3-grafica-pesante.md:253`

- **Che cosa succede.** Il proprietario apre la checklist e alla domanda 4 legge: "Finché la mod non si pubblica non serve nulla". Non è così. Geometria, atlante e generatore del pesante sono nel repository pubblico dalla sera del 24/12, sotto un LICENSE che riserva tutti i diritti su modelli e texture, e nessuna riga dice che alcune parti sono rifatte sul modello di un servizio esterno. Se quel modello era stato fatto con il piano gratuito, la fonte va citata già adesso. Può accorgersene chiunque guardi il repository, non lui: la bozza del messaggio di chiusura dice "[Nessuna domanda aperta.]", e la domanda sta solo in fondo a una checklist (di checklist compilate non ne è tornata nessuna da M1, docs/memoria/mappa.md:126).
- **Prove.** 1) Il testo: m4p3-grafica-pesante.md:253 "Prima di pubblicare va controllato lì se è stato usato un servizio esterno, e se chiede di essere citato. Finché la mod non si pubblica non serve nulla." Lo stesso rinvio sta nel design 2026-12-11-exoframe-pesante-design.md:232, :247, :1007, :1219 e in docs/memoria/LEGGIMI.md:41.
2) "Se è stato usato" ha già risposta, ed è sì: docs/memoria/mappa.md:132 ("alcuni pezzi vengono da un servizio esterno di modelli 3D") e ricognizioni/2026-12-10-pesante.md:125, :154. L'ho riletto nel testo del pacchetto: elmo, spallacci, griglie degli stinchi e turbine sono rifatti su quel modello, senza nessuna nota di licenza.
3) Il repository è pubblico: docs/memoria/regole.md:59-60, 24/12, "Vale al posto di repo privato", "tutto ciò che si committa lo legge chiunque". Il rinvio è dell'11 e del 18/12, quando la regola era ancora "privato": cambiata la regola, nessuno l'ha riletto.
4) Il modello è già fuori: 48b9ce2 (il generatore) e cb09c2c (i tre file del gioco), 24/12 sera, su origin/m4p3-arte.
5) Che cosa chiede il servizio, letto oggi nella sua guida e nel suo listino: i modelli fatti con il piano gratuito hanno la licenza CC BY 4.0 e vanno accompagnati dal credito (la guida fa l'esempio di una riga nel README di un progetto); con un piano a pagamento nessun obbligo. La CC BY vale quando si mette il materiale a disposizione del pubblico, anche modificato, non quando esce una mod.
6) LICENSE:4-6 ("all of its game assets (textures, models...)"), README.md:75; README.md:79 (Crediti) non ne parla.
7) Nessun ruling (M4p3-1…30, E1…E23), né il registro, né la bozza del messaggio nominano la fonte.
- **Smentite provate.** Sa già che il repository è pubblico e ha accettato la sagoma il 27/11: ma quello è il rischio di somiglianza, non l'obbligo di citare. Le immagini del pesante erano pubbliche dall'11/12: erano immagini, non il modello. La geometria è rifatta a cubi e senza pixel di terzi (ricognizione del 10/12): per questo non lo chiamo critico, e se il credito sia dovuto lo decide il piano usato, che dal repository non si ricava. Resta falsa la frase che gli dice di non fare nulla, e resta il fatto che nessuno glielo chiede.
- **Rimedio.** Solo testo, nessuna corsa. (a) Nel messaggio di chiusura, al posto di "Nessuna domanda aperta", una domanda in parole semplici: "Alcune parti del pesante sono rifatte su un modello 3D creato con un servizio esterno nell'altra sessione, e adesso il modello è nel repository, che è pubblico. Con quale piano era stato fatto? Se era quello gratuito va citata la fonte: aggiungo una riga nei Crediti del README, e lì il nome del servizio va scritto". È un'eccezione a regole.md:71, quindi serve la sua parola. (b) Checklist:253: via "se è stato usato" e l'ultima frase; al loro posto "il repository è pubblico, quindi conta già adesso". (c) La stessa correzione nel design (:232, :247, :1219) e, da chi coordina, in LEGGIMI.md:41 e mappa.md:132. Il servizio non si nomina finché lui non risponde. Prova: grep di "Finché la mod non si pubblica" non trova più nulla.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, important, da correggere prima dell'unione: True. Ho provato a smentirlo e non ci riesco. `docs/test-in-gioco/m4p3-grafica-pesante.md:253` (`44cb7fa`, 25/12) dice al proprietario: «Prima di pubblicare va controllato lì se è stato usato un servizio esterno ... Finché la mod non si pubblica non serve nulla». Sono sbagliate tutte e due le metà.
(1) «Se è stato usato» ha già risposta. `docs/memoria/mappa.md:132` e lo studio `docs/superpowers/specs/ricognizioni/2026-12-10-pesante.md` §1.5 dicono che alcune parti vengono dal modello del servizio. Il `LEGGIMI.txt` del pacchetto (:4-9) le elenca: elmo rifatto sulle sue misure, spallacci con sei fori, griglie degli stinchi, turbine, grana. Le quattro immagini di `strumenti/originali/` sono schermate della pagina del servizio con quel modello aperto. Nelle anteprime approvate quelle parti si riconoscono.
(2) «Finché non si pubblica» non vale più. Il repository è pubblico (API ricontrollata adesso: `visibility: public`). Il generatore e i tre file sono sul server dalla sera del 24/12 (`48b9ce2`, `cb09c2c`). Il listino del servizio dà ai modelli del piano gratuito la licenza CC BY 4.0. Il testo della licenza (§1.i e §3.a) chiede la citazione quando il materiale, anche modificato, è messo a disposizione del pubblico con qualunque mezzo, non quando esce il jar.
La decisione scritta di aspettare esiste (design §3.11 e domanda 10: :232, :247, :522, :1007, :1219; e il piano), ma è dell'11 e del 18/12, quando il repository era privato. La regola è cambiata la mattina del 24/12 e nessuno l'ha riletta: né i ruling, né i minori, né i due elenchi di correzioni (nei due cloni consegnati stanotte la riga è uguale), né la bozza del messaggio, che chiude con «[Nessuna domanda aperta.]».
Non è `critical`: geometria e pixel sono rifatti, nulla di terzi è copiato, e se una riga è dovuta dipende dal piano usato, che sa solo il proprietario. È `important` perché la frase lo rassicura proprio nell'unico caso in cui la domanda conta, mentre `LICENSE:4-6` e `README.md:75` riservano tutti i diritti su ogni modello e texture.

**Sul rimedio**: Giusto, piccolo e di solo testo: nessuna corsa da rifare. L'unione a `main` non deve aspettare la risposta, perché il modello è già sul server e la licenza si ripristina da sola se si rimedia entro 30 giorni da quando lo si scopre (§6.b.1). La domanda conviene mandarla subito, senza aspettare la chiusura.
Da completare così:
- Luoghi: anche il titolo in grassetto della domanda 4 («prima di pubblicare la mod») e il design a :522, :1007 e :1220. Si cercano per testo, perché nel clone del Task 13 le ultime righe sono scese di quattro. La prova con il grep va fatta anche su «servizio esterno» e «fonte del modello» nel design, non solo sulla frase della checklist.
- La domanda: non dire «creato nell'altra sessione». Quella sessione l'ha rifatto a cubi; il modello, a quanto mostrano le schermate, è nato sulla pagina del servizio. Meglio: «Elmo, spallacci con i sei fori, griglie degli stinchi e altri dettagli del pesante sono rifatti a cubi sulle misure di un modello 3D fatto con un servizio esterno. Dal 24 dicembre il pesante è nel repository, che è pubblico. Quel modello l'hai generato tu? Con quale piano, gratuito o a pagamento, quando l'hai generato? Se era gratuito la fonte va citata già adesso: aggiungo una riga nei Crediti del README, e lì il nome del servizio va scritto, quindi mi serve il tuo sì».
- Se il piano era gratuito, la riga deve avere il nome del servizio, la licenza con il suo indirizzo e «modificato, rifatto a cubi». Serve anche un'eccezione in `LICENSE`.
Che cosa può rompere: nel README nulla, perché `names.py` guarda solo `tools/` e le tre cartelle delle risorse. Il nome del servizio però è nel suo elenco (provato: uscita 1), quindi una riga nei metadati del jar, alla pubblicazione, vorrebbe un'eccezione lì, oppure sta solo nella pagina del mod.

**Come chiarirlo**:

## mancante-2 (minor, in_this_piece, documento): Il design promette che l'impronta delle ossa ferma un cubo ruotato al contrario, ma dal Task 7 check_art.sh la stampa soltanto: E11 e M4p3-24 si contraddicono

`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:1085`

- **Che cosa succede.** Fra mesi qualcuno cambia una piastra inclinata in tools/art/heavy_design/limbs.py, sbaglia il segno e rigenera i tre file. check_art.sh, le prove JUnit e la CI restano verdi. Il design gli dice che le rotazioni sbagliate "le tengono l'impronta delle ossa in check_art.sh" e, a :1204, che contro un cubo ruotato al contrario la guardia è "l'impronta delle ossa". Si fida, e la piastra storta la vede il giocatore.
- **Prove.** Le frasi: design :1085 e :1204. Erano vere al Task 4 (c1d6005), quando check_art.sh aveva heavy_prints e falliva se un'impronta cambiava. cb09c2c (Task 7) ha tolto quel confronto, come voleva M4p3-24 ("finché i tre file entrano nel gioco"); lo stesso §14.6, a :1089, dice che si confrontano solo "finché i tre file non sono nel gioco". E11 conta ancora su quell'impronta, e il suo costo ("accetta l'impronta nuova senza guardare") suppone un passaggio in cui qualcuno la accetta: non c'è.
Prova mia, su una copia nella mia cartella: girata al contrario la sola "knee spur" (limbs.py:188) e rigenerati i file, nella geometria cambia solo la rotazione di quel cubo e delle sue copie (8 cubi, da 26,57 a -26,57 gradi) e l'impronta passa da 084f9a230016c2fd a 74e6c3c3d2d1a958. L'intero check_art.sh esce con 0 e scrive "OK art"; i 13 metodi di HeavyGeometryTest, lanciati senza Gradle su quei file, passano tutti. Un lettore di prima aveva trovato lo stesso su 16 delle 23 rotazioni dichiarate. HeavyGeometryTest.java:223-228 guarda due vertici soli.
Stessa promessa troppo larga nella checklist m4p3-grafica-pesante.md:39 ("il segno della loro rotazione") e nella bozza del messaggio, voce 19 ("ma non le impronte").
- **Smentite provate.** Non confrontare più le impronte è una scelta dichiarata, e chi cambia solo il generatore senza rigenerare i file viene fermato dal confronto dei file. tools/art/README.md:125-134 dice i limiti giusti. Oggi la grafica è quella approvata: 084f9a230016c2fd, CI verde. È falsa solo la guardia promessa, e il costo scritto in E11; per questo è minore.
- **Rimedio.** Design :1085 e :1204: "le altre non le ferma nessun controllo: check_art.sh ne stampa l'impronta, il valore approvato è in §14.3 e lo confronta chi rigenera". Checklist :39: "il segno della rotazione di due di loro". Messaggio, voce 19, ed E11: "un cubo storto entra appena qualcuno rigenera i file, con la CI verde". In alternativa, a scelta di chi coordina e senza corse nel client: rimettere in check_art.sh il confronto della sola riga ossa. La prova è quella qui sopra: con "knee spur" girata deve dire FAIL.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. L'ho rifatto da me su una copia. In `tools/art/heavy_design/limbs.py:188` ho scambiato le due z di «knee spur» e ho rigenerato i file. `heavy.py` esce con 0. Cambiano solo 8 cubi (`pieceRightLeg_s0..3_p2` e `pieceLeftLeg_s0..3_p2`, posizione 5, da 26,5651 a -26,5651). L'impronta passa da 084f9a230016c2fd a 74e6c3c3d2d1a958. `check_art.sh` intero esce con 0 e dice «OK art». I 13 metodi di `HeavyGeometryTest`, fatti girare senza Gradle, passano tutti, come sui file giusti.
Poi ho girato una alla volta tutte le 23 rotazioni dichiarate, ognuna con la sua copia specchiata. Sei le ferma la regola del telaio collegato, una (lo spallaccio) solo il vertice scritto a mano. Le altre 16, cioè 30 cubi su 44, passano i controlli della forma e i 13 test.
Il valore approvato non sta in nessuno script né test, solo nel design §14.3, nel piano e in uno studio. `check_art.sh:78` lascia scorrere le tre righe e confronta soltanto i file (:82-95). Il confronto delle impronte c'era in `c1d6005` (:101-113) e l'ha tolto `cb09c2c`, come voleva M4p3-24.
Quindi design :1085 e :1204 dichiarano una guardia che non c'è, e :1089, nello stesso paragrafo, dice il contrario. E11 e il punto 19 della bozza ripetono l'errore al proprietario («ma non le impronte»). Nemmeno il client la ferma: il riferimento di `m4p3_shots.sh` legge gli stessi file (:1204).
Resta `minor`: i file di oggi sono giusti, un cambio del solo generatore lo ferma il confronto dei file, e serve che qualcuno rigeneri e committi. La regola a mano c'è (§14.3 :1058, `tools/art/README.md:90-93`), e `tools/art/README.md:134-136` dice già i limiti giusti.

**Sul rimedio**: Le correzioni di testo sono giuste, piccole e senza corse, ma la frase proposta per :1085 va ritoccata. «Le altre non le ferma nessun controllo» sarebbe falsa per lo spallaccio, che il vertice di §14.7 ferma. Meglio: «... delle altre, lo spallaccio lo tiene uno dei due vertici di §14.7, il resto nessun controllo: `check_art.sh` stampa l'impronta delle ossa e non la confronta; il valore approvato è in §14.3 e lo confronta chi rigenera». Per :1204, la checklist :39, il punto 19 e E11 va bene come proposto. Nel clone del Task 13 le due righe del design sono già a :1086 e :1205.
L'alternativa è quella che chiude davvero il buco, e l'ho provata. Al posto di `check_art.sh:78` si cattura l'uscita, la si mostra e si cerca la riga `ossa 084f9a230016c2fd`: sei righe in più. Con i file giusti esce 0 e «OK art», con «knee spur» storto esce 1. Non costa corse nel client e rende vere :1085, :1204, E11 e il punto 19 senza riscriverli. Però rovescia M4p3-24, quindi serve un ruling. Vanno anche ritoccati la testata dello script, `tools/art/README.md:90` e design :1089. Chi cambierà la forma di proposito dovrà aggiornare quella riga, che è ciò che §14.3 chiede già.
Basta una delle due strade. Per l'unione è sufficiente il testo.

**Come chiarirlo**:

## mancante-3 (minor, in_this_piece, documento): Il documento della grafica dà le gambe di oggi come "unica eccezione" alle forme riconoscibili, ma adesso descrive anche il pesante, che è un'altra eccezione

`docs/arte/README.md:7`

- **Che cosa succede.** Chi prepara la pubblicazione (M5) apre il documento della grafica per sapere quali forme possono dare problemi alle piattaforme. Legge che l'unica è la parte bassa delle gambe, scende alla sezione "Telaio pesante" e non trova nessun avviso. Gli sfugge proprio quella per cui il proprietario era stato avvisato che la mod può essere tolta.
- **Prove.** docs/arte/README.md:7: "nessun elmo, piastra, simbolo o scritta riconoscibile di design esistenti. Unica eccezione, per decisione esplicita del proprietario: la parte bassa delle gambe". La sezione "Telaio pesante", aggiunta da 97fe644, non parla della sagoma (in tutto il file "eccezione" compare solo a :7). Il design del pesante, :39, dice il contrario: "L'unica eccezione è la sagoma del pesante, accettata dal proprietario il 27/11 sapendo il rischio: un'armatura riconoscibile può far togliere la mod dalle piattaforme". Lo stesso in docs/memoria/regole.md:89-90.
- **Smentite provate.** La riga 7 è di novembre e parlava del solo telaio di oggi, e la regola giusta sta nel design e nella memoria. Ma da questa parte il documento vale per tutti e due i telai, e i due testi si contraddicono. La lente dei documenti intorno legge lo stesso file: se l'ha già trovato, è un doppione.
- **Rimedio.** Una frase nella sezione "Telaio pesante", oppure in coda alla riga 7: "Dalla 4p-3 c'è una seconda eccezione, la sagoma del telaio pesante, accettata dal proprietario il 27 novembre sapendo il rischio (design del pesante, §2)". Nessun nome da aggiungere, nessuna corsa.
- **Cambia un pixel**: False. **Fiducia**: medium

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. `docs/arte/README.md` si presenta come il file che «tiene la direzione artistica» di tutta la grafica (:3). In «Direzione» (:7) dice «nessun elmo, piastra, simbolo o scritta riconoscibile di design esistenti. Unica eccezione ...: la parte bassa delle gambe», cioè quelle del telaio di oggi. Finché il file parlava solo di quel telaio la frase reggeva. `97fe644`, di questa parte, ci ha aggiunto la sezione del pesante (:163-195), che dell'altra eccezione non parla: in tutto il file la parola «eccezione» c'è solo a :7.
La decisione scritta dice il contrario. `docs/memoria/regole.md:88-90`: «Eccezione del proprietario (27/11): l'exoframe pesante ... resta com'è, con la sagoma del suo modello. Scelta fatta sapendo il rischio». Lo stesso dicono il design del pesante §1.4 (:39) e il rischio 11 (:522).
Ho cercato una difesa: la sezione rimanda alle anteprime dell'11/12, ma il loro README (:5) dice solo «con la sagoma del suo modello (decisione del 27/11)», non che è un'eccezione né il rischio. Nessun elenco di correzioni la tocca, e nei due cloni consegnati stanotte la riga è uguale.
È `minor` perché regole e design, che servono a chi decide della pubblicazione, sono giusti: resta ingannato solo chi legge questo file. Va corretta in questa parte perché la contraddizione nasce qui, ma non blocca nulla.

**Sul rimedio**: Giusto e minimo, con due ritocchi.
(1) Va cambiata la riga 7 stessa. Una frase messa solo nella sezione del pesante lascerebbe falsa «Unica eccezione». Per esempio: «Due eccezioni, per decisione esplicita del proprietario: la parte bassa delle gambe del telaio di oggi, ... ; e la sagoma del telaio pesante, accettata il 27 novembre 2026 sapendo il rischio (design del pesante, §1.4)».
(2) Il rimando proposto, «§2», è sbagliato: nel design del pesante §2 è «La corporatura nel codice». La decisione sta in §1.4, e in §1.1 con le sue parole.
Non rompe nulla: `TierPaletteTest` legge questo file ma cerca i due colori per testo, non per numero di riga. Nessun nome, nessun pixel, nessuna corsa. E non rende pubblico nulla di nuovo, perché design e regole lo dicono già nello stesso repository.

**Come chiarirlo**:

## Minori rimandati


## Visti e lasciati

- M4p3-10 contro M4p3-17 (tre sequenze finali, poi quattro): vale il secondo, e design §14.10 lo spiega.
- M4p3-9 e 21, M4p3-12 e 19, M4p3-8 e 29, E19 ed E23, E22 cambiato alle 02:52: ognuno sostituito da uno più recente che lo dice.
- Nove sequenze vecchie non rifatte: deciso con M4p3-17, perché il telaio di oggi è confrontato al pixel; il costo è detto nel messaggio.
- Impronte non più confrontate da check_art.sh: scelta dichiarata (M4p3-24); segnalo solo le frasi che promettono ancora il confronto.
- ricognizioni/2026-12-24-m4p3/codice.md:294 e :358, "30 % più chiaro": lo studio fotografa quel giorno, e design §14.1 lo corregge.
- Nomi di opere in docs/arte/README.md:7 e nome del proprietario nel design generale (:138, :183): di novembre; i documenti vecchi non si ripuliscono, e del suo nome lui sa (regole.md:60).
- docs/memoria/mappa.md non elenca ancora checklist, sequenza, generatore, studi e anteprime della 4p-3: si aggiorna alla chiusura, come fece 4618951 per la 4p-2. Da non dimenticare.
- Bozza del messaggio, "arrotondamenti della scheda video": nel cloud il disegno è software, meglio "del disegno". È fuori dal repository e chi coordina la rilegge comunque.
- Sul PC Windows il confronto della geometria in check_art.sh può fallire per i fine riga: lì nessuno lo lancia, e la CI è Linux.
- Domanda "l'altra mod della tecnica degli smussi è del proprietario?" (generatore.md:412), mai fatta: non serve più, quel progetto è fra i suoi repository.

## Controllati e giusti

- Messaggi degli 81 commit 465d185..54165cd: nessuna email, percorso privato, id di file o nome di terzi; di estraneo solo le due righe di attribuzione dell'ambiente.
- Le 12 immagini della parte hanno solo blocchi IHDR, IDAT e IEND e nessun byte in coda; nelle altre PNG del repository al più PLTE in più: nessun testo, nessun metadato.
- Le dieci anteprime di docs/superpowers/specs/anteprime/2026-12-24-m4p3, aperte: solo la tuta della mod e didascalie in italiano, niente di terzi.
- Scatti di riferimento vecchi, aperti: i 24 di m4p1, i 18 di m4p2 e quelli delle parti prima (di m3a, m3c2-m3d e m4 le serie 1.21.1): solo il gioco e il giocatore di prova.
- Piano e sei studi del 24/12: percorsi e servizio esterno sempre con un segnaposto (<scratchpad>, <servizio>); nelle righe aggiunte nessun nome dell'elenco di tools/art/names.py fuori dalle citazioni storiche.
- graphify-out: otto file, senza cache né manifesto (.gitignore); nessun percorso privato né indirizzo in graph.json, graph.html e GRAPH_REPORT.md.
- Commenti di tools/art/heavy_design/*.py, riletti a occhio come chiede names.py:21: nessuno dice a che cosa somiglia una parte.
- docs/test-in-gioco/m4p3-venti-telai: le cartelle function e functions sono identiche, venti telai ciascuna, pack.mcmeta giusto per le due versioni.
- Tutti i ruling (M4p3-1…30, E1…E23) sono nella bozza del messaggio con il loro costo; l'unico costo sbagliato è quello di E11.
- Pacchetto di risorse e F3+T (non controllati dalla lente gioco): SuitModel.java:36-50 e SuitRendererImpl.java:92 danno solo i percorsi, la mod non tiene copie; il limite dei pacchetti è scritto in docs/compat.md:216.
- Cubi ruotati su 1.20.1 e oggetti nel pugno da accovacciati (lente gioco): visti giusti negli scatti finali, fila-fronte e fila-retro di 1.20.1-forge, china-pugno, china-oggi e china-fronte di 1.20.1-fabric.
- Elmo rotto con la cella carica e chi dorme con il pesante (lente vista): coperti dai passi 9 (:147) e 15 (:182) di m4p3-grafica-pesante.md.
- "Failed to save player data for" è nel bytecode di PlayerDataStorage sulle quattro varianti; nei 15 registri del server delle corse finali già finite non compare mai, quindi il controllo nuovo dell'ondata non ne avrebbe fermata nessuna.
- CI verde su 54165cd (corsa 51710985816) e su 9305e1f (51712692514).

## Non controllati

- PRIMA DI MAIN, il proprietario: con quale piano era stato fatto il modello di partenza. Lo sanno solo lui e l'altra sessione. L'unione non deve aspettare la risposta, perché il modello è già pubblico sul ramo; la domanda sì, va fatta adesso.
- PRIMA DI MAIN, Task 12: gli scatti di riferimento nuovi. Quando ci sono, elencare i blocchi PNG e aprirli uno per uno. Gli scatti grezzi delle corse hanno in più cHRM e bKGD, senza testo.
- PRIMA DI MAIN, Task 12: m4p1, m4p2 e m4d su 1.20.1-forge, le quattro sequenze su 1.21.1-neoforge e i server dedicati. Su quelle due varianti vanno aperti anche gli scatti china-*.
- PRIMA DI MAIN, chi coordina: ripassare sugli scatti finali i controlli corretti dall'ondata, soprattutto quello delle luci spente al buio (ruling E21). Lo chiude la modalità solo controlli degli script definitivi.
- Può aspettare il PC: jar di produzione (passo 1), secchio su 1.20.1-fabric (passo 24 della checklist m4p1), venti pesanti (18), altre mod (19), spettatore (20).
- Può aspettare: una corsa vera di client_shot.sh corretto su una variante 1.20.1. La chiude m4p3_shots.sh su 1.20.1-forge, poco più di due minuti.
- Nessuno lo guarda, ed è accettabile: la portata in creativa nel client vero (la regola la prova SuitReachTest), la latenza vera nel cambio di tuta, i cartelli molto in alto su Forge 1.20.1 (letti nel bytecode).
- Le impronte della grafica su ARM, macOS o Windows: le chiude una corsa di heavy.py su quella macchina. tools/art/README.md:70-87 avverte già che possono cambiare.
