# Task 12: le quattro varianti, gli scatti di riferimento, i server dedicati. Rapporto

Fatto da chi coordina. Codice delle corse: `641537b` (clone `finali-clone`), che per `src/` e per i jar è uguale byte per
byte alla testa del ramo: le correzioni venute dopo (seconda metà dell'ondata, Task 13) toccano script di prova,
controlli e documenti. I quattro jar della CI su `20a1c6b` sono identici a quelli costruiti qui.

## Le sedici corse

Una alla volta, con il posto (`posto.sh`), a cache calde, con letture e controlli leggeri accanto. Tutte a 0 al primo colpo.

| Variante | `m4p3` | `m4p1` | `m4p2` | `m4d` |
|---|---|---|---|---|
| 1.21.1-fabric | 196 s | 515 s | 234 s | 356 s |
| 1.20.1-fabric | 133 s | 473 s | 221 s | 349 s |
| 1.20.1-forge | 139 s | 510 s | 237 s | 377 s |
| 1.21.1-neoforge | 142 s | 504 s | 226 s | 354 s |

Le singole esecuzioni del client ("fatto in N s" nei log): `m4p3` 188, 126, 132, 135; `m4p1` A 240, 227, 234, 237, B 87,
78, 86, 87, C 165, 149, 166, 160; `m4p2` 214, 200, 216, 210; `m4d` A 226, 223, 236, 222, B 103, 100, 112, 107 (nell'ordine
della tabella).

## I valori

`python3 -I modelli/tabella-finali.py <corse>` li stampa tutti. Uguali sulle quattro varianti: `sagoma`, `oggi` (0 su
12 762), `cella` 588, `controllo`, `criteri` (23 893 pixel, 4,61 %), `nudo`, `solo-tuta`, `mappa`, `mancino`, `mosso`,
`bordo`, `visuale`, `telecamera`, `torso` 0, `china-retro` 0; in `m4p2` `icona`, `luci-giorno`, `luci-buio`, `bordi`,
`scelta`; in `m4p3` le luci e gli occhi. Diversi, tutti nelle soglie e nessuna soglia cambiata:

- `fronte` e `retro` di `m4p3`: 15 e 23 pixel sulle due 1.21.1, 16 e 24 sulle due 1.20.1 (ammessi 30);
- `indossato`: 21 567-21 626 pixel, larghezza 197-205, perché le braccia oscillano; righe 234 e 459 e rapporto 0,98 uguali;
- `finestra`: 2364-2440 pixel nello stesso riquadro `58x65+451+308`;
- `accovacciato`, di fronte: 1460-1499 pixel nello stesso riquadro `50x47+455+306`;
- `mira`: su 1.20.1-fabric il mezzo, il lontano, l'alto, il pulsante, il secondo supporto e il caso a carponi sono `MISS`, come
  atteso: lì gli scarti della mira non puntano ciò che il server rifiuterebbe (design §3.4, §10.2);
- `anteprima` di `m4p2`: le differenze fra gli angoli cambiano di 8-14 pixel fra 1.20.1 e 1.21.1.

**Il pesante piazzato contro i suoi file** (a mano, `suit_reference.py compare` su `piazzato-pesante`): 0 pixel sbagliati su
20 458 sulle quattro varianti.

**I controlli rifatti con gli script definitivi** (ruling E21), su copie degli stessi scatti, perché l'ondata ha cambiato
soglie e misure dopo le corse: `m4p3`, `m4p2` e `m4p1` sulle quattro varianti, dodici su dodici `OK`, 30 controlli per
variante, nessun KO. Con la misura nuova `braci`: 0 sui due pesanti spenti della fila, davanti e dietro, e 0 nella cella
spenta al buio.

## Gli scatti guardati

I 25 di ogni variante dell'elenco (13 di `m4p1`, 6 di `m4p2`, 6 di `m4p3`) e i sei `china-*`, su 1.20.1-forge e
1.21.1-neoforge, uno per uno: giusti. Il telaio dipinto di magenta è voluto, è la misura della sagoma.

**Gli scatti di riferimento** (`modelli/scatti-riferimento.sh`, commit `eb6774a`): 50, cioè 22 dei 24 della 4p-1 rifatti,
4 del pugno con gli oggetti interi, 12 dei 18 della 4p-2 rifatti e i 12 della fila; gli altri otto (il telaio di oggi e le
icone) sono quelli di prima. Pixel uguali a quelli della corsa; nei PNG solo `IHDR`, `IDAT` e `IEND`.

**I numeri nei documenti** (`modelli/numeri-finali.py`, 32 voci, più tre intervalli dei controlli in
`tools/client/README.md`), nello stesso commit: ricontrollate le 42 righe della tabella del Task 13.

## I server dedicati

Dalle 03:51 alle 04:00 UTC, uno alla volta, dal codice delle corse finali (`641537b`): quattro varianti su quattro escono con 0
al primo colpo. 1.20.1-forge 175 s, 34 controlli in 4 avvii; 1.20.1-fabric 131 s, 1.21.1-fabric 103 s, 1.21.1-neoforge 117 s,
28 controlli in 3 avvii ciascuna: **13 avvii, 118 controlli, nessun KO**.

- `nuova` (solo 1.20.1-forge): senza mondo e senza config, il file nuovo ha la sezione `heavy`, e senza quella è quello del
  22 dicembre byte per byte.
- `vecchia`: con la config di prima della 4p-2, nessuna riga "Config file" e il file resta com'è (stessa SHA-256).
- `telai`: un telaio di oggi e un pesante piazzati nascono con sei pezzi e la cella a 7777 RE, si salvano, il server si ferma
  da `stop`.
- `riletti`: dopo il riavvio i due telai si rileggono dal disco con gli stessi pezzi e la stessa cella, e 240 tick dopo ci sono
  ancora.
- `latest.log` e la console: `check_log.py` esce con 0 in tutti gli avvii.
