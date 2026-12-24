# Bozza del messaggio di chiusura della 4p-2 (si riempiono le parentesi quadre; si rilegge prima di mandarlo; gli elenchi lunghi vanno in fondo)

La parte "Fabbricarlo, e la stazione" è finita ed è su `main` ([sha]).

**Che cosa sa fare adesso il pesante**
- Si fabbrica con la ricetta che hai confermato. La stazione ha la sua, con l'incudine.
- Si piazza dove ci sono cinque blocchi liberi in altezza, anche sulla stazione, che lo mostra intero e ci monta, ripara e smonta i pezzi.
- Protegge, consuma e rallenta il triplo della tuta di oggi. I tre numeri stanno nella config.
- Dentro il pesante la visuale non si stringe più, come hai chiesto.
- Le luci si spengono senza cella o a energia zero, anche sulla tuta di oggi.
- Corretti i difetti trovati rileggendo e giocando: il telaio che si perdeva uscendo in un pozzo a cella vuota; chi arrivava da un'altra dimensione dentro il pavimento; il telaio lontano che appariva senza pezzi; lo smontaggio da dentro; un telaio posato nella testa di un pesante; il consumo che si fermava con numeri altissimi.

**Come è stato provato**: 502 test e 316 prove in mondo per ognuna delle quattro versioni, 48 sequenze nel gioco vero, 17 avvii di server dedicato, CI verde su [sha].

**Da provare sul PC**: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`, con i jar della CI di `main`.

**Da correggere rispetto a quanto ti avevo detto**
- Il limite "arrivi da un portale e finisci sopra un muretto": con i portali del Nether non succede. Succede solo arrivando in un'altra dimensione con un teletrasporto (il comando `/tp`, su 1.21.1 anche una perla dell'End o un ritorno dall'End dopo il primo), con accanto qualcosa di alto due o tre blocchi. Non toglie vita e si scende.
- I tre difetti piccoli degli script di prova li correggo nella parte dopo, non in questa: non toccano il gioco.

**Domande che aspettano te**
1. Protezione: triplo o doppio?
2. Su Fabric 1.20.1 secchi, barche, ninfee e bottiglie devono arrivare lontano come gli altri clic del pesante?

**Il passo dopo**: la grafica vera del pesante, con gli occhi rossi e il rotto A che hai scelto, e la telecamera a 6 blocchi. È già cominciata: [a che punto è].

---

**Scelte fatte da me nel gioco, che puoi cambiare** (accanto, che cosa costa se ho sbagliato)
1. Protezione per 3, con il tetto del gioco a 30: se si rompe il busto la protezione non cala. Un numero di config.
2. I tre moltiplicatori in una sezione nuova della config. Una sezione in più.
3. Il triplo del rallentamento solo sulla lentezza di base, mai sopra il 75 %. Un numero.
4. L'elmo si smonta cliccando al centro, per ultimo, perché da terra non si arriva alla testa. Una riga.
5. Luci spente per tutti e due i telai, di giorno e di notte, ridisegnate scure. Un colore.
6. La stazione si fabbrica solo con un'incudine intera. Chi ne ha una rovinata ne fa un'altra.
7. Il suggerimento dell'oggetto: due righe in inglese, senza numeri. Due righe.
8. Fuori dalla tuta la lentezza che resta per un attimo non stringe più la visuale, anche con la tuta di oggi. Una riga.
9. La visuale si corregge con un aggancio solo, uguale sulle quattro versioni: se un'altra mod riscrive tutto quel metodo, il client si ferma all'avvio. Si cambia strada su due versioni.
10. A cella vuota si rientra se si hanno gli occhi nel telaio. Chi esce in una nicchia fatta apposta, larga uno e alta due, resta chiuso.
11. Chi arriva da un'altra dimensione dentro il pavimento viene rialzato di 1, 2 o 3 blocchi. Il limite è quello scritto sopra.
12. Quattro difetti minori di questi ultimi ritocchi non li ho corretti: stanno nei limiti, con il rimedio già scritto per chi riapre quei file. Qualche punto di limite.

**Scelte fatte nel lavoro**
13. Nessuna prova preliminare in più per l'anteprima della stazione. Si rimisura con la grafica vera, cosa già prevista.
14. Dentro questa parte anche la ricerca dei telai dall'alto e i rimandi della parte prima. Un compito in più.
15. Il mondo delle prove di Forge 1.20.1 è piatto e vuoto come sulle altre tre versioni. Le prove cambiano terreno.
16. Le soglie di quattro misure scelte sui valori veri (il bordo dei tappeti, le luci spente sotto l'orizzonte, la differenza senza gli angoli dello schermo, il riflesso della visiera). Un falso allarme nelle corse.
17. L'anteprima deve provare di aver girato davvero, con una soglia. Una riga nello script.
18. Il codice è stato riveduto tutto prima delle corse, e poi riletto a fondo tre volte dopo ogni correzione. Un'ora di macchina ogni volta.
19. I tre difetti gravi trovati così li ho corretti subito, ricominciando le corse da capo; il clic destro tenuto e la salita su Fabric 1.20.1 stanno nei limiti. Un'ora di macchina.
20. Dopo l'ultima correzione il codice lo riapriva solo un difetto importante. Un difetto piccolo arriva alla parte dopo, scritto.
21. Le corse le ho lanciate una versione alla volta mentre si scrivevano i documenti. Si rifanno.
22. I server dedicati provati prima delle corse, e i loro riavvii rifatti perché un controllo non poteva fallire. Cinque minuti.
23. Gli scatti di riferimento e i tempi sono quelli di oggi, con altro lavoro sulla macchina: i tempi scritti sono un quinto più lunghi del vero. Un numero.
24. L'ultima revisione in due metà con più lettori, più tre lettori alla fine; una parte dei documenti letta solo da loro. Qualche punto di limite.
25. Il commento di `PortalArrival` dà ancora una ragione sbagliata per una delle tre altezze: lasciato, è scritto nel design. Chi lo legge crede a un motivo falso.
26. Il README dice che due righe ERROR di Fabric all'avvio sono innocue. Una frase in più.
27. Per un ventesimo di secondo, entrando, il client può mostrare il giocatore senza tuta: è scritto nella checklist e nel design, con il rimedio. Un attimo brutto fino ad allora.

**Piccole cose rimandate** (numeri del registro)
- Codice, senza effetto nel gioco: 1 (il codec sceglie la corporatura con un ternario, conta con una terza), 2 (una prova non afferma la sua premessa), 3 (un file di prove lungo 1463 righe), 4 (i confini del clic scritti in tre commenti).
- Script di prova: 13 e 14 (due passi di `m4p2_shots.sh` che si fidano dell'inventario vuoto e del libro delle ricette), 15 e 17 (due controlli che dicono meno di quanto sembri, scritto nelle testate), 18, 19 e 20 (tre rifiniture di `client_shot.sh`), più i tre difetti di comportamento e le variabili non azzerate, che vanno al primo compito della parte dopo.
- Nel gioco, scritte nei limiti con il rimedio pronto: 24 (l'arrivo accanto a un ostacolo), 25 (portali di altre mod che scattano al tocco), 26 (smontare da dentro con l'inventario pieno: il pezzo resta in mano).
- Per la pubblicazione: 32 (dire nel README che cosa fare dei client quando si aggiorna un server).
- Nei testi: 33 (una riga del design dà per le luci un numero solo dove ora c'è un intervallo), 34 e 35 (nel README degli strumenti un valore di una versione che manca, e tre corse lente di Forge 1.20.1 non contate nei tempi senza dirlo).
- Chiusi strada facendo: 5-12, 16, 21-23, 27-31.
