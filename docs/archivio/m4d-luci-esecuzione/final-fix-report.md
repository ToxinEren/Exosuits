# Part 4d luci: final fix wave, report

**Status: DONE_WITH_CONCERNS** (small concerns, listed at the end; nothing is blocked).

Branch `m4-stazione`, on top of `05885b2` (the coordinator's memory commit that landed during the wave; it touches only
`docs/memoria/LEGGIMI.md`). Not pushed. No subagents. `docs/superpowers/` and `docs/memoria/` untouched.

Commits (each signed, `gpgsig` present, each ending with the two attribution lines as the branch's other commits):
- `a8ee209 docs: indici, checklist e compat della parte 4d dopo la revisione finale` (README.md, tools/README.md,
  docs/compat.md, docs/test-in-gioco/m4d-grafica.md);
- `3ce176b client: il testo del log e il Javadoc quando la passata delle luci fallisce` (SuitDraw.java,
  SuitLayer.java, FirstPersonArm.java, SuitRendererImpl.java);
- `8a5feb2 docs: m4d-grafica.md, il passo 3 rifatto senza il /fill e il passo 15 con l'inclinazione del passo 3`
  (two follow-ups of my own step 3 and L117 edits, see Scostamenti 9-10).

`git diff 05885b2 8a5feb2 --stat`: 8 files.

## The throwaway real-client run (before any edit; never committed)

- Steps file: `<scratchpad>/final-fix/passi.sh`
  (90 steps; `EXO_SHOT_STEPS_ONLY=true` gave `OK passi: 90`). It follows the checklist's own commands: steps 2-3 at
  pitch 15 and at pitch 0, the two frames of step 6, step 7 in adventure, step 9, the tank of step 10 and the scene out
  of the water (each first without and then with the W fix, then with blindness), step 11 with invisibility and with
  `minecraft:glowing` (suit on, then suit off), step 12 (station placed with a click, the frame on it, the suit on,
  survival, pitch 30 and pitch 55, a right click at each).
- Command, from the checkout: `EXO_ACCEPT_EULA=true bash .../final-fix/passi.sh 1.21.1-neoforge .../final-fix/n21`;
  output in `.../final-fix/n21.out`.
- Result: `exit=0 seconds=202`; `log-check.txt` empty; `Suit rendering failed` / `Suit geometry has no bones` lines:
  0 in `client.log`, 0 in `gradle-client.log`. The Glowing branch (OutlineBufferSource, no `endBatch`) threw nothing
  and the lamps were lit, so no stop condition.
- Folder: `<scratchpad>/final-fix/n21/`, 27 PNGs (24 step
  shots and the three final ones of `client_shot.sh`, which I did not look at), plus the logs.

The 24 step shots, all opened, with measures (`arm_measure.sh`; `luci` in `960x440+0+0`, the SCENE_RECT of
`m4d_shots.sh`, unless said otherwise):

| Shot | What it shows |
|---|---|
| `l117-giorno-retro` | step 2 at pitch 15, by day, from behind: by eye the same as `m4c-screenshot/1.21.1-neoforge-terza.png`. 5100 px differ, 5097 of them in `400x177+280+284`, on the suit's two arms (a difference mask shows two strips along the arms, nothing else); consistent with the vanilla idle arm sway, which the suit copies and which depends on the tick of the shot |
| `l117-giorno-fronte` | step 2 at pitch 15, by day, front: the suit, the three red chest bars at the right |
| `l117-buio-retro` | step 3 at pitch 15: 4 px differ from `m4d-screenshot/1.21.1-neoforge-buio-retro.png`; luci 2771 in `152x125+404+310`, the reference's value and box |
| `l117-buio-fronte` | step 3 at pitch 15, front: 255 px differ from `-buio-fronte.png` (box `318x181+321+301`, the lower body and arms); luci 209 in `22x24+556+349`, the reference's value and box |
| `l117-buio-retro-p0` | step 3 as written before the wave (pitch 0), from behind: a level view; luci 4083 in `154x150+403+278` against 2771 in `152x125+404+310` at pitch 15 (taller box, starting 32 px higher) |
| `l117-buio-fronte-p0` | the same, front: luci 257. The chest bars, 227 in `19x23+552+371` (22 px lower than at pitch 15), and **a 30x1 row of lamp-red pixels, `30x1+438+292`, just below the left half of the visor**, which no reference shot and no pitch-15 shot has (luci 0 in `200x40+390+250` of `l117-buio-fronte`). See Concerns |
| `l119-avventura` | step 7 in adventure, facing north, first person: the vanilla bars above the hotbar, red hearts, food (drumsticks), the empty XP bar; the chat line of the mode change covers the armour row |
| `l134-vasca` | the tank after `/tp @s 27.5 -60 0.5 0 0`: the suit turned about 45 degrees |
| `l134-vasca-w` | after W for 0.8 s and the same `/tp`: square from behind, cell lit |
| `l132-vasca-cecita` | blindness in the tank: the suit barely visible, the cell dim red on it; top right the effect icon, an eye crossed by a red stroke |
| `l134-fuori` | `/tp @s 0.5 -60 -1.5 180 15` out of the water: the suit turned about 45 degrees |
| `l134-fuori-w` | after W and the same `/tp`: square from behind |
| `l132-fuori-cecita` | blindness out of the water: the same as in the tank, with the icon top right |
| `f2-terza` | step 11's room, facing north, suit on, from behind, after the W fix: square suit, cell and two upper lamps lit; luci 4083 |
| `f2-invisibile` | invisibility: the suit and its lamps stay (luci 4083); the effect icon top right |
| `f2-luminescenza` | Glowing, from behind: the lamps lit exactly as without the effect (luci 4083 = 4083), a thin white outline (about 2 px) along the suit's silhouette, also seen through the translucent hotbar slots; the effect icon top right |
| `f2-luminescenza-fronte` | Glowing, front: chest bars and visor glass lit (luci 311; `chiari` 42 in the visor box `80x12+440+266`), the same white outline |
| `f2-luminescenza-prima` | Glowing, first person: no outline (the own body is not drawn), only the icon; the thin dark square around the crosshair is the vanilla highlight of the targeted wall block |
| `f2-luminescenza-senza-tuta` | Glowing, suit off: the white outline around the player's own silhouette |
| `f2-senza-tuta` | suit off, effect cleared: the dark room, the player from behind, dim, no outline, no suit HUD |
| `l120-p30` | step 12, suit on, `/tp @s 0.5 -60 9.5 0 30`: the crosshair on the frame standing on the station (its hips); in survival the hearts and food bars, with the chat line of the mode change over the armour row |
| `l120-p30-clic` | right click there: "You are already inside an exoframe" on the action bar, no screen |
| `l120-p55` | the same with pitch 55: the crosshair on the station's front, below the frame; above the hearts the grey armour icons |
| `l120-p55-clic` | right click there: the station screen opens, with the suit preview |

Also used, from earlier runs of this branch (dev client, with the layer): Task 3's `scratchpad/t3/m3d-f20/inventario.png`
and `m3d-n21/inventario.png`, opened. On 1.20.1-forge the suit in the inventory preview spills over the armour slots and
above the window; on 1.21.1-neoforge it is clipped to the preview box (for L123).

Checks made without the client:
- `textures/mob_effect/blindness.png` has the same md5 (`cc784197…`) in the 1.20.1 and 1.21.1 client jars, so the icon
  of L132 is the same on both versions.
- The world list: the class strings of `SelectWorldScreen` hold `selectWorld.delete`, and those of
  `WorldSelectionList$WorldListEntry` hold `selectWorld.deleteQuestion` and `selectWorld.deleteButton`, on both versions
  (mapped merged jars in the Loom cache). In `it_it.json`: "Elimina", "Vuoi davvero eliminare questo mondo?",
  "Elimina"; in `en_us.json`: "Delete", "Are you sure you want to delete this world?", "Delete".
- `frame/DebugWear.java` neither teleports nor turns the player, so a `/tp ... 0 55` before `/exoframe debug wear` keeps
  pitch 55 once the suit is on (L120).
- Labels from the language files (`scratchpad/t3/lang`, the same hash as the Loom asset index):
  `effect.minecraft.glowing` "Luminescenza"/"Glowing", `options.graphics.fancy` "Sofisticata", `.fabulous`
  "Favolosa!", `options.framerateLimit.max` "No"/"Unlimited", `selectWorld.allowCommands.new` "Allow Commands" (1.21.1
  only); the mod's `message.redstone_exoframes.already_inside` "Sei già dentro un telaio"/"You are already inside an
  exoframe".

## What changed, item by item

Line numbers are at HEAD (`8a5feb2`).

**F1 (indexes).**
- `README.md:38`: after the `m4c_shots.sh` clause, the `m4d_shots.sh` clause, verbatim; in the `arm_measure.sh`
  sentence "della stazione, dell'HUD e delle luci", and ", i pixel rosso lampada, i pixel chiari" at the end of the list.
- `README.md:60`: appended "; `m4d-grafica.md` (parte 4d, le luci della tuta, con gli scatti di riferimento dal client
  vero in `m4d-screenshot/`)", verbatim.
