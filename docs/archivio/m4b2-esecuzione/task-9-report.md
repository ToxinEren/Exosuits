# Task 9: le tre righe dei preset nella schermata

**Stato: finito.** Due commit sul ramo `m4b2-preset-schermata` (clone `cloni/preset-schermata`, base `565d5ed`), non spinti. Tutti i comandi di fine task passano: 588 JUnit e 353 test in mondo su ognuna delle quattro varianti.

| Commit | Che cosa |
|---|---|
| `e1ef268` | `client: le regole della vernice rimaste nel disegno stanno dove le provano i test` (gli avanzi delle revisioni di prima) |
| `bfb64b0` | `client: tre preset di colori nella schermata della stazione` |

## Che cosa fa adesso la schermata

- Sotto l'anteprima ci sono "Presets" e tre righe: il numero, la striscia dei colori salvati (o "empty"), il pennello che applica e il libro che salva.
- La striscia ha dodici caselle, primario e secondario dei sei pezzi, uguali sui due telai. Un colore del livello è quello del pezzo montato in quello slot, o del Rottame. Un pezzo che il preset non ha lascia vedere il fondo scuro (disegno B di §21.11).
- Con il mouse sul pennello la tuta si vede con i colori del preset. In basso c'è "Preset 1 / Dyes: 6", o in rosso "Dyes: 6, you lack 6", e il suggerimento elenca le tinte, in rosso quelle che non bastano. Vale anche con la cella scelta e senza tinte.
- Un pulsante è spento quando il clic non farebbe nulla: non manda nulla e il suggerimento dice perché.

## File cambiati

**Avanzi (`e1ef268`)**

| Avanzo | Dove è finito |
|---|---|
| riga dei costi provata solo con Primary | caso con Secondary in `costLinesFollowTheTable`: "All", quattro blu, "Cost: 4, you have 4", non rosso |
| "la scelta copre questo slot" scritto due volte | `PaintPlan.covered(montati, scelta)`, usato da `paint` e da `StationPaintRules.selected` |
| regola "nulla si accende sotto il mouse" nel pannello | `StationPaintRules.paintable(vista)`, con i casi in `offPaintWidgetsSendNothing` |
| `TIER_COLOUR_BAR` e lo `switch` delle regioni nel pannello | `StationLayout.tierColourWindow` e `regionSprite`, provati in `StationLayoutTest` |
| "Tutto: N" nei Javadoc | "Max: N" |
| Javadoc di `StationMenu.clickMenuButton` | dice anche "per un preset salvato" |

**Preset (`bfb64b0`)**

| File | Cambio |
|---|---|
| `client/StationPresetPanel.java` (nuovo, 116 righe) | disegna le tre righe e i due suggerimenti; non decide nulla |
| `client/StationTarget.java` | `APPLY` e `SAVE`, con il preset nell'indice |
| `client/StationPaintRules.java` | piano, numero, costi e suggerimenti dei due pulsanti; `presetBoxes`, i colori della striscia; `presetTier` |
| `client/StationLayout.java` | `presetEmptyLabel`, `applySprite`, `saveSprite`, e `PRESETS_PANEL`, che serve a `GuiMapTest` per confrontare il pannello dello sfondo |
| `client/StationScreen.java` | il pannello nuovo, i due casi in `act`, i Javadoc; `previewSuit` e `drawCostRow` non hanno righe nuove |
| `client/StationPaintPanel.java` | `fill` e `blit` visibili nel package; il suo suggerimento è solo quello delle regioni |
| `station/StationTexts.java`, `en_us.json` | le undici chiavi di §21.8, anche in `KEYS` |
| `StationTargetTest`, `StationPaintRulesTest`, `StationLayoutTest`, `GuiMapTest` | i quattro test nuovi; `RESERVED_4B` ha i soli moduli, `BACKGROUND_ONLY` è vuoto |
| `docs/compat.md` (262, 271, 291), `tools/client/README.md` (165, 181), `tools/art/README.md` (674) | le frasi che descrivevano la schermata senza i preset |

## Scelte mie

1. **Con i preset in sola lettura il piano di "applica" è vuoto** anche se la vista avesse colori. Il server manda già tre preset vuoti: è una seconda rete, e un test la guarda.
2. **In creativa un preset con un colore che nessuna tinta fa dice "Free in creative"**, e "Free" solo se il costo è 0: è la lettera del punto 8 di §21.4.
3. **Nel suggerimento la prima riga è bianca e le altre grigie**, come negli altri suggerimenti della schermata. Il design fissa solo il rosso.
4. **I due README sotto `tools/`** non sono fra i file del task, ma li chiede la regola "I documenti restano veri" del piano.

