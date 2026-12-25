# Task 6: regioni, tavolozza, predefinito, colore in prova e costi nella schermata

Stato: FATTO. Clone `cloni/schermata`, ramo `m4b2-schermata`, base `dec21ee`, commit `be5e418`. Non spinto.

## Che cosa fa adesso la schermata

- Due pulsanti, "Primary" e "Secondary": premuto quello che si usa, spento quello che nessun pezzo scelto ha (le gambe del telaio di oggi, con il suggerimento). Il clic cambia solo la schermata.
- Sedici tinte e il predefinito, con il velo su quelle che non bastano per tutto il clic.
- Con il mouse su una tinta o sul predefinito la tuta 3D ha i colori che avrebbe dopo il clic, e in basso ci sono nome e costo.
- Il clic dipinge, se cambia qualcosa e le tinte bastano. Altrimenti non manda nulla.

## Che cosa ho cambiato

| File | Cambio |
|---|---|
| `client/StationPaintPanel.java` (nuovo) | disegna regioni, tinte e predefinito nell'ordine di §21.4; un solo suggerimento, quello di "Secondary" spento |
| `client/StationScreen.java` | `StationTarget` al posto di `Widget` e `widgetAt`; `hover` calcolato una volta per fotogramma in `renderBg`; `chosenRegion`, che `init()` non tocca; `previewSuit`; `drawCostRow`; `text(chiave, argomenti)` in comune fra risposta, costi e suggerimento; Javadoc |
| `client/StationRepairPanel.java` | `drawButton` statico, usato anche dalle regioni; `materialName()` visibile nel package, prima riga dei costi di "Repair" e "Max"; il costo del suggerimento passa da `AMOUNT` |
| `station/StationTexts.java`, `en_us.json` | `amount` e `tooltip…station.what` nuovi; "Max: %s", "Cost: %s × %s", "You need: %s × %s", "Holds armor" |
| `content/StationItem.java` | tre righe di suggerimento |
| `StationLayoutTest`, `GuiMapTest` | vedi sotto |
| `docs/compat.md` | righe 145, 182, 262, 271, 287, 290 |
| `tools/client/README.md`, `tools/art/README.md` | la schermata negli scatti e le etichette "Max: N"; i preset sono l'unico "solo sfondo" rimasto |

La schermata non decide nulla: acceso, velo, numero, prova e costi vengono da `StationTarget` e `StationPaintRules`, che non ho toccato. `SuitDraw`, `SuitRendererImpl` e `SuitBoneRules` sono come prima. Il segno per sta solo nel file di lingua.

## Scelte mie

1. **Disegno B (§21.11).** Con nulla da dipingere il predefinito resta come da acceso, senza anello. L'anello manca anche sulle tinte, perche' un widget che non fa nulla non si accende sotto il mouse.
2. **Mentre si gira la tuta nessun widget si accende**, nemmeno quelli di prima: guardano tutti lo stesso bersaglio, che e' null.
3. **Quale disegno prende una regione** lo dice uno `switch` in `StationPaintPanel`, perche' `StationLayout` non era fra i file del task. Non ha una prova JUnit; si vede negli scatti.
4. **`tools/art/README.md`** non era nell'elenco dei file: diceva ancora che la tavolozza e' solo sfondo.

## Prove

### Passo 1, rosso e verde

`posto.sh` + `./gradlew --console=plain :1.21.1-neoforge:test --tests '*StationLayoutTest' --tests '*GuiMapTest'`

- **Rosso** (uscita 1, 26 test, 2 falliti; `task-6-prove/01-rosso-passo-1.txt`), per le ragioni attese:
  - `GuiMapTest.backgroundIsBakedWhereTheStationLayoutPutsTheWidgets`: `tavolozza` e `predefinito` non erano piu' fra i "solo sfondo" e non ancora fra i confrontati;
  - `StationLayoutTest.widgetsStayInsideTheScreenAndDoNotOverlap`: `REGION_PRIMARY` nella tabella, sopra un rettangolo di `RESERVED_4B`.
- **Verde**: `BUILD SUCCESSFUL`, 23 e 3 test, 0 falliti.
- **I punti a 960×540** erano verdi appena scritti, perche' i rettangoli ci sono dal Task 5. Il loro rosso viene da difetti messi apposta: dodici, uno alla volta, in una copia fuori dal clone, tutti presi (`02-difetti-passo-1.txt`).

### Passo 6, il rosso della prova

Con `new SuitView(pieces)` in `trial`, nella copia: `trialColoursKeepBuildAndLights` rosso ("lights of a STANDARD with 0 RE"), e con lui `trialColoursTouchOnlyWhatThePlanChanges`. Rimesso: 8 su 8. Nel clone `git diff` su `StationPaintRules.java` e' vuoto (`03-rosso-passo-6.txt`).

