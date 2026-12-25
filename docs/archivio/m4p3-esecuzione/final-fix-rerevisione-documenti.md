# Rilettura delle ultime correzioni ai documenti (598c85a..ee948df)

`git diff --stat`: cinque file, 18 righe aggiunte e 18 tolte; solo documenti. Il file di diff lascia fuori `docs/superpowers`: il design l'ho letto con `git diff` sui due commit. Nessuna voce tocca codice, quindi non c'è un "rosso senza la correzione": ho confrontato le frasi nuove con le fonti, in sola lettura.

Abbreviazioni: CL = `docs/test-in-gioco/m4p3-grafica-pesante.md`; DS = `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`.

## Finding Verdicts

- **[1] checklist-1** — ADDRESSED. CL:124 finisce con F5 (prima persona) e `wear off`; CL:224 toglie la tuta prima dei passi rifatti, a ogni giro. Seguiti i passi 5-9: F5 torna pari, 6, 7 e 8 si fanno senza tuta, il 9 la rimette e la toglie in fondo; i pesanti dei passi 4 e 6 restano (il `fill ... air` del passo 8 toglie solo blocchi). Nel secondo giro del 19 il passo 2 lascia il pesante addosso, e la frase "anche a ogni giro dopo il primo" lo copre.
- **[2] checklist-2** — ADDRESSED. CL:193 comincia con il `/tp` a 0,5/60,5, fuori dalla vasca (X 61-74) e dal soffitto di vetro (X 36-45), e dice `/time set midnight`; CL:197 rimette il mezzogiorno prima di uscire. La tuta addosso viene dal passo 16. Seguiti i passi 15-20: ora, tuta e posto tornano per 18, 19 e 20.
- **[3] intorno-1** — ADDRESSED. `README.md:3`: "Nomi e lore sono originali."; nel file non resta "estetica".
- **[4] intorno-2** — ADDRESSED. `docs/arte/README.md:9`, eccezione subito dopo "assi"; il rimando "Ossa e cubi" esiste, più sotto (riga 178).
- **[5] intorno-3** — ADDRESSED. `docs/arte/README.md:180` dice "più sopra"; il titolo è alla riga 101. La riga dei due colori letta da `TierPaletteTest` non è nel diff.
- **[6] design-1** — ADDRESSED. DS:730 riscritta, il punto e virgola resta; "Prima della pubblicazione" non compare più nel design.
- **[7] design-2** — ADDRESSED. DS:1210: 0,05 pixel, 0,009 blocchi, pieghe della cresta, come in `controlli.md:205` e nel commento di `tools/art/heavy_design/upper.py:58`; il margine non è più attribuito ai controlli.
- **[8] design-3** — ADDRESSED. DS:1111 nomina i tre controlli e l'elenco di ciò che si rimisura, con i due JUnit (che hanno davvero i numeri: `SuitCameraTest.java:29`, `BuildLookTest.java:59`) e gli scatti; i nomi delle costanti esistono in `tools/client/m4p1_shots.sh` (`CAMERAS` 515, `WORN_*` 434-451, `WINDOW_RECT`, `PILOT_MIN`, `CROUCH_RECT` 459-471). In `m4p2`, `m4p3` e `m4d` non ho trovato misure del pesante in terza persona. DS:1190 dice le condizioni della corsa di allora.
- **[9] design-4** — ADDRESSED. CL:27 e CL:184, coerenti con il design della milestone 4 (riga 457); nessuna voce nuova in §15; nelle cinque pagine non resta un'altra promessa sulla 4e.
- **[10] design-5** — ADDRESSED. DS:578 e DS:956: 588 misurati, 586 solo come riferimento calcolato; DS:1121 e DS:1188 erano e restano coerenti.
- **[11] design-6** — ADDRESSED. DS:232 e CL:253 nominano `LICENSE`; `LICENSE` copre davvero modelli e texture.
- **[12] design-7** — ADDRESSED. §13 non è cambiato per `visuale`; la mezza frase è in DS:1190 e le cinque righe sono quelle di `VIEWS` (`m4p1_shots.sh:512`).
- **[13] misura** — ADDRESSED. `tools/client/README.md:385`: "fra 15 e 20 s", come chiede l'elenco. Non l'ho rimisurato (il client sta girando).

## New Breakage in the Fix Diff

None.

## Out-of-Scope Observations

Non bloccanti, fuori dalle righe cambiate.

- CL, passo 17 (righe 193-197): non dice di tornare in prima persona. L'ultima vista nominata è il braccio in prima persona, quindi in pratica ci si arriva; il passo 18 la presuppone.
- `final-fix-report-resto.md:29` riporta 37-52 s per `arm_measure.sh --selftest` a macchina occupata. La frase di `tools/client/README.md:385` è quella chiesta dall'elenco, e il paragrafo dice già che con un altro lavoro pesante accanto i tempi si allungano.

## Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
