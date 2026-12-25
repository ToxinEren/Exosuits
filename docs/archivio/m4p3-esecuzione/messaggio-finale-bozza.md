# Bozza del messaggio di chiusura della 4p-3 (si riempiono le parentesi quadre; si rilegge prima di mandarlo; gli elenchi lunghi vanno in fondo)

La parte "L'arte del pesante" è finita ed è su `main` ([sha]). Il pesante nel gioco ha la grafica che hai approvato, con gli occhi rossi e il rotto A.

**Che cosa cambia nel gioco**
- Il pesante ha la sua forma e i suoi colori veri, nei quattro stati di usura, al posto del segnaposto grigio. Si vedono anche addosso, in prima persona, sulla stazione e nell'anteprima.
- Al buio brillano gli occhi e la cella sulla schiena; senza cella, o a energia zero, è tutto spento.
- Da fuori la telecamera sta a 6 blocchi invece di 4, solo con il pesante.
- Accovacciandosi il pilota scende insieme alla tuta: prima la testa gli usciva dal collo.
- Dentro il pesante secchi, barche, ninfee, bottiglie e il pennello arrivano lontano come gli altri clic, anche su 1.20.1, come hai chiesto.

**Quattro scatti del gioco vero** (NeoForge 1.21.1): `fila-fronte`, `fila-retro`, `occhi-buio`, `torso`.

**Da sapere, perché le immagini non lo mostrano**
- Da terra gli occhi si vedono solo se chi porta la tuta guarda in giù, per esempio verso di te, e da 5 blocchi in poi: stanno in fondo alla fessura, a 4 blocchi e mezzo. Dall'altezza di un altro pesante si vedono bene.
- Accanto al telaio di oggi, con i colori del Rottame e i pezzi non rotti, il pesante è un po' più scuro (circa un quindicesimo). Con un colore solo su tutte le piastre la differenza sparisce. Da rotto è invece un po' più chiaro, per il rotto A che hai scelto.
- A 6 blocchi riempie lo schermo in altezza come il telaio di oggi a 4, ma copre circa metà dello spazio.
- Con tutti i pezzi montati le spie rosse piccole sono coperte dalle piastre: restano occhi e cella.

**Come è stato provato**: 516 test e 318 prove in mondo per ognuna delle quattro versioni, sedici sequenze nel gioco vero, tutte passate al primo colpo, 13 avvii di server dedicato, CI verde su [sha]. Quattro pesanti in fila sono confrontati al pixel con i file: su circa 100 mila pixel ne cambiano al più 24, tutti arrotondamenti del disegno. Il pesante piazzato da solo: 0 su 20 mila.

**Da provare sul PC**: `docs/test-in-gioco/m4p3-grafica-pesante.md`, con i jar della CI di `main`. Dentro c'è anche un pacchetto pronto con venti pesanti in un campo, per vedere se il gioco rallenta.

**Il passo dopo**: [4b-2 "Verniciare"].

[Se non ha ancora risposto: la domanda sulla fonte del modello, fatta il 25/12 (piano gratuito o a pagamento del servizio esterno). Se ha risposto: niente.]

---

**Scelte fatte da me nel gioco, che puoi cambiare** (accanto, che cosa costa se ho sbagliato)
1. (M4p3-5) Il rosso degli occhi è quello delle immagini che hai visto, più acceso di quello che consigliava lo studio. Un numero.
2. (M4p3-6, M4p3-1) La telecamera del pesante a 6 blocchi. Un numero.
3. (M4p3-7) Gli occhi del pesante rotto sono un rosso spento, come la spia morta del telaio di oggi. Due puntini di colore.
4. (M4p3-29) Il rotto più chiaro cambia un solo numero, quello della luce delle piastre: crepe e bruciature restano. È il rotto A.
5. (M4p3-14) Accovacciato, il pilota si muove rigido con il busto della tuta. Tre righe, o nascondere la testa.
6. (M4p3-28) Accovacciati, le cosce della tuta entrano appena nelle braccia del pilota: si vede solo di fronte e senza il pezzo del torso. Due numeri.
7. (M4p3-22, corretto due volte) Senza il torso, guardando molto in su, la testa del pilota esce dalla schiena: accovacciati da 35 gradi, in piedi quasi solo in verticale. Poche righe per limitare lo sguardo.
8. (M4p3-16) Resta una fessura sottilissima davanti al pavimento dell'abitacolo. Tre cubetti.
9. (M4p3-13) Niente risparmio nel disegno delle luci e niente passaggio morbido quando la telecamera si allontana: aspettano una misura o una tua parola dal PC. Un pezzo piccolo.
10. (E12) Un puntino chiaro sullo spigolo dell'avambraccio in prima persona resta. Un puntino.
11. (E15) Con i secchi è entrato anche il pennello, che aveva lo stesso difetto e non era nella tua domanda. La portata è 5,75 blocchi, quella della mira. In creativa non cambia nulla. Una classe da togliere, o al bordo l'acqua versata dove non si vede il contorno, come già fa il gioco.

