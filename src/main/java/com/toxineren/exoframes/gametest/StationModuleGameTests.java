package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.ModuleItem;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameSounds.Sound;
import com.toxineren.exoframes.station.StationActions;
import com.toxineren.exoframes.station.StationActions.Outcome;
import com.toxineren.exoframes.station.StationMenu;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/**
 * Test in gioco dei moduli alla stazione di manutenzione (design moduli §7.2-§7.4): costruirne uno con i materiali
 * dell'inventario, montarlo dal cursore su un pezzo e toglierlo, e perche' un pulsante non fa nulla. Nessun modulo
 * pagato si perde o si duplica: con l'inventario pieno cade ai piedi, in due ne esce uno solo, e se il registro rifiuta
 * la scrittura resta dov'era. Stanno sul banco dei test della stazione ({@link GameTestKit.Bench}), con A in
 * sopravvivenza e un suo telaio, dove non e' detto altro. I costi sono quelli della mod: i servomotori vogliono 4
 * lingotti di ferro, 4 di rame, 2 pistoni e 4 polveri di redstone.
 */
public final class StationModuleGameTests {
    /** Gli slot dell'inventario principale del giocatore: la barra e le tre file. */
    private static final int MAIN_INVENTORY_SLOTS = 36;

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public StationModuleGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "buildPaysAndHandsOver", StationModuleGameTests::buildPaysAndHandsOver);
        add(tests, "missingMaterialSaysWhichAndTakesNothing",
                StationModuleGameTests::missingMaterialSaysWhichAndTakesNothing);
        add(tests, "creativeBuildsForFree", StationModuleGameTests::creativeBuildsForFree);
        add(tests, "fullInventoryDropsTheModuleAtYourFeet",
                StationModuleGameTests::fullInventoryDropsTheModuleAtYourFeet);
        add(tests, "mountTakesOneFromTheCursor", StationModuleGameTests::mountTakesOneFromTheCursor);
        add(tests, "fourRefusalsSayWhy", StationModuleGameTests::fourRefusalsSayWhy);
        add(tests, "unmountGivesItBackAndTurnsTheVisorOff",
                StationModuleGameTests::unmountGivesItBackAndTurnsTheVisorOff);
        add(tests, "twoPlayersTakeOffTheSameModuleOnce", StationModuleGameTests::twoPlayersTakeOffTheSameModuleOnce);
        add(tests, "lockedFrameRefusesModules", StationModuleGameTests::lockedFrameRefusesModules);
        add(tests, "readOnlyRegistryTakesNothing", StationModuleGameTests::readOnlyRegistryTakesNothing);
        return tests;
    }

    /**
     * Costruire prende i quattro materiali e da' il modulo (design moduli §7.3). A li ha sparsi: il ferro nella barra,
     * il rame in due pile, i pistoni nell'inventario, le polveri nella seconda mano. La vista dell'apertura conta i
     * sette materiali del listino, nel suo ordine; al tick dopo il pulsante conta quelli rimasti, e il telaio e' quello
     * di prima.
     */
    private static void buildPaysAndHandsOver(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            bench.frame(scrapState(bench.a, 5_000));
            Inventory inventory = bench.a.getInventory();
            inventory.setItem(0, new ItemStack(Items.IRON_INGOT, 10));
            inventory.setItem(1, new ItemStack(Items.COPPER_INGOT, 3));
            inventory.setItem(12, new ItemStack(Items.COPPER_INGOT, 3));
            inventory.setItem(20, new ItemStack(Items.PISTON, 5));
            bench.a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.REDSTONE, 6));
            StationMenu menu = bench.open(bench.a);
            StationView opened = menu.view();
            helper.assertTrue(menu.offers().materials().equals(List.of("minecraft:iron_ingot",
                    "minecraft:copper_ingot", "minecraft:piston", "minecraft:redstone", "minecraft:spyglass",
                    "minecraft:glowstone_dust", "minecraft:diamond")), "the materials are "
                    + menu.offers().materials());
            helper.assertTrue(opened.owned().equals(List.of(10, 6, 5, 6, 0, 0, 0)), "the opening view counts "
                    + opened.owned());
            assertPress(helper, menu, bench.a, build(ModuleType.SERVOS), Outcome.DONE);
            assertMaterials(helper, bench.a, 6, 2, 3, 2, "after building the servos");
            assertHas(helper, bench.a, ModuleType.SERVOS, 1, "after building the servos");
            assertQuiet(helper, bench, bench.a, menu, Optional.empty(), List.of(Sound.BUILD),
                    "after building the servos");
            bench.last(1, h -> {
                StationView sent = menu.lastSentView();
                h.assertTrue(menu.viewsSent() == 1 && sent.owned().equals(List.of(6, 2, 3, 2, 0, 0, 0)), "a tick later "
                        + menu.viewsSent() + " views were sent, the last with the counts " + sent.owned());
                h.assertTrue(sent.pieces().equals(opened.pieces()) && sent.cell().equals(opened.cell())
                        && sent.unlocked() == opened.unlocked() && sent.reinforced() == opened.reinforced(),
                        "building changed the frame: " + sent + ", it was " + opened);
            });
        });
    }

    /**
     * Se un materiale non basta non si prende nulla, nemmeno degli altri, e la risposta dice qual e' e quanti ne vuole
     * il costo, non quanti ne mancano (design moduli §7.3). A ha un pistone solo; gli altri cinque sono sul cursore, da
     * dove non si paga. Al tick dopo il visore vuole sei lingotti di ferro, e A ne ha quattro: la risposta dice il
     * ferro, il primo nell'ordine del costo, e non il cannocchiale che manca del tutto.
     */
    private static void missingMaterialSaysWhichAndTakesNothing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            bench.frame(withPieces(bench.a, PieceSlot.HELMET));
            giveMaterials(bench.a, 4, 4, 1, 4);
            StationMenu menu = bench.open(bench.a);
            menu.setCarried(new ItemStack(Items.PISTON, 5));
            assertPress(helper, menu, bench.a, build(ModuleType.SERVOS), Outcome.REFUSED);
            assertMaterials(helper, bench.a, 4, 4, 1, 4, "without enough pistons");
            assertHas(helper, bench.a, ModuleType.SERVOS, 0, "without enough pistons");
            assertQuiet(helper, bench, bench.a, menu, reply(1, StationTexts.MISSING, StationView.ReplyArg.plain("2"),
                    StationView.ReplyArg.translatable("block.minecraft.piston")), List.of(), "without enough pistons");
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, build(ModuleType.NIGHT_VISION), Outcome.REFUSED);
                assertMaterials(h, bench.a, 4, 4, 1, 4, "without enough iron");
                assertHas(h, bench.a, ModuleType.NIGHT_VISION, 0, "without enough iron");
                assertQuiet(h, bench, bench.a, menu, reply(2, StationTexts.MISSING, StationView.ReplyArg.plain("6"),
                        StationView.ReplyArg.translatable("item.minecraft.iron_ingot")), List.of(),
                        "without enough iron");
                h.assertTrue(menu.getCarried().is(Items.PISTON) && menu.getCarried().getCount() == 5,
                        "the cursor holds " + menu.getCarried() + ", expected five pistons");
            });
        });
    }

    /**
     * In creativa si costruisce gratis (design moduli §7.3): A ha tre lingotti di ferro, meno di quanti ne servono, e
     * li tiene. Ma solo cio' che ha un oggetto: il pulsante del jetpack non fa nulla e non dice nulla. Tornato in
     * sopravvivenza, allo stesso giocatore manca il ferro.
     */
    private static void creativeBuildsForFree(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            bench.a.setGameMode(GameType.CREATIVE);
            bench.frame(withPieces(bench.a, PieceSlot.HELMET));
            giveMaterials(bench.a, 3, 0, 0, 0);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, build(ModuleType.SERVOS), Outcome.DONE);
            assertMaterials(helper, bench.a, 3, 0, 0, 0, "in creative");
            assertHas(helper, bench.a, ModuleType.SERVOS, 1, "in creative");
            assertQuiet(helper, bench, bench.a, menu, Optional.empty(), List.of(Sound.BUILD), "in creative");
            bench.then(1, h -> {
                assertPress(h, menu, bench.a, build(ModuleType.JETPACK), Outcome.REFUSED);
                assertQuiet(h, bench, bench.a, menu, Optional.empty(), List.of(Sound.BUILD),
                        "after the button of a module without an item");
            });
            bench.last(2, h -> {
                bench.a.setGameMode(GameType.SURVIVAL);
                assertPress(h, menu, bench.a, build(ModuleType.SERVOS), Outcome.REFUSED);
                assertHas(h, bench.a, ModuleType.SERVOS, 1, "back in survival");
                assertQuiet(h, bench, bench.a, menu, reply(1, StationTexts.MISSING, StationView.ReplyArg.plain("4"),
                        StationView.ReplyArg.translatable("item.minecraft.iron_ingot")), List.of(Sound.BUILD),
                        "back in survival");
            });
        });
    }

    /**
     * Con l'inventario pieno un modulo pagato cade ai piedi e non si perde (design moduli §7.3), appena costruito e
     * appena tolto: fermo, con il ritardo di raccolta. Le pile dei materiali calano senza vuotarsi, quindi non si
     * libera nessun posto.
     */
    private static void fullInventoryDropsTheModuleAtYourFeet(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            FrameState state = withPieces(bench.a, PieceSlot.HELMET);
            state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.NIGHT_VISION));
            ExoframeEntity frame = bench.frame(state);
            for (int i = 0; i < MAIN_INVENTORY_SLOTS; i++) {
                bench.a.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
            }
            giveMaterials(bench.a, 64, 64, 64, 64);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, build(ModuleType.SERVOS), Outcome.DONE);
            assertMaterials(helper, bench.a, 60, 60, 62, 60, "after building with a full inventory");
            assertHas(helper, bench.a, ModuleType.SERVOS, 0, "after building with a full inventory");
            helper.assertTrue(assertDroppedAtFeet(helper, bench.a, item(ModuleType.SERVOS)).hasPickUpDelay(),
                    "the servos at the feet can be picked up at once");
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, take(ModuleType.NIGHT_VISION), Outcome.DONE);
                assertFitted(h, frame, Map.of(), "after taking the visor off");
                assertHas(h, bench.a, ModuleType.NIGHT_VISION, 0, "after taking the visor off");
                h.assertTrue(assertDroppedAtFeet(h, bench.a, item(ModuleType.NIGHT_VISION)).hasPickUpDelay(),
                        "the visor at the feet can be picked up at once");
                h.assertTrue(countInMainInventory(bench.a, Items.DIRT) == (MAIN_INVENTORY_SLOTS - 4) * 64,
                        "the dirt changed: " + countInMainInventory(bench.a, Items.DIRT));
            });
        });
    }

    /**
     * Montare prende un modulo solo dal cursore (design moduli §7.1, §7.3). A ne ha tre; il primo va sulla gamba
     * sinistra, e un altro clic nello stesso tick non passa. La vista dopo lo dice montato e spento, perche' gli manca
     * il compagno (§5.3); montato il secondo, funzionano tutti e due. In creativa il modulo resta sul cursore.
     */
    private static void mountTakesOneFromTheCursor(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapState(bench.a, 5_000));
            StationMenu menu = bench.open(bench.a);
            menu.setCarried(new ItemStack(item(ModuleType.SERVOS), 3));
            assertPress(helper, menu, bench.a, mount(PieceSlot.LEFT_LEG), Outcome.DONE);
            assertPress(helper, menu, bench.a, mount(PieceSlot.RIGHT_LEG), Outcome.THROTTLED);
            assertFitted(helper, frame, Map.of(PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS)), "after the left leg");
            assertCursor(helper, menu, ModuleType.SERVOS, 2, "after the left leg");
            assertQuiet(helper, bench, bench.a, menu, Optional.empty(), List.of(Sound.MOUNT), "after the left leg");
            bench.then(1, h -> {
                assertSeen(h, menu, PieceSlot.LEFT_LEG, 1, new MountedModule(ModuleType.SERVOS, false));
                assertSeen(h, menu, PieceSlot.TORSO, 2);
                assertPress(h, menu, bench.a, mount(PieceSlot.RIGHT_LEG), Outcome.DONE);
                assertCursor(h, menu, ModuleType.SERVOS, 1, "after the right leg");
            });
            bench.last(2, h -> {
                assertSeen(h, menu, PieceSlot.LEFT_LEG, 1, new MountedModule(ModuleType.SERVOS, true));
                assertSeen(h, menu, PieceSlot.RIGHT_LEG, 1, new MountedModule(ModuleType.SERVOS, true));
                bench.a.setGameMode(GameType.CREATIVE);
                menu.setCarried(new ItemStack(item(ModuleType.HYDRAULIC_BLADE)));
                assertPress(h, menu, bench.a, mount(PieceSlot.LEFT_ARM), Outcome.DONE);
                assertFitted(h, frame, Map.of(PieceSlot.LEFT_ARM, List.of(ModuleType.HYDRAULIC_BLADE),
                        PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS), PieceSlot.RIGHT_LEG,
                        List.of(ModuleType.SERVOS)), "after the blade in creative");
                assertCursor(h, menu, ModuleType.HYDRAULIC_BLADE, 1, "after the blade in creative");
            });
        });
    }

    /** Un modulo che li' non va, e che cosa dice la stazione. */
    private record Refusal(ModuleType module, PieceSlot slot, String key, StationView.ReplyArg... args) {
    }

    /**
     * Ogni modulo che non va dice perche' (design moduli §7.1), uno per tick: il pezzo sbagliato, tre volte, con dove
     * va; l'elmo che ha il suo posto occupato; il braccio che ha gia' una lama; la gamba che non c'e'. Su un posto
     * vuoto che non e' il suo il modulo dice dove va, non che il posto e' vuoto: chi ci montasse una gamba per il
     * visore la butterebbe. Ogni volta il telaio e il cursore restano com'erano, e nulla suona. Un lingotto sul cursore
     * non monta nulla e non dice nulla.
     */
    private static void fourRefusalsSayWhy(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            FrameState state = withPieces(bench.a, PieceSlot.HELMET, PieceSlot.TORSO, PieceSlot.LEFT_ARM,
                    PieceSlot.LEFT_LEG);
            Map<PieceSlot, List<ModuleType>> fitted = Map.of(PieceSlot.HELMET, List.of(ModuleType.SCANNER),
                    PieceSlot.LEFT_ARM, List.of(ModuleType.HYDRAULIC_BLADE));
            fitted.forEach(state::restoreModules);
            ExoframeEntity frame = bench.frame(state);
            StationMenu menu = bench.open(bench.a);
            String goesOn = "message.redstone_exoframes.station.goes_on.";
            List<Refusal> refusals = List.of(
                    new Refusal(ModuleType.NIGHT_VISION, PieceSlot.TORSO, goesOn + "helmet"),
                    new Refusal(ModuleType.HYDRAULIC_BLADE, PieceSlot.LEFT_LEG, goesOn + "arm"),
                    new Refusal(ModuleType.SERVOS, PieceSlot.LEFT_ARM, goesOn + "legs"),
                    new Refusal(ModuleType.NIGHT_VISION, PieceSlot.HELMET, StationTexts.NO_MODULE_SLOT),
                    new Refusal(ModuleType.HYDRAULIC_BLADE, PieceSlot.LEFT_ARM, StationTexts.MODULE_FITTED),
                    new Refusal(ModuleType.SERVOS, PieceSlot.RIGHT_LEG, StationTexts.EMPTY_SLOT,
                            StationView.ReplyArg.translatable("piece.redstone_exoframes.right_leg")),
                    new Refusal(ModuleType.NIGHT_VISION, PieceSlot.RIGHT_LEG, goesOn + "helmet"));
            for (int i = 0; i < refusals.size(); i++) {
                Refusal refusal = refusals.get(i);
                int serial = i + 1;
                bench.then(serial, h -> {
                    String when = "after " + refusal.module() + " on " + refusal.slot();
                    menu.setCarried(new ItemStack(item(refusal.module()), 2));
                    assertPress(h, menu, bench.a, mount(refusal.slot()), Outcome.REFUSED);
                    assertQuiet(h, bench, bench.a, menu, reply(serial, refusal.key(), refusal.args()), List.of(), when);
                    assertFitted(h, frame, fitted, when);
                    assertCursor(h, menu, refusal.module(), 2, when);
                });
            }
            bench.last(refusals.size() + 1, h -> {
                Optional<StationView.Reply> before = menu.reply();
                menu.setCarried(new ItemStack(Items.IRON_INGOT, 2));
                assertPress(h, menu, bench.a, mount(PieceSlot.LEFT_LEG), Outcome.REFUSED);
                assertQuiet(h, bench, bench.a, menu, before, List.of(), "after an ingot on the left leg");
            });
        });
    }

    /**
     * Togliere da' indietro il modulo e spegne il visore (design moduli §7.2, §7.3). Sull'elmo ci sono uno scanner e un
     * visore, accesi tutti e due: il pulsante e' del tipo, non del posto, e toglie il visore, che e' il secondo e sta
     * oltre l'unico posto dell'elmo (§5.1). Lo scanner resta acceso. Poi la lama: con tutti i pezzi scelti, o con il
     * braccio che non ce l'ha, non c'e' nulla da togliere.
     */
    private static void unmountGivesItBackAndTurnsTheVisorOff(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            FrameState state = withPieces(bench.a, PieceSlot.HELMET, PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM);
            state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION));
            state.restoreModules(PieceSlot.LEFT_ARM, List.of(ModuleType.HYDRAULIC_BLADE));
            state.activeToggles().addAll(Set.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION));
            ExoframeEntity frame = bench.frame(state);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, take(ModuleType.NIGHT_VISION), Outcome.DONE);
            Map<PieceSlot, List<ModuleType>> left = Map.of(PieceSlot.HELMET, List.of(ModuleType.SCANNER),
                    PieceSlot.LEFT_ARM, List.of(ModuleType.HYDRAULIC_BLADE));
            assertFitted(helper, frame, left, "after taking the visor off");
            helper.assertTrue(recordState(helper, frame).activeToggles().equals(Set.of(ModuleType.SCANNER)),
                    "after taking the visor off the modules switched on are "
                            + recordState(helper, frame).activeToggles());
            assertHas(helper, bench.a, ModuleType.NIGHT_VISION, 1, "after taking the visor off");
            assertQuiet(helper, bench, bench.a, menu, Optional.empty(), List.of(Sound.UNMOUNT),
                    "after taking the visor off");
            int[] without = {StationView.SELECT_ALL, StationView.selectionOf(PieceSlot.RIGHT_ARM)};
            for (int i = 0; i < without.length; i++) {
                int selection = without[i];
                bench.then(i + 1, h -> {
                    assertPress(h, menu, bench.a, selection, Outcome.SELECTED);
                    assertPress(h, menu, bench.a, take(ModuleType.HYDRAULIC_BLADE), Outcome.REFUSED);
                    assertFitted(h, frame, left, "with the selection " + selection);
                });
            }
            bench.last(without.length + 1, h -> {
                assertHas(h, bench.a, ModuleType.HYDRAULIC_BLADE, 0, "before choosing the arm with the blade");
                assertPress(h, menu, bench.a, StationView.selectionOf(PieceSlot.LEFT_ARM), Outcome.SELECTED);
                assertPress(h, menu, bench.a, take(ModuleType.HYDRAULIC_BLADE), Outcome.DONE);
                assertFitted(h, frame, Map.of(PieceSlot.HELMET, List.of(ModuleType.SCANNER)), "after the blade");
                assertHas(h, bench.a, ModuleType.HYDRAULIC_BLADE, 1, "after the blade");
                assertQuiet(h, bench, bench.a, menu, Optional.empty(), List.of(Sound.UNMOUNT, Sound.UNMOUNT),
                        "after the blade");
            });
        });
    }

    /**
     * Due giocatori che tolgono lo stesso modulo nello stesso tick ne hanno uno in due (design moduli §7.3): sul telaio
     * sbloccato di A con il visore, il pulsante di A lo toglie, e quello di B non trova piu' nulla.
     */
    private static void twoPlayersTakeOffTheSameModuleOnce(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ServerPlayer b = bench.player(Bench.OTHER_STAND);
            FrameState state = withPieces(bench.a, PieceSlot.HELMET);
            state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.NIGHT_VISION));
            state.setUnlocked(true);
            ExoframeEntity frame = bench.frame(state);
            StationMenu menuOfA = bench.open(bench.a);
            StationMenu menuOfB = bench.open(b);
            assertPress(helper, menuOfA, bench.a, take(ModuleType.NIGHT_VISION), Outcome.DONE);
            assertPress(helper, menuOfB, b, take(ModuleType.NIGHT_VISION), Outcome.REFUSED);
            assertFitted(helper, frame, Map.of(), "after the two buttons of the same tick");
            assertHas(helper, bench.a, ModuleType.NIGHT_VISION, 1, "after the button of A");
            assertHas(helper, b, ModuleType.NIGHT_VISION, 0, "after the button of B");
            helper.assertTrue(itemsIn(helper).isEmpty(), "on the ground there are " + itemsIn(helper));
            assertQuiet(helper, bench, b, menuOfB, Optional.empty(), List.of(Sound.UNMOUNT), "after the button of B");
        });
    }

    /**
     * Sul telaio bloccato di un altro i moduli non si toccano (design moduli §7.3, gli stessi permessi dei pezzi): B ha
     * la stazione aperta sul telaio di A, e A lo blocca. Prima che la schermata di B si chiuda, montare, togliere e
     * costruire non fanno nulla: il telaio, il cursore e i materiali di B restano com'erano. Ogni pulsante ha il suo
     * menu, perche' un menu ne fa passare uno per tick.
     */
    private static void lockedFrameRefusesModules(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ServerPlayer b = bench.player(Bench.OTHER_STAND);
            FrameState state = withPieces(bench.a, PieceSlot.HELMET, PieceSlot.LEFT_LEG);
            state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.NIGHT_VISION));
            state.setUnlocked(true);
            ExoframeEntity frame = bench.frame(state);
            giveMaterials(b, 4, 4, 2, 4);
            StationMenu mounting = bench.open(b);
            mounting.setCarried(new ItemStack(item(ModuleType.SERVOS), 2));
            StationMenu taking = bench.open(b);
            StationMenu building = bench.open(b);
            helper.assertTrue(Compat.frameState().updatePlaced(helper.getLevel().getServer(), frame.frameId(),
                    s -> s.setUnlocked(false)), "locking the frame failed");
            assertPress(helper, mounting, b, mount(PieceSlot.LEFT_LEG), Outcome.REFUSED);
            assertPress(helper, taking, b, take(ModuleType.NIGHT_VISION), Outcome.REFUSED);
            assertPress(helper, building, b, build(ModuleType.SERVOS), Outcome.REFUSED);
            assertFitted(helper, frame, Map.of(PieceSlot.HELMET, List.of(ModuleType.NIGHT_VISION)),
                    "after the buttons of B on a locked frame");
            assertCursor(helper, mounting, ModuleType.SERVOS, 2, "after the buttons of B on a locked frame");
            assertMaterials(helper, b, 4, 4, 2, 4, "after the buttons of B on a locked frame");
            for (ModuleType type : List.of(ModuleType.NIGHT_VISION, ModuleType.SERVOS)) {
                assertHas(helper, b, type, 0, "after the buttons of B on a locked frame");
            }
            bench.assertSounds(List.of(), "after the buttons of B on a locked frame");
        });
    }

    /**
     * Se il registro rifiuta la scrittura non si prende e non si da' nulla, e la stazione lo dice (design moduli §7.3):
     * montando, il modulo resta sul cursore; togliendo, al tick dopo, resta sul telaio. Costruire invece riesce,
     * perche' non scrive il telaio. La scrittura rifiutata si apre e si chiude nello stesso corpo sincrono: i test
     * girano insieme sullo stesso registro.
     */
    private static void readOnlyRegistryTakesNothing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            MinecraftServer server = helper.getLevel().getServer();
            FrameState state = withPieces(bench.a, PieceSlot.HELMET, PieceSlot.LEFT_LEG);
            Map<PieceSlot, List<ModuleType>> fitted = Map.of(PieceSlot.HELMET, List.of(ModuleType.NIGHT_VISION));
            fitted.forEach(state::restoreModules);
            ExoframeEntity frame = bench.frame(state);
            StationMenu menu = bench.open(bench.a);
            menu.setCarried(new ItemStack(item(ModuleType.SERVOS), 2));
            Outcome mounted = pressRefused(server, menu, bench.a, mount(PieceSlot.LEFT_LEG));
            helper.assertTrue(mounted == Outcome.FAILED, "mounting with the write refused gave " + mounted);
            assertFitted(helper, frame, fitted, "after the refused mount");
            assertCursor(helper, menu, ModuleType.SERVOS, 2, "after the refused mount");
            assertQuiet(helper, bench, bench.a, menu, reply(1, StationTexts.FAILED), List.of(),
                    "after the refused mount");
            bench.then(1, h -> {
                Outcome taken = pressRefused(server, menu, bench.a, take(ModuleType.NIGHT_VISION));
                h.assertTrue(taken == Outcome.FAILED, "taking off with the write refused gave " + taken);
                assertFitted(h, frame, fitted, "after the refused unmount");
                h.assertTrue(bench.a.getInventory().isEmpty() && itemsIn(h).isEmpty(),
                        "the refused unmount gave something");
                assertQuiet(h, bench, bench.a, menu, reply(2, StationTexts.FAILED), List.of(),
                        "after the refused unmount");
            });
            bench.last(2, h -> {
                giveMaterials(bench.a, 4, 4, 2, 4);
                Outcome built = pressRefused(server, menu, bench.a, build(ModuleType.SERVOS));
                h.assertTrue(built == Outcome.DONE, "building with the writes refused gave " + built);
                assertMaterials(h, bench.a, 0, 0, 0, 0, "after building with the writes refused");
                assertHas(h, bench.a, ModuleType.SERVOS, 1, "after building with the writes refused");
            });
        });
    }

    // I numeri dei pulsanti, dalla tabella di design moduli §7.2: scritti qui e non chiesti a StationAction, che e' fra
    // cio' che i test provano.

    private static int build(ModuleType type) {
        return 49 + type.ordinal();
    }

    /** Il pulsante che toglie quel modulo dal pezzo scelto. */
    private static int take(ModuleType type) {
        return 81 + type.ordinal();
    }

    private static int mount(PieceSlot slot) {
        return 103 + slot.ordinal();
    }

    private static ModuleItem item(ModuleType type) {
        return ModItems.module(type).orElseThrow();
    }

    /** Il pulsante premuto mentre il registro rifiuta ogni scrittura sui telai piazzati. */
    private static Outcome pressRefused(MinecraftServer server, StationMenu menu, ServerPlayer player, int button) {
        try (GameTests.Refusal refusal = Compat.gameTests().refusePlacedUpdates(server)) {
            return StationActions.press(menu, player, button);
        }
    }

    /** Da' al giocatore i materiali dei servomotori nei primi quattro posti della barra, al posto di cio' che c'era. */
    private static void giveMaterials(ServerPlayer player, int iron, int copper, int pistons, int dust) {
        Inventory inventory = player.getInventory();
        inventory.setItem(0, new ItemStack(Items.IRON_INGOT, iron));
        inventory.setItem(1, new ItemStack(Items.COPPER_INGOT, copper));
        inventory.setItem(2, new ItemStack(Items.PISTON, pistons));
        inventory.setItem(3, new ItemStack(Items.REDSTONE, dust));
    }

    /** Il giocatore ha quei materiali dei servomotori, dove si pagano ({@link GameTestKit#countPayable}). */
    private static void assertMaterials(GameTestHelper helper, ServerPlayer player, int iron, int copper, int pistons,
            int dust, String when) {
        List<Integer> left = List.of(countPayable(player, Items.IRON_INGOT), countPayable(player, Items.COPPER_INGOT),
                countPayable(player, Items.PISTON), countPayable(player, Items.REDSTONE));
        List<Integer> expected = List.of(iron, copper, pistons, dust);
        helper.assertTrue(left.equals(expected), when + " " + player.getGameProfile().getName() + " has " + left
                + " iron, copper, pistons and redstone, expected " + expected);
    }

    /** Il giocatore ha quel numero di moduli di quel tipo nell'inventario. */
    private static void assertHas(GameTestHelper helper, ServerPlayer player, ModuleType type, int count, String when) {
        helper.assertTrue(countInMainInventory(player, item(type)) == count, when + " "
                + player.getGameProfile().getName() + " has " + countInMainInventory(player, item(type)) + " " + type
                + ", expected " + count);
    }

    /** Sul cursore del menu c'e' una pila di quel modulo, con quel conto. */
    private static void assertCursor(GameTestHelper helper, StationMenu menu, ModuleType type, int count, String when) {
        ItemStack carried = menu.getCarried();
        helper.assertTrue(carried.is(item(type)) && carried.getCount() == count, when + " the cursor holds " + carried
                + ", expected " + count + " " + type);
    }

    /** I moduli montati sul telaio, nel registro: quelli dati, pezzo per pezzo e in ordine, e nessun altro. */
    private static void assertFitted(GameTestHelper helper, ExoframeEntity frame,
            Map<PieceSlot, List<ModuleType>> expected, String when) {
        Map<PieceSlot, List<ModuleType>> fitted = recordState(helper, frame).modules();
        helper.assertTrue(fitted.equals(expected), when + " the frame has the modules " + fitted + ", expected "
                + expected);
    }

    /** L'ultima vista mandata al client ha, per quel pezzo, quei posti e quei moduli. */
    private static void assertSeen(GameTestHelper helper, StationMenu menu, PieceSlot slot, int places,
            MountedModule... modules) {
        StationView.PieceInfo piece = menu.lastSentView().pieces().get(slot);
        helper.assertTrue(piece.places() == places && piece.modules().equals(List.of(modules)), "the view sent has "
                + piece.places() + " places and " + piece.modules() + " on " + slot + ", expected " + places + " and "
                + List.of(modules));
    }

    /**
     * La risposta del menu, i suoni del banco, e nessun messaggio della mod arrivato al giocatore: le risposte stanno
     * nel menu, mai sulla barra delle azioni.
     */
    private static void assertQuiet(GameTestHelper helper, Bench bench, ServerPlayer player, StationMenu menu,
            Optional<StationView.Reply> reply, List<Sound> sounds, String when) {
        helper.assertTrue(menu.reply().equals(reply), when + " the reply is " + menu.reply() + ", expected " + reply);
        bench.assertSounds(sounds, when);
        helper.assertTrue(modMessages(player) == 0, when + " the messages are "
                + Compat.gameTests().messagesTo(player));
    }
}
