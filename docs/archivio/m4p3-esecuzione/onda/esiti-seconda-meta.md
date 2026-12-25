# Ultima revisione della 4p-3, seconda metà: giudizio di chi coordina

## Lente `misure` (testa `fd2a079`, `finale-lente-misure.md`)

Un rilievo, nessuno sul gioco. I conti dei controlli, le soglie, il riferimento calcolato e la chiusura delle corse reggono: quattordici cose seguite fino in fondo e trovate giuste.

| Rilievo | Secondo lettore | Deciso |
|---|---|---|
| `misure-1`: al buio nessun controllo vede le luci di una tuta spenta disegnate a luce piena | confermato, minore, da correggere prima dell'unione | accettato: voce dell'ondata, con la soglia passata come argomento e un nome suo (`braci`) |

Minori rimandati: 13, 14, 26, 28, 30, 31, 32 nell'ondata; 27 può restare (lo rifiutano le righe di `WORN_RECT`); 29 cade, la frase è giusta.

Non controllato, con chi lo chiude: i riquadri e `REF_MAX` sulle varianti non ancora girate (le corse finali); la regressione della luce piena nel client vero (il rosso della voce `misure-1`); la durata di `arm_measure.sh --selftest` (15 s scritti, 44-50 misurati a macchina carica: si misura a macchina libera, alla chiusura).

## Lente `portata` (testa `641537b`, `finale-lente-portata.md`)

La portata degli oggetti fa ciò che chiede §14.15 sulle quattro varianti: regola, agganci, test, passo della barca e controllo (e3) hanno retto alle prove contrarie. Due rilievi, nessuno di codice.

| Rilievo | Secondo lettore | Deciso |
|---|---|---|
| `portata-1`: chi ha già fatto il passo 24 della `m4p1` con i jar di prima non prova mai il secchio con quelli nuovi | confermato, minore, prima dell'unione; quattro precisazioni | accettato con le precisazioni: ripresa del Task 13, voce 9 |
| `portata-2`: su 1.20.1-forge, nel pesante, cartelli e menu dei blocchi molto in alto si chiudono da soli, e nessuno lo dice | confermato, minore, di prima della parte; due correzioni al rilievo, quattro al testo | accettato come limite da scrivere in `docs/compat.md`: voce 16 dell'ondata. Nessun codice: scartare la mira come su Fabric toglierebbe le costruzioni in alto, che è peggio |

Minori: 22 nell'ondata; 23 e 24 potevano restare, ma sono già nell'elenco e costano poche righe (il 24 è un commento: il jar non deve cambiare, e lo controlla chi coordina); 25 resta.

Non controllato, con chi lo chiude: il limite dei cartelli nel client vero (nessuno: è letto nel bytecode e il testo lo dice); il secchio nel jar di produzione di 1.20.1-fabric (passo 24 della checklist `m4p1`, sul PC); un'altra mod sulla stessa costante e la latenza di rete (nessuno).

## Lente `requisiti` (testa `641537b`, `finale-lente-requisiti.md`)

Ogni promessa di §14 è fatta nel codice ed è tenuta da un test, da un controllo sugli scatti o dal generatore, oppure è dichiarata come cosa da guardare. Nessun ruling è contraddetto, nulla delle parti prima si è rotto in silenzio. Un rilievo.

| Rilievo | Secondo lettore | Deciso |
|---|---|---|
| `requisiti-1`: "si vede intero, piedi compresi" (`README.md:11` e tre checklist) è falso guardando dritto | confermato, minore, prima dell'unione; frasi diverse da quelle proposte | accettato con le frasi del secondo lettore: `README.md` alla voce 17 dell'ondata, le checklist nella ripresa del Task 13, voce 10 |

Non controllato, con chi lo chiude: lo spettatore che segue chi è nel pesante e i fotogrammi al secondo (passi 20 e 18 della checklist, sul PC); la portata in creativa nel client vero (la regola è provata da `SuitReachTest`); le corse delle altre varianti e i server dedicati (Task 12).

**Per il messaggio finale**: con una tinta sola sulle due zone la differenza di luce fra i due telai sparisce (la bozza non lo dice).

## In tutto

Tre lenti, quattro rilievi, tutti minori, tutti confermati e accettati; nessuno cambia il gioco o la grafica.
