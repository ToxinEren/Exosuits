# I controlli sulla geometria del pesante (4p-3)

**Che cosa c'è qui.** Ogni controllo degli script del pacchetto e che cosa chiede; i controlli che vuole la mod (design §4.1, punto 7), se `tools/art` li ha già, come si scrivono e con quali prove negative; le misure sulla geometria piena; le istruzioni del pacchetto per la mod, una per una; le strisce alla testa del pilota accovacciato, da dove vengono e che cosa le toglie.

**Stato descritto**: ramo `m4p2-banco`, commit `fb45ad6`, 24/12/2026; pacchetto con le impronte di §4.6. Nulla è stato provato nel client vero.

**Sigle.** D:n = riga n del design del pesante; Ric:n = ricognizione del 10/12; G:n = `strumenti/genera.py` del pacchetto; C:n = `strumenti/controlla_giunzioni.py`; V:n = `strumenti/verifica.py`; M:n = `docs/modifiche-mod-exosuits.md` del pacchetto. RS, RJ, RP, RG = `strumenti.md`, `codice.md`, `prove.md`, `generatore.md` di questa cartella. I percorsi Java senza cartella sono relativi al package della mod. `<cartella>` = la cartella di lavoro di questa lettura, fuori dal repository.

**Unità.** px = pixel del modello; px gioc. = pixel del giocatore = 1/3 di px. A scala 3 un px è 0,1758 blocchi (3 · 0,9375 / 16). Coordinate del file `.geo.json`: fronte a z negativa, destra a x negativa. "Nudo" = le sei ossa `frame*`; "armato" = nudo più uno stato dei pezzi, senza decalcomanie.

**Segni.** [letto], [bytecode], [misurato: script], [calcolato], [dedotto]. Le rotazioni sono applicate come fa GeckoLib (`tools/art/preview/geo.js:32`, D§10.1): la matematica usata qui e quella di `geo.js` danno gli stessi vertici sulle 7365 facce, scarto massimo 4,5e-15 [misurato: `confronta_geojs.py`].

## 0. In breve

1. **I due script del pacchetto passano.** `controlla_giunzioni.py` non legge la cartella esclusa: 98 controlli, 0 errori. `verifica.py` si ferma senza quella cartella per una riga sola (V:27); con la geometria della mod al suo posto passa tutto (§1).
2. **La geometria vera non ha facce sovrapposte che si vedano: 0**, nudo e armato, in nessuna posa. Ne ha però **63 coppie sepolte** (9 nel nudo): la regola "nessuna faccia sovrapposta" presa alla lettera la rifiuterebbe (§3.3).
3. **I tre rilevatori di facce sovrapposte del pacchetto bastano**: danno lo stesso esito di un conto scritto a parte, sul modello buono e su nove difetti messi apposta. Mancano solo l'uscita 1 e le prove negative (§2.2).
4. **`tools/art/exo.py` non serve al pesante**: non ha rotazioni, ha scala 1,65 e sollevamento 15,6 come costanti, e non controlla né la chiusura né il collegamento (§2.1).
5. **Il pilota è libero da fermo solo a 36**: a 35 e a 37 un cubo entra nei margini. I margini si toccano con l'uguaglianza (testa 0,500 px gioc., braccia 0,250), quindi il confronto vuole una tolleranza di 1e-6 (§3.5).
6. **L'abitacolo non è chiuso da ogni lato**: davanti al pavimento c'è una fessura di 0,25 px, 0,70 x 0,04 blocchi in tre pezzi. Con il torso montato fa vedere solo pareti scure, mai il pilota. I raggi del pacchetto non la trovano (§3.6).
7. **Il controllo "telaio tutto collegato" è il solo che si accorge delle rotazioni con il segno sbagliato** (18 cubi staccati), se il contatto si misura sui cubi ruotati e non sulle loro scatole allineate (§2.4).
8. **Le "due strisce" sono molto più di due strisce.** Con la grafica vera, accovacciati senza torso, la testa del pilota esce dal collo della tuta: 92 pixel di fronte, ma fino a 818 di lato e 612 da dietro. Con il segnaposto non si vedeva: **è un peggioramento visibile che porta la grafica nuova**. Si toglie nel client, senza mixin nuovi (§5).
9. **Le note del pacchetto per la mod** sono quasi tutte già nel codice; resta da fare, in questo pezzo, il generatore con i suoi controlli e il test della geometria (§4).

## 1. I controlli del pacchetto

### 1.1 `controlla_giunzioni.py` (689 righe)

Usa solo `genera.py`: chiama `G.build()` e lavora sui cubi in memoria. Non scrive nulla; raccoglie tutti gli errori, li stampa insieme ed esce con 1 alla fine (C:686-688). **Nessuna verifica vuole la cartella esclusa** [letto]. Esito sulla copia: 98 ok, 0 errori, uscita 0, 22 s di CPU [misurato].

| Gruppo (righe) | Che cosa verifica, con la soglia | Serve alla mod? |
|---|---|---|
| globali 98-105 | cubi arancioni con il lato minimo ≤ 0,25; nessun cubo della gamba oltre x 5,75 nella zona della mano | no, è il progetto |
| spalla e braccio 110-147 | capi del pistone a (3,75; 20,5) e (6; 21,5) ± 0,25; cilindro ≥ 1; il capo resta sulla guida da −30 a 30 gradi; cupola da y 20,25; anelli a y 19,25-20 e 18,5-19,25; decalcomania sinistra tutta sulla cupola | no |
| gomito 152-167, anca 172-189, ginocchio 195-215, stinco e caviglia 221-242 | perni ≥ 1,5-2,25, centri entro 0,25, capi dei pistoni entro 0,5 | no |
| occhi 247-258 | almeno 4 cubi, nessuno davanti a z −2,5, fessura libera | no |
| elmo 289-385 | lastre a 45 gradi, guscio dentro 10 piani entro 0,01, foro più profondo ≤ 0,05 | no |
| **pilota 392-427** | S 3, piedi a y 12; margini 0,5 e 0,25 px gioc.; assi separatori (15), tolleranza 1e-6 | **sì** |
| **chiusura 431-481** | armato: 27 punti per parte x 5 direzioni (**non verso il basso**), fermate dai soli pezzi del torso; nudo: 11 direzioni fermate dal solo `frameBody`, e almeno 6 raggi liberi davanti | l'idea sì, i raggi no (§2.3) |
| volumi 483-501 | telaio / corazza: busto ≥ 0,35, braccio ≥ 0,6, gamba ≥ 0,5 (dà 0,40, 0,71, 0,57). È l'80 % del tempo (RS§3.5) | no |
| **griglia 503-508** | cubi dritti sui quarti di px, 1e-9 | **sì** |
| facce sovrapposte 510-538 | **solo prove su cubi finti**: il modello vero non si guarda qui | le prove sì |
| **collegamento 544-587** | contatto fra scatole **allineate** ≥ −1e-6; il busto conta collegato anche attraverso le gambe (:583) | l'idea sì (§2.4) |
| anelli 594, dettagli 610-682 | arancione ≤ 35 %; tinta dell'ottone 36-52 gradi; spie solo verso l'esterno | no |

