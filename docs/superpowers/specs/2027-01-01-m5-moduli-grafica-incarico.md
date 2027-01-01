# I cinque moduli sulla tuta: incarico per chi fa modelli e texture

Milestone 5, prima parte. Il proprietario ha deciso l'1/1/2027 che i cinque moduli si vedono tutti sulla tuta, sui due telai, e che modelli e texture li costruisce la sessione di design. Questo documento è l'incarico: basta da solo, e dove dice "misurato" il numero viene dai file del repository.

**Consegnato l'1 gennaio, la sera**, e approvato dal proprietario. Dove il pacchetto è diverso da questo incarico per sua decisione (visore integrato nell'elmo, lama più corta, onda d'urto del pesante nel tallone) vale il pacchetto: progetto dei moduli, §2 e §15.4.

La costruzione nel gioco (oggetti, regole, tasti, disegno, suoni, particelle) la fa chi coordina la mod. Nel repository la sessione di design non scrive nulla: consegna un pacchetto (§9).

## 1. Che cosa serve

Dieci modelli, cinque per telaio, più cinque icone.

| Modulo | Che cosa fa nel gioco | Su che pezzo |
|---|---|---|
| Jetpack | tenendo premuto il salto in aria si sale, al massimo quattro secondi | torso |
| Onda d'urto | atterrando da più di 6 blocchi ferisce e spinge via chi sta intorno | le due gambe, sempre insieme |
| Visore notturno | si vede al buio, acceso e spento con un tasto | elmo |
| Lama idraulica | 6 danni in più a ogni colpo | un braccio, destro o sinistro |
| Servomotori | si cammina più svelti, sempre accesi | le due gambe |

Un pezzo può avere più moduli: con i livelli più alti onda d'urto e servomotori stanno **sulla stessa gamba**, quindi non si devono toccare fra loro. Un modulo si vede solo se il suo pezzo è montato.

## 2. Da dove partire

Il repository è pubblico: `https://github.com/ToxinEren/exosuits`, ramo `main`. Servono questi file:

- le due geometrie, in `src/main/resources/assets/redstone_exoframes/geo/`: `exoframe.geo.json` (il telaio di oggi, quasi 3 blocchi) ed `exoframe_heavy.geo.json` (il pesante, quasi 5). Le ossa `frame*` sono il telaio nudo, `piece*_s0_*` i pezzi integri; `_s1_`, `_s2_` e `_s3_` sono le stesse scatole più rovinate;
- le texture e le maschere delle luci, in `textures/entity/`; le icone di oggi, in `textures/item/`;
- la direzione artistica, `docs/arte/README.md`, e le anteprime dei due telai: `docs/arte/anteprime/rottame-v6/` e `docs/superpowers/specs/anteprime/2026-12-24-m4p3/`;
- gli strumenti, se fanno comodo: `tools/art/preview/` disegna le tute, `tools/art/README.md` dice come si generano.

**Coordinate**, le stesse delle due geometrie: y in su, **z negativa davanti**, x negativa a destra di chi indossa. Un'unità vale 0,097 blocchi nel telaio di oggi e 0,176 nel pesante.

## 3. Lo stile

Industriale pesante, come le due tute: scatole rivettate, pistoni, tubi, mozzi d'ottone, griglie. I moduli devono sembrare macchine aggiunte alla tuta in officina, della stessa famiglia fra loro.

- **Colori**: acciaio scuro, acciaio chiaro, ottone, rame. Non il bronzo delle piastre: quello cambia con la vernice del giocatore, i moduli no.
- **Forme nostre.** Nessuna forma, simbolo o scritta riconoscibile di film, giochi o altre mod. Per esempio, niente visore con tre lenti a triangolo.
- **Telaio di oggi**: solo scatole dritte, sulla griglia di 0,25 unità; 2 texel per unità. **Pesante**: scatole anche inclinate, su un asse solo; 4 texel per unità. Pixel netti, nessuna sfumatura morbida.

