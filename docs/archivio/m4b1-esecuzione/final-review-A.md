# Final review A: the code of piece 4b-1 (dcbd1f4..957dc09)

- **Range:** base dcbd1f4 (main), head 957dc09, branch `m4-stazione`. The package is `final-review-A-dcbd1f4..957dc09.diff`: 14 code commits and 54 files under `src/`. `versions/*` and the build files do not change in the range (`git diff --stat` on them is empty).
- **Paths:** Java paths are relative to the mod's package root, the folder of `RedstoneExoframes.java` under `src/main/java/`. JUnit paths start with `test/`, short for the same package root under `src/test/java/`. Every other path starts at the checkout root.
- **How:** read-only, in five passes because the package is large. In each pass I read the final files in the checkout next to the diff:
  1. the pure core and the config: `RepairRule`, `StationView`, `Piece`, `ConfigValidation`, `ExoframesConfig`;
  2. the server side: `RepairMaterial`, `Payment`, `StationActions`, `StationMenu`, `StationViewCodec`, `StationTexts`, `FrameFitting`, `FrameInteractions`, `FrameSounds`, `RepairKitItem`, `ModItems`, `ModCreativeTabs`, `ExoframeCommand`;
  3. the client: `StationLayout`, `StationRepairPanel`, `StationScreen`;
  4. the game tests and the JUnit tests;
  5. resources and metadata: `en_us.json`; the recipes and advancements of both version trees; the kit's model and its PNG chunks; the three metadata files.
- **Not run:** no Gradle, client, game-test or server run. The counts are verified statically.
- **Also done:**
  - the Global Constraints greps on the added lines;
  - the rules greps of `docs/memoria/regole.md`;
  - two reference shots looked at: `docs/test-in-gioco/m4b-screenshot/1.21.1-neoforge-rotto.png` and `-risposta.png`.

### Strengths

