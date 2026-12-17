package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.compat.StowedStack;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.DebugWear;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.FrameRealign;
import com.toxineren.exoframes.frame.SlotGuard;
import com.toxineren.exoframes.frame.SuitSize;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Test in gioco del pesante dentro e fuori (design exoframe pesante §6.1): la grandezza di chi lo indossa, la guardia
 * degli slot con i due torsi, il cambio di corporatura con il comando di debug, il tipo dell'entita' piazzata
 * all'uscita, il registro salvato e riletto, il tipo dell'entita' confrontato con il record al primo tick, il riquadro
 * e il culling del pesante piazzato e il suo piazzamento con il comando di debug. Le prove dei segnaposto nominano gli
 * id dei due torsi
 * ({@code exoframe_torso} ed {@code exoframe_heavy_torso}), non solo {@code Placeholders.isPlaceholder}: un predicato
 * che dimenticasse il torso del pesante le farebbe passare a vuoto. Ogni test mette i suoi giocatori in sopravvivenza e
 * toglie cio' che ha messo anche se fallisce. I tick della mod ({@link SlotGuard#tick}, {@link SuitSize#tick}) si
 * chiamano a mano, come dice {@link GameTestKit}, dove stanno anche gli aiuti comuni.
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
        return tests;
    }

    /**
     * Chi indossa il pesante ha sul server l'ingombro e gli occhi del pesante (design exoframe pesante §2.5, §3.3):
     * 0,8 x 4,95 con gli occhi a 4,455 (3,4925 accovacciato), 0,8 x 1,65 a carponi con gli occhi a 1,10, e nel petto
     * il torso del pesante. Poi lo scambio dei torsi (§2.4): con il torso di oggi messo a mano nello slot del petto il
     * tick della grandezza segue il segnaposto anche se una tuta c'era gia' (0,8 x 2,97: e' il confronto della
     * corporatura vista, l'unico ricalcolo che ha un client); la guardia degli slot rimette il torso del pesante e con
     * il tick della grandezza torna quella del pesante. Tolto il telaio, la grandezza del gioco.
     */
    private static void heavyWearerHasTheHeavyBoxAndEyes(GameTestHelper helper) {
        ServerPlayer player = player(helper, STAND);
        try {
            DebugWear.wear(player, FrameBuild.HEAVY, SuitSummary.BARE);
            assertSize(helper, player, "wearing the heavy", 0.8f, 4.95f, 4.455f, 3.4925f);
            assertPoseSize(helper, player, Pose.SWIMMING, 0.8f, 1.65f, 1.10f);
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
            Optional<SuitSummary> looks = frames.get(player).map(SuitSummary::of);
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
        helper.assertTrue(summary.equals(Optional.of(SuitSummary.of(state))),
                when + ": summary on the torso " + summary + ", record " + SuitSummary.of(state));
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
     * quell'identita' attorno al punto; il record e' ancora piazzato li', con la sua corporatura.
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

    /** Quanti oggetti del tipo dato ha il giocatore, contati come in {@link #countById}. */
    private static int countEverywhere(ServerPlayer player, Item item) {
        return countById(player, BuiltInRegistries.ITEM.getKey(item));
    }

    /** Toglie il telaio indossato del test e i segnaposto ({@code leaveTestFrame}), poi svuota l'inventario. */
    private static void cleanUp(ServerPlayer player) {
        leaveTestFrame(player);
        player.getInventory().clearContent();
    }
}
