### Spec Compliance

- ✅ Spec compliant (`docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`, abbreviato `CL`). I punti dello Step 1 ci sono tutti, nell'ordine chiesto: ricette (CL:109-129), oggetto (CL:133-137), piazzamento (CL:141-153), stazione (CL:157-165), smontaggio a mano (CL:169-177), per 3 e per 2 (CL:183-210), visuale (CL:214-227), luci (CL:233-252), portale (CL:256-268), domande (CL:300-314), "Cosa non c'è ancora" (CL:29-30), regola del log (CL:285, CL:296). In più i passi 27-28 per le correzioni del §12.14: richiesti dal codice com'è ora, non sono un extra.
- ⚠️ Non verificabile da qui:
  - gli scatti di `m4p2-screenshot/` (CL:60-66) non ci sono ancora e le corse di chiusura date per fatte in CL:45 sono in corso: attesi, da controllare prima di `main`;
  - i conti 502 e 316 (CL:41, CL:43) non li ho ricontati sui risultati; ho contato i nomi elencati in CL:41 e CL:43 (21 e 20, coerenti con gli scarti da 481 e 296);
  - CL:205: che dopo il riavvio si sia ancora nel pesante, sulla stazione, non è stato provato nel cloud (il server aveva la config dall'inizio); CL:70 lo dichiara.

### Strengths

- I passi si concatenano: ho seguito modalità di gioco, posizione, cose in inventario, telaio addosso e telai lasciati in giro dal passo 1 al 29 e non ho trovato un passo che parta da uno stato che il precedente non lascia. Le eccezioni prevedibili sono gestite (togliere i due telai prima di rifare il 21, CL:252).
- I conti delle materie prime tornano (CL:116: 89 ferro, 21 rame, 18 redstone, con gli avanzi indicati).
- Ogni passo dice che cosa fare e che cosa vedere, con controlli a risposta netta (`/clear … 0`, `/execute if entity`, `/attribute`), adatti a chi non conosce il codice.
- Nessun NO taciuto: la risposta di `forceload` diversa su 1.20.1 è scritta nel passo (CL:257) e combacia con `esiti-portale.txt`; "Già verificato" dichiara console al posto della chat, `/item` al posto di `/give` e la vista del passo 20 provata su una sola variante (CL:58, CL:70).
- Rischio controllato "i clic da dentro dipendono da dove si guarda" (CL:274, CL:280, "dovunque guardi"): letto `FrameInteractions.unmount` e confrontato con `esiti-due.txt` (passi 27 e 28, tutti OK): coerente.
- Rischio controllato "config parziale del passo 18 che scrive righe `Config file`" (CL:205-208): `ConfigFile.load` tiene i predefiniti per i campi assenti, e `prove.sh:973` usa lo stesso testo.
- Scatti guardati (1.20.1-forge): luci del pesante e di oggi di giorno e di notte, inventario spento, piazzati spenti di fronte e di spalle (destra e sinistra di CL:242 giuste), monta-pesante, arrivo dal portale, `saltando-F3` (Y 5.00000), ripiano rifiutato, sulla stazione, anteprima. Dicono ciò che dice la checklist.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. CL:201 (passo 16): dà "65 blocchi contro 69" e "Annota i tuoi numeri", ma non dice di leggere la `X` di F3 e la percentuale dopo i dieci secondi, né quale X aspettarsi. Chi non ha seguito il lavoro lo deve dedurre dal passo 15. Aggiungere "leggi la X: circa 369 (oggi) e 365 (pesante)" (valori di `esiti-due.txt`).
2. CL:24: la promessa "Da lontano un telaio piazzato ha subito i suoi pezzi e le sue luci" non ha un passo, né sta fra le cose che il cloud non prova o che qui non si provano (come invece CL:33 e CL:36). Dire che è coperta solo dal test `reloadedFrameShowsItsRecordBeforeAnyTick` e che non c'è un passo.
3. CL:251: l'incarico chiedeva di far guardare a occhio le luci spente del braccio in prima persona; la checklist lo sostituisce con "resta fuori dallo schermo", provato a 960x540. La ragione regge (non c'è altro di acceso sul braccio), ma con una finestra più larga di 16:9 o con le mod di grafica nessuno lo guarda. Lo decida chi coordina; al più una riga "se la vedi, annota se è accesa".
4. CL:58: "con gli stessi clic e gli stessi comandi". Secondo il rapporto, `/difficulty peaceful` (CL:109), `/gamerule naturalRegeneration true` (CL:210) e le quantità di redstone del passo 3 non sono mai stati mandati. Sono comandi del gioco base e il rischio è nullo, ma la frase dice un po' più di quanto fatto.

### Assessment

**Task quality:** Approved

**Reasoning:** La checklist copre tutto lo Step 1, i passi si possono eseguire in fila da chi non ha visto il codice e le prove controllate a campione dicono ciò che è scritto. Restano quattro rifiniture di testo; scatti di riferimento ed esito delle corse vanno controllati prima di `main`.

Controlli fatti: letto il file nuovo per intero (è tutto il diff); letti rapporto, esiti e scatti delle prove; letture mirate di `FrameInteractions`, `ConfigFile`, `FrameRules` e di alcune stringhe in `it_it.json`. Niente Gradle, client o server; nel checkout ho scritto solo questo rapporto.
