# Lente `intorno`

Esito: **with fixes**. I documenti attorno alla checklist dicono ciò che fanno il codice, i file e le sedici corse finali, e nessuna checklist vecchia resta falsa senza una nota che lo dica. Restano tre ritocchi di una riga, tutti minori, che non fermano nessun passo; quello alla riga 3 del README va detto al proprietario.

## intorno-1 (minor, in_this_piece, documento): Il README pubblico dice che l'estetica è originale, senza eccezioni; le note d'arte, appena corrette, ne scrivono due

`README.md:3`

- **Che cosa succede.** Chi apre il repository pubblico legge alla riga 3 «Nomi, estetica e lore sono originali». In docs/arte/README.md:7 legge invece che, per scelta del proprietario, il telaio pesante tiene la sagoma riconoscibile del suo modello e che le gambe basse del telaio di oggi riproducono un riferimento. Finché il pesante era un segnaposto la frase reggeva per lui; ora la sua grafica vera è nel gioco. È la frase che si copia nella pagina di pubblicazione, proprio dove il design scrive il rischio di farsi togliere la mod dalle piattaforme.
- **Prove.** README.md:3 (riga non toccata dal pezzo) contro docs/arte/README.md:7, che dal commit 3ad9f50 dice «Due eccezioni, per decisione esplicita del proprietario», e contro docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:39 (§1.4): «L'unica eccezione è la sagoma del pesante [...]: un'armatura riconoscibile può far togliere la mod dalle piattaforme». La geometria vera è in src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json. Lo stesso tipo di frase è stato corretto nelle note d'arte e non qui.
- **Smentite provate.** È un riassunto, ed è vero per i nomi e per la lore; per le gambe basse di oggi era già impreciso prima di questo pezzo. Ho cercato la frase nei giudizi delle letture precedenti: nessuno l'ha guardata. Resta un'affermazione senza riserve che un altro documento dello stesso repository smentisce. L'effetto è piccolo.
- **Rimedio.** Per esempio: «Nomi e lore sono originali; l'estetica anche, salvo le due eccezioni scritte in `docs/arte/README.md`, "Direzione"», oppure togliere la parola "estetica". È la frase con cui il proprietario presenta la mod: va detto a lui. Non serve una prova.
- **Cambia un pixel**: False. **Fiducia**: medium

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Vero. README.md:3 dice senza riserve «Nomi, estetica e lore sono originali», e il repository stesso lo smentisce in tre posti. docs/arte/README.md:7: la parte bassa delle gambe di oggi «riproduce quella del suo riferimento» e il pesante «tiene la sagoma del suo modello». Il design del pesante §1.4 (:39). docs/memoria/regole.md:88-90, che parla di «un'armatura di terzi riconoscibile». Ho cercato una decisione che voglia la frase così, o che rimandi la presentazione della mod alla pubblicazione: non c'è. Nessun giudizio delle letture precedenti la nomina, e nel checkout di lavoro (598c85a) la riga è ancora uguale.
Due correzioni al rilievo.
(1) Non nasce in questo pezzo, si allarga. Su main (465d185) la riga 3 era già smentita dalla riga 7 delle note d'arte («Unica eccezione [...] la parte bassa delle gambe»), e la frase ripete quella del documento di gioco del 4 novembre, scritta prima delle due eccezioni. Su main però il pesante è ancora un segnaposto di 287 scatole: la sagoma vera ci arriva con questa unione.
(2) Che sia la frase da copiare nella pagina di pubblicazione è una supposizione: nessun documento lo dice.
Resta minore: non ferma nessuno, il proprietario il rischio lo conosce, e resta ingannato solo chi arriva sul repository pubblico. Da sola non ferma l'unione; va nell'ondata aperta perché costa una parola e nessuna corsa.

**Sul rimedio**: Giusto e piccolo. Delle due strade è meglio la seconda, la più corta: «Nomi e lore sono originali.» È vera, non va aggiornata se arriva una terza eccezione, e non mette in cima al repository pubblico un rimando al punto debole che il proprietario ha accettato. Anche la prima è vera, ma quel rimando lo mette.
C'è un motivo per non aspettare: se la risposta sulla fonte del modello chiede il credito, la riga nei Crediti dello stesso README (design §3.11, :232) smentirebbe la riga 3 nella stessa pagina.
Non rompe nulla: nessun test e nessuno script legge il README.md della radice. L'ho provato su una copia: 79 righe prima e dopo.
Da non toccare: «Original power armor» in fabric.mod.json:6, mods.toml:10 e neoforge.mods.toml:10, che parla della mod e non della sua estetica e sta in src/, chiuso; e le due frasi uguali nel design generale (:8) e nel documento di gioco (:7), che sono storici e non si ripuliscono (regole.md:123).
Al proprietario basta una riga nel messaggio di chiusura.

