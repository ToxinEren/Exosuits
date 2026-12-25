# Anteprime della stazione con la vernice e i preset

25 dicembre 2026. Anteprime per il proprietario, prima di costruire la parte 4b-2 "Verniciare". La schermata l'ha approvata il 27/11 (`schermata-960x540.png` e `schermata-640x480.png` in `docs/superpowers/specs/anteprime/2026-11-27-m4d-grafica/`), tavolozza e preset compresi. Qui ci sono le cose diverse da allora, e due disegni già approvati usati in un posto nuovo: per quei due serve un suo sì esplicito, e il silenzio non vale come sì (`docs/memoria/regole.md`).

Non sono scatti del gioco: sono composizioni sopra uno scatto vero, con i disegni e i caratteri del gioco (sotto, "Come sono fatte").

## Le immagini

| File | Che cosa mostra |
|---|---|
| `telaio-di-oggi.png` | La stazione con il telaio di oggi, "All" scelto e il mouse sulla tinta azzurra: la tuta la mostra già azzurra, prima di pagare. Nella riga in basso a destra il nome della tinta, sotto il costo e quante ce ne sono. Le tinte che non bastano per tutti e sei i pezzi hanno il velo. Tre preset: uno pieno, uno salvato da un telaio senza braccia, uno vuoto. |
| `pesante.png` | La stessa schermata con il pesante già dipinto di rosso, "Secondary" premuto e il mouse sul bianco: l'anteprima lo mostra anche se le tinte non bastano, e la riga lo dice in rosso. Le gambe del pesante hanno anche il secondo colore. |
| `due-scelte.png` | Le due scelte per il proprietario, ingrandite: 1, il colore di partenza quando non c'è niente da dipingere; 2, le caselle di un preset per i pezzi che non tocca. |
| `tinte-telaio-di-oggi.png` | Il telaio di oggi nelle sedici tinte sul colore principale, con quello secondario del Rottame, nell'ordine della tavolozza. Pezzi integri, luce del gioco di giorno. |
| `tinte-pesante.png` | Lo stesso con il pesante. |

## Che cosa cambia rispetto alla schermata approvata il 27/11

- **La riga dei costi ha sempre due righe**: il nome da solo sopra, il conto sotto. Allora nome e costo stavano sulla stessa riga, e con i nomi delle tinte in altre lingue il testo non ci stava.
- **Sulla tavolozza non compare nessun riquadro di testo accanto al mouse.** Nell'anteprima di allora copriva metà tavolozza e le gambe della tuta, proprio ciò che cambia colore. Le stesse cose stanno nella riga dei costi.
- **"Max: N" al posto di "All: N"**, il pulsante che ripara fino al massimo. Il 18/12 il proprietario ha chiesto un nome diverso per uno dei due "All".
- **Il pesante** con una tinta in prova e le gambe a due colori: allora non c'era. Sul telaio di oggi le gambe hanno un colore solo.
- **Le scritte sono in inglese**, com'è tutta la mod dal 4/12.

## Domanda per il proprietario, e la sua risposta

Mandate al proprietario il 25 dicembre 2026 alle 06:17 UTC, con la domanda "1 A o B, 2 A o B".

1. **Il colore di partenza quando non c'è niente da dipingere** (la cella scelta, uno slot vuoto). A: il velo, come sulle tinte. B: resta acceso, ma il clic non fa niente. Consigliata la A.
2. **La casella di un pezzo che il preset non tocca.** A: tratteggiata, come la striscia di un preset vuoto. B: scura; accanto a una casella nera non si distingue. Consigliata la A.

**Risposta**: non ancora arrivata. Intanto si costruisce con la B in tutti e due i casi, cioè con i disegni approvati al loro posto e nient'altro. Passare alla A vuol dire disegnare due rettangoli in un caso e uno nell'altro, senza una texture nuova.

Sulle sedici tinte non c'è niente da scegliere: sono quelle di Minecraft. Da sapere, guardandole: il grigio è quasi uguale al colore secondario del Rottame; il nero nasconde le crepe dei pezzi rovinati; con il rosso e l'arancione le luci della tuta di giorno si leggono male.

## Come sono fatte

- **Lo sfondo** è lo scatto vero `docs/test-in-gioco/m4a-screenshot/1.21.1-neoforge-stazione-colori-suoi.png`, 960x540, interfaccia a scala 2. Sopra, i widget nuovi ritagliati dalla texture della stazione che è già nel gioco, alle posizioni di `tools/art/gui_layout.py`, e i testi con il carattere del gioco.
- **La tuta** è ridisegnata nella finestra dell'anteprima con la proiezione del gioco (`client/SuitPreview.java`) e con i colori veri: grigio della texture per tinta per luce della faccia. Lo stesso disegno, confrontato con gli scatti veri della stazione, è uguale su circa nove pixel dipinti su dieci o più, sui due telai (`docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/colori.md`, §3.2).
- **I fogli delle tinte** hanno la luce del gioco di giorno, di fronte e senza prospettiva.
- **La freccia del mouse** è disegnata a mano: negli scatti il puntatore non si vede.
- **Fuori dal repository**: gli script e le icone degli oggetti, che sono del gioco base.
- Nessun metadato: nelle PNG ci sono solo i blocchi IHDR, IDAT e IEND.
