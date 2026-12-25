# Correzioni al generatore del pesante (ultima revisione della 4p-3, prima metà): rapporto

**Stato: fatto.** Sei voci su sei, in tre commit sul ramo `m4p3-corregge-generatore` (da `fc3a4e2`), non inviati.
Le tre impronte sono quelle approvate dopo ogni commit, i tre controlli sono verdi su ognuno, `src/` non è toccata.
Le prove del selftest restano 42 e nessun numero dei casi che c'erano è cambiato.

| Commit | Voci | Atlante / maschera / ossa | `check_sources`, `check_data`, `check_art` |
|---|---|---|---|
| `c6988bf` | G1, G2 | `3f9fa27f174102e5` / `6de9c9050a11c682` / `084f9a230016c2fd` | verdi |
| `6497ad7` | G3, minore 21 | le stesse | verdi |
| `d9d8fcb` | G4, minore 20 | le stesse | verdi |

I tre file scritti da `heavy.py` sono anche uguali byte per byte a quelli in `src/main/resources`.

Le prove citate stanno in `final-fix-generatore-prove/`: le uscite (`*.txt`) e gli script che le hanno fatte. Quelli che
guastano qualcosa lavorano su copie dell'albero, mai sul checkout. `prove.py` esegue solo alcune prove del selftest e ne
elenca tutti i casi.

## Da sapere prima di unire

1. **Una faccia tenuta solo per la copia è più scura.** Con G1 la faccia resta, ma i suoi texel si dipingono dal lato
   dichiarato, dove un cubo la copre, e l'ombra la scurisce anche dall'altro lato. Luminosità media prima del tono e
   dell'usura: con la staffa da 104 a 67, con la targa da 90 a 72, con il coperchio da 78 a 47 (`g1-ombra.txt`). Oggi
   nessun cubo è in questo caso (le impronte non cambiano). Con il coperchio a sinistra invece di destra la faccia che si
   vede resta a 78: chi aggiunge un pezzo da un lato solo può evitarlo così. Non l'ho toccato: è pittura, e la lista non
   lo chiede.
2. **Il design §14.6 non elenca la regola nuova** (le parole di un cubo). `docs/` è fuori dai miei file.
3. **Il grafo in `graphify-out/` è indietro rispetto al codice** di questi tre commit.

## Voce per voce

### 1. G1, `cull`: una faccia cade solo se è coperta da tutti e due i lati

Anche le copie passano dal primo giro; nel secondo l'originale riprende le facce che servono alla copia, specchiate, e
la copia prende le sue. Le decalcomanie restano fuori. La docstring dice la regola nuova.

Rosso, con `surfaces.py` di `fc3a4e2` (`g1-g2-rosso.txt`):

```
CADE un coperchio sul solo pomello di destra: 2 problemi invece di 0: "antenna knob" senza la faccia up; "antenna knob*" senza la faccia up
CADE un cubo contro la sola spalla destra: 2 problemi invece di 0: "shoulder socket" senza la faccia east; "shoulder socket*" senza la faccia west
```

Verde: tutti i 18 casi della 35 (`g1-g2-verde.txt`). Il caso della decalcomania con `sym` e una faccia sola passa anche
con il codice di prima, com'è giusto: serve a fermare una correzione che la riporti a sei facce. Tolta la condizione
sulle decalcomanie cade: "2 problemi invece di 0" (`g1-g2-mutazioni.txt`).

Facce tolte che restano scoperte, contate con `buchi.py` (`g1-un-lato-prima.txt`, `g1-un-lato-dopo.txt`):

| Aggiunta da un lato solo | Prima | Dopo |
|---|---|---|
| staffa | 1 (980 punti su 1120) | 0 |
| targa | 6 (il pettorale 640 su 1664, e tutto un altro cubo) | 0 |
| coperchio | 6 (la turbina 960 su 1024, e tutto un altro cubo) | 0 |

### 2. G2, `end_overlaps`: nessuna copia si salta

Le due condizioni sono quelle della lista. Un difetto specchiato conta 2, e la docstring di `overlaps` lo dice.

Rosso (`g1-g2-rosso.txt`):

```
CADE lo stesso a sinistra: 0 problemi invece di 1:
CADE uno per lato, e quello di destra coperto: 0 problemi invece di 1:
CADE una sbarra in croce con la sua copia: 0 problemi invece di 2:
```

Verde (`g1-g2-verde.txt`). La croce è a 30 gradi e non a 45: a 45 le due sbarre sono perpendicolari e il codice di prima
le vedeva già. Saltare solo la coppia di due copie, il rimedio più stretto, fa cadere il secondo caso.