Nomi di terzi alle righe C:260, 290, 311, 384 (anche in alcune etichette stampate).

### 1.2 `verifica.py` (121 righe)

`ORIG` (V:13) punta nella cartella esclusa e si legge senza condizioni a V:27: senza la cartella lo script muore subito. Solo V:44 la usa davvero. Con `ORIG` puntato a `geo/exoframe.geo.json` della mod: **"tutto ok"**, uscita 0 [misurato]. Vuole numpy e Pillow.

| Riga | Verifica | Nella mod |
|---|---|---|
| 44 | ossa uguali al modello di partenza (12, 30, 86) | generatore e JUnit, contro `geo/exoframe.geo.json` |
| 47, 50 | campi ammessi; cubi ruotati su un asse, con il perno (20, 44, 116) | generatore e JUnit |
| 70, 86 | UV nelle fasce: telaio righe 0-223, stato s da 256 + 192s; stati uguali con UV a +192 righe | JUnit |
| 92, 112, 114 | atlante 1024 RGBA; decalcomanie a (0, 224) e (14, 224), 14x14; facce usate opache | JUnit |
| 107 | zone colorabili: saturazione media ≤ 3 (dà 2,0) | pittura |
| 116 | maschera = texel dell'atlante | già `GlowMaskTest` |

### 1.3 I rilevatori di `genera.py`

`zfight_ruotati` (G:915), `zfight_stessa_rotazione` (G:942), `zfight_report` (G:969): **stanno nel generatore, non negli script di controllo**, e `main` li stampa soltanto (G:1934-1937, uscita 0). Sul modello vero 0, 0, 0; facce 3446, 2826 dopo `cull` [misurato]. Il generatore non modificato rifà geometria, atlante e maschera del pacchetto **byte per byte** (Python 3.13, numpy 2.5.3) [misurato], come dice RG§5.

## 2. I controlli che vuole la mod (design §4.1, punto 7)

### 2.1 Che cosa c'è, che cosa manca

`exo.py`: `SUIT_SCALE = 1.65` e `PILOT_LIFT_PX` (:39-40); `Box` rifiuta le coordinate fuori dai quarti e non ha rotazioni (:161-170); `check()` (:348-406) guarda ingombri, pilota e facce sovrapposte **fra scatole allineate** con quelle costanti [letto].

| Controllo | In `tools/art` oggi | Cubi ruotati / S 3 / 36 | Che cosa si fa | Geometria vera |
|---|---|---|---|---|
| ossa contro la mod | no (solo JUnit) | — | scrivere, ~10 righe | 0 differenze su 86 |
| cubi ruotati su un asse, con il perno | no | — | scrivere | 116, tutti a posto |
| griglia dei quarti | `Box`, che la impone | no | scrivere, ~5 righe | 0 fuori |
| pilota libero da fermo | `check()` | no / no / no | portare C:387-427 | 0 contatti |
| testa della tuta a 20 gradi | no | no | scrivere: stesso conto con testa ed elmo girati attorno a (0, 24, 0) | 0 contatti, margine 0,5 px gioc. |
| chiuso | no | — | scrivere: riempimento a celle (§2.3) | chiuso, salvo la fessura con nome |
| facce sovrapposte | `check()` | no | tenere `occultanti`, `esposta` e i tre rilevatori (G:868-1013), uscita 1 | 0 visibili |
| telaio collegato | no | — | scrivere: contatto sui cubi ruotati (§2.4) | un gruppo solo, 257 cubi |

`selftest.py` (31 prove: 1a, 1b, 1c e 2-29; `@case(nome)`, uscita 1) è lo schema giusto e si riusa com'è.

### 2.2 Prove negative che funzionano davvero

Provate tutte [misurato: `prototipo.py`, `proto2.py`, `neg_pacchetto.py`]. Il numero è quanti problemi trova il controllo.