- **Plan alignment.** Every entry of the plan's "Tipi nuovi e cambiati" is present with the planned signatures:
  - `StationView`: `Reply`, `ReplyArg`, `MAX_TEXT`, `MAX_ARGS`, `fits`, `withReply` and `repairNeeds`; `PieceInfo` with `unitPoints`, keeping the short constructors and the six-argument `of`;
  - `RepairRule`, `Piece.repair`, `Payment.count` and `take`;
  - `RepairMaterial` (`DEFAULT_ID`, `register`, `resolve`, `scrap`, `nameArg`);
  - `FrameFitting.Result.SLOT_TAKEN`, with the exhaustive `switch` in `FrameInteractions.result`;
  - the `REPAIR` and `KIT` sounds;
  - `RepairKitItem` (`TEXT_KEYS`, `COOLDOWN_TICKS`, `usePlaced`) and `ModItems.REPAIR_KIT` in stacks of 16;
  - `StationLayout` (the four rectangles, the pure rules, `ReplyClock`, `replyLines`) and `StationRepairPanel`;
  - `GameTestKit.Bench` with its helpers.

  Every deviation I found matches a ruling:
  - English only and 443 JUnit tests (B12, B13);
  - the debug words (B14, B15);
  - `Math.toIntExact` on the plan's units (B11);
  - the off-hand slot packet and its remote record in `Payment.take` (B18, then L1 and N1);
  - the size test tightened to 650/636 (Task 1's B2).
- **"The registry is the truth" holds in every new writer.**
  - **The station:** one `updatePlaced` gives every slot its points. Only if it succeeds come `Payment.take`, `refreshView` and one `REPAIR` (`station/StationActions.java:162-198`).
  - **The kit:** one `changeWorn` or `updatePlaced`. Only after a successful write come the kit consumed, the cooldown, the message and `KIT` (`content/RepairKitItem.java:94-124` and `:139-167`).
  - **A refused write** takes nothing, consumes nothing and says nothing.
  - **Creative mode** is decided by `instabuild` in the mod's code.
  - **Not in the added code:** no `isCreative()`, no `clearOrCountMatchingItems`, and no sound outside `FrameSounds`.
  - **Never paid from:** the cursor and the armor slots (`frame/Payment.java:111-115`).
- **No item lost or duplicated.**
  - **Station payment:**
    - The plan comes from the count made in the same call, on the server thread, with the same filter as the take. Only the registry write runs in between, so the units taken equal the plan's.
    - The count saturates at `Integer.MAX_VALUE`, so `toIntExact` cannot throw, and creative never calls `take`.
  - **Same tick:** two menus on one frame, or two kits on one frame, each re-read the record and pay only for what they repair (`twoMenusRepairingOneFramePayOnce`, `twoPlayersInOneTickRepairTwice`).
  - **Off-hand sync after L1 and N1:** it is minimal and correct.
    - One inventory-slot packet goes out, for slot 40, plus `setRemoteSlot(45)`, so the inventory menu compares against what the client really holds when the station closes.
    - No armor slot is marked as sent.
- **Replies.**
  - The serial travels in the view: no new packet.
  - Writer and reader share the same 100-character cap, with forged-buffer tests (`test/station/StationViewCodecTest.java`).
  - The clock lives outside `init()` (`client/StationScreen.java:111-153`), and a click that sends a number clears it (`:393`).
  - Resizing the window, fullscreen or a scale change cannot bring a reply back (Review Focus 3).
- **The client decides nothing from its own config.**
  - Widget states, labels and tooltips come from the view's unit points, material id, count and `free`, through the same `RepairRule` the server uses (`client/StationLayout.java:659-757`).
  - The resolved material is readable only through `RepairMaterial.scrap(MinecraftServer)`.
  - An id the client does not know, or air, leaves the box empty without throwing (`StationRepairPanel.materialIcon`).
- **Arithmetic.**
  - Every sum and product is in `long`: `RepairRule.plan`, `unitsToFull`, `lowerShare` and `Piece.repair`.
  - Tests sit at `Integer.MAX_VALUE` (`RepairRuleTest.largeDurabilitiesDoNotOverflow`, `PieceConditionTest.repairAddsInLongNearIntMax`).
  - The labels are capped: "999+" and "99+".
- **Tests check behaviour.**
  - After every press the game tests check the record, the ingots in each place (hotbar, inventory, off hand, cursor, head), the reply with its serial, and the sounds.
  - They also check that no message reached the action bar.
  - Refused writes are opened and closed in one synchronous body.
  - The Review Focus cases each have their test: 1 `twoMenusRepairingOneFramePayOnce`; 2 the second step of `repairWithAllSelectedReachesThePiecesInOrder` plus `RepairRuleTest`; 3 the clock test; 4 the capped labels; 5 `offhandKitWithTheSuitOnRepairsThePlacedFrame`.
- **The counts match the ledger.**
  - **JUnit:** 443 `@Test` in `src/test/java`, against 411 at base. The changes: `LangFilesTest` −2, `StationLayoutTest` +6, `ConfigFileTest` +1, `PieceConditionTest` +3, `ExoframesConfigTest` +4, `RepairRuleTest` +13, `StationViewTest` +4, `StationViewCodecTest` +3. There are no parameterized, repeated or factory tests.
  - **Game tests:** 281. That is the 282 `add(tests,` lines minus the Javadoc example at `gametest/GameTestKit.java:101`. The base had 256; this piece adds `RepairGameTests` 14, `RepairKitGameTests` 10 and `StationActionGameTests` 1.
- **The owner's rules.**
  - **Player-visible texts:**
    - `en_us.json` carries the plan's new and changed texts word for word, and none of its 137 values is Italian.
    - `it_it.json` is gone, with no reference left in `src` or `tools`.
    - The three metadata descriptions are English.
    - The debug words are `bare`, `scrap` and `off`, with English argument names.
  - **Comments:** Javadoc and comments are Italian with ASCII apostrophes. They cite the design ("design M4 §19.x", "scelta N" of §19.4) and never the plan, a task or a ruling; "piano" in the code is `RepairRule.Plan`.
  - **Placement rules:** no Stonecutter condition, client import or Minecraft import is added where the rules forbid one, and no model or vendor name appears.
  - **Width:** one added line exceeds 120 characters (H1).
- **Compatibility with earlier worlds and configs.**
  - No saved-data format changes: the view is a packet, and the kit is a new item.
  - A 3c file and a 4a file load silently, with the new keys at their defaults, and are not rewritten. A JSON `null` text field gives one problem and the default (`test/configfile/ConfigFileTest.java`).
  - The recipe and advancement files follow each version's format:
    - the result is `item` on 1.20.1 and `id` on 1.21.1;
    - the folders are `recipes/` and `advancements/` on 1.20.1, `recipe/` and `advancement/` on 1.21.1;
    - `DataGameTests.RECIPES` repeats the kit's shape by hand.

### Issues

#### Critical (Must Fix)

None.

#### Important (Should Fix)

None.

#### Minor (Nice to Have)

- **FA1. The kit in the off hand with the suit on and the main hand empty (plan-level)** (`frame/FrameInteractions.java:137-165`, `action` and `mainHandAction`).
  - **What happens.**
    - The player wears the suit, the main hand is empty and the kit is in the off hand.
    - A right-click on a placed frame resolves to the main hand's `ENTER`, and `FrameEntry.enter` refuses it. It checks the cell first, so the message is `ALREADY_INSIDE` when the placed frame has a charged cell and `NO_CELL` otherwise.
    - The kit does nothing.
  - **This is deliberate.**
    - Design §19.4 choice 12 defines "the main hand does nothing" as `action()` giving `NONE` (a weapon, a block).
    - The plan's Task 6 sends this case to `docs/compat.md`, which declares it at `:434`: "con la tuta già addosso l'ingresso è rifiutato con il suo messaggio".
  - **It strains the next sentence of choice 12:** "Con la tuta addosso, il clic con il kit su un telaio piazzato ripara quello piazzato, da tutte e due le mani". With a suit on, the empty-hand `ENTER` can never succeed, so in effect the main hand does nothing.
  - **Effect on the player.** A player who keeps the kit in the off hand gets a refusal instead of a repair, and must move the kit or hold something inert in the main hand. In that same off hand the kit does repair the worn suit with a click in the air.
  - **Fix, if the owner wants it.**
    - In `action()`, for the off hand, treat a main-hand `ENTER` as nothing while `Compat.frameState().get(player)` is present. That is true on both sides, so `clientResult` follows.
    - Add one step to `offhandKitWithTheSuitOnRepairsThePlacedFrame`.
  - **Can wait.** It is a design question for the owner, not an implementation defect.
- **FA2. Two buttons labelled "All" with different meanings (plan-level)** (`src/main/resources/assets/redstone_exoframes/lang/en_us.json:83` and `:94`).
  - **The two buttons.**
    - "All" (`gui.redstone_exoframes.station.all`) selects all pieces.
    - "All: N" (`gui.redstone_exoframes.station.repair_all`) repairs to the maximum.
    - They now share one screen with different meanings (`m4b-screenshot/1.21.1-neoforge-rotto.png`).
  - **Why.** The Italian distinction between "Tutti" and "Tutto: N" collapsed when the mod became English-only (§19.7).
  - **What already helps.** The tooltips tell the two apart, and both texts are the design's (§5.16 and the plan's "Testi").
  - **Can wait.** §20 already sends the cost texts to 4b-2, which rebuilds the cost row. A distinct label that fits the 59-pixel button belongs there.