### Passo 5, il client vero

`m4a_shots.sh`: `OK 1.21.1-neoforge` e `OK 1.20.1-forge`, nove controlli su nove (`05-m4a-due-varianti.txt`). `anteprima` da' 18582 pixel magenta nella schermata e 18582 nel ritaglio: la tavolozza accesa non ne aggiunge, quindi la soglia del Task 1 basta. La schermata aperta e' uguale al pixel sulle due varianti.

La corsa della vernice, su `1.21.1-neoforge`: uscita 0, `log-check.txt` vuoto. I quattro scatti chiesti, in `task-6-prove/`, guardati a grandezza piena:

| Scatto | Che cosa si vede |
|---|---|
| `1.21.1-neoforge-elmo-in-prova-lime-costo-1-ne-hai-6.png` | puntatore sulla lime, elmo lime, "Lime Dye / Cost: 1, you have 6"; il server ha ancora 6 lime |
| `1.21.1-neoforge-clic-elmo-dipinto-ne-restano-5.png` | dopo il clic l'elmo e' lime e le lime sono 5 |
| `1.21.1-neoforge-velo-a-zero-tinte-tuta-lime.png` | "All" dipinto con le ultime 5: tutte le tinte velate, salvo la lime |
| `1.21.1-neoforge-secondario-in-prova-con-il-velo-costo-in-rosso.png` | "Secondary" e zero lime: velo, anello, prova e "Cost: 4, you have 0" in rosso. Lo scatto viene dopo un clic sulla tinta velata: nessuna risposta, quindi non e' partito nulla |

Nella stessa corsa ho aggiunto passi per cio' che nessun test guarda: il secondario dell'elmo e tutti i pezzi in prova, il colore del livello ("Tier color / Free"), una gamba, la cella (disegno B), un lingotto sul cursore.

Misure (`04-misure-vernice.txt`):

| Confronto | Pixel diversi |
|---|---|
| dipinto / in prova, nel ritaglio, un pezzo | 0 |
| dipinto / in prova, nel ritaglio, tutti i pezzi | 0 |
| puntatore tolto / mai messo, schermata intera | 0 |
| prova con e senza un oggetto sul cursore, nel ritaglio | 0 |

### Fine task