Prove a caso, con una copia di `acaso.py` (seme 11, le stesse 117 aggiunte sui due alberi, `g1-g2-acaso-*.txt`). Prima:
8 aggiunte con un buco, 3 delle quali senza nessuna segnalazione, e 10 sovrapposizioni perse su 76. Dopo: 0 e 0, nessun
falso allarme.

### 3. G3, le parole di un cubo

`checks.known_words()`, la prima regola di `check()`: parte, zona, materiale (decalcomanie a parte) e facce dei
dettagli, un problema per parola con il cubo e la parola. Le copie specchiate non contano una seconda volta. Non chiede
un materiale grigio nelle zone tinte. `octagon` si ferma con un `ValueError` che dice la fetta e la chiave. È la sola
forma di `shapes.py` che divide i dettagli per parte: `slab` li prende per faccia, `disc_x` ha i suoi.

Rosso: `AttributeError: module 'heavy_design.checks' has no attribute 'known_words'`. Con una regola vuota al suo posto,
caso per caso (`g3-m21-rosso.txt`):

```
CADE una parte che non esiste: 0 problemi invece di 1:
CADE una zona: 0 problemi invece di 1:
CADE un materiale: 0 problemi invece di 1:
CADE la faccia di un dettaglio: 0 problemi invece di 1:
CADE la stessa in una forma di due scatole: 1 problemi invece di 2: [KeyError nudo] 'soth'
CADE una parte che l'ottagono non ha: 0 problemi invece di 1:
CADE una faccia senza la sua parte: 0 problemi invece di 1:
CADE una parte senza la sua faccia: 0 problemi invece di 1:
```

Verde: tutti i 23 casi della 31 (`g3-m21-verde.txt`), e zero problemi sul modello com'è. Che cosa dice `heavy.py`
(`g3-parole-prima.txt`, `g3-parole-dopo.txt`):

| Parola sbagliata | Prima | Dopo |
|---|---|---|
| parte `torso` | uscita 0, 1519 cubi invece di 1527 | `FAIL: cubo torso "pectoral": parte sconosciuta "torso"` |
| zona `p3` | uscita 0, 1519 cubi invece di 1527 | `FAIL: cubo body "pectoral": zona sconosciuta "p3"` |
| materiale `plat` | `KeyError: 'plat'` | `FAIL: cubo body "pectoral": materiale sconosciuto "plat"` |
| faccia `nort` | uscita 0, il dettaglio non c'è | `FAIL: cubo body "pectoral": dettagli su una faccia sconosciuta "nort"` |
| `F3:north` nell'ottagono | uscita 0, il dettaglio non c'è | `FAIL: fetta arm ring 1: dettagli su "F3:north", che non comincia con M: F1: F2: B1: B2:` |

### 4. G4, i testi dicono quello che le prove fanno

- `README.md`, paragrafo di `HeavyGeometryTest`: le due frasi della lista. Le ho confrontate con il test: un vertice
  scritto a mano per un cubo che gira su z e uno per un cubo che gira su x; le ossa sinistre specchio delle destre; ogni
  cubo ruotato con il suo specchio.
- La 38 e la 35 cercano il cubo con `find()`, che se manca si ferma con una `Premise` e il nome. `changed()` dice quale
  cubo manca quando lo si cerca con `named()`.

"antenna knob" con un altro nome in una copia (`g4-rinomina-prima.txt`, `g4-rinomina-dopo.txt`):

```
prima  37: premessa non valida: nel pesante non c'e' piu' il cubo da cambiare
       38: eccezione inattesa: StopIteration:
dopo   35, 37, 38: premessa non valida: nel pesante non c'e' piu' il cubo "antenna knob"
```

Ho rifatto la prova con tutti gli altri nomi che le prove 31-38 cercano: ognuna dice quale manca.

### 5. Minore 20, la prova 40 guarda gli argomenti

Le regole finte si segnano gli argomenti, e la prova li confronta con quelli giusti chiamata per chiamata: `closed` due
volte, con i suoi due gruppi di aperture. Guarda anche che i problemi di ogni chiamata escano da `check()`. Una regola
nuova va scritta nella sua tabella, o la prova cade dicendone il nome.

`check()` guastata in 17 modi (`m20-mutazioni-prima.txt`, `m20-mutazioni-dopo.txt`). La prova di prima ne lasciava
passare 9, e sei degli altri otto li fermava per caso, senza dire la regola. Adesso cadono tutti con il nome:

