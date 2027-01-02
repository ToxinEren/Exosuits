package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameAttributes;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.ItemDataAccess.FrameItemData;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.compat.StowedStack;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.content.ExoframeItem;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.energy.ActivityRule;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.DebugWear;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.FrameInteractions;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameRealign;
import com.toxineren.exoframes.frame.SlotGuard;
import com.toxineren.exoframes.frame.SuitSize;
import com.toxineren.exoframes.frame.SuitTick;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.SharedConstants;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Test in gioco del pesante dentro e fuori (design exoframe pesante §6.1): la grandezza di chi lo indossa, la guardia
 * degli slot con i due torsi, il cambio di corporatura con il comando di debug, il tipo dell'entita' piazzata
 * all'uscita, il registro salvato e riletto, il tipo dell'entita' confrontato con il record al primo tick, il riquadro
 * e il culling del pesante piazzato e il suo piazzamento con il comando di debug; la morte, l'ingresso e l'uscita con
 * il riquadro del pesante, lo smontaggio a mano da terra, elmo compreso (§12.6), la raccolta che da' l'oggetto del
 * pesante e l'oggetto che piazza un pesante, con cinque blocchi liberi, anche sulla stazione, e con il proprietario e
 * le bandierine che porta (design exoframe pesante §3.3, §6); la posa, l'uscita e il passo fuori che vedono la testa di
 * un pesante anche quando i suoi piedi stanno nella sezione di entita' di sotto ({@link HeavyUnderABorder}, §12.12);
 * l'arrivo da un'altra dimensione con i piedi dentro il pavimento o a ridosso di un ostacolo, e lo smontaggio di un
 * telaio da dentro il suo riquadro, che lascia la mano vuota (§12.14). Le prove dei segnaposto nominano gli id dei due
 * torsi ({@code exoframe_torso} ed {@code exoframe_heavy_torso}), non solo {@code Placeholders.isPlaceholder}: un
 * predicato che dimenticasse il torso del pesante le farebbe passare a vuoto. Infine la portata, che segue la
 * corporatura con i modificatori degli attributi (design exoframe pesante §3.4), e gli oggetti che rifanno un raggio
 * loro dagli occhi, che arrivano lontano come la mira (§14.15). Ogni test mette i suoi giocatori in sopravvivenza e
 * toglie cio' che ha messo anche se fallisce. I tick della mod ({@link SlotGuard#tick}, {@link SuitSize#tick},
 * {@link SuitTick#tick}) si chiamano a mano, come dice {@link GameTestKit}, dove stanno anche gli aiuti comuni.
 */
public final class HeavyFrameGameTests {
    /** Dove stanno i piedi di un giocatore, relativo alla struttura. */
    private static final Vec3 STAND = new Vec3(2.5, 1.0, 2.5);

    /** Dove stanno i piedi di un secondo giocatore, relativo alla struttura. */
    private static final Vec3 OTHER_STAND = new Vec3(5.5, 1.0, 2.5);

    /** Dove sta il pesante indossato e poi lasciato, relativo alla struttura ({@code wearFrameAt} posa la pietra). */
    private static final Vec3 FRAME_FEET = new Vec3(4.5, 1.0, 5.5);

    /** Dove sta un pesante piazzato senza il comando, relativo alla struttura. */
    private static final Vec3 PLACED_HEAVY_FEET = new Vec3(1.5, 1.0, 6.5);

    /** Dove sta un telaio di oggi piazzato senza il comando, relativo alla struttura. */
    private static final Vec3 PLACED_TODAY_FEET = new Vec3(6.5, 1.0, 1.5);

    /** Il segnaposto del torso del telaio di oggi. */
    private static final ResourceLocation TORSO = Ids.of("exoframe_torso");

    /** Il segnaposto del torso del pesante. */
    private static final ResourceLocation HEAVY_TORSO = Ids.of("exoframe_heavy_torso");

    /** Il tipo di entita' del telaio di oggi piazzato. */
    private static final ResourceLocation EXOFRAME_TYPE = Ids.of("exoframe");

    /** Il tipo di entita' del pesante piazzato. */
    private static final ResourceLocation HEAVY_EXOFRAME_TYPE = Ids.of("heavy_exoframe");

    /** L'oggetto che piazza il telaio di oggi. */
    private static final ResourceLocation EXOFRAME_ITEM = Ids.of("exoframe");

    /** L'oggetto che piazza il pesante. */
    private static final ResourceLocation HEAVY_EXOFRAME_ITEM = Ids.of("heavy_exoframe");

    /**
     * Dove il pesante si indossa con il clic, e dove si lascia morendo o uscendo, relativo alla struttura
     * ({@code wearFrameAt} posa la pietra sotto).
     */
    private static final Vec3 WORN_FEET = new Vec3(3.5, 2.0, 3.5);

    /**
     * Dove muore il giocatore a carponi nella galleria alta 3, relativo alla struttura: la galleria copre i blocchi da
     * x 4 a 6 e da z 0 a 2, con il pavimento di pietra in y 1 e il soffitto di pietra in y 5.
     */
    private static final Vec3 GALLERY_FEET = new Vec3(5.5, 2.0, 1.5);

    /**
     * Il blocco su cui si usa l'oggetto del pesante, relativo alla struttura (una pietra, o la meta' principale della
     * stazione): sopra ha cinque blocchi liberi, salvo quelli che mette il test.
     */
    private static final BlockPos ITEM_STONE = new BlockPos(3, 1, 3);

    /** Dentro la portata del pesante, 5,75, e oltre i 5,0 del raggio che certi oggetti hanno nel gioco di 1.20.1. */
    private static final FloorTarget HEAVY_WITHIN = new FloorTarget(new Vec3(4.8, 1.0, 4.9), 5.56, true);

    /** Oltre la portata del pesante, e oltre i 6,25 del raggio degli oggetti su Forge 1.20.1, mezzo blocco in piu'. */
    private static final FloorTarget HEAVY_BEYOND = new FloorTarget(new Vec3(5.9, 1.0, 5.8), 6.50, false);

    /** A una distanza che il pesante coprirebbe, ma guardata dal telaio di oggi, che ha la portata del gioco. */
    private static final FloorTarget TODAY_BEYOND = new FloorTarget(new Vec3(5.9, 1.0, 5.9), 5.50, false);

    /** I tick fra due clic di chi tiene premuto il tasto destro: ogni tanti il gioco ripete il clic. */
    private static final int HELD_BUTTON = 4;

    /** I tick fra due clic di chi fa clic brevi, due al secondo. */
    private static final int SHORT_CLICKS = 10;

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public HeavyFrameGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "heavyWearerHasTheHeavyBoxAndEyes", HeavyFrameGameTests::heavyWearerHasTheHeavyBoxAndEyes);
        add(tests, "slotGuardKeepsTheTorsoOfTheRecordsBuild",
                HeavyFrameGameTests::slotGuardKeepsTheTorsoOfTheRecordsBuild);
        add(tests, "strayHeavyTorsoIsRemovedWithoutAFrame", HeavyFrameGameTests::strayHeavyTorsoIsRemovedWithoutAFrame);
        add(tests, "debugWearSwitchesBuildsBothWays", HeavyFrameGameTests::debugWearSwitchesBuildsBothWays);
        add(tests, "heavyExitPlacesTheHeavyType", HeavyFrameGameTests::heavyExitPlacesTheHeavyType);
        add(tests, "heavyRecordIsSavedAndReadBack", HeavyFrameGameTests::heavyRecordIsSavedAndReadBack);
        add(tests, "wrongTypeEntityIsReplacedByTheRecordsType",
                HeavyFrameGameTests::wrongTypeEntityIsReplacedByTheRecordsType);
        add(tests, "placedHeavyHasItsBoxAndCulling", HeavyFrameGameTests::placedHeavyHasItsBoxAndCulling);
        add(tests, "debugPlaceHeavyBareAndScrap", HeavyFrameGameTests::debugPlaceHeavyBareAndScrap);
        add(tests, "heavyDeathLeavesAHeavy", HeavyFrameGameTests::heavyDeathLeavesAHeavy);
        add(tests, "heavyEntryNeedsFiveFreeBlocks", HeavyFrameGameTests::heavyEntryNeedsFiveFreeBlocks);
        add(tests, "heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame",
                HeavyFrameGameTests::heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame);
        add(tests, "heavyClickBandsReachTheHelmet", HeavyFrameGameTests::heavyClickBandsReachTheHelmet);
        add(tests, "heavyPickUpGivesAHeavyItem", HeavyFrameGameTests::heavyPickUpGivesAHeavyItem);
        add(tests, "heavyItemPlacesAHeavyFrame", HeavyFrameGameTests::heavyItemPlacesAHeavyFrame);
        add(tests, "heavyItemNeedsFiveFreeBlocks", HeavyFrameGameTests::heavyItemNeedsFiveFreeBlocks);
        add(tests, "heavyItemGoesOnTheStationCrouched", HeavyFrameGameTests::heavyItemGoesOnTheStationCrouched);
        add(tests, "heavyPlacedAgainKeepsOwnerAndFlags", HeavyFrameGameTests::heavyPlacedAgainKeepsOwnerAndFlags);
        add(tests, "placingSeesAHeavyAcrossASection", HeavyFrameGameTests::placingSeesAHeavyAcrossASection);
        add(tests, "leavingSeesAHeavyAcrossASection", HeavyFrameGameTests::leavingSeesAHeavyAcrossASection);
        add(tests, "steppingOutSeesAHeavyAcrossASection", HeavyFrameGameTests::steppingOutSeesAHeavyAcrossASection);
        add(tests, "steppingOutOfAHeavyInTheAirUsesItsBox",
                HeavyFrameGameTests::steppingOutOfAHeavyInTheAirUsesItsBox);
        add(tests, "arrivalInsideTheFloorIsLiftedOntoIt", HeavyFrameGameTests::arrivalInsideTheFloorIsLiftedOntoIt);
        add(tests, "arrivalBesideAColumnStaysOnTheFloor", HeavyFrameGameTests::arrivalBesideAColumnStaysOnTheFloor);
        add(tests, "arrivalAgainstTheWallOfALowRoomStaysInside",
                HeavyFrameGameTests::arrivalAgainstTheWallOfALowRoomStaysInside);
        add(tests, "unmountFromInsideSparesTheHand", HeavyFrameGameTests::unmountFromInsideSparesTheHand);
        add(tests, "unmountFromInsideFillsTheOtherSlotsFirst",
                HeavyFrameGameTests::unmountFromInsideFillsTheOtherSlotsFirst);
        add(tests, "outsideAndStationStillUseTheHand", HeavyFrameGameTests::outsideAndStationStillUseTheHand);
        add(tests, "reachModifiersFollowTheBuild", HeavyFrameGameTests::reachModifiersFollowTheBuild);
        add(tests, "itemsWithTheirOwnRayReachAsFarAsTheAim",
                HeavyFrameGameTests::itemsWithTheirOwnRayReachAsFarAsTheAim);
        add(tests, "brushReachesAsFarAsTheAim", HeavyFrameGameTests::brushReachesAsFarAsTheAim);
        return tests;
    }

    /**
     * Chi indossa il pesante ha sul server l'ingombro e gli occhi del pesante (design exoframe pesante §2.5, §3.3):
     * 0,8 x 4,95 con gli occhi a 4,455 (3,4925 accovacciato), 0,8 x 1,65 a carponi con gli occhi a 1,10, il riquadro di
     * culling allargato in orizzontale di 0,8 per lato, alla stessa altezza, e nel petto il torso del pesante. Poi lo
     * scambio dei torsi (§2.4): con il torso di oggi messo a mano nello slot del petto il tick della grandezza segue il
     * segnaposto anche se una tuta c'era gia' (0,8 x 2,97: e' il confronto della corporatura vista, l'unico ricalcolo
     * che ha un client); la guardia degli slot rimette il torso del pesante e con il tick della grandezza torna quella
     * del pesante. Tolto il telaio, la grandezza del gioco.
     */
    private static void heavyWearerHasTheHeavyBoxAndEyes(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        try {
            DebugWear.wear(player, FrameBuild.HEAVY, SuitSummary.BARE);
            assertSize(helper, player, "wearing the heavy", 0.8f, 4.95f, 4.455f, 3.4925f);
            assertPoseSize(helper, player, Pose.SWIMMING, 0.8f, 1.65f, 1.10f);
            AABB box = player.getBoundingBox();
            helper.assertTrue(near(SuitSize.cullingBox(player, box), box.inflate(1.6, 0, 1.6)),
                    "heavy culling box not widened by 1.6 on the sides: " + SuitSize.cullingBox(player, box) + ", box "
                            + box);
            assertPlaceholdersWorn(helper, player, FrameBuild.HEAVY);
            helper.assertTrue(SuitSize.build(player).equals(Optional.of(FrameBuild.HEAVY)),
                    "build read from the chest slot: " + SuitSize.build(player));

            SuitSize.tick(player); // il tick della grandezza ha visto il pesante
            player.getInventory().armor.set(EquipmentSlot.CHEST.getIndex(),
                    placeholderFor(FrameBuild.STANDARD, EquipmentSlot.CHEST));
            SuitSize.tick(player);
            assertSize(helper, player, "today's torso in the chest slot, after a tick of the size", 0.8f, 2.97f,
                    2.673f, 2.0955f);

            SlotGuard.tick(player);
            SuitSize.tick(player);
            assertChest(helper, player, HEAVY_TORSO, "after the slot guard");
            assertSize(helper, player, "after the slot guard and a tick of the size", 0.8f, 4.95f, 4.455f, 3.4925f);

            DebugWear.remove(player);
            assertSize(helper, player, "after remove", 0.6f, 1.8f, 1.62f, 1.27f);
        } finally {
            cleanUp(player);
        }
        helper.succeed();
    }

    /**
     * Il segnaposto del torso dell'altra corporatura nello slot del petto (da {@code /give}, senza riassunto) mentre si
     * indossa un telaio: un tick della guardia rimette quello della corporatura del record, con il riassunto del
     * record, e nessun torso finisce nell'inventario; dopo il tick della grandezza la corporatura letta dal petto e la
     * grandezza sono quelle del record. Con il pesante, il torso di oggi nel petto; con il telaio di oggi, quello del
     * pesante.
     */
    private static void slotGuardKeepsTheTorsoOfTheRecordsBuild(GameTestHelper helper) {
        ServerPlayer heavy = player(helper, STAND);
        ServerPlayer standard = player(helper, OTHER_STAND);
        SuitSummary helmet = new SuitSummary(Map.of(PieceSlot.HELMET,
                new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, Appearance.DEFAULT)));
        try {
            DebugWear.wear(heavy, FrameBuild.HEAVY, helmet);
            SuitSize.tick(heavy);
            heavy.getInventory().armor.set(EquipmentSlot.CHEST.getIndex(),
                    placeholderFor(FrameBuild.STANDARD, EquipmentSlot.CHEST));
            SlotGuard.tick(heavy);
            SuitSize.tick(heavy);
            assertGuarded(helper, heavy, FrameBuild.HEAVY, HEAVY_TORSO, TORSO);
            assertSize(helper, heavy, "heavy, after the guard", 0.8f, 4.95f, 4.455f, 3.4925f);

            DebugWear.wear(standard, helmet);
            SuitSize.tick(standard);
            standard.getInventory().armor.set(EquipmentSlot.CHEST.getIndex(),
                    placeholderFor(FrameBuild.HEAVY, EquipmentSlot.CHEST));
            SlotGuard.tick(standard);
            SuitSize.tick(standard);
            assertGuarded(helper, standard, FrameBuild.STANDARD, TORSO, HEAVY_TORSO);
            assertSize(helper, standard, "today's frame, after the guard", 0.8f, 2.97f, 2.673f, 2.0955f);
        } finally {
            cleanUp(heavy);
            cleanUp(standard);
        }
        helper.succeed();
    }

    /**
     * Senza un record indossato un {@code exoframe_heavy_torso} sparisce come gli altri segnaposto: quello nello slot
     * del petto al primo tick della guardia, quello nello slot 3 dell'inventario solo al tick che guarda tutto
     * l'inventario, quando il contatore dei tick del giocatore e' un multiplo di {@link SlotGuard#FULL_SCAN_TICKS} (il
     * test lo imposta). La grandezza resta quella del gioco.
     */
    private static void strayHeavyTorsoIsRemovedWithoutAFrame(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        try {
            helper.assertTrue(Compat.frameState().wornFrameId(player).isEmpty(), "premise: the player wears a frame");
            player.getInventory().items.set(3, placeholderFor(FrameBuild.HEAVY, EquipmentSlot.CHEST));
            player.getInventory().armor.set(EquipmentSlot.CHEST.getIndex(),
                    placeholderFor(FrameBuild.HEAVY, EquipmentSlot.CHEST));

            player.tickCount = 7;
            SlotGuard.tick(player);
            helper.assertTrue(player.getItemBySlot(EquipmentSlot.CHEST).isEmpty(),
                    "heavy torso left in the chest slot: " + player.getItemBySlot(EquipmentSlot.CHEST));
            helper.assertTrue(itemId(player.getInventory().items.get(3)).equals(HEAVY_TORSO),
                    "the inventory was scanned outside the once-a-second tick: slot 3 holds "
                            + player.getInventory().items.get(3));
            assertSize(helper, player, "after the guard's tick at 7", 0.6f, 1.8f, 1.62f, 1.27f);

            player.tickCount = 2 * SlotGuard.FULL_SCAN_TICKS;
            SlotGuard.tick(player);
            SuitSize.tick(player);
            helper.assertTrue(countById(player, HEAVY_TORSO) == 0,
                    countById(player, HEAVY_TORSO) + " heavy torsos left after the full scan");
            helper.assertTrue(SuitSize.build(player).isEmpty(),
                    "build read without a torso: " + SuitSize.build(player));
            assertSize(helper, player, "after the full scan", 0.6f, 1.8f, 1.62f, 1.27f);
        } finally {
            cleanUp(player);
        }
        helper.succeed();
    }

    /**
     * Il comando di debug cambia corporatura nei due versi (design exoframe pesante §6.1):
     * {@code debug wear heavy scrap} fa un record del pesante con sei pezzi; con un elmo di ferro stivato in quel
     * record (il comando non stiva nulla: l'armatura negli slot va nell'inventario), {@code debug wear scrap} toglie il
     * pesante come {@code debug wear off} (l'elmo torna una volta: nello slot vuoto, poi la vestizione lo sposta
     * nell'inventario) e fa un record nuovo del telaio di oggi, alto 2,97; {@code debug wear heavy bare} fa di nuovo un
     * pesante, senza pezzi; {@code debug wear heavy scrap 2 FF00FF 00FF00} cambia i pezzi dello stesso record;
     * {@code debug wear off} lo toglie. Alla fine nessun segnaposto, nessuno dei due torsi e un solo elmo di ferro.
     */
    private static void debugWearSwitchesBuildsBothWays(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        FrameStateAccess frames = Compat.frameState();
        MinecraftServer server = helper.getLevel().getServer();
        try {
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                helper.assertTrue(player.getItemBySlot(slot).isEmpty(), "premise: armor slot " + slot + " not empty");
            }

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear heavy scrap") == 1,
                    "debug wear heavy scrap failed");
            FrameState heavy = frames.get(player).orElse(null);
            helper.assertTrue(heavy != null && heavy.build() == FrameBuild.HEAVY
                    && heavy.pieces().keySet().equals(EnumSet.allOf(PieceSlot.class)),
                    "no heavy record with six pieces after debug wear heavy scrap: " + heavy);
            assertPlaceholdersWorn(helper, player, FrameBuild.HEAVY);
            UUID heavyId = frames.wornFrameId(player).orElseThrow();
            frames.stow(player, List.of(new StowedStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET))));

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear scrap") == 1, "debug wear scrap failed");
            FrameState today = frames.get(player).orElse(null);
            Optional<UUID> todayId = frames.wornFrameId(player);
            helper.assertTrue(today != null && today.build() == FrameBuild.STANDARD
                    && today.pieces().keySet().equals(EnumSet.allOf(PieceSlot.class)),
                    "no record of today's frame with six pieces after debug wear scrap: " + today);
            helper.assertTrue(todayId.isPresent() && !todayId.get().equals(heavyId)
                    && frames.placed(server, heavyId).isEmpty(), "the heavy record is still there: " + todayId);
            helper.assertTrue(Compat.gameTests().orphanedStowed(server, heavyId).isEmpty(),
                    "the heavy record left orphaned armor: " + Compat.gameTests().orphanedStowed(server, heavyId));
            helper.assertTrue(countInMainInventory(player, Items.IRON_HELMET) == 1
                    && !player.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET),
                    "the stowed helmet did not come back once to the inventory: "
                            + countInMainInventory(player, Items.IRON_HELMET) + " in the inventory, head "
                            + player.getItemBySlot(EquipmentSlot.HEAD));
            helper.assertTrue(frames.takeStowed(player).isEmpty(), "the new record holds stowed armor");
            assertPlaceholdersWorn(helper, player, FrameBuild.STANDARD);
            assertSize(helper, player, "after debug wear scrap", 0.8f, 2.97f, 2.673f, 2.0955f);

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear heavy bare") == 1,
                    "debug wear heavy bare failed");
            FrameState bare = frames.get(player).orElse(null);
            helper.assertTrue(bare != null && bare.build() == FrameBuild.HEAVY && bare.pieces().isEmpty(),
                    "no bare heavy record after debug wear heavy bare: " + bare);
            helper.assertTrue(countEverywhere(player, Items.IRON_HELMET) == 1,
                    countEverywhere(player, Items.IRON_HELMET) + " iron helmets after debug wear heavy bare");
            assertPlaceholdersWorn(helper, player, FrameBuild.HEAVY);
            UUID bareId = frames.wornFrameId(player).orElseThrow();

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear heavy scrap 2 FF00FF 00FF00") == 1,
                    "debug wear heavy scrap 2 FF00FF 00FF00 failed");
            helper.assertTrue(Optional.of(bareId).equals(frames.wornFrameId(player)),
                    "the same build made a new record: " + frames.wornFrameId(player) + ", was " + bareId);
            PieceLook painted = new PieceLook(Tier.SCRAP, PieceCondition.CRITICAL,
                    new Appearance(0xFF00FF, 0x00FF00, List.of()));
            Optional<SuitSummary> looks = frames.get(player)
                    .map(state -> SuitSummary.of(state, RedstoneExoframes.rules()));
            helper.assertTrue(looks.isPresent()
                    && looks.get().pieces().keySet().equals(EnumSet.allOf(PieceSlot.class))
                    && looks.get().pieces().values().stream().allMatch(painted::equals),
                    "pieces not critical and painted after debug wear heavy scrap 2: " + looks);

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear off") == 4,
                    "debug wear off did not remove the four placeholders");
            helper.assertTrue(frames.wornFrameId(player).isEmpty(), "record left after debug wear off");
            helper.assertTrue(countPlaceholders(player) == 0 && countById(player, TORSO) == 0
                    && countById(player, HEAVY_TORSO) == 0, "placeholders left after debug wear off: "
                            + countPlaceholders(player) + ", torsos " + countById(player, TORSO) + ", heavy torsos "
                            + countById(player, HEAVY_TORSO));
            helper.assertTrue(countEverywhere(player, Items.IRON_HELMET) == 1,
                    countEverywhere(player, Items.IRON_HELMET) + " iron helmets at the end, expected 1");
        } finally {
            cleanUp(player);
        }
        helper.succeed();
    }

    /**
     * Uscendo dal pesante il telaio piazzato e' un pesante (design exoframe pesante §2.2, §6): l'entita' del record e'
     * del tipo {@code redstone_exoframes:heavy_exoframe}, con il riquadro 0,8 x 4,95 e la corporatura del pesante, e
     * nella struttura non c'e' un'entita' del tipo {@code exoframe}.
     */
    private static void heavyExitPlacesTheHeavyType(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        try {
            UUID frameId = wearFrameAt(helper, player, scrapState(player, 5_000, FrameBuild.HEAVY), FRAME_FEET);

            helper.assertTrue(FrameEntry.exit(player), "exit refused");

            PlacedFrame record = Compat.frameState().placed(server, frameId).orElse(null);
            Entity entity = level.getEntity(frameId);
            helper.assertTrue(record != null && entity instanceof ExoframeEntity,
                    "no placed record or frame entity after exit: " + record + ", " + entity);
            ExoframeEntity frame = (ExoframeEntity) entity;
            ResourceLocation type = BuiltInRegistries.ENTITY_TYPE.getKey(frame.getType());
            helper.assertTrue(type.equals(Ids.of("heavy_exoframe")), "the placed frame is a " + type);
            Vec3 feet = record.position();
            AABB box = new AABB(feet.x - 0.4, feet.y, feet.z - 0.4, feet.x + 0.4, feet.y + 4.95, feet.z + 0.4);
            helper.assertTrue(frame.position().equals(feet) && near(frame.getBbWidth(), 0.8f)
                    && near(frame.getBbHeight(), 4.95f) && near(frame.getBoundingBox(), box),
                    "the placed heavy is not 0.8 x 4.95 at " + feet + ": " + frame.getBoundingBox());
            helper.assertTrue(frame.build() == FrameBuild.HEAVY, "the placed heavy has the build " + frame.build());
            List<ExoframeEntity> today = level.getEntitiesOfClass(ExoframeEntity.class, structureBox(helper),
                    e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).equals(Ids.of("exoframe")));
            helper.assertTrue(today.isEmpty(), today.size() + " frames of type exoframe in the structure");
        } finally {
            cleanUp(player);
            for (ExoframeEntity frame : level.getEntitiesOfClass(ExoframeEntity.class, structureBox(helper))) {
                removeFrame(server, frame);
            }
        }
        helper.succeed();
    }

    /**
     * Il registro salvato e riletto con il pesante (design exoframe pesante §2.3, §2.7): un pesante indossato, un
     * pesante piazzato e un telaio di oggi piazzato, ciascuno con sei pezzi e la cella. Il salvataggio del gioco
     * ({@code GameTests.saveRegistry}) scrive il file del mondo, e un secondo {@code DimensionDataStorage} sulla stessa
     * cartella lo rilegge con la factory della mod ({@code GameTests.readRegistry}): come li scrive il salvataggio
     * ({@code GameTests.registryContents}, il tag in memoria, non i byte del file) e riletti, i due pesanti hanno
     * {@code build: "heavy"} e il telaio di oggi non ha la chiave, e ogni voce riletta e' quella salvata. Il test
     * guarda solo le sue voci, perche' gli altri test usano lo stesso registro, e toglie i suoi telai anche se
     * fallisce.
     */
    private static void heavyRecordIsSavedAndReadBack(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        GameTests tests = Compat.gameTests();
        try {
            wearFrameAt(helper, player, scrapState(player, 5_000, FrameBuild.HEAVY), FRAME_FEET);
            UUID heavyId = placeFrame(helper, scrapState(player, 4_000, FrameBuild.HEAVY), PLACED_HEAVY_FEET, 0f)
                    .frameId();
            UUID todayId = placeFrame(helper, scrapState(player, 3_000), PLACED_TODAY_FEET, 0f).frameId();

            Path file = tests.saveRegistry(server);
            CompoundTag saved = tests.registryContents(server);
            helper.assertTrue(Files.isRegularFile(file), "registry file not written: " + file);
            Optional<CompoundTag> read = tests.readRegistry(server, file.getParent());
            helper.assertTrue(read.isPresent(), "registry file not read back: " + file);

            assertSavedAndReadBack(helper, saved, read.get(), NbtKeys.WORN, player.getStringUUID(), FrameBuild.HEAVY,
                    "the worn heavy");
            assertSavedAndReadBack(helper, saved, read.get(), NbtKeys.PLACED, heavyId.toString(), FrameBuild.HEAVY,
                    "the placed heavy");
            assertSavedAndReadBack(helper, saved, read.get(), NbtKeys.PLACED, todayId.toString(),
                    FrameBuild.STANDARD, "today's placed frame");
        } finally {
            cleanUp(player);
            for (ExoframeEntity frame : level.getEntitiesOfClass(ExoframeEntity.class, structureBox(helper))) {
                removeFrame(server, frame);
            }
        }
        helper.succeed();
    }

    /**
     * Il tipo dell'entita' e' la corporatura del record (design exoframe pesante §2.7, §6): un record piazzato del
     * pesante con un'entita' del tipo {@code exoframe} e la sua identita' (quella che un jar senza il pesante ricrea
     * dal record), e al contrario un record del telaio di oggi con un'entita' {@code heavy_exoframe}. Al primo tick
     * ciascuna si elimina; dopo due verifiche del riallineamento l'entita' del record e' una nuova, del tipo della
     * corporatura del record, nel punto e con l'orientamento del record, l'unica con quell'identita' attorno al punto,
     * e il record e' quello di prima. Il primo tick lo da' il test, subito dopo aver aggiunto l'entita' al livello: le
     * verifiche del riallineamento di altri test, che condividono il livello, potrebbero ricreare l'entita' prima di un
     * passo successivo. Nessuna prova sul numero che {@code FrameRealign.checkNow} restituisce: conta le entita'
     * ricreate in tutto il livello.
     */
    private static void wrongTypeEntityIsReplacedByTheRecordsType(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        FrameStateAccess frames = Compat.frameState();
        Vec3 heavyFeet = helper.absoluteVec(PLACED_HEAVY_FEET);
        Vec3 todayFeet = helper.absoluteVec(PLACED_TODAY_FEET);
        List<UUID> records = new ArrayList<>();
        List<ExoframeEntity> wrong = new ArrayList<>();
        try {
            UUID heavyId = frames.place(level, new FrameState(RedstoneExoframes.config(), FrameBuild.HEAVY), heavyFeet,
                    30f);
            helper.assertTrue(heavyId != null, "place returned no frame id for the heavy record");
            records.add(heavyId);
            UUID todayId = frames.place(level, new FrameState(RedstoneExoframes.config()), todayFeet, -60f);
            helper.assertTrue(todayId != null, "place returned no frame id for today's record");
            records.add(todayId);
            wrong.add(spawnFrame(level, heavyId, heavyFeet, 30f, FrameBuild.STANDARD));
            wrong.add(spawnFrame(level, todayId, todayFeet, -60f, FrameBuild.HEAVY));

            for (ExoframeEntity frame : wrong) {
                frame.tick();
                helper.assertTrue(frame.isRemoved() && level.getEntity(frame.frameId()) == null,
                        "a " + typeId(frame) + " on a record of the other build is still in the level after its"
                                + " first tick");
            }

            FrameRealign.checkNow(level);
            FrameRealign.checkNow(level);
            assertReplaced(helper, heavyId, FrameBuild.HEAVY, HEAVY_EXOFRAME_TYPE, heavyFeet, 30f, wrong.get(0));
            assertReplaced(helper, todayId, FrameBuild.STANDARD, EXOFRAME_TYPE, todayFeet, -60f, wrong.get(1));
        } finally {
            for (UUID frameId : records) {
                frames.removePlaced(server, frameId);
                Entity entity = level.getEntity(frameId);
                if (entity != null) {
                    entity.discard();
                }
            }
            wrong.forEach(Entity::discard);
        }
        helper.succeed();
    }

    /**
     * Il pesante piazzato ha il suo riquadro e il suo culling (design exoframe pesante §3.3): 0,8 x 4,95, e il
     * riquadro di culling e' quello dell'entita' allargato in orizzontale di 1,3 per lato, alla stessa altezza; il
     * telaio di oggi piazzato accanto resta com'e', 0,8 x 2,97 allargato di 1,0.
     */
    private static void placedHeavyHasItsBoxAndCulling(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        try {
            ExoframeEntity heavy = placeFrame(helper, new FrameState(RedstoneExoframes.config(), FrameBuild.HEAVY),
                    PLACED_HEAVY_FEET, 0f);
            ExoframeEntity today = placeFrame(helper, new FrameState(RedstoneExoframes.config()), PLACED_TODAY_FEET,
                    0f);
            assertBoxAndCulling(helper, heavy, helper.absoluteVec(PLACED_HEAVY_FEET), 0.8f, 4.95f, 1.3,
                    "the placed heavy");
            assertBoxAndCulling(helper, today, helper.absoluteVec(PLACED_TODAY_FEET), 0.8f, 2.97f, 1.0,
                    "today's placed frame");
        } finally {
            for (ExoframeEntity frame : level.getEntitiesOfClass(ExoframeEntity.class, structureBox(helper))) {
                removeFrame(server, frame);
            }
        }
        helper.succeed();
    }

    /**
     * {@code /exoframe debug place heavy bare} e {@code heavy scrap}, come {@code debug place bare} e {@code scrap}
     * (design exoframe pesante §6.1): un {@code heavy_exoframe} al suolo sotto i piedi di chi esegue, con il suo
     * orientamento, lui come proprietario e un record del pesante; {@code bare} senza pezzi ne' cella, {@code scrap}
     * con i sei pezzi Rottame e una cella carica. Con un blocco di pietra quattro blocchi sopra i piedi (la faccia di
     * sotto a 4,0) il pesante (4,95) non ci sta: il comando da' 0 e nulla e' piazzato; li' {@code debug place scrap},
     * il telaio di oggi (2,97), da' 1.
     */
    private static void debugPlaceHeavyBareAndScrap(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(5, 1, 5), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 5), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 6, 5), Blocks.STONE);
        try {
            Vec3 bareFeet = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
            player.moveTo(bareFeet.x, bareFeet.y, bareFeet.z, 90f, 0f);
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug place heavy bare") == 1,
                    "debug place heavy bare failed");
            ExoframeEntity bare = frameAt(helper, bareFeet);
            helper.assertTrue(typeId(bare).equals(HEAVY_EXOFRAME_TYPE), "debug place heavy bare placed a "
                    + typeId(bare));
            PlacedFrame bareRecord = Compat.frameState().placed(server, bare.frameId()).orElseThrow();
            FrameState bareState = bareRecord.state();
            helper.assertTrue(bareState.build() == FrameBuild.HEAVY && player.getUUID().equals(bareState.owner())
                    && bareState.pieces().isEmpty() && bareState.cell() == null && bareRecord.yaw() == 90f,
                    "debug place heavy bare did not place an empty heavy owned by the executor: " + bareRecord);

            Vec3 scrapFeet = helper.absoluteVec(new Vec3(5.5, 2.0, 5.5));
            player.moveTo(scrapFeet.x, scrapFeet.y + 2.0, scrapFeet.z, -30f, 0f);
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug place heavy scrap") == 1,
                    "debug place heavy scrap failed");
            ExoframeEntity scrap = frameAt(helper, scrapFeet);
            helper.assertTrue(typeId(scrap).equals(HEAVY_EXOFRAME_TYPE), "debug place heavy scrap placed a "
                    + typeId(scrap));
            FrameState scrapState = recordState(helper, scrap);
            int capacity = RedstoneExoframes.config().energy.cellCapacity;
            helper.assertTrue(scrapState.build() == FrameBuild.HEAVY && player.getUUID().equals(scrapState.owner())
                    && scrapState.pieces().keySet().equals(EnumSet.allOf(PieceSlot.class))
                    && scrapState.pieces().values().stream().allMatch(piece -> piece.tier() == Tier.SCRAP)
                    && scrapState.cell() != null && scrapState.cell().stored() == capacity,
                    "debug place heavy scrap did not place a heavy owned by the executor with the six scrap pieces"
                            + " and a charged cell: " + scrapState.build() + ", " + scrapState.pieces().keySet()
                            + ", " + scrapState.cell());

            Vec3 lowFeet = helper.absoluteVec(new Vec3(2.5, 2.0, 5.5));
            player.moveTo(lowFeet.x, lowFeet.y, lowFeet.z, 0f, 0f);
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug place heavy scrap") == 0,
                    "debug place heavy scrap did not refuse a ceiling 4 blocks above the feet");
            assertNothingPlacedAt(helper, lowFeet);
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug place scrap") == 1,
                    "debug place scrap refused a ceiling 4 blocks above the feet");
            ExoframeEntity today = frameAt(helper, lowFeet);
            helper.assertTrue(typeId(today).equals(EXOFRAME_TYPE)
                    && recordState(helper, today).build() == FrameBuild.STANDARD,
                    "debug place scrap under the ceiling placed a " + typeId(today) + " with the build "
                            + recordState(helper, today).build());
        } finally {
            cleanUp(player);
            for (ExoframeEntity frame : level.getEntitiesOfClass(ExoframeEntity.class, structureBox(helper))) {
                removeFrame(server, frame);
            }
        }
        helper.succeed();
    }

    /**
     * Alla morte il pesante resta un pesante (design exoframe pesante §6, "Dove passa la linea"), nella forma della
     * morte nel telaio di oggi: il pesante indossato con sei pezzi, una cella e un elmo di ferro stivato resta piazzato
     * nel punto della morte, con lo stesso stato e l'elmo dentro, intero, e la sua entita' e' un
     * {@code heavy_exoframe}; a terra non cade nulla. Poi lo stesso in una galleria alta 3, dove il pesante non sta ne'
     * in piedi (4,95) ne' accovacciato (4,125): un secondo giocatore lo indossa li' con il comando di debug (l'ingresso
     * vorrebbe 4,95 liberi), con un elmo stivato a mano, e il gioco lo mette a carponi; morendo, il pesante resta
     * piazzato nella galleria, del suo tipo, con tutto dentro: la morte non si rifiuta, e nulla si perde.
     */
    private static void heavyDeathLeavesAHeavy(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        ServerPlayer crawler = player(helper, GALLERY_FEET);
        FrameStateAccess frames = Compat.frameState();
        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        helmet.setDamageValue(5);
        try {
            player.setItemSlot(EquipmentSlot.HEAD, helmet.copy());
            UUID frameId = wearFrameAt(helper, player, scrapState(player, 5_000, FrameBuild.HEAVY), WORN_FEET);
            assertDeathLeavesAHeavy(helper, player, frameId, helmet, "dying in the heavy");

            for (int x = 4; x <= 6; x++) {
                for (int z = 0; z <= 2; z++) {
                    helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                    helper.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
                }
            }
            DebugWear.wear(crawler, FrameBuild.HEAVY, sixScrapPieces());
            frames.stow(crawler, List.of(new StowedStack(EquipmentSlot.HEAD, helmet.copy())));
            SuitSize.tick(crawler);
            crawler.doTick();
            helper.assertTrue(crawler.getPose() == Pose.SWIMMING,
                    "premise: the heavy in a tunnel 3 high is not crawling: " + size(crawler));
            assertDeathLeavesAHeavy(helper, crawler, frames.wornFrameId(crawler).orElseThrow(), helmet,
                    "dying in the heavy while crawling in a tunnel 3 high");
        } finally {
            cleanUp(player);
            cleanUp(crawler);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Per entrare nel pesante servono cinque blocchi liberi (design exoframe pesante §3.3), nella forma dell'ingresso
     * sotto un soffitto basso del telaio di oggi. Sopra il pesante piazzato, carico e del giocatore, una lastra in alto
     * nel blocco 4 sopra i piedi (la faccia di sotto a 4,5, dove il telaio di oggi, alto 2,97, entrerebbe): l'ingresso
     * si rifiuta con il messaggio {@link ExoframeItem#NO_ROOM} e nulla cambia. Tolta la lastra, con un blocco di pietra
     * nel blocco 5 sopra i piedi (la faccia di sotto a 5,0, sopra i 4,95 del pesante), l'ingresso riesce.
     */
    private static void heavyEntryNeedsFiveFreeBlocks(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        FrameStateAccess frames = Compat.frameState();
        try {
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            ExoframeEntity frame = placeFrame(helper, charged(ownedBy(player, FrameBuild.HEAVY)), PLACED_HEAVY_FEET,
                    0f);
            BlockPos slab = BlockPos.containing(PLACED_HEAVY_FEET).above(4);
            helper.setBlock(slab, Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));

            helper.assertTrue(!FrameEntry.enter(player, frame), "entered the heavy under a slab 4.5 above the feet");
            assertNotEntered(helper, player, frame, "under a slab 4.5 above the feet");
            helper.assertTrue(messages(player, ExoframeItem.NO_ROOM) == 1, messages(player, ExoframeItem.NO_ROOM)
                    + " no-room messages under the slab, expected 1");

            helper.setBlock(slab, Blocks.AIR);
            helper.setBlock(slab.above(), Blocks.STONE);
            helper.assertTrue(FrameEntry.enter(player, frame), "enter refused under a ceiling 5.0 above the feet");
            helper.assertTrue(Optional.of(frame.frameId()).equals(frames.wornFrameId(player)),
                    "the heavy is not worn after the enter: " + frames.wornFrameId(player));
            assertPlaceholdersWorn(helper, player, FrameBuild.HEAVY);
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * L'uscita dal pesante si rifiuta dove il suo riquadro toccherebbe un altro telaio piazzato (design exoframe
     * pesante §3.3), nella forma dell'uscita sopra un altro telaio del telaio di oggi. Il pesante indossato in
     * (3,5; 2; 3,5) con un elmo di ferro stivato, e un telaio di oggi piazzato 3,5 sopra i piedi, dentro il riquadro
     * alto 4,95 del pesante e fuori da quello di oggi (2,97): l'uscita si rifiuta con il messaggio
     * {@link FrameEntry#FRAME_TAKEN} e nulla cambia (record indossato, segnaposto del pesante, elmo stivato,
     * posizione). Con quel telaio spostato 5,0 sopra i piedi, oltre i 4,95 del pesante, l'uscita riesce, l'elmo torna
     * in testa e il telaio lasciato e' un {@code heavy_exoframe}. Il telaio piazzato non si muove: per spostarlo il
     * test lo toglie e ne piazza un altro.
     */
    private static void heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        FrameStateAccess frames = Compat.frameState();
        try {
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            UUID frameId = wearFrameAt(helper, player, charged(ownedBy(player, FrameBuild.HEAVY)), WORN_FEET);
            Vec3 spot = player.position();
            ExoframeEntity shelf = placeFrame(helper, new FrameState(RedstoneExoframes.config()),
                    WORN_FEET.add(0.0, 3.5, 0.0), 0f);

            helper.assertTrue(!FrameEntry.exit(player), "exit with a frame 3.5 above the feet accepted");
            helper.assertTrue(frames.wornFrameId(player).equals(Optional.of(frameId)),
                    "worn record changed: " + frames.wornFrameId(player));
            assertPlaceholdersWorn(helper, player, FrameBuild.HEAVY);
            helper.assertTrue(countEverywhere(player, Items.IRON_HELMET) == 0, "stowed helmet handed back");
            helper.assertTrue(frames.placed(server, frameId).isEmpty() && player.position().equals(spot),
                    "refused exit placed the heavy or moved the player to " + player.position());
            helper.assertTrue(messages(player, FrameEntry.FRAME_TAKEN) == 1,
                    messages(player, FrameEntry.FRAME_TAKEN) + " frame-taken messages, expected 1");

            removeFrame(server, shelf);
            placeFrame(helper, new FrameState(RedstoneExoframes.config()), WORN_FEET.add(0.0, 5.0, 0.0), 0f);
            helper.assertTrue(FrameEntry.exit(player), "exit refused with the frame 5.0 above the feet");
            helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET),
                    "stowed helmet lost: the head slot holds " + player.getItemBySlot(EquipmentSlot.HEAD));
            Entity left = level.getEntity(frameId);
            helper.assertTrue(left instanceof ExoframeEntity && typeId(left).equals(HEAVY_EXOFRAME_TYPE),
                    "the frame left is " + (left == null ? "missing" : "a " + typeId(left)));
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Un pesante piazzato si smonta tutto a mano, da terra, elmo compreso (design exoframe pesante §12.6, §6.2). Il
     * proprietario, in sopravvivenza, accovacciato e a mano vuota, clicca al centro del suo pesante con sei pezzi e una
     * cella da 3 000 RE: a 3,0 dai piedi gli arrivano, un clic alla volta, il busto, il braccio sinistro (il centro
     * conta come sinistra), il destro, l'elmo e poi la cella; a 2,09 le due gambe, e poi il telaio vuoto, che torna
     * {@code heavy_exoframe}. Su un secondo pesante armato un clic a 4,2 da' l'elmo e nient'altro. Il telaio di oggi
     * resta com'e': su uno armato quattro clic a 1,6 danno il busto, le due braccia e la cella, e l'elmo resta montato.
     */
    private static void heavyClickBandsReachTheHelmet(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        player.setShiftKeyDown(true);
        try {
            ExoframeEntity heavy = placeFrame(helper, scrapState(player, 3_000, FrameBuild.HEAVY), PLACED_HEAVY_FEET,
                    0f);
            assertClickTakes(helper, player, heavy, 3.0, PieceSlot.TORSO, ModItems.SCRAP_TORSO.get());
            assertClickTakes(helper, player, heavy, 3.0, PieceSlot.LEFT_ARM, ModItems.SCRAP_ARM.get());
            assertClickTakes(helper, player, heavy, 3.0, PieceSlot.RIGHT_ARM, ModItems.SCRAP_ARM.get());
            assertClickTakes(helper, player, heavy, 3.0, PieceSlot.HELMET, ModItems.SCRAP_HELMET.get());
            assertClickTakesTheCell(helper, player, heavy, 3.0, 3_000);
            assertClickTakes(helper, player, heavy, 2.09, PieceSlot.LEFT_LEG, ModItems.SCRAP_LEG.get());
            assertClickTakes(helper, player, heavy, 2.09, PieceSlot.RIGHT_LEG, ModItems.SCRAP_LEG.get());
            assertClickGives(helper, player, heavy, 2.09, ModItems.HEAVY_EXOFRAME.get());
            helper.assertTrue(heavy.isRemoved() && Compat.frameState().placed(helper.getLevel().getServer(),
                    heavy.frameId()).isEmpty(), "the bare heavy was given back and is still placed");

            player.getInventory().clearContent();
            ExoframeEntity second = placeFrame(helper, scrapState(player, 3_000, FrameBuild.HEAVY), PLACED_HEAVY_FEET,
                    0f);
            assertClickTakes(helper, player, second, 4.2, PieceSlot.HELMET, ModItems.SCRAP_HELMET.get());

            player.getInventory().clearContent();
            ExoframeEntity today = placeFrame(helper, scrapState(player, 3_000), PLACED_TODAY_FEET, 0f);
            assertClickTakes(helper, player, today, 1.6, PieceSlot.TORSO, ModItems.SCRAP_TORSO.get());
            assertClickTakes(helper, player, today, 1.6, PieceSlot.LEFT_ARM, ModItems.SCRAP_ARM.get());
            assertClickTakes(helper, player, today, 1.6, PieceSlot.RIGHT_ARM, ModItems.SCRAP_ARM.get());
            assertClickTakesTheCell(helper, player, today, 1.6, 3_000);
            helper.assertTrue(recordState(helper, today).pieces().containsKey(PieceSlot.HELMET),
                    "four clicks in the middle band took the helmet of today's frame");
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Raccogliendo un pesante vuoto si riceve l'oggetto del pesante (design exoframe pesante §2.2, §6): il pesante di
     * A, sbloccato e rinforzato, raccolto da B accovacciato e a mano vuota con il clic dei test dell'oggetto telaio di
     * oggi. Il record e l'entita' non ci sono piu', e B ha un solo {@code heavy_exoframe}, per id, con A come
     * proprietario, sbloccato e rinforzato nei dati, e nessun {@code exoframe}.
     */
    private static void heavyPickUpGivesAHeavyItem(GameTestHelper helper) {
        ServerPlayer a = player(helper, STAND);
        ServerPlayer b = player(helper, OTHER_STAND);
        MinecraftServer server = helper.getLevel().getServer();
        try {
            FrameState lent = ownedBy(a, FrameBuild.HEAVY);
            lent.setUnlocked(true);
            lent.setReinforced(true);
            ExoframeEntity frame = placeFrame(helper, lent, PLACED_HEAVY_FEET, 0f);

            helper.assertTrue(pickUp(frame, b) == InteractionResult.SUCCESS, "B could not pick up A's heavy");

            helper.assertTrue(Compat.frameState().placed(server, frame.frameId()).isEmpty() && frame.isRemoved(),
                    "the heavy picked up by B is still placed");
            helper.assertTrue(countById(b, HEAVY_EXOFRAME_ITEM) == 1 && countById(b, EXOFRAME_ITEM) == 0,
                    "B has " + countById(b, HEAVY_EXOFRAME_ITEM) + " " + HEAVY_EXOFRAME_ITEM + " and "
                            + countById(b, EXOFRAME_ITEM) + " " + EXOFRAME_ITEM + ", expected one and none");
            Optional<FrameItemData> data = Compat.itemData().frame(firstById(b, HEAVY_EXOFRAME_ITEM));
            helper.assertTrue(data.equals(Optional.of(new FrameItemData(Optional.of(a.getUUID()), true, true,
                    Optional.empty(), Map.of()))), "the heavy item picked up by B carries " + data + ", A is "
                            + a.getUUID());
        } finally {
            cleanUp(a);
            cleanUp(b);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * L'oggetto del pesante piazza un pesante (design exoframe pesante §6): usato da un giocatore in sopravvivenza
     * sulla faccia di sopra di un blocco di pietra con cinque blocchi liberi sopra, posa un {@code heavy_exoframe} con
     * un record vuoto del pesante di chi lo usa, e la pila si consuma. Un oggetto del pesante che posasse un telaio di
     * oggi farebbe di un pesante raccolto un telaio di oggi.
     */
    private static void heavyItemPlacesAHeavyFrame(GameTestHelper helper) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        standFacingNorth(helper, player, STAND);
        helper.setBlock(ITEM_STONE, Blocks.STONE);
        try {
            for (int above = 1; above <= 5; above++) {
                helper.assertTrue(helper.getBlockState(ITEM_STONE.above(above)).isAir(),
                        "premise: the block " + above + " above the stone is not free");
            }
            ItemStack stack = new ItemStack(ModItems.HEAVY_EXOFRAME.get());

            ExoframeEntity placed = useExoframeItem(helper, player, stack, ITEM_STONE, true);

            helper.assertTrue(typeId(placed).equals(HEAVY_EXOFRAME_TYPE), "the heavy item placed a " + typeId(placed));
            FrameState state = recordState(helper, placed);
            helper.assertTrue(state.build() == FrameBuild.HEAVY && player.getUUID().equals(state.owner())
                    && state.pieces().isEmpty() && state.cell() == null, "the heavy item did not place an empty heavy"
                            + " owned by its user: " + state.build() + ", owner " + state.owner() + ", "
                            + state.pieces().keySet() + ", " + state.cell());
            helper.assertTrue(stack.isEmpty() && player.getMainHandItem().isEmpty(),
                    "the heavy item was not used up: " + player.getMainHandItem());
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * L'oggetto del pesante vuole cinque blocchi liberi (design exoframe pesante §3.3, §6), con un giocatore in
     * sopravvivenza e una pietra. Con un blocco al quinto posto sopra la pietra ne restano quattro, che al telaio di
     * oggi bastano: l'uso e' rifiutato e non lascia nulla ({@link #assertItemRefused}). Con il blocco al sesto posto e
     * un tappeto sulla pietra, alto un sedicesimo, i blocchi liberi sono 4,9375 e il pesante e' alto 4,95: cliccato il
     * tappeto, l'uso e' ancora rifiutato, allo stesso modo. Tolto il tappeto, sotto lo stesso soffitto, il pesante c'e'
     * e la pila e' finita.
     */
    private static void heavyItemNeedsFiveFreeBlocks(GameTestHelper helper) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        standFacingNorth(helper, player, STAND);
        ItemStack stack = new ItemStack(ModItems.HEAVY_EXOFRAME.get());
        BlockPos carpet = ITEM_STONE.above();
        helper.setBlock(ITEM_STONE, Blocks.STONE);
        try {
            helper.setBlock(ITEM_STONE.above(5), Blocks.STONE);
            useExoframeItem(helper, player, stack, ITEM_STONE, false);
            assertItemRefused(helper, player, 1, "four free blocks above the stone");

            helper.setBlock(ITEM_STONE.above(5), Blocks.AIR);
            helper.setBlock(ITEM_STONE.above(6), Blocks.STONE);
            helper.setBlock(carpet, Blocks.WHITE_CARPET);
            useExoframeItem(helper, player, stack, carpet, false);
            assertItemRefused(helper, player, 2, "five free blocks above the stone, less a carpet");

            helper.setBlock(carpet, Blocks.AIR);
            ExoframeEntity placed = useExoframeItem(helper, player, stack, ITEM_STONE, true);
            assertItemPlacedAHeavy(helper, player, placed, "five free blocks above the stone");
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Il pesante si posa sulla stazione da accovacciati (design exoframe pesante §6, §6.2), con il clic vero del gioco
     * sulla faccia di sopra della meta' principale: accovacciato e con l'oggetto in mano, il gioco salta la stazione e
     * usa l'oggetto. Con quattro blocchi liberi sopra la stazione il clic e' rifiutato e non lascia nulla
     * ({@link #assertItemRefused}); con cinque c'e' un pesante con i piedi al centro di quella faccia, e la pila e'
     * finita.
     */
    private static void heavyItemGoesOnTheStationCrouched(GameTestHelper helper) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        standFacingNorth(helper, player, STAND);
        BlockPos side = placeStation(helper, ITEM_STONE, Direction.NORTH);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.HEAVY_EXOFRAME.get()));
            player.setShiftKeyDown(true);
            helper.setBlock(ITEM_STONE.above(5), Blocks.STONE);
            InteractionResult refused = clickBlock(helper, player, ITEM_STONE, InteractionHand.MAIN_HAND);
            helper.assertTrue(!refused.consumesAction(),
                    "the click with four free blocks above the station reported " + refused);
            assertItemRefused(helper, player, 1, "four free blocks above the station");

            helper.setBlock(ITEM_STONE.above(5), Blocks.AIR);
            helper.setBlock(ITEM_STONE.above(6), Blocks.STONE);
            InteractionResult accepted = clickBlock(helper, player, ITEM_STONE, InteractionHand.MAIN_HAND);
            helper.assertTrue(accepted.consumesAction(),
                    "the click with five free blocks above the station reported " + accepted);
            ExoframeEntity placed = frameAt(helper, Vec3.atBottomCenterOf(helper.absolutePos(ITEM_STONE).above()));
            assertItemPlacedAHeavy(helper, player, placed, "five free blocks above the station");
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
            helper.setBlock(ITEM_STONE, Blocks.AIR); // prima la principale: la laterale sparisce senza bottino
            helper.setBlock(side, Blocks.AIR);
        }
        helper.succeed();
    }

    /**
     * Un pesante raccolto e posato di nuovo resta un pesante, con il proprietario e le bandierine dell'oggetto (design
     * exoframe pesante §2.2, §6; design M4 §5.11). Il pesante di A, sbloccato e rinforzato, lo raccoglie B e lo posa di
     * nuovo: e' ancora di A, sbloccato e rinforzato. Lo raccoglie A e lo posa di nuovo B: il telaio raccolto dal suo
     * proprietario e' libero, quindi ora e' di B, ancora sbloccato e rinforzato.
     */
    private static void heavyPlacedAgainKeepsOwnerAndFlags(GameTestHelper helper) {
        ServerPlayer a = player(helper, STAND);
        ServerPlayer b = player(helper, OTHER_STAND);
        helper.setBlock(ITEM_STONE, Blocks.STONE);
        try {
            FrameState lent = ownedBy(a, FrameBuild.HEAVY);
            lent.setUnlocked(true);
            lent.setReinforced(true);
            ExoframeEntity first = placeFrame(helper, lent, Vec3.atBottomCenterOf(ITEM_STONE.above()), 0f);

            helper.assertTrue(pickUp(first, b) == InteractionResult.SUCCESS, "B could not pick up A's heavy");
            ExoframeEntity second = useExoframeItem(helper, b, takeHeavyItem(helper, b), ITEM_STONE, true);
            assertUnlockedReinforcedHeavy(helper, second, a, "picked up and placed again by B");

            helper.assertTrue(pickUp(second, a) == InteractionResult.SUCCESS, "A could not pick up A's heavy");
            ExoframeEntity third = useExoframeItem(helper, b, takeHeavyItem(helper, a), ITEM_STONE, true);
            assertUnlockedReinforcedHeavy(helper, third, b, "picked up by A and placed again by B");
        } finally {
            cleanUp(a);
            cleanUp(b);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Un telaio non si posa dentro la testa di un pesante con i piedi nella sezione di sotto
     * ({@link HeavyUnderABorder}, design exoframe pesante §12.12): {@link FramePlacement#place} di un telaio di oggi
     * con i piedi 0,45 sotto la cima del pesante si rifiuta. Con i piedi 0,05 sopra la cima riesce: la ricerca
     * allargata trova ancora il pesante, ma i due riquadri non si toccano. Poi quanto in basso arriva la ricerca: un
     * secondo pesante ha i piedi 0,02 sotto il confine, e un telaio 0,03 sotto la sua cima si rifiuta solo se il
     * riquadro cercato si allarga di piu' di 0,9.
     */
    private static void placingSeesAHeavyAcrossASection(GameTestHelper helper) {
        HeavyUnderABorder scene = new HeavyUnderABorder(helper);
        try {
            scene.placeHeavy();
            helper.assertTrue(scene.place(FrameBuild.STANDARD, scene.at(0.5, 4.0)).isEmpty(),
                    "a frame was placed inside the head of a heavy, 0.45 below its top");
            helper.assertTrue(scene.place(FrameBuild.STANDARD, scene.at(0.5, 4.5)).isPresent(),
                    "a frame was refused above the head of a heavy, 0.05 above its top");

            helper.assertTrue(scene.place(FrameBuild.HEAVY, scene.at(2.5, -0.02)).isPresent(),
                    "premise: the second heavy, 0.02 below the border, was refused");
            helper.assertTrue(scene.place(FrameBuild.STANDARD, scene.at(2.5, 4.9)).isEmpty(),
                    "a frame was placed inside the head of the second heavy, 0.03 below its top");
        } finally {
            scene.cleanUp();
        }
        helper.succeed();
    }

    /**
     * L'uscita si rifiuta dove il telaio lasciato toccherebbe la testa di un pesante con i piedi nella sezione di sotto
     * ({@link HeavyUnderABorder}, design exoframe pesante §12.12). Il giocatore, in un telaio di oggi, sta su una
     * pietra accanto alla testa del pesante, 0,3 dentro il suo riquadro: {@link FrameEntry#exit} da' falso, con il
     * messaggio {@link FrameEntry#FRAME_TAKEN}, e il telaio e' ancora indossato.
     */
    private static void leavingSeesAHeavyAcrossASection(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        HeavyUnderABorder scene = new HeavyUnderABorder(helper);
        try {
            scene.placeHeavy();
            scene.stone(1);
            UUID frameId = scene.wearToday(player, 1.0, 0f);

            helper.assertTrue(!FrameEntry.exit(player), "exit accepted: the frame was left inside the head of a heavy");
            helper.assertTrue(messages(player, FrameEntry.FRAME_TAKEN) == 1,
                    messages(player, FrameEntry.FRAME_TAKEN) + " frame-taken messages, expected 1");
            helper.assertTrue(Compat.frameState().wornFrameId(player).equals(Optional.of(frameId)),
                    "the frame is no longer worn after the refused exit");
            assertPlaceholdersWorn(helper, player);
        } finally {
            cleanUp(player);
            scene.cleanUp();
        }
        helper.succeed();
    }

    /**
     * Il passo fuori non porta il giocatore dentro la testa di un pesante con i piedi nella sezione di sotto
     * ({@link HeavyUnderABorder}, design exoframe pesante §12.12). Il giocatore esce da un telaio di oggi su due pietre
     * in fila accanto alla testa del pesante, rivolto verso di lui: davanti il posto ha spazio e pavimento (la
     * premessa), ma il giocatore ci starebbe 0,1 dentro il riquadro del pesante; ai lati non c'e' pavimento, e il passo
     * va dietro.
     */
    private static void steppingOutSeesAHeavyAcrossASection(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        HeavyUnderABorder scene = new HeavyUnderABorder(helper);
        try {
            scene.placeHeavy();
            scene.stone(-2);
            scene.stone(-1);
            scene.wearToday(player, -1.1, -90f);
            Vec3 front = scene.at(-0.1, 4.0);
            Vec3 behind = scene.at(-2.1, 4.0);
            assertRoomToStand(helper, front);

            helper.assertTrue(FrameEntry.exit(player), "exit refused beside a heavy that the frame does not touch");
            helper.assertTrue(player.position().distanceTo(behind) < 1e-6, "the player stepped out to "
                    + player.position() + ", expected " + behind + " behind; " + front
                    + " in front is inside the head of a heavy");
        } finally {
            cleanUp(player);
            scene.cleanUp();
        }
        helper.succeed();
    }

    /**
     * Uscendo dal pesante a mezz'aria il passo fuori guarda il riquadro del pesante (design exoframe pesante §3.3,
     * §6.2). Da terra gli occhi del giocatore uscito stanno nei riquadri di tutte e due le corporature; con i piedi 2,5
     * blocchi sopra il pavimento stanno a 4,12, dentro il pesante posato a terra (4,95) e fuori da un telaio di oggi
     * (2,97): e' la premessa. Dopo l'uscita il pesante sta a terra e il giocatore, che guarda a +z, sul pavimento, un
     * blocco davanti al centro del telaio. Il pavimento sono due lastre basse sul fondo della struttura: cosi' anche la
     * testa del pesante a mezz'aria ci sta dentro.
     */
    private static void steppingOutOfAHeavyInTheAirUsesItsBox(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE_SLAB);
        helper.setBlock(new BlockPos(3, 0, 4), Blocks.STONE_SLAB);
        Vec3 floor = helper.absoluteVec(new Vec3(3.5, 0.5, 3.5));
        try {
            player.moveTo(floor.x, floor.y + 2.5, floor.z, 0f, 0f);
            DebugWear.wear(player, FrameBuild.HEAVY, SuitSummary.BARE);
            UUID frameId = Compat.frameState().wornFrameId(player).orElseThrow();
            Vec3 eyesOutside = floor.add(0.0, 4.12, 0.0);
            helper.assertTrue(SuitSize.standingBox(FrameBuild.HEAVY, floor).contains(eyesOutside)
                    && !SuitSize.standingBox(FrameBuild.STANDARD, floor).contains(eyesOutside),
                    "premise: the eyes 4.12 above the floor are not inside the heavy's box alone");

            helper.assertTrue(FrameEntry.exit(player), "exit refused 2.5 above the floor");

            Entity left = helper.getLevel().getEntity(frameId);
            helper.assertTrue(left != null && typeId(left).equals(HEAVY_EXOFRAME_TYPE)
                    && left.position().distanceTo(floor) < 1e-6, "the heavy is not on the floor at " + floor + ": "
                            + left);
            Vec3 front = floor.add(0.0, 0.0, 1.0);
            helper.assertTrue(player.position().distanceTo(front) < 1e-6, "the player is at " + player.position()
                    + ", expected " + front + " on the floor in front of the heavy");
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Da un portale si arriva sul pavimento e non dentro (design exoframe pesante §12.14): il gioco rimette chi viaggia
     * alla sua altezza nel portale di partenza in proporzione al suo riquadro, e il pesante, piu' alto dei tre blocchi
     * di un portale nuovo, puo' arrivare con i piedi fino a 1,95 sotto il pavimento, dove non sta nemmeno a carponi. Un
     * pavimento di pietra spesso tre, tre blocchi d'aria sopra e un soffitto spesso due; il giocatore nel pesante con i
     * piedi 1,95 sotto la cima del pavimento. Un tick senza cambio di dimensione non lo muove; il tick che la vede
     * cambiata lo porta sulla cima, con la stessa x e la stessa z, e gia' a carponi: in piedi avrebbe gli occhi nel
     * soffitto, e nello stesso tick il gioco gli toglierebbe mezzo cuore. A carponi lo lascia anche il tick del gioco,
     * e sulla cima resta alla fine del tick della connessione, dove il gioco rimette il giocatore dov'era all'inizio se
     * nessuno gli dice che si e' spostato; senza il soffitto il tick del gioco lo rimette in piedi. Con un tappeto che
     * tocca di lato il suo riquadro a carponi sta sulla cima lo stesso, 0,1 piu' in la', da 1,95 e da 2 esatti sotto.
     * Una barca lasciata li' la ricerca non la vede: ci finisce dentro, sulla cima, a carponi anche se i piedi c'erano
     * gia', e il tick del gioco, che dentro la barca non trova una posa che ci entri, lo lascia cosi'.
     * <p>
     * Non lo muove lo stesso cambio con i piedi gia' sul pavimento, ne' a mezz'aria sopra il pavimento, ne' cosi' in
     * basso che la cima e' oltre i tre blocchi in cui si cerca; ne', dentro il pavimento, un cambio visto alle stesse
     * coordinate del tick prima, con la destinazione che deve ancora arrivare, o da spettatore. I posti dove lo porta
     * si confrontano a meno di un milionesimo di blocco: la ricerca del gioco non torna numeri esatti.
     */
    private static void arrivalInsideTheFloorIsLiftedOntoIt(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        long t0 = now(helper);
        try {
            for (int x = 2; x <= 4; x++) {
                for (int z = 2; z <= 4; z++) {
                    for (int y : new int[] {0, 1, 2, 6, 7}) {
                        helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                    }
                }
            }
            DebugWear.wear(player, FrameBuild.HEAVY, sixScrapPieces());
            SuitSize.tick(player);
            Vec3 floor = helper.absoluteVec(new Vec3(3.3, 3.0, 3.6));
            Vec3 inTheFloor = floor.add(0.0, -1.95, 0.0);
            Vec3 portal = floor.add(4.0, 0.0, 0.0); // da dove parte, nel Nether

            player.moveTo(inTheFloor.x, inTheFloor.y, inTheFloor.z, 0f, 0f);
            SuitTick.tick(player, t0);
            helper.assertTrue(player.position().equals(inTheFloor), "a tick in the same dimension moved the player "
                    + "from " + inTheFloor + " to " + player.position());

            Vec3 arrived = arriveFromTheNether(helper, player, portal, inTheFloor, t0 + 1);
            helper.assertTrue(arrived.distanceTo(floor) < 1e-6, "arrived with the feet 1.95 below the floor at " + floor
                    + ", the player is at " + arrived);
            helper.assertTrue(player.getPose() == Pose.SWIMMING && !player.isInWall(), "as soon as he is lifted the "
                    + "heavy is not crawling with his eyes out of the ceiling: " + size(player) + ", in a wall "
                    + player.isInWall());
            player.doTick();
            helper.assertTrue(player.getPose() == Pose.SWIMMING && player.position().distanceTo(floor) < 1e-6,
                    "the heavy lifted onto the floor is not crawling on it: " + size(player) + " at "
                            + player.position());

            returnFromTheNether(helper, player, portal, inTheFloor, t0 + 3);
            player.connection.tick();
            helper.assertTrue(player.getPose() == Pose.SWIMMING && player.position().distanceTo(floor) < 1e-6,
                    "after the tick of his connection the heavy who arrived 1.95 below the floor at " + floor
                            + " is at " + player.position() + ": " + size(player));

            BlockPos beside = new BlockPos(2, 3, 3); // il riquadro a carponi comincia a x 2,9
            helper.setBlock(beside, Blocks.WHITE_CARPET);
            for (double height : new double[] {-1.95, -2.0}) {
                arrived = arriveFromTheNether(helper, player, portal, floor.add(0.0, height, 0.0), t0 + 5);
                helper.assertTrue(arrived.distanceTo(floor.add(0.1, 0.0, 0.0)) < 1e-6, "arrived with the feet " + height
                        + " from the floor at " + floor + " beside a carpet, the player is at " + arrived
                        + ", expected on the floor, 0.1 away from the carpet");
            }
            helper.setBlock(beside, Blocks.AIR);

            Boat boat = new Boat(helper.getLevel(), floor.x, floor.y, floor.z);
            helper.getLevel().addFreshEntity(boat);
            try {
                for (double height : new double[] {-1.95, 0.0}) {
                    player.setPose(Pose.STANDING);
                    arrived = arriveFromTheNether(helper, player, portal, floor.add(0.0, height, 0.0), t0 + 5);
                    Pose pose = player.getPose();
                    player.doTick();
                    helper.assertTrue(arrived.distanceTo(floor) < 1e-6 && pose == Pose.SWIMMING
                            && player.getPose() == Pose.SWIMMING && !player.isInWall(), "arrived with the feet "
                                    + height + " from the floor at " + floor + " inside a boat, the player is at "
                                    + arrived + " in " + pose + " and after the game's tick: " + size(player)
                                    + ", in a wall " + player.isInWall() + ", expected crawling on the floor");
                }
            } finally {
                boat.discard();
            }

            for (double height : new double[] {0.0, 0.4, -3.95}) {
                Vec3 feet = floor.add(0.0, height, 0.0);
                arrived = arriveFromTheNether(helper, player, portal, feet, t0 + 5);
                helper.assertTrue(arrived.equals(feet), "arrived with the feet " + height + " from the floor, the "
                        + "player was moved from " + feet + " to " + arrived);
            }
            arrived = arriveFromTheNether(helper, player, inTheFloor, inTheFloor, t0 + 5);
            helper.assertTrue(arrived.equals(inTheFloor), "a change of dimension at the coordinates of the tick before "
                    + "moved the player from " + inTheFloor + " to " + arrived);
            player.setGameMode(GameType.SPECTATOR);
            arrived = arriveFromTheNether(helper, player, portal, inTheFloor, t0 + 5);
            player.setGameMode(GameType.SURVIVAL);
            helper.assertTrue(arrived.equals(inTheFloor), "a spectator inside the floor was moved from " + inTheFloor
                    + " to " + arrived);

            for (BlockPos ceiling : BlockPos.betweenClosed(new BlockPos(2, 6, 2), new BlockPos(4, 7, 4))) {
                helper.setBlock(ceiling, Blocks.AIR);
            }
            arrived = arriveFromTheNether(helper, player, portal, inTheFloor, t0 + 5);
            Pose lifted = player.getPose();
            player.doTick();
            helper.assertTrue(arrived.distanceTo(floor) < 1e-6 && lifted == Pose.SWIMMING
                    && player.getPose() == Pose.STANDING && player.position().distanceTo(floor) < 1e-6,
                    "under the open sky the heavy was lifted to " + arrived + " in " + lifted
                            + " and after the game's tick he is at " + player.position() + ": " + size(player)
                            + ", expected standing on the floor at " + floor);
        } finally {
            cleanUp(player);
        }
        helper.succeed();
    }

    /**
     * Chi arriva da un'altra dimensione con i piedi sul pavimento, a 0,3 da una colonna alta due, resta sul pavimento e
     * non ci sale sopra (design exoframe pesante §12.14): il riquadro a carponi, largo 0,8, la tocca, e il posto libero
     * piu' vicino e' 0,1 piu' in la' ({@link #assertArrivesAside}). Sopra c'e' il cielo, e il tick del gioco lo rimette
     * in piedi li' accanto.
     */
    private static void arrivalBesideAColumnStaysOnTheFloor(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        try {
            stones(helper, new BlockPos(2, 0, 2), new BlockPos(4, 0, 4)); // il pavimento
            stones(helper, new BlockPos(2, 1, 3), new BlockPos(2, 2, 3)); // la colonna, fino a x 3
            assertArrivesAside(helper, player, new Vec3(3.3, 1.0, 3.5), Pose.STANDING);
        } finally {
            cleanUp(player);
        }
        helper.succeed();
    }

    /**
     * Lo stesso contro il muro di una stanza alta due, con il soffitto spesso un blocco (design exoframe pesante
     * §12.14): si resta dentro, sul pavimento e 0,1 piu' in la' ({@link #assertArrivesAside}), e non ci si ritrova sul
     * tetto. In una stanza alta due le due corporature stanno solo a carponi: il tick del gioco le lascia cosi', con
     * gli occhi sotto il soffitto.
     */
    private static void arrivalAgainstTheWallOfALowRoomStaysInside(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        try {
            stones(helper, new BlockPos(2, 0, 2), new BlockPos(4, 0, 4)); // il pavimento
            stones(helper, new BlockPos(2, 1, 2), new BlockPos(2, 2, 4)); // il muro, fino a x 3
            stones(helper, new BlockPos(2, 3, 2), new BlockPos(4, 3, 4)); // il soffitto
            assertArrivesAside(helper, player, new Vec3(3.3, 1.0, 3.5), Pose.SWIMMING);
        } finally {
            cleanUp(player);
        }
        helper.succeed();
    }

    /**
     * Con le due corporature: chi arriva dal Nether in piedi, con i piedi in {@code relativeFeet} (relativo alla
     * struttura) e un ostacolo a 0,3 verso le x minori, finisce 0,1 piu' in la' alla stessa altezza, gia' a carponi e
     * con gli occhi fuori dai blocchi. Lo spostamento non e' cammino: i quattro tick dopo, da fermo, consumano come
     * sempre (con i due del viaggio 600 millesimi di RE con il telaio di oggi e 1800 con il pesante; quattro tick di
     * cammino al loro posto ne farebbero 1800 e 5400). Il tick del gioco non lo sposta, gli da' la posa {@code after}
     * e gli lascia gli occhi fuori dai blocchi.
     */
    private static void assertArrivesAside(GameTestHelper helper, ServerPlayer player, Vec3 relativeFeet,
            Pose after) {
        long t0 = now(helper);
        Vec3 feet = helper.absoluteVec(relativeFeet);
        Vec3 aside = feet.add(0.1, 0.0, 0.0);
        for (FrameBuild build : FrameBuild.values()) {
            DebugWear.wear(player, build, sixScrapPieces());
            SuitSize.tick(player);
            player.setPose(Pose.STANDING);
            int charge = stored(player);
            Vec3 arrived = arriveFromTheNether(helper, player, feet.add(4.0, 0.0, 0.0), feet, t0);
            helper.assertTrue(arrived.distanceTo(aside) < 1e-6, build + " arrived with the feet on the floor at " + feet
                    + ", 0.3 from an obstacle: the player is at " + arrived + ", expected " + aside);
            helper.assertTrue(player.getPose() == Pose.SWIMMING && !player.isInWall(), build + " as soon as he is "
                    + "moved aside is not crawling with his eyes out of the blocks: " + size(player) + ", in a wall "
                    + player.isInWall());
            for (int i = 2; i < 2 + ActivityRule.WINDOW; i++) {
                SuitTick.tick(player, t0 + i);
            }
            int drained = charge - stored(player);
            helper.assertTrue(drained == (build == FrameBuild.HEAVY ? 1 : 0), build + " drained " + drained
                    + " RE standing still where he arrived: the move aside was counted as walking");
            player.doTick();
            helper.assertTrue(player.position().distanceTo(aside) < 1e-6 && player.getPose() == after
                    && !player.isInWall(), build + " after the game's tick is at " + player.position() + ": "
                            + size(player) + ", in a wall " + player.isInWall() + ", expected " + after + " at "
                            + aside);
        }
    }

    /** Pietre in tutti i blocchi fra i due angoli compresi, relativi alla struttura. */
    private static void stones(GameTestHelper helper, BlockPos from, BlockPos to) {
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            helper.setBlock(pos, Blocks.STONE);
        }
    }

    /**
     * Un viaggio da {@code from} a {@code feet} ({@link #returnFromTheNether}) e il tick della mod che vede la
     * dimensione cambiata. Da' dove sta il giocatore alla fine.
     */
    private static Vec3 arriveFromTheNether(GameTestHelper helper, ServerPlayer player, Vec3 from, Vec3 feet,
            long now) {
        returnFromTheNether(helper, player, from, feet, now);
        SuitTick.tick(player, now + 1);
        return player.position();
    }

    /**
     * Un viaggio fino a {@code feet} senza il tick che lo vede, tutto nello stesso tick del server: un tick della mod
     * nel Nether, in {@code from}, e il ritorno. Chi passa da un portale ha a quel tick altre coordinate: con quelle
     * d'arrivo la mod non lo guarderebbe nemmeno. Il livello non vede mai il giocatore nell'altra dimensione, e il
     * Nether del server di test li' non ha blocchi caricati.
     */
    private static void returnFromTheNether(GameTestHelper helper, ServerPlayer player, Vec3 from, Vec3 feet,
            long now) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "no nether on the test server");
        player.moveTo(from.x, from.y, from.z, 0f, 0f);
        try {
            player.setServerLevel(nether);
            SuitTick.tick(player, now);
        } finally {
            player.setServerLevel(helper.getLevel());
        }
        helper.assertTrue(player.position().equals(from), "premise: the tick in the Nether moved the player from "
                + from + " to " + player.position());
        player.moveTo(feet.x, feet.y, feet.z, 0f, 0f);
    }

    /**
     * Da dentro il suo riquadro un telaio si smonta tutto anche con l'inventario pieno tranne la mano (design exoframe
     * pesante §12.14): cio' che esce va a terra, e la mano resta vuota fino al telaio. Con un pezzo in mano il clic
     * dopo lo rimonterebbe, e con uno d'armatura non farebbe nulla. Con le due corporature, con un'armatura custodita e
     * senza, tenendo premuto il tasto e a clic brevi, che durano piu' dei due secondi dopo cui il gioco raccoglie un
     * oggetto lanciato ({@link #assertComesApartSparingTheHand}). Cio' che cade cosi' il gioco lo raccoglie dopo dieci
     * secondi, ne' prima ne' dopo ({@link #assertPickedUpAfter}).
     */
    private static void unmountFromInsideSparesTheHand(GameTestHelper helper) {
        ServerPlayer player = crouchingWhereTheFrameGoes(helper);
        try {
            for (FrameBuild build : FrameBuild.values()) {
                for (int pace : new int[] {HELD_BUTTON, SHORT_CLICKS}) {
                    assertComesApartSparingTheHand(helper, player, build, true, List.of(), pace);
                    assertComesApartSparingTheHand(helper, player, build, false, List.of(), pace);
                }
                assertPickedUpAfter(helper, player, build, true);
            }
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Lo stesso con tre posti liberi oltre la mano, uno prima di lei e due dopo: i primi tre oggetti vanno li' e gli
     * altri a terra. E un oggetto che ha gia' una pila uguale con spazio va su quella, anche con la sola mano libera
     * ({@link #assertJoinsItsPile}).
     */
    private static void unmountFromInsideFillsTheOtherSlotsFirst(GameTestHelper helper) {
        ServerPlayer player = crouchingWhereTheFrameGoes(helper);
        List<Integer> free = List.of(2, 14, 26);
        try {
            for (FrameBuild build : FrameBuild.values()) {
                assertComesApartSparingTheHand(helper, player, build, true, free, HELD_BUTTON);
                assertComesApartSparingTheHand(helper, player, build, false, free, HELD_BUTTON);
                assertJoinsItsPile(helper, player, build);
            }
        } finally {
            cleanUp(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Da fuori del riquadro, e dalla stazione dovunque stiano gli occhi, la mano e' ancora l'ultimo posto (design
     * exoframe pesante §12.14): se e' l'unico libero cio' che si smonta finisce li' e non a terra. Con le due
     * corporature, su un telaio con il busto e la cella sopra una stazione: accovacciato li' accanto il giocatore li
     * toglie con due clic a mano; poi, in piedi sulla stazione con gli occhi nel riquadro di un telaio uguale, con i
     * pulsanti 17 e 22. E cio' che cade da fuori si raccoglie presto come prima ({@link #assertPickedUpAfter}).
     */
    private static void outsideAndStationStillUseTheHand(GameTestHelper helper) {
        ServerPlayer player = player(helper, OTHER_STAND);
        MinecraftServer server = helper.getLevel().getServer();
        fillInventory(player, List.of());
        BlockPos side = placeStation(helper, ITEM_STONE, Direction.NORTH);
        try {
            for (FrameBuild build : FrameBuild.values()) {
                String when = build + " by hand from outside";
                ExoframeEntity byHand = frameOnStation(helper,
                        charged(withPieces(player, build, PieceSlot.TORSO)), ITEM_STONE);
                standFacingNorth(helper, player, OTHER_STAND);
                player.setShiftKeyDown(true);
                helper.assertTrue(!eyesInside(player, byHand, build),
                        when + ": premise: the eyes are inside the frame");
                double middle = (build.legsTop() + build.headBottom()) / 2.0;
                Runnable click = () -> click(byHand, player, 0.0, middle, 0.0);
                assertFillsTheHand(helper, player, click, ModItems.SCRAP_TORSO.get(), when);
                assertFillsTheHand(helper, player, click, ModItems.REDSTONE_CELL.get(), when);
                removeFrame(server, byHand);
                assertPickedUpAfter(helper, player, build, false);

                when = build + " with the station's buttons from inside";
                ExoframeEntity byButton = frameOnStation(helper,
                        charged(withPieces(player, build, PieceSlot.TORSO)), ITEM_STONE);
                standFacingNorth(helper, player, Vec3.atBottomCenterOf(ITEM_STONE.above()));
                player.setShiftKeyDown(false);
                helper.assertTrue(eyesInside(player, byButton, build),
                        when + ": premise: the eyes are out of the frame");
                assertFillsTheHand(helper, player, () -> pressStation(helper, player, 17),
                        ModItems.SCRAP_TORSO.get(), when);
                assertFillsTheHand(helper, player, () -> pressStation(helper, player, 22),
                        ModItems.REDSTONE_CELL.get(), when);
                removeFrame(server, byButton);
            }
        } finally {
            player.closeContainer();
            cleanUp(player);
            removeFramesAndDrops(helper);
            helper.setBlock(ITEM_STONE, Blocks.AIR); // prima la principale: la laterale sparisce senza bottino
            helper.setBlock(side, Blocks.AIR);
        }
        helper.succeed();
    }

    /**
     * Un giocatore in sopravvivenza, a piedi e accovacciato in {@link #STAND}, su una pietra: ha gli occhi nel riquadro
     * di ogni telaio piazzato li'.
     */
    private static ServerPlayer crouchingWhereTheFrameGoes(GameTestHelper helper) {
        helper.setBlock(BlockPos.containing(STAND).below(), Blocks.STONE);
        ServerPlayer player = player(helper, STAND);
        player.setShiftKeyDown(true);
        player.setPose(Pose.CROUCHING);
        return player;
    }

    /**
     * Un telaio intero attorno al giocatore, con la cella e, se {@code armored}, con quattro pezzi d'armatura
     * custoditi, si smonta con un clic ogni {@code pace} tick nel punto degli occhi, dove li manda il client; in mezzo
     * il gioco raccoglie cio' che puo' ({@link #passTicks}). Nell'inventario sono liberi la mano e i posti
     * {@code free}. Dopo ogni clic tranne l'ultimo la mano e' vuota, e cio' che e' uscito finora (il primo clic da'
     * l'armatura, tutta insieme) sta nei posti liberi finche' ce n'e', e il resto a terra. L'ultimo, il nono, l'ottavo
     * senza l'armatura, da' il telaio, in mano. Alla fine ogni oggetto c'e' una volta sola con i suoi dati, quelli a
     * terra fermi ai piedi, e nella struttura non resta nulla.
     */
    private static void assertComesApartSparingTheHand(GameTestHelper helper, ServerPlayer player, FrameBuild build,
            boolean armored, List<Integer> free, int pace) {
        String when = build + (armored ? " with stowed armor, " : ", ") + free.size()
                + " free slots besides the hand, a click every " + pace + " ticks";
        List<StowedStack> armor = !armored ? List.of() : List.of(
                new StowedStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)),
                new StowedStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE)),
                new StowedStack(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS)),
                new StowedStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS)));
        FrameState state = scrapState(player, 3_000, build);
        List<ItemStack> missing = new ArrayList<>(List.of(cell(3_000)));
        armor.forEach(entry -> missing.add(entry.stack().copy()));
        state.pieces().forEach((slot, piece) -> {
            piece.damage(10 + slot.ordinal()); // una durata per pezzo: ogni oggetto e' unico
            missing.add(FrameInteractions.pieceStack(state, slot));
        });
        ExoframeEntity frame = placeFrameHolding(helper, player, state, armor);
        fillInventory(player, free);
        List<ItemStack> items = player.getInventory().items;
        helper.assertTrue(eyesInside(player, frame, build), when + ": premise: the eyes are out of the frame");

        int last = armored ? 9 : 8;
        for (int i = 1; i < last; i++) {
            clickAtTheEyes(frame, player);
            int out = armored ? i + 3 : i;
            long kept = free.stream().filter(slot -> !items.get(slot).isEmpty()).count();
            int dropped = itemsIn(helper).size();
            helper.assertTrue(player.getMainHandItem().isEmpty() && kept == Math.min(out, free.size())
                    && kept + dropped == out, when + ": after click " + i + " the hand holds "
                            + player.getMainHandItem() + ", " + kept + " items are in the free slots and " + dropped
                            + " on the ground, expected an empty hand and " + out + " items, the slots first");
            passTicks(helper, player, pace);
        }
        clickAtTheEyes(frame, player);
        helper.assertTrue(player.getMainHandItem().is(ModItems.frameItem(build).get()) && frame.isRemoved()
                && Compat.frameState().placed(helper.getLevel().getServer(), frame.frameId()).isEmpty(),
                when + ": after click " + last + " the hand holds " + player.getMainHandItem() + " and the frame has "
                        + state.pieces().keySet() + " and the cell " + state.cell()
                        + ", expected the frame itself in the hand");

        List<ItemStack> extra = new ArrayList<>();
        free.forEach(slot -> extra.add(items.get(slot)));
        for (ItemEntity drop : itemsIn(helper)) {
            helper.assertTrue(drop.position().distanceTo(player.position()) < 1e-6, when + ": " + drop.getItem()
                    + " is not lying at the feet: " + drop.position() + ", feet " + player.position());
            extra.add(drop.getItem());
        }
        extra.removeIf(stack -> missing.removeIf(expected -> ItemStack.matches(expected, stack)));
        helper.assertTrue(missing.isEmpty() && extra.isEmpty(), when + ": of what the frame had " + missing
                + " is missing, and there is also " + extra);
        helper.assertTrue(countInMainInventory(player, Items.DIRT) == (items.size() - 1 - free.size()) * 64,
                when + ": the other slots changed: " + countInMainInventory(player, Items.DIRT) + " dirt");
        removeFramesAndDrops(helper);
    }

    /**
     * Con la sola mano libera e cinque zucche intagliate in un posto dell'inventario, un clic da dentro un telaio che
     * ne custodisce una per la testa la mette con le altre: la mano resta vuota, e a terra non cade nulla.
     */
    private static void assertJoinsItsPile(GameTestHelper helper, ServerPlayer player, FrameBuild build) {
        ExoframeEntity frame = placeFrameHolding(helper, player, ownedBy(player, build),
                List.of(new StowedStack(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN))));
        fillInventory(player, List.of());
        player.getInventory().setItem(20, new ItemStack(Items.CARVED_PUMPKIN, 5));
        clickAtTheEyes(frame, player);
        helper.assertTrue(player.getMainHandItem().isEmpty() && itemsIn(helper).isEmpty()
                && player.getInventory().getItem(20).getCount() == 6, build + ": with a pile of five pumpkins the "
                        + "stowed one left " + player.getInventory().getItem(20) + ", the hand with "
                        + player.getMainHandItem() + " and " + itemsIn(helper).size()
                        + " items on the ground, expected a pile of six, an empty hand and none");
        removeFramesAndDrops(helper);
    }

    /**
     * Un telaio con lo stato dato, piazzato in {@link #STAND}, che custodisce {@code armor} (anche nulla), come dopo
     * una morte: il giocatore entra dal registro, stiva ed esce; poi l'entita', del tipo della corporatura.
     */
    private static ExoframeEntity placeFrameHolding(GameTestHelper helper, ServerPlayer player, FrameState state,
            List<StowedStack> armor) {
        ServerLevel level = helper.getLevel();
        FrameStateAccess frames = Compat.frameState();
        Vec3 feet = helper.absoluteVec(STAND);
        UUID frameId = frames.place(level, state, feet, 0f);
        helper.assertTrue(frameId != null && frames.enter(player, frameId), "place or enter refused");
        frames.stow(player, armor);
        helper.assertTrue(frames.exit(player, level, feet, 0f).isPresent(), "exit refused");
        return spawnFrame(level, frameId, feet, 0f, state.build());
    }

    /**
     * L'inventario principale del giocatore pieno di terra, tranne i posti {@code free} e la mano, che sta a meta'
     * della barra: un posto libero puo' venire anche prima di lei.
     */
    private static void fillInventory(ServerPlayer player, List<Integer> free) {
        Inventory inventory = player.getInventory();
        inventory.selected = 4;
        for (int slot = 0; slot < inventory.items.size(); slot++) {
            inventory.setItem(slot, slot == inventory.selected || free.contains(slot) ? ItemStack.EMPTY
                    : new ItemStack(Items.DIRT, 64));
        }
    }

    /** Vero se gli occhi del giocatore stanno nel riquadro in piedi del telaio, della corporatura data. */
    private static boolean eyesInside(ServerPlayer player, ExoframeEntity frame, FrameBuild build) {
        return SuitSize.standingBox(build, frame.position()).contains(player.getEyePosition());
    }

    /** Un clic a mano sul telaio nel punto degli occhi del giocatore, dove lo manda il client di chi ci sta dentro. */
    private static void clickAtTheEyes(ExoframeEntity frame, ServerPlayer player) {
        Vec3 hit = player.getEyePosition().subtract(frame.position());
        click(frame, player, hit.x, hit.y, hit.z);
    }

    /**
     * Passano {@code ticks} tick, dati a mano nell'ordine del gioco: gli oggetti a terra, e poi il giocatore, che
     * raccoglie quelli il cui ritardo di raccolta e' finito.
     */
    private static void passTicks(GameTestHelper helper, ServerPlayer player, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            itemsIn(helper).forEach(Entity::tick);
            player.doTick();
        }
    }

    /**
     * Il giocatore apre la stazione in {@link #ITEM_STONE} e preme il pulsante. Un menu per pulsante: ognuno fa una
     * sola azione che scrive per tick.
     */
    private static void pressStation(GameTestHelper helper, ServerPlayer player, int button) {
        pressButton(player, openStation(helper, player, ITEM_STONE).containerId, button);
    }

    /**
     * {@code take} toglie al telaio un {@code item}, che finisce nella mano, vuota e unico posto libero, e non a terra.
     * Poi la mano torna vuota.
     */
    private static void assertFillsTheHand(GameTestHelper helper, ServerPlayer player, Runnable take, Item item,
            String when) {
        take.run();
        ItemStack held = player.getMainHandItem();
        helper.assertTrue(held.is(item) && itemsIn(helper).isEmpty(), when + ": the hand holds " + held + " and "
                + itemsIn(helper).size() + " items are on the ground, expected " + item + " in the hand and none");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    /**
     * Cio' che un clic a mano lascia a terra il gioco lo raccoglie, ne' prima ne' dopo, al quarantesimo tick se il clic
     * viene da fuori del riquadro, come un oggetto lanciato, e al duecentesimo se viene da dentro ({@code inside}). Con
     * la sola mano libera, un clic su un telaio che custodisce un elmo e degli stivali lascia a terra gli stivali (da
     * dentro anche l'elmo, che da fuori finisce in mano); poi, a mano vuota, il gioco prova a raccoglierli a ogni tick.
     */
    private static void assertPickedUpAfter(GameTestHelper helper, ServerPlayer player, FrameBuild build,
            boolean inside) {
        int expected = inside ? 200 : 40;
        String when = build + " with a click from " + (inside ? "inside" : "outside");
        fillInventory(player, List.of());
        ExoframeEntity frame = placeFrameHolding(helper, player, ownedBy(player, build),
                List.of(new StowedStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET)),
                        new StowedStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS))));
        helper.assertTrue(eyesInside(player, frame, build) == inside,
                when + ": premise: the eyes are on the other side of the frame's box");
        click(frame, player, 0.0, 1.0, 0.0);
        ItemEntity boots = assertDroppedAtFeet(helper, player, Items.IRON_BOOTS);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        int ticks = 0;
        while (player.getMainHandItem().isEmpty() && ticks < 300) {
            ticks++;
            boots.tick();
            boots.playerTouch(player);
        }
        helper.assertTrue(ticks == expected && player.getMainHandItem().is(Items.IRON_BOOTS), when + ": after " + ticks
                + " ticks the hand holds " + player.getMainHandItem() + ", expected the dropped boots after exactly "
                + expected);
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        removeFramesAndDrops(helper);
    }

    /**
     * La portata segue la corporatura (design exoframe pesante §3.4), cambiandola piu' volte con il comando di debug:
     * {@code debug wear heavy scrap}, {@code debug wear scrap}, di nuovo {@code debug wear heavy scrap}, ciascuno con
     * un tick dell'energia a mano ({@link SuitTick#tick}, che mette gli attributi), poi {@code debug wear off}. La
     * portata letta dagli attributi ({@code FrameAttributes.reach}) e' 5,75 sui blocchi e 4,5 sulle entita' con il
     * pesante, 4,5 e 3,0 con il telaio di oggi e senza telaio: nessun modificatore della portata resta. Su Fabric
     * 1.20.1, che non ha attributi della portata (li' la portano i mixin, con la regola di
     * {@code frame/SuitReach}), e' vuota in ogni passo.
     * Prima del pesante, con il telaio di oggi e dopo averlo tolto, su Forge 1.20.1 il giocatore non ha istanze degli
     * attributi della portata di Forge ({@link #assertNoForgeReachInstances}); dopo un pesante le due istanze restano,
     * senza modificatori, e per questo il controllo viene prima.
     * L'operatore finto in sopravvivenza ha {@code isCreative()} che segue la modalita' di gioco: con un altro
     * giocatore finto, che dice sempre di essere in creativa, il tick del giocatore di 1.21.1 aggiungerebbe alla
     * portata i modificatori della creativa.
     */
    private static void reachModifiersFollowTheBuild(GameTestHelper helper) {
        ServerPlayer player = Compat.gameTests().operatorPlayer(helper);
        player.setGameMode(GameType.SURVIVAL);
        standFacingNorth(helper, player, STAND);
        boolean noReachAttributes = "fabric".equals(Compat.platform().loaderName())
                && SharedConstants.getCurrentVersion().getName().startsWith("1.20");
        boolean forgeReachAttributes = "forge".equals(Compat.platform().loaderName())
                && SharedConstants.getCurrentVersion().getName().startsWith("1.20");
        long t0 = now(helper);
        try {
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear scrap") == 1,
                    "debug wear scrap failed before the heavy");
            SuitTick.tick(player, t0);
            assertNoForgeReachInstances(helper, player, forgeReachAttributes, "wearing today's frame before the heavy");
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear off") == 4,
                    "debug wear off did not remove the four placeholders of today's frame");
            assertNoForgeReachInstances(helper, player, forgeReachAttributes, "after debug wear off of today's frame");

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear heavy scrap") == 1,
                    "debug wear heavy scrap failed");
            SuitTick.tick(player, t0 + 1);
            assertReach(helper, player, noReachAttributes, 5.75, 4.5, "wearing the heavy");

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear scrap") == 1, "debug wear scrap failed");
            SuitTick.tick(player, t0 + 2);
            assertReach(helper, player, noReachAttributes, 4.5, 3.0, "wearing today's frame after the heavy");

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear heavy scrap") == 1,
                    "debug wear heavy scrap failed after today's frame");
            SuitTick.tick(player, t0 + 3);
            assertReach(helper, player, noReachAttributes, 5.75, 4.5, "wearing the heavy again");

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear off") == 4,
                    "debug wear off did not remove the four placeholders");
            assertReach(helper, player, noReachAttributes, 4.5, 3.0, "after debug wear off");
        } finally {
            cleanUp(player);
        }
        helper.succeed();
    }

    /**
     * La portata letta dagli attributi: vuota dove non ci sono attributi della portata (Fabric 1.20.1), altrimenti
     * {@code block} sui blocchi ed {@code entity} sulle entita'.
     */
    private static void assertReach(GameTestHelper helper, ServerPlayer player, boolean noReachAttributes, double block,
            double entity, String when) {
        Optional<FrameAttributes.Reach> reach = Compat.attributes().reach(player);
        if (noReachAttributes) {
            helper.assertTrue(reach.isEmpty(), when + ": reach read on Fabric 1.20.1, which has no reach attributes: "
                    + reach);
            return;
        }
        helper.assertTrue(reach.isPresent() && Math.abs(reach.get().block() - block) < 1e-9
                && Math.abs(reach.get().entity() - entity) < 1e-9,
                when + ": reach " + reach + ", expected " + block + " on blocks and " + entity + " on entities");
    }

    /**
     * Su Forge 1.20.1, dove la portata e' un attributo di Forge, il giocatore non ha istanze di
     * {@code forge:block_reach} ne' di {@code forge:entity_reach} fra quelle che il gioco sincronizza: un'istanza nasce
     * quando qualcuno la chiede, e una in piu' andrebbe al client e nel salvataggio del giocatore, contro gli attributi
     * di oggi (design exoframe pesante §2.6). Altrove non controlla nulla.
     */
    private static void assertNoForgeReachInstances(GameTestHelper helper, ServerPlayer player,
            boolean forgeReachAttributes, String when) {
        if (!forgeReachAttributes) {
            return;
        }
        List<String> ids = player.getAttributes().getSyncableAttributes().stream()
                .map(HeavyFrameGameTests::attributeId).toList();
        helper.assertTrue(!ids.contains("forge:block_reach") && !ids.contains("forge:entity_reach"),
                when + ": today's frame created reach attribute instances: " + ids);
    }

    /**
     * L'id dell'attributo di un'istanza: l'attributo e' un {@code Attribute} su 1.20.1 e un {@code Holder} su 1.21.1, e
     * i test non hanno direttive.
     */
    private static String attributeId(AttributeInstance instance) {
        Object attribute = instance.getAttribute();
        if (attribute instanceof Holder<?> holder) {
            return holder.unwrapKey().map(key -> key.location().toString()).orElse("");
        }
        return String.valueOf(BuiltInRegistries.ATTRIBUTE.getKey((Attribute) attribute));
    }

    /**
     * Gli oggetti che non usano il blocco mirato e rifanno un raggio loro dagli occhi ({@code getPlayerPOVHitResult})
     * arrivano lontano come la mira (design exoframe pesante §14.15), nei tre casi di {@link #useOnTheFloor}: un
     * secchio d'acqua, poi una barca di quercia, usati come li usa il server quando arriva il clic senza un blocco.
     * Dove si arriva, l'acqua sta nella cella sopra il blocco mirato e in nessun'altra, e nasce una barca sola, a meno
     * di un quarto di blocco dal punto; dove non si arriva, niente acqua, niente barca, e l'oggetto resta in mano.
     */
    private static void itemsWithTheirOwnRayReachAsFarAsTheAim(GameTestHelper helper) {
        useOnTheFloor(helper, (player, target, when) -> {
            assertBucketPours(helper, player, target, when);
            assertBoatIsPlaced(helper, player, target, when);
        });
        helper.succeed();
    }

    /**
     * Il pennello, che ha un raggio suo ({@code BrushItem.calculateHitResult}), arriva lontano come la mira (design
     * exoframe pesante §14.15), nei tre casi di {@link #useOnTheFloor}: usato sul blocco del punto, mette il giocatore
     * a spazzolare solo dove si arriva. Fra un caso e l'altro il giocatore smette di usarlo.
     */
    private static void brushReachesAsFarAsTheAim(GameTestHelper helper) {
        useOnTheFloor(helper, (player, target, when) -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH));
            BlockHitResult aimed = new BlockHitResult(helper.absoluteVec(target.point()), Direction.UP,
                    helper.absolutePos(target.block()), false);
            InteractionResult result = player.getMainHandItem().useOn(new UseOnContext(player,
                    InteractionHand.MAIN_HAND, aimed));
            helper.assertTrue(player.isUsingItem() == target.reached(), when + ": a brush used on " + target
                    + ", brushing: " + player.isUsingItem() + "; game's result " + result);
            player.stopUsingItem();
        });
        helper.succeed();
    }

    /**
     * Prova un uso su tre punti del pavimento, con i piedi in {@link #STAND} e lo sguardo portato sul punto: il pesante
     * a 5,56 blocchi dagli occhi, dove deve arrivare, e a 6,50, dove no; il telaio di oggi a 5,50, dove no. L'operatore
     * finto e' in sopravvivenza, e un tick dell'energia a mano mette gli attributi della portata, dove ci sono, come in
     * {@link #reachModifiersFollowTheBuild}. Il pavimento e' una pietra sotto ogni punto: la struttura non ne ha uno.
     * Alla fine, anche se un caso fallisce, toglie nello stesso tick l'acqua, le barche e le pietre.
     */
    private static void useOnTheFloor(GameTestHelper helper, FloorUse use) {
        ServerPlayer player = Compat.gameTests().operatorPlayer(helper);
        player.setGameMode(GameType.SURVIVAL);
        standFacingNorth(helper, player, STAND);
        long t0 = now(helper);
        try {
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear heavy scrap") == 1,
                    "debug wear heavy scrap failed");
            SuitTick.tick(player, t0);
            useAt(helper, player, HEAVY_WITHIN, "wearing the heavy", use);
            useAt(helper, player, HEAVY_BEYOND, "wearing the heavy", use);

            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear scrap") == 1, "debug wear scrap failed");
            SuitTick.tick(player, t0 + 1);
            useAt(helper, player, TODAY_BEYOND, "wearing today's frame", use);
        } finally {
            emptyWater(helper);
            boats(helper).forEach(Entity::discard);
            for (FloorTarget target : List.of(HEAVY_WITHIN, HEAVY_BEYOND, TODAY_BEYOND)) {
                helper.setBlock(target.block(), Blocks.AIR);
            }
            player.stopUsingItem();
            cleanUp(player);
        }
    }

    /** Un caso di {@link #useOnTheFloor}: la pietra, lo sguardo sul punto, la distanza dagli occhi, l'uso. */
    private static void useAt(GameTestHelper helper, ServerPlayer player, FloorTarget target, String when,
            FloorUse use) {
        helper.setBlock(target.block(), Blocks.STONE);
        Vec3 point = helper.absoluteVec(target.point());
        player.lookAt(EntityAnchorArgument.Anchor.EYES, point);
        double fromTheEyes = player.getEyePosition().distanceTo(point);
        helper.assertTrue(Math.abs(fromTheEyes - target.fromTheEyes()) < 0.01,
                when + ": premise: " + target + " is " + fromTheEyes + " from the eyes");
        use.on(player, target, when);
    }

    /**
     * Un secchio d'acqua usato con lo sguardo sul punto: l'acqua sta nella sola cella sopra il blocco mirato, oppure da
     * nessuna parte e il secchio in mano e' ancora pieno. Poi toglie l'acqua, che cosi' non fa in tempo a scorrere.
     */
    private static void assertBucketPours(GameTestHelper helper, ServerPlayer player, FloorTarget target,
            String when) {
        InteractionResult result = useMainHand(helper, player, Items.WATER_BUCKET);
        List<BlockPos> water = waterCells(helper);
        List<BlockPos> expected = target.reached() ? List.of(target.block().above()) : List.of();
        helper.assertTrue(water.equals(expected), when + ": a water bucket used on " + target + " left water in "
                + water + ", expected " + expected + "; game's result " + result);
        helper.assertTrue(target.reached() || player.getMainHandItem().is(Items.WATER_BUCKET), when
                + ": the bucket used on " + target + " poured nothing and became " + player.getMainHandItem());
        emptyWater(helper);
    }

    /**
     * Una barca di quercia usata con lo sguardo sul punto: nasce una barca sola, a meno di un quarto di blocco dal
     * punto, oppure nessuna e l'oggetto e' ancora in mano. Poi toglie la barca.
     */
    private static void assertBoatIsPlaced(GameTestHelper helper, ServerPlayer player, FloorTarget target,
            String when) {
        InteractionResult result = useMainHand(helper, player, Items.OAK_BOAT);
        Vec3 point = helper.absoluteVec(target.point());
        List<Vec3> spots = boats(helper).stream().map(Entity::position).toList();
        boolean asExpected = target.reached() ? spots.size() == 1 && spots.get(0).distanceTo(point) < 0.25
                : spots.isEmpty();
        helper.assertTrue(asExpected, when + ": a boat used on " + target + ", in the world at " + point
                + ", left boats at " + spots + "; game's result " + result);
        helper.assertTrue(target.reached() || player.getMainHandItem().is(Items.OAK_BOAT), when
                + ": the boat used on " + target + " was not placed and became " + player.getMainHandItem());
        boats(helper).forEach(Entity::discard);
    }

    /**
     * Mette l'oggetto nella mano principale e lo usa come lo usa il server quando il clic del client arriva senza un
     * blocco ({@code ServerPlayerGameMode.useItem}): dove si arriva lo decide il raggio dell'oggetto.
     */
    private static InteractionResult useMainHand(GameTestHelper helper, ServerPlayer player, Item item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        return player.gameMode.useItem(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND);
    }

    /** Le celle della struttura con dell'acqua, relative, dallo strato del suo pavimento in su. */
    private static List<BlockPos> waterCells(GameTestHelper helper) {
        BlockPos last = new BlockPos(STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1);
        return BlockPos.betweenClosedStream(BlockPos.ZERO, last)
                .filter(cell -> helper.getBlockState(cell).getFluidState().is(FluidTags.WATER))
                .map(BlockPos::immutable).toList();
    }

    /** Toglie l'acqua dalla struttura. */
    private static void emptyWater(GameTestHelper helper) {
        waterCells(helper).forEach(cell -> helper.setBlock(cell, Blocks.AIR));
    }

    /** Le barche dentro la struttura. */
    private static List<Boat> boats(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(Boat.class, structureBox(helper));
    }

    /**
     * Un punto del pavimento da guardare con i piedi in {@link #STAND}, in diagonale, perche' il raggio usi tutte e tre
     * le coordinate.
     *
     * @param point il punto, relativo alla struttura, sulla faccia di sopra del suo blocco
     * @param fromTheEyes quanto dista dagli occhi di chi lo guarda
     * @param reached vero se un oggetto con un raggio suo ci deve arrivare
     */
    private record FloorTarget(Vec3 point, double fromTheEyes, boolean reached) {
        /** Il blocco del punto, relativo alla struttura. */
        BlockPos block() {
            return BlockPos.containing(point).below();
        }
    }

    /** Che cosa si prova su un punto del pavimento che il giocatore guarda; {@code when} apre i messaggi. */
    @FunctionalInterface
    private interface FloorUse {
        void on(ServerPlayer player, FloorTarget target, String when);
    }

    /** Un giocatore finto in sopravvivenza, in piedi nel punto relativo alla struttura, rivolto a nord. */
    private static ServerPlayer player(GameTestHelper helper, Vec3 feet) {
        ServerPlayer player = Compat.gameTests().mockServerPlayer(helper);
        player.setGameMode(GameType.SURVIVAL);
        standFacingNorth(helper, player, feet);
        return player;
    }

    /**
     * Dopo il tick della guardia e quello della grandezza: nel petto il torso {@code kept} della corporatura del
     * record, con il riassunto del record; nessun torso {@code removed} da nessuna parte e un solo {@code kept}; la
     * corporatura letta dal petto e' quella del record.
     */
    private static void assertGuarded(GameTestHelper helper, ServerPlayer player, FrameBuild build,
            ResourceLocation kept, ResourceLocation removed) {
        String when = "wearing " + build + " with " + removed + " in the chest, after the guard";
        assertChest(helper, player, kept, when);
        FrameState state = Compat.frameState().get(player).orElse(null);
        helper.assertTrue(state != null && state.build() == build, when + ": record " + state);
        Optional<SuitSummary> summary = Compat.itemData().suitSummary(player.getItemBySlot(EquipmentSlot.CHEST));
        helper.assertTrue(summary.equals(Optional.of(SuitSummary.of(state, RedstoneExoframes.rules()))),
                when + ": summary on the torso " + summary + ", record "
                        + SuitSummary.of(state, RedstoneExoframes.rules()));
        helper.assertTrue(countById(player, removed) == 0 && countById(player, kept) == 1,
                when + ": " + countById(player, removed) + " of " + removed + " and " + countById(player, kept)
                        + " of " + kept + " on the player");
        helper.assertTrue(SuitSize.build(player).equals(Optional.of(build)),
                when + ": build read from the chest " + SuitSize.build(player));
    }

    /**
     * La voce {@code key} della sezione del registro, come la scrive il salvataggio ({@code saved}, da
     * {@code GameTests.registryContents}) e come la rilegge un secondo {@code DimensionDataStorage} ({@code read}): in
     * tutti e due lo stato ha sei pezzi e la cella e la chiave {@code build} della corporatura data, con l'id per il
     * pesante e assente per il telaio di oggi (design exoframe pesante §2.3); la voce riletta e' uguale a quella
     * salvata.
     */
    private static void assertSavedAndReadBack(GameTestHelper helper, CompoundTag saved, CompoundTag read,
            String section, String key, FrameBuild build, String what) {
        CompoundTag asSaved = saved.getCompound(section).getCompound(key);
        CompoundTag readBack = read.getCompound(section).getCompound(key);
        for (Map.Entry<String, CompoundTag> seen : List.of(Map.entry("as saved", asSaved),
                Map.entry("read back", readBack))) {
            String where = what + " " + seen.getKey();
            CompoundTag state = seen.getValue().getCompound(NbtKeys.STATE);
            helper.assertTrue(state.getCompound(NbtKeys.PIECES).size() == PieceSlot.values().length
                    && state.contains(NbtKeys.CELL), where + " lacks its six pieces or its cell: " + seen.getValue());
            boolean written = build == FrameBuild.STANDARD ? !state.contains(NbtKeys.BUILD)
                    : build.id().equals(state.getString(NbtKeys.BUILD));
            helper.assertTrue(written, where + " has build " + state.get(NbtKeys.BUILD) + ", expected "
                    + (build == FrameBuild.STANDARD ? "no build key" : build.id()));
        }
        helper.assertTrue(readBack.equals(asSaved), what + " read back differs from the entry as saved: " + readBack
                + ", as saved " + asSaved);
    }

    /**
     * Dopo le due verifiche del riallineamento: l'entita' con l'identita' del record e' una nuova (non {@code wrong}),
     * del tipo {@code type} della corporatura del record, nel punto e con l'orientamento del record, l'unica con
     * quell'identita' attorno al punto; il record e' ancora piazzato li', con la sua corporatura. Poi il primo tick
     * dell'entita' nuova, dato qui: del tipo giusto, resta nel livello.
     */
    private static void assertReplaced(GameTestHelper helper, UUID frameId, FrameBuild build, ResourceLocation type,
            Vec3 feet, float yaw, ExoframeEntity wrong) {
        ServerLevel level = helper.getLevel();
        String what = "the " + build + " record";
        Entity back = level.getEntity(frameId);
        helper.assertTrue(back instanceof ExoframeEntity && back != wrong,
                what + " has no new entity after two realign checks: " + back);
        helper.assertTrue(typeId(back).equals(type), what + " came back as a " + typeId(back) + ", expected " + type);
        helper.assertTrue(back.position().equals(feet) && back.getYRot() == yaw, what + " came back at "
                + back.position() + " yaw " + back.getYRot() + ", expected " + feet + " yaw " + yaw);
        List<ExoframeEntity> copies = level.getEntitiesOfClass(ExoframeEntity.class,
                SuitSize.standingBox(build, feet).inflate(2.0), entity -> entity.getUUID().equals(frameId));
        helper.assertTrue(copies.size() == 1, copies.size() + " entities with the id of " + what + ", expected 1");
        PlacedFrame record = Compat.frameState().placed(level.getServer(), frameId).orElse(null);
        helper.assertTrue(record != null && record.state().build() == build && record.position().equals(feet),
                what + " changed after the realign checks: " + record);
        back.tick();
        helper.assertTrue(!back.isRemoved() && level.getEntity(frameId) == back,
                what + ": the new " + type + " did not stay in the level after its first tick");
    }

    /**
     * Il giocatore, nel pesante {@code frameId}, muore passando dalla morte del gioco ({@code kill}). Prima, nello
     * stesso tick, si leggono lo stato indossato e i piedi; dopo: il giocatore e' morto, non indossa piu' un telaio e
     * non ha segnaposto; il record e' piazzato ai suoi piedi, nella dimensione del test, con lo stesso stato (il
     * pesante, i sei pezzi, la stessa cella) e un solo elmo stivato, uguale a {@code helmet} con il suo danno di 5; la
     * sua entita' e' un {@code heavy_exoframe} nel punto; a terra attorno ai piedi non c'e' nulla.
     */
    private static void assertDeathLeavesAHeavy(GameTestHelper helper, ServerPlayer player, UUID frameId,
            ItemStack helmet, String when) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        FrameStateAccess frames = Compat.frameState();
        FrameState state = frames.get(player).orElse(null);
        helper.assertTrue(state != null && state.build() == FrameBuild.HEAVY
                && state.pieces().keySet().equals(EnumSet.allOf(PieceSlot.class)) && state.cell() != null,
                when + ": premise: the worn frame is not a heavy with six pieces and a cell: " + state);
        EnergyCell cell = state.cell();
        Vec3 feet = player.position();

        player.kill();

        helper.assertTrue(player.isDeadOrDying(), when + ": the player did not die");
        helper.assertTrue(frames.wornFrameId(player).isEmpty() && countPlaceholders(player) == 0,
                when + ": the frame is still worn, or placeholders are left on the player");
        PlacedFrame record = frames.placed(server, frameId).orElse(null);
        helper.assertTrue(record != null && record.state() == state && record.position().equals(feet)
                && record.dimension().equals(level.dimension()) && record.hasStowed()
                && state.build() == FrameBuild.HEAVY && state.pieces().keySet().equals(EnumSet.allOf(PieceSlot.class))
                && state.cell() == cell, when + ": the heavy was not left where the player died with everything"
                        + " inside: " + record + ", feet " + feet);
        Entity view = level.getEntity(frameId);
        helper.assertTrue(view instanceof ExoframeEntity && !view.isRemoved() && view.position().equals(feet)
                && typeId(view).equals(HEAVY_EXOFRAME_TYPE), when + ": the frame left at the feet is "
                        + (view == null ? "missing" : "a " + typeId(view) + " at " + view.position()));
        List<ItemEntity> drops = deathDrops(level, feet);
        helper.assertTrue(drops.isEmpty(), when + ": something fell to the ground: " + drops);
        assertOneStowedHelmet(helper, frames.takeStowedOfPlaced(server, frameId), helmet, when);
    }

    /**
     * L'uso dell'oggetto del pesante e' stato rifiutato e non ha lasciato nulla (design exoframe pesante §6): in mano
     * c'e' ancora un {@code heavy_exoframe}, il giocatore ha avuto in tutto {@code refusals} messaggi
     * {@link ExoframeItem#NO_ROOM}, e nella struttura del test non c'e' nessun telaio piazzato, ne' record ne' entita'.
     */
    private static void assertItemRefused(GameTestHelper helper, ServerPlayer player, int refusals, String when) {
        ItemStack held = player.getMainHandItem();
        helper.assertTrue(itemId(held).equals(HEAVY_EXOFRAME_ITEM) && held.getCount() == 1,
                when + ": the hand holds " + held + ", expected one " + HEAVY_EXOFRAME_ITEM);
        helper.assertTrue(messages(player, ExoframeItem.NO_ROOM) == refusals, when + ": "
                + messages(player, ExoframeItem.NO_ROOM) + " no-room messages in all, expected " + refusals);
        ServerLevel level = helper.getLevel();
        AABB box = structureBox(helper);
        List<PlacedFrame> records = Compat.frameState().placedIn(level).stream()
                .filter(placed -> box.contains(placed.position())).toList();
        List<ExoframeEntity> frames = level.getEntitiesOfClass(ExoframeEntity.class, box);
        helper.assertTrue(records.isEmpty() && frames.isEmpty(),
                when + ": the refused item left the records " + records + " and the frames " + frames);
    }

    /** L'oggetto del pesante in mano ha posato {@code placed}: un pesante, entita' e record, e la pila e' finita. */
    private static void assertItemPlacedAHeavy(GameTestHelper helper, ServerPlayer player, ExoframeEntity placed,
            String when) {
        FrameBuild build = recordState(helper, placed).build();
        helper.assertTrue(typeId(placed).equals(HEAVY_EXOFRAME_TYPE) && build == FrameBuild.HEAVY,
                when + ": the heavy item placed a " + typeId(placed) + " with a " + build + " record");
        helper.assertTrue(player.getMainHandItem().isEmpty(),
                when + ": the heavy item was not used up: " + player.getMainHandItem());
    }

    /** Il telaio e' un pesante, entita' e record, del proprietario dato, sbloccato e rinforzato. */
    private static void assertUnlockedReinforcedHeavy(GameTestHelper helper, ExoframeEntity frame, ServerPlayer owner,
            String when) {
        FrameState state = recordState(helper, frame);
        helper.assertTrue(typeId(frame).equals(HEAVY_EXOFRAME_TYPE) && state.build() == FrameBuild.HEAVY,
                when + ": it is a " + typeId(frame) + " with a " + state.build() + " record");
        helper.assertTrue(owner.getUUID().equals(state.owner()) && state.unlocked() && state.reinforced(),
                when + ": owner " + state.owner() + ", unlocked " + state.unlocked() + ", reinforced "
                        + state.reinforced() + "; expected " + owner.getUUID() + ", true, true");
    }

    /** L'oggetto del pesante appena raccolto, tolto dall'inventario del giocatore: uno solo, e nessuno di oggi. */
    private static ItemStack takeHeavyItem(GameTestHelper helper, ServerPlayer player) {
        helper.assertTrue(countById(player, HEAVY_EXOFRAME_ITEM) == 1 && countById(player, EXOFRAME_ITEM) == 0,
                "after the pick-up the player has " + countById(player, HEAVY_EXOFRAME_ITEM) + " "
                        + HEAVY_EXOFRAME_ITEM + " and " + countById(player, EXOFRAME_ITEM) + " " + EXOFRAME_ITEM
                        + ", expected one and none");
        return firstById(player, HEAVY_EXOFRAME_ITEM).split(1);
    }

    /**
     * Un clic a mano sul telaio, al centro e {@code height} blocchi sopra i suoi piedi, da' al giocatore un
     * {@code item} e nient'altro.
     */
    private static void assertClickGives(GameTestHelper helper, ServerPlayer player, ExoframeEntity frame,
            double height, Item item) {
        Map<ResourceLocation, Integer> expected = itemCounts(player);
        expected.merge(BuiltInRegistries.ITEM.getKey(item), 1, Integer::sum);
        click(frame, player, 0.0, height, 0.0);
        Map<ResourceLocation, Integer> found = itemCounts(player);
        helper.assertTrue(found.equals(expected), "after a click " + height + " above the feet of a " + typeId(frame)
                + " the player has " + found + ", expected " + expected);
    }

    /** {@link #assertClickGives} per il pezzo dello slot: il record perde lui solo, e tiene gli altri e la cella. */
    private static void assertClickTakes(GameTestHelper helper, ServerPlayer player, ExoframeEntity frame,
            double height, PieceSlot slot, Item item) {
        FrameState state = recordState(helper, frame);
        Set<PieceSlot> left = EnumSet.copyOf(state.pieces().keySet());
        left.remove(slot);
        EnergyCell cell = state.cell();
        assertClickGives(helper, player, frame, height, item);
        helper.assertTrue(state.pieces().keySet().equals(left) && state.cell() == cell, "after a click " + height
                + " above the feet a " + typeId(frame) + " has " + state.pieces().keySet() + " and the cell "
                + state.cell() + ", expected " + left + " and the cell " + cell);
    }

    /** {@link #assertClickGives} per la cella, con la sua carica: il record la perde, e tiene i pezzi che ha. */
    private static void assertClickTakesTheCell(GameTestHelper helper, ServerPlayer player, ExoframeEntity frame,
            double height, int stored) {
        FrameState state = recordState(helper, frame);
        Set<PieceSlot> left = EnumSet.copyOf(state.pieces().keySet());
        assertClickGives(helper, player, frame, height, ModItems.REDSTONE_CELL.get());
        ItemStack cell = findInMainInventory(player, ModItems.REDSTONE_CELL.get());
        helper.assertTrue(energy(cell) == stored && state.cell() == null && state.pieces().keySet().equals(left),
                "after a click " + height + " above the feet a " + typeId(frame) + " has " + state.pieces().keySet()
                        + " and the cell " + state.cell() + ", and the cell given has " + energy(cell)
                        + " RE; expected " + left + ", no cell and " + stored + " RE");
    }

    /**
     * Il telaio piazzato ha i piedi in {@code feet} e il riquadro {@code width} x {@code height}; il suo riquadro di
     * culling e' quello allargato in orizzontale di {@code margin} per lato, alla stessa altezza.
     */
    private static void assertBoxAndCulling(GameTestHelper helper, ExoframeEntity frame, Vec3 feet, float width,
            float height, double margin, String what) {
        double half = width / 2.0;
        AABB box = new AABB(feet.x - half, feet.y, feet.z - half, feet.x + half, feet.y + height, feet.z + half);
        helper.assertTrue(frame.position().equals(feet) && near(frame.getBbWidth(), width)
                && near(frame.getBbHeight(), height) && near(frame.getBoundingBox(), box),
                what + " is not " + width + " x " + height + " at " + feet + ": " + frame.getBoundingBox());
        AABB culling = new AABB(feet.x - half - margin, feet.y, feet.z - half - margin, feet.x + half + margin,
                feet.y + height, feet.z + half + margin);
        helper.assertTrue(near(frame.getBoundingBoxForCulling(), culling), what + ": culling box "
                + frame.getBoundingBoxForCulling() + ", expected the box widened by " + margin + " on the sides");
    }

    /** Nello slot del petto c'e' uno stack, da uno, dell'oggetto con l'id dato. */
    private static void assertChest(GameTestHelper helper, ServerPlayer player, ResourceLocation torso, String when) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        helper.assertTrue(itemId(chest).equals(torso) && chest.getCount() == 1,
                when + ": the chest slot holds " + chest + " (" + itemId(chest) + "), expected one " + torso);
    }

    /** L'id dell'oggetto dello stack, come lo vedono i salvataggi e i comandi. */
    private static ResourceLocation itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    /** L'id del tipo dell'entita', come lo vedono i salvataggi e i comandi. */
    private static ResourceLocation typeId(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }

    /**
     * Quanti oggetti con l'id dato ha il giocatore: in tutto l'inventario (slot armatura e mano secondaria compresi) e
     * sul cursore.
     */
    private static int countById(ServerPlayer player, ResourceLocation id) {
        int count = 0;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && itemId(stack).equals(id)) {
                count += stack.getCount();
            }
        }
        ItemStack carried = player.containerMenu.getCarried();
        return !carried.isEmpty() && itemId(carried).equals(id) ? count + carried.getCount() : count;
    }

    /** Quanti oggetti di ogni tipo, per id, ha il giocatore in tutto l'inventario (slot armatura compresi). */
    private static Map<ResourceLocation, Integer> itemCounts(ServerPlayer player) {
        Map<ResourceLocation, Integer> counts = new TreeMap<>();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) {
                counts.merge(itemId(stack), stack.getCount(), Integer::sum);
            }
        }
        return counts;
    }

    /** Quanti oggetti del tipo dato ha il giocatore, contati come in {@link #countById}. */
    private static int countEverywhere(ServerPlayer player, Item item) {
        return countById(player, BuiltInRegistries.ITEM.getKey(item));
    }

    /** Il primo stack con l'id dato in tutto l'inventario del giocatore (slot armatura compresi); vuoto se non c'e'. */
    private static ItemStack firstById(ServerPlayer player, ResourceLocation id) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && itemId(stack).equals(id)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Toglie il telaio indossato del test e i segnaposto ({@code leaveTestFrame}), poi svuota l'inventario. */
    private static void cleanUp(ServerPlayer player) {
        leaveTestFrame(player);
        player.getInventory().clearContent();
    }

    /**
     * Il pesante dei test della ricerca dall'alto (design exoframe pesante §6.2, §12.12) e cio' che gli sta intorno. Il
     * gioco tiene ogni entita' nella sezione, alta 16 blocchi, dei suoi piedi, e per un riquadro guarda solo dalla
     * sezione che sta quattro blocchi sotto di lui in su: il pesante, alto 4,95, puo' toccare il riquadro con i piedi
     * ancora piu' in basso, e se li' in mezzo passa un multiplo di 16 il gioco non lo trova. Nella struttura del test
     * un multiplo di 16 non c'e', quindi si lavora sopra di lei, in coordinate assolute, attorno al primo almeno due
     * blocchi piu' in alto (il confine). Il pesante sta al centro del blocco in mezzo alla struttura, con i piedi mezzo
     * blocco sotto il confine e la cima 4,45 sopra; tutto il resto sta sulla sua riga in z.
     */
    private static final class HeavyUnderABorder {
        private final GameTestHelper helper;
        private final int block;
        private final int border;
        private final double row;
        private final List<UUID> frames = new ArrayList<>();
        private final List<BlockPos> stones = new ArrayList<>();

        /** Calcola solo il posto: nel mondo non c'e' ancora nulla. */
        HeavyUnderABorder(GameTestHelper helper) {
            AABB structure = structureBox(helper);
            this.helper = helper;
            this.block = Mth.floor(structure.getCenter().x);
            this.border = Mth.ceil((structure.maxY + 2.0) / 16.0) * 16;
            this.row = Mth.floor(structure.getCenter().z) + 0.5;
        }

        /** Il punto sulla riga del pesante, a {@code x} dal lato ovest del suo blocco e a {@code y} dal confine. */
        Vec3 at(double x, double y) {
            return new Vec3(block + x, border + y, row);
        }

        /**
         * Piazza il pesante e afferma la premessa: il riquadro di un telaio di oggi sopra di lui, con i piedi quattro
         * blocchi sopra il confine, lo tocca, e la ricerca del gioco su quel riquadro non lo trova.
         */
        void placeHeavy() {
            ExoframeEntity heavy = place(FrameBuild.HEAVY, at(0.5, -0.5)).orElse(null);
            helper.assertTrue(heavy != null, "premise: the heavy was refused at " + at(0.5, -0.5));
            AABB above = SuitSize.standingBox(FrameBuild.STANDARD, at(0.5, 4.0));
            List<ExoframeEntity> found = helper.getLevel().getEntitiesOfClass(ExoframeEntity.class, above);
            helper.assertTrue(above.intersects(heavy.getBoundingBox()) && found.isEmpty(),
                    "premise: the box " + above + " must touch the heavy, " + heavy.getBoundingBox()
                            + ", and the game must not find it there: found " + found);
        }

        /** Prova a piazzare un telaio vuoto ({@link FramePlacement#place}): se riesce, la pulizia lo toglie. */
        Optional<ExoframeEntity> place(FrameBuild build, Vec3 feet) {
            Optional<ExoframeEntity> placed = FramePlacement.place(helper.getLevel(),
                    new FrameState(RedstoneExoframes.config(), build), feet, 0f);
            placed.ifPresent(frame -> frames.add(frame.getUUID()));
            return placed;
        }

        /** Una pietra a {@code blocks} blocchi in x da quello del pesante, con la cima quattro sopra il confine. */
        void stone(int blocks) {
            BlockPos pos = BlockPos.containing(at(blocks + 0.5, 3.5));
            stones.add(pos);
            helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        }

        /**
         * Il giocatore con addosso un telaio di oggi, in piedi sulle pietre a {@code x} dal lato ovest del blocco del
         * pesante, rivolto a {@code yaw}. Da' l'identita' del telaio, che la pulizia toglie anche se resta piazzato.
         */
        UUID wearToday(ServerPlayer player, double x, float yaw) {
            Vec3 feet = at(x, 4.0);
            player.moveTo(feet.x, feet.y, feet.z, yaw, 0f);
            DebugWear.wear(player, SuitSummary.BARE);
            UUID frameId = Compat.frameState().wornFrameId(player).orElseThrow();
            frames.add(frameId);
            return frameId;
        }

        /**
         * Toglie i telai piazzati, record ed entita', per identita', e le pietre: {@code removeFramesAndDrops} guarda
         * solo dentro la struttura.
         */
        void cleanUp() {
            ServerLevel level = helper.getLevel();
            for (UUID frameId : frames) {
                Compat.frameState().removePlaced(level.getServer(), frameId);
                Entity view = level.getEntity(frameId);
                if (view != null) {
                    view.discard();
                }
            }
            for (BlockPos stone : stones) {
                level.removeBlock(stone, false);
            }
        }
    }
}
