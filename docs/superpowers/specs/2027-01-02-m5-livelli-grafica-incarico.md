# I livelli 2 e 3, e la grafica che manca all'alpha: incarico per chi fa modelli e texture

Milestone 5. Il proprietario ha deciso il 2/1/2027 che i livelli 2-5 hanno **piastre nuove**, non solo colori diversi. Questo documento è l'incarico per ciò che serve all'alpha: basta da solo, e dove dice "misurato" il numero viene dai file del repository. I livelli 4 e 5 avranno il loro, più avanti.

La costruzione nel gioco la fa chi coordina la mod. Nel repository la sessione di design non scrive nulla: consegna pacchetti (§10).

## 1. Che cosa serve, in quest'ordine

| | Che cosa | Consegna |
|---|---|---|
| A | **Livello 2, Industriale**: i sei pezzi per i due telai, quattro icone | `exoframe-livello-industriale-1.zip` |
| B | **Livello 3, Corazzata**: lo stesso | `exoframe-livello-corazzata-1.zip` |
| C | **Icone definitive** al posto dei segnaposto: 12 disegni e le 5 facce del caricatore (§8) | `exoframe-icone-1.zip` |
| D | **Decalcomanie**: solo un'anteprima di posto e grandezza (§9) | insieme ad A |

Un pezzo è elmo, torso, braccio destro o sinistro, gamba destra o sinistra. Lo stesso oggetto va su tutti e due i telai, e la forma la dà il telaio: quindi ogni livello si disegna due volte. **Su una tuta i livelli si mescolano**: un elmo Corazzata con un torso Industriale e gambe Rottame è normale.

## 2. Da dove partire

Il repository è pubblico: `https://github.com/ToxinEren/exosuits`, ramo `m5-moduli`.

- Le geometrie, in `src/main/resources/assets/redstone_exoframes/geo/`: `exoframe.geo.json` (telaio di oggi) ed `exoframe_heavy.geo.json` (pesante, già con la mano nuova). Le ossa `frame*` sono il telaio nudo, che resta com'è; le `piece*` sono i pezzi Rottame, il modello da seguire.
- I moduli, `exoframe_modules.geo.json` ed `exoframe_heavy_modules.geo.json`: stanno sopra i pezzi, di qualunque livello.
- Le texture e le maschere delle luci, in `textures/entity/`; le icone di oggi, in `textures/item/`.
- `docs/arte/README.md`: la direzione artistica, come sono fatti i pezzi Rottame e i loro quattro stati.
- `tools/art/`: i generatori dei due telai, con i loro controlli, se fanno comodo.

**Coordinate**: y in su, z negativa davanti, x negativa a destra di chi indossa. Un'unità vale 0,097 blocchi nel telaio di oggi e 0,176 nel pesante.

## 3. Che cosa devono raccontare

Tre tute della stessa officina, ognuna un passo avanti. Queste sono proposte: l'aspetto lo sceglie il proprietario sulle anteprime.