```
senza la seconda closed      prima: passa
                             dopo:  closed: chiamata 1 volte invece di 2
connected con tutta la tuta  prima: un cubo nella testa del pilota: 2 problemi invece di 1
                             dopo:  connected: chiamata con altri argomenti
tilted_head con tutta la tuta  prima: la pittura e' stata chiamata 0 volte invece di 1
                             dopo:  tilted_head: chiamata con altri argomenti
```

Le due `closed` scambiate di posto, che non è un difetto, passano.

### 6. Minore 21, gli errori di un dettaglio

"Non ci sta" resta solo per un `IndexError` su una faccia con un lato di un texel. Per ogni altro `IndexError`,
`ValueError` o `TypeError` il messaggio dice dettaglio, faccia, cubo, misura ed errore vero. Il dettaglio sconosciuto è
com'era.

Rosso (`g3-m21-rosso.txt`):

```
una riga che non c'e'          dettaglio "selftest_word" sulla faccia north di body "selftest": in 4x4 texel non ci sta
una forma sbagliata            operands could not be broadcast together with shapes (4,4,3) (5,)
louver senza il suo argomento  [TypeError nudo] louver() missing 1 required positional argument: 'count'
```

Verde (`g3-m21-verde.txt`), per esempio:

```
dettaglio "louver" sulla faccia north di body "selftest", di 4x4 texel: TypeError: louver() missing 1 required positional argument: 'count'
```

Tutte e 40 le parole, con gli argomenti che il modello usa, su facce da 1x1 a 12x12: si fermano solo `knee`, `louver` e
`sensor`, e solo con un lato di un texel (`m21-misure-dettagli.txt`).

## I numeri delle prove

Nessun numero dei casi che c'erano è cambiato (`casi-confronto.txt`): la 31 va da 11 a 23 casi, la 35 da 10 a 18, le
altre sono uguali. I tre casi "alto un texel" e "largo un texel" della 31 chiedono in più le parole "non ci sta". Nel
diff non c'è nessuno dei numeri fissi (257, 8088, 7656, 1527, 4763, 2602).

Ogni pezzo delle correzioni è tenuto da una prova: l'ho guastato e un caso è caduto (8 modi per G1 e G2, 12 per G3 e il
minore 21, 17 per il minore 20).

## Controlli finali, su `d9d8fcb`

```
$ bash tools/check_sources.sh
OK sources
$ bash tools/check_data.sh
OK data
$ bash tools/check_art.sh
OK names: 47 casi
atlante 3f9fa27f174102e5
maschera 6de9c9050a11c682
ossa 084f9a230016c2fd
OK art
$ git diff --stat fc3a4e2c71d48735c836cdf61eb0059265bb3bbf -- src
(vuoto)
```

Uscita 0 per tutti (`controlli-finali.txt`). `selftest.py`: `OK selftest: 42 difetti su 42 segnalati, premesse valide`. I
tre controlli sui primi due commit li ho eseguiti dopo, su copie estratte con `git archive`
(`controlli-primi-due-commit.txt`). Niente Gradle, client o server.

## Non previsto dalla lista

- **Cubi ruotati in `cull`.** La lista tiene fuori le decalcomanie; ho tenuto fuori anche i cubi ruotati, che non passano
  dal primo giro: uno con `sym` e una faccia sola tornerebbe a sei. Ha il suo caso nella 35.
- **Una faccia sbagliata in `slab` o in `octagon`** (`M:nort`) usciva come `KeyError` senza il cubo, prima di arrivare
  alla regola. `outer_details` ora la lascia passare, e la segnala `known_words()`.
- **`octagon` rifiuta anche `north` senza la parte e `M` senza la faccia**: si perdevano allo stesso modo.
- **L'ordine nella prova 40.** Il confronto degli argomenti viene prima delle esecuzioni di `heavy.py`: dopo, alcuni
  guasti le avrebbero fatte cadere per prime, senza il nome della regola.
- **Lasciati stare, perché fuori dalla lista:** la 30 cerca un osso per nome e, se non c'è, esce con `StopIteration`; una
  decalcomania con un nome che `atlas.py` non conosce esce con un `KeyError` che dice quel nome.
- **Un mio errore, rimediato.** La prima volta ho eseguito `buchi.py` dalla cartella del secondo lettore, e Python ci ha
  lasciato un `__pycache__` con un file. L'ho tolto e da lì ho usato copie; i suoi file non sono cambiati. `un_lato.sh`
  cerca quelle copie in una cartella `lettore/` accanto a sé, che qui non c'è.