- **FA3. A Javadoc that still calls `repairFraction` the kit's rule** (`core/armor/Piece.java:92-102`).
  - **The Javadoc:** `repairFraction` still says "(0.25 = kit di riparazione: +25%)".
  - **Why that is untrue now.**
    - Since this piece the kit uses `RepairRule.kitPoints` with `Piece.repair`, following design §19.2 point 1: one calculation in `RepairRule` for the station and the kit.
    - `repairFraction` has no production caller; the only caller is `test/core/armor/PieceConditionTest.java:37-41`.
    - It also lacks the one-point minimum of choice 7.
  - **Why it matters.** A reader would take it for the kit's rule.
  - **Fix:** reword the Javadoc: a fraction repair the mod no longer uses, the kit's rule being `RepairRule.kitPoints`. Do not remove the method: design §19.2 point 1 and §19.4 choice 7 name it ("come `repairFraction`").
  - **Fix before merge.** It is one clause, and the documents must stay true.

### Deferred minors triage (the code area)

**Resolved by later tasks (checked at head):**
- **A3 = B5, the space before "..."**
  - `client/StationLayout.java:815` strips trailing spaces.
  - `test/client/StationLayoutTest.java:487-495` asserts "its owner can use...".
- **B2, the codec's size budget** (`test/station/StationViewCodecTest.java:110-131`)
  - The test asserts at most 650 bytes and exactly 636.
  - It also reads the largest view back.
- **G1, a take that asks for more than the player has** (`gametest/RepairGameTests.java:204-210`)
  - Taking 99 of the two left gives 2.
  - The cursor and the head are untouched.

**Fix before merge.** These are doc-only fixes for one batch, with no count change:
- **E2** (`station/RepairMaterial.java:26-29`).
  - **What is untrue:** "nessun server risolverebbe il campo del client, che resterebbe vuoto" is false after a singleplayer world in the same session. The integrated server's `SERVER_STARTING` sets the field in the client's JVM.
  - **What still holds:** the conclusion, that the client must not read the field, which is why the accessor wants the server.
  - **Fix:** reword it, for example "il campo del client non e' quello del server: vuoto, o lasciato da un mondo in locale aperto prima nella stessa sessione". Clearing the field on `SERVER_STOPPED` is not needed.