## Prove

### Rosso e verde

Comando, tutte e due le volte: `posto.sh ./gradlew --console=plain :1.21.1-neoforge:test`.

**Rosso** (`02-rosso-gradle.txt`), con le chiavi e i due nomi in `Widget` ma senza regole: `588 tests completed, 5 failed`. Atteso, perché `StationTarget.at` non cercava i pulsanti e le regole non davano nulla.

| Test | Messaggio |
|---|---|
| `presetRowsAreFoundUnderThePointer` | `at 270.0,158.0 ==> expected: <Optional[StationTarget[widget=APPLY, index=0]]> but was: <Optional.empty>` |
| `presetClicksFollowTheTable` | `apply preset 0, PRIMARY, selection 0 on STANDARD ==> expected: <OptionalInt[96]> but was: <OptionalInt.empty>` |
| `trialOfAPresetSkipsAbsentPieces` | `selection 0 on STANDARD ==> expected:` i tre pezzi con i colori del preset, `but was: <{}>` |
| `presetLinesAndTooltipsFollowTheTable` | le righe dei costi del primo caso: attese "Preset 1" e "Dyes: 10", nessuna trovata |
| `costLinesFitTheirRow` (c'era già) | mancavano "Preset 1", "Dyes: 768" e "Dyes: 768, you lack 768", la riga più larga |

**Verde**: `BUILD SUCCESSFUL`, 588 test.

**Avanzi**: con le sole prove cambiate `javac` si ferma con 11 errori, su `regionSprite`, `tierColourWindow` e `paintable`. Poi Gradle è verde con 584.

### Difetti messi apposta

Molte asserzioni nascono verdi. Per vederle rosse ho messo i difetti uno alla volta in una copia fuori dal clone, che alla fine è uguale ai sorgenti.

- **Avanzi: 9 presi su 9** (`01-difetti-residui.txt`). Quello chiesto, `costLines` che ignora la regione: `expected: <[Blue Dye, Cost: 4, you have 4]> but was: <[Blue Dye, Cost: 6, you have 4]>`.
- **Preset: 37 presi su 37**, sul codice del commit (`04-difetti-preset.txt`): pulsanti e disegni scambiati, ordine delle ragioni, somme, colori della striscia, testi troppo larghi.

### Client vero

Dalla radice del clone, tutte e due le corse sul codice del commit:

```
EXO_ACCEPT_EULA=true bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh \
  bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-9-prove/03-preset.sh <variante> <cartella>
```

I passi 1-13 di `03-preset.sh` sono quelli di `task-6-prove/06-vernice.sh`, uguali. Quelli nuovi:

```
    # 14. "salva" 1, con "All" e i sei primari lime: la striscia prende i colori
    "@clic 748 354" "$NEUTRAL" "@attendi 1" "@scatto preset-salvato"
    # 15. il predefinito, con zero tinte: i sei primari tornano al colore del livello, il preset resta
    "@clic 564 236" "$NEUTRAL" "@attendi 1" "@scatto colore-livello"
    # 16. la cella scelta e zero tinte: "applica" 1 e' spento, ma ha la sua prova, il suo costo e il suo suggerimento
    "@clic 222 260" "@punta 704 354" "@attendi 1" "@scatto preset-senza-tinte"
    # ... e il clic non manda nulla: il colore del livello resta
    "@clic 704 354" "$NEUTRAL" "@attendi 1" "@scatto preset-spento-cliccato" "@clic 276 260"
    # 17. sei lime e il puntatore su "applica" 1, senza cliccare: il server ne ha ancora sei
    "$LIME_SIX" "$LIME_THERE" "@attendi 2" "@punta 704 354" "@attendi 1" "@scatto preset-prova"
    "$LIME_COUNT" "$LIME_STILL"
    # 18. il clic applica il preset e prende le sei lime
    "@clic 704 354" "@attendi 1" "$LIME_GONE" "$NEUTRAL" "@attendi 1" "@scatto preset-applicato"
    # 19. i suggerimenti: "applica" con nulla da cambiare e su un preset vuoto, "salva" su un preset pieno
    "@punta 704 354" "@attendi 1" "@scatto applica-gia-cosi" "@punta 704 390" "@attendi 1" "@scatto applica-vuoto"
    "@punta 748 354" "@attendi 1" "@scatto salva-pieno"
    # 20. senza l'elmo, "salva" 2: le sue due caselle lasciano vedere il fondo scuro (design M4 §21.11)
    "@clic 244 100" "@clic 566 90" "@attendi 1" "@clic 748 390" "$NEUTRAL" "@attendi 1" "@scatto preset-senza-elmo"
```

`1.21.1-neoforge` in 153 s, `1.20.1-forge` in 175 s: uscita 0 e `log-check.txt` vuoto. Ho guardato a grandezza piena i quattro scatti chiesti, sulle due varianti:

| Scatto (`<variante>-…`) | Che cosa si vede |
|---|---|
| `1-preset-salvato.png` | striscia 1 lime e grigio scuro, righe 2 e 3 "empty", pennelli spenti, libri accesi |
| `2-predefinito-tuta-al-colore-del-livello.png` | la tuta di nuovo bronzo, la striscia resta lime |
| `3-preset-in-prova-sei-lime.png` | il pennello acceso sotto il mouse, tuta lime, "6 × Lime Dye", "Preset 1 / Dyes: 6"; le sei lime ci sono ancora |
| `4-preset-applicato.png` | tuta lime, le sei lime pagate |

Ho guardato anche quattro scatti in più, su `1.21.1-neoforge`: cella scelta e zero tinte (rosso nella riga e nel suggerimento), salvato senza l'elmo (due caselle scure), "salva" su un preset pieno, "applica" su uno vuoto.

Misure (`05-misure-scatti.txt`), uguali sulle due varianti:

| Che cosa | Misura |
|---|---|
| anteprima: dipinta a mano, preset in prova, preset applicato | 0 pixel di differenza |
| anteprima prima e dopo il clic sul pennello spento | 0 pixel |
| striscia 1 | 960 pixel lime e 960 del secondario del livello |
| striscia 2, salvata senza l'elmo | 800 e 800; 384 del fondo scuro nelle due caselle dell'elmo |
| tutta la schermata, fra le due varianti | 0 pixel in tutti e nove gli scatti |
| file dei preset del mondo alla fine | gli stessi colori delle strisce |

### Fine task

`posto.sh bash modelli/verifica.sh <clone> <log> 588 353`, uscita 0 (`06-fine-task.txt`). È girata prima del commit, sugli stessi file.

```
build e collectJar escono 0 in 55 s
JUnit 1.20.1-forge: 588 test, 0 falliti, in errore o saltati
JUnit 1.20.1-fabric: 588 test, 0 falliti, in errore o saltati
JUnit 1.21.1-fabric: 588 test, 0 falliti, in errore o saltati
JUnit 1.21.1-neoforge: 588 test, 0 falliti, in errore o saltati
OK sources | OK jars | OK data | OK art
OK arm_measure | OK passi | OK measure_lib | OK suit_reference: 49 casi
OK 1.20.1-forge: 353 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 353 test obbligatori passati, nessun avviso fuori elenco
```

Le righe di `verifica.sh` su `log_allowlist` e sui mixin qui non valgono: confrontano con `origin/main`, che in questo clone non c'è. Le ho rifatte contro `565d5ed`: nessun cambio a `tools/log_allowlist.txt`, ai mixin, alle texture, agli script di `tools/client/` o a `graphify-out/`.

## Autorevisione

Rileggendo il diff ho corretto:

- i messaggi di due asserzioni stampavano la vista intera: ora dicono pezzi, telaio, scelta e costo;
- le righe dei costi di "applica" stavano in mezzo a quelle della vernice: ora hanno un metodo loro, `applyCost`;
- alla prova della tuta mancavano la sola lettura e un colore che nessuna tinta fa;
- `tools/client/README.md` descriveva ancora `stazione-aperta` senza i preset.

## Da sapere

1. **Non visti nel client vero**: il telaio pesante, la creativa, i preset in sola lettura e un colore che nessuna tinta fa. Le loro regole le provano i JUnit.
2. **`m4a_shots.sh`, `m4b_shots.sh` e `m4p2_shots.sh` non le ho rilanciate.** Dai riquadri che misurano non dovrebbero cambiare, perché lì i preset restano vuoti in tutti gli scatti. La frase nuova su `stazione-aperta` viene dalle regole, non da uno scatto nuovo.
3. **Il Task 12 ha ancora `tools/art/README.md:674-676` nel suo elenco**: la frase sui preset è già corretta.
4. **Il grafo è indietro**: non conosce `StationPresetPanel` né i metodi nuovi.