| | Rottame (c'è già) | Industriale | Corazzata |
|---|---|---|---|
| Di che cosa è fatto | ferro e rame di recupero | ferro e redstone | diamante |
| Nel gioco | pari al ferro | pari al diamante, scava più svelto | ancora di più, resiste ai proiettili |
| Le piastre | toppe, pezzi spaiati, rattoppi | lavorate a macchina: piane, squadrate, rivetti in fila, saldature dritte | le più spesse: più strati, bordi smussati a gradini, feritoie strette |
| I segni suoi | ruggine, bulloni a vista | condotti di redstone incassati, griglie, prese d'aria | bordi e inserti di diamante, rinforzi agli spigoli |
| Colori predefiniti, primario e secondario | `8A6F52`, `4A4F55` | acciaio chiaro e grafite, per esempio `8E9499`, `3B3F45` | acciaio blu scuro e quasi nero, per esempio `4F5B66`, `2A2E34` |

- **Si riconoscono dalla forma, non dal colore.** Il giocatore dipinge piastre primarie e secondarie con sedici tinte: due tute di livello diverso dello stesso blu si devono distinguere a colpo d'occhio, anche da lontano.
- **Da lasciare ai livelli dopo**: il nero con le crepe di lava (Netherite, 4) e i toni viola e chiari dell'End (Prototipo, 5).
- **Forme nostre**: niente di riconoscibile da film, giochi o altre mod, e nessuna scritta.

## 4. La forma: stessa sagoma, piastre nuove

La sagoma resta quella del Rottame, perché da lei dipendono i moduli, il braccio in prima persona, l'anteprima della stazione e il pilota dentro.

**Ogni pezzo sta nella scatola di quello Rottame** (misurata, in unità; la sinistra è lo specchio):

| Pezzo | Telaio di oggi: x, y, z | Cubi | Pesante: x, y, z | Cubi |
|---|---|---|---|---|
| Elmo | −5,25/5,25; 23,25/32; −6/4,75 | 13 | −1,75/1,75; 24,25/28; −3/1 | 53 |
| Torso, con gli spallacci | −13,5/13,5; 8,75/31; −8,5/9,5 | 57 | −6,75/6,75; 13/25,31; −5/4,75 | 98 |
| Braccio destro | −13,5/−7; 9,25/23; −5,5/5,25 | 8 | −9,5/−4,75; 12,75/23,25; −2,75/2,5 | 31 |
| Gamba destra | −6,25/−0,5; 0/11,75; −6,75/5 | 77 | −5,5/−1; 0/15; −5/3,75 | 52 |

In tutto al massimo i cubi del Rottame: 240 per stato nel telaio di oggi, 317 nel pesante. Si possono spostare da un pezzo all'altro.

**Dove poggia un modulo, la superficie del pezzo sta dove sta quella del Rottame**, entro 0,25 unità: più indietro il modulo resta staccato, più avanti ci affonda.

| Modulo | Telaio di oggi | Pesante |
|---|---|---|
| Visore, la lente accesa | `\|x\|` ≤ 3, y 26,25-27,5, z −5,75/−5,5 | `\|x\|` ≤ 1,5, y 25,25-26, z −2,5/−2,25 |
| Jetpack | `\|x\|` ≤ 7,5, y 14,25-27,25, z da 9 in dietro | `\|x\|` ≤ 5,25, y 16-24,5, z da 3,75 in dietro |
| Custodia della lama | `\|x\|` da 13 in fuori, y 10-17,5, `\|z\|` ≤ 1,25 | `\|x\|` da 9 in fuori, y 11,25-17,75, `\|z\|` ≤ 1 |
| Onda d'urto | `\|x\|` 1-7,75, y 1-5,75, z 0,5-7,25 | `\|x\|` 2,25-4,5, y 1,5-6,75, z 1,75-4,5 |
| Servomotori | `\|x\|` da 5,75 in fuori, y 2,75-6,75, z −4,5/0 | `\|x\|` da 5,25 in fuori, y 6,75-9,75, z −2,5/1,5 |

**Ciò che non si sposta**

- **La fessura dell'elmo di oggi e gli occhi rossi del pesante** restano al loro posto: il visore notturno ci si accende sopra, in verde. Gli occhi rossi piacciono al proprietario. Nessuna piastra davanti alla lente, salvo sbarre sottili come quelle di oggi.
- **Le gambe di oggi dal ginocchio in giù**: la forma l'ha voluta il proprietario. Per questi due livelli si tiene, e cambiano superficie e dettagli; se sembra meglio cambiarla, farla vedere a parte nelle anteprime.
- **La cella e la griglia accese** sulla schiena restano visibili da dietro: nel telaio di oggi `|x|` ≤ 3, y 15,25-25,25; nel pesante `|x|` ≤ 1,75, y 17,5-19.
- **Il pilota sotto.** Il gioco non disegna la parte del pilota che un pezzo copre: nel telaio di oggi la testa con l'elmo, il busto con il torso, le braccia con il braccio e il torso insieme; nel pesante tutto con il torso. Quindi niente aperture dove il Rottame è chiuso: dietro non ci sarebbe nessuno.

## 5. Colore, usura, luci

**Regioni.** Ogni pezzo ha tre ossa per stato:

- `_p1`, primaria, e `_p2`, secondaria: texture in grigio chiaro, il gioco le moltiplica per il colore del pezzo. L'usura lì può solo schiarire o scurire;
- `_n`, neutra, con i colori finali: vetri, griglie, metallo nudo, condotti, diamante. Non si dipinge, quindi **è qui che il livello si riconosce sempre**.

Nel telaio di oggi **le gambe non hanno regione secondaria**: l'osso `_p2` c'è, vuoto. Nel pesante sì.

**Quattro stati**: 0 integro, 1 danneggiato, 2 critico, 3 rotto. Le scatole sono le stesse, cambia solo la pittura, e ogni segno nasce nello stesso punto e cresce. La luminosità media dei sei pezzi rispetto all'integro (pesata sull'area delle facce, senza le luci, con i colori predefiniti) resta quella del Rottame, entro 0,05, perché i moduli si scuriscono con quei numeri: **0,77, 0,56 e 0,31** nel telaio di oggi, **0,80, 0,59 e 0,45** nel pesante.