- `tools/README.md:6-7`: `` `m4d_shots.sh` `` after `` `m4c_shots.sh` `` (rewrapped, at most 113 columns).
- `README.md:9` (the optional sentence): "È fatta poi la parte 4d, "la grafica": la stazione di manutenzione, la sua
  schermata, l'HUD e la vignetta del casco hanno la grafica scelta dal proprietario, lo stile A, "Officina", e la tuta
  ha le luci accese (...). È verificata nel cloud sulle quattro varianti e aspetta la conferma sul PC dai jar di
  produzione: le luci con la checklist `docs/test-in-gioco/m4d-grafica.md`, la grafica della stazione e dell'HUD con
  `m4a-stazione.md` e con la nota in testa a `m4c-hud.md`." (Scostamento 8.)

**F2 (Glowing).** `docs/test-in-gioco/m4d-grafica.md`:
- `:138` title "L'invisibilità, la Luminescenza e lo spettatore";
- `:140` the new bullet between invisibility and spectator: the review's line plus what the run showed: "le luci della
  tuta restano **accese**, come senza l'effetto, e attorno alla tuta compare il contorno del gioco base (nel client del
  cloud una linea bianca sottile lungo la sagoma della tuta); in alto a destra c'è l'icona dell'effetto. Annota che cosa
  vedi attorno alla tuta e fai uno screenshot. `/effect clear @s`.";