## 4. I posti

Misurati: sono liberi da fermi e mentre braccia e gambe oscillano di 60 gradi avanti e indietro. Dentro ogni posto la forma è libera. Un posto migliore va bene, se passa i controlli di §8. `|x|` vuol dire sui due lati, a specchio.

**Telaio di oggi**

| Modulo | Posto (unità) | Che cosa rispettare |
|---|---|---|
| Jetpack | due propulsori sulle colonne ai lati della cella: `\|x\|` 3,25-6,25, y 14-27, z 10-15; un collegamento sopra, y 25,5-28. Da y 23 in su si può arrivare a `\|x\|` 10 | la cella accesa resta visibile da dietro: libero il riquadro `\|x\|` ≤ 3, y 15,25-25,25. Sotto y 23 e oltre `\|x\|` 6,5 passano le braccia, sotto y 13 i piedi: lì solo la fiamma |
| Onda d'urto | dietro il tallone: `\|x\|` 1-5,5, y 0,25-2,75, z 5,25-7,5; fianco esterno, metà dietro: `\|x\|` 6,25-8, y 0,25-5,75, z 0,5-4 | il davanti dello stinco è un disegno voluto dal proprietario: non si copre. Dietro, sopra y 3, non c'è posto |
| Servomotori | fianco esterno, metà davanti: `\|x\|` 6,25-8, y 2,5-6,75, z −4,5-0 | al ginocchio e alla coscia (y 7-13) restano 0,25-0,5 unità: solo un disco piatto, se serve |
| Visore notturno | davanti all'elmo, stretto come la sua fessura: `\|x\|` ≤ 3,5, z da −6,25 a −7,75; abbassato a y 25,5-29, alzato a y 28-31; cerniere ai lati dell'elmo, spesse al massimo 0,5 | la fessura sta a y 26,25-27,5. Più largo o più sporgente entra negli spallacci quando la testa si gira |
| Lama | custodia sul fianco esterno dell'avambraccio: `\|x\|` 13,5-15,25, y 9,5-18,5, z −2,5-2,5; la lama esce verso il basso, fino a y 1 | il davanti della mano è dell'oggetto impugnato |

**Pesante**

| Modulo | Posto (unità) | Che cosa rispettare |
|---|---|---|
| Jetpack | due propulsori: `\|x\|` 2-5,5, y 16-25, z 5-9,5; collegamento a y 21-25 | la griglia accesa resta visibile da dietro: libero `\|x\|` ≤ 1,75, y 17,5-19 |
| Onda d'urto | dietro il polpaccio: `\|x\|` 1,25-5, y 1-7, z 2,5-5 | i pistoni esterni che ci sono già: `\|x\|` 5,5-6,25, y 1-7,5 |
| Servomotori | fuori dal ginocchio, sul mozzo d'ottone: `\|x\|` 6,25-7,75, y 6,5-9,75, z −2,5-1,5 | sopra y 10 passano le braccia |
| Visore notturno | davanti all'elmo: `\|x\|` ≤ 2,25, z da −3,25 a −4; abbassato a y 25-26,5, alzato a y 26,5-28,25 | **gli occhi rossi** (y 25,25-26) piacciono al proprietario: con il visore spento si devono vedere; acceso, la lente li può coprire |
| Lama | custodia fuori dall'avambraccio: `\|x\|` 9,75-11,25, y 11-17,75, z −1,75-1,75; la lama esce fino a y 1,5 | |

Quando si entra, la tuta si apre per mezzo secondo e i moduli si muovono con il loro pezzo: nel telaio di oggi l'elmo sale di 2 unità, le piastre delle braccia vanno in fuori di 2,5 e girano di 12 gradi; nel pesante l'elmo si inclina indietro di 25 gradi, le braccia vanno in fuori di 1 e girano di 15. Torso e gambe stanno fermi. Anche così i moduli non devono entrare in altro.