- **J4** (`client/StationLayout.java:267-270`).
  - `MATERIALE` says "quando il giocatore ne ha", but it is also the creative box (`Material.FREE`).
  - `MATERIALE_SPENTO` says "il giocatore non ne ha", but it is also the box with nothing to repair (`Material.NONE`).
  - `materialSprite` (`:541`) maps them that way. The fix is two Javadoc lines.
- **F1, its Javadoc part.**
  - **The first sentence:** `gametest/StationActionGameTests.java:55` says "Come in StationMenuGameTests, sul banco ... (GameTestKit.Bench)", but `StationMenuGameTests` never uses `Bench`.
  - **The second sentence:** `gametest/GameTestKit.java:94-97` names `StationMenuGameTests` among the users of the helpers, `modMessages` included.
    - `StationMenuGameTests.java:1088-1098` shadows that helper with its own list-returning `modMessages`.
    - The sentence also leaves out `RepairKitGameTests`, which uses the helper (`gametest/RepairKitGameTests.java:338`, `:422`).
  - **Fix:** correct the two sentences.
  - **Merging the two helpers can wait:** a wrong use does not compile.
- **FA3**, above.

**Can wait:**
- **A2** (`compat/impl/client/ContainerScreenBase.java:22-25`).
  - **The gap:** the list of members left to subclasses lacks `containerTick`.
  - **Why it can wait:**
    - The list is incomplete, not untrue.
    - `docs/compat.md:248` names `containerTick`.
    - The file is outside this piece; fix it on its next touch.
- **B6, a game test that A's reply does not reach B's menu.**
  - **Why no shared path exists:**
    - The reply lives in each menu (`station/StationMenu.java:128-130`, `:294-297`).
    - `viewFor` takes the menu's own reply (`:423`).
  - **What already covers it:** `RepairGameTests.twoMenusRepairingOneFramePayOnce` (`:480-483`) shows two menus on one frame with different replies.