**Luci.** Una maschera grande come la texture: dove il texel è acceso ha lo stesso colore della texture e trasparenza 255, altrove è trasparente. Si dipingono sempre accese: senza energia le spegne il gioco. Il rosso è dell'energia, il verde del visore; il celeste del diamante è un materiale, non una luce. Le luci si spengono a poco a poco con l'usura, come nel Rottame.

**Stile.** Telaio di oggi: solo scatole dritte, griglia di 0,25 unità, 2 texel per unità. Pesante: scatole anche inclinate, su un asse solo, 4 texel per unità. Pixel netti, nessuna sfumatura morbida. Trasparenza solo 0 o 255.

## 6. I file

Un livello ha file suoi, con dentro solo i pezzi. Quelli delle due tute e dei moduli sono approvati e non cambiano di un byte.

| Livello | Telaio di oggi, 512 x 512 | Pesante, 1024 x 1024 |
|---|---|---|
| 2 | `exoframe_industrial.geo.json`, `.png`, `_glowmask.png` | `exoframe_heavy_industrial.geo.json`, `.png`, `_glowmask.png` |
| 3 | `exoframe_armored.geo.json`, `.png`, `_glowmask.png` | `exoframe_heavy_armored.geo.json`, `.png`, `_glowmask.png` |

Formato delle geometrie di oggi: `format_version` 1.12.0, una geometria per file (`geometry.` e il nome del file), UV per faccia. Un cubo ha solo `origin`, `size`, `uv` e, nel pesante, `pivot` e `rotation`: niente `inflate`, `mirror` o maglie. PNG a 8 bit RGBA.

**Le ossa: 80, con i nomi e i perni del Rottame**, senza il livello nel nome:

- le sei ossa della tuta, vuote: `armorHead`, `armorBody`, `armorRightArm`, `armorLeftArm`, `armorRightLeg`, `armorLeftLeg`;
- sotto di loro `piece<Slot>_s<0-3>_<p1|p2|n>`, con `<Slot>` fra `Helmet`, `Torso`, `RightArm`, `LeftArm`, `RightLeg`, `LeftLeg`: 72, anche vuote;
- `pieceTorso_decal` e `pieceLeftArm_decal`, le decalcomanie (§9).

Serve un osso in più, per esempio per una parte che si muove? Si può, ma va detto nel `LEGGIMI`: gli strumenti del repository hanno l'elenco dei nomi.

## 7. Le icone dei pezzi

Quattro per livello, 16 x 16: `industrial_helmet.png`, `industrial_torso.png`, `industrial_arm.png`, `industrial_leg.png`, e le quattro `armored_*`. Il braccio e la gamba valgono per destra e sinistra. Con le quattro del Rottame (§8) fanno una famiglia: stessa inquadratura, e il livello si capisce anche senza colore, su fondo chiaro e scuro.

## 8. Le icone definitive

Oggi queste sono segnaposto, disegnati da uno script (`tools/gen_placeholders.py`). Stessi nomi e stesse misure, così entrano al loro posto.

| File | Che cos'è |
|---|---|
| `scrap_helmet`, `scrap_torso`, `scrap_arm`, `scrap_leg` | i pezzi Rottame |
| `exoframe`, `heavy_exoframe` | i due telai come oggetti: si devono distinguere |
| `redstone_cell` | la cella d'energia |
| `exoframe_helmet`, `exoframe_torso`, `exoframe_legs`, `exoframe_boots` | ciò che si vede negli slot dell'armatura mentre si indossa la tuta: non sono pezzi |
| `icon.png`, 64 x 64 | l'icona della mod; lo stesso disegno anche a 512 x 512, per le pagine di pubblicazione |
| `charger_top`, `charger_side`, `charger_front`, `charger_front_cell`, `charger_front_lit` | il caricatore, un blocco: il davanti vuoto, con la cella, con la cella che si carica. Opache, con i bordi che si accostano |