- `:65` "l'**invisibilità**, la **Luminescenza** e lo **spettatore** (passo 11)";
- `:206` "11 (che cosa si vede attorno alla tuta con la Luminescenza)" in the annotations list.

**L93 (Javadoc and log).**
- `client/SuitDraw.java:16-19`: the fix list's text, rewrapped (longest line 120 characters).
- `client/SuitDraw.java:88-89`: "Suit rendering failed with {}; the suit may be missing or incomplete (logged once
  until the entity renderers are reloaded)", split at the same place as before; prefix unchanged.
- `client/FirstPersonArm.java:186-188`: "(se l'errore arriva dopo il disegno del braccio della tuta, per esempio nella
  passata delle luci, si vedono i due)" after the second "il gioco disegna il suo braccio" (the error case).
- `compat/impl/client/SuitRendererImpl.java:177`: "; la tuta resta, senza le luci o con una parte di esse".
- Two more lines outside the list, Scostamenti 1-2: `SuitDraw.java:78-79` and `SuitLayer.java:23-25`.
- ASCII apostrophes (`cio'`, `e'`, `com'era`); every added Java line at most 120 characters.

**L98.** `docs/compat.md:200`: the parenthetical replaced verbatim.

**L116.** `m4d-grafica.md`: "Sofisticata" at `:63` (twice), `:103`, `:115`; `:63` "("Favolosa!", "Fabulous!")";
`:72` ", "Limite frequenza: No" in italiano" after `("Unlimited" nel gioco in inglese)`, as the list says.

**L122.** `m4d-grafica.md:195`: "(Open to LAN → Allow Cheats: ON, su 1.21.1 Allow Commands: ON → Start LAN World)".

**L133.** `m4d-grafica.md:192`: the replacement text verbatim; `:207` "e, se c'è, il crash report (o le righe di
`latest.log`) come dice il passo 15" after "ciascuno con il messaggio del loader". `:208` (a start-up crash without
the graphics mods) already defers to step 15 and stays true.