**Come chiarirlo**:

## intorno-2 (minor, in_this_piece, documento): «Stile Minecraft: scatole allineate agli assi» non vale più per il pesante, che ha 116 cubi ruotati

`docs/arte/README.md:9`

- **Che cosa succede.** Chi fra qualche mese disegna un altro livello di pezzi, o ritocca il pesante, prende le regole da "Direzione". Lì legge che le scatole sono allineate agli assi, senza eccezioni. Allora raddrizza le piastre inclinate, oppure crede che l'elmo e gli spallacci approvati siano fuori regola. La riga 7, due righe sopra, ha avuto l'eccezione del pesante; la 9 no.
- **Prove.** docs/arte/README.md:9 contro docs/arte/README.md:178 («116 sono ruotati, ognuno su un asse solo»). Contati nei file: exoframe_heavy.geo.json 1527 cubi, 116 con `rotation`; exoframe.geo.json 1238 cubi, 0 ruotati. Il design del pesante, §3.9 (:219), dice che i cubi ruotati restano per scelta.
- **Smentite provate.** La regola è ancora vera per il telaio di oggi, e la sezione del pesante, più sotto nello stesso file, dice il contrario: chi legge tutto non sbaglia. Ma "Direzione" è scritta come regola generale, ed è la parte che si legge per prima.
- **Rimedio.** Aggiungere in coda alla riga: «(nel telaio pesante gli smussi dell'elmo, gli spallacci e alcune piastre, travi e pistoni sono ruotati, ognuno su un asse solo)». Non serve una prova: il conto dei cubi ruotati lo tengono già i controlli del generatore.
- **Cambia un pixel**: False. **Fiducia**: medium

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Vero. docs/arte/README.md:9 dà come regola generale «scatole allineate agli assi». Contato da me nei file: exoframe_heavy.geo.json ha 1527 cubi, 116 con `rotation` (60 attorno a x, 56 attorno a z, nessun osso ruotato); exoframe.geo.json ne ha 1238, nessuno ruotato. Si vede anche a occhio: in quattro-viste.png gli spallacci inclinati sono il tratto più evidente del pesante, con i cunei dei piedi e i pistoni. La riga è smentita dalla 178 dello stesso file e dal design §3.9 (:219, «I cubi ruotati restano»).
La difesa che «Direzione» parli solo del telaio di oggi non regge: da 3ad9f50 la riga 7 nomina tutti e due i telai. Nasce davvero in questo pezzo: su main il segnaposto aveva 287 scatole e nessuna ruotata, quindi la riga era vera.
Due correzioni al rilievo.
(1) Chi raddrizzasse una piastra del pesante verrebbe fermato: cambia l'impronta delle ossa, che check_art.sh confronta (:80-92), e cade HeavyGeometryTest (:107, :190-195).
(2) A contare i cubi ruotati, osso per osso, è quella prova Java, non i controlli del generatore.
Resta chi legge la regola e crede fuori posto ciò che è approvato, o la segue per pezzi nuovi del pesante. È poca cosa, quindi minore.

**Sul rimedio**: Giusto: l'elenco delle parti torna con i file (smussi dell'elmo, spallacci, piastre delle gambe, travi e pistoni del telaio). Ed è giusto aggiungere l'eccezione invece di togliere la regola: per il telaio di oggi vale ancora, perché ExoframeGeometryTest:152 rifiuta una scatola ruotata nelle ossa del telaio e exo.py non scrive rotazioni.
Cambierei il posto e la lunghezza. In coda alla riga l'aggiunta finirebbe dopo «texture a pixel senza sfumature morbide» e sembrerebbe parlare delle texture; inoltre ripete la riga 178. Meglio, subito dopo «assi»: «scatole allineate agli assi (nel telaio pesante alcune sono inclinate: più sotto, "Ossa e cubi"), texture a pixel senza sfumature morbide».
Provato su una copia: 204 righe prima e dopo, quindi i rimandi per numero di riga restano giusti. Nessun pixel e nessuna corsa nel client. La CI rifà i JUnit, perché questo file è fra gli ingressi del task `test` (build.gradle.kts:191).

**Come chiarirlo**:

