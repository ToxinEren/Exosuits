# Ultima revisione della 4p-2: i testi degli strumenti di prova, da correggere a corse finite

## S1. strumenti-4: `tools/client/m3c2_shots.sh:13`

- **Perché**: le ricette della mod sono dieci
- **Oggi**: riesce per ciascuna delle sette ricette
#                     della mod (riesce solo se il giocatore la conosce: la ha sbloccata il lingotto)
- **Testo**: riesce per ciascuna delle sette ricette
#                     della parte 3c-2 (riesce solo se il giocatore la conosce: la ha sbloccata il lingotto);
#                     quelle della stazione, del kit e del pesante le provano m4a, m4b e m4p2

## S2. strumenti-4: `tools/client/m3c2_shots.sh:72`

- **Perché**: ne sblocca dieci
- **Oggi**: il lingotto di rame sblocca le sette ricette (recipe take
- **Testo**: il lingotto di rame sblocca anche queste sette (recipe take

## S3. strumenti-4: `tools/client/README.md:125`

- **Perché**: nominava solo la stazione
- **Oggi**: l'ha sbloccata il lingotto; quella della stazione la prende `m4a_shots.sh`)
- **Testo**: l'ha sbloccata il lingotto; quelle della stazione, del kit e del pesante le prendono `m4a_shots.sh`, `m4b_shots.sh` e `m4p2_shots.sh`)

## S4. strumenti-3: `tools/client/README.md:60`

- **Perché**: con una build che non compila il log copiato è quello vecchio
- **Oggi**: `server.log` e `client.log` li copia solo se in questa esecuzione server e client sono partiti.
- **Testo**: `server.log` e `client.log` li copia se in questa esecuzione è partito il comando che avvia server e client: se la build non riesce, `server.log` è quello dell'esecuzione di prima su quella variante, e la ragione sta in `gradle-server.log` (design exoframe pesante §13).

## S5. strumenti-1: `tools/client/README.md:344`

- **Perché**: nel caso del server che muore la frase era falsa
- **Oggi**: uno scatto del menu principale non passa mai per buono.
- **Testo**: uno scatto del menu principale non passa mai per buono. Il server, invece, dopo l'ultimo comando non lo guarda nessuno: se si ferma durante i tre scatti finali, su 1.21.1 quegli scatti possono mostrare la schermata di disconnessione e l'uscita essere 0 (design exoframe pesante §13).

## S6. strumenti-2: `tools/client/README.md:328`

- **Perché**: la trappola è vera e il documento non la diceva
- **Oggi**: e uscire con `OK passi: <N>`, senza avviare nulla (vedi "Passi del client") |
- **Testo**: e uscire con `OK passi: <N>`, senza avviare nulla (vedi "Passi del client"). Va data solo a `client_shot.sh`: rimasta esportata nel terminale, `m3a`, `m3b`, `m3c_rules` e `m3c2` dicono OK in zero secondi senza avere provato nulla |

## S7. strumenti-1: `tools/client/README.md:360`

- **Perché**: lo dice già la lente: l'uscita e l'arresto non li guarda nessuno
- **Oggi**: - Pose da comandi e tasti diversi da quelli usati qui (correre, nuotare,
- **Testo**: - **La chiusura.** L'uscita del giocatore, l'arresto del server e il salvataggio del mondo vengono dopo il controllo dei log, e nessuno li guarda. Che il registro dei telai, indossati e piazzati, si scriva e si rilegga lo provano i test in mondo (`registryFileIsReadBack`, `heavyRecordIsSavedAndReadBack`), e che i telai piazzati tornino dopo un riavvio il server dedicato a fine parte (design exoframe pesante §13). Che un giocatore uscito con la tuta addosso la ritrovi quando rientra lo provano solo le checklist sul PC, per esempio `docs/test-in-gioco/m3b-entrare-e-uscire.md`, passo 40, e, con il pesante, `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`, passo 16.
- Pose da comandi e tasti diversi da quelli usati qui (correre, nuotare,

## S8. ultimi lettori: `tools/client/m3b_shots.sh:18`

- **Perché**: in due scatti del 24/12 si vede il giocatore alla sua misura, senza tuta e senza telaio, per al piu' un tick
- **Oggi**: (lo scatto a 0 s puo'
#                            essere ancora quello di prima della risposta del server)
- **Testo**: (lo scatto a 0 s puo'
#                            essere ancora quello di prima della risposta del server, o mostrare il
#                            giocatore senza tuta: gli slot dell'armatura arrivano al tick dopo)
