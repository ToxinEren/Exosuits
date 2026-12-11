# Anteprime dell'exoframe pesante con la cella della schiena accesa

11 dicembre 2026. Anteprime per il proprietario: la grafica del pesante entra nel gioco solo dopo un suo sì esplicito a queste immagini, e il silenzio non vale come sì (`docs/memoria/regole.md`). La base è la ricognizione `docs/superpowers/specs/ricognizioni/2026-12-10-pesante.md` (§4.2 la cella, §4.4 le anteprime, §5.10 luci, cella e occhi).

Il pesante è com'è nel pacchetto, con la sagoma del suo modello (decisione del 27/11). L'unica aggiunta è il nucleo di redstone che mancava: la cella della schiena accesa di rosso (`CELLA_ROSSA = True`). Un nucleo anche sul petto ci sarà solo se lo chiedi.

## Le immagini

| File | Che cosa mostra |
|---|---|
| `armato.png` | Il pesante armato (telaio e sei pezzi integri, stato 0) con l'aspetto del pacchetto e la cella accesa: fronte, retro, lato destro, tre quarti. Il pilota non si disegna: con tutti i pezzi montati è nascosto, sia con la regola di oggi (`client/PilotPose.java`) sia con quella del pacchetto (§5.2). |
| `telaio-nudo.png` | Il telaio nudo, nelle stesse quattro viste. Il pilota, sollevato di 36 px e senza gambe, si vede dalla finestra davanti. Da dietro, la cella accesa. |
| `accanto.png` | Alla stessa scala, da davanti, da sinistra: il pesante (S 3), il telaio di oggi con i pezzi Rottame (S 1,65), un giocatore in piedi (S 1, con le gambe) e una porta 1x2. Sopra armati; sotto i telai nudi con il pilota: +36 px nel pesante, +15,6 px nel telaio di oggi. |
| `retro-al-buio.png` | Al buio: il retro dell'armato e del telaio nudo (la cella dietro le lamelle) e il fronte dell'armato (gli occhi bianco-azzurri, com'è nel pacchetto). |
| `cella-da-vicino.png` | La schiena da vicino: da dietro alla luce e al buio, dal basso come la vede un giocatore in piedi dietro la tuta, e il telaio nudo da dietro. |
| `colori.png` | Tre quarti: a sinistra l'aspetto del pacchetto (acciaio), a destra gli stessi file con i colori del Rottame (`client/TierPalette.java`). |
| `foglio-di-contatto.png` | Tutte le immagini insieme, rimpicciolite. |

## Scale

- Pesante, S 3: alto 4,92 blocchi armato (28 px del modello), 4,70 nudo (26,75 px), largo 3,34 con le braccia. Pilota sollevato di 36 px (2,11 blocchi), senza gambe.
- Telaio di oggi, S 1,65: alto 3,09 armato, 3,02 nudo, largo 2,61. Pilota sollevato di 15,6 px (0,91 blocchi), senza gambe.
- Giocatore: il manichino del visore, 32 px, disegnato a 15/16 come nel gioco (1,88 blocchi).
- Porta: vano libero di 1 x 2 blocchi, con stipiti e architrave.
- Pavimento a quadrati di un blocco.
- La cella: una faccia di 3,5 x 1,5 px del modello, cioè 0,62 x 0,26 blocchi a S 3. Davanti ha sei lamelle che ne coprono il 43% guardando dritto da dietro. Nell'atlante sono 14x6 texel a 1024 (7x3 a 512). La cella del telaio di oggi è 0,53 x 0,92 blocchi, circa tre volte l'area, senza nulla davanti.
- Camera ortografica, senza prospettiva. Tutte le viste intere (armato, telaio nudo, accanto, al buio, colori) hanno la stessa scala, un blocco ogni 189 pixel circa nelle immagini a grandezza piena, e la camera 9 gradi sopra l'orizzonte: le grandezze si confrontano anche fra un'immagine e l'altra. Le viste da vicino hanno un blocco ogni 322 pixel circa, con la camera all'altezza della cella oppure dal basso, 25 gradi sotto l'orizzonte: da lì guardano la cella (circa 3,2 blocchi da terra) gli occhi di un giocatore in piedi (1,62 blocchi) a 3,5 blocchi di distanza.

## Come sono fatte

- **Il visore della mod**, `tools/art/preview/shot.js` con `scene.html`, con viste a piacere (`--jobs`). I file del visore non sono stati toccati. Le didascalie e il foglio di contatto sono fatti con `convert` e `montage`.
- **I file del pacchetto** (con il prefisso `pacchetto:`, come nella ricognizione): la geometria `pacchetto:exoframe-pesante-completo.geo.json` (armato: le ossa dei pezzi dello stato 0; nudo: nessun pezzo; mai le decalcomanie, come nel gioco), l'atlante `pacchetto:exoframe-pesante.png` e la maschera luminosa `pacchetto:exoframe-pesante_glowmask.png`. L'atlante è a 1024x1024, com'è nel pacchetto; a 512 (§5.9) la cella sarebbe di 7x3 texel.
- **La cella.** Uno script proprio ha ridipinto la faccia dietro del cubo della cella (osso `frameBody`, UV (357, 25), 14x6 texel) con i colori di `CELLA_ROSSA`: (150 + 100t, 18 + 62t, 12 + 26t), con t fatto di una parte casuale e di una sfumatura più chiara al centro. Ha marcato gli stessi 84 texel nella maschera, con gli stessi colori: i texel accesi passano da 44 a 128.
  - Il generatore del pacchetto non è stato eseguito. La parte casuale viene dallo script, con un seme fisso, quindi i singoli texel non sono quelli che darebbe il generatore. Seguono la formula di §4.2: qui t va da 0,10 a 0,93 e il rosso da 160 a 243.
  - Nient'altro è cambiato nell'atlante e nella maschera. La maschera rispetta ancora le regole di `GlowMaskTest`.
- **Aspetto del pacchetto.** Il visore tinge le ossa `_p1` e `_p2` come fa il renderer, con le tinte acciaio del pacchetto: `p1` #ADABA6 e `p2` #B8B5B0, cioè (0,68 0,67 0,65) e (0,72 0,71 0,69). L'atlante acciaio del pacchetto è proprio l'atlante neutro moltiplicato per queste tinte nelle ossa `_p1`/`_p2`, a meno degli arrotondamenti, e uguale altrove: controllato texel per texel.
- **Colori del Rottame**: #8A6F52 e #4A4F55, da `client/TierPalette.java` (percorsi Java relativi al package della mod, come nella ricognizione). Sono anche le tinte dell'anteprima rottame del pacchetto.
- **Al buio**: una copia dell'atlante con i colori moltiplicati per 0,22 (alfa invariato), la maschera luminosa come emissiva, come fa il visore, e sfondo e pavimento scuri. Il visore ha una luce di contorno fissa, quindi è una notte e non il nero.
- **Il telaio di oggi**: i file della mod (`geo/exoframe.geo.json`, `textures/entity/exoframe.png` e la sua maschera, sotto `src/main/resources/assets/redstone_exoframes/`), così come sono al commit `2f810c5`, con i pezzi Rottame nello stato 0.
- **Piloti**: il manichino a tinte piatte del visore, nessuna texture del gioco.
- **Fuori dal repository**: lo script, l'atlante e la maschera ridipinti, la copia scura, il pacchetto e tutti i suoi file. Nessuna immagine usa materiale escluso del pacchetto.
- Metadati tolti: nelle PNG ci sono solo i blocchi IHDR, IDAT e IEND.

## Le luci nelle immagini

- Alla luce il visore somma la maschera alla luce della scena. Lì gli occhi arrivano al bianco pieno e la cella è più chiara dei suoi texel, con il rosso fino a 255.
- Al buio i colori sono quelli dei texel: gli occhi (227, 242, 255) per texel di (225, 240, 255), la cella con il rosso fino a 245. Per il colore degli occhi e della cella valgono quindi le viste al buio.
- Nelle viste intere dell'armato la camera guarda 9 gradi dall'alto. Il bordo della corazza sopra la cella sporge 1,25 px più indietro e ne copre circa un ottavo dell'altezza (stima). La grandezza si giudica meglio in `cella-da-vicino.png`, dritto da dietro o dal basso.

## Domande per il proprietario

1. **La cella basta così, o la vuoi più grande?** Oggi è 0,62 x 0,26 blocchi, dietro sei lamelle (`cella-da-vicino.png`, `retro-al-buio.png`). Quella del telaio di oggi ha circa tre volte l'area.
2. **Gli occhi restano bianco-azzurri?** Sono le uniche luci di quel colore: le altre luci della mod sono rosse e verde scuro (`retro-al-buio.png`, a destra).
3. **L'aspetto resta quello del pacchetto?** Forma, atlante e tinte acciaio sono quelli del pacchetto: è cambiata solo la cella. Nel gioco le zone `p1`/`p2` dei pezzi prendono i colori del pezzo. Senza vernice sono quelli del Rottame (`colori.png`, a destra).
