# Seconda lettura delle correzioni al generatore del pesante (`fc3a4e2..d9d8fcb`)

Fatta su una copia del checkout in `scratchpad/m4p3/revfix-generatore/`; il checkout non è toccato (`git status` vuoto,
HEAD `d9d8fcb`). Niente Gradle, client o server.

**Vincolo dei tre file.** Sulla copia `heavy.py` dà `3f9fa27f174102e5` / `6de9c9050a11c682` / `084f9a230016c2fd`,
`bash tools/check_art.sh` intero finisce con `OK art`, `selftest.py` dice 42 su 42. `src`, `docs`, `names.py` e
`check_art.sh` non sono nel diff.

## Finding Verdicts

Per le prove "rosse" ho rimesso il codice di prima (o guastato quello nuovo) un pezzo alla volta nella copia, elencando
ogni caso della prova e non solo il primo che cade.

**[1] ADDRESSED.** `tools/art/heavy_design/surfaces.py:37` (`cull`).
- Con la `cull` di prima la 35 cade: "un coperchio sul solo pomello di destra: 2 invece di 0" e "un cubo contro la sola
  spalla destra: 2 invece di 0".
- Senza la guardia sulle decalcomanie cade il caso della decalcomania; senza quella sui cubi ruotati cade il caso del
  cubo ruotato.
- Staffa, targa e coperchio, contate con una copia di `buchi.py`: facce scoperte 1, 6, 6 prima; 0, 0, 0 dopo.
- Aggiunte a caso (copia di `acaso.py`, seme 4242, 60 giri per modo): i buchi senza messaggio erano 1 (ornamento) e 4
  (copre), ora 0 e 0. La docstring dice la regola nuova.

**[2] ADDRESSED.** `surfaces.py:152` (`end_overlaps`).
- Con la funzione di prima cadono i tre casi: "lo stesso a sinistra" 0 invece di 1, "uno per lato, e quello di destra
  coperto" 0 invece di 1, "una sbarra in croce" 0 invece di 2.
- A caso, modo `capi`: 14 sovrapposizioni perse su 37 prima, 0 su 37 dopo, nessun falso allarme.

**[3] ADDRESSED.** `heavy_design/checks.py:51` e `:253`, `heavy_design/shapes.py:156` e `:250`.
- Con `known_words` che rende un elenco vuoto cadono i casi parte, zona, materiale, faccia e forma di due scatole.
- Senza il rifiuto in `octagon` cadono i tre casi dell'ottagono; con `outer_details` di prima la 31 cade con
  `KeyError: 'soth'`.
- Contando anche le copie specchiate, o il materiale delle decalcomanie, la 31 cade.
- Da capo a fondo con `heavy.generate()`: `torso`, `p3`, `plat` e `nort` danno ciascuno un solo problema, con il nome
  del cubo e la parola. Sul modello com'è: zero.
- La riga del README c'è (`tools/art/README.md:122`).

**[4] ADDRESSED.** `tools/art/README.md:222`, `tools/art/selftest.py:804` (`find`) e `:812` (`changed`).
- Le due frasi sono quelle della lista e corrispondono a `HeavyGeometryTest.java`: un asse solo (x o z) e il proprio
  centro, lo specchio di ogni cubo ruotato, due vertici scritti a mano (un cubo su z, uno su x), lo specchio delle ossa
  "Right" e "Left".
- "antenna knob" rinominato: 35, 37 e 38 falliscono con il suo nome; con il selftest di prima la 38 esce con
  `StopIteration`. Provati anche "back cylinder", "cockpit floor" e "shoulder socket": le prove che li cercano dicono
  quale manca.

**[5] ADDRESSED.** `tools/art/selftest.py:1220` (`rule_calls`).
- Senza la seconda `closed`: "closed: chiamata 1 volte invece di 2".
- `connected(suit)`, `tilted_head(suit)`, `quarter_grid(suit)`: "chiamata con altri argomenti", con il nome della regola.
- Senza `known_words`: "chiamata 0 volte invece di 1".

**[6] ADDRESSED.** `heavy_design/details.py:36-44`.
- Con `details.py` di prima la 31 cade (`TypeError` nudo di `louver`).
- "Non ci sta" per ogni `IndexError`: cade "una riga che non c'è". Senza `ValueError` fra le eccezioni raccolte: cade
  "una forma sbagliata".
- Il dettaglio sconosciuto è com'era.

**Numeri delle prove.** Nel diff nessun numero dei casi che c'erano cambia: i conti vecchi restano, e il difetto
specchiato che conta 2 compare solo in casi nuovi (la croce). I tre casi "un texel" chiedono in più "non ci sta".

## New Breakage in the Fix Diff

Nessun Critical o Important.

- Minor, `tools/art/heavy_design/shapes.py:156-167` (letto nel codice, non provato): il rifiuto nuovo guarda solo come
  comincia la chiave, e la faccia è `key.split(':')[1]`. Una chiave come `M:north:altro` passa e il resto si perde in
  silenzio. È un errore di scrittura molto improbabile; non blocca.

## Out-of-Scope Observations

Non bloccano.

- Una faccia tenuta solo per la copia prende i texel dipinti dal lato dichiarato, con l'ombra del cubo che lì la copre:
  dall'altro lato si vede più scura. Lo dice il rapporto (misure in `g1-ombra.txt`, non rifatte da me). Prima era un
  buco.
- A caso, modo `ornamento`, seme 4242, resta una sovrapposizione che `overlaps()` non segnala e il conto indipendente sì
  (una piastra di telaio contro `torso core 22.75 M`, faccia east). C'è identica con il codice di prima: non viene da
  queste correzioni. Non ho verificato quale dei due conti ha ragione.
- Il design §14.6 non elenca la regola nuova delle parole (lo dice anche il rapporto; `docs/` era fuori).

## Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