- Build delle quattro varianti e `collectJar`: `BUILD SUCCESSFUL in 1m 5s`.
- JUnit: 584 su ognuna delle quattro varianti.
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`.
- In mondo:

```
OK 1.20.1-forge: 341 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 341 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 341 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 341 test obbligatori passati, nessun avviso fuori elenco
```

## Non provato

- La prova che sparisce mentre si gira la tuta, e la regione che resta dopo un cambio della finestra: li ho solo letti nel codice. Vanno nella checklist.
- La prova e la riga dei costi su `1.20.1-forge` nel client: li' ho visto la tavolozza accesa in creativa. Il codice e' lo stesso, senza condizioni.
- `m4b_shots.sh` non l'ho lanciato. Clicca per coordinate e non misura l'etichetta "Max: N", quindi non dovrebbe cambiare.

## Per chi viene dopo

- **Task 10, controllo `tavolozza`.** RP§3.5 si aspetta 0 pixel di lime in `dipinto`, ma una tinta gia' su tutte le regioni scelte resta accesa anche a zero (§21.4, punto 2): ne misuro 240. Lo 0 c'e' con "Secondary" (`velo-prova`).
- **Task 10, commenti degli script.** `m4a_shots.sh` (44, 170) e `m4b_shots.sh` (4, 33, 40, 47, 108, 144, 322) scrivono ancora "All: N".
- **Task 12, checklist.** `m4a-stazione.md`, `m4b1-riparare.md` e `m4p2-pesante-banco-e-stazione.md` nominano i testi vecchi.
- **Unione con il Task 8.** Possibile conflitto in `docs/compat.md` 290 (una riga sola, lunghissima) e in `StationTexts.KEYS`: tenere tutti e due i cambi.
- **Grafo.** `graphify-out/` e' indietro rispetto a questo commit.

## Il comando della corsa della vernice

Copia in `task-6-prove/06-vernice.sh`. Dalla radice del progetto, 144 s:

`EXO_ACCEPT_EULA=true bash …/posto.sh bash 06-vernice.sh 1.21.1-neoforge <cartella>`

```bash
#!/usr/bin/env bash
# La vernice alla stazione nel client vero (design M4 §21.4): colore in prova, riga dei costi, clic che dipinge, velo a
# zero tinte, predefinito, gamba, cella e un oggetto sul cursore. Si lancia dalla radice del progetto.
# uso: vernice.sh <variante> <cartella>
set -u
u=Exo
NEUTRAL="@punta 10 10" # il puntatore fuori dalla schermata
LIME_SIX="item replace entity $u hotbar.3 with minecraft:lime_dye 6"
LIME_THERE="execute if data entity $u Inventory[{Slot:3b,id:\"minecraft:lime_dye\"}]"
LIME_COUNT="execute store result score #tinte exo_m4b run clear $u minecraft:lime_dye 0"
LIME_GONE="execute unless data entity $u Inventory[{Slot:3b}]"
steps=(
    # 1. attesa e ricette: rame, ferro e lime sbloccano le loro all'inizio, poi si tolgono
    "@attendi 12"
    "give $u minecraft:copper_ingot" "give $u minecraft:iron_ingot" "give $u minecraft:lime_dye" "@attendi 2"
    "clear $u minecraft:copper_ingot" "clear $u minecraft:iron_ingot" "clear $u minecraft:lime_dye" "@attendi 12"
    # 2. la stazione posata con l'oggetto, fronte a nord
    "item replace entity $u weapon.mainhand with redstone_exoframes:station" "tp $u 0.5 -60 0.5 0 55" "@attendi 1"
    "@click destro" "@attendi 1"
    "execute if block 0 -60 1 redstone_exoframes:station[facing=north,part=main]"
    "execute if block -1 -60 1 redstone_exoframes:station[facing=north,part=side]"
    "item replace entity $u weapon.mainhand with minecraft:air" "@attendi 1"
    # 3. il telaio Rottame con i sei pezzi interi, senza colori, lasciato sopra la principale con V
    "tp $u 0.5 -59 1.5 0 15" "execute as $u run exoframe debug wear scrap 0" "@attendi 2" "@tieni v 2" "@attendi 1"
    "execute if entity @e[type=redstone_exoframes:exoframe,x=0.5,y=-59,z=1.5,distance=..0.2]"
    "tp $u 0.5 -60 0.5 0 60" "@attendi 1"
    # 4. in sopravvivenza la stazione si apre sull'elmo
    "gamemode survival $u" "scoreboard objectives add exo_m4b dummy" "@attendi 11" "@click destro" "@attendi 2"
    # 5. passi 12 e 13: sei lime, poi il puntatore sulla lime senza cliccare: il server ne ha ancora sei
    "$LIME_SIX" "$LIME_THERE" "$NEUTRAL" "@attendi 1" "@scatto tinta-prima"
    "@punta 478 224" "@attendi 1" "@scatto tinta-prova"
    "$LIME_COUNT" "execute if score #tinte exo_m4b matches 6"
    # 6. passo 14: via dalla tinta; poi Secondary e di nuovo la lime; poi Primary
    "$NEUTRAL" "@attendi 1" "@scatto tinta-via"
    "@clic 516 196" "@punta 478 224" "@attendi 1" "@scatto prova-secondario" "@clic 388 196"
    # 7. passo 15: il clic dipinge l'elmo e prende una lime
    "@clic 478 224" "@attendi 1" "$LIME_COUNT" "execute if score #tinte exo_m4b matches 5"
    "$NEUTRAL" "@attendi 1" "@scatto dipinto"
    # 8. "All": la prova sugli altri cinque pezzi, poi il clic che prende le cinque lime rimaste
    "@clic 276 260" "@punta 478 224" "@attendi 1" "@scatto tutti-prova"
    "@clic 478 224" "@attendi 1" "$LIME_GONE" "$NEUTRAL" "@attendi 1" "@scatto velo"
    # 9. zero lime, Secondary: la lime ha il velo e il clic non manda nulla (la riga resta quella dei costi, in rosso)
    "@clic 516 196" "@clic 478 224" "@attendi 1" "@scatto velo-prova" "@clic 388 196"
    # 10. il predefinito in prova, con zero tinte: gratis
    "@punta 564 236" "@attendi 1" "@scatto livello-prova"
    # 11. una gamba: "Secondary" spento, con il suo suggerimento
    "@clic 266 188" "@punta 516 196" "@attendi 1" "@scatto gamba"
    # 12. la cella: nulla da dipingere, il puntatore sul predefinito
    "@clic 222 260" "@punta 564 236" "@attendi 1" "@scatto cella"
    # 13. "All" con un lingotto sul cursore: prova e riga dei costi ci sono lo stesso
    "@clic 276 260" "item replace entity $u hotbar.1 with minecraft:iron_ingot 1" "@attendi 1" "@clic 232 470"
    "@punta 564 236" "@attendi 1" "@scatto cursore-prova" "@clic 232 470" "@attendi 1"
    "execute if data entity $u Inventory[{Slot:1b,id:\"minecraft:iron_ingot\"}]"
    # 14. fine: la schermata chiusa, il telaio dipinto davanti
    "@tieni Escape 0.2" "tp $u 0.5 -60 -5.5 0 15"
)
bash tools/client/client_shot.sh "$1" "$2" "${steps[@]}"
```