**In prima persona**, a mano vuota, chi gioca vede il proprio avambraccio con la custodia e la lama: vanno rifinite da ogni lato, anche verso il corpo.

## 5. Che cosa si muove e che cosa si accende

Il movimento lo fa il codice della mod: nel modello serve solo che **ogni parte che si muove, o che si accende da sola, sia un osso a parte**, con il perno nel punto attorno a cui gira o da cui parte. Nel pacchetto le parti stanno a riposo; quanto si muovono lo dice il `LEGGIMI` (asse, unità o gradi).

| Modulo | Osso a parte | A riposo | In uso |
|---|---|---|---|
| Jetpack | la fiamma, una per propulsore, perno al centro dell'ugello | non si vede | si vede, e si allunga e si accorcia dal perno |
| Onda d'urto | i martelli | su | scendono di circa 1 unità |
| Visore notturno | la visiera con la lente, perno sulla cerniera | alzata sulla fronte, spenta | abbassata, lente verde accesa |
| Lama | la lama: un segmento nel telaio di oggi, **due nel pesante**, dove la corsa (9,5) è più lunga della custodia (6,75) | tutta dentro la custodia | fuori; ogni segmento resta infilato di almeno 0,5 unità in quello prima |
| Servomotori | il disco o il tamburo, perno al centro, asse x | fermo | gira con il passo: gli angoli restano nello spazio libero |

**Le luci** passano da una maschera grande come la texture: dove il texel è acceso la maschera ha **lo stesso colore** della texture e trasparenza 255, altrove è del tutto trasparente. Il gioco ridisegna quei texel a piena luce, o scuri quando la parte è spenta: quindi si dipingono sempre accesi. Il rosso è dell'energia della tuta; il visore è verde. Lente e fiamme nel gioco si vedono a colore pieno da ogni lato, le altre luci ombreggiate come quelle della tuta.

**Niente semitrasparenze**, nemmeno nelle fiamme: trasparenza solo 0 o 255. Le fiamme sono scatole annidate, dal giallo chiaro al centro all'arancio fuori, tutte accese. Fumo e scintille li aggiunge il gioco.

**Usura**: una versione sola, integra. Quando il pezzo si rovina il modulo lo scurisce il codice; quando si rompe, si spegne.

## 6. I file

Geometrie, texture e maschere **a parte**: quelle delle due tute sono approvate e non cambiano di un byte.

- `exoframe_modules.geo.json`, `exoframe_modules.png`, `exoframe_modules_glowmask.png` (256 x 256);
- `exoframe_heavy_modules.geo.json`, `exoframe_heavy_modules.png`, `exoframe_heavy_modules_glowmask.png` (512 x 512);
- `module_jetpack.png`, `module_shockwave.png`, `module_night_vision.png`, `module_hydraulic_blade.png`, `module_servos.png`, le icone.

Il formato è quello delle due geometrie di oggi: `format_version` 1.12.0, una geometria per file (`geometry.exoframe_modules`, `geometry.exoframe_heavy_modules`), UV per faccia. Un cubo ha solo `origin`, `size`, `uv` e, nel pesante, `pivot` e `rotation`: niente `inflate`, `mirror` o maglie. PNG a 8 bit RGBA.

**Le ossa.** In ogni file ci sono le sei ossa della tuta, vuote, con nome e perno uguali ai suoi: `armorHead`, `armorBody`, `armorRightArm`, `armorLeftArm`, `armorRightLeg`, `armorLeftLeg`. Sotto:

| Osso | Genitore | Ossa a parte sotto di lui |
|---|---|---|
| `moduleJetpack` | `armorBody` | `moduleJetpack_flameRight`, `moduleJetpack_flameLeft` |
| `moduleShockwaveRight`, `moduleShockwaveLeft` | le gambe | `…_ram` |
| `moduleNightVision` | `armorHead` | `moduleNightVision_visor` |
| `moduleBladeRight`, `moduleBladeLeft` | le braccia | `…_edge`; nel pesante anche `…_edge2`, figlio di `…_edge` |
| `moduleServosRight`, `moduleServosLeft` | le gambe | `…_wheel` |