- **C3, and Task 9's observations (3) and (4) that ruling B13 forwards.**
  - **Where Italian texts remain:** these comments cite Italian texts the mod no longer has:
    - `test/client/HudLayoutTest.java:60-61` ("Senza cella", 57 px);
    - `test/client/StationLayoutTest.java:373` ("Danneggiato", 60 px);
    - `client/StationHeader.java:25` ("Braccio sinistro: vuoto").
  - **Why it can wait:**
    - The tests remain valid geometry checks, with more margin than the English texts need.
    - The header layout is still right. By estimate (about 82 px from the font's advances, not measured), "Left arm: empty" fits the 110-pixel name row, so that parenthetical is now only history.
    - Italian design names inside Italian comments ("Ripara", "Tutto", "Tutti") follow the rule that documents stay Italian.
  - **When:** reword these when the files are next touched.
- **E4, `SERVER_STARTED` instead of `SERVER_STARTING`.**
  - **Why it can wait:**
    - The swap would change design §19.4 choice 10, and it is recorded in §20 for the next part that touches `RepairMaterial`.
    - Today the dedicated-server runs prove the hook on the four loaders.
    - The per-loader WARN counts prove the fallback.
- **F2** (`station/StationMenu.java:384-394`).
  - **The gap:** `broadcastChanges`'s Javadoc does not say that a change of the player's material count also sends a view.
  - **Why it can wait:**
    - The Javadoc is incomplete, not untrue.
    - The Javadoc of `viewFor` (`:211-213`) says it.
    - Fold it into the doc batch if convenient.
- **H1** (`station/StationActions.java:151`).
  - **The gap:** the line has 121 characters.
  - **Why it can wait:** it is a Javadoc line, and no tool checks the width.
- **H2** (`station/StationActions.java:193`).
  - **The gap:** the return of `Payment.take` is ignored.
  - **Why it can wait:**
    - A mismatch is unreachable: count and take run back to back on the server thread with the same filter, and only the registry write sits between them.
    - A defensive ERROR would be harmless but adds nothing today.
- **J1, no JUnit test at exactly one ingot** (`test/client/StationLayoutTest.java:598`).
  - **What catches it today:** the real client catches the one-ingot boundary on four variants, through m4b's `materiale` check (the "1" in `rotto`, `NUMBER_MIN`) and its `ripara` check.
  - **If done:** `Material.ON` at a count of 1 is one more assertion in the same test, with no count change.
- **J2, the "99+" label over the box's border** (`client/StationRepairPanel.java:128`).
  - **The gap:** the Task 5 review reported that "99+" paints over the box's frame. As I recall vanilla's `renderItemDecorations` (not checked with javap here), it right-aligns the label at x+17, so the 18-pixel "99+" starts one pixel left of the icon area, on the box's left border.
  - **Why it can wait:** it is cosmetic, and it shows only at 100 units or more.
- **J6, the creative tooltips.**
  - **The gap:** in creative the tooltips say "Free in creative", so the exact count above 999 appears nowhere.
  - **Why it can wait:** design §20 decided it ("Vince 'gratis'").
- **K1, the duplicated kit-test helpers.**
  - **The duplicates:** `gametest/RepairKitGameTests.java:497-503` and `:552-555` repeat `assertDurabilities` and `condition` of `RepairGameTests`.
  - **`Field`** (`:561-645`) overlaps `Bench`, but it serves another setup: suits and no station.
  - **What to do, and when:** this is test-only duplication. Move the two small helpers into `GameTestKit` when a third user appears. Folding `Field` into `Bench` would be premature.
- **K2, no game test of a capped kit message** ("Torso: +10").
  - **Why it can wait:**
    - The cap lives in `RepairRule.kitPoints`, which `test/core/station/RepairRuleTest.java:111` tests.
    - Both kit paths pass the same `points` to the repair and to the message (`content/RepairKitItem.java:116-121`, `:157-163`).
  - **If added:** make it a step inside an existing kit test, for example a frame with one piece at 170/180 that ends at 180 with "Helmet: +10".
  - **Not a new test:** a new test makes 282 and breaks the 281 in `README.md`, design §20, the PC checklist and the ledger.
- **N3, the off-hand record after a five-action swap under the station** (`frame/Payment.java:101-106`).
  - **Why it can wait:**
    - Vanilla has the same blind spot with any menu that lacks the off hand.
    - It takes a deliberate sequence, and it corrects itself at the next change of that slot.
  - **A possible fix:** the station's close could send the off-hand slot once, but that is not worth a new override now.

**Parked items:** the ledger has no line marked "parked".

**Outside this area (reviewer B):** A1 = B3, B1, C2, D2, E1, E3, J3, J5, J7, K3, L3, L4, N2, T2, T3, T4, the Task 9 placeholders in the checklists, and the step-21 note.

### Declined to judge

- **A client of another version against a 4b-1 server (or the reverse).** The station view grew without a protocol version, so a mismatched client cannot decode it. The prompt scopes compatibility to worlds and configs, and the codec says that only a server of the same version writes the view.
- **`tools/` and `docs/`:** these are reviewer B's area. I read `docs/compat.md:248` and `:434` only where the code's behaviour depends on them.
- **What only the client runs show** (rendering, timing, the reply at other interface scales): these cannot be run here. I relied on the ledger's recorded runs and on two reference shots.
- **Builds and test runs on the four variants:** no Gradle or game-test run is allowed, so I verified the counts statically only.
- **A reply argument whose translation the client lacks** (an item of a server-only mod): the reply would show the raw key. That is rare, since `missing` answers only a late view, and it is outside the plan, which builds the argument from `getDescriptionId()` by design.
- **Item tags as the repair material, and station repair of tiers other than Scrap:** both are outside the spec (§19.4 choice 11; M5).
- **Automation that clicks placed frames as a fake player, with kits, on unlocked frames:** emergent, consumes kits, and outside the spec.
- **The reply's visible time:** a reply shows for 59 client ticks, not 60, because the first tick runs in the same `containerTick` as `see`. No player can tell, and the gate's `risposta-finita` shot comes 4 s later.
- **The per-tick cost of `viewFor`** (`Payment.count` over 37 stacks per open menu): negligible.

### Recommendations

1. Before the fast-forward, make one doc-only batch: E2, J4, the two F1 Javadocs and FA3 (F2 too, if convenient). The counts do not change. The standard end-of-task commands and a scoped re-read are enough.
2. Take FA1 and FA2 to the owner as design questions. Neither blocks 4b-1.
3. When 4b-2 touches `GameTestKit` and the kit tests, move K1's two helpers. If K2 is wanted, add it as a step inside an existing test, never as a new test.
4. Leave E4 in §20 as it is: the next change of `RepairMaterial` decides it.

### Assessment

**Ready to merge?** With fixes

**Reasoning:** The code matches the plan, design §19 and every ruling. It has no Critical or Important issue, and no path loses or duplicates an item. One doc-only batch (E2, J4, the two F1 Javadocs, FA3) should correct the untrue Javadocs before the fast-forward; every other open minor can wait.
