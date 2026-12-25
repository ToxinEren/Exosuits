### Conformita' alla richiesta

- ✅ Conforme, con il valore atteso aggiornato per il segnaposto (11 pixel sbagliati, `REF_MAX` fermo a 20).
  - I quattro file della lista hanno la loro parte; `src/`, `graphify-out/` e `docs/memoria/` non compaiono.
  - Interfaccia (`compare`, `lights`, `--selftest`, forma di `<tuta>`, nomi dei valori, uscite) come nel brief.
  - `m4p1_shots.sh`: 17 controlli (13 `judge`/`verdict` in `checks`, contati, piu' i 4 della C), commento e testata concordano; `oggi` usa camera, piedi e imbardata dei passi (righe 476 e 492); soglie con il valore misurato accanto; numpy chiesto prima del gioco.
  - Nessun paragrafo riscritto o rinumerato in `tools/client/README.md` e `m4p1_shots.sh`; in `tools/README.md` cambia solo la frase sugli strumenti del client.
  - In piu', entrambi innocui: `REF_SUIT_MIN`, `--suit` ripetibile.
- ⚠️ Non verificabile dal diff: la sequenza `m4p1` intera con il client non e' stata eseguita (il rapporto lo dice); `oggi` ha girato solo sugli scatti salvati. La vede la prima corsa vera. JUnit e test in mondo non rifatti, `src/` e' invariato.

### Punti forti

- La scena giusta non e' provata solo contro se' stessa: i punti calcolati a mano (`suit_reference.py`, prove) fissano verso delle rotazioni x e z, gambe, sollevamento, scala delle due corporature, tinte, luce, luci spente, ordine di profondita' senza passare dal disegno.
- I dieci guasti di RP §2.4 ci sono tutti, il piu' piccolo a 462 pixel contro 20; il rosso con `compare` sempre 0 e' riportato.
- Le due direzioni della regola dei nove vicini hanno ciascuna il suo caso, con il confine del 4 % a 10 e 11 livelli.
- `oggi` non puo' passare a vuoto: chiede `pixel` >= 10000, e `val` da' -1 se la misura non riesce.
- Cio' che lo script non sa disegnare (`inflate`, osso estraneo) e' rifiutato con uscita 2.
- Nelle prove salvate: 68 righe `ok` (17 x 4) nel verde, solo `KO oggi` (3984) nel rosso, scatti veri `sbagliati=0` sul telaio di oggi e 11 sul segnaposto, comandi di fine task con uscita 0.

### Problemi

#### Critici
Nessuno.

#### Importanti
Nessuno.

#### Minori

1. **La frase su che cosa `oggi` rifiuta e' piu' larga del vero.** `m4p1_shots.sh:165-171` e `tools/client/README.md:249` dicono che rifiuta "un cambio nel disegno comune alle due corporature". Non vede la passata delle luci che sparisce: con la maschera del telaio di oggi azzerata, lo scatto vero `piazzato-oggi` (1.21.1-neoforge) da' `pixel=12762 sbagliati=0` (provato; lo dice anche RP §2.4: di giorno i texel accesi hanno nell'atlante lo stesso colore). Inoltre guarda una sola vista, da davanti, stato 0, luci accese, e tollera 1 pixel e il 4 %. Rimedio: aggiungere nelle due frasi e in "Cosa non copre" (`README.md:375`) "di giorno non vede se la passata delle luci accese manca, ne' il dietro del telaio".
2. **Un riferimento vuoto esce con 0 e `sbagliati=0`.** `suit_reference.py:361-370`: camera voltata e scatto uguale allo sfondo danno `pixel=0 sbagliati=0`, uscita 0 (provato; la prova a riga 631 lo fissa come atteso). E' coerente con "conta, non giudica" e `oggi` si protegge con `REF_SUIT_MIN`, ma `fronte` e `retro` della sequenza del pesante dovranno chiedere anche loro un minimo di `pixel` (e `lights` un minimo di `attesi`): la tabella del piano per quei due nomina solo `REF_MAX`. Da passare a chi scrive quel task.
3. **Una UV fuori dall'atlante da' una traccia e uscita 1.** `suit_reference.py:208` e `:289`: con un cubo dalle UV oltre il bordo, `IndexError: index 517 is out of bounds for axis 0 with size 512` (provato); l'uscita 1 nel contratto vuol dire "riferimento che non si scrive". Una UV negativa invece si avvolge senza errore e si disegna sbagliata. Dentro `oggi` resta un `KO`, mai un OK. Rimedio: in `bone_faces` o in `Model`, rifiutare con `Failure` le UV fuori da `0..larghezza` e `0..altezza`.
4. **Costanti in due posti: chi se ne accorge.** `suit_reference.py:126-229`: la provenienza e' scritta per tutte. Un cambio nel gioco di tinte, scala di oggi o gambe lo vede `oggi` alla corsa successiva; di `UNLIT`, della scala del pesante e (per quanto e' piccolo) di `LIFT` a questo HEAD non se ne accorge nessuno, finche' non ci sono i controlli del pesante. Il README dice che si cambia a mano. Nessuna azione qui, se quei controlli arrivano come previsto.

### Controlli fatti dalla revisione

- `--selftest`: `OK suit_reference: 49 casi`, uscita 0, 13,6 s, nessun avviso.
- `compare` su `corse-3/1.21.1-neoforge`, `piazzato-oggi` contro `vuoto`: `pixel=12762 sbagliati=0 riquadro=0x0+0+0`, uscita 0.
- Tre prove mirate (i minori 1-3), con le risorse copiate in `m4p3/rev6/`; nessun file del checkout toccato.
- Fuori dal diff: le sorgenti delle costanti (`SuitSize`, `SuitScale`, `SuitDraw`, `SuitPreview`, `TierPalette`, `SuitRendererImpl`, `SuitBoneRules`, `BuildLook`; valori concordi), `val`/`take_measure` in `measure_lib.sh` (rischio: un `KO` che diventa `ok`; non succede), la soglia 4 % di `arm_measure.sh`.

### Giudizio

**Qualita' del task:** Approved

**Motivo:** lo strumento fa cio' che il brief chiede, le prove possono fallire e il controllo `oggi` non passa a vuoto. Restano una frase da restringere e due casi limite di poco peso.
