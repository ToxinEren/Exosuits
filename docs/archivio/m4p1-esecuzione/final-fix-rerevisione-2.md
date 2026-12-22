# Ri-revisione dell'ondata finale della seconda metà della 4p-1

Intervallo `62fe37b..de6f820` sul ramo `m4p1-pesante`: quattro commit, diciassette file, tutti dell'elenco. Durante la revisione chi coordina ha aggiunto `8eada93` (il grafo) e `383a0e4` (`docs/memoria/`). I diciassette file sono rimasti uguali a `de6f820`, quindi le righe citate valgono per tutti e due. I percorsi Java sono relativi alla radice dei package della mod; i JUnit stanno sotto `test/`.

Sola lettura: `git status --short` vuoto prima e dopo; nessuna build, nessun client, nessun `graphify update`.

**Le prove dell'implementatore**, trattate come affermazioni da verificare. Sono salvate in `<scratchpad>/ondata2/` e coincidono con il rapporto:

- **Il mixin:** le uscite dei cinque avvii e tre classi trasformate, che ho riletto con javap.
- **`m4p1_shots.sh`:** sulle quattro varianti 14 `ok` e 0 `KO`, dodici `log-check.txt` vuoti, su `13db75e` con l'albero pulito. Da lì a `de6f820` cambiano solo cinque righe di due documenti.
- **I test:** negli XML 481 JUnit per variante, 0 fallimenti; 296 test in mondo per variante. Tutti e due sono successivi a `de6f820`.
- **Le modifiche provvisorie** sono state tolte: `FrameBuild`, `HeavyReach`, `PilotPose` e `SuitSize` sono uguali alle copie buone, e i quattro jar hanno i numeri giusti.
- **Senza uscita salvata:** il giro sotto carico di Xvfb e i due messaggi di `client_shot.sh`. Li ho rifatti in piccolo (B6).

**Controlli miei:** javap sul jar di 1.20.1-fabric e sulle classi del gioco; i conti della mira nuova e dei secchi; il comando dei nomi sulle righe aggiunte (niente); `git diff --check` (muto); nessuna riga di codice aggiunta oltre 120 caratteri.

### Finding Verdicts

**A1, il mixin della portata** — ADDRESSED. `mixin/client/fabric/GameRendererReachMixin.java:35` (priorità 1500), `:42` (`@ModifyExpressionValue`), `:25-33` (il perché).
- **Accanto a un'altra mod, id prima del nostro.** Con il mixin di prima il client non parte. Con quello nuovo arriva alla schermata del titolo, e nessun avviso nomina gli agganci.
- **L'ordine, nella classe trasformata.** Il nostro aggancio viene dopo un `@ModifyConstant`, dopo un `@ModifyVariable` sul double dei blocchi e dopo una coda dell'altra mod, come dicono il Javadoc e `docs/compat.md:451-453`.
- **`require`.** Resta 1, da `defaultRequire`, e vale anche per l'annotazione nuova: con la costante cercata cambiata in 9,5 il client si ferma con `(0/1) succeeded`.
- **Nessuna dipendenza nuova.** I file di build non cambiano. I metadati pubblici di Fabric Loader danno la libreria dell'annotazione dalla 0.15.0, e la 0.4.0 con la 0.16.0, il minimo della mod.
- **Le altre varianti non lo vedono.** La classe sta solo nel jar di 1.20.1-fabric, con `method_3190(F)V`, `class_757` e priorità 1500.

**A2, la mira oltre la portata sulle entità** — ADDRESSED. `tools/client/m4p1_shots.sh:99-102`, `:109`, `:135-136`, `:505`, `:526`, `:554-556`, `:595`.
- Ho rifatto il conto: punto più vicino a 4,749, raggio 4,765, terra a 8,457.
- `MISS` sulle quattro varianti.
- Può fallire. Con 5,0 al posto di 4,5, su 1.20.1-fabric, la riga è `ENTITY minecraft:armor_stand`, i due colpi rompono il supporto e `mira` è `KO`. Se il supporto mancasse, si fermerebbe l'`execute` di `:556`.

