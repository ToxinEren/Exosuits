### Spec Compliance

- ✅ Conforme (6ac731e..a32a0e6), salvo un testo diventato falso e non aggiornato (Minor 1). Ogni file elencato nel brief ha il suo blocco nel diff; nulla in più. Le tre correzioni arrivate dopo il brief sono rispettate: (a) con il fattore a 1 cade solo `telecamera` (`task-9-prove/m4p1-rosso-fattore-1-1.21.1-neoforge.txt`); (b) `docs/compat.md` dice che la riga `Camera` non la aggancia nessuno e che la scrive `SuitCamera`; (c) nessun commento di `check_jars.sh` afferma che senza i due nomi in `MOJANG` un jar non rimappato passerebbe.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - Le costanti di `indossato` e `finestra` (`WORN_RECT=288x308+336+215`, `WINDOW_RECT`, `PILOT_MIN=4430`, `m4p1_shots.sh:393,420,423`) e i valori "misurati" delle loro righe nel README (308 e 231 pixel, cima 215 e fondo 522, 8871 pixel) sono ancora quelli dei 4 blocchi: è voluto, li riscrive il Task 8. Fino ad allora la frase nuova "Che il gioco la usi davvero lo dicono le righe in cima e in fondo di `indossato`" (riga `telecamera` del README e commento di testa di `m4p1_shots.sh`) non è vera a HEAD, perché `indossato` è `KO`.
  - Fuori dai file del task restano testi vecchi: `README.md:43` ("sedici controlli", ora 18; era già indietro) e `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:54,322` (telecamera "quella del gioco", "arriva con la 4p-3").
  - Nel client l'aggancio è provato su 1.21.1-neoforge e 1.20.1-forge, come chiede il brief. Per le due Fabric ho controllato con `javap` i quattro jar del gioco: `setup` scrive il campo `entity` all'offset 12 e chiama `getMaxZoom` una volta, con `(D)D` sui due 1.20.1 (4.0 costante) e `(F)F` sui due 1.21.1 (dopo `getScale`). I nomi rimappati li controlla `check_jars.sh`.

### Strengths

- Mixin sottili e corretti: descrittori completi di `setup` e `getMaxZoom` per le due versioni, nessun `index`, nel corpo la sola chiamata (`CameraDistance120Mixin.java`, `CameraDistance121Mixin.java`); la classe dell'altra versione è fuori dalla compilazione (`build.gradle.kts`, `otherCameraMixin`) e ogni configurazione elenca solo la sua.
- `SuitCamera.onDistance` segue il modello `SuitFov`: entità seguita, numero del gioco per chi non è `Player` e dopo una `RuntimeException`, log una volta sola. Con `STANDARD` il prodotto per 1.0 rende il numero identico al bit, anche dopo il giro `float`/`double` di 1.21.1.
- JUnit con `assertEquals(double, double)` senza tolleranza, cioè uguaglianza dei bit; ogni prova nuova vista rossa per il suo difetto, con il messaggio (`rosso-1`, `rosso-2`, `rosso-3`).
- `check_jars.sh` (e2): sei classi, l'ultima per versione, bersagli nei quattro jar, classe dell'altra versione rifiutata; rossi veri in `check-jars-rossi.txt` (voce tolta, classe sbagliata, classe non rimappata, bersaglio sbagliato). Un jar senza il file della classe cade nel ramo già esistente `path not in files`. Il commento dice sei.
- `telecamera` vuole l'intero elenco, in ordine. Il supporto lasciato nel mondo sta a x 40,5, lontano dai passi dopo (x 0,5, senza scatti misurati nella C). La coppia finale di `F5` riporta la prima persona senza righe in più. `VIEWS` e il conto 18 tornano con i passi e i controlli.
- Il bersaglio mancante è stato provato nel client invece che dedotto (`bersaglio-sbagliato.txt`).
- In `tools/client/README.md` solo righe sostituite sul posto e una riga di tabella aggiunta: nessun paragrafo spostato o rimpaginato.

### Corse del client (lette in `task-9-prove/`)

- `oggi`, dentro la sequenza intera, è `ok` su tutte e due le varianti: `piazzato-oggi contro il riferimento pixel=12762 sbagliati=0 riquadro=0x0+0+0` (1.21.1-neoforge e 1.20.1-forge; nella corsa con il fattore a 1 la stessa riga). Soglie: al più 20 sbagliati su almeno 10000.
- Fattore 1,5: esattamente due `KO`, `indossato` (righe 232 e 459) e `finestra` (3024 e 2978 pixel); `Camera dist=` `6.0000 4.0000 6.0000 4.0000` su entrambe.
- Fattore 1: un solo `KO`, `telecamera` (`4.0000`); `indossato` (215 e 522) e `finestra` (8887) tornano `ok`.
- JUnit 505 per variante, 316 test in mondo per variante, controlli `OK` (`fine-task.txt`).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/client/m4p1_shots.sh:73-74` e `tools/client/README.md:244` (passo del pugno): "con 15 i pugni del pesante starebbero sul bordo in basso dello scatto". Valeva con la telecamera a 4 blocchi; a 6, con beccheggio 15, un punto a 1,2 blocchi da terra cade circa 25 gradi sotto il centro (mezzo campo 35), quindi dentro lo scatto [mio calcolo, non provato]. Il brief chiede di correggere i testi che diventano falsi, e qui è stata corretta solo la frase gemella sull'inclinazione 36. Rimedio: la stessa forma usata là ("l'inclinazione 35 è di quando la telecamera stava a 4 blocchi: con 15 ..."), sulle due righe, senza rimpaginare.

### Assessment

**Task quality:** Approved

**Reasoning:** il codice, le prove e il cancello fanno ciò che il brief chiede, con rossi veri e corse del client coerenti con l'attesa. Resta solo una frase vecchia sul beccheggio del pugno, più i testi e le costanti già destinati al Task 8 o fuori dai file di questo task.