## intorno-3 (minor, in_this_piece, documento): La sezione del pesante rimanda «qui sotto» a "Colori predefiniti del Rottame", che sta 79 righe più su

`docs/arte/README.md:180`

- **Che cosa succede.** Chi legge i colori del telaio pesante cerca il paragrafo sotto, come dice la frase. Sotto c'è solo "Dove sta cosa", e la tabella dei colori non la trova.
- **Prove.** docs/arte/README.md:180 «sono quelli del Rottame, qui sotto in "Colori predefiniti del Rottame"»; l'unico titolo con quel nome è alla riga 101. Dopo la sezione del pesante (:163) c'è solo "Dove sta cosa" (:197).
- **Smentite provate.** Ho cercato una seconda sezione con lo stesso nome più in basso: non c'è. Ho guardato anche gli altri rimandi "qui sotto" e "più sopra" dei documenti di questa lente: sono tutti giusti, questo è il solo sbagliato.
- **Rimedio.** "qui sotto" diventa "più sopra". `TierPaletteTest` legge la riga dei colori, che non cambia.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Vero. docs/arte/README.md:180 dice «qui sotto in "Colori predefiniti del Rottame"», ma quel titolo c'è una volta sola nel file, alla riga 101, 79 righe più su. Dopo la sezione del pesante (:163-195) resta solo «Dove sta cosa» (:197), che i colori non li ha. Ho controllato uno per uno gli altri rimandi del file («più sotto», «sotto», «prossima sezione», «paragrafo seguente», «qui sotto», «descritta sopra», alle righe 7, 11, 21, 23, 57, 77, 79, 81 e 99): sono tutti giusti, questo è il solo sbagliato. Nasce in questo pezzo (97fe644).
L'effetto è piccolo: il titolo citato è quello esatto, quindi chi lo cerca nella pagina lo trova subito.

**Sul rimedio**: Giusto, completo e di due parole: «più sopra» al posto di «qui sotto». Non rompe TierPaletteTest, che cerca nel testo «Primario `0x…`» e «secondario `0x…`» e non i numeri di riga: su una copia corretta le trova ancora alla riga 103, una volta sola ciascuna, uguali ai due valori di TierPalette.java. Nessun titolo cambia, nessun pixel, nessuna corsa nel client; la CI rifà solo i JUnit.

**Come chiarirlo**:

## Minori rimandati


## Visti e lasciati

