### Verdetti sui rilievi

Righe alla testa `334f7a1`. In breve: `m4p3` = `docs/test-in-gioco/m4p3-grafica-pesante.md`, `m4p1`, `m4p2` = le due checklist vecchie, "design" = `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`.

1. **Passo 20, il secondo giocatore guardava in su** — ADDRESSED. `m4p3:228` ha `/tp <secondo> 0.5 -60 26.5 0 20`. Geometria rifatta da me (telaio nudo del repository, occhi a 4,455, campo 70 gradi, 960x540, quattro blocchi, chi è davanti accovacciato):
   - a `0 20` la cella è `66x26+447+255` in piedi (sul mirino) e `70x30+445+303` accovacciato (33 pixel sotto il mirino);
   - la testa, con la skin semplice, non si vede fino a 30 gradi in su; a 34 è `50x1`, a 35 `50x2+455+299`, a 40 `50x4`, da 45 `52x5+454+298`: sopra la cella, più stretta, pochi pixel;
   - con il secondo strato della skin comincia a 30 gradi (`56x3+452+299`);
   - guardando dritto o in giù, niente;
   - a `0 -20` non si vedono né la testa né la cella.
   Il testo del passo corrisponde. Sono gli stessi numeri del rapporto.
2. **Passi 19 e 20 senza "il cloud non li ha provati"** — ADDRESSED. `m4p3:224` e `m4p3:225` lo dicono nel loro testo; la frase di `m4p3:57` sui passi visti dice "uno di questi passi" e non li comprende.
3. **Numeri mancanti nella tabella "Da ricontrollare"** — ADDRESSED. La tabella di `task-13-report.md` ha la riga del design `:1187` (0 su 20 458, 0 su 12 762 sulle quattro varianti), la `:1191` e la `:1151` (1499, 288, `65x80`). I numeri stanno davvero a quelle righe.
4. **`place …` "lascia lo stesso telaio"** — ADDRESSED. `m4p3:90`: con i pezzi ha la cella carica, senza pezzi non ha la cella. Coincide con `ExoframeCommand.place` (pezzi e cella solo dentro `if (scrap)`, `ExoframeCommand.java:460-468`).
5. **`portata-1`, il secchio** — ADDRESSED.
   - `m4p1:33`: "tranne il secchio del passo 24, che è nuovo", ripetuto in fondo alla nota.
   - `m4p1:45`: si fa anche se il passo era già fatto; si comincia con `/gamemode survival` e `wear heavy scrap`; perché non in creativa (5 blocchi contro 5,37); l'esito va alla riga 24 (la tabella del capitolo 15 ha i passi 1-28).
   - `m4p3:21`: dice la stessa cosa; il passo 24 prova il solo secchio; barca, ninfee, bottiglie e pennello come chiesto, con il passo 1 per i jar di produzione. Per ninfee e bottiglie "stesso aggancio" torna con `ItemReachMixin` (`Item.getPlayerPOVHitResult`).
6. **`requisiti-1`, "piedi compresi"** — ADDRESSED. La frase non c'è più in `m4p3:5`, `m4p1:33`, `m4p2:11`; `m4p3:17` dice "quasi intero (guardando dritto i piedi restano tagliati dal bordo, come nel telaio di oggi)".
7. **Design §14.6 e §15** — ADDRESSED.
   - `:1081` ha `checks.known_words()` (parte, zona, materiale, facce dei dettagli), come in `checks.py`.
   - `:1084` dice che il cubo e la copia contano come gli altri e che una faccia cade solo se è coperta da tutti e due i lati, come in `surfaces.cull`.
   - `:1206`, `:1207`, `:1208` hanno la rilettura, l'ultima revisione e la gara fra `setblock` e clic. Conti e gravità tornano con `onda/` (cinque rilievi e quattro rilievi); i clic persi, 3 su 60 e 0 su 30, con il commento di `m4p1_shots.sh` e il rapporto del Task 14.
8. **Il secondo di attesa in `m4p1_shots.sh`** — ADDRESSED. `m4p1:46` dice l'attesa fra il blocco rimesso e il clic destro (e la barca); coincide con `hit_floor`, `tools/client/m4p1_shots.sh:632-636`.

**Le due frasi della §15 che dipendono da `m4p3-corregge-resto`** (letto a `8848d4a`): corrispondono. La misura `braci` c'è in `arm_measure.sh`, usata da `m4p3_shots.sh` (C e D al buio) e da `m4p2_shots.sh`; la voce su cartelli e menu sta in `docs/compat.md:482`, sotto "Limiti noti e rinvii", e riguarda Forge 1.20.1 in sopravvivenza. "C'è dalla 4p-1" torna con `onda/finale-lente-portata.md`.

### Guasti nuovi nel diff

Nessuno.

### Osservazioni fuori ambito

Nessuno.

### Controlli fatti

- Il file del diff lascia fuori `docs/superpowers`: le modifiche al design (commit `5218267` e `334f7a1`) le ho lette con un `git diff` del solo design, in sola lettura, fra base e testa.
- La geometria del passo 20: script mio, `python3 -I` a priorità bassa, in `<scratchpad>/m4p3/rev13-1/g.py`. Oltre gli 80 gradi in su, con il secondo strato considerato pieno, trova sotto la striscia anche delle schegge rade (ingombro fino a `58x40`, poche centinaia di pixel): non cambia ciò che il passo chiede di guardare.
- Le prove dell'implementatore: il rapporto le nomina e `task-13-prove/giro1/controlli.txt` ne ha le uscite (`OK` per `check_art`, `check_sources`, `check_data`, `arm_measure`, `passi`, `measure_lib`, `suit_reference`, `names`). Non le ho rifatte. Nessun Gradle, client o server.

### Verdetto

**Giro di correzioni:** tutti i rilievi sono chiusi, nessun guasto nuovo Critical o Important. Restano aperti: nessuno.
