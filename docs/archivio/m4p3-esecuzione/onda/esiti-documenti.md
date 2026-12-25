# Ultima revisione della 4p-3, i documenti: giudizio di chi coordina

## Lente `mancante` (testa `54165cd`, `finale-lente-mancante.md`), letta alle 03:30 UTC del 25/12

Nulla nel gioco, nella grafica, nelle immagini o nei messaggi dei commit che fermi l'unione; nessun dato personale. Tre rilievi, tutti confermati dal secondo lettore.

| Rilievo | Secondo lettore | Deciso |
|---|---|---|
| `mancante-1`: la fonte del modello è rimandata a "prima di pubblicare la mod", ma il repository è pubblico e il modello c'è già | confermato, importante; precisazioni sulla domanda e sui posti | accettato. Controllato da chi coordina nella guida del servizio: piano gratuito = CC BY 4.0, con il credito; a pagamento = nessun obbligo. Domanda al proprietario subito, in chat (ruling E25); testi corretti nella checklist (domanda 4) e nel design (§3.11, §3.12 domanda 10, §11 punto 11, §13, §15); LEGGIMI e mappa da chi coordina. Il nome del servizio non entra finché non risponde |
| `mancante-2`: il design promette che l'impronta delle ossa ferma un cubo girato al contrario, ma dal Task 7 `check_art.sh` la stampa soltanto | confermato, minore; prova rifatta; due strade | accettato, con la strada che chiude il buco: `check_art.sh` torna a confrontare le tre impronte (ruling E24). Provato: con "knee spur" girata e i file rigenerati lo script di prima dice `OK art`, quello nuovo `FAIL` |
| `mancante-3`: `docs/arte/README.md:7` dice "unica eccezione", ma il pesante è la seconda | confermato, minore; la riga 7 stessa, e §1.4 e non §2 | accettato con le due precisazioni |

Le correzioni le ha scritte chi coordina, direttamente sul ramo (ruling E26); le rileggono le lenti `checklist`, `intorno` e `design` e la ri-revisione dell'ondata dei documenti.

Da non dimenticare alla chiusura, dalla stessa lettura: `docs/memoria/mappa.md` deve elencare checklist, sequenza, generatore, studi e anteprime della 4p-3; nel messaggio "arrotondamenti del disegno" e non "della scheda video"; il costo di E11.

Non controllato, con chi lo chiude: gli scatti di riferimento nuovi (blocchi PNG, e aperti uno per uno: Task 12); gli scatti `china-*` di 1.20.1-forge e 1.21.1-neoforge (Task 12); i controlli corretti dall'ondata rifatti sugli scatti finali (E21); il resto aspetta il PC o è accettabile.

## Lenti `checklist`, `intorno` e `design` (testa `a8d3322`), lette alle 04:34 UTC del 25/12

Nessun difetto nel gioco, nella grafica o negli strumenti. Dodici rilievi, uno importante; undici confermati dal secondo lettore, uno smentito. Corretti tutti in `ee948df`, solo testi.

| Rilievo | Secondo lettore | Deciso |
|---|---|---|
| `checklist-1` (importante): il passo 5 lascia il pesante addosso e i passi 6-8 guardano dal posto sbagliato | confermato; manca anche il passo 19 | accettato con la sua aggiunta: `wear off` in fondo al 5 e all'inizio del 19 |
| `checklist-2`: il passo 17 comincia nella vasca e lascia la notte | confermato, minore | accettato: `/tp` fuori dalla vasca; il mezzogiorno si rimette prima di uscire dal mondo |
| `intorno-1`: il README dice originale anche l'estetica | confermato, minore; meglio togliere la parola | accettato, ruling E29; va detto al proprietario |
| `intorno-2`: "scatole allineate agli assi" | confermato, minore | accettato con il testo del secondo lettore |
| `intorno-3`: "qui sotto" per un titolo che sta sopra | confermato, minore | accettato |
| `design-1`: §11 rimanda ancora la fonte alla pubblicazione | confermato, minore | accettato |
| `design-2`: facce più vicine a 0,05 e non 0,0625, e il margine non lo tiene nessun controllo | confermato, minore | accettato |
| `design-3`: con un'altra distanza della telecamera cade anche `accovacciato` | confermato, minore; mancano i due JUnit e gli scatti | accettato con l'aggiunta; l'elenco sta in §14.8 |
| `design-4`: la checklist promette per la 4e ginocchia, gomiti e pistoni | confermato, minore; anche il passo 15; niente voce in §15 | accettato come dice il secondo lettore |
| `design-5`: 586 dato per misurato, ma è 588 | confermato, minore | accettato |
| `design-6`: §3.11 non nomina `LICENSE` | confermato, minore, non urgente | accettato, anche nella domanda 4 della checklist |
| `design-7`: §13 dà tre righe a `visuale` | smentito: §13 racconta la 4p-2 | scartato in §13; mezza frase in §15, dove si parla della telecamera |

Con le correzioni va una misura di chi coordina: `arm_measure.sh --selftest` dura 19-20 s, non "circa 15".