**L117 (pitch 15).** `m4d-grafica.md:114` step 2 `/tp @s 0.5 -60 0.5 0 15` ("rivolto a sud, con lo sguardo un po' in
basso, come negli scatti di riferimento"); `:115` step 3, the `/tp` and the W-fix `/tp` both `0 15`. Steps 4-5
inherit the pose, unchanged. At pitch 15 the shots match the references (4 and 255 px; luci 2771 and 209).

**L118 (step 3 order).** `m4d-grafica.md:115`: the crooked-body check right after the first F5; "Fai uno screenshot"
right after each view; "Premi F5 (la prima persona)" stays the last F5.

**L119 (adventure bars).** `m4d-grafica.md:119`: the list of what does not count ends with "e, in avventura, le barre
del gioco base sopra la barra degli oggetti: l'armatura, i cuori rossi, la fame e l'esperienza"; the `m4c-hud.md`
reference moved inside the parenthesis, so it no longer says the vanilla bars are in `m4c-hud.md`.

**L120 (step 12 crosshair).** `m4d-grafica.md:144`: the `/tp` before the wear is now `0.5 -60 9.5 0 55`, with "con la
tuta gli occhi sono più in alto, e con questa inclinazione il mirino sta sul fronte della stazione, sotto il telaio";
`:145` the bullet starts "con il mirino sul fronte della stazione, sotto il telaio, clic destro (se il mirino è sul
telaio, il clic dice "Sei già dentro un telaio", "You are already inside an exoframe", e la schermata non si apre:
abbassa un poco lo sguardo con il mouse e riprova)". Both views and both clicks were seen in the run.

**L121 (jars and worlds).** `m4d-grafica.md`:
- `:69` point A: the new jars in their own folder `jar-4d` (`gh run download ... -D jar-4d`, or copied from
  `build/libs/all/`), and `check_jars.sh <cartella jar-4d>`;
- `:71` point B: the old jar in another folder, `jar-prima-4d`; on a restart, quit, put the old jar in `mods`, restart
  and delete the world `telai-4d` just created (Giocatore singolo, clic sul mondo, "Elimina" (Delete), "Elimina"
  (Delete) at "Vuoi davvero eliminare questo mondo?"), so only one world has that name;
- `:101` point C: "dalla cartella `jar-4d`";
- `:115` step 3, last sentences: if the cell was dark, before noting non OK, compare `Get-FileHash ... | Format-List`
  of the jar in `mods` with the one of the same name in `jar-4d`; if they differ, quit, put the `jar-4d` jar back,
  restart with step 1's log check, re-enter `prova-4d`, redo the step without the `/fill` (the room is there), and note
  it.

**L123 (1.20.1 inventory).** `m4d-grafica.md:146`: "(su 1.20.1 la tuta, più grande del giocatore, esce dal riquadro
dell'anteprima, sopra gli slot dell'armatura e oltre il bordo della finestra; su 1.21.1 il gioco la taglia nel
riquadro: non è un errore)".

**L132 (blindness icon).** `m4d-grafica.md:131` "In alto a destra c'è l'icona dell'effetto, del gioco base (un occhio
barrato di rosso): non è una luce."; `:132` "e in alto a destra l'icona dell'effetto".

**L134 (W fix in step 10).** `m4d-grafica.md:130` the tank: "Premi F5 (da dietro); se la tuta è girata di traverso,
premi W per un attimo e ripeti `/tp @s 27.5 -60 0.5 0 0`."; `:132` out of the water: "(...; se la tuta è girata di
traverso, premi W per un attimo e ripeti il `/tp`)". Both seen turned without the W and square with it.

**L146 (Select-String prefix).** `m4d-grafica.md:209`: "..., ciascuna dopo il nome del file e il numero della riga
(`logs\latest.log:<numero>:`): la regola del `[` vale per il testo del log che viene dopo questo prefisso. Di queste
riporta la traccia; ...".

## Covering checks

Run on the final tree before the last commit (and the same, with the full Gradle run, before `3ce176b`); outputs in
`scratchpad/final-fix/build.out`, `checks.out`, `build2.out`, `checks2.out`.

