### Conformità alla specifica

- ✅ Conforme (Step 3, 4 e 5, con le decisioni di chi coordina: `china-pugno`, e `china-oggi`/`china-pugno` presi con la camera `90 -20`). Nessuna mancanza e nulla in più.
  - Diff di `src/`, `graphify-out/` e `docs/memoria/` fra BASE e HEAD vuoto, albero pulito; i due commit portano una firma (la validità non è verificabile qui: manca il file dei firmatari ammessi).
  - Le due viste sono in `TORSO_RECT` (`m4p1_shots.sh:871-890`), con `TORSO_MAX`, `ROW_TOL` e `CROUCH_RECT=50x47+455+306` (`:462`), misurato e uguale al calcolato.
  - Passi (`:567`, `:570`, `:594-596`): ogni `effect give` ha il suo `effect clear`, nessuno a vuoto; F5 e F1 tornano pari nei passi 7 e 10; nulla di misurato nella A segue il passo 10, e dopo il passo 7 `base-prima` rifà il `tp`.
  - Conti: otto nomi nuovi in `shots_a` (`:602-605`), 29 + 4 = 33 scatti, `run_checks checks 19` (`:1035`), testata (`:379`) e README coerenti. `README.md:43` alla radice resta indietro: è del Task 13.
  - Frasi non più vere tolte dalla testata ("Non prova") e dal README ("Cosa non copre"), senza altri rimaneggiamenti; corretta anche la frase di `docs/compat.md` sull'oggetto nel pugno.
- ⚠️ Non verificabile dal diff:
  - la sequenza nel client vero è girata solo su 1.21.1-neoforge: le altre tre varianti sono delle corse finali;
  - 514 JUnit e 316 test in mondo non rifatti (`src/` invariato);
  - il guasto di `onBeforeHand` è stato visto solo dalla vista specchiata `270 -20`; per la camera definitiva `90 -20` vale un argomento di simmetria, non uno scatto.

Verifiche rifatte (copie degli scatti in `rev10b/`, nessun client):

- soli controlli sulla corsa verde: `OK`, 19 `ok`; `china-retro pixel=0`, `china-fronte pixel=1499 riquadro=50x47+455+306`; `torso` 0, `finestra` nello stesso riquadro;
- sul rosso con i numeri a zero: solo `KO accovacciato`, `288 / 30x12+465+259` da dietro e `42x70+459+261` di fronte;
- sul rosso con il segno cambiato: solo `KO accovacciato`, da dietro 0, di fronte `65x80+448+274` (alto 80 contro i 79 calcolati, riga 274 come attesa);
- `EXO_SHOT_STEPS_ONLY=true` su 1.21.1-neoforge: passi validi per A, B e C (l'uscita 1 è solo per gli scatti che in quel modo mancano); `--selftest` di `arm_measure`, `client_shot`, `measure_lib` e `check_sources.sh` verdi.

Scatti guardati (corsa verde):

- `china-fronte`: tuta china, viso e petto del pilota nella finestra, nessuna testa sopra il collo.
- `china-retro`: schiena china con la cella accesa, collo sgombro.
- `china-pugno`: spada e piccone nei pugni, tenuti come in `pugno-piccone`, che è la sua gemella in piedi dalla stessa camera.
- `china-oggi`: telaio di oggi accovacciato, spada e piccone escono dal fondo degli avambracci; i pugni sono quasi tutti coperti dalle piastre.
- `pugno-spada`, `pugno-piccone`: i due pugni con i loro oggetti, visti di fronte dai due lati.

### Punti di forza

- Tutti e due i rossi sono nel client vero, con i pixel e i riquadri attesi, e il verde dopo; in più scatti sbagliati apposta (pilota non disegnato, Maiusc non tenuto, scatto mancante).
- La scelta della camera per gli oggetti è provata nel client, anche con `onBeforeHand` guasto, e il motivo è scritto in testata e README.
- Il controllo riusa `judge`, `box`, `near` e `rect_of`, gestisce `CROUCH_RECT` vuoto e il rettangolo vuoto, e dice quale difetto rifiuta ogni vista e quale no.

### Problemi

#### Critici
Nessuno.

#### Importanti
Nessuno.

#### Minori

1. `tools/client/m4p1_shots.sh:228-239` (blocco `accovacciato`) e `tools/client/README.md:255`: non dicono che la vista da dietro passa anche se il pilota non è accovacciato (Maiusc perso in quella sola vista), perché in piedi da dietro non si vede comunque. Il rapporto dell'implementatore lo scrive, i testi del repository no, e il testo deve dire che cosa una vista non rifiuta. Rimedio: una frase, per esempio "da dietro passa anche un pilota rimasto in piedi: che Maiusc fosse tenuto lo si guarda in `china-retro`".
2. `tools/client/m4p1_shots.sh:331-332` e la voce "OK non dice che..." del README: "nei pugni come in piedi" per `china-oggi` non ha nella sequenza uno scatto del telaio di oggi in piedi con cui confrontare, e i pugni sono quasi nascosti (il confronto in piedi esiste solo nelle prove, `scatti/oggi-in-piedi-e-china.png`, dalla vista specchiata). Basta dirlo così com'è (spada e piccone escono dagli avambracci); uno scatto in più lo decide chi coordina.

### Giudizio

**Qualità del task:** Approvato.

**Motivo:** il controllo misura ciò che il brief chiede, è stato visto rosso per i due guasti e verde sulla build giusta (rifatto qui sugli scatti salvati), e conti, passi e testi sono coerenti; restano due precisazioni di testo, non bloccanti.