**Scelte fatte nel lavoro**
12. (M4p3-3, 18, 23) La grafica è entrata solo dopo i tuoi sì: gli occhi rossi, poi i pezzi rovinati, che nessuna immagine mostrava. Una tua parola in più.
13. (M4p3-2, 9, 21, 30, E1, E2, E3, E8, E10, E14, E16, E17) L'ordine dei lavori, i rami, gli implementatori insieme in cloni separati e il posto del gioco a turno. Qualche conflitto di testo o una corsa da rifare.
14. (M4p3-4) Le correzioni agli script di prova rimandate dalla parte prima sono entrate qui. Poche righe.
15. (M4p3-8) La grafica è passata per sei passi, ognuno con la sua impronta. Un ritocco della forma aspetta la fine.
16. (M4p3-10, 17) Le corse finali sono quattro sequenze sulle quattro versioni, non tutte e tredici, perché il telaio di oggi è controllato al pixel. Tre ore di macchina per rifarle tutte.
17. (M4p3-11) Il gioco si confronta con un disegno calcolato dai file, non con soglie a occhio. Si torna a misurare i riquadri.
18. (M4p3-12, poi M4p3-19) Il programma delle anteprime non ha ancora la luce del gioco: resta scritto per la prossima volta. Un'ora.
19. (M4p3-15, M4p3-24, E11, E24) I controlli della forma guardano ciò che si vede, non ogni faccia nascosta; una rotazione sola sbagliata li può passare, e la fermano le impronte della grafica approvata, che il controllo ora confronta sempre. Chi cambia la grafica di proposito aggiorna anche tre righe, se no la CI è rossa.
20. (M4p3-20) La riga di log della telecamera la scrive l'aggancio stesso. Una riga.
21. (M4p3-25, 27, E9, E18) Scatti in più del pilota accovacciato, da due lati e con gli oggetti in mano. Secondi per corsa.
22. (M4p3-26) Il pacchetto dei venti pesanti sta nel repository. Una cartella da spostare.
23. (E4, E5) Finché c'era il segnaposto la soglia non è stata allargata; i file della grafica li guarda un controllo a parte. Una frase.
24. (E6) Un file del generatore resta di 459 righe. Un file da dividere.
25. (E7, E13) Alcune piccole correzioni fatte subito o nell'ultima ondata invece di rimandarle. Un commit.
26. (E19, E20, E21, E22, E23) L'ultima rilettura, le ultime correzioni e le prove finali si fanno a pezzi, senza aspettare l'uno l'altro; si rifà solo ciò che una correzione tocca. Una rilettura o una corsa in più.
27. (E25) La domanda sulla fonte del modello è partita subito, e l'unione a `main` non l'ha aspettata, perché il modello era già pubblico sul ramo. Una riga nei crediti che arriva dopo.
28. (E26) Le correzioni dell'ultima lettura dei documenti le ho scritte io invece di un implementatore, e le hanno rilette altri. Un giro in più.
29. (E27) Le corse finali, gli scatti di riferimento e i numeri li ho fatti io, senza un revisore a parte; i numeri nei documenti li hanno riletti altri tre. Un numero da correggere.
30. (E28) La ricognizione della parte dopo è partita mentre finiva l'ultima rilettura. Qualche riga da aggiornare.
31. (E29) Dal README pubblico ho tolto la parola "estetica" da "Nomi, estetica e lore sono originali": la sagoma del pesante e le gambe basse del telaio di oggi seguono un modello, per scelta tua, e lo dicono già le note d'arte. Una parola da rimettere.
32. (E30) Anche le ultime undici correzioni ai documenti le ho scritte io; le ha rilette un altro, e i passi corretti della checklist li ho rifatti in ordine nel gioco vero. Un giro in più.
[33. ruling nuovi da E31 in poi]

**Piccole cose rimandate** (numeri del registro) [da rileggere dopo l'ondata finale]
- Controllo dei nomi: 1 (un file di testo in UTF-16 non viene letto), 2 (un nome tolto dall'elenco non lo vede nessuna prova), 3 (un messaggio che incolpa i nomi anche quando cade la prova dello script).
- Strumenti di misura: 7 (`suit_reference.py`: con una texture fuori misura si ferma con un errore poco chiaro, ma non dice mai OK), 27 (un controllo che si appoggia a un altro per una cosa sola).
- Prove Java: 25 (la specchiatura delle texture la guarda solo il confronto con il generatore).
- Generatore: 35 (una faccia tenuta per la sola copia specchiata prende l'ombra dell'altro lato: oggi nessun cubo è così), 39 (una parola di troppo in un dettaglio si perde in silenzio), 40 (una sovrapposizione più sottile di un ottavo di pixel non viene segnalata).
- Chiusi strada facendo: 4 (superato), 5, 6, 8-24, 26, 28, 30-34, 36-38; 29 non era un difetto.
- Limiti del gioco scritti nei documenti: su Forge 1.20.1, nel pesante, i cartelli e i menu dei blocchi molto in alto (dal nono blocco in su) si chiudono da soli; basta salire di uno-tre blocchi. C'era già dalla prima parte del pesante.