Le altre (stazione, schermate, HUD, kit di riparazione, moduli) sono già definitive.

## 9. Le decalcomanie

Il disegno è quello dello stendardo del giocatore, quindi non c'è nulla da dipingere. Serve un'**anteprima** con uno stendardo inventato, sui due telai, nei posti che ci sono già:

| | Petto, davanti | Braccio sinistro, di fuori |
|---|---|---|
| Telaio di oggi | 3,5 x 3,5 a x −4,5/−1, y 18,75/22,25 | 3,5 x 3,5 a y 19,25/22,75, z −1,75/1,75 |
| Pesante | 2 x 2 a x −2,5/−0,5, y 20,25/22,25 | 2,25 x 2,25 a y 20,25/22,5, z −1,5/0,75 |

Uno stendardo è alto il doppio di quanto è largo: far vedere i due modi, intero e stretto nel quadrato, oppure ritagliato. Se in quel posto si legge male, proporne uno migliore. I pezzi nuovi portano le stesse due ossa, nello stesso posto, 0,25 unità sopra la loro piastra.

## 10. I controlli, le anteprime e la consegna

**Lo script di controllo** si ferma se:

1. un cubo sta fuori dalla griglia o dalla scatola di §4, i cubi sono troppi, o un nome, un perno o un genitore non torna con §6;
2. una faccia è complanare e sovrapposta con una del telaio, di un modulo o di un pezzo vicino **di qualunque livello**, Rottame compreso: servono almeno 0,1 unità;
3. alle giunture (collo, ascelle, anche) un pezzo entra nel telaio o in un altro pezzo più di quanto fa il Rottame, da fermo, con braccia e gambe da −60 a +60 gradi, e con la tuta aperta. Nel telaio di oggi, aprendosi, l'elmo sale di 2 unità e le piastre delle braccia vanno in fuori di 2,5 e girano di 12 gradi; nel pesante l'elmo si inclina indietro di 25 gradi, le braccia vanno in fuori di 1 e girano di 15;
4. **i controlli dei moduli, rifatti con i pezzi nuovi al posto del Rottame, non passano**;
5. il visore, la cella, la griglia o gli occhi di §4 sono coperti;
6. i quattro stati non hanno le stesse scatole, la luminosità esce dai numeri di §5, o una regione colorata ha un texel che non è grigio;
7. un texel della maschera ha un colore diverso dalla texture, una trasparenza non è 0 o 255, due facce usano la stessa zona con disegni diversi, o destra e sinistra non sono specchiate.

Python 3 con la sola `numpy`; due corse danno file identici; ogni numero casuale viene dal nome della scatola e non dall'ordine. Alla consegna chi coordina rifà i controlli con strumenti suoi e prova tutto nel gioco vero sulle quattro varianti.

**Prima le anteprime, al proprietario**: nel gioco entra solo la grafica a cui ha detto sì.

- per ogni livello e telaio, la tuta intera davanti e dietro di tre quarti, con e senza i cinque moduli;
- i quattro stati d'usura;
- **i tre livelli in fila dipinti dello stesso colore**, grandi e piccoli, e una tuta mista;
- le icone a grandezza vera e ingrandite, su fondo chiaro e scuro.

**Poi il pacchetto**, uno zip con `modelli/`, `texture/`, `icone/`, `strumenti/`, `anteprime/` e un `LEGGIMI.md` con i due colori predefiniti, le misure, le ossa in più e le impronte SHA-256. Va nella cartella `exosuits` del Drive del proprietario. Il livello 2 si consegna da solo, appena è approvato.

**Nel pacchetto niente di altri**: il repository è pubblico. Immagini di riferimento, tavole e modelli di terzi restano fuori, e con loro i nomi, anche nei commenti e nei nomi dei file. Nomi di ossa, file e variabili in inglese, commenti e `LEGGIMI` in italiano.