**A3, il culling di chi indossa il pesante** — ADDRESSED. `gametest/HeavyFrameGameTests.java:179-182`. Con 0 al posto di 0,8 il test fallisce con il messaggio nuovo (log salvato); la tolleranza è un millesimo di blocco.

**A4, la frase sul cambio di posa** — ADDRESSED. `client/HeavyReach.java:31-32`, con le parole di design §10.2.

**A5, i Minor rimandati** — ADDRESSED.
- `client/PilotPose.java:77-78`: la risposta alla domanda 6; "sempre nascosto" non c'è più.
- `test/art/HeavyPlaceholderGeometryTest.java:472-474`: solo verso la barra, 249 pixel contro 231.
- `test/client/PilotPoseTest.java:167-173`: il confronto è con la formula scritta nel test, che è quella del codice di prima. Può fallire: con la formula riordinata differisce di un bit. Il Javadoc è a `:156-159`.
- I messaggi in inglese: `PilotPoseTest.java:193`, `:195`, `:265`; `FirstPersonArmTest.java:168`.

**B6, `client_shot.sh`** — ADDRESSED. `:529` (`-noreset`), `:553-558` (il messaggio), `:111-112` (le uscite).
- La prova dei tasti rifatta da me, su un processore occupato: 64 errori in 200 giri senza `-noreset`, 0 in 200 con.
- Le righe della prova dei tasti, isolate: tasto buono 0; tasto sconosciuto 2, con il suo messaggio; schermo che cade al primo o al secondo comando 2, con il messaggio nuovo.
- `-noreset` è l'unica cosa cambiata nell'avvio. Le misure del braccio, della mappa e del mancino restano quelle scritte, al pixel.

**B7, i testi di `m4p1_shots.sh`** — ADDRESSED. `mosso` a `:226-234`, la grandezza da fermo in `mira` a `:223-225`, i secchi in "Non prova" a `:256-258`, i 976 pixel contro 903 a `:380-383`. La soglia di 0,25 e l'esclusione della creativa le ho ritrovate con javap in `handleMovePlayer`, sulle due versioni.

**B8, i due commenti** — ADDRESSED. `m3d_shots.sh:88` e `m4c_shots.sh:130-133`, uguali al README (`:147`, `:314`).

**B9, `heavy_placeholder.py`** — ADDRESSED. `:4-7` e `:103-105`. Cambiano solo commenti, e `check_art.sh` dà `OK art`.

**C10, la checklist** — ADDRESSED. `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`.
- Passi 26 e 27 (`:253-257`, `:265-267`): il segno è sullo schermo, e una riga assente nel log non prova nulla. L'elenco metteva "la X di F3 che si ferma" fra i segni del guasto; l'implementatore l'ha scritta come segno buono, ed è giusto: lo dice così anche il rapporto da cui la voce viene.
- Passo 14 (`:178-182`): quattro strisce, come design §11.
- Passo 22 (`:225-226`): ho guardato i due scatti. La spada spunta a sinistra e il piccone a destra, ciascuno con un pezzo dell'altro in basso.
- Passo 24 (`:247`), "La portata" (`:29`), quattordici mire (`:48`). Un Minor sull'esempio del passo 24, sotto.

**C11, `tools/client/README.md`** — ADDRESSED. `:238`, `:254`, `:255`, `:259`, `:335`. Nei log dei quattro giri le due righe "No data fixer registered" ci sono una volta ciascuna su Fabric e mai su Forge e NeoForge.

**C12, `docs/compat.md`** — ADDRESSED. `:303`, `:312`, `:448-456`, `:457`. I numeri dei secchi tornano: 2,27, 3,63 e 4,23 in orizzontale, 37 blocchi mirabili di cui 12 solo con il contorno. Tornano anche il raggio sulle quattro varianti e gli oggetti che lo usano [javap].

**C13, `tools/art/README.md`** — ADDRESSED. `:361-363` e `:368-371`.

