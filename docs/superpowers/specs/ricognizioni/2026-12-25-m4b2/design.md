# 4b-2 "Verniciare": il design contro il codice di oggi

Codice letto: il clone congelato a `a8d3322`. `M4:n` è la riga n di `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, `P:n` la riga n di `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`. `J:` è `src/main/java/com/toxineren/exoframes/`, `T:` è `src/test/java/com/toxineren/exoframes/`. `server.md`, `schermata.md`, `dati.md`, `colori.md` e `prove.md` sono i cinque rapporti di questa cartella. Segni sui fatti: [letto], [bytecode] (i quattro jar del gioco), [misurato], [calcolato], [dedotto]. Le decisioni erano proposte: chi coordina le ha accettate tutte il 25/12, e valgono come sono scritte in M4 §21. I numeri di riga di M4 e P sono quelli di quel commit, prima delle correzioni di §6.

**Chi decide.** "Noi" vuol dire chi coordina o chi costruisce, senza chiedere. "Proprietario" vuol dire solo lui: disegni nuovi, prezzi, ciò che il giocatore vede. "Noi, da mostrargli" e "noi, da dirgli": si va avanti con il valore scritto qui, ma lui lo deve vedere o sapere.

## 0. In breve

- Nessuna regola sulla vernice va rifatta da capo. Quelle che non reggono così come sono scritte sono 48 (§1): sbagliate, in contrasto con un'altra riga, o mute su un caso che il giocatore incontra.
- **Dieci decisioni cambiano il lavoro:**
  1. il secondario delle gambe segue la corporatura: spento sul telaio di oggi, acceso sul pesante (V19);
  2. il prezzo per regione è lo stesso sui due telai, quindi un pesante intero a due colori costa 12 tinte e non 10 (V20);
  3. una tinta ha il velo quando non basta per tutto il clic, non quando il giocatore non ne ha nessuna (V5);
  4. "You need" dice quante ne vuole il clic, non quante ne mancano (V22);
  5. la riga dei costi ha il nome da solo sulla prima riga e il conto sulla seconda; niente suggerimenti sulla tavolozza (V11, V12);
  6. la cella, uno slot vuoto e "All" senza pezzi spengono tutto, anche in creativa (V6);
  7. da un telaio nudo non si salva (V29);
  8. in sola lettura non c'è nulla da applicare: tutti e due i pulsanti spenti (V32);
  9. i preset si scrivono con lo scrittore sicuro del registro; un file rovinato si mette da parte e si riparte (V34, V35);
  10. una regola sola, `PaintPlan`, per vernice, preset, riga dei costi e colore in prova (V33).
- **Servono due sì del proprietario** (V8, V9: due disegni già approvati, usati in un posto nuovo) e un'immagine sola con quattro cose diverse da ciò che ha visto il 27/11 (§4.2). Il prezzo per regione non cambia.
- I cinque rapporti si contraddicono in sedici punti: la scelta per ognuno è in §3.
- Le righe del design da riscrivere, con il testo pronto, sono in §6.

## 1. Le regole che non reggono

| # | M4 | Che cosa non va | Chi decide |
|---|---|---|---|
| V1 | :140 | "All" ripara in parte ma dipinge tutto o niente, e non è scritto | noi |
| V2 | :145, :533 | quale dei due "All" cambia nome, e in che cosa | noi, da mostrargli |
| V3 | :146 | la regione all'apertura, dopo, e quando il pezzo non ce l'ha | noi |
| V4 | :146, :366 | il testo di "Secondary" spento è falso sul pesante | noi |
| V5 | :147 | una tinta accesa il cui clic non fa nulla | noi |
| V6 | :147, :867 | "in creativa mai spento" contro la cella e lo slot vuoto | noi |
| V7 | :148 | il predefinito mostra due colori e ne rimette uno | noi |
| V8 | :148 | il predefinito spento non ha un disegno | **proprietario** |
| V9 | :152 | la striscia: slot che il preset non tocca, e su quale telaio | noi; il tratteggio, **proprietario** |
| V10 | :152, :251 | "salva" a 4 pixel da "applica" sostituisce senza dirlo | noi |
| V11 | :153, :369 | la riga dei costi non basta ai nomi, ai preset, al costo zero | noi, da mostrargli |
| V12 | :147, :863 | suggerimenti sulla tavolozza: muto, e l'anteprima approvata ne mostra uno | noi, da mostrargli |
| V13 | :138, :873 | una tinta sul cursore | noi |
| V14 | :162 | il colore in prova senza corporatura né luci | noi |
| V15 | :170, :823 | che cosa porta la vista, e quanto pesa | noi |
| V16 | :203 | salvare un preset "scrive", ma non il telaio | noi |
| V17 | :203, :245 | "nulla da cambiare" va deciso prima di scrivere | noi |
| V18 | :203, :422 | due clic nello stesso tick: il secondo si perde muto | noi |
| V19 | :243, :508, :523 | le gambe: la regola e la risposta non dicono la stessa cosa per il pesante | noi, da dirgli |
| V20 | :245 | il prezzo sul pesante non è scritto da nessuna parte | **proprietario**; intanto lo stesso |
| V21 | :228 | "il primo intero del costruttore" non è il colore | noi |
| V22 | :245, :373 | il numero di "You need" | noi |
| V23 | :243-245 | pezzi rotti, decalcomanie, tinte spese, tasto destro | noi |
| V24 | :245 | chi può ridipingere un telaio altrui | noi |
| V25 | :243 | il secondario che non si vede, sulle gambe che cambiano telaio | noi |
| V26 | :241 | grigio, nero, rosso e arancione: che cosa nascondono | noi, da dirgli |
| V27 | :245 | "i colori restano sull'oggetto", ma l'oggetto non lo mostra | noi; un'idea per il **proprietario** |
| V28 | :249 | di chi sono i preset, e in quale mondo | noi |
| V29 | :251 | salvare da un telaio nudo o a metà | noi |
| V30 | :252 | "salvo le gambe", e i preset fra i due telai | noi |
| V31 | :252 | un colore che nessuna tinta fa: in quali regioni, e a costo 0 | noi |
| V32 | :253, :419 | in sola lettura "applica" funziona: non c'è un caso in cui sia vero | noi |
| V33 | :253, :437 | due regole dove ne basta una | noi |
| V34 | :335, :543 | come si scrivono i preset, e perché | noi |
| V35 | :336, :509 | un file illeggibile lascia "salva" spento per sempre | noi |
| V36 | :335 | uscire subito dopo "salva" | noi |
| V37 | :352, :354, :454 | le chiavi di config che mancano sono due, non quattro | noi |
| V38 | :349-350 | il costo a 0 | noi |
| V39 | :358, :366-374 | testi in due lingue, "colour" | noi |
| V40 | :369 | "Free in creative" è falso fuori dalla creativa | noi |
| V41 | :379 | la riga `.what` della stazione | noi |
| V42 | :976 | il numero davanti al nome di un oggetto | noi |
| V43 | :406-424 | i casi che la tabella non ha | noi |
| V44 | :428 | i JUnit guardano una geometria sola | noi |
| V45 | :429 | i conti delle prove | noi |
| V46 | :430 | "un colore che nient'altro ha sullo schermo" | noi |
| V47 | :796 | l'elenco di ciò che resta alla 4b-2 | noi |
| V48 | :867, :972-973 | la creativa e "All: 999+" dopo le scelte di qui | noi |

### 1.1 La schermata (§5.3)

**V1. "All" ripara in parte e dipinge tutto o niente** (M4:140) — noi
- C'è: "riparazione e verniciatura valgono per tutti". Ma "Repair" con tutti i pezzi ripara quelli che può (M4:216; scelta 30, M4:510), mentre la vernice, se mancano tinte, non cambia nulla (M4:245), e un preset è "tutto o niente" (M4:252) [letto].
- Manca: che lo stesso pulsante segue due regole. Con cinque ferri e sei pezzi rovinati se ne riparano cinque; con cinque tinte e sei pezzi non se ne dipinge nessuno.
- Decisione: restano tutte e due, scritte. La schermata lo dice prima del clic, con il velo e "Cost: 6, you have 5" in rosso (V5, V11).
- Perché: ogni unità di ferro serve da sola; una tuta dipinta a metà non è quella che l'anteprima ha mostrato.
- Se è sbagliata: chi ha cinque tinte sceglie i pezzi uno per volta. Cambiarla dopo tocca la regola pura e due JUnit, nessun dato.

**V2. L'etichetta di uno dei due "All"** (M4:140, :145, :533) — noi, da mostrargli
- C'è: la risposta del proprietario è "modifica": "un'etichetta diversa per uno dei due, con la 4b-2". Non dice quale né con che parola.
- Decisione: cambia "All: N", che diventa "Max: %s". Con 3, 24 e 999+ è largo 29, 35 e 47 pixel, nei 57 del pulsante [misurato, schermata.md §4.5].
- Perché: "All" sceglie davvero tutti i pezzi. A dire il falso è "All: N", che con un pezzo scelto ripara quello solo, fino al massimo.
- Se è sbagliata: è una riga del file di lingua, ma dietro ci sono i 24 scatti di riferimento con la schermata e 27 righe di checklist (prove.md §7, n. 13). Va fissata prima di rifare gli scatti.

**V3. La regione: all'apertura, dopo, e quando il pezzo non ce l'ha** (M4:146, :199) — noi
- C'è: "quella attiva premuta"; "sceglie la regione (solo nel client)".
- Manca: quale è attiva all'apertura; se resta cambiando pezzo o finestra; che cosa succede con Secondary attiva quando si sceglie una gamba del telaio di oggi; che cosa vuol dire "spento per le gambe" con "All".
- Decisione: si apre su Primary e resta la stessa finché la schermata è aperta, anche quando il gioco richiama `init()`; non si salva, come l'angolo (M4:163). Se la scelta non ha il secondario, la schermata mostra e usa Primary, e Secondary torna da sé con il primo pezzo che ce l'ha. Con "All" è accesa se almeno un pezzo montato ce l'ha: gli altri si saltano (M4:243).
- Perché: il numero del pulsante porta la regione (M4:192-195). Senza la regola la schermata manderebbe 64-79 su una gamba che il server rifiuta in silenzio.
- Se è sbagliata: chi dipinge i secondari pezzo per pezzo, arrivato alla gamba, può pagare una tinta sul primario; lo vede prima nell'anteprima. L'alternativa è tenere la tavolozza spenta finché non sceglie Primary: un clic in più a ogni gamba. È codice del solo client.

**V4. Il testo di "Secondary" spento** (M4:146, :366) — noi
- C'è: "Legs have no secondary colour yet".
- È sbagliato: la stessa gamba, montata sul pesante, il secondario ce l'ha (V19); e "yet" promette un lavoro che nessuno ha chiesto.
- Decisione: "Legs have no secondary color on this exoframe", 245 pixel in un suggerimento, dove non c'è un limite [misurato].
- Perché: "These legs have no secondary color" (schermata.md, 187 pixel) dice della gamba ciò che è vero solo del telaio: il pezzo è lo stesso oggetto sui due (P:211).
- Se è sbagliata: una riga del file di lingua.

**V5. Quando una tinta è spenta** (M4:147) — noi
- C'è: "spento se il giocatore non ha quella tinta (in creativa mai)". Dicono altro M4:68 ("spegne quello che non può pagare"), M4:245 (tutto o niente) e M4:863 (un widget spento è quello il cui clic non farebbe nulla) [letto].
- Manca: con "All" e una tinta sola il riquadro sarebbe acceso, e il clic non dipingerebbe nulla.
- Decisione: ha il velo quando il conto è minore del costo del clic (regioni che cambiano per `paintDyesPerRegion`), fuori dalla creativa. Ne segue da sé che un colore già presente e un costo a 0 lasciano il riquadro acceso; un colore già presente non manda nulla, e la riga dice "Nothing to change". Il velo non toglie il colore in prova (M4:162).
- Perché: il velo vuol dire "non la puoi pagare". Chi ha la tinta giusta su un pezzo già di quel colore non deve leggere che gli manca. Per "applica", invece, lo spento vuol dire "il clic non fa nulla", e il suggerimento dice perché.
- Da sapere: il nero acceso e il nero con il velo sono quasi uguali (dE 3,3, colori.md §3.6). A dire se la tinta c'è è la riga dei costi, "Cost: 1, you have 0" in rosso.
- Se è sbagliata: una condizione in `J:client/StationLayout.java` e un JUnit.

**V6. Cella, slot vuoto, "All" senza pezzi** (M4:147, :867) — noi
- C'è: in creativa le tinte non sono "mai" spente, e M4:867 le cita come modello. Ma con la cella o uno slot vuoto scelti la riparazione è tutta spenta (M4:864), e M4:972 ha già deciso, per il materiale, che la scelta vince sulla creativa.
- Decisione: la stessa cosa per regioni, tavolozza e predefinito: spenti in ogni modalità, nessun colore in prova, nessun costo, nessun suggerimento. Il server dà `REFUSED` senza risposta, come già fa la riparazione.
- Perché: senza un pezzo scelto il clic non fa nulla, che si paghi o no.
- Se è sbagliata: chi è in creativa e vuole solo guardare le tinte deve prima scegliere un pezzo. Una condizione in `J:client/StationLayout.java`.

**V7. Il predefinito vale per la sola regione attiva** (M4:148) — noi
- C'è: "i due colori del livello"; "torna al colore del livello, gratis". I numeri sono due, 48 per il primario e 80 per il secondario (M4:193, :195; `J:core/station/StationAction.java:58-61`) [letto].
- Manca: il disegno mostra due colori e il clic ne rimette uno. Nessuno dei cinque rapporti lo segnala. Non è scritto neanche che le tinte spese non tornano; e il pulsante, a 2 pixel dalle ultime tinte delle due file, cancella una vernice pagata senza chiedere.
- Decisione: solo la regione attiva, come le tinte accanto; passandoci sopra l'anteprima lo mostra. Tutta la tuta torna con "All" e due clic. Le tinte non tornano (M4:414). Nessuna conferma.
- Perché: i due numeri ci sono già, e il gesto è quello delle tinte.
- Se è sbagliata: un clic in più. Un pulsante che rimette tutte e due le regioni può prendere il numero 49, libero, senza toccare il resto.

**V8. Il predefinito spento non ha un disegno** (M4:148) — proprietario
- C'è: nella texture approvata e in `J:client/StationLayout.java:312-314` solo quello normale e l'anello del mouse [letto]. V6 lo vuole anche spento.
- Decisione consigliata: il velo delle tinte, `TINTA_SPENTA`, due volte, in 194,89 e 194,100, dentro le due finestre (schermata.md §2.3). Il disegno è approvato, il posto è nuovo: serve il suo sì.
- Perché: accanto a sedici tinte con il velo, un predefinito acceso sembra l'unico pulsante che funziona.
- Intanto: si disegna normale, senza anello, e il clic non fa nulla.
- Se è sbagliata: due rettangoli da togliere.

**V9. Che cosa mostra la striscia di un preset** (M4:152, :249) — noi; il tratteggio, proprietario
- C'è: "dodici riquadri 5x8 con primario e secondario dei sei pezzi (o "vuoto")"; e uno slot può non avere la coppia (M4:249).
- Manca: come si vede uno slot senza coppia; se la striscia segue il preset o il telaio che c'è adesso.
- Decisione: mostra ciò che è salvato, sempre dodici riquadri, secondario delle gambe compreso, su tutti e due i telai. "Colore del livello" si riempie con quello del pezzo montato ora in quello slot, o del Rottame se lo slot è vuoto (oggi è uguale per ogni livello, `J:client/TierPalette.java:21-33` [letto]). Che cosa farebbe su questo telaio lo dice l'anteprima, passando su "applica". Uno slot senza coppia ha un ritaglio 5x8 del tratteggio di `PRESET_VUOTO`: disegno approvato, uso nuovo.
- Perché: senza tratteggio il riquadro resta del fondo scuro `18191D`, che accanto al nero `1D1D21` non si distingue (schermata.md §2.3).
- Intanto: il fondo scuro approvato.
- Se è sbagliata: la striscia mostra un colore che questo telaio non prende, e il giocatore se ne accorge dall'anteprima. Cambia solo il disegno della riga.

**V10. "Salva" accanto ad "applica"** (M4:152, :251) — noi
- C'è: salvare "sostituisce il preset che c'era; gratis". I pulsanti della riga vanno da x 261 a 279 e da 283 a 301 (`tools/art/gui_layout.py:79-80`) [letto].
- Manca: nulla avverte.
- Decisione: nessuna conferma; quando il preset è pieno, il suggerimento di "salva" ha una seconda riga, "Replaces its colors".
- Perché: una conferma vorrebbe uno stato in più e un disegno nuovo; si perde una preferenza, non un oggetto.
- Se è sbagliata: un preset da rifare; se intanto il telaio è stato ridipinto, le tinte si ripagano.

**V11. La riga dei costi** (M4:153, :369) — noi, da mostrargli
- C'è: il costo dell'azione sotto il mouse ("Costo: 1 Tinta rossa") e sotto quante ne ha il giocatore, o "Gratis in creativa", o che cosa manca.
- Manca:
  - i nomi delle tinte sono nella lingua del giocatore (M4:946), e la riga ha 126 pixel. Con il gioco in italiano la forma approvata ne taglia 5 su 16; con il "×" di V42 ne taglia 9 [calcolato: "Cost: 1 " lascia 88 pixel al nome, "Cost: 1 × " 78; larghezze dei nomi in schermata.md §4.2];
  - un preset con più tinte; un costo zero fuori dalla creativa; un colore che c'è già; la riga con nulla sotto il mouse;
  - il costo di "Repair" e "All: N": "l'azione sotto il mouse" li comprende, ma oggi sta solo nel loro suggerimento (`J:client/StationRepairPanel.java:175-196`) [letto].
- Decisione: la forma B di schermata.md §4.3, sempre due righe, tagliate con "..." come le risposte.

| Sotto il mouse | Riga 1 | Riga 2 |
|---|---|---|
| tinta che basta | Red Dye | Cost: 1, you have 4 |
| tinta che non basta | Red Dye | Cost: 6, you have 3, in rosso |
| tinta già su tutte le regioni scelte | Red Dye | Nothing to change |
| tinta in creativa; con costo 0 in config | Red Dye | Free in creative; Free |
| predefinito | Tier color | Free; Nothing to change se è già così |
| "applica" | Preset 1 | Dyes: 10; Dyes: 10, you lack 2, in rosso; Free in creative; Free; Nothing to change |
| "applica" su un preset vuoto, in sola lettura, o con un colore che nessuna tinta fa | vuota | vuota: lo dice il suggerimento |
| "Repair", "Max" | Iron Ingot | Cost: 3, you have 12; Cost: 1, you have 0, in rosso; Free in creative |
| "Repair", "Max" con nulla da riparare | vuota | vuota: lo dice il suggerimento |
| "salva", regioni, "All", nulla; o la cella, uno slot vuoto, "All" senza pezzi scelti | vuota | vuota |

- Le tinte di un preset, una per riga ("6 × Black Dye"), le elenca il suggerimento di "applica", in rosso quelle che mancano. I suggerimenti di "Repair" e "Max" restano.
- Perché: il nome da solo sta sempre nei 126 pixel in italiano (al più 116) e in 118 delle 129 lingue misurate; il conto più lungo, "Cost: 384, you have 2304", ne prende 125 [misurato].
- Se è sbagliata: testi e una funzione. Va decisa prima degli scatti di riferimento.

**V12. Nessun suggerimento su tavolozza e predefinito** (M4:147, :863) — noi, da mostrargli
- C'è: §5.3 non ne parla. L'anteprima approvata ne mostra uno di tre righe sulla tinta rossa, che copre metà tavolozza e le gambe della tuta (`docs/superpowers/specs/anteprime/2026-11-27-m4d-grafica/schermata-960x540.png`) [letto]. M4:863 vuole che un pulsante spento dica perché nel suggerimento.
- Decisione: nessuno. Nome, costo e ciò che manca stanno nella riga, che si legge anche con un oggetto sul cursore. È un'eccezione a M4:863, e va scritta.
- Perché: il suggerimento coprirebbe proprio la tuta che cambia colore.
- Se è sbagliata: una riga di suggerimento si aggiunge senza toccare altro.

**V13. Una tinta sul cursore** (M4:138, :151, :873) — noi
- C'è: il cursore "porta i pezzi al pannello del telaio"; il pagamento non prende mai dal cursore.
- Manca: la tinta è il primo oggetto che viene voglia di prendere in mano e posare sulla tuta. Con il codice di oggi il conto non la vede (velo, "you have 0"); posata sul posto di un pezzo non fa nulla, in silenzio (`J:client/StationLayout.java:640`, `case OTHER`); con il cursore pieno i suggerimenti sono spenti (`J:client/StationScreen.java:242-244`) [letto].
- Decisione: resta così. Colore in prova, riga dei costi e clic sulle tinte funzionano anche con il cursore pieno. Un passo della checklist lo guarda.
- Perché: pagare dal cursore vorrebbe un'azione nuova e un'eccezione alla regola che protegge dai doppioni (M4:404).
- Se è sbagliata: il giocatore posa la tinta nell'inventario e il riquadro si accende.

### 1.2 L'anteprima (§5.4)

**V14. Il colore in prova** (M4:162) — noi
- C'è: "la regione scelta dei pezzi scelti si mostra di quel colore; su "applica" di un preset, il preset intero".
- Manca: la corporatura e le luci. Una `SuitView` fatta con i soli pezzi è il telaio di oggi, a luci accese (`J:compat/client/SuitView.java:39-41`) [letto]: su un pesante l'anteprima mostrerebbe un'altra tuta. Lo dice P:994, M4 no. Muto anche su: mentre si gira la tuta; le tinte con il velo; i 2 pixel fra due riquadri.
- Decisione: la vista in prova copia quella vera e ne cambia i soli colori. Si rifà a ogni fotogramma sull'ultima vista ricevuta. Non c'è mentre si gira la tuta: per vederla da dietro prima si gira, poi si passa sulla tinta. C'è anche con il velo, e per un preset che non si può pagare. La zona del mouse di una tinta è 14x12, la stessa del clic: fra due tinte la tuta non lampeggia. La vede solo chi ha il mouse lì.
- Perché: ciò che si vede prima di pagare deve essere ciò che si compra.
- Se è sbagliata: codice del solo client, nulla di pagato. L'errore da temere è dimenticare la corporatura: nessun test di oggi lo vede, quindi serve un JUnit sulla vista in prova del pesante, con le luci accese e spente.

### 1.3 La vista e i pulsanti (§5.5, §5.6, §5.13)

**V15. Che cosa porta la vista** (M4:170, :171, :823) — noi
- C'è: M4:170 elenca i costi, i tre preset e la sola lettura. Il conto delle sedici tinte lo vuole solo M4:173. Il tetto di 650 byte era quello della 4b-1 (M4:823).
- Decisione: un campo solo in coda, sempre scritto, con sedici conti, due costi, tre preset e la bandierina della sola lettura: 636 + 80 + 2 + 147 + 1 = **866 byte** al più [calcolato], sotto il kilobyte di M4:171. Nel test il tetto diventa il numero esatto (`T:station/StationViewCodecTest.java:200-201`). Liste immutabili, mai `int[]`: `J:station/StationMenu.java:425` confronta con `equals`, e con un array partirebbe un pacchetto a ogni tick.
- Perché: i byte di oggi restano un prefisso di quelli nuovi, e un campo che c'è sempre non ha il caso "non ancora arrivato".
- Da correggere con lei: `J:core/station/StationView.java:36-37` dice che la corporatura "serve solo al disegno dell'anteprima"; da qui in poi decide anche le regioni (V19).
- Se è sbagliata: cambia un pacchetto, nessun dato salvato.

**V16. Salvare un preset "scrive", ma non il telaio** (M4:203) — noi
- C'è: le azioni che scrivono sono "tutte tranne la scelta", e per tutte vale "un solo `updatePlaced` con tutto il cambio". `StationAction.writes()` dice "vero se l'azione cambia il telaio" (`J:core/station/StationAction.java:121-127`) [letto].
- Decisione: "salva" prende il turno del tick e passa da record e `canUse` come le altre, ma scrive i preset del giocatore: niente `updatePlaced`, niente riassunto rifatto, niente pagamento, il suono di M4:396. Si correggono i Javadoc di `StationAction:121-124` e `J:station/StationActions.java:57`.
- Perché: turno e permesso valgono anche per lui; il resto di M4:203 parla del telaio, che qui non cambia.
- Se è sbagliata: una chiamata da aggiungere. Fare l'opposto, scrivere il telaio senza cambiarlo, segnerebbe il registro come da salvare a ogni "salva".

**V17. "Nulla da cambiare" si decide prima di scrivere** (M4:203, :245) — noi
- C'è: "ridipingere una regione dello stesso colore non costa e non fa nulla". Ma `updatePlaced` segna il registro come cambiato qualunque cosa faccia la modifica (`J:compat/impl/FrameRegistry.java:265-282`) [letto].
- Decisione: l'ordine è (a) nulla da cambiare, muto; (b) un colore che nessuna tinta fa, con la risposta; (c) tinte che mancano, con la risposta; (d) un solo `updatePlaced`; (e) si paga; (f) riassunto dell'entità e suono.
- Perché: chi ha già tutto di quel colore non deve sentire un suono né leggere che gli mancano tinte.
- Se è sbagliata: l'ordine di tre controlli in una funzione sola, e i JUnit che lo fissano.

**V18. Due scritture nello stesso tick** (M4:203, :422) — noi
- C'è: la seconda si ignora, muta (`THROTTLED`).
- Manca: con la vernice capita più che con la riparazione. Dopo uno scatto della rete "scegli, dipingi, scegli, dipingi" arriva tutto insieme: la prima vernice passa, la seconda si perde, la scelta è andata avanti (server.md §6, n. 1).
- Decisione: si accetta. Va in checklist.
- Perché: non si è pagato nulla, e il rimedio è un altro clic: il giocatore vede ancora il colore vecchio.
- Se è sbagliata: una coda di azioni, o una risposta "troppo in fretta" che comparirebbe a ogni doppio clic.

### 1.4 Verniciare (§5.9)

**V19. Il secondario delle gambe** (M4:243, :508, :523) — noi, da dirgli
- C'è: la regola, "vero se e solo se almeno un osso `_p2` di quel pezzo […] ha almeno un cubo", con "ogni gamba 0"; la scelta 28, "finché le loro ossa `_p2` non hanno cubi"; e la domanda 6, a cui il proprietario ha risposto "fai tu per me è uguale" e chi coordina "restano il solo primario e il secondario spento". P:524 lascia la scelta a questo piano.
- In contrasto: sulla geometria del pesante la regola dice acceso, la scelta sulla domanda 6 dice spento. Cubi `_p2` per stato: telaio di oggi elmo 2, torso 17, braccio 4, gamba 0; pesante 35, 26, 7, 20, uguali nei quattro stati [misurato sui due file `geo`].
- Decisione: `PaintRegions.hasSecondary(build, slot)`, falso solo per le gambe del telaio di oggi. La usano server, schermata, preset e colore in prova. Il primario c'è sempre: almeno 4 cubi per stato in ogni pezzo, sui due telai [misurato].
- Perché: è la regola già scritta, applicata a due geometrie, e la domanda stessa diceva che con la grafica giusta "la regola si accende con lei" (M4:523). La risposta è del 18 dicembre; il sì alla grafica del pesante, che quei cubi li ha, è del 24 (P:239). Spento, 40 cubi del pesante resterebbero per sempre del colore del livello e una tuta dipinta sembrerebbe lasciata a metà: lo mostra `gambe-fronte.png`, in `colori/dati/` di questa ricognizione, con quattro coppie di colori.
- Se è sbagliata: una riga di tabella e quattro test. Nessun dato: il secondario di una gamba si salva già.

**V20. Il prezzo sul pesante** (M4:245, :520-521) — proprietario; intanto lo stesso prezzo per regione
- C'è: una tinta "per ogni regione di un pezzo che cambia davvero", e il suo "va bene". Il design del pesante non dice quanto costa dipingerlo [letto].
- Manca: con V19 il pesante ha due regioni in più. "All" costa 6 tinte sul primario e 6 sul secondario, invece di 6 e 4; la tuta intera a due colori 12 invece di 10; un preset al più 12 invece di 10 [calcolato].
- Decisione consigliata: nessun moltiplicatore. Va detto al proprietario, perché per i consumi del pesante ha voluto "il triplo" (P:245) e per la ricetta "più roba" (P:244).
- Perché: i pezzi sono gli stessi oggetti sui due telai, e la riparazione costa uguale (P:211).
- Se è sbagliata: un fattore o una chiave di config; nessun dato da convertire.

**V21. Da dove vengono i sedici colori, e i nomi** (M4:228) — noi
- C'è: "i valori RGB del primo intero del costruttore di ogni `DyeColor`"; su 1.20.1 "il gioco li tiene anche come tre `float`".
- È sbagliato: il costruttore prende indice, nome, **colore**, colore della mappa, colore dei fuochi, colore dei testi. Il colore è il secondo intero, e su 1.20.1 il gioco tiene solo i tre `float` [bytecode, quattro jar]. La tabella di M4:230-239 è giusta: sedici valori su sedici, uguali sui quattro jar [misurato].
- Manca: come si scrive il nome di una tinta. `DyeItem.byColor` dà l'ultima tinta creata con quel colore, anche di un'altra mod, perché ogni `DyeItem` che nasce si scrive nella mappa [bytecode, quattro jar].
- Decisione: `DyePalette` con i valori scritti, un JUnit che li fissa e un test in mondo che lega indice, nome e oggetto al gioco. Il nome è la chiave `item.minecraft.<nome>_dye`, che il client traduce. Una tinta di un'altra mod fatta con `DyeItem` conta e si paga (M4:228); un colore con indice oltre 15 si ignora.
- Perché: i sedici interi sono la sola fonte uguale sui quattro jar, e la chiave del nome non dipende dalle altre mod.
- Se è sbagliata: con una mod che cambia i colori delle tinte del gioco la tuta prende quelli di prima. Si cambia la tabella; i telai già dipinti tengono i loro.

**V22. Il numero di "You need"** (M4:245, :373) — noi
- C'è: "Ti manca: 2 Tinta nera" in italiano, "You need: %s %s" in inglese. Vale l'inglese (M4:947), che non dice se il numero è il totale o quanto manca.
- Decisione: il totale che il clic vuole. Chi ha 3 tinte nere e ne servono 6 legge "You need: 6 × Black Dye".
- Perché: è il numero di "Cost", ed è il minimo che fa fare qualcosa al clic, come l'"1" della riparazione (M4:863). "You need: 3" a chi ne ha già 3 sembra falso.
- Se è sbagliata: un numero in una risposta rara. Un riquadro con il velo non manda nulla, quindi la si legge solo con una vista in ritardo.

**V23. Quattro casi muti** (M4:243-245) — noi
- **Pezzo rotto**: si dipinge come gli altri. I colori valgono in ogni stato (`J:compat/client/SuitBoneRules.java:147-158` [letto]) e ogni stato ha gli stessi cubi per regione [misurato].
- **Decalcomanie**: si tengono. L'aspetto si rifà con quelle che c'erano; con una lista vuota se ne accorgerebbe solo M5.
- **Tinte spese**: non tornano, né con il predefinito né ridipingendo (M4:414).
- **Tasto destro su una tinta**: non fa nulla, come su ogni widget di oggi (`J:client/StationScreen.java:262-286` [letto]).
- Se sono sbagliate: le prime tre cambiano ciò che si paga o si perde, quindi ognuna vuole il suo test.

**V24. Chi può ridipingere un telaio altrui** (M4:245) — noi
- C'è: §5.9 non lo dice. Vale `canUse`: il proprietario, chiunque se il telaio è sbloccato o senza proprietario o se la regola del server è spenta, un operatore in creativa (`J:frame/FramePermissions.java:28-37`). Di base solo il proprietario (`J:core/config/ExoframesConfig.java:126`) [letto].
- Manca: su un telaio sbloccato chiunque cambia i colori a chi li ha pagati, o li toglie gratis.
- Decisione: resta così, e si scrive.
- Perché: chi può usare un telaio può già smontarne i pezzi e portarli via.
- Se è sbagliata: una lite fra giocatori. Il rimedio c'è: il lucchetto.

**V25. Il secondario che non si vede** (M4:243) — noi
- Manca: una gamba dipinta sul pesante e montata sul telaio di oggi tiene il suo secondario, invisibile (`J:frame/FrameFitting.java:66-98` copia l'aspetto intero [letto]).
- Decisione: sul telaio di oggi vernice, predefinito e preset saltano quella regione, e il colore torna a vedersi sul pesante. "Salva" scrive ciò che il pezzo tiene: la striscia può mostrare una gamba con un secondario che la tuta non mostra.
- Perché: togliere un colore pagato perché qui non si vede sarebbe una perdita che nessuno ha chiesto.
- Se è sbagliata: un colore inatteso rimontando la gamba sul pesante, che si toglie gratis.

**V26. Grigio, nero, rosso e arancione** (M4:241) — noi, da dirgli
- C'è: la tabella dei colori, senza dire come stanno sulla tuta.
- Manca: la tinta grigia `474F52` è quasi il secondario del Rottame `4A4F55`: chi la compra per il secondario paga e non vede quasi nulla. Il nero nasconde le crepe dei pezzi rovinati; rosso e arancione tolgono stacco alle luci di giorno (colori.md §3.4, §3.5).
- Decisione: nessuna regola.
- Perché: sono i colori che il giocatore conosce dal gioco base, e l'anteprima li mostra prima di pagare.
- Se è sbagliata: valori propri per quelle tinte, in `DyePalette`; i telai già dipinti terrebbero quelli vecchi, e quei colori non sarebbero più una tinta (V31).

**V27. L'oggetto non mostra i suoi colori** (M4:245) — noi; un'idea per il proprietario
- C'è: "i colori restano sull'oggetto". È vero (`J:content/PieceItem.java:86-99`), ma il suggerimento ha la sola durata (`:131-140`) e l'icona è una per livello [letto].
- Decisione: è un limite da dichiarare in `docs/compat.md`, "Limiti noti e rinvii". Una riga grigia nel suggerimento con i due colori è un'idea da proporgli, fuori da questo pezzo. Un'icona colorata vorrebbe disegni nuovi.
- Perché: il design non lo chiede, e il colore torna appena il pezzo si rimonta.
- Se è sbagliata: chi smonta un pezzo dipinto crede perso il colore, finché non lo rimonta.

### 1.5 I preset (§5.10)

**V28. Di chi sono, e dove** (M4:249) — noi
- C'è: "Tre per giocatore"; il file sta nei dati dell'overworld (M4:329).
- Manca: sono di quel giocatore **in quel mondo**. Non lo seguono in un altro mondo o server, e non stanno né nel telaio né nella stazione.
- Decisione: resta così, e si scrive nel design, nel `README.md` e nella checklist.
- Perché: il file sta con il mondo, come il registro dei telai; preset uguali ovunque vorrebbero un file del client e un pacchetto nuovo.
- Se è sbagliata: un'attesa delusa, nessun codice.

**V29. Salvare da un telaio nudo o a metà** (M4:251) — noi
- C'è: "per ogni slot con un pezzo montato; uno slot vuoto resta senza coppia; sostituisce il preset che c'era; gratis".
- Manca: alla lettera, un telaio senza pezzi cancella un preset buono, gratis e senza dirlo.
- Decisione: senza pezzi "salva" è spento, con "No pieces to save", e il server dà `REFUSED` muto. A metà si salvano i soli slot montati, al posto di tutto il preset di prima, e la striscia lo mostra subito (V9).
- Perché: un clic gratis e senza conferma non deve poter cancellare.
- Se è sbagliata: un preset non si può svuotare, solo sostituire.

**V30. Le gambe nei preset, e i preset fra i due telai** (M4:252) — noi
- C'è: "il primario, e il secondario salvo le gambe (§5.9)".
- Decisione: "le regioni che quella corporatura ha" (V19). Un preset salvato sul pesante e applicato al telaio di oggi salta il secondario delle gambe, che non si paga. Uno salvato sul telaio di oggi e applicato al pesante riporta il secondario delle gambe al colore del livello, gratis: il formato non distingue "non dipinto" da "qui questa regione non c'era" (M4:329). Lo si vede nell'anteprima prima del clic. Se la gamba teneva un secondario nascosto (V25), è quello che il preset porta.
- Perché: preset e vernice seguono la stessa regola, e non serve un segno nuovo nel formato.
- Se è sbagliata: chi ha un pesante ridipinge due regioni. Una chiave facoltativa nel file può dirlo in seguito.

**V31. Un colore che nessuna tinta fa** (M4:252) — noi
- C'è: "l'applicazione si rifiuta tutta"; "in creativa tutto è gratis e si applica".
- Manca: se conta una regione che ha già quel colore; che cosa succede con `presetDyesPerRegion` a 0; se l'anteprima lo mostra.
- Decisione: contano solo le regioni che cambierebbero. Fuori dalla creativa si rifiuta anche a costo 0, così la regola non dipende dalla config. L'anteprima lo mostra lo stesso. "Applica" è spento, con "The preset has a color no dye makes" nel suggerimento.
- Perché: giocando non ci si arriva. Quei colori vengono dal comando di debug (`J:command/ExoframeCommand.java:223`), da un pezzo dato con un comando, che ha già il colore nei suoi dati e poi si monta (`J:frame/FrameFitting.java:78-88`), o da un file dei preset scritto a mano [letto]. Basta la regola più semplice, che guarda il colore e non chi l'ha messo.
- Attenzione: se dopo l'uscita si cambia la tabella dei colori (V21, V26), ogni preset già salvato con quelli vecchi finisce qui. I sedici valori si fissano adesso.
- Se è sbagliata: su un server a costo 0 qualcuno non applica un preset preso da un telaio di prova.

**V32. La sola lettura** (M4:253, :419) — noi
- C'è: "se il dato dei preset è in sola lettura (§5.14) "applica" funziona e "salva" è spento".
- In contrasto con M4:329 e :336. Con uno `schema` più nuovo si fa "come il registro", che non legge nessuna voce (`J:compat/impl/FrameRegistryFormat.java:106-113` [letto]); da un file illeggibile non si legge nulla. In nessuno dei due casi c'è un preset da applicare.
- Decisione: in sola lettura i tre preset sono vuoti e i due pulsanti spenti, tutti e due con "Presets are read-only on this server". "Preset 1 is empty" lì sarebbe falso.
- Perché non leggere in parte un file più nuovo: chi alza lo `schema` lo fa perché un jar vecchio capirebbe male.
- Se è sbagliata: una lettura tollerante si aggiunge nel solo lettore.

**V33. Una regola sola** (M4:253, :428, :437) — noi
- C'è: `PresetPlan` per i preset; per la vernice, nessuna classe.
- Decisione: `core/station/PaintPlan` per tutte e due. Dice quali regioni cambiano, i colori di arrivo, quante tinte di ognuna, e l'esito: nulla da cambiare, colore che nessuna tinta fa, tinte che mancano, pronto. La usano il server, la riga dei costi, il velo dei riquadri e il colore in prova.
- Perché: con due conti diversi il giocatore leggerebbe un costo e ne pagherebbe un altro. È quello che `RepairRule` fa già per la riparazione.
- Se è sbagliata: una classe da dividere in due.

### 1.6 Dati, config, testi (§5.14-§5.16)

**V34. Come si scrivono i preset** (M4:335, :495, :543) — noi
- C'è: "Scrittura con il salvataggio del gioco (`setDirty`), con copia a ogni cambio", perché su 1.21.1-neoforge "il gioco scrive i `SavedData` in un altro thread".
- È sbagliata la ragione: il `save` della mod gira sul thread del server su tutti e quattro i jar; nell'altro va solo la scrittura di un tag già copiato [bytecode: `SavedData.save`].
- Manca: su tre varianti il gioco tronca il file e lo riscrive sul posto, e dopo un errore lo segna lo stesso come salvato [bytecode: `NbtIo.writeCompressed`, `SavedData.save`]. È la strada che crea il file illeggibile da cui M4:336 si difende.
- Decisione: quando scrivere lo dice il gioco, come scrivere lo fa `J:compat/impl/RegistryFile.java:95-136` (file temporaneo, copia precedente, spostamento in un colpo), che il registro usa già. I dati restano immutabili, ma per la vista: con una mappa viva un "salva" non arriverebbe mai al client (dati.md §3.4).
- Perché: riscrivendo sul posto, un arresto a metà rovina i preset di tutti; e lo scrittore sicuro c'è già, con i suoi test.
- Se è sbagliata: due metodi ridefiniti da togliere. Il formato del file non cambia.

**V35. Un file dei preset illeggibile** (M4:336, :509) — noi
- C'è: sola lettura, un ERROR, "il file non si riscrive" (scelta 29).
- Manca: la copia precedente, che con V34 c'è; e una via d'uscita. In giocatore singolo "salva" resta spento finché non si cancella a mano un file nella cartella del mondo.
- Decisione, in ordine: la copia precedente, se si legge; se no, si riparte vuoti e scrivibili, a patto che il file rovinato sia stato messo da parte (`RegistryFile.recover`, `:174-198`, `keptAs` non nullo [letto]); se non si è riusciti a metterlo da parte, sola lettura. Un ERROR una volta, con il nome della copia.
- Perché: la scelta 29 serve a non cancellare i preset in silenzio, e il file rovinato resta lì accanto. Il registro resta in sola lettura perché tiene oggetti; questi sono colori.
- Se è sbagliata: qualcuno recupera i suoi preset a mano dalla copia.

**V36. Uscire subito dopo "salva"** (M4:335) — noi
- Manca: quando il preset arriva nel file. In giocatore singolo uscire dal mondo salva sempre. Su un server aspetta il salvataggio automatico, ogni 6 000 tick [bytecode, dati.md §2.3]: all'uscita di un giocatore la mod salva i giocatori e il registro, non i preset (`J:compat/impl/FrameStateSavedData.java:445-452` [letto]).
- Decisione: resta così.
- Perché: un crash del server perde al più cinque minuti di preset, mai tinte né oggetti.
- Se è sbagliata: un salvataggio in più all'uscita.

**V37. Due chiavi, non quattro** (M4:352, :354, :454) — noi
- C'è: "la 4b aggiunge le altre quattro chiavi". `repairMaterialScrap` e `repairUnitFraction` ci sono dalla 4b-1 (`J:core/config/ExoframesConfig.java:141-145` [letto]).
- Decisione: ne mancano due, `paintDyesPerRegion` e `presetDyesPerRegion`. Il caso JUnit che manca è il file della 4b-1, con tre chiavi in `station`: nessuna riga nel log, e i tre valori tenuti.
- Perché: chi ha giocato con la 4b-1 ha già un file così, e una riga d'errore su un file giusto gli farebbe cercare un guasto.
- Se è sbagliata: una chiave da aggiungere, che i file già scritti prendono in silenzio.

**V38. Il costo a 0** (M4:349-350) — noi
- C'è: limiti 0-64; che cosa vuol dire 0 non è scritto.
- Decisione: gratis per tutti, che è ciò che si aspetta chi scrive 0. Ogni tinta è accesa e la riga dice "Free" (V40). All'altro capo, con 64, "All" costa 384 tinte e un preset sul pesante al più 768; se ne portano 2 368 [calcolato, 37 posti da 64]. Un decimale in una delle due chiavi rimette tutta la config ai predefiniti, come per ogni intero (`README.md:41`): le due chiavi vanno in quella frase.
- Se è sbagliata: il limite di sotto diventa 1, con un JUnit.

**V39. Lingua e ortografia** (M4:358, :366-374) — noi
- C'è: due file di lingua, testi italiani, "colour". Il file è uno e la mod parla solo inglese (M4:946). Il gioco in italiano, poi, dice "Colorante rosso", non "Tinta rossa" (prove.md §5.2).
- Decisione: `en_us.json` soltanto, e "color": sta accanto ai nomi del gioco base, che scrive "Gray Dye". Le chiavi restano quelle del design (`tier_colour`). L'unica parola britannica di oggi, "Holds armour" (`en_us.json:93`), si allinea nello stesso task. L'elenco delle chiavi nuove è in schermata.md §4.4, con due cambi: il testo di V4 e il numero di V22.
- Se è sbagliata: testi.

**V40. "Free"** (M4:369) — noi
- C'è: "Free in creative" è il solo testo per ciò che non costa.
- È falso in sopravvivenza per il colore del livello, che è sempre gratis, e con una chiave a 0.
- Decisione: una chiave in più, "Free" (23 pixel [misurato]); in creativa resta "Free in creative".
- Perché: in sopravvivenza quel testo fa credere di essere nella modalità sbagliata.
- Se è sbagliata: testi.

**V41. La riga `.what` della stazione** (M4:379) — noi
- C'è: "Repairs, paints and fits the pieces of a placed exoframe". Il piano della 4b-1 l'ha rimandata a quando i tre verbi fossero veri (`docs/superpowers/plans/2026-12-04-m4b1-riparare.md:490`), e `J:content/StationItem.java:21-23` ha le altre due righe [letto]. M4:796 non la nomina.
- Decisione: entra con questo pezzo, prima delle altre due. I tre verbi adesso sono veri.
- Se è sbagliata: una riga di testo.

**V42. Il numero davanti al nome** (M4:976) — noi
- C'è: "la decide la 4b-2".
- Decisione: "2 × Iron Ingot" in tutti i posti: "You need", i suggerimenti di "Repair" e "Max", l'elenco di "applica". Il "×" sta nel file di lingua, perché gli argomenti di una risposta sono solo ASCII (`J:core/station/StationView.java:122-133` [letto]).
- Perché: toglie il problema del plurale, e l'HUD scrive già "×3" per le celle di scorta.
- Se è sbagliata: testi; li citano i passi 7-9 della checklist della 4b-1.

### 1.7 Casi e prove (§5.18, §5.19)

**V43. I casi che la tabella non ha** (M4:406-424) — noi
- Mancano: una tinta sul cursore; un altro che ridipinge fra la vista e il clic; il pesante; un preset fra i due telai; il telaio nudo o a metà; il pezzo rotto; morire o uscire subito dopo un clic; tastiera e narratore. La riga di M4:419 è da rifare (V32, V35).
- Decisione: le risposte sono in §2, le righe pronte in §6. Tastiera e narratore: un limite da dichiarare in `docs/compat.md`, come le schermate del gioco base disegnate a mano (schermata.md §5).
- Perché: un caso senza riga lo decide da solo chi costruisce, e nessun test lo guarda.
- Se è sbagliata: una riga della tabella e il suo test.

**V44. I JUnit** (M4:428) — noi
- C'è: `PaintRegionsTest` con "le ossa `_p2` delle gambe senza cubi", e `PresetPlanTest`.
- Decisione: `PaintRegionsTest` conta i cubi nei due file `geo`, per corporatura, slot, regione e stato. `PaintPlanTest` prende il posto di `PresetPlanTest`, con le gambe sui due telai, i costi 0 e 64, e il colore che nessuna tinta fa solo dove cambierebbe. Un JUnit in più sul colore in prova del pesante (V14).
- Perché: se la grafica si rifà e una zona sparisce, deve accorgersene un test e non chi ha pagato la tinta.
- Se è sbagliata: due classi di test.

**V45. I conti** (M4:429) — noi
- C'è: "256 all'inizio della 4b".
- Oggi sono 516 JUnit e 318 test in mondo per variante (P:1200) [letto]. I test in mondo della vernice partono da lì.
- Decisione: il design prende i conti di oggi.
- Se è sbagliata: due numeri; quelli veri li fissa il piano.

**V46. Il colore delle prove** (M4:430) — noi
- C'è: "verniciatura con un colore che nient'altro ha sullo schermo".
- Non esiste più: con la tavolozza la schermata ha tutti e sedici i colori.
- Decisione: si misura, dentro il ritaglio dell'anteprima e poi nel mondo, il colore che la tinta prende sulla tuta, con lime e blu (colori.md §4.6). Prima ancora, la regola del magenta: la tinta magenta `C74EBD` e la viola `8932B8` ci cadono dentro, e fanno fallire quattro controlli, tre in `tools/client/m4a_shots.sh` (`:371-378`, `:380-390`, `:400-409`) e uno in `m4p2_shots.sh` (`:345-349`) [letto]. La soglia scende da 0,45 a 0,30 nelle sue cinque copie, in un commit **prima** di quello della tavolozza: `tools/client/arm_measure.sh:137`, `tools/art/gui.py:58-61`, `T:client/SpriteSheet.java:156`, `T:client/StationLayoutTest.java:874`, `T:client/HudModelTest.java:243` (con i commenti e i test da toccare insieme: colori.md §4.5). Il rosso `B02E26` entra nelle misure delle luci (`luci`, `braci`): nelle prove non si usa.
- Perché: senza, quei quattro controlli sono rossi su ogni variante dal primo commit con la tavolozza.
- Se è sbagliata: una costante torna com'era nelle sue cinque copie, e i quattro controlli si restringono uno per uno (schermata.md §6).

### 1.8 Le sezioni della 4b-1 (§19, §20)

**V47. "Resta alla 4b-2"** (M4:796) — noi
- Mancano, nell'elenco: l'etichetta di uno dei due "All" (M4:533), la forma del numero (M4:976), la riga `.what` (M4:379), le regioni per corporatura e il colore in prova del pesante (P:524, P:994), i costi di "Repair" e "Max" nella riga (V11), il testo "Free" (V40). "Il magenta e il viola della tavolozza per `arm_measure.sh`" sono quattro controlli in due script, e c'è anche il rosso (V46).
- Decisione: l'elenco si completa.
- Perché: il piano si scrive da lì, e nascerebbe senza sei cose che il design ha già promesso.
- Se è sbagliata: righe di un elenco.

**V48. La creativa e "All: 999+"** (M4:867, :972, :973) — noi
- C'è: M4:867 dice "mai spento", M4:972 lo corregge per il solo materiale, M4:973 parla di "All: 999+".
- Decisione: la correzione di M4:972 vale anche per regioni, tavolozza e predefinito (V6); in M4:973 il nome diventa "Max: 999+" (V2).
- Perché: oggi la stessa frase vale per il materiale e non per la tavolozza che le fa da modello.
- Se è sbagliata: due righe del design.

## 2. I casi che un giocatore incontra

Dove l'ultima colonna dice "codice di oggi", non c'è nulla da costruire.

### 2.1 Il pesante

| Caso | Che cosa succede | Da |
|---|---|---|
| apre la stazione su un pesante | come su quello di oggi; Secondary è accesa per tutti e sei i pezzi; il colore in prova sta sul pesante, a 22 pixel per blocco, con le sue luci | V19, V14 |
| "All" e una tinta | 6 tinte sul primario, 6 sul secondario (telaio di oggi: 6 e 4) | V20 |
| tutta la tuta a due colori; un preset | 12 tinte; al più 12 (telaio di oggi: 10 e 10) | V20 |
| sposta una gamba dipinta sul telaio di oggi | il secondario resta nel pezzo e non si vede; torna sul pesante | V25 |
| applica al pesante un preset salvato sul telaio di oggi | il secondario delle gambe torna al colore del livello, gratis; l'anteprima lo mostra prima | V30 |
| applica al telaio di oggi un preset salvato sul pesante | il secondario delle gambe si salta e non si paga; la striscia lo mostra lo stesso | V30, V9 |

### 2.2 Due giocatori

| Caso | Che cosa succede | Da |
|---|---|---|
| due alla stessa stazione | ognuno ha menu, scelta, regione, conti, preset e risposte suoi; una risposta non arriva all'altro (`J:station/StationMenu.java:124-130`). Possono anche lavorare su due telai diversi: ognuno ha il più vicino che può usare (M4:408) | codice di oggi |
| uno prova un colore | lo vede solo lui; nel mondo e sull'altra schermata non cambia nulla finché non paga | V14 |
| la stessa tinta sulla stessa regione, insieme | paga il primo; per il secondo non cambia nulla: niente tinte, niente suono, niente risposta | V17 |
| due tinte diverse | pagano tutti e due e resta l'ultima; il primo vede il cambio entro un tick, senza un messaggio | M4:409 |
| l'altro ridipinge fra la vista e il clic | il server rifà il conto in quel momento: si può pagare meno o più di ciò che si leggeva, mai più di tutte le regioni scelte; se le tinte non bastano, "You need" e nulla cambia | V22 |
| l'altro smonta il pezzo scelto | la scelta resta sullo slot vuoto e si spegne tutto (M4:201) | V6 |
| il proprietario blocca il telaio | la schermata dell'altro si chiude al tick dopo, con "The exoframe is no longer available at the station" sulla barra delle azioni; un suo clic già partito non fa nulla | codice di oggi (`J:station/StationMenu.java:449-484`) |
| salva i colori del telaio di un altro | sì: i preset sono suoi, i colori si copiano | V28 |

### 2.3 Inventario pieno

| Caso | Che cosa succede | Da |
|---|---|---|
| paga | non riceve nulla, quindi non serve posto (M4:414) | codice di oggi |
| smonta un pezzo dipinto | cade fermo ai piedi con i suoi colori (`J:frame/Handouts.java:34-49`, `:58-69`). In creativa, con l'inventario del tutto pieno, chi poi ci passa sopra lo cancella: è una regola del gioco base, già dichiarata (M4:404) | codice di oggi |
| chiude con le tinte sul cursore | tornano nell'inventario; ciò che non entra lo lascia cadere il gioco, come per ogni contenitore | gioco base |

### 2.4 Creativa

| Caso | Che cosa succede | Da |
|---|---|---|
| dipinge o applica un preset | gratis; tutti i riquadri accesi, anche senza tinte; chi le ha non le perde; riga "Free in creative" | V5, V11 |
| ha scelto la cella, uno slot vuoto, o "All" senza pezzi | tutto spento anche per lui | V6 |
| applica un preset con un colore che nessuna tinta fa | si applica | V31 |
| cambia modalità a schermata aperta | il server rilegge `instabuild` a ogni clic, e la vista cambia entro un tick | come la riparazione |
| è un operatore, e il telaio è bloccato da un altro | può ridipingerlo (`canUse`, M4:416) | V24 |

### 2.5 Morire, uscire, cambiare dimensione

| Caso | Che cosa succede | Da |
|---|---|---|
| clicca e muore, o esce, nello stesso momento | un clic vale intero o per niente: colori e tinte cambiano nella stessa chiamata. Un clic arrivato da morto dà `IGNORED` (`J:station/StationActions.java:99-101`) | codice di oggi |
| ha la schermata aperta | si chiude al tick dopo; regione, angolo e colore in prova ripartono alla prossima apertura | V3, V14 |
| ha delle tinte sul cursore | cadono nel suo punto se è morto o ha lasciato il server, se no tornano nell'inventario (M4:404) | gioco base |
| ha appena pagato, esce, e poi il server cade | tinte e colori restano d'accordo: all'uscita la mod scrive insieme i giocatori e il registro (`J:compat/impl/FrameStateSavedData.java:445-452`) | codice di oggi |
| ha appena salvato un preset | resta nella memoria del server fino al salvataggio dopo | V36 |

### 2.6 Telaio nudo o a metà, tinte in mano

| Caso | Che cosa succede | Da |
|---|---|---|
| apre su un telaio nudo | è scelto l'elmo, vuoto: regioni, tavolozza e predefinito spenti; "applica" spento ("Nothing to change"), "salva" spento ("No pieces to save") | V6, V29 |
| salva da un telaio con tre pezzi | il preset ha tre slot, al posto di tutto quello di prima | V29 |
| applica un preset con uno slot che qui è vuoto | quello slot non cambia e non si paga | M4:252 |
| prende le tinte con il cursore | il riquadro di quel colore prende il velo se non ne restano altre nell'inventario; il colore in prova si vede lo stesso | V13 |
| posa una tinta su un pezzo | nulla | V13 |
| tiene le tinte nella seconda mano | contano, e si prendono per ultime (`J:frame/Payment.java:111-115`) | codice di oggi |

## 3. Dove i cinque rapporti si contraddicono

Letti dopo le correzioni dell'altra verifica.

| # | Che cosa | Un rapporto | L'altro | Scelta, e perché |
|---|---|---|---|---|
| 1 | i quattro controlli del magenta | schermata.md §6: misurare anche la vaschetta, schermata = ritaglio + vaschetta | colori.md §4.5 e prove.md §3.3: soglia da 0,45 a 0,30 | **0,30**: una costante in cinque copie contro quattro controlli in due script, e copre anche magenta e viola nelle strisce dei preset. Provata su 272 controlli [misurato, prove.md] |
| 2 | il numero di "You need" | server.md §5, n. 3: il totale del clic | schermata.md §7, n. 14: quante ne mancano | **il totale** (V22) |
| 3 | la riga dei costi | server.md §3.6: "Cost: 6 × Black Dye" | schermata.md §4.3: nome sopra, conto sotto | **schermata.md**: la prima non regge i nomi in altre lingue (V11) |
| 4 | il costo di un preset | server.md §5, n. 5: "Cost: N dyes" e la prima che manca | schermata.md §4.3: "Dyes: 10, you lack 2" e l'elenco nel suggerimento | **schermata.md**: due numeri dicono quanto manca in tutto; quale manca lo dice l'elenco. La prima che manca resta nella risposta del server (M4:252) |
| 5 | un file dei preset illeggibile | server.md §3.4: sola lettura (M4:336) | dati.md §6, n. 3: copia precedente, poi vuoto e scrivibile | **dati.md**, con la sua condizione (V35) |
| 6 | uno `schema` più nuovo | dati.md §2.6 e §3.5: si legge ciò che si può, "applica" funziona | server.md §3.4: non si legge nulla | **non si legge** (V32): è la regola scritta in M4:329 e quella del registro |
| 7 | "applica" in sola lettura | schermata.md §3.6: "Preset 3 is empty" | server.md §5, n. 11: "Presets are read-only on this server" | **la seconda** (V32): il preset può non essere vuoto, solo non letto |
| 8 | quando una tinta ha il velo | server.md §3.5: "`dyes.get(i)`, oppure `free`" | schermata.md §7, n. 3, e prove.md §2.1 (`dyeIsLitWhenTheCountCoversTheWholeClick`): conto minore del costo del clic | **conto minore del costo** (V5) |
| 9 | i colori nel suggerimento del pezzo sciolto | colori.md §7, n. 7: una riga grigia | server.md §5, n. 15: fuori; prove.md §6: limite noto | **fuori**, limite dichiarato e idea per il proprietario (V27) |
| 10 | i byte della vista | dati.md §3.2: 865, con l'ultimo bit libero | server.md §3.5: 866, un record in coda | **866**: il bit 7 resta libero per la prossima bandierina, e il record sta tutto insieme (V15) |
| 11 | la classe dei preset | dati.md §10: `PresetPlan` | server.md §5, n. 2, e prove.md §2.1: `PaintPlan` | **`PaintPlan`** (V33) |
| 12 | la funzione delle regioni | server.md: `has(corporatura, slot, regione)`; schermata.md: `hasSecondary(slot, build)` | dati.md: `hasSecondary(build, slot)` | **`hasSecondary(build, slot)`**: il primario c'è sempre (V19), quindi la regione non serve |
| 13 | "color" o "colour" | server.md, colori.md: "colour", come il design | schermata.md §7, n. 15: "color" | **"color"** (V39) |
| 14 | "Secondary" spento | schermata.md §7, n. 6: "These legs have no secondary color" | server.md §7: "Legs have no secondary colour on this exoframe" | **la seconda**, con "color" (V4) |
| 15 | gamba del telaio di oggi con Secondary attiva | prove.md §2.1 (`offPaintWidgetsSendNothing`): nessun numero parte | schermata.md §7, n. 7: si mostra e si usa Primary | **schermata.md** (V3): il test deve volere 32-47, mai 64-79 |
| 16 | i 2 pixel fra due tinte | prove.md §2.1 (`dyesAreFoundUnderThePointer`): "nulla negli spazi fra loro" | schermata.md §3.2: ogni tinta ha la sua zona 14x12 | **schermata.md** (V14): se no la tuta lampeggia passando da una tinta all'altra |

## 4. Chi decide

### 4.1 Solo il proprietario

| Che cosa | Perché tocca a lui | Intanto |
|---|---|---|
| il velo sul predefinito spento (V8) | un disegno approvato in un posto nuovo | disegnato normale, e il clic non fa nulla |
| il tratteggio nella casella di uno slot che il preset non tocca (V9) | lo stesso | il fondo scuro che ha approvato |
| un prezzo diverso sul pesante (V20) | i prezzi li ha decisi lui (M4:520-521) | una tinta per regione, come sul telaio di oggi |

Idee che il design non prevede, e che senza un suo sì non si fanno: i colori scritti nel suggerimento di un pezzo (V27), un'icona colorata dei pezzi, un segno sulla tinta che c'è già, un velo diverso per il nero.

### 4.2 Noi, da mostrargli

È diverso da ciò che ha approvato il 27/11, quindi lo deve vedere: una sola immagine basta per tutto, insieme ai due sì di §4.1. Si costruisce intanto con questi valori.

- la riga dei costi in due righe, nome e conto (V11);
- nessun suggerimento sulla tavolozza (V12);
- "Max: N" al posto di "All: N" (V2);
- il pesante con una tinta in prova e le gambe a due colori (V19): nessuna delle anteprime approvate ha il pesante con questi widget.

### 4.3 Noi, da dirgli

- il secondario delle gambe è acceso sul pesante e spento sul telaio di oggi (V19);
- un pesante intero a due colori costa 12 tinte, il telaio di oggi 10 (V20);
- grigio, nero, rosso e arancione, con i fogli dei colori (V26);
- un pezzo dipinto in inventario non mostra i suoi colori (V27).

### 4.4 Noi

Tutto il resto di §1. Quattro scelte tengono ferme le altre e vanno scritte nel design prima del piano: V5 e V11 (da loro dipendono testi, scatti e controlli), V19 (quattro test, i conti 4 e 6, 10 e 12), V32 con V35 (che cosa aspettano i test del file dei preset). L'etichetta (V2) e la forma del numero (V42) vanno fissate prima di rifare qualunque scatto.

## 5. Correzioni ai rapporti

| Rapporto | Dice | È | Prova |
|---|---|---|---|
| schermata.md §3.6, §7 n. 6 | "These legs have no secondary color" | le gambe sono lo stesso oggetto sui due telai, e sul pesante il secondario ce l'hanno | [misurato] 20 cubi `_p2` per gamba e per stato nella geometria del pesante |
| server.md §3.5 | il riquadro è spento o acceso secondo "`dyes.get(i)`, oppure `free`" | il conto va confrontato con il costo di tutto il clic, dal piano: con "All" una tinta sola non basta | [letto] M4:68, :245, :863 |
| dati.md §2.6, §3.5; server.md §3.4 | i primi due leggono con tolleranza uno `schema` più nuovo; il terzo no | vale il terzo: M4:329 dice "come il registro", e il registro esce prima di leggere le voci | [letto] `J:compat/impl/FrameRegistryFormat.java:106-113` |
| le istruzioni date a chi leggeva | fra le risposte del proprietario: "the legs keep their primary colour only" | ha risposto "fai tu per me è uguale"; il solo primario è una scelta di chi coordina, fatta prima del sì alla grafica del pesante | [letto] M4:523; P:239 |

Le scelte fra due rapporti che non vanno d'accordo stanno in §3.

Altri errori sono già corretti nei rapporti, e qui si confermano:

- il nome di una tinta preso da `DyeItem.byColor` (schermata.md §4.2) e il "primo intero" di `DyeColor` (dati.md §5.1) [bytecode, quattro jar];
- la forma "Cost: 1 × Red Dye" data per approvata (schermata.md §4.3): l'anteprima dice "Costo: 1 Tinta rossa", senza "×" [letto]. In quella forma escono 5 nomi italiani su 16, con il "×" 9 [calcolato: restano 126 − 38 = 88 e 126 − 48 = 78 pixel];
- gli scatti misurati con il rosso o il magenta (schermata.md §3.5, §8): si usano lime e blu. La tinta magenta entra in `magenta` finché la soglia è 0,45 (verde/rosso 0,39, verde/blu 0,41), la rossa entra in `luci` e `braci` (verde/rosso 0,26, blu/rosso 0,22) [calcolato con le regole di `tools/client/arm_measure.sh:137`, `:143`];
- il comando di debug come sola strada verso un colore che nessuna tinta fa (server.md §6, n. 10): ce ne sono altre due (V31) [letto].

## 6. Le righe del design da riscrivere

Testo pronto, nell'ordine del design. Le scritte del gioco sono in inglese (M4:947). Le tabelle di V11 e di §2 vanno in una sezione nuova della 4b-2, dopo §20, come fece §19 per la 4b-1; qui c'è solo ciò che si cambia dove sta.

| M4 | Da scrivere |
|---|---|
| :31 | "colore secondario delle gambe **sul telaio di oggi** (domanda 6; sul pesante c'è, §5.9)" |
| :140 | in fondo: "la riparazione ripara i pezzi che può (§5.8), la vernice è tutto o niente (§5.9)" |
| :145 | nome e testo: "Max", "Max: 3" |
| :146 | ""Primary" e "Secondary", quella attiva premuta. Si apre su Primary, e la regione resta la stessa finché la schermata è aperta. Se nessun pezzo scelto ha il secondario su quella corporatura (§5.9), "Secondary" è spento con "Legs have no secondary color on this exoframe" e vale Primary. Con la cella, uno slot vuoto o "All" senza pezzi sono spenti tutti e due, senza suggerimento" |
| :147 | "…; con il velo quando le tinte non bastano per tutto il clic (§5.9), in creativa mai; e in ogni modalità con la cella, uno slot vuoto o "All" senza pezzi scelti" · "passandoci sopra (14x12) l'anteprima mostra quel colore, anche con il velo; clic: vernicia (§5.9); se il colore c'è già non manda nulla. Nessun suggerimento: nome e costo stanno nella riga dei costi" |
| :148 | "i due colori del livello; spento come la tavolozza quando la scelta non ha pezzi" · "riporta al colore del livello **la regione attiva** dei pezzi scelti, gratis; le tinte spese non tornano" |
| :152 | "dodici riquadri 5x8 con i colori **salvati** dei sei pezzi, secondario delle gambe compreso su tutti e due i telai" · "applica: […]; spento, con il perché nel suggerimento, quando il clic non farebbe nulla: preset vuoto o in sola lettura, nulla da cambiare, tinte che mancano, un colore che nessuna tinta fa; salva: […]; spento su un telaio senza pezzi e in sola lettura; su un preset pieno il suggerimento aggiunge "Replaces its colors"" |
| :153 | "sempre due righe, tagliate con "..." come le risposte: il nome da solo sopra, il conto sotto" e il rimando alla tabella di V11 |
| :162 | in fondo: "La vista in prova copia quella vera, con la sua corporatura e le sue luci, e ne cambia i soli colori. Non c'è mentre si gira la tuta. C'è anche su una tinta con il velo e su un preset che non si può pagare" |
| :170 | dopo i costi: "quante tinte di ognuno dei sedici colori ha il giocatore" |
| :171 | "Con la 4b-2 al più 866 byte"; il limite di 32 600 resta scritto |
| :199 | "La regione attiva **resta finché la schermata è aperta**; […]" |
| :203 | (3): "tutte tranne la scelta, **salvare un preset compreso**". (6): "per la vernice e i preset, nell'ordine: nulla da cambiare, muto; un colore che nessuna tinta fa". (8): "salvare un preset non tocca il telaio: al posto di (8) e (9) scrive i preset del giocatore e suona" |
| :228 | "con i valori RGB del **secondo** intero del costruttore di ogni `DyeColor` (il primo è l'indice)"; "Su 1.20.1 il gioco li tiene **solo** come tre `float`"; in fondo: "Il nome di una tinta è la chiave `item.minecraft.<nome>_dye`, mai `DyeItem.byColor`, che dà l'ultima tinta creata con quel colore; un colore oltre i sedici si ignora" |
| :243 | "**Gambe.** La regola è `core/station/PaintRegions.hasSecondary(corporatura, slot)`: vero se e solo se almeno un osso `_p2` di quel pezzo, nella geometria di quella corporatura, ha almeno un cubo. È falso solo per le gambe del telaio di oggi: lì il loro secondario è spento nella schermata e rifiutato sul server (64-80 non fanno nulla su una gamba scelta; con "All" si saltano), e un secondario preso sul pesante resta nel pezzo senza vedersi. Un JUnit la lega alle due geometrie; cubi per stato: telaio di oggi elmo 2, torso 17, braccio 4, gamba 0; pesante 35, 26, 7, 20". In più: "Un pezzo rotto si dipinge come gli altri" |
| :245 | "Costo, **lo stesso sui due telai**: […]. **Tutto o niente**: se mancano tinte nulla cambia, e "You need: 6 × Black Dye" dice quante ne vuole il clic. Le tinte spese non tornano. Ridipinge chi può usare il telaio" |
| :249 | "Tre per giocatore **e per mondo**" |
| :251 | in fondo: "Da un telaio senza pezzi non si salva" |
| :252 | "il primario, e il secondario **se quella corporatura ce l'ha** (§5.9)"; "Un colore che non è una delle sedici tinte, **in una regione che cambierebbe**, non si può pagare, **neanche con il costo a 0**" |
| :253 | "`core/station/PaintPlan` (cambi, costi ed esito, per la vernice e per i preset: la usano il server, la riga dei costi, il velo e il colore in prova)"; "se il dato dei preset è in sola lettura (§5.14) i preset sono vuoti e "applica" e "salva" sono spenti, tutti e due con "Presets are read-only on this server"" |
| :329 | "Uno `schema` maggiore di 1: preset in sola lettura, **nessuna voce letta**, un ERROR, nessuna scrittura, come il registro" |
| :335 | "Quando scrivere lo dice il gioco (`setDirty`); come scrivere lo fa `RegistryFile`, come per il registro: file temporaneo, copia precedente, spostamento in un colpo. La voce di un giocatore è immutabile e la mappa si sostituisce intera, perché la vista confronta i preset per uguaglianza". Via la frase sull'altro thread |
| :336 | "Prima la copia precedente. Se non si legge neanche quella, il file rovinato si mette da parte e si riparte da preset vuoti; se non si riesce a metterlo da parte, sola lettura. Un ERROR una volta, con il nome della copia" |
| :349-350, :352 | "0 = gratis per tutti"; "la 4b-1 aggiunge le due della riparazione, la 4b-2 le due dei costi" |
| :354 | "un file della 4b-1, con tre chiavi, prende le altre due in silenzio e tiene le sue" |
| :358 | "In `en_us.json` (§19.7)"; i testi con "color" e "armor" |
| :365-369, :373 | Max: %s · Tier color · Legs have no secondary color on this exoframe · Save the frame's colors to preset %s · Replaces its colors · Preset %s · Preset %s is empty · No pieces to save · Cost: %s, you have %s · Dyes: %s · Dyes: %s, you lack %s · Free · Nothing to change · %s × %s · You need: %s × %s · The preset has a color no dye makes |
| :419 | "preset in sola lettura (`schema` più nuovo, o file rovinato che non si riesce a mettere da parte): i tre preset vuoti, "applica" e "salva" spenti, il file non si riscrive" |
| dopo :424 | righe nuove: file dei preset rovinato (copia precedente, o vuoti e scrivibili); tinta sul cursore (non conta, e posata su un pezzo non fa nulla); un altro ridipinge fra la vista e il clic (il server rifà il conto; tinte che non bastano: nulla cambia); preset fra i due telai (§2.1); telaio senza pezzi (nulla si dipinge, nulla si salva); pezzo rotto (si dipinge); uscita o morte dopo un clic (vale intero o per niente); tastiera e narratore (la schermata si usa solo con il mouse: limite dichiarato) |
| :428 | "`PaintRegionsTest` (con il legame alle **due** geometrie)"; "`PaintPlanTest`" al posto di `PresetPlanTest` |
| :429 | "516 JUnit e 318 test in mondo all'inizio della 4b-2" |
| :430 | "verniciatura con la tinta lime, e blu dove ne servono due, misurata nel ritaglio dell'anteprima e poi nel mondo"; `rottame` diventa `scrap` |
| :437 | `PaintPlan` al posto di `PresetPlan` |
| :454 | "Le altre quattro chiavi" diventa "Le chiavi della riparazione (4b-1) e dei costi (4b-2)" |
| :495 | "scritti quando salva il gioco, con lo scrittore del registro" |
| :508 | "Le gambe hanno il secondario solo sulla corporatura le cui ossa `_p2` hanno cubi: oggi il pesante" |
| :509 | "Un file dei preset illeggibile non si cancella: vale la copia precedente, o si mette da parte e si riparte" |
| :523 | in fondo: "Con la 4b-2 il secondario è acceso sul pesante, la cui grafica quei cubi li ha" |
| :543 | via |
| :796 | si aggiungono le sei voci di V47 |
| :823 | in fondo: "con la 4b-2 al più 866" |
| :863 | in fondo: "Tavolozza e predefinito non hanno suggerimento: il perché sta nella riga dei costi" |
| :867, :972 | in :972: "Vale anche per regioni, tavolozza e predefinito" |
| :973, :976 | "Max: 999+"; "Decisa: "2 × Iron Ingot", con il segno nel file di lingua" |
| P:524 | "Deciso: le regioni sono per corporatura (M4 §5.9)" |

## 7. Regole che reggono: non si riaprono

- Una tinta per regione che cambia, colore del livello e salvataggio gratis: due "va bene" del proprietario (M4:520-521).
- La risposta copre la riga dei costi per 60 tick o fino al clic dopo (M4:850), in fondo alla schermata: lo ha scelto lui (M4:531).
- Nessun pacchetto nuovo dal client. I numeri 32-48, 64-80 e 96-102 sono già decodificati; oggi si ignorano prima di prendere il turno (`J:core/station/StationAction.java:58-63`, `J:station/StationActions.java:244-249`) [letto].
- L'ordine del pagamento e il conto, `J:frame/Payment.java`, con un filtro sulla tinta (M4:873). La seconda mano pagata arriva già subito al client (M4:961-962).
- Il cursore alla chiusura (M4:404) e lo slot svuotato che resta scelto (M4:201).
- `instanceof DyeItem` per riconoscere una tinta (M4:228), una tinta per colore senza miscele (M4:486).
- Tre preset numerati, senza nome (M4:487), e il formato del file (M4:329).
- I suoni di M4:395-396: sono due voci nuove in `J:frame/FrameSounds.java`, che oggi non le ha [letto].
- Gli altri disegni: tavolozza, veli, anelli, pulsanti dei preset, casella vuota e pennello e libro sono nella texture approvata. Mancano solo i due usi di V8 e V9.

## 8. Non chiuso

| Che cosa | L'osservazione che lo chiude |
|---|---|
| i due sì di §4.1 e ciò che il proprietario deve vedere (§4.2) | una sola immagine della schermata a 960x540, con il telaio di oggi e con il pesante, guardata da lui |
| il prezzo sul pesante (V20) | una sua riga; intanto uno per regione |
| il colore in prova uguale sulle quattro varianti | tre scatti di `m4b_shots.sh` per variante: prima, puntatore sulla tinta, puntatore via |
| il pesante dipinto leggibile a 22 pixel per blocco | uno scatto di `m4p2_shots.sh` con una tinta in prova |
| le soglie dei controlli nuovi | la prima corsa di `m4b_shots.sh` con la vernice |
| i nomi delle tinte nella lingua del giocatore dentro la riga (V11) | un passo della checklist sul PC, con il gioco in italiano |
| i preset dopo un riavvio vero | il server fermato e riavviato con lo stesso mondo (prove.md §3.6), e un passo sul PC |
| due client veri alla stessa stazione | un passo della checklist sul PC; nei test in mondo due giocatori finti |
| l'icona della seconda mano che cambia mentre si paga con le tinte | un passo sul PC a schermata aperta: i test vedono il server, non il disegno |