- tools/README.md:18 e tools/art/README.md:26 dicono che check_art.sh "stampa" le tre impronte, e da e7de786 le pretende anche: frase vera ma incompleta; lo dicono tools/art/README.md:90-95 e il messaggio dello script.
- tools/art/README.md:80-82 (chi aggiorna numpy guarda com'è venuto) e :93-95 (le impronte cambiano solo dopo il sì): non si contraddicono.
- Design del pesante §1.4 "l'unica eccezione" e docs/arte/README.md:7 "due eccezioni": il design parla solo del pesante.
- Note 4p-2 in m3b (:48), m3c (:91) e m4b1 (:17): per il pesante rimandano solo alle checklist m4p1 e m4p2, non alla m4p3. Incomplete, ma nessun passo dipende da quel rimando.
- m3b, domanda 4(d), la distanza della telecamera "di un giocatore normale": resta vera per il telaio di oggi, che questo pezzo non cambia.
- m4p2, passo 12: l'elmo che spunta appena dietro le spalle è la grafica approvata.
- L'icona dell'oggetto del pesante è ancora un segnaposto: lo vogliono il design e il piano.
- docs/compat.md:470 "le quattordici mire di allora": è storia di una prova, e dice "di allora".
- docs/test-in-gioco/m4a1-banco.md cita tools/client/m4a1_shots.sh, che non c'è più: è un documento tenuto come storia, e la cosa è di prima di questo pezzo.
- docs/arte/README.md:7 nomina due opere come ispirazione: sono parole del proprietario di prima del pezzo, e il controllo dei nomi copre solo tools/ e le risorse.
- tools/client: `cella-buio` ha 423 colori su 1.21.1-neoforge e 420 su 1.20.1-forge. I documenti danno il valore di una variante, con un margine enorme sulla soglia di 64.
- La fonte del modello, gratuita o a pagamento: domanda aperta al proprietario, non un rilievo.

## Controllati e giusti

- README.md:11, :17, :31, :35, :43: stato della 4p-3, rimandi a §14 e §15, i cinque gruppi di check_art.sh, le 318 righe `add(tests,`, i tempi, numpy per le sole m4p1_shots.sh e m4p3_shots.sh.
- docs/compat.md:217: 2672 e 2824 facce, 64 e 16 accese, ricontate dai file.
- docs/compat.md:285, :306-326: i sette tipi di mixin, le configurazioni, i bersagli e le esclusioni di build.gradle.kts tornano con il codice e con i jar del gioco.
- docs/compat.md:347, :375, :470-482: i raggi degli oggetti su 1.20.1, la telecamera e i limiti dichiarati, controllati con javap.
- docs/arte/README.md:7 (correzione 3ad9f50): coincide con il design del pesante §1.4 e con il design della milestone 3, §4.7.
- docs/arte/README.md:171-178: 28 × 19 × 9,75, telaio nudo 26,75, 86 ossa, 1527 cubi, 576 senza gli altri stati, 116 ruotati, tutti ricalcolati.
- docs/arte/README.md:182-193: luminosità e stati di usura, 84 + 5 + 26 texel accesi, rosso massimo 186, occhi visibili da terra solo a testa china.
- tools/README.md:16, :18, :48: gen_placeholders.py scrive diciannove file, eseguito in una copia.
- tools/check_art.sh e tools/art/README.md:90-95, :138 (correzione e7de786): eseguito su una copia, passa con le tre impronte approvate scritte nello script.
- tools/client/README.md:279, :294, :295: `braci` rimisurate sugli scatti finali delle quattro varianti: 0 al buio, 588 nella cella di giorno, 93 e 236 con gli scatti di giorno al posto di quelli al buio.
- tools/client/README.md:245-296, :354: 588 luci nella cella, 0 pixel sbagliati sul telaio di oggi e sul pesante, rifatti con suit_reference.py sulle quattro varianti.
- tools/client/README.md:313: diciannove controlli in m4p1_shots.sh, quattordici nella funzione e cinque sui log.
- tools/client/README.md:385: i tempi di m4p1, m4p2, m4p3 e m4d, totali e per esecuzione, comprendono quelli delle sedici corse finali.
- tools/client/README.md, tabella delle variabili: solo m3a, m3b, m3c, m3c_rules e m3c2 tolgono EXO_SHOT_STEPS_ONLY; con le altre otto il controllo dei passi parte e non avvia nulla.
- Gli autocontrolli di client_shot.sh, arm_measure.sh, measure_lib.sh e suit_reference.py passano su una copia.
- docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:33-46: la nota della 4p-3 è giusta e completa contro i passi 3, 5, 9, 11, 14, 15 e 17-25.
- docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:11-20: la nota è giusta punto per punto (luci, anteprima, passi 7, 8, 10, 12, 22).
- docs/test-in-gioco/m4d-grafica.md: la nota della 4p-3 è giusta, il telaio di oggi non cambia.
- Checklist da m1 a m4c: nessun passo reso falso dal pezzo; secchi, barche, portata e telecamera non compaiono in passi che la 4p-3 cambia.
- docs/test-in-gioco/m4p3-grafica-pesante.md, domanda 4 (correzione 3ad9f50): coerente con il design §3.11 e con la sezione "Crediti" del README.md (:77).
- Scatti di riferimento: 256 citazioni, nessun file manca; quelli di m4p1, m4p2 e m4p3 sono uguali pixel per pixel agli scatti finali, salvo i due del telaio di oggi in m4p2 (24 dicembre, la tuta indossata oscilla). Quelli nominati per il pesante, aperti, mostrano ciò che il testo dice.

## Non controllati

- tools/client/README.md:385, le tre corse "662, 257 e 250 s" di m3a, m3b e m3c con un altro lavoro accanto: non ne ho trovato i log. Li confermerebbe il loro registro o una corsa nuova.
- docs/compat.md:482, cartelli e menu molto in alto che si chiudono con il pesante su Forge 1.20.1: ricavato dal bytecode, come dice il documento. Lo confermerebbe un clic su un cartello molto in alto nel client 1.20.1-forge.
- tools/client/README.md:113-244, le sequenze più vecchie: letto solo dove il pezzo le cambia o le nomina, non riga per riga. Lo chiuderebbe una lettura intera accanto agli script m3 e m4a-m4c.
- Le checklist da m1 a m4c: ho letto intere le note e cercato nei passi gli argomenti che il pezzo cambia, senza rifare ogni passo. Lo chiude il giro sul PC.
- I server dedicati: esito in mano a chi coordina, come dice l'incarico.
