# 4b-2: ruling e minori rimandati (ore in UTC)

Le 48 decisioni della preparazione (V1-V48) stanno in `docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/design.md`, ognuna col suo costo se sbagliata.

## Ruling dell'esecuzione

- P1. I Task 1 e 2 insieme, in due cloni; la frase del Task 2 su `config_vecchia.py` dopo. Costo se sbagliato: un messaggio in più.
- P2. Quella frase la fa chi fa il Task 1, come commit suo. Costo se sbagliato: un pacchetto di revisione in due intervalli.
- P3. Implementatori nuovi finché il contatore non passa circa 0,68 (superato da P6). Costo se sbagliato: un task a metà, che riparte dai suoi commit.
- P4. `fileRoot` e `saveTo` di `PresetSavedData` restano quasi uguali a quelli di `FrameStateSavedData`: §21.7 vuole due classi della stessa forma "senza una base comune", sono una ventina di righe, e il registro dei telai non si tocca per i colori. Costo se sbagliato: una correzione al percorso di scrittura si fa in due posti.
- P5. `viewCarriesDyesAndCosts` cambia i due costi della config nello stesso corpo sincrono e li rimette: senza, due chiavi scambiate non le vede nessun test. Costo se sbagliato: un blocco da togliere.
- P6. Tetto del contatore 0,80 (il proprietario, 25/12, 09:21); implementatori nuovi fino a circa 0,78. Costo se sbagliato: un task a metà, con i commit già fatti.
- P7. I rimedi rimandati della 4p-2 (`Handouts`, `PortalArrival`, l'attimo senza tuta all'ingresso) vanno nel primo task della 4e, che riapre quel codice. Costo se sbagliato: difetti rari e senza danno restano un pezzo in più.
- P8. La 4b-2 viene prima di tutto; la prova da buttare della 4e parte solo a 4b-2 chiusa e con il contatore sotto 0,77, altrimenti dopo l'azzeramento del 31/12. Costo se sbagliato: le animazioni arrivano qualche giorno dopo.
- P9. La rilettura a fondo si fa in due tempi: le tre lenti del codice (pagare, preset, schermata) mentre gira il Task 10, che tocca solo `tools/`; la quarta (strumenti) dopo il Task 10. L'ondata di correzioni resta una sola. Costo se sbagliato: se il Task 10 trova un difetto nel codice, i lettori hanno letto la riga prima della correzione, e la ri-revisione dell'ondata la copre.
- P10. Il rilievo `schermata-1` della rilettura si corregge nell'ondata unica: ogni suggerimento della schermata sale quanto basta per lasciare scoperta la vaschetta dei costi (`min(mouseY, cima della vaschetta + 8 - altezza)`, funzione pura in `StationLayout`), non solo quello di "applica". Prezzo accettato: da sei tinte diverse in su il riquadro copre un angolo dell'anteprima (il 3% con sei, un quarto con dodici). Non e' un disegno nuovo, quindi non serve un si' del proprietario. Costo se sbagliato: si toglie una riga, e torna il numero coperto.
- P11. I minori 7, 17, 18 e 19 restano come sono: i lettori li hanno giudicati "can stay" con la ragione scritta. Costo se sbagliato: riordino in un pezzo dopo.
- P12. La lente `strumenti` legge il clone del Task 10 mentre gira la sua revisione, e l'ondata di correzioni comincia subito dalla parte in `src/` (20 e 21), con i rilievi degli strumenti in un secondo messaggio allo stesso agente. L'ondata resta una, con una sola ri-revisione. Costo se sbagliato: un giro di rapporto in piu'.
- P13. Il Task 12 (checklist e documenti) parte mentre si chiude l'ondata e poi girano le corse del Task 11: tocca altri file, e i numeri delle corse li prende in un secondo giro breve. Costo se sbagliato: un giro di rapporto in piu', o una frase da correggere se una corsa trova un difetto.
- P14. Della lente degli strumenti entrano nell'ondata tutti e quattro i rilievi, anche il Ctrl-C di `quattro.sh` che il secondo lettore non mette fra i cancelli, e i riquadri in piu' per `mondo` e `regioni`. Restano fuori: un crollo del server mentre salva dopo `stop` (se passa dal mod lo prende `check_log.py`) e la tavolozza confrontata tinta per tinta negli scatti (la tabella la tiene `DyePaletteTest`, i riquadri escono da un ciclo solo, `stazione-aperta` si guarda). Costo se sbagliato: un colore scambiato fra due riquadri della tavolozza si vedrebbe solo a occhio.
- P15. Il contatore e' a 0,76 e il tetto e' 0,80: per chiudere la parte sotto il tetto (a) il Task 11 lo fa chi coordina con uno script (dodici sequenze e quattro server sul commit finale, solo tempo di macchina; le prove anticipate sono gia' tutte verdi), scatti di riferimento compresi, guardati da chi coordina; (b) l'ultima lettura dei documenti non e' il workflow a tre lenti con tre secondi lettori, ma un lettore solo (modello medio), insieme alla revisione del Task 12, e i suoi rilievi li verifica chi coordina; (c) la 4e non comincia prima dell'azzeramento. Costo se sbagliato: una frase imprecisa in una checklist o in un README, che si corregge dopo; il codice e gli strumenti hanno gia' avuto la rilettura intera.

## Minori rimandati

1. (Task 1) `client_shot.sh:413-418`: un `EXO_SHOT_PRESET_FILE` che indica il file del mondo stesso della corsa si perde con `rm -rf world`. Dato al Task 10.
2. (Task 1) `quattro.sh`: le uscite 1 e 2 non hanno un caso in `prova.sh`. Dato al Task 10.
3. (Task 1) `server.sh:271-272`: il KO sulla config cambiata porta il testo inglese di `cmp`. Dato al Task 10.
4. (Task 1) `preset_file.py` non ha `--selftest`. Dato al Task 10.
5. (Task 1) Le sequenze non tolgono `EXO_SHOT_PRESET_FILE` dall'ambiente. Dato al Task 10.
6. (Task 7) `PresetSavedDataTest.assertNothingWritten`: con un nome di 240 caratteri i byte non possono cambiare comunque. Dato al Task 8.
7. (Task 7) Una copia che si legge ma non è di preset, accanto a un file che non si sposta, dà sola lettura e il log la chiama "good". Resta: è il caso prudente, dichiarato nel Javadoc di `start`.
8. (Task 7) Nessuna asserzione su `storage.set` dopo un recupero. Dato al Task 8.
9. (Task 3) `GameTestKit:113-114`: il Javadoc nomina un aiuto che `RepairGameTests` non usa più. Dato al Task 4.
10. Task 5: la riga dei costi e' provata solo con Primary; se `costLines` ignorasse la regione scelta nessuna prova diventerebbe rossa. Un caso con Secondary, "All" sul telaio di oggi con quattro blu ("Cost: 4, you have 4"). → Task 9.
11. Task 5: `StationPaintRules.selected` ripete il predicato "la scelta copre questo slot" di `PaintPlan.paint`. Un metodo del core usato da entrambi. → Task 9.
12. (Task 6 → Task 9) `StationPaintPanel.draw`: la regola "niente anello con nulla da dipingere" sta nel disegno; va in `StationPaintRules` con il suo test.
13. (Task 6 → Task 9) `StationPaintPanel`: `TIER_COLOUR_BAR = 11` e la scelta del disegno di una regione dal suo stato stanno fuori da `StationLayout` e senza prova JUnit.
14. (Task 6 → Task 9) Javadoc che scrivono ancora l'etichetta "Tutto: N" ("Max: N" sullo schermo): `StationRepairPanel:30`, `StationLayout:81, 244-250, 627, 823, 830`, `StationScreen:42`, `StationLayoutTest:785`. "Tutto" senza la N e' il nome del pulsante nel design: resta.
15. (Task 6 → Task 10) i commenti di `m4a_shots.sh` e `m4b_shots.sh` con "All: N".
16. (Task 8 → Task 9) Javadoc di `StationMenu.clickMenuButton`: "per un telaio cambiato", ora anche per un preset salvato.
17. (Task 8 → ondata unica) `PresetGameTests.giveDyes` e `assertAfter` quasi uguali a quelli di `PaintGameTests`: si possono portare in `GameTestKit`.
18. (Task 9 → ondata unica) `StationLayout.tierColourWindow`: il numero 11 in linea al posto di una costante con nome.
19. (Task 9 → ondata unica, se resta piccolo) `StationPaintPanel.tooltip` e `StationPresetPanel.tooltip` filtrano i widget che `StationPaintRules.tooltip` già distingue: un widget nuovo con un suggerimento si aggiunge in due posti, e dimenticarne uno non lo vede nessun JUnit.
20. (rilettura → ondata unica) `schermata-1`: con "applica" della riga 3 e tre tinte diverse (riga 2 cinque, riga 1 sette) il suggerimento copre il numero delle tinte che mancano nella riga dei costi. Vedi P10. In piu' uno scatto con il puntatore sulla riga 3 e tre tinte, perche' l'altezza delle righe del suggerimento e' una regola del gioco che un JUnit non vede cambiare.
21. (rilettura → ondata unica) design §5.18, riga "un telaio senza pezzi": dice "test in mondo" anche per il dipingere, ma in mondo c'e' solo il salvare (`PresetGameTests`, intorno a :333). Aggiungere li' il clic su una tinta con "All", senza un metodo nuovo.
22. (Task 10 → lente `strumenti`) `client_shot.sh:460-472`: un `EXO_SHOT_SERVER_CONFIG` o un `EXO_SHOT_CLIENT_PREFS` che indica il file dentro `run-shot-server/config/` o `run-shot-client/config/` viene tolto prima della copia: la corsa si ferma con un errore, ma il file e' perso. E' lo stesso difetto del numero 1, in due variabili vicine.
23. (revisione del Task 10 → ondata unica, seconda metà) `m4b_shots.sh`, controlli `costo` e `regioni`: non guardano il colore. A `costo` 0 pixel FF5555 nella vaschetta (la riga non e' rossa con sei tinte in mano); a `regioni` il colore della lime sulle piastre in `prova-secondario`.
24. (revisione del Task 10 → ondata unica, seconda metà) `measure_lib.sh --selftest`, il giro delle sequenze vere: eredita `<SEQUENZA>_SOLO_CONTROLLI` di chi lancia, con un falso FAIL. Toglierle prima del ciclo.
25. (ondata) `StationLayout.tooltipY` conta le righe prima che il gioco mandi a capo, su Forge e NeoForge, una riga piu' larga di circa 243 pixel: tocca solo una traduzione molto piu' lunga dell'inglese. Resta: dichiarato nel design §22.
26. (ondata) Il nome di un oggetto dell'inventario sotto il mouse, che disegna il gioco, puo' coprire per poco una risposta della stazione. Dedotto, mai visto. Resta: dichiarato nel design §22.
27. (ondata) I minimi per pezzo non vedono un pezzo dipinto a meta', e `addosso` vede solo la tuta intera tornata marrone. Resta: scritto in `tools/client/README.md`.
28. (ondata) Un TERM al solo `quattro.sh` lascia finire a `server.sh` la sua variante. Resta: era cosi' anche prima, e il Ctrl-C ora ferma tutto.
