# Anteprime dell'ingresso animato

25 dicembre 2026. Anteprime per il proprietario, prima di costruire la parte 4e "Animazioni". Un movimento è grafica: entra nel gioco solo con un suo sì esplicito, e il silenzio non vale come sì (`docs/memoria/regole.md`).

Non sono scatti del gioco: sono disegnate fuori, con i modelli, i colori e la luce veri (sotto, "Come sono fatte"). Quel giorno nel client vero questi movimenti non li aveva ancora visti nessuno; dalla parte 4e-2 la versione A è nel gioco (design M4 §23.13).

## I file

| File | Che cosa mostra |
|---|---|
| `telaio-di-oggi.mp4` | L'ingresso nel telaio di oggi: a sinistra la versione sobria (A), a destra la ricca (B); sopra da terra di tre quarti, sotto da davanti. Prima a velocità vera, poi rallentato tre volte. |
| `pesante.mp4` | Lo stesso con il pesante. |
| `telaio-di-oggi-a-meta.png`, `pesante-a-meta.png` | Un fotogramma con la B aperta. |

## I movimenti

La tuta compare chiusa al posto del telaio, si apre e si richiude addosso a chi è entrato. In tick (venti al secondo): "quanto (apre da-a, chiude da-a)".

| | Elmo su | Elmo indietro | Braccia in fuori | Braccia girate | Fine |
|---|---|---|---|---|---|
| Oggi, A | 2 px (0-3, 8-12) | fermo | 2,5 px (0-2, 8-10) | 12 gradi (2-4, 5-8) | 12 |
| Oggi, B | 4 px (0-3, 15-18) | 45 gradi (3-7, 9-15) | 3 px (0-3, 11-14) | 22 gradi (3-6, 7-11) | 18 |
| Pesante, A | fermo | 25 gradi (0-4, 7-12) | 1 px (0-2, 9-11) | 15 gradi (1-5, 5-9) | 12 |
| Pesante, B | fermo | 60 gradi (1-6, 10-18) | 2 px (0-3, 12-15) | 25 gradi (1-6, 7-12) | 18 |

- Aprire e raddrizzare seguono `t²(3−2t)`; l'ultima corsa di ogni pezzo segue `t²`, cioè accelera e sbatte (nel pesante anche l'elmo che torna avanti).
- L'elmo gira attorno a un asse da spalla a spalla: y 26 e z 6 oggi, y 26,5 e z 1 nel pesante. Le braccia girano attorno alla spalla (y 22, 5 px dal centro).
- Nel telaio di oggi si muovono solo le piastre delle braccia, nel pesante il braccio intero. Il perché, con i contatti misurati, è in `ricognizioni/2026-12-25-m4e/proposta.md`, §4. I px sono quelli del modello della tuta.

## Che cosa c'è da sapere guardandole

- **Chi entra in prima persona non vede la sua apertura**: vede le mani che scendono e il braccio della tuta che sale, e sente un colpo di chiusura. L'apertura la vedono gli altri, e chi entra se guarda da fuori.
- **Il pilota del pesante non si vede mai**, nemmeno con l'elmo indietro: senza una geometria nuova lì non c'è nulla da scoprire.
- **La B di oggi**, se chi è dentro gira molto la testa mentre si apre, entra con uno spigolo dell'elmo nello spallaccio (al più 4,4 px).
- Mentre la tuta si apre ci si può muovere e colpire come sempre.

## Domanda per il proprietario, e la sua risposta

Mandate il 25 dicembre 2026 alle 11:35 UTC. Le domande: il telaio di oggi A o B; il pesante A o B; se anche l'uscita deve muoversi. Consigliate: B e B, e l'uscita dopo, se avanza tempo.

**Risposta, 27 dicembre 2026: "A".** La domanda era una per i due telai, quindi vale per tutti e due: nel gioco entrano i numeri delle righe "Oggi, A" e "Pesante, A", e nessun altro. Sull'uscita non ha detto niente: non si muove.

## Come sono fatte

Con il disegnatore di `tools/client/suit_reference.py`, che rifà la tuta come la mostra il gioco, spostando e girando le facce dei pezzi secondo la tabella qui sopra. La faccia del pilota è inventata: nel gioco ci sarà quella del giocatore.