| Controllo | Deve fallire | Deve passare |
|---|---|---|
| ossa | osso rinominato 1; genitore cambiato 1; perno +0,1 → 1; due ossa scambiate 2; un osso in meno 1 | vera 0 |
| pilota | sollevamento 35 → 3; 37 → 1; 48 → 38; un cubo girato di 45 gradi che entra **solo con uno spigolo** 1 | lo stesso cubo dritto 0; una lastra a 45 gradi sullo spigolo della testa, dove entra solo la scatola allineata 0 |
| testa della tuta | a 25 gradi 1; a 32 gradi 1 | a 20 gradi 0 |
| griglia | un cubo spostato di 0,1 → 1 | vera 0 |
| facce sovrapposte | lastra sul piano della botte 2; striscia larga 0,05 → 1 e 0,01 → 1; gemello corto di un pistone con la stessa rotazione, a +180 e a +90 gradi: 4 ogni volta; scatola dritta sul piano della testa di un cilindro ruotato 1; **tolta "botte 23.5 M"**, che copre una coppia sepolta, 1. **I numeri sono coppie di facce diverse, non righe stampate**: per il gemello i tre rilevatori del pacchetto, sommati, stampano **8 righe** a ogni angolo, 4 di `zfight_stessa_rotazione` (y−, y+, z−, z+) e 4 di `zfight_ruotati` (le due z, una volta per verso) [rimisurato]. O si toglie il doppione, o la prova vuole 8. A +90 il lato corto del gemello deve essere quello del pistone entro 1e-6 (mezza misura 0,375 esatta, non un rapporto arrotondato), se no le due coppie y non sono sullo stesso piano e le righe sono 6 | vera 0; gemello più sottile di 0,125 → 0 |
| collegamento | "pomello antenna" alzato di 1 → 1; "disco schiena" arretrato di 1 → 4 (tutti e due di un lato solo: con il gemello specchiato 2 e 8); un braccio in fuori di 1 px → 34; **rotazioni con il segno sbagliato → 18**, sul solo telaio nudo (sull'armato 8, perché i pezzi tengono insieme il resto) [rimisurato] | vera 0 |

**Prove che sembrano negative e non lo sono** [misurato]: togliere "botte 19.0 F1", "botte 23.5 M" o "clavicola" non apre l'abitacolo; alzare l'antenna di 0,5 non la stacca.

- **Facce sovrapposte: la regola esatta.** È un difetto se due facce con la stessa normale, sullo stesso piano, hanno in comune un punto non coperto; coprono solo i cubi che ci sono sempre con quelle due facce: il telaio delle loro due ossa e i pezzi del loro slot. È già la regola del pacchetto (`occultanti`, G:868; `esposta`, G:881). Un conto scritto a parte dà gli stessi esiti sul modello vero, sugli otto difetti della tabella e sul pavimento allungato di §3.6 (2 e 2).
- **Limiti dei tre rilevatori** [misurato]: non vedono un cubo girato attorno a x contro uno girato di 90 gradi esatti attorno a z (nel modello non ce ne sono); lavorano sulle coordinate prima dell'arrotondamento, con tolleranza 1e-6. Chi li applicasse al `.geo.json`, che ha quattro decimali, deve usare 1e-4.
- **I margini 0,5 e 0,25 sono in px del giocatore**, in `exo.py:53-60` come in C:394-405: nel modello 0,167 e 0,083.

### 2.3 Chiuso: celle, non raggi

| Metodo | Vede la fessura | Cubi che, tolti da soli, fa notare: nudo (di 113) | Armato |
|---|---|---|---|
| raggi del pacchetto (27 punti, 11 e 5 direzioni) | no | 19 | 9 dei 98 del torso |
| 107.200 raggi (268 punti, 400 direzioni) | sì | 44 | 16 di 211 |
| **riempimento a celle di 0,25 px** | sì | 42 | 19 di 211 |

[misurato: `neg_chiuso.py`, `togli.py`, `allaga.py`]. Con i raggi del pacchetto la prova negativa "tolta una piastra del torso" (RS§3.5) **fallisce per 89 cubi su 98**: chi la usa deve nominare "botte 19.0 M", "cintura", "botte 17.5 M" o "botte 17.5 B1".

**Il riempimento** è esatto, perché tutti i cubi dritti stanno sui quarti; i cubi ruotati contano come vuoti (più severo). Scatola x ±7, y 12..28, z ±6: 172.032 celle, 0,03 s a riempimento con numpy. Si parte dalle celle delle quattro scatole del pilota e ci si allarga ai sei vicini. Due aperture con nome:
- `FESSURA` = (−2,75; 15,5; −1,5)..(2,75; 15,75; −1,25);
- `FINESTRA` = (−2,25; 16,5; −2,25)..(2,25; 22,5; −1,5).

| Caso | Deve |
|---|---|
| torso + `frameBody`, fessura tappata | restare dentro (8088 celle) |
| `frameBody`, fessura e finestra tappate | restare dentro (7656 celle: l'abitacolo, 5,5 x 7,25 x 3 px) |
| `frameBody`, solo la fessura tappata | uscire: la finestra è aperta |
| torso + `frameBody`, niente tappato | uscire: il giorno che non esce, l'eccezione si toglie |
| nudo senza "pavimento abitacolo"; armato senza "cintura" (`pieceTorso_p2` 21) o "botte 17.0 M" (`pieceTorso_p1` 2), con le aperture tappate | uscire |

### 2.4 Collegato: e il segno delle rotazioni

Tutti i 116 cubi ruotati girano attorno al proprio centro, su un asse solo [misurato: `perni.py`], quindi con l'angolo di segno opposto gli ingombri non cambiano (RJ§2.4, punto 3). Con **tutti** i segni invertiti [misurato: `segno.py`]:

| Controllo | Se ne accorge? |
|---|---|
| ingombri, pilota, testa a 20 gradi, facce sovrapposte | no, tutto uguale a prima |
| telaio collegato, contatto sui cubi ruotati, tolleranza 1e-3 px | **sì: 18 cubi staccati**, i pistoni di schiena, braccia e gambe |
| telaio collegato con le scatole allineate, come C:544-587 | no: le scatole sono le stesse [calcolato] |

Quindi il contatto va misurato con gli assi separatori. Si controlla **tutto il telaio insieme**: osso per osso, "trave anche" (`frameBody`, y 13,5..14) resta staccata perché tocca solo le gambe.

### 2.5 Dove si scrivono, quanto costano

- In un modulo accanto al generatore del pesante (RS§3.4 propone `checks.py`), numpy soltanto; chiamati prima della pittura; un messaggio per problema; con un problema uscita 1 e nessun file. Le prove in `selftest.py`. `exo.py` non si tocca.
- Tempi con la macchina occupata: pilota 1,8 s, facce sovrapposte 1,2 s, collegamento 0,3 s, celle 0,1 s, gli altri nulla. Una prova negativa costa quanto il suo controllo: su un sottoinsieme di cubi (il solo telaio, la sola testa) sta sotto mezzo secondo [misurato].
- **Manca un legame fra i numeri.** `SuitScaleTest:112-118` lega `SUIT_SCALE` di `exo.py` alla scala del codice; per il pesante nulla lega S 3 e 36 del generatore a `BuildLook.HEAVY` (`client/BuildLook.java:49`). Serve la stessa prova.

### 2.6 Il test Java

Le regole di `HeavyPlaceholderGeometryTest` rifatte sulla geometria vera [misurato: `junit_porta.py`]: gli esiti sono quelli di RS§2.4. In più:

- **L'abitacolo con il soffitto a 22,75 non basta** (RJ§2.4, bozza §14.7). Un test che confronta ingombri, anche con gli angoli ruotati, segnala lo stesso 4 cubi per stato ("spallaccio" e "spallaccio muso" ai due lati), che a 22,75 non entrano davvero. **Le quattro scatole del pilota con i margini** danno 0 anche con gli ingombri [misurato: `junit_vano.py`]: è la prova giusta per il JUnit, e misura la cosa che conta. La testa con il margine arriva a y 22,833, sopra quel soffitto.
- **Specchio**: solo `frame*Arm`, 2 cubi su 34, scarto 1e-4. Tolleranza da 2e-4 in su.
- **Dietro la cella**: sei lamelle (`frameBody` 23-28); la cella resta scoperta al 57 %, armato e nudo [misurato: `cella.py`]. Cubo e UV (357, 25) 14x6 sono quelli attesi.
- **Mano**: "paranocche" (`p2` 6) entra di 0,25 px nel pollice, in ogni stato: la regola "nessun pezzo entra nella mano" cade.
- Restano vere la mano di 12 cubi, l'impugnatura dentro un cubo solo con 0,25 di margine, il palmo a (∓7,125; 13,125; −0,125): `PilotPoseTest` e `FirstPersonArmTest` valgono sulla geometria vera [misurato: `mano.py`].

## 3. Misure sulla geometria piena

### 3.1 Cubi e facce per osso [misurato: `conti.py`]

| Osso | Cubi | Ruotati | Facce | di ruotati | Assi e angoli dei ruotati (gradi, file) |
|---|---|---|---|---|---|
| `frameHead` | 2 | 0 | 11 | 0 | |
| `frameBody` | 113 | 4 | 512 | 24 | z ±52,43 |
| `frameRightArm`, `frameLeftArm` | 34 | 4 | 188 | 24 | z ±23,96; x 150,64 |
| `frameRightLeg`, `frameLeftLeg` | 37 | 4 | 206 | 24 | x 159,44; x 151,39 |
| `pieceHelmet_s*_p1` / `p2` / `n` | 12 / 35 / 6 | 2 / 6 / 0 | 70 / 140 / 6 | 12 / 36 / 0 | x −45, −135 / z ±135 |
| `pieceTorso_s*_p1` / `p2` / `n` | 71 / 26 / 1 | 0 / 6 / 0 | 305 / 136 / 6 | 0 / 36 / 0 | z ±28,07 |
| `piece*Arm_s*_p1` / `p2` / `n` | 22 / 7 / 2 | 0 | 109 / 36 / 10 | 0 | |
| `piece*Leg_s*_p1` / `p2` / `n` | 32 / 20 / 0 | 0 / 5 / 0 | 159 / 111 / 0 | 0 / 30 / 0 | x −71,57, 70,02, 26,57 |
| le due decalcomanie | 1 | 0 | 1 | 0 | |

| Totale | Cubi | Ruotati | Facce | di ruotati |
|---|---|---|---|---|
| file | 1527 | 116 | 7365 | 696 |
| telaio | 257 | 20 | 1311 | 120 |
| pezzi di uno stato | 317 | 24 | 1513 | 144 |
| armato | 574 | 44 | 2824 | 264 |

Nessun cubo gira attorno a y. Il più sottile è 0,0625 px, i quattro tappi dell'elmo; gli altri da 0,25.

### 3.2 Ingombri

**Ogni riga della tabella di D§4.5 è confermata** entro 0,0004 px. Armato x ±9,5, y 0..28, z −5..4,75 (con le decalcomanie da −5,25); nudo x ±9,5, y 0..26,75, z −4..4,75; senza rotazioni un cuneo scende a y −0,8183. Stati 1-3 uguali allo 0; nessun cubo dritto fuori dai quarti.

### 3.3 Facce sullo stesso piano, stessa normale [misurato: `coppie.py`]

| | Coppie | Area px² | Che si vedono |
|---|---|---|---|
| nudo | 9 | 9,0 | **0** |
| armato | 63 | 92,3 | **0** |

Le 63 per tipo: 40 fra pezzo e telaio dello stesso osso (72,4 px²), 12 fra pezzi (2,6), 6 fra telaio e telaio dello stesso osso (6,75), 5 fra ossa diverse (10,5). In 12 c'è un cubo ruotato, in nessuna due. Le più grandi:

| Coppia | Area | Piano |
|---|---|---|
| "botte 23.0 M" / "nucleo busto 23.25 M" | 21,0 | y 23,25, sotto |
| "colletto" / "testa telaio" | 5,625 | y 24, sotto |
| "avambraccio B" / "montante avambraccio" int ed est | 3,0 x4 | x ±6,25, ±8,25 |
| "cupola 22.5 M" / "sfera spalla" | 3,0 x2 | sopra |
| "collo" / "botte 23.5 M" | 2,625 | sotto |
| "stinco M" / "montante stinco" int ed est | 2,375 x4 | dietro |
| nel nudo: "montante coscia" / "nucleo coscia" | 1,5 x4 | x ±2, ±3,5 |

L'elenco intero, con piani e riquadri, è in `<cartella>/out/coppie_0.txt`.

- **Perché non si vedono mai**: la parte comune sta dentro altri cubi delle stesse ossa rigide, quindi vale in ogni posa e con qualunque pezzo montato. Riprovato con la testa girata di ±75, gli arti di ±60, accovacciati, e con le gambe spostate di 0,1 px come fa GeckoLib. Fra ossa diverse lo spostamento **serve**: senza, girando gli arti di 40-60 gradi 2 coppie si vedrebbero (0,12-0,14 px²) e accovacciati 22 (3,3 px²); con lo spostamento 0 [rimisurato]. Una prova in posa deve quindi applicarlo.
- **D§11 regge**: le strisce in quattro posti erano del segnaposto (20-24 coppie che un raggio da fuori raggiunge, fra cui quelle che D§4.5 elenca; con la regola di §2.2, un punto non coperto, 4 nel nudo e 61 nell'armato [rimisurato]), la grafica le toglie e non ne porta di sue.
- **Le più vicine senza toccarsi**, visibili: 0,05 px (0,0088 blocchi), le pieghe della cresta dell'elmo, 12 coppie (8 fra loro, 4 contro "elmo sopra") [rimisurato]; 0,0625 px, i tappi dell'elmo, 4; poi 0,125 px, steli e cilindri dei pistoni. RP§5 dà 0,0625 come minimo: è 0,05.
- **Fra pilota e tuta** ce n'è una che si vede, solo accovacciati: §5.2.

### 3.4 Griglia, specchio, stati

0 cubi dritti fuori dai quarti; i 44 ruotati tutti fuori, com'è normale. Destra e sinistra specchiate esattamente, salvo §2.6.

### 3.5 Il pilota, S 3, sollevamento 36 [misurato: `pilota.py`, `pose.py`, `testa.py`]

| Parte | Distanza dal cubo più vicino | Cubo |
|---|---|---|
| testa | 0,500 px gioc. (0,167 px, 0,029 blocchi) | "nucleo busto 19.25 M", l'architrave davanti e la parete dietro; il soffitto è a 1,0 |
| busto | 0,750 | "pavimento abitacolo" |
| braccia | 0,250 | le pareti laterali, "nucleo busto 15.75 M" e "spigolo abitacolo dietro" |

I pezzi non sono mai i più vicini. Cubi dentro i margini, nudo / armato: sollevamento 34 → 2 / 2, 35 → 1 / 1, **36 → 0 / 0**, 37 → 1 / 1, 38 → 2 / 3, 40 → 4 / 7, 48 → 4 / 24. (Le prove di §2.2 contano invece i contatti, cubo per parte del pilota: a 35 il pavimento tocca busto e braccia, 3.)

**La testa della tuta che si china sulla testa ferma del pilota** (in giù, con il muso che scende: è "collo", `frameHead` 0, che le va addosso):

| Gradi | 0 | 10 | 18 | **20** | 25 | 30 | 31,2 | 60 |
|---|---|---|---|---|---|---|---|---|
| distanza, px gioc. | 2,50 | 1,75 | 1,07 | **0,89** | 0,44 | 0,08 | 0 | −1,30 |

Il margine di 0,5 px gioc. si perde a 24,3 gradi (23,9 con il metodo di `exo.py`, che allarga la scatola). **A 20 gradi vale quindi lo stesso margine del pilota da fermo**, senza bisogno di un numero a parte: lo 0,34 di D:659 è in px del modello e in verticale; rimisurato, a 20 gradi il più vicino sta a 0,316 px del modello in verticale (0,95 px gioc.) e a 0,297 di distanza (0,89). **Il verso conta**: girata in su o di lato, da 0 a 90 gradi, con o senza elmo, la distanza non scende mai sotto 2,2. Un controllo o una prova negativa con il segno sbagliato passa sempre; in giù a 25 e a 32 gradi il cubo nel margine è uno, "collo" [rimisurato].

**Il pilota che si muove** nel telaio nudo, senza margini: la testa tocca girando da 8 gradi di lato, da 4 in su o in giù; le braccia da 15 gradi avanti e indietro, da 1,5 in fuori. Sono compenetrazioni già accettate (D:157, domanda 6).

**Guardando quasi dritto in su**, in piedi e senza torso, la testa del pilota **esce dalla schiena**: 0 pixel fino a 65 gradi, 9 a 70, 100 a 75, 217 a 85 (a 4 blocchi, 960x540) [misurato: `insu.py`]; con il secondo strato della skin 56 già a 65 e 168 a 70 [rimisurato]. Lo vede chi sta dietro. La propria telecamera in terza persona, con il corpo dritto, no: 0 a ogni angolo, 30 a 75-80 gradi con il secondo strato (86 al più accovacciati). Sì se da fermi si gira lo sguardo di 10-20 gradi, perché il corpo resta indietro (fino a 50 gradi) [bytecode: `LivingEntity.tickHeadTurn`]: in piedi fino a 170 pixel fra 76 e 88 gradi, accovacciati fino a 110 fra 44 e 60 [rimisurato, tre disegni diversi]. Con la testa coricata arriva a z 2,67 e lì la schiena del nucleo è a z 1,75.

### 3.6 La chiusura

6.624.000 raggi dal corpo del pilota [misurato: `chiuso2.py`]:

| Montati | Escono | Da dove |
|---|---|---|
| soli pezzi del torso | 13,8 % | il torso da solo non chiude: gli serve il telaio |
| torso + `frameBody` | 0,15 % | **tutti dalla fessura del pavimento** |
| tutto | 0,06 % | tutti dalla fessura |
| `frameBody` | 6,7 % | finestra 433.170, fessura 11.259, altrove 0 |

- **La fessura.** "pavimento abitacolo" (`frameBody` 109, G:456) finisce a z −1,25; la parete davanti "nucleo busto 15.75 F1" comincia a z −1,5. Resta aperta una striscia di 0,25 px a y 15,75, larga 5,5 px meno le due colonne "meccanica inguine": 4 px di luce, 0,70 x 0,044 blocchi.
- **Quanto si vede**, armato, da terra, 1920x1080: al massimo 818 pixel a 2 blocchi, 248 a 4, 110 a 6, 32 a 10, e solo pareti scure, perché con il torso il pilota non si disegna [misurato: `occhio.py`].
- **Chiuderla** [misurato: `pavimento2.py`, tre esecuzioni del generatore]:

| Come | Chiude | Facce sovrapposte visibili | Atlante contro il pacchetto |
|---|---|---|---|
| pavimento fino a z −1,5 (un numero) | sì | **2 nuove**, 0,19 px² l'una, con "meccanica inguine" | 138.773 texel diversi su 191.141 (73 %), contando i texel usati in almeno uno dei due atlanti; il pacchetto da solo ne usa 191.091 |
| tre cubetti fra le colonne, in coda ai cubi | sì | 0 | 3622 texel (1,9 %) |
| nulla, eccezione con nome | — | 0 | uguale |

- **La finestra** è attraversata da due sbarre e due montanti (`frameBody` 0-3), come dice D:343.
- **"spallaccio muso"** entra di 0,147 px nei due angoli alti dell'abitacolo, lontano dal pilota e solo con il torso montato.

### 3.7 Il collegamento

Telaio intero: un gruppo di 257 cubi, 470 contatti veri per una faccia (586 contando anche spigoli e vertici). Anche con le gambe spostate di 0,1 px. Per osso, tutti un gruppo solo tranne `frameBody` (112 + "trave anche"). Armato: un gruppo di 574 [misurato: `connessi.py`].

### 3.8 Facce che nessuno vedrà mai

**282 facce su 2824** (73 del telaio, 209 per stato), 736,5 px² su 6474 (11,4 %), in nessuna posa e con nessun pezzo smontato: 276 dentro altri cubi, 6 in cavità chiuse [rimisurato con raggi più fitti: il primo conto, 293, comprendeva undici facce con una striscia che si vede: il sopra e il sotto delle due "cresta piega" (4-8 % dell'area), quattro "tallone … riempimento" da dietro (2 %), "botte 23.5" F1 e B1 (0,3 %), "alloggio cella" da sopra; toglierle aprirebbe buchi]. Quindici cubi non si vedono mai per intero: `pieceHelmet_p2` 5, 9, 15, 18, 19 e `pieceTorso_p1` 27, 32, 38, 43-48, 50. Da fermo e tutto montato le facce nascoste sono circa 788 [misurato: `mai2.py`, con il campionamento rado del primo conto]. Sono ciò che `cull` (G:814-829) lascia, perché toglie solo le facce coperte da un cubo solo.

Toglierle farebbe un decimo di facce in meno, ma sposterebbe l'atlante e il cancello di §4.3 non varrebbe più.

## 4. Le istruzioni del pacchetto per la mod

| M | Istruzione | Stato |
|---|---|---|
| 33-47 | S e sollevamento per tuta, 3 e 36 | **fatto**: `client/BuildLook.java:49`, `client/SuitDraw.java:82-84`, `client/PilotPose.java:241-249`, `client/SuitLayer.java:53-54` |
| 51-53 | altezza propria di circa 4,95 | **fatto**: `core/frame/FrameBuild.java:31` (1,8 · 2,75) |
| 54-55 | larghezza 0,8 oppure 1,8 | **deciso**: 0,8 (domanda 4) |
| 56-57 | occhi a 4,86 oppure 4,5 | **deciso**: 4,455 (`frame/SuitSize.java:97-103`) |
| 58-60 | margine del culling, circa 0,8 | **fatto**: 0,8 indossato, 1,3 piazzato (`core/frame/FrameBuild.java:31`, `:84-93`) |
| 61 | `standingBox` e `FrameEntry` per tuta | **fatto**: `frame/SuitSize.java:134` |
| 62-64 | tipo di entità suo | **fatto**: `content/ModEntities.java:37-41` |
| 65-66 | gradino di un blocco | **c'è già, 1,0, per tutte le tute** (D:169; `compat/impl/FrameAttributesImpl.java:41-42`); la nota è superata |
| 67 | etichetta del nome | nulla da fare |
| 72-75 | parti nascoste | **fatto**: `client/PilotPose.java:101-103` |
| 76-80 | pilota in posa ferma | **contraddetto**: D:157 e risposta alla domanda 6 |
| 81-85 | testa della tuta al più 20 gradi in giù | **fatto**: `compat/impl/client/SuitRendererImpl.java:175-184` |
| 89-90 | mano e oggetto per tuta, oggetto x3 | **fatto**: `client/PilotPose.java:125-128`, `:224-229` |
| 91-95 | impugnatura 1,125 / 0, "da confermare" | **contraddetto dallo spike 4**: 0,75 / 0 / +0,75 in z; confermata qui sulla geometria vera |
| 99 | palmo 2,125 / 8,875 | **fatto**, con z −0,125 |
| 100-102 | scelta di `SCALE` da rifare | **fatto**: K 1,3 senza spostamento; si rimisura nel client in questo pezzo |
| 106-108, 111-113 | una geometria e un atlante per tuta | **fatto**: `compat/impl/client/SuitModel.java:25-35` |
| 109-110, 115-116, 142 | atlante 512, `SCALA = 1` | **contraddetto**: 1024 (D§3.9) |
| 114 | test della geometria esteso | **da fare**: `HeavyGeometryTest` (§2.6) |
| 120-123 | 44 cubi ruotati | **confermato** (spike 1, §3.1) |
| 124-127 | estendere `exo.py`, oppure `ROTAZIONI = False` | **né l'uno né l'altro**: generatore e controlli a parte (§2.5) |
| 141-142 | generatore a parte, con i suoi controlli | **da fare in questo pezzo** (D§4.1) |
| 146-151 | prove nel gioco | sequenze 4p-1 e 4p-2; restano le luci (4p-3) |

Tre frasi della nota non sono esatte: M:19-20 "chiuso da ogni lato (lo controlla …)", per la fessura e perché lo script non prova verso il basso; M:131-134 mette le facce sovrapposte fra le verifiche dei due script, ma sul modello vero le guarda solo `genera.py`; M:76-78 parla di 30 gradi per le braccia, che toccano già a 15.

## 5. La testa del pilota accovacciato

### 5.1 Da dove viene

- **Il gioco** accovaccia il modello: busto girato di 0,5 radianti, testa giù di 4,2 pixel, busto di 3,2, braccia di 3,2 (da 2 a 5,2) [bytecode: `HumanoidModel.setupAnim`, uguale sui quattro jar].
- **GeckoLib** copia quegli stessi numeri sulle ossa della tuta, nel suo modello [bytecode: `GeoArmorRenderer.applyBaseTransformations`, 4.8.4 e 4.9.3]. La tuta è disegnata tre volte più grande, quindi **scende tre volte tanto**: la testa 12,6 pixel contro i 4,2 del pilota.
- Il pilota resta 8,4 px gioc. (2,8 px, **0,49 blocchi**) più in alto di prima rispetto alla tuta. La sua testa va da y 18,6 a 21,27; la cima del nucleo, inclinata, sta a 19,79 all'altezza del viso e a 20,52 al centro: **la testa esce dal collo di 1,5 px davanti e 0,75 al centro** [calcolato].
- **Le due strisce** sono solo ciò che si vede di fronte: la testa del pilota è larga ±1,333 px, "testa telaio" ±1,25, e ne avanzano 0,083 px per lato (0,015 blocchi), 0,25 con il secondo strato della skin.

### 5.2 Quanto si vede

Pixel della testa del pilota, 960x540, 4 blocchi, solo pelle. "Attorno": il massimo su 72 viste (24 direzioni, altezze 1,62, 3,5 e 7); fra parentesi in quante se ne vedono almeno 40 [misurato: `strisce.py`, `rimedi2.py`, `rimedi3.py`].

| Accovacciato, senza torso | Di fronte, sguardo in giù 0 / 15 / 30 | Attorno, 0 / 15 |
|---|---|---|
| segnaposto, nudo | 0 / 0 / 350, dalla finestra | 2 / 31 di lato e da dietro (60-300 gradi) |
| **vera, nudo** | 52 / **92** / 1100 | **660 (48) / 818 (51)** |
| vera, con l'elmo | 8 / 0 / 200 | 253 (27) / 274 (31) |
| in piedi, per confronto | 1056 / 1976 / 2700 | solo dalla finestra |

- Il conto ridà **esattamente i 92 pixel dello spike 3** e lo 0 del segnaposto guardato nel client (D:727): sono due conferme indipendenti.
- In terza persona da dietro, guardando in giù di 30 gradi: 612 pixel nudo, 396 con l'elmo.
- Con il secondo strato della skin i numeri salgono: 931 e 1121 nudo, 856 e 969 con l'elmo.
- **Con l'elmo, il cappello della skin (x ±1,5) sta sullo stesso piano dei fianchi dell'elmo** (x ±1,5): 2,8-3,3 px² per lato, 700-890 pixel contesi di lato [misurato: `pilota_piani.py`, `pareggi.py`]. Nel client sfarfallerebbe [dedotto]. In piedi non succede.
- Con il torso montato non succede nulla: il pilota non si disegna.

### 5.3 Che cosa può toglierla

| Rimedio | Attorno, 0 / 15 | Da dietro | Che cosa costa |
|---|---|---|---|
| nessuno | 660 (48) / 818 (51) | 612 | — |
| "testa telaio" larga ±1,5 | 371 (29) / 333 (37) | 612 | cambia la forma e il cancello; con il secondo strato da 487 a 904 e da 456 a 1093, secondo chi vince il piano in comune a x ±1,5, che sfarfallerebbe [rimisurato]: **non risolve** |
| le ossa della tuta scendono un terzo | 941 (22) / 1080 (22) | 0 | cambia la posa accovacciata di tutta la tuta |
| pilota giù di 8,4 | 1421 (24) / 1805 (27) | 0 | il busto e le braccia entrano nel telaio, fino a 0,83 px |
| nascondere la testa | 0 | 0 | una condizione in `onModelPrepared`; dalla finestra mancherebbero al più 72 / 134 pixel di testa (580 guardando in giù di 60) |
| **pilota rigido con il busto della tuta** | 771 (7) / 891 (9), **tutti dalla finestra** | **0** guardando dritto o in giù; in su da 35 gradi no (sotto) | tre punti del client |

[misurato: `rimedi2.py`, `banda.py`, `dentro.py`, `nascondi.py`]

**Il pilota rigido con il busto**: accovacciato, il suo disegno si sposta di (0; −4,931; +5,753) px gioc. (y in su, z verso la schiena), cioè sta rispetto al busto della tuta dov'era in piedi. Vale esatto per la scatola del **busto**: il gioco non gira le braccia e la testa con il busto, quindi rispetto a dov'erano in piedi le braccia si spostano in media di (0; +0,27; −1,36) px gioc., 2,0 l'angolo peggiore, e la testa che guarda dritto di (0; −1,37; +1,44), 4,7 l'angolo peggiore; i loro perni di 1,0 [ricalcolato]. Il conto: il perno del busto della tuta scende da 72 a 62,4; quello del pilota, 12 sotto, gira di 0,5 radianti attorno a lui: (62,4 − 12·cos 0,5; 12·sin 0,5) = (51,869; 5,753), contro il 56,8 di oggi.
- La testa, guardando dritto o in giù fino a 30 gradi, si vede solo dalla finestra, come in piedi: di fronte 0 / 552 / 1632 pixel a 0, 15 e 30 gradi (a 60 gradi, 156 pixel altrove in 4 viste su 72). Busto e braccia non toccano `frameBody` (oggi le braccia entrano in 5 cubi, fino a 0,42 px). **Toccano però le gambe della tuta**, che accovacciate salgono nell'abitacolo ("anca" di 1,0 px, "nucleo coscia" di 0,85) e che il primo conto saltava: con il pilota rigido "anca" e "nucleo coscia" entrano nelle braccia di 0,64 e 0,51 px e "anca" nel busto di 0,18; con il pezzo della gamba montato "coscia 14.5 M" entra nelle braccia di 1,03. Oggi il pilota, più in alto, non li tocca. Nella finestra, di fronte, si vedono 9-35 pixel di "anca" e 18-42 di "nucleo coscia" per lato, a 4 blocchi [rimisurato]. La testa, che tiene la sua direzione, entra nella parete dietro di 0,79 px guardando dritto e 0,27 a 15 gradi (oggi in 8-9 cubi, fino a 1,82). I piani contesi con l'elmo spariscono [misurato: `dentro.py`, `pilota_piani.py`].
- **Guardando in su**, accovacciati e senza torso, la testa del pilota rigido entra nell'alloggio della cella e da dietro si vede una striscia di pelle alta 2-5 righe sopra la cella, fra le lamelle: 0 pixel a 30 gradi, 100 a 35, 204-260 da 40 a 65 per chi guarda da 4,5 blocchi di altezza (un altro pesante) a 4 blocchi; da terra 11-34 da 35 a 70 e 270-378 a 80-85; con il secondo strato 168 già a 30 e 260-300 da 40 a 70 [rimisurato, 36 punti di vista per angolo]. Senza il rimedio la striscia non c'è: guardando in su la testa esce di lato, dal collo, e sempre meno (azimut 255: 240 pixel a 30 gradi, 70 a 45, 0 da 60). Il busto è già chino di 28,6 gradi: per questo comincia molto prima che in piedi (§3.5).
- **Dove si scrive**: `PilotPose.onScale` (`client/PilotPose.java:241-249`), che aggiunge lo spostamento; `SuitLayer.render` (`client/SuitLayer.java:48-55`), che lo toglie alla tuta; `PilotPose.handShiftPx` (:125-128), che lo toglie all'oggetto in mano. `SuitDraw.draw` toglie solo la y: la z si può togliere in `SuitLayer`, fra un `pushPose` e un `popPose`, senza toccare `SuitDraw`.
- **Attenzione alle corse finali.** `PilotPose` e `SuitLayer` disegnano anche il telaio di oggi. La regola di §14.10 della bozza (se cambia codice comune del disegno, si rifanno tutte le sequenze) non li nomina, ma il motivo vale anche per loro: o un JUnit prova che per il telaio di oggi lo spostamento è lo stesso numero, uguale al bit, come `SuitCameraTest` per la telecamera, o si rifanno tutte.
- **La condizione** è `player.isCrouching()`, la stessa con cui il gioco prepara il modello [bytecode: `PlayerRenderer.setModelProperties`], e lo spostamento è un dato di `BuildLook`, zero nel telaio di oggi. Nessun mixin nuovo.
- **La prova**: un JUnit puro che mette la scatola del **busto** del pilota accovacciato nel sistema del busto della tuta e la vuole dov'era in piedi (con i numeri arrotondati a 4,931 e 5,753 lo scarto è 1,1e-4 px gioc.), e i perni di testa e braccia entro 1,01: volere ferme tutte e quattro le scatole fallirebbe per tre. Più uno scatto accovacciato in `m4p1`, da dietro e guardando in giù di 30 gradi: fino a 15, da dietro, sono 0 pixel anche senza il rimedio (a 6 blocchi 72 a 20 gradi, 288 a 30, 94 a 40, 22 a 60 [rimisurato]).

## 6. Scelte per il design, con il consiglio

1. **Facce sovrapposte**: "nessuna coppia con una parte che si vede", non "nessuna". Alla lettera la geometria approvata cadrebbe 63 volte. Codice: i tre rilevatori del pacchetto, con uscita 1.
2. **Chiusura**: il riempimento a celle con due aperture nominate, al posto dei raggi. È più severo (42 cubi contro 19), esatto, e costa un decimo di secondo.
3. **La fessura**: lasciarla, con il suo nome nel controllo. Allungare il pavimento crea due sovrapposizioni visibili e cambia il 73 % dell'atlante. Se un giorno si chiude, con i tre cubetti e dopo il cancello.
4. **Testa a 20 gradi**: lo stesso margine del pilota da fermo, 0,5 px gioc. Prove negative 25 e 32 gradi.
5. **Collegamento**: su tutto il telaio insieme, con il contatto fra cubi ruotati, perché è anche la guardia sul segno delle rotazioni.
6. **JUnit dell'abitacolo**: le quattro scatole del pilota con i margini, non la scatola dell'abitacolo con il soffitto a 22,75.
7. **Scala e sollevamento**: una prova che lega i numeri del generatore a `BuildLook.HEAVY`.
8. **Facce mai viste**: tenerle, per il cancello.
9. **La testa accovacciata**: il pilota rigido con il busto, in questo pezzo, perché è la grafica nuova a scoprirla e la risposta alla domanda 6 è che il pilota si vede. Il suo prezzo: guardando in su da 35 gradi, da dietro si vede una striscia della testa sopra la cella (§5.3). Ripiego: nascondere la testa accovacciati, una riga. Se si preferisce non toccare il Java, si accetta, ma la checklist deve dire "la testa del pilota esce dal collo", non "due strisce".
10. **Il cancello della geometria**: le eccezioni sono tre, identificatore, `visible_bounds*` (pacchetto 3, 3, [0; 1,25; 0]; mod 4, 6, [0; 3; 0]) e gli elenchi `cubes` vuoti, come dice già la bozza §14.3.

## 7. Rischi

- **Accovacciati senza torso** la grafica vera si vede peggio del segnaposto. Chi guarda solo di fronte vede due strisce e non se ne accorge.
- **Prove negative che non sono negative**: 89 piastre del torso su 98, tolte, non fanno fallire i raggi del pacchetto. Ogni prova deve nominare il suo cubo.
- **Le scatole allineate mentono sui cubi ruotati** nei due sensi: falsi allarmi (gli spallacci nell'abitacolo) e difetti non visti (il segno delle rotazioni).
- **I margini del pilota si toccano con l'uguaglianza**: senza la tolleranza di 1e-6 un arrotondamento fa fallire il controllo. Sul `.geo.json`, a quattro decimali, ne serve una da 1e-4.
- **I controlli riconoscono i cubi dal nome**, le prove negative anche: se il generatore ripulito li traduce, si traducono insieme (RG§10.2).
- **Il conto dei pixel** non ha la luce, le ombre né i colori del gioco: vale per dove si vede la testa, non per quanto si nota.

## 8. Frasi sbagliate o superate

| Dove | Dice | È |
|---|---|---|
| D:267 (§4.1, punto 7) | "nessuna faccia sovrapposta, anche fra cubi ruotati" | nessuna **che si veda**: 63 coppie sepolte |
| D:267 | "chiuso da ogni lato con il torso montato" | salvo la fessura davanti al pavimento |
| D:267 | "Del controllo delle giunzioni del pacchetto si riscrive ciò che serve: … nessuna faccia sovrapposta" | sul modello vero le guarda solo `genera.py`, e stampa soltanto |
| D:659-660 (§10.3) | "A 20 gradi resta 0,34 pixel … il margine di 0,5; con la testa a 20 gradi il margine è 0,34" | unità diverse: 0,34 è in px del modello, 0,5 in px del giocatore. A 20 gradi la distanza vera è 0,89 px gioc., e il margine di 0,5 regge fino a 24 |
| D:157 (§3.2) | "la sua testa lo tocca girandosi, già da 20 gradi" | da 8 gradi di lato, da 4 in su o in giù |
| D:160 (§3.2), D:655 (§10.3) | "due strisce sottili ai lati della testa del telaio"; "Con l'elmo non si vede nulla" | vero solo di fronte e guardando in giù di 15 gradi; di lato fino a 818 pixel, 274 con l'elmo |
| D:654 (§10.3) | tre volte tanto nel mondo [dedotto] | [bytecode], le due versioni |
| D:644 (§10.3) | "Da dietro non si vede mai (0)" | vero per la propria telecamera (0 a ogni angolo); per chi sta dietro, vero fino a circa 65 gradi verso l'alto, poi fino a 217 pixel |
| D:727 (§11) | il busto del segnaposto copre le strisce [dedotto] | [misurato]: 0 pixel di fronte |
| D:498 (§6.3) | uguale "salvo l'identificatore" | anche `visible_bounds*` e gli elenchi `cubes` vuoti |
| Ric:209-210 | `genera.py`, `verifica.py`, `controlla_giunzioni.py` non eseguiti | eseguiti e passano: il generatore predefinito rifà i file byte per byte, facce sovrapposte 0. Con `CELLA_ROSSA = True` provato anche quello (RG§6). Restano non provate `SCALA = 1` e `ROTAZIONI = False`, che non servono |
| Ric:214 | la testa del pilota che gira tocca "da 30 gradi" | da 8 di lato |
| bozza §14.7, RJ§8 punto 8 | abitacolo con il "soffitto a 22,75" | con gli ingombri segnala ancora 4 cubi per stato (§2.6) |
| bozza §14.11, RP§4.1, §4.3 e §5 | restano a occhio "le due strisce" | §5.2 |
| RS§3.5 | "margine 0,34" per la testa a 20 gradi; prova negativa "tolta una piastra del torso" | la stessa svista di unità di D:659; la prova vale per 9 cubi su 98 |

## 9. Che cosa resta aperto

| Domanda | L'osservazione che la chiude |
|---|---|
| quanto si nota nel client la testa che esce dal collo, e se il cappello sfarfalla contro l'elmo | due scatti con la grafica vera, accovacciati senza torso: di lato (90 gradi) nudo, e con l'elmo e una skin con il cappello |
| se si nota che le anche della tuta entrano nelle braccia del pilota rigido (§5.3) | uno scatto accovacciato di fronte, dalla finestra, con e senza i pezzi delle gambe |
| se il pilota rigido con il busto sta bene con l'oggetto in mano | uno scatto accovacciato con il piccone, prima e dopo: il manico deve restare nello stesso pugno |
| se al proprietario dà fastidio la testa che esce dalla schiena guardando dritto in su | un passo della checklist: F5 da dietro, telaio nudo, da fermi, girando lo sguardo di una quindicina di gradi (accovacciati a −52, in piedi a −79), perché con il corpo dritto non si vede; e il secondo giocatore, 4 blocchi alle spalle, sguardo a −85 |
| se i tre cubetti della fessura, con un generatore di numeri a parte, lasciano uguale il resto dell'atlante | il generatore eseguito così, confronto texel per texel: atteso, solo la fascia del telaio [dedotto] |

## 10. Come rifare i conti

Gli script stanno in `<cartella>/script`, le uscite in `<cartella>/out`; si lanciano con `python3 -I <script> <cartella>/script <geo> <nomi>`. I principali: `geom.py` (cubi, assi separatori, coppie di facce), `raggi.c` con `cray.py` (raggi), `prototipo.py` e `proto2.py` (i controlli con le prove negative), `allaga.py` (celle), `segno.py`, `neg_pacchetto.py`, `neg_chiuso.py`, `coppie.py`, `chiuso2.py`, `mai2.py`, `pilota.py`, `pose.py`, `strisce.py`, `rimedi2.py`, `junit_porta.py`. Nessuno va nel repository così com'è: sono strumenti di misura, non controlli.
