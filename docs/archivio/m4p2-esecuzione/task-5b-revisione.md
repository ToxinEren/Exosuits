### Conformita' alla specifica

- ✅ Conforme. Passi 1-7 presenti nel diff `567c78f..8c55ee9`:
  - `AimLog.move` e la riga `Move` con la stessa proprieta', la riga `Aim` invariata (`src/main/java/com/toxineren/exoframes/client/AimLog.java:194-230`); il test coi due valori del brief, anche con `Locale.ITALY` (`src/test/java/com/toxineren/exoframes/client/AimLogTest.java`, `moveCarriesPoseAndPosition`).
  - Le gallerie tolte dalla A e messe nella C dopo la preparazione e prima dei bersagli, stessi `fill`, stessi tempi, stessi tre `execute if|unless`; cambiano solo `$W heavy scrap` e `$W off`, perche' il pesante e' gia' addosso (`tools/client/m4p1_shots.sh`, `steps_c`, blocco "2. gallerie"). Testata e commenti rinumerati.
  - `bordo` in `course_checks`, con partenza, arrivo, estremi compresi, x >= 23.59, y -60.0000 e la x a 23.61 decisa da chi coordina; testi (frase tolta, `mosso` rimanda a `bordo`, tabella, `EXO_SHOT_AIM_LOG`, durate, intervallo di `torso`: 5263 e 8986 tornano con `verde-*.txt`). `client_shot.sh` cambia solo il commento.
  - Rosso col difetto e verde visti (`rosso-3-difetto-fabric.txt`, `difetto.diff`, `verde-fabric.txt`, `verde-neoforge.txt`); 493 JUnit e 310 test in mondo per variante (`fine-task.txt`). Nel diff non ci sono `SuitSize`, mixin, pacchetti ne' `graphify-out/`.
- Fuori dall'elenco dei file, tutti e due accettabili: `docs/compat.md` (due frasi che il task rendeva false) e `tools/client/shot.init.gradle` (commento, deciso da chi coordina).
- ⚠️ Non verificabile dal diff, da controllare in chi coordina:
  - `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:461` (§12, che prevale) dice ancora 23,65 e il salto fino a 23,708, mentre il codice usa 23,61 e il valore misurato e' 23,6539. Il Task 10b deve correggerlo o scriverlo fra le deviazioni.
  - `README.md:41` e `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:48` mettono ancora i soffitti in creativa e contano quattordici controlli: il primo dei due documenti e la checklist sono gia' annotati per il Task 10b (`task-10b-contesto.md:11`).
  - `bordo` e' misurato su due varianti; 1.20.1-forge e 1.21.1-fabric restano al Task 9.

### Punti di forza

- Il controllo distingue davvero: rifatto il solo programma `awk` di `bordo`, estratto dallo script, sui log delle corse vere. Client guasto: rifiutato; lo stesso log con la sola y guasta (x fermata a 23.6000): rifiutato; con la sola x guasta (y riscritta a -60.0000): rifiutato; client giusto di 1.20.1-fabric: accettato, 13 righe. La frase del README su x e y che lo rifiutano ciascuna da sola e' vera.
- La soglia 23.61 ha casi al limite nei log finti (23.6100 accettato, 23.6101 e 23.6196 rifiutati; `limite-dopo.txt`), e `limite-prima.txt` mostra che con 23,65 due casi passavano.
- `bordo` non passa a vuoto: senza partenza, senza arrivo o senza una riga `STANDING` contro i tappeti e' `KO` (`m4p1_shots.sh`, programma `awk`: `exit !(ended && pushed && !bad)`); la y si confronta come testo (`y != flat ""`).
- `AimLog`: le due righe condividono una sola regola di scrittura (`write`), con due memorie azzerate insieme senza giocatore; il formato usa `Locale.ROOT`.
- Le gallerie prima dei bersagli: le righe di `bordo` esistono anche quando il client guasto ferma poi il percorso, come succede nella corsa rossa.

### Rilievi

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)
Nessuno nel codice del task. I testi rimasti indietro sono fuori dal suo elenco e stanno fra le voci ⚠️.

### Giudizio

**Qualita' del task:** Approved

**Motivazione:** la riga `Move` e il controllo `bordo` fanno quello che il brief chiede, con il rosso visto sul difetto e il verde sul client giusto, e la soglia cambiata e' motivata da misure che ho ritrovato nei log. Resta solo da allineare i documenti nei Task 10.
