package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.CompatItem;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.content.ModCreativeTabs;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.ModuleItem;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameEffects;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameInteractions;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.frame.SuitTick;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Test in gioco dei moduli. Gli oggetti (design moduli §6): quali ci sono, il clic su un telaio con uno in mano, e il
 * pezzo che elenca quelli che ha dentro. Il comando che li mette e li toglie (§16). I moduli sul telaio indossato
 * (§5.1-§5.4, §9): i servomotori, cioe' la velocita' vera del giocatore, quanto consumano fermi e in cammino e che cosa
 * succede se una gamba si rompe; e i moduli oltre i posti dopo un riavvio. I tempi dati a {@link SuitTick#tick} sono
 * {@code now(helper)} piu' k, sempre in avanti, e i numeri vengono dai valori predefiniti della config. Le regole
 * comuni e gli aiuti stanno in {@link GameTestKit}.
 */
public final class ModuleGameTests {
    private static final Vec3 FEET = new Vec3(2.5, 1.0, 2.5);

    /** Dove stanno due giocatori nella stessa struttura: il telaio di oggi e il pesante. */
    private static final Vec3 TODAY_FEET = new Vec3(1.5, 1.0, 1.5);
    private static final Vec3 HEAVY_FEET = new Vec3(1.5, 1.0, 5.5);

    /** Dove sta un telaio piazzato, e dove sta chi lo guarda: due blocchi e mezzo a sud, rivolto a nord. */
    private static final Vec3 PLACED_FEET = new Vec3(5.5, 1.0, 2.5);
    private static final Vec3 STAND = new Vec3(5.5, 1.0, 5.0);

    /** Il punto delle gambe del telaio piazzato che si clicca, relativo ai suoi piedi. */
    private static final Vec3 LEGS_POINT = new Vec3(0.0, 0.5, 0.0);

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public ModuleGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "moduleItemsExistForTheFirstThree", ModuleGameTests::moduleItemsExistForTheFirstThree);
        add(tests, "moduleInHandSaysWhereItGoes", ModuleGameTests::moduleInHandSaysWhereItGoes);
        add(tests, "pieceTooltipListsItsModules", ModuleGameTests::pieceTooltipListsItsModules);
        add(tests, "debugModuleAddsAndRemoves", ModuleGameTests::debugModuleAddsAndRemoves);
        add(tests, "servosRaiseTheSpeedAttribute", ModuleGameTests::servosRaiseTheSpeedAttribute);
        add(tests, "servosDrainOnlyInMotion", ModuleGameTests::servosDrainOnlyInMotion);
        add(tests, "restartKeepsModulesPastTheCapacity", ModuleGameTests::restartKeepsModulesPastTheCapacity);
        add(tests, "servosTurnOffWithABrokenLeg", ModuleGameTests::servosTurnOffWithABrokenLeg);
        return tests;
    }

    /**
     * I tre moduli che si costruiscono sono oggetti (design moduli §6), gli altri sette tipi no: id {@code module_} e
     * quello del tipo, pila da 16, nessun dato dentro. Il suggerimento ha due righe grigie, dove va e che cosa fa, e
     * quella del visore nomina il suo tasto. Nella scheda creativa, costruita come fa il gioco quando si apre
     * l'inventario, stanno subito dopo i pezzi. Su Forge 1.20.1 Architectury la riempie solo nel client, e nel server
     * dei test e' vuota: l'ordine, che viene dallo stesso codice, lo provano le altre tre varianti.
     */
    private static void moduleItemsExistForTheFirstThree(GameTestHelper helper) {
        Map<ModuleType, String> built = Map.of(ModuleType.SERVOS, "module_servos",
                ModuleType.NIGHT_VISION, "module_night_vision", ModuleType.HYDRAULIC_BLADE, "module_hydraulic_blade");
        for (ModuleType type : ModuleType.values()) {
            Optional<ModuleItem> item = ModItems.module(type);
            if (!built.containsKey(type)) {
                helper.assertTrue(item.isEmpty() && !BuiltInRegistries.ITEM.containsKey(Ids.of("module_" + type.id())),
                        type + " has an item: " + item);
                continue;
            }
            helper.assertTrue(item.isPresent(), type + " has no item");
            ItemStack stack = new ItemStack(item.get());
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item.get());
            helper.assertTrue(id.equals(Ids.of(built.get(type))) && item.get().type() == type
                    && stack.getMaxStackSize() == 16 && !Compat.itemData().hasData(stack), "the item of " + type
                    + " is " + id + " of " + item.get().type() + ", in stacks of " + stack.getMaxStackSize()
                    + ", with data " + Compat.itemData().hasData(stack));
        }
        String lines = "tooltip.redstone_exoframes.";
        assertTooltip(helper, moduleStack(ModuleType.SERVOS, 1), lines + "module_servos.where",
                lines + "module_servos.what");
        assertTooltip(helper, moduleStack(ModuleType.NIGHT_VISION, 1), lines + "module_night_vision.where",
                lines + "module_night_vision.what[key.redstone_exoframes.night_visor]");
        assertTooltip(helper, moduleStack(ModuleType.HYDRAULIC_BLADE, 1), lines + "module_hydraulic_blade.where",
                lines + "module_hydraulic_blade.what");

        ServerLevel level = helper.getLevel();
        CreativeModeTab tab = ModCreativeTabs.MAIN.get();
        tab.buildContents(new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false,
                level.registryAccess()));
        List<String> shown = tab.getDisplayItems().stream()
                .map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()).toList();
        List<String> expected = "forge".equals(Compat.platform().loaderName()) ? List.of()
                : List.of("exoframe", "heavy_exoframe", "scrap_helmet", "scrap_torso", "scrap_arm", "scrap_leg",
                        "module_servos", "module_night_vision", "module_hydraulic_blade", "redstone_cell", "charger",
                        "station", "repair_kit");
        helper.assertTrue(shown.equals(expected), "the creative tab shows " + shown + ", expected " + expected);
        helper.succeed();
    }

    /**
     * Un modulo non si monta a mano (design moduli §6): con uno in mano il clic su un telaio dice che si fa alla
     * stazione, e nulla cambia. A ha due servomotori nella mano principale e un kit nella seconda, davanti al suo
     * telaio con le due gambe a 90 su 180. Il clic si consuma, sui due lati, con un solo messaggio e nessun suono; la
     * seconda mano non agisce, perche' la principale ha gia' risposto. Le gambe restano a 90 e senza moduli, e ad A
     * restano i due moduli e il kit. B, che il telaio bloccato di A non lo puo' toccare, legge solo che e' bloccato.
     */
    private static void moduleInHandSaysWhereItGoes(GameTestHelper helper) {
        ServerPlayer a = Compat.gameTests().survivalPlayer(helper);
        ServerPlayer b = Compat.gameTests().survivalPlayer(helper);
        ExoframeEntity frame = placeFrame(helper, scrapAt(a, 90, PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG), PLACED_FEET,
                0f);
        try (FrameSounds.Recording sounds = FrameSounds.record(helper.getLevel(), structureBox(helper))) {
            for (ServerPlayer player : List.of(a, b)) {
                standFacingNorth(helper, player, STAND);
                player.setItemInHand(InteractionHand.MAIN_HAND, moduleStack(ModuleType.SERVOS, 2));
                player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.REPAIR_KIT.get()));
            }
            InteractionResult mainOnClient = FrameInteractions.clientResult(a, InteractionHand.MAIN_HAND);
            InteractionResult offOnClient = FrameInteractions.clientResult(a, InteractionHand.OFF_HAND);
            helper.assertTrue(mainOnClient == InteractionResult.SUCCESS && offOnClient == InteractionResult.PASS,
                    "on the client the main hand gives " + mainOnClient + " and the off hand " + offOnClient
                            + ", expected SUCCESS and PASS");

            InteractionResult main = frame.interactAt(a, LEGS_POINT, InteractionHand.MAIN_HAND);
            InteractionResult off = frame.interactAt(a, LEGS_POINT, InteractionHand.OFF_HAND);
            helper.assertTrue(main == InteractionResult.CONSUME && off == InteractionResult.PASS,
                    "the main hand gave " + main + " and the off hand " + off + ", expected CONSUME and PASS");
            helper.assertTrue(messages(a, "message.redstone_exoframes.module_at_station") == 1 && modMessages(a) == 1,
                    "the messages to A are " + Compat.gameTests().messagesTo(a));
            InteractionResult stranger = frame.interactAt(b, LEGS_POINT, InteractionHand.MAIN_HAND);
            helper.assertTrue(stranger == InteractionResult.CONSUME && messages(b, FrameInteractions.LOCKED) == 1
                    && modMessages(b) == 1, "the click of B gave " + stranger + " and the messages to B are "
                    + Compat.gameTests().messagesTo(b));

            assertDurabilities(helper, frame, Map.of(PieceSlot.LEFT_LEG, 90, PieceSlot.RIGHT_LEG, 90),
                    "after the clicks");
            assertMounted(helper, recordState(helper, frame), Map.of(), "after the clicks");
            helper.assertTrue(ItemStack.matches(a.getMainHandItem(), moduleStack(ModuleType.SERVOS, 2))
                    && a.getOffhandItem().getCount() == 1, "after the clicks A holds " + a.getMainHandItem() + " and "
                    + a.getOffhandItem());
            helper.assertTrue(sounds.sounds().isEmpty(), "the clicks sounded " + sounds.sounds());
        } finally {
            removeFrame(helper.getLevel().getServer(), frame);
            a.getInventory().clearContent();
            b.getInventory().clearContent();
        }
        helper.succeed();
    }

    /**
     * Il suggerimento di un pezzo elenca i moduli che ha dentro, una riga grigia per modulo, nell'ordine di montaggio
     * (design moduli §6): il nome dell'oggetto, o l'id di un tipo che non ne ha uno. Il pezzo e' un elmo smontato a
     * mano da un telaio, con uno scanner e poi un visore, uno oltre i posti e in un ordine che non e' quello di
     * {@link ModuleType}: se li porta dietro tutti e due, anche quello senza oggetto, e rimontando l'elmo tornano sul
     * telaio nello stesso ordine.
     */
    private static void pieceTooltipListsItsModules(GameTestHelper helper) {
        ServerPlayer a = Compat.gameTests().survivalPlayer(helper);
        List<ModuleType> fitted = List.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION);
        FrameState state = scrapAt(a, 90, PieceSlot.HELMET);
        state.restoreModules(PieceSlot.HELMET, fitted);
        ExoframeEntity frame = placeFrame(helper, state, PLACED_FEET, 0f);
        try {
            standFacingNorth(helper, a, STAND);
            a.setShiftKeyDown(true);
            InteractionResult unmounted = click(frame, a, 0.0, 2.5, 0.0);
            ItemStack helmet = findInMainInventory(a, ModItems.SCRAP_HELMET.get()).copy();
            helper.assertTrue(unmounted == InteractionResult.SUCCESS && !helmet.isEmpty(), "unmounting the helmet gave "
                    + unmounted + " and " + helmet);
            assertTooltip(helper, helmet, "tooltip.redstone_exoframes.piece.durability[90, 180]", "scanner",
                    "item.redstone_exoframes.module_night_vision");

            a.setShiftKeyDown(false);
            a.setItemInHand(InteractionHand.MAIN_HAND, helmet);
            InteractionResult mounted = click(frame, a, 0.0, 2.5, 0.0);
            helper.assertTrue(mounted == InteractionResult.SUCCESS, "mounting the helmet again gave " + mounted);
            assertMounted(helper, recordState(helper, frame), Map.of(PieceSlot.HELMET, fitted),
                    "with the helmet mounted again");
        } finally {
            removeFrame(helper.getLevel().getServer(), frame);
            a.getInventory().clearContent();
        }
        helper.succeed();
    }

    /**
     * {@code /exoframe debug module add|remove <type> [piece]} sul telaio indossato e su quello guardato (design moduli
     * §16). Senza il pezzo {@code add} prende il primo su cui quel modulo va e che non lo ha ancora, {@code remove} il
     * primo che lo ha. {@code add} vuole solo il pezzo, e che il modulo non ci sia gia': ne mette anche oltre i posti e
     * su un pezzo di un'altra famiglia, e non spegne quelli accesi. Ogni cambio sincronizza una volta chi indossa il
     * telaio, anche la prima gamba dei servomotori, che non accende nulla; un rifiuto non cambia nulla. Su un telaio
     * piazzato chi lo guarda vede subito il modulo: il riassunto della sua entita' lo porta (§15.3).
     */
    private static void debugModuleAddsAndRemoves(GameTestHelper helper) {
        ServerPlayer p = wearer(helper, FEET, FrameBuild.STANDARD, now(helper));
        ServerPlayer a = Compat.gameTests().survivalPlayer(helper);
        standFacingNorth(helper, a, STAND);
        ExoframeEntity frame = placeFrame(helper, withPieces(a, PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM), PLACED_FEET,
                0f);
        try {
            Compat.frameState().changeWorn(p, s -> s.unmount(PieceSlot.TORSO));
            int synced = Compat.gameTests().syncCount(p);
            assertCommand(helper, p, "add servos", 1, "debug.module.added[servos left_leg]");
            assertCommand(helper, p, "add servos", 1, "debug.module.added[servos right_leg]");
            assertCommand(helper, p, "add servos", 0, "debug.module.no_piece");
            assertCommand(helper, p, "add servos left_leg", 0, "debug.module.no_piece");
            assertCommand(helper, p, "add jetpack", 0, "debug.module.no_piece");
            assertCommand(helper, p, "add jetpack torso", 0, "debug.module.no_piece");
            assertCommand(helper, p, "add shockwave left_leg", 1, "debug.module.added[shockwave left_leg]");
            assertMounted(helper, wornFrame(p), Map.of(PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS,
                    ModuleType.SHOCKWAVE), PieceSlot.RIGHT_LEG, List.of(ModuleType.SERVOS)), "after the legs");
            List<MountedModule> leg = RedstoneExoframes.rules().modulesOn(wornFrame(p), PieceSlot.LEFT_LEG);
            helper.assertTrue(leg.equals(List.of(new MountedModule(ModuleType.SERVOS, true),
                    new MountedModule(ModuleType.SHOCKWAVE, false))), "the left leg has " + leg);
            int syncs = Compat.gameTests().syncCount(p) - synced;
            helper.assertTrue(syncs == 3, syncs + " syncs for three modules added and four refusals, expected 3");

            assertCommand(helper, p, "add night_vision", 1, "debug.module.added[night_vision helmet]");
            Compat.frameState().changeWorn(p, s -> s.activeToggles().add(ModuleType.NIGHT_VISION));
            assertCommand(helper, p, "add scanner", 1, "debug.module.added[scanner helmet]");
            assertCommand(helper, p, "add night_vision left_arm", 1, "debug.module.added[night_vision left_arm]");
            helper.assertTrue(wornFrame(p).activeToggles().equals(Set.of(ModuleType.NIGHT_VISION)),
                    "with a scanner next to the visor the modules switched on are " + wornFrame(p).activeToggles());

            assertCommand(helper, p, "remove servos right_leg", 1, "debug.module.removed[servos right_leg]");
            assertCommand(helper, p, "remove servos right_leg", 0, "debug.module.not_fitted");
            assertCommand(helper, p, "remove servos", 1, "debug.module.removed[servos left_leg]");
            assertCommand(helper, p, "remove servos", 0, "debug.module.not_fitted");
            assertCommand(helper, p, "remove night_vision", 1, "debug.module.removed[night_vision helmet]");
            assertCommand(helper, p, "remove night_vision", 1, "debug.module.removed[night_vision left_arm]");
            assertMounted(helper, wornFrame(p), Map.of(PieceSlot.HELMET, List.of(ModuleType.SCANNER),
                    PieceSlot.LEFT_LEG, List.of(ModuleType.SHOCKWAVE)), "after taking modules off");

            assertCommand(helper, a, "add hydraulic_blade right_arm", 1,
                    "debug.module.added[hydraulic_blade right_arm]");
            List<MountedModule> blade = List.of(new MountedModule(ModuleType.HYDRAULIC_BLADE, false));
            helper.assertTrue(frame.summary().pieces().get(PieceSlot.RIGHT_ARM).modules().equals(blade),
                    "the summary of the frame in sight does not show the blade: " + frame.summary());
            assertCommand(helper, a, "add hydraulic_blade", 1, "debug.module.added[hydraulic_blade left_arm]");
            assertCommand(helper, a, "remove hydraulic_blade right_arm", 1,
                    "debug.module.removed[hydraulic_blade right_arm]");
            assertMounted(helper, recordState(helper, frame), Map.of(PieceSlot.LEFT_ARM,
                    List.of(ModuleType.HYDRAULIC_BLADE)), "on the frame in sight");
            helper.assertTrue(frame.summary().pieces().get(PieceSlot.RIGHT_ARM).modules().isEmpty(),
                    "the summary of the frame in sight still shows the blade taken off: " + frame.summary());

            // acceso da chi lo indossava, su un telaio piazzato il visore si disegna a riposo (§15.4)
            Compat.frameState().updatePlaced(helper.getLevel().getServer(), frame.frameId(), s -> {
                s.mount(scrapPiece(PieceSlot.HELMET));
                s.installModule(PieceSlot.HELMET, ModuleType.NIGHT_VISION);
                s.activeToggles().add(ModuleType.NIGHT_VISION);
                s.insertCell(EnergyCell.full(10_000));
            });
            FramePlacement.refreshView(helper.getLevel(), frame.frameId());
            SuitSummary recorded = SuitSummary.of(recordState(helper, frame), RedstoneExoframes.rules());
            helper.assertTrue(recorded.visorOn() && !frame.summary().visorOn()
                    && frame.summary().pieces().equals(recorded.pieces()), "the record gives " + recorded
                    + ", the frame shows " + frame.summary() + ", expected the same with the visor off");
            removeFrame(helper.getLevel().getServer(), frame);
            assertCommand(helper, a, "add hydraulic_blade", 0, "no_frame");
        } finally {
            removeFrame(helper.getLevel().getServer(), frame);
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * I servomotori cambiano la velocita' vera del giocatore (design moduli §9): il modificatore {@code frame_speed}
     * passa da -0,15 a +0,02 nel telaio di oggi e da -0,45 a -0,34 nel pesante, al tick dopo che sono montati su tutte
     * e due le gambe. Su una gamba sola non cambiano nulla (§5.3).
     */
    private static void servosRaiseTheSpeedAttribute(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer today = wearer(helper, TODAY_FEET, FrameBuild.STANDARD, t0);
        ServerPlayer heavy = wearer(helper, HEAVY_FEET, FrameBuild.HEAVY, t0);
        try {
            assertSpeed(helper, today, -0.15, "in today's frame without servos");
            assertSpeed(helper, heavy, -0.45, "in the heavy without servos");
            installServos(helper, today, PieceSlot.LEFT_LEG);
            installServos(helper, heavy, PieceSlot.LEFT_LEG);
            SuitTick.tick(today, t0 + 1);
            SuitTick.tick(heavy, t0 + 1);
            assertSpeed(helper, today, -0.15, "in today's frame with servos on one leg");
            assertSpeed(helper, heavy, -0.45, "in the heavy with servos on one leg");
            installServos(helper, today, PieceSlot.RIGHT_LEG);
            installServos(helper, heavy, PieceSlot.RIGHT_LEG);
            SuitTick.tick(today, t0 + 2);
            SuitTick.tick(heavy, t0 + 2);
            assertSpeed(helper, today, 0.02, "in today's frame with servos on both legs");
            assertSpeed(helper, heavy, -0.34, "in the heavy with servos on both legs");
        } finally {
            leaveTestFrame(today);
            leaveTestFrame(heavy);
        }
        helper.succeed();
    }

    /**
     * I servomotori consumano solo quando ci si muove (design moduli §9): un secondo fermi toglie 2 RE, come senza, e
     * uno di cammino 13 invece di 8. Nel pesante tre volte tanto, 6 e 39.
     */
    private static void servosDrainOnlyInMotion(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer today = wearer(helper, TODAY_FEET, FrameBuild.STANDARD, t0, ModuleType.SERVOS);
        ServerPlayer heavy = wearer(helper, HEAVY_FEET, FrameBuild.HEAVY, t0, ModuleType.SERVOS);
        try {
            for (int i = 1; i <= 20; i++) {
                SuitTick.tick(today, t0 + i);
                SuitTick.tick(heavy, t0 + i);
            }
            helper.assertTrue(stored(today) == 4_998 && stored(heavy) == 4_994, stored(today) + " RE and "
                    + stored(heavy) + " RE in the heavy after standing still, expected 4 998 and 4 994");
            walk(today, t0, 21, 40);
            walk(heavy, t0, 21, 40);
            helper.assertTrue(stored(today) == 4_985 && stored(heavy) == 4_955, stored(today) + " RE and "
                    + stored(heavy) + " RE in the heavy after walking, expected 4 985 and 4 955");
        } finally {
            leaveTestFrame(today);
            leaveTestFrame(heavy);
        }
        helper.succeed();
    }

    /**
     * Un riavvio con meno posti nella config non butta i moduli (design moduli §5.1, §5.2). Il registro si salva con un
     * telaio indossato che ha il visore acceso nell'elmo e i servomotori nelle gambe, e si rilegge come fa il server
     * all'avvio ({@code GameTests.readRegistry}) con {@code pieces.baseModuleSlots} a 0 per ogni pezzo: la voce riletta
     * ha i moduli al loro posto e il visore acceso, ed e' quella salvata. Spenti li tengono le regole, con la stessa
     * config: nessuno e' in ordine, e al tick dopo la velocita' e' quella senza servomotori. Ridati i posti tornano da
     * soli. La config e' di tutto il server: si cambia e si rimette in questo stesso corpo, anche se il test fallisce.
     */
    private static void restartKeepsModulesPastTheCapacity(GameTestHelper helper) {
        long t0 = now(helper);
        MinecraftServer server = helper.getLevel().getServer();
        GameTests tests = Compat.gameTests();
        ServerPlayer p = wearer(helper, FEET, FrameBuild.STANDARD, t0, ModuleType.SERVOS, ModuleType.NIGHT_VISION);
        Map<PieceSlot, Integer> places = RedstoneExoframes.config().pieces.baseModuleSlots;
        Map<PieceSlot, Integer> before = new EnumMap<>(places);
        try {
            Compat.frameState().changeWorn(p, s -> s.activeToggles().add(ModuleType.NIGHT_VISION));
            Set<ModuleType> fitted = Set.of(ModuleType.NIGHT_VISION, ModuleType.SERVOS);
            assertModules(helper, p, fitted, fitted, "with the default places");
            SuitTick.tick(p, t0 + 1);
            assertSpeed(helper, p, 0.02, "with the default places");

            Path file = tests.saveRegistry(server);
            CompoundTag saved = wornState(tests.registryContents(server), p);
            places.replaceAll((slot, base) -> 0);
            Optional<CompoundTag> read = tests.readRegistry(server, file.getParent());
            helper.assertTrue(read.isPresent(), "registry file not read back: " + file);
            CompoundTag reread = wornState(read.get(), p);
            CompoundTag pieces = reread.getCompound(NbtKeys.PIECES);
            helper.assertTrue(ids(pieces.getCompound("helmet"), NbtKeys.MODULES).equals(List.of("night_vision"))
                    && ids(pieces.getCompound("left_leg"), NbtKeys.MODULES).equals(List.of("servos"))
                    && ids(pieces.getCompound("right_leg"), NbtKeys.MODULES).equals(List.of("servos"))
                    && ids(reread, NbtKeys.ACTIVE).equals(List.of("night_vision")),
                    "modules or toggle lost in the restart: " + reread);
            helper.assertTrue(reread.equals(saved), "the frame read back is " + reread + ", saved as " + saved);

            assertModules(helper, p, Set.of(), Set.of(), "without places");
            SuitTick.tick(p, t0 + 2);
            assertSpeed(helper, p, -0.15, "without places");

            places.putAll(before);
            assertModules(helper, p, fitted, fitted, "with the places back");
            SuitTick.tick(p, t0 + 3);
            assertSpeed(helper, p, 0.02, "with the places back");
        } finally {
            places.putAll(before);
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Una gamba che si rompe spegne i servomotori di tutte e due (design moduli §5.3, §5.7): al tick dopo la velocita'
     * e' quella di chi non li ha, con la penalita' della gamba rotta (0,85 x 0,85), e riparata la gamba tornano da
     * soli. Il proprietario lo sa nello stesso tick (§5.5), e lo sa anche quando cambia solo l'insieme dei moduli in
     * ordine: a energia bassa i servomotori sono gia' spenti, e toglierne uno non cambia ne' la velocita' ne' i moduli
     * accesi.
     */
    private static void servosTurnOffWithABrokenLeg(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer p = wearer(helper, FEET, FrameBuild.STANDARD, t0, ModuleType.SERVOS);
        try {
            assertSpeed(helper, p, 0.02, "with both legs");
            changeThenTick(helper, p, t0 + 1, "a leg broke", s -> {
                Piece leg = s.pieces().get(PieceSlot.LEFT_LEG);
                leg.damage(leg.durability());
            });
            assertModules(helper, p, Set.of(), Set.of(), "with a broken leg");
            assertSpeed(helper, p, -0.2775, "with a broken leg");
            changeThenTick(helper, p, t0 + 2, "the leg was repaired",
                    s -> s.pieces().get(PieceSlot.LEFT_LEG).repair(1));
            assertSpeed(helper, p, 0.02, "with the leg repaired");

            setStored(p, 500);
            SuitTick.tick(p, t0 + 3);
            assertModules(helper, p, Set.of(), Set.of(ModuleType.SERVOS), "at low energy");
            assertSpeed(helper, p, -0.15, "at low energy");
            changeThenTick(helper, p, t0 + 4, "a module was taken off at low energy",
                    s -> s.uninstallModule(PieceSlot.RIGHT_LEG, ModuleType.SERVOS));
            assertModules(helper, p, Set.of(), Set.of(), "at low energy with servos on one leg");
            assertSpeed(helper, p, -0.15, "at low energy with servos on one leg");
        } finally {
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Giocatore in sopravvivenza dentro un telaio della corporatura data, con sei pezzi Rottame, 5 000 RE e i moduli
     * dati, ciascuno sui pezzi a cui va (uno per gamba, se vuole la coppia), e il tick di preparazione a t0: record
     * creato, 100 millesimi di riporto (300 nel pesante), perche' quel tick e' fermo.
     */
    private static ServerPlayer wearer(GameTestHelper helper, Vec3 feet, FrameBuild build, long t0,
            ModuleType... modules) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        FrameState state = scrapState(player, 5_000, build);
        for (ModuleType module : modules) {
            for (PieceSlot slot : PieceSlot.values()) {
                if (module.family().accepts(slot)) {
                    ModuleInstaller.Reason reason = state.installModule(slot, module);
                    helper.assertTrue(reason == ModuleInstaller.Reason.OK, module + " in " + slot + ": " + reason);
                }
            }
        }
        wearFrameAt(helper, player, state, feet);
        SuitTick.tick(player, t0);
        helper.assertTrue(SuitTick.hasRecord(player), "preparation tick failed");
        return player;
    }

    /** Una pila di moduli del tipo dato, che deve avere un oggetto. */
    private static ItemStack moduleStack(ModuleType type, int count) {
        return new ItemStack(ModItems.module(type).orElseThrow(), count);
    }

    /** Il suggerimento dell'oggetto ha quelle righe, come le scrive {@link #written}, tutte grigie. */
    private static void assertTooltip(GameTestHelper helper, ItemStack stack, String... expected) {
        List<Component> lines = new ArrayList<>();
        ((CompatItem) stack.getItem()).tooltip(stack, lines, false);
        List<String> actual = lines.stream().map(ModuleGameTests::written).toList();
        helper.assertTrue(actual.equals(List.of(expected)), "the tooltip of " + stack + " is " + actual + ", expected "
                + List.of(expected));
        TextColor gray = TextColor.fromLegacyFormat(ChatFormatting.GRAY);
        helper.assertTrue(lines.stream().allMatch(line -> gray.equals(line.getStyle().getColor())),
                "the tooltip of " + stack + " is not all gray: " + lines);
    }

    /**
     * Un testo della mod come sta nel codice, senza file di lingua: la chiave, con gli argomenti fra parentesi quadre
     * se ne ha; di un tasto il nome; di un testo semplice, o di un numero, com'e'.
     */
    private static String written(Object text) {
        if (!(text instanceof Component component)) {
            return String.valueOf(text);
        }
        if (component.getContents() instanceof TranslatableContents translatable) {
            List<String> args = Arrays.stream(translatable.getArgs()).map(ModuleGameTests::written).toList();
            return translatable.getKey() + (args.isEmpty() ? "" : args);
        }
        return component.getContents() instanceof KeybindContents key ? key.getName() : component.getString();
    }

    /**
     * {@code /exoframe debug module <sub>} dato dal giocatore con il livello di permesso 2: il risultato del comando, e
     * la sola risposta che arriva, {@code commands.redstone_exoframes.<reply>} come la scrive {@link #written}.
     */
    private static void assertCommand(GameTestHelper helper, ServerPlayer player, String sub, int expected,
            String reply) {
        int before = Compat.gameTests().messagesTo(player).size();
        int result;
        try {
            result = helper.getLevel().getServer().getCommands().getDispatcher().execute("exoframe debug module " + sub,
                    player.createCommandSourceStack().withPermission(2));
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException("command failed: debug module " + sub + ": " + e.getMessage(), e);
        }
        List<Component> messages = Compat.gameTests().messagesTo(player);
        // il gioco avvolge un errore in un componente vuoto, rosso
        List<String> replies = messages.subList(before, messages.size()).stream()
                .map(message -> written(message.getSiblings().isEmpty() ? message : message.getSiblings().get(0)))
                .toList();
        helper.assertTrue(result == expected && replies.equals(List.of("commands.redstone_exoframes." + reply)),
                "debug module " + sub + " gave " + result + " and said " + replies + ", expected " + expected + " and "
                        + reply);
    }

    /** I moduli montati sul telaio, slot per slot e nell'ordine di montaggio, sono quelli dati. */
    private static void assertMounted(GameTestHelper helper, FrameState state,
            Map<PieceSlot, List<ModuleType>> expected, String when) {
        helper.assertTrue(state.modules().equals(expected), when + " the frame has the modules " + state.modules()
                + ", expected " + expected);
    }

    /** Lo stato vivo del telaio indossato dal giocatore. */
    private static FrameState wornFrame(ServerPlayer player) {
        return Compat.frameState().get(player).orElseThrow();
    }

    /** Monta i servomotori su una gamba del telaio indossato, che deve accettarli. */
    private static void installServos(GameTestHelper helper, ServerPlayer player, PieceSlot leg) {
        ModuleInstaller.Reason[] reason = new ModuleInstaller.Reason[1];
        boolean changed = Compat.frameState().changeWorn(player,
                s -> reason[0] = s.installModule(leg, ModuleType.SERVOS));
        helper.assertTrue(changed && reason[0] == ModuleInstaller.Reason.OK, "servos in " + leg + ": " + reason[0]);
    }

    /** Cammina lungo x di 0,2 blocchi a tick, da t0 + from a t0 + to compresi. */
    private static void walk(ServerPlayer player, long t0, int from, int to) {
        Vec3 start = player.position();
        for (int i = from; i <= to; i++) {
            player.setPos(start.x + 0.2 * (i - from + 1), start.y, start.z);
            SuitTick.tick(player, t0 + i);
        }
    }

    /**
     * Cambia lo stato indossato con {@code mutate}, che come per l'usura non sincronizza, e fa il tick a {@code now}:
     * la sincronizzazione parte in quel tick, una sola.
     */
    private static void changeThenTick(GameTestHelper helper, ServerPlayer player, long now, String what,
            Consumer<FrameState> change) {
        int before = Compat.gameTests().syncCount(player);
        helper.assertTrue(Compat.frameState().mutate(player, change), "refused: " + what);
        int byTheChange = Compat.gameTests().syncCount(player) - before;
        SuitTick.tick(player, now);
        int byTheTick = Compat.gameTests().syncCount(player) - before - byTheChange;
        helper.assertTrue(byTheChange == 0 && byTheTick == 1, byTheChange + " syncs when " + what + " and " + byTheTick
                + " in the tick after, expected 0 and 1");
    }

    /** Il modificatore {@code frame_speed} del giocatore e' quello dato. */
    private static void assertSpeed(GameTestHelper helper, ServerPlayer player, double expected, String when) {
        OptionalDouble speed = Compat.gameTests().frameModifier(player, "frame_speed");
        helper.assertTrue(speed.isPresent() && Math.abs(speed.getAsDouble() - expected) < 1e-9,
                "frame_speed " + speed + " " + when + ", expected " + expected);
    }

    /** I moduli accesi e quelli in ordine del telaio indossato, secondo le regole del server, sono quelli dati. */
    private static void assertModules(GameTestHelper helper, ServerPlayer player, Set<ModuleType> enabled,
            Set<ModuleType> operational, String when) {
        FrameEffects fx = RedstoneExoframes.rules().evaluate(Compat.frameState().get(player).orElseThrow());
        helper.assertTrue(fx.enabledModules().equals(enabled) && fx.operationalModules().equals(operational),
                "modules on " + fx.enabledModules() + " and in order " + fx.operationalModules() + " " + when
                        + ", expected " + enabled + " and " + operational);
    }

    /** Lo stato del telaio indossato dal giocatore nel contenuto del registro. */
    private static CompoundTag wornState(CompoundTag registry, ServerPlayer player) {
        return registry.getCompound(NbtKeys.WORN).getCompound(player.getStringUUID()).getCompound(NbtKeys.STATE);
    }

    /** La lista di id sotto la chiave data. */
    private static List<String> ids(CompoundTag tag, String key) {
        return tag.getList(key, Tag.TAG_STRING).stream().map(Tag::getAsString).toList();
    }
}