| Check | Output |
|---|---|
| `./gradlew --console=plain` the four `build` and the four `collectJar` | before `3ce176b`: `BUILD SUCCESSFUL in 40s`, every `compileJava`, `test`, `build` and `collectJar` executed on the changed Java; before `8a5feb2` (one Markdown file changed since): `BUILD SUCCESSFUL in 1s`, up to date |
| JUnit per variant (the brief's command) | `1.20.1-forge 411`, `1.20.1-fabric 411`, `1.21.1-fabric 411`, `1.21.1-neoforge 411`; skipped+failures+errors 0 on each |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `git diff --check` | clean (exit 0) |
| the names grep on `git diff a59f764 -U0` added lines | nothing printed (exit 1) |

Also: no typographic quotes or dashes in the added lines (the only non-ASCII characters are Italian accented letters,
`×`, `→` and `§`, all already used in these files). Game tests and the dedicated server not run, as the brief says.

## Scostamenti

1. **`client/SuitDraw.java:78-79`, outside the list.** The catch comment said "si salta la tuta e si avvisa", which the
   new class Javadoc of the same file contradicts for a lamp-pass failure. Now "si salta il resto del disegno della tuta
   e si avvisa" (two lines, to stay within 120 columns). Rule "Keep docs true".
2. **`client/SuitLayer.java:23-25`, outside the list, a fourth Java file.** Its class Javadoc says what SuitDraw's said
   ("il fotogramma prosegue senza la tuta", pointing to SuitDraw); the review's L93 evidence missed it. Now "... senza
   la tuta o con una tuta incompleta.". Javadoc only.
3. **Step 2 W fix, outside the list.** With L134 every other third-person view (steps 3, 8, 9, 10, 11) has the
   conditional W fix; step 2 was the only one without it, and the client creates the player with a random body yaw
   (`client_shot.sh:566-569`). Added at `:114`. In the run the body was already straight at step 2 (the start pose had
   walked), so this branch was not exercised.
4. **L121, the delete path.** The review's "(Modifica → Elimina, Edit → Delete)" would not work: the Edit World screen
   has no delete button. Delete is on the world list itself ("Elimina", then "Elimina" at the question), checked in the
   class strings on both versions. The review's "controlla che in `mods` ci sia il jar del punto A" needed a method,
   because the names are the same: `Get-FileHash ... | Format-List` (`Format-List` so the 64-character hash is not cut
   in a narrow window). PowerShell is not available here: not run.
5. **L119 names more than hearts and food.** The adventure shot shows hearts, food and the XP bar; the armour row was
   under the chat line there. With the suit on, the armour bar is there in survival (`l120-p55`, once the chat line faded), and
   adventure draws the same bars, so it is named too: reasoned, not seen in adventure.
6. **F2 describes the outline.** The review's line only asked to note it; the brief allows a description once tried in
   the real client. It is written as what the cloud client showed, and "Annota" stays.
7. **L120 keeps the command order.** Instead of moving `/exoframe debug wear` before the `/tp`, the existing `/tp` gets
   pitch 55 (DebugWear does not turn the player, so the pitch survives the wear). In the run the pitch-55 view was taken
   after the wear with a second `/tp`, which gives the same rotation.
8. **README.md:9's last clause** splits the PC confirmation (lamps: m4d-grafica.md; station and HUD graphics:
   m4a-stazione.md and the head note of m4c-hud.md), as m4d-grafica.md's own last line says; the brief's wording named
   only m4d-grafica.md.
9. **Step 3's redo branch without the `/fill`** (`8a5feb2`, `:115`). My first text said "rifai questo passo" in the
   saved world, where the room already exists: a second `fill ... hollow` would change no block and answer with a red
   error. Now "rifai questo passo senza il `/fill` (la stanza c'è già)".
10. **Step 15's first bullet at pitch 15** (`8a5feb2`, `:186`). It says "rifai il passo 3" and asks "le luci della
    tuta accese come al passo 3?", but still used pitch 0 while step 3 now uses 15, and a level front view is the one
    where the red row of the concern below appears. Now `/tp @s 40.5 -60 40.5 0 15` ("la stessa inclinazione del passo
    3") and the conditional W fix after the first F5.

## Concerns and observations

- **A 30x1 row of lamp-red pixels below the left half of the visor** (`30x1+438+292`) in the dark, from the front, at
  pitch 0 (`l117-buio-fronte-p0`), on 1.21.1-neoforge. It is not in any pitch-15 shot or reference shot. In the dark only
  lit texels show, so the row is lit by the glow pass; whether it is an internal lamp seen through a gap or a lamp face
  seen exactly edge-on (the pitch-0 front camera is at the suit's eye height) I did not investigate, and a layer-less
  shot at that pose does not exist. No checklist step now asks for that exact view (steps 3 and 15 use pitch 15; step
  16 looks at the other player's suit from a normal player's eye height, from below). Not a drawing change for this
  wave; for the coordinator to judge (e.g. a line in the design's riporti, or a question to the PC).
- **The armour bar in adventure** (Scostamento 5) is reasoned from the survival shots, not seen in adventure.
- **`Get-FileHash` and the `Select-String` prefix** are PowerShell behaviour, not run here.
- **Additions outside the list**: Scostamenti 1-3, 9-10 (two Javadoc/comment lines, one W-fix sentence, two follow-ups
  of my own edits).
- HEAD moved from `a59f764` to `05885b2` during the wave (memory only); my three commits are on top of it.