**C14, design** — ADDRESSED. §4.5 (`:289`, `:291`, `:333`) e §11 (`:669`, `:678`, `:690`, `:691`). Fuori da lì cambiano solo le due righe dichiarate (`:670`, `:680`).

**Ciò che va oltre l'elenco:**
- **Le due righe di design §11** (`:670`, Xvfb; `:680`, il culling): d'accordo. B6 e A3 le rendevano false, e il cambio è il minimo.
- **L'eccezione tenuta** (un `@ModifyExpressionValue` di un'altra mod sulla stessa costante, a priorità predefinita, passa dopo il nostro): d'accordo a tenerla.
  - È vera nella classe trasformata, ed è scritta nel Javadoc, in `docs/compat.md:454` e in design `:690`.
  - Il client parte, e tocca solo la portata sulle entità di chi indossa il pesante. Tornare alla priorità predefinita perderebbe la garanzia sui blocchi e sugli scarti.
- **Il segno in F3**: d'accordo. Ho guardato le righe `XYZ` salvate, nove scatti per prova. Con il client giusto la X è 23.600 in tutti, su 1.20.1-fabric e 1.21.1-neoforge. Con quello sbagliato va da 23.600 a 23.708 e la Y sale a −59.93750, mentre il controllo sul server passa e il log non ha righe.
- **Le aggiunte minori** (un messaggio in inglese in più, la riga `mosso` nella tabella della checklist, "non risponde" fra le uscite, la mezza riga del piccone): giuste.

### New Breakage in the Fix Diff

Nessuna Critical o Important. Un Minor, non bloccante.

**Minor 1. `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:247`: l'esempio del secchio punta a un blocco già scavato.**
- **Che cosa.** La nota dice che al bordo del cerchio si vede il contorno e il secchio non versa, "per esempio" sul terzo blocco con l'inclinazione 56. Quel blocco lo ha già rotto il primo punto dello stesso passo (`:240`). Lì il raggio entra nel buco e tocca la parete a 6,26 blocchi [calcolo], quindi il contorno non c'è.
- **Perché è solo Minor.** Il secchio non versa lo stesso, quindi nessuno segnala un difetto falso; la nota vale per chi prova di sua iniziativa.
- **Se si vuole correggere:** "prima di scavarlo", oppure lo stesso esempio girati a ovest (`/tp @s 200.5 -60 0.5 90 56`), dove il terzo blocco è intero.

### Out-of-Scope Observations

- **Se un giorno si vuole chiudere l'eccezione di A1**, l'attributo `order` sulla sola annotazione sembra praticabile anche con il loader minimo. Nella 0.4.0 l'annotazione non lo dichiara, ma il Mixin che Fabric Loader 0.16.0 porta lo legge dal bytecode [javap, non provato nel gioco].
- **Il loader minimo.** Gli avvii sono con Fabric Loader 0.20.1. Con la 0.16.0 nessuno ha avviato il client; il codice della 0.4.0 accetta una costante come bersaglio [javap].
- **La riga "moved wrongly" per il telaio di oggi.** `tools/client/m3c_shots.sh:41-43` e `:133-138`, `tools/client/README.md:106` e `docs/test-in-gioco/m3c-giocarci.md:192` la danno ancora per una prova che client e server sono d'accordo. Design §11 (`:678`) dice il limite; i testi li corregge chi riapre quella sequenza.
- **I tempi di `m4p1_shots.sh`.** Quattro testi dicono circa sette minuti e mezzo o 419-426 s: `m4p1_shots.sh:270-271`, `tools/client/README.md:314`, `README.md:41`, design `:670`. I quattro giri dell'ondata ne hanno presi 498-584. Nessuna soglia ci si appoggia.
- **Un intervallo informativo superato.** "Da 4540 a 9376" pixel nelle braccia (`m4p1_shots.sh:369`, `tools/client/README.md:246`, design `:667`): su 1.21.1-neoforge sono stati 4394. Il controllo `torso` guarda solo il riquadro, che resta a 0.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage. Nessuna voce aperta; un Minor non bloccante, l'esempio del secchio al passo 24 della checklist (`:247`).
