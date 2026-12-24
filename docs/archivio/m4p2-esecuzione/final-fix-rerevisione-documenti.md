# Rilettura dell'ondata di correzioni ai documenti della 4p-2

BASE `09dc157`, HEAD `48e6719`. Sola lettura, niente build. Sigle: P = `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, M3 = `2026-11-13-m3-telaio-design.md`, GEN = `2026-11-12-redstone-exoframes-design.md`, PIANO = `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md`, RIC = `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md`, CHK = `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`, M3B = `docs/test-in-gioco/m3b-entrare-e-uscire.md`.

Metodo: confronto automatico di ogni testo dell'elenco con il file a HEAD (38 alla lettera; 13 e 14 sono frasi da togliere, tolte; 4, 12, 19 e 21 confrontate parola per parola), lettura del diff parola per parola, controllo di apici, grassetti, parentesi, spazi finali e colonne delle tabelle sulle righe toccate.

## Finding Verdicts

- **1, 2, 3** — ADDRESSED: P:224, P:239, P:496.
- **4** — ADDRESSED: P:506. Ritocco "la grafica entra quando il sì arriva": stesso fatto, soggetto più chiaro.
- **5, 6, 7, 8** — ADDRESSED: P:508, P:730, P:992, P:946.
- **9, 10, 11** — ADDRESSED: P:1003, P:136, P:918.
- **12** — ADDRESSED: `docs/compat.md`:472-479. Ritocco "perla di ender": stesso fatto, stesso termine del resto dell'elenco.
- **13, 14, 15** — ADDRESSED: CHK:23 e CHK:262 (frasi tolte, senza resti), CHK:35.
- **16** — ADDRESSED: `README.md`:11.
- **17, 18** — ADDRESSED: P:931, P:935. Le due frasi di seguito riscritte ("nessuna delle tre altezze", "Lo spostamento non era voluto") non cambiano i fatti.
- **19** — ADDRESSED: P:974. "il conto di questo rilievo": stesso fatto.
- **20** — ADDRESSED: P:981.
- **21** — ADDRESSED: P:995. Cambia solo il separatore delle migliaia.
- **22, 23, 24** — ADDRESSED: `README.md`:39, P:1008, GEN:138.
- **25, 26, 27, 28** — ADDRESSED: PIANO:36-39, colonne uguali su ogni riga.
- **29, 30, 31** — ADDRESSED: RIC:151, RIC:292, RIC:415.
- **32, 33, 34, 35** — ADDRESSED: CHK:24, CHK:58, CHK:201, CHK:251.
- **36, 37, 38** — ADDRESSED: M3B:83, M3B:93, M3B:126.
- **39, 40, 41, 42** — ADDRESSED: P:999, P:32, P:417, P:559.
- **43, 44** — ADDRESSED: P:1006, M3:443.

## Frasi corrette fuori elenco

Erano false, incomplete o fuorvianti dopo le correzioni, e il testo nuovo regge:

- telecamera (P:43, P:190, P:347, P:361, P:431, `README.md`:11, CHK:30): con le voci 40-43 "fuori dai piani" e "in una parte dopo" non erano più vere;
- occhi rossi (P:23, P:41): coerenti con le voci 3, 5 e 7;
- telaio di oggi (`README.md`:11, PIANO:27): allineate alle voci 10 e 11 e a §12.13; "al più due tick prima" è in §12.7;
- ritorno dall'End (`docs/compat.md`:52, M3:478, M3:491): come la voce 44. Per M3:478 ho guardato `frame/SuitTick.java`: il cambio di dimensione da solo non fa partire la sincronizzazione, quindi "con un oggetto giocatore nuovo, al primo tick del record" è giusto;
- PIANO:707, "316 test": coerente con la tabella (voci 25-28) e con `README.md`.

Nessuna frase fuori elenco cambiata senza bisogno.

## New Breakage in the Fix Diff

None.

## Out-of-Scope Observations

Non bloccano.

- P:40 (§1.4) dice ancora "Nessuna differenza nel telaio di oggi", senza rimandare alle eccezioni di §2.6 e §12.13 (già segnalato nel rapporto).
- P:508, ultima frase (testo di prima): "la 9 apre lo spike 6" si legge come una condizione ancora da avverarsi, mentre la risposta alla 9 c'è dal 18/12. Non è falsa.
- CHK:294, l'elenco delle annotazioni da riportare, non nomina quella aggiunta dalla voce 35 al passo 22 (già segnalato).
- `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`: la telecamera "in una parte dopo", senza dire che è la 4p-3; `docs/memoria/LEGGIMI.md` la elenca ancora come "lo spike 6" (già segnalati, di chi coordina il secondo).
- Il grafo è indietro (titolo di §5.6 cambiato): è di chi coordina.

## Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage. Nessuna voce aperta.