**I perni.** Un osso `module…` ha lo stesso perno del suo genitore; le ossa a parte hanno il loro, quello di §5. Le parti di destra e di sinistra sono specchiate. In tutto, con i cinque moduli, al massimo **250 cubi per telaio**: le due tute ne mostrano 516 e 574.

## 7. Le icone

Cinque, 16 x 16, trasparenza solo 0 o 255, nello stile di quelle in `textures/item/`. La stessa icona fa da oggetto nell'inventario, da posto nella schermata della stazione e da spia sullo schermo mentre si gioca: si deve riconoscere a grandezza vera, su fondo chiaro e su fondo scuro, e dalle altre quattro anche senza colore.

## 8. I controlli

Come per il pesante, con il pacchetto arrivano lo script che genera tutto e quello che lo controlla. Python 3 con la sola libreria `numpy`; due corse danno file identici; ogni numero casuale viene dal nome della scatola e non dall'ordine, così cambiare un modulo non ridipinge gli altri. Lo script di controllo si ferma se:

1. un cubo sta fuori dalla griglia, o un nome di osso, un perno o un genitore non torna con §6;
2. una faccia è complanare con una della tuta o di un altro modulo e si sovrappone: servono almeno 0,1 unità;
3. un modulo entra nella tuta (più di quanto serve ad attaccarlo, 0,5 unità), in un altro modulo, o nella tuta mentre braccia e gambe oscillano da −60 a +60 gradi attorno ai loro perni; e lo stesso con la tuta aperta (§4) e con ogni parte mobile a fine corsa. Per il visore conta la testa dritta e girata fino a 30 gradi per lato: oltre, o guardando in giù, anche l'elmo di oggi entra già nelle spalle e nel petto;
4. la cella del telaio di oggi, la griglia accesa o gli occhi del pesante sono coperti dove §4 li vuole liberi; un segmento della lama, a fine corsa, è infilato meno di 0,5 unità;
5. un texel della maschera ha un colore diverso dalla texture, o una trasparenza che non è 0 o 255;
6. due facce usano la stessa zona della texture con disegni diversi, o una faccia esce dalla texture;
7. destra e sinistra non sono specchiate; i cubi sono più di 250.

Alla consegna chi coordina rifà gli stessi controlli con strumenti suoi, e prova tutto nel gioco vero sulle quattro varianti.

## 9. Le anteprime e la consegna

**Prima le anteprime, al proprietario.** Nel gioco entra solo la grafica a cui ha detto sì:

- per ogni telaio, la tuta con i cinque moduli, da davanti e da dietro di tre quarti: una volta a riposo, una in uso (fiamme, lama fuori, visore abbassato e acceso);
- per ogni modulo, un foglio con i due telai da vicino;
- le cinque icone a grandezza vera e ingrandite, su fondo chiaro e scuro.

**Poi il pacchetto**, uno zip con `modelli/`, `texture/`, `icone/`, `strumenti/`, `anteprime/` e un `LEGGIMI.md` con le misure, i perni, i movimenti di §5 e le impronte SHA-256 dei file. Va nella cartella del Drive del proprietario dove sta il pacchetto del pesante; se non si può, lo si dà al proprietario. Se conviene consegnare in due volte: prima visore, lama, servomotori e le cinque icone, poi jetpack e onda d'urto; il primo ha già tutte le ossa di §6, vuote quelle che mancano; il secondo lo sostituisce, e ciò che era approvato resta identico.

**Nel pacchetto niente di altri**: il repository è pubblico. Immagini di riferimento, tavole e modelli di terzi restano fuori, e fuori restano i loro nomi, anche nei commenti e nei nomi dei file. Nomi di ossa, file e variabili in inglese, commenti e `LEGGIMI` in italiano.
