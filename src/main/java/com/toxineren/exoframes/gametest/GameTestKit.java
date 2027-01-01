package com.toxineren.exoframes.gametest;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.compat.PlacedFrame;
import com.toxineren.exoframes.compat.StowedStack;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.content.CellItem;
import com.toxineren.exoframes.content.ModBlocks;
import com.toxineren.exoframes.content.ModEntities;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.PieceItem;
import com.toxineren.exoframes.content.StationBlock;
import com.toxineren.exoframes.content.StationPart;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.DebugWear;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.frame.Placeholders;
import com.toxineren.exoframes.frame.SafeSpots;
import com.toxineren.exoframes.frame.SuitSize;
import com.toxineren.exoframes.station.StationActions;
import com.toxineren.exoframes.station.StationFinder;
import com.toxineren.exoframes.station.StationMenu;
import dev.architectury.event.events.common.TickEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Aiuti e costanti comuni ai test in gioco (GameTest vanilla), uguali sulle quattro varianti, senza differenze di
 * versione o loader: quelle stanno dietro {@link Compat#gameTests()}. Le classi dei test li importano con
 * {@code import static com.toxineren.exoframes.gametest.GameTestKit.*;}. I test si lanciano con
 * {@code ./gradlew :<variante>:runGameTestServer} o con {@code bash tools/run_gametests.sh}.
 *
 * <p>Per aggiungere un test. I test stanno in una classe per area, in {@code gametest/}: {@code ExoframeGameTests} i
 * test della parte 3b, {@code CarryOverGameTests} i riporti della 3c, {@code EnergyGameTests},
 * {@code DamageGameTests}, {@code MovementGameTests} e {@code CellGameTests} la parte 3c-1, {@code ChargerGameTests},
 * {@code DataGameTests} e {@code SurvivalGameTests} la parte 3c-2, {@code StationMenuGameTests} il menu della stazione
 * e {@code StationBlockGameTests} il suo blocco di due meta' (parte 4a-1), {@code StationActionGameTests} i suoi
 * pulsanti e {@code FrameItemGameTests} l'oggetto telaio raccolto e posato di nuovo (parte 4a-2),
 * {@code RepairGameTests} la riparazione alla stazione e {@code RepairKitGameTests} il kit di riparazione da campo
 * (parte 4b-1), {@code PaintGameTests} la vernice alla stazione e {@code PresetGameTests} i preset di colori, i loro
 * pulsanti e il loro file (parte 4b-2), {@code HeavyFrameGameTests} il pesante dentro e fuori (design exoframe
 * pesante §6.1), {@code SuitMotionGameTests} il primo istante dentro e fuori dal telaio (parte 4e-1),
 * {@code DebugOpeningGameTests} il comando che prova la tuta che si apre (parte 4e-2), {@code ModuleGameTests} i
 * moduli: gli oggetti, il comando che li mette e li toglie, e quelli del telaio indossato (design moduli §5, §6, §9),
 * {@code BladeGameTests} la lama idraulica (§11), {@code BuildCostGameTests} i costi di cio' che si costruisce (§6) e
 * {@code StationModuleGameTests} i moduli alla stazione, costruiti, montati e tolti (§7.2-§7.4).
 * Il banco dei test della stazione, {@link Bench}, e gli aiuti che vanno con lui ({@link #withPieces},
 * {@link #placedRecord}, {@link #assertPress}, {@link #modMessages}) stanno qui perche' li usano piu' classi: tutti
 * {@code StationActionGameTests}; il banco, {@link #withPieces} e {@link #assertPress} {@code RepairGameTests}, con
 * {@link #placedRecord} {@code PaintGameTests} e {@code PresetGameTests}, e con {@link #modMessages}
 * {@code StationModuleGameTests}; {@link #withPieces}, {@link #placedRecord} e, per la vista di un pesante, il banco e
 * {@link #assertPress} {@code StationMenuGameTests}, che conta i messaggi della mod con un suo {@code modMessages}, che
 * da' la lista; {@link #modMessages} {@code RepairKitGameTests}, e attraverso {@link #assertAfter}
 * {@code RepairGameTests}, {@code PaintGameTests} e {@code PresetGameTests}. Gli aiuti di un pulsante che si paga
 * ({@link #scrapAt}, {@link #countPayable}, {@link #reply}, {@link #assertAfter}, {@link #assertDurabilities}) ci
 * stanno per la riparazione, la vernice e i preset, {@link #countPayable} e {@link #reply} anche per i moduli,
 * {@link #assertColours} per la vernice e i preset, {@link #paintButton} per la sola vernice. Ogni classe ha un
 * costruttore pubblico senza argomenti, un metodo {@link GameTestGenerator}, {@code import static GameTestKit.*} e una
 * riga {@code Compat.gameTests().register(Classe.class)} in {@code RedstoneExoframes.init()}. Un test e' un metodo
 * {@code private static void temaCaso(GameTestHelper helper)} che chiude con {@code helper.succeed()}, piu' una riga
 * {@code add(tests, "temaCaso", Classe::temaCaso);} nel generatore della sua classe ({@link #add}); i nomi sono unici
 * fra tutte le classi. tools/run_gametests.sh conta quelle righe in tutti i file di {@code gametest/} per sapere quanti
 * test aspettarsi; la lista e' la stessa sulle quattro varianti (il corpo di un test puo' dipendere dalla versione, la
 * lista no).
 *
 * <p>Tutti i test girano sullo stesso server, con lo stesso dato salvato e lo stesso livello, e cominciano insieme,
 * ciascuno appena i chunk della sua struttura hanno le entita' caricate (di solito nello stesso tick; vedi
 * {@link #startWhenEntitiesLoaded}). Percio' un test:
 * <ul>
 * <li>controlla solo i suoi giocatori finti e i suoi {@code frameId}, mai conteggi globali (quanti telai, quanti
 * giocatori, quante voci orfane in tutto);</li>
 * <li>sposta i suoi giocatori finti dentro la sua struttura prima di cercare qualcosa intorno a loro;</li>
 * <li>prima di {@code succeed()} toglie quello che ha creato: i record piazzati e indossati, le entita', gli oggetti a
 * terra, le voci orfane ({@code GameTests.forgetOrphaned});</li>
 * <li>rimette com'erano le regole del gioco e il bordo del mondo che cambia, anche se fallisce ({@code finally});</li>
 * <li>non dipende dal contatore dei tick del giocatore finto: il livello lo fa avanzare e chiama
 * {@code ServerPlayer.tick()} a ogni tick del server (ne scendono {@code invulnerableTime} e la protezione
 * d'ingresso), ma non chiama mai {@code doTick()}, quindi niente {@code Player.tick()}, niente fisica e niente
 * {@code TickEvent.PLAYER_PRE}/{@code PLAYER_POST}: chi conta sul contatore lo imposta, e i tick della mod
 * ({@code SlotGuard.tick}, {@code SafeSpots}, {@code SuitTick}) si chiamano a mano;</li>
 * <li>sa che il giocatore finto dice sempre di essere in creativa ({@code isCreative()}; quello operatore di
 * {@code operatorPlayer} no: segue la modalita' di gioco), ma che le sue capacita' ({@code instabuild},
 * {@code invulnerable}) seguono la modalita' di gioco del mondo dei test, che su 1.20.1-forge non e' la creativa: i
 * test che vogliono la sopravvivenza usano {@code Compat.gameTests().survivalPlayer(helper)}, quelli che vogliono la
 * creativa chiamano {@code setGameMode(GameType.CREATIVE)}, e nessuno conta sulla modalita' di partenza;</li>
 * <li>non lascia avvisi nel log oltre a quelli che prova di proposito.</li>
 * </ul>
 *
 * <p>I test nascono da un {@link GameTestGenerator} e non dall'annotazione {@code @GameTest}, perche' i loader
 * risolvono in modo diverso il nome della struttura dell'annotazione; il costruttore a 7 argomenti di
 * {@link TestFunction} e' identico su 1.20.1 e 1.21.1. Nome del test e struttura portano entrambi il namespace della
 * mod: Forge 1.20.1 filtra i test generati sul namespace del nome, NeoForge su quello della struttura.
 */
final class GameTestKit {
    /** Struttura vuota 8x8x8 della mod: data/redstone_exoframes/structures/empty.nbt (1.20.1) e structure/ (1.21). */
    static final String EMPTY_STRUCTURE = RedstoneExoframes.MOD_ID + ":empty";
    /** Lato della struttura vuota, in blocchi. */
    static final int STRUCTURE_SIZE = 8;
    static final int MAX_TICKS = 100;
    /** Quanti tick al massimo un test aspetta le entita' dei chunk della sua struttura prima di partire. */
    static final int ENTITY_LOAD_TICKS = 20;
    /** Versione dei dati di Minecraft 1.20.1. */
    static final int DATA_VERSION_1_20_1 = 3465;
    static final List<EquipmentSlot> ARMOR_SLOTS =
            List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    /** Lato della griglia del banco da lavoro, in caselle. */
    static final int CRAFTING_GRID_SIDE = 3;
    /** L'id del menu della stazione aperto da {@link #openStation}. */
    static final int STATION_MENU_ID = 100;

    /** Solo aiuti statici: nessuna istanza. */
    private GameTestKit() {
    }

    /** Quante volte il giocatore finto ha avuto il messaggio del telaio lasciato altrove ({@code ELSEWHERE}). */
    static int elsewhereMessages(ServerPlayer player) {
        return messages(player, FrameEntry.ELSEWHERE);
    }

    /** Quante volte il giocatore finto ha avuto il messaggio con la chiave di traduzione data. */
    static int messages(ServerPlayer player, String key) {
        int count = 0;
        for (Component message : Compat.gameTests().messagesTo(player)) {
            if (message.getContents() instanceof TranslatableContents contents && contents.getKey().equals(key)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Usa l'oggetto telaio (uno, in mano) sulla faccia est del blocco dato, relativo alla struttura; l'unico telaio
     * piazzato nella colonna del blocco accanto, o null se l'uso e' stato rifiutato.
     */
    static ExoframeEntity useExoframeItemOnSide(GameTestHelper helper, ServerPlayer player,
            BlockPos relative) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.EXOFRAME.get()));
        BlockPos clicked = helper.absolutePos(relative);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(clicked).add(0.5, 0.0, 0.0), Direction.EAST,
                clicked, false);
        InteractionResult result = ModItems.EXOFRAME.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                hit));
        if (!result.consumesAction()) {
            return null;
        }
        BlockPos column = clicked.east();
        List<ExoframeEntity> found = helper.getLevel().getEntitiesOfClass(ExoframeEntity.class,
                new AABB(column.getX(), column.getY() - 8, column.getZ(), column.getX() + 1, column.getY() + 1,
                        column.getZ() + 1));
        helper.assertTrue(found.size() == 1, found.size() + " frames below " + column + ", expected 1");
        return found.get(0);
    }

    /** Cancella la cartella temporanea di un test con tutto quello che contiene; nulla se e' null. */
    static void deleteTree(Path folder) {
        if (folder == null) {
            return;
        }
        try (Stream<Path> paths = Files.walk(folder)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not delete " + folder, e);
        }
    }

    /** Il segnaposto dello slot, come lo darebbe {@code /give}: senza riassunto. */
    static ItemStack placeholderFor(EquipmentSlot slot) {
        return new ItemStack(switch (slot) {
            case HEAD -> ModItems.EXOFRAME_HELMET.get();
            case CHEST -> ModItems.EXOFRAME_TORSO.get();
            case LEGS -> ModItems.EXOFRAME_LEGS.get();
            default -> ModItems.EXOFRAME_BOOTS.get();
        });
    }

    /**
     * Il segnaposto dello slot per la corporatura, come lo darebbe {@code /give}: senza riassunto; nel petto del
     * pesante {@code exoframe_heavy_torso}.
     */
    static ItemStack placeholderFor(FrameBuild build, EquipmentSlot slot) {
        return build == FrameBuild.HEAVY && slot == EquipmentSlot.CHEST
                ? new ItemStack(ModItems.EXOFRAME_HEAVY_TORSO.get()) : placeholderFor(slot);
    }

    /**
     * Mette il giocatore dentro un telaio con lo stato dato, in piedi su un blocco di pietra posato sotto il punto
     * relativo alla struttura, con un clic come un giocatore vero ({@link FrameEntry#enter}); da' l'identita' del
     * telaio.
     */
    static UUID wearFrameAt(GameTestHelper helper, ServerPlayer player, FrameState state, Vec3 relativeFeet) {
        helper.setBlock(BlockPos.containing(relativeFeet).below(), Blocks.STONE);
        ExoframeEntity frame = placeFrame(helper, state, relativeFeet, 0f);
        helper.assertTrue(FrameEntry.enter(player, frame), "enter refused");
        return frame.frameId();
    }

    /**
     * Il giocatore, dentro il telaio, cammina fino al punto relativo alla struttura (un blocco di pietra posato sotto,
     * diverso da quello dove e' entrato, che e' gia' la sua posizione sicura) e ci sta a terra; poi fa un tick del
     * giocatore passando dall'evento del gioco ({@code TickEvent.PLAYER_POST}, quello a cui {@link SafeSpots} e'
     * registrato), con il contatore dei tick impostato su un multiplo dell'intervallo: la posizione si ricorda. Da' il
     * punto assoluto.
     */
    static Vec3 rememberSafeSpot(GameTestHelper helper, ServerPlayer player, Vec3 relativeFeet) {
        helper.setBlock(BlockPos.containing(relativeFeet).below(), Blocks.STONE);
        Vec3 spot = helper.absoluteVec(relativeFeet);
        helper.assertTrue(!SafeSpots.last(player).map(SafeSpots.Spot::position).equals(Optional.of(spot)),
                "the new spot is already the safe spot");
        player.moveTo(spot.x, spot.y, spot.z, player.getYRot(), player.getXRot());
        player.setOnGround(true);
        player.tickCount = SafeSpots.INTERVAL_TICKS;
        TickEvent.PLAYER_POST.invoker().tick(player);
        helper.assertTrue(SafeSpots.last(player).equals(Optional.of(new SafeSpots.Spot(helper.getLevel().dimension(),
                spot))), "safe spot not remembered: " + SafeSpots.last(player) + ", expected " + spot);
        return spot;
    }

    /** Una porta di ferro chiusa, le due meta', con la meta' inferiore nel punto relativo e l'orientamento dato. */
    static void placeClosedIronDoor(GameTestHelper helper, BlockPos lower, Direction facing) {
        BlockState door = Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.OPEN, false);
        helper.setBlock(lower, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        helper.setBlock(lower.above(), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /**
     * Premessa dei test del passo fuori: la forma di collisione del blocco nel punto relativo sta tutta fra
     * {@code minZ} e {@code maxZ} del blocco (lungo z), cioe' e' l'ostacolo sottile che il test vuole.
     */
    static void assertThinAlongZ(GameTestHelper helper, BlockPos relative, double minZ, double maxZ) {
        BlockPos pos = helper.absolutePos(relative);
        AABB bounds = helper.getLevel().getBlockState(pos).getCollisionShape(helper.getLevel(), pos).bounds();
        helper.assertTrue(Math.abs(bounds.minZ - minZ) < 1e-6 && Math.abs(bounds.maxZ - maxZ) < 1e-6,
                "obstacle at " + relative + " is not the thin shape the test expects: " + bounds);
    }

    /**
     * Premessa dei test del passo fuori: un giocatore vanilla in piedi con i piedi nel punto assoluto {@code feet} ha
     * spazio e un pavimento sotto i piedi: il passo non ci va per cio' che sta in mezzo, non perche' manchi il posto.
     */
    static void assertRoomToStand(GameTestHelper helper, Vec3 feet) {
        AABB box = new AABB(feet.x - 0.3, feet.y, feet.z - 0.3, feet.x + 0.3, feet.y + 1.8, feet.z + 0.3);
        helper.assertTrue(helper.getLevel().noCollision(box) && !helper.getLevel().noCollision(box.move(0, -0.01, 0)),
                "premise: no room to stand at " + feet);
    }

    /**
     * Il giocatore, nel telaio piazzato {@code frameId} (fermo nel punto in cui era stato indossato), ci rientra
     * rivolto a {@code yaw}, controlla che il posto davanti a un blocco oltre l'ostacolo abbia spazio e pavimento, ed
     * esce: il passo va a sinistra, dalla sua parte dell'ostacolo, il cui lato vicino e' al {@code near} assoluto (z).
     * Alla fine il giocatore e' fuori, il telaio piazzato.
     */
    static void assertStepAvoids(GameTestHelper helper, ServerPlayer player, UUID frameId, float yaw,
            double near) {
        ServerLevel level = helper.getLevel();
        if (Compat.frameState().wornFrameId(player).isEmpty()) {
            PlacedFrame record = Compat.frameState().placed(level.getServer(), frameId).orElseThrow();
            Vec3 at = record.position();
            player.moveTo(at.x, at.y, at.z, yaw, 0f);
            helper.assertTrue(FrameEntry.enter(player, (ExoframeEntity) level.getEntity(frameId)), "enter refused");
        }
        Vec3 spot = player.position();
        player.moveTo(spot.x, spot.y, spot.z, yaw, 0f);
        double radians = Math.toRadians(yaw);
        assertRoomToStand(helper, spot.add(-Math.sin(radians), 0.0, Math.cos(radians)));

        helper.assertTrue(FrameEntry.exit(player), "exit refused");

        Vec3 left = spot.add(Math.cos(radians), 0.0, Math.sin(radians));
        helper.assertTrue(player.getBoundingBox().maxZ <= near + 1e-9, "player stepped through the obstacle to "
                + player.position() + " facing " + yaw);
        helper.assertTrue(player.position().distanceTo(left) < 1e-6, "player facing " + yaw + " did not step left: "
                + player.position() + ", expected " + left);
    }

    /**
     * Il giocatore, nel telaio piazzato {@code frameId} nel punto assoluto {@code spot} (dove era stato indossato), ci
     * rientra se non ne indossa uno, esce rivolto a +Z (yaw 0) e fa il passo a sinistra, un blocco verso +X: il posto
     * davanti, con {@code hazard}, e' scartato. Alla fine il giocatore e' fuori, il telaio piazzato.
     */
    static void assertExitStepsLeft(GameTestHelper helper, ServerPlayer player, UUID frameId, Vec3 spot,
            String hazard) {
        ServerLevel level = helper.getLevel();
        if (Compat.frameState().wornFrameId(player).isEmpty()) {
            player.moveTo(spot.x, spot.y, spot.z, 0f, 0f);
            helper.assertTrue(FrameEntry.enter(player, (ExoframeEntity) level.getEntity(frameId)),
                    "enter refused before " + hazard);
        }
        Vec3 at = player.position();
        player.moveTo(at.x, at.y, at.z, 0f, 0f);

        helper.assertTrue(FrameEntry.exit(player), "exit refused before " + hazard);

        helper.assertTrue(player.position().distanceTo(spot.add(1.0, 0.0, 0.0)) < 1e-6,
                "player stepped onto " + hazard + ": " + player.position());
    }

    /** Gli oggetti a terra entro 2,5 blocchi da {@code center}, come li lascia nel suo tick una morte in quel punto. */
    static List<ItemEntity> deathDrops(ServerLevel level, Vec3 center) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(center, center).inflate(2.5));
    }

    /**
     * Un telaio piazzato con lo stato dato e un paio di stivali di ferro stivati, come dopo una morte: il giocatore
     * entra dal registro, stiva gli stivali ed esce; poi l'entita', del tipo della corporatura dello stato, nel punto
     * relativo alla struttura.
     */
    static ExoframeEntity frameWithStowedBoots(GameTestHelper helper, ServerPlayer player, FrameState state,
            Vec3 relativeFeet) {
        ServerLevel level = helper.getLevel();
        FrameStateAccess frames = Compat.frameState();
        Vec3 feet = helper.absoluteVec(relativeFeet);
        UUID frameId = frames.place(level, state, feet, 0f);
        helper.assertTrue(frameId != null && frames.enter(player, frameId), "place or enter refused");
        frames.stow(player, List.of(new StowedStack(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS))));
        helper.assertTrue(frames.exit(player, level, feet, 0f).isPresent(), "exit refused");
        return spawnFrame(level, frameId, feet, 0f, state.build());
    }

    /** Nulla e' cambiato dopo un ingresso rifiutato: record piazzato, entita', elmo di ferro, nessun segnaposto. */
    static void assertNotEntered(GameTestHelper helper, ServerPlayer player, ExoframeEntity frame,
            String when) {
        FrameStateAccess frames = Compat.frameState();
        helper.assertTrue(frames.placed(helper.getLevel().getServer(), frame.frameId()).isPresent()
                && !frame.isRemoved(), when + ": frame no longer placed");
        helper.assertTrue(frames.wornFrameId(player).isEmpty(), when + ": player has a worn record");
        helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET)
                && countPlaceholders(player) == 0, when + ": player's armor changed");
    }

    /**
     * Toglie il record indossato del test e i segnaposto ({@link DebugWear#remove}); l'armatura ancora stivata torna
     * al giocatore.
     */
    static void leaveTestFrame(ServerPlayer player) {
        DebugWear.remove(player);
    }

    /** Lo stato con una cella carica a meta'. */
    static FrameState charged(FrameState state) {
        int capacity = RedstoneExoframes.config().energy.cellCapacity;
        state.insertCell(new EnergyCell(capacity, capacity / 2));
        return state;
    }

    /**
     * Usa un oggetto telaio nuovo, senza dati (uno, in mano), sulla faccia superiore del blocco dato:
     * {@link #useExoframeItem(GameTestHelper, ServerPlayer, ItemStack, BlockPos, boolean)}.
     */
    static ExoframeEntity useExoframeItem(GameTestHelper helper, ServerPlayer player, BlockPos relative,
            boolean expectPlaced) {
        return useExoframeItem(helper, player, new ItemStack(ModItems.EXOFRAME.get()), relative, expectPlaced);
    }

    /**
     * Mette lo stack dato nella mano principale, al posto di cio' che c'era, e lo usa sulla faccia superiore del blocco
     * dato con il {@code useOn} dell'oggetto dello stack (l'oggetto telaio di oggi o quello del pesante); se
     * {@code expectPlaced} restituisce l'unico telaio in piedi sul blocco, altrimenti verifica il rifiuto e da' null.
     */
    static ExoframeEntity useExoframeItem(GameTestHelper helper, ServerPlayer player, ItemStack stack,
            BlockPos relative, boolean expectPlaced) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos clicked = helper.absolutePos(relative);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(clicked).add(0.0, 0.5, 0.0), Direction.UP, clicked,
                false);
        InteractionResult result = stack.getItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        if (!expectPlaced) {
            helper.assertTrue(!result.consumesAction(), "refused use reported " + result);
            return null;
        }
        helper.assertTrue(result.consumesAction(), "use of the exoframe item reported " + result);
        return frameAt(helper, Vec3.atBottomCenterOf(clicked.above()));
    }

    /** L'unico telaio in piedi esattamente in {@code feet} (riquadro della tuta). */
    static ExoframeEntity frameAt(GameTestHelper helper, Vec3 feet) {
        List<ExoframeEntity> found = helper.getLevel().getEntitiesOfClass(ExoframeEntity.class,
                SuitSize.standingBox(feet).inflate(0.5));
        helper.assertTrue(found.size() == 1, found.size() + " frames near " + feet + ", expected 1");
        ExoframeEntity frame = found.get(0);
        helper.assertTrue(frame.position().equals(feet), "frame at " + frame.position() + ", expected " + feet);
        return frame;
    }

    /** Nessun record piazzato in {@code feet} e nessun telaio nel riquadro della tuta li'. */
    static void assertNothingPlacedAt(GameTestHelper helper, Vec3 feet) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(Compat.frameState().placedIn(level).stream().noneMatch(p -> p.position().equals(feet)),
                "a record was placed at " + feet);
        helper.assertTrue(level.getEntitiesOfClass(ExoframeEntity.class, SuitSize.standingBox(feet)).isEmpty(),
                "a frame entity stands at " + feet);
    }

    /** Verifica il suolo trovato da {@link FramePlacement#groundBelow} partendo da un punto relativo alla struttura. */
    static void assertGround(GameTestHelper helper, Vec3 from, Vec3 expected, String where) {
        Optional<Vec3> ground = FramePlacement.groundBelow(helper.getLevel(), helper.absoluteVec(from));
        Vec3 want = helper.absoluteVec(expected);
        helper.assertTrue(ground.isPresent() && ground.get().distanceTo(want) < 1e-6,
                where + ": ground " + ground + ", expected " + want);
    }

    /** Crea l'entita' telaio con l'identita' data nel punto e con l'orientamento dati e la aggiunge al livello. */
    static ExoframeEntity spawnFrame(ServerLevel level, UUID frameId, Vec3 feet, float yaw) {
        return spawnFrame(level, frameId, feet, yaw, FrameBuild.STANDARD);
    }

    /**
     * Crea l'entita' telaio del tipo della corporatura data ({@code ModEntities.type}) con l'identita' data, nel punto
     * e con l'orientamento dati, e la aggiunge al livello.
     */
    static ExoframeEntity spawnFrame(ServerLevel level, UUID frameId, Vec3 feet, float yaw, FrameBuild build) {
        ExoframeEntity frame = new ExoframeEntity(ModEntities.type(build).get(), level);
        frame.setUUID(frameId);
        frame.moveTo(feet.x, feet.y, feet.z, yaw, 0f);
        level.addFreshEntity(frame);
        return frame;
    }

    /**
     * Piazza nel registro un telaio con lo stato dato e ne aggiunge l'entita', del tipo della corporatura dello stato,
     * nel punto relativo alla struttura.
     */
    static ExoframeEntity placeFrame(GameTestHelper helper, FrameState state, Vec3 relativeFeet, float yaw) {
        Vec3 feet = helper.absoluteVec(relativeFeet);
        UUID frameId = Compat.frameState().place(helper.getLevel(), state, feet, yaw);
        helper.assertTrue(frameId != null, "place returned no frame id");
        return spawnFrame(helper.getLevel(), frameId, feet, yaw, state.build());
    }

    /** Lo stato vivo del record piazzato del telaio. */
    static FrameState recordState(GameTestHelper helper, ExoframeEntity frame) {
        PlacedFrame record = Compat.frameState().placed(helper.getLevel().getServer(), frame.frameId()).orElse(null);
        helper.assertTrue(record != null, "frame " + frame.frameId() + " is not placed");
        return record.state();
    }

    /** Toglie il record piazzato del telaio, se c'e' ancora, e l'entita'. */
    static void removeFrame(MinecraftServer server, ExoframeEntity frame) {
        Compat.frameState().removePlaced(server, frame.frameId());
        frame.discard();
    }

    /**
     * Toglie i telai piazzati nella struttura del test, record ed entita' (anche un record rimasto senza entita'), e
     * gli oggetti a terra nella struttura.
     */
    static void removeFramesAndDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FrameStateAccess frames = Compat.frameState();
        AABB box = structureBox(helper);
        for (PlacedFrame placed : frames.placedIn(level)) {
            if (box.contains(placed.position())) {
                frames.removePlaced(level.getServer(), placed.frameId());
            }
        }
        for (ExoframeEntity frame : level.getEntitiesOfClass(ExoframeEntity.class, box)) {
            frame.discard();
        }
        itemsIn(helper).forEach(Entity::discard);
    }

    /**
     * L'unico oggetto del tipo dato a terra vicino al giocatore: uno stack da uno, ai suoi piedi e fermo (non
     * lanciato). Chi chiama lo toglie dal mondo.
     */
    static ItemEntity assertDroppedAtFeet(GameTestHelper helper, ServerPlayer player, Item item) {
        List<ItemEntity> dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(2.0), entity -> entity.getItem().is(item));
        helper.assertTrue(dropped.size() == 1 && dropped.get(0).getItem().getCount() == 1,
                dropped.size() + " dropped " + item + ", expected one stack of 1");
        ItemEntity drop = dropped.get(0);
        helper.assertTrue(drop.position().distanceTo(player.position()) < 1e-6
                && drop.getDeltaMovement().equals(Vec3.ZERO), "dropped " + item + " not lying at the feet: "
                + drop.position() + " moving " + drop.getDeltaMovement() + ", feet " + player.position());
        return drop;
    }

    /**
     * L'unico oggetto del tipo dato a terra vicino a {@code feet}: uno stack da uno, fermo (non lanciato), in
     * {@code feet}. Chi chiama lo toglie dal mondo.
     */
    static ItemEntity assertDroppedAt(GameTestHelper helper, Vec3 feet, Item item) {
        List<ItemEntity> dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(feet, feet).inflate(2.0), entity -> entity.getItem().is(item));
        helper.assertTrue(dropped.size() == 1 && dropped.get(0).getItem().getCount() == 1,
                dropped.size() + " dropped " + item + ", expected one stack of 1");
        ItemEntity drop = dropped.get(0);
        helper.assertTrue(drop.position().distanceTo(feet) < 1e-6 && drop.getDeltaMovement().equals(Vec3.ZERO),
                "dropped " + item + " not lying at " + feet + ": " + drop.position() + " moving "
                        + drop.getDeltaMovement());
        return drop;
    }

    /** L'oggetto a terra c'e' ancora, con uno stack uguale a quello atteso (dati compresi). */
    static void assertStillOnTheGround(GameTestHelper helper, ItemEntity drop, ItemStack expected,
            String when) {
        helper.assertTrue(!drop.isRemoved() && helper.getLevel().getEntity(drop.getUUID()) == drop,
                "dropped " + expected + " gone (" + when + ")");
        helper.assertTrue(ItemStack.matches(expected, drop.getItem()),
                "dropped stack changed (" + when + "): " + drop.getItem() + ", expected " + expected);
    }

    /** Uno stato vuoto con il giocatore come proprietario. */
    static FrameState ownedBy(ServerPlayer player) {
        return ownedBy(player, FrameBuild.STANDARD);
    }

    /** Uno stato vuoto della corporatura data con il giocatore come proprietario. */
    static FrameState ownedBy(ServerPlayer player, FrameBuild build) {
        FrameState state = new FrameState(RedstoneExoframes.config(), build);
        state.setOwner(player.getUUID());
        return state;
    }

    /** Un pezzo Rottame nuovo nello slot. */
    static Piece scrapPiece(PieceSlot slot) {
        return Piece.fresh(slot, Tier.SCRAP, RedstoneExoframes.config().tiers);
    }

    /** Sei pezzi Rottame intatti, con l'aspetto predefinito: il riassunto da dare a {@link DebugWear#wear}. */
    static SuitSummary sixScrapPieces() {
        Map<PieceSlot, PieceLook> pieces = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            pieces.put(slot, new PieceLook(Tier.SCRAP, PieceCondition.INTACT, Appearance.DEFAULT));
        }
        return new SuitSummary(pieces);
    }

    /**
     * L'oggetto di un pezzo Rottame dello slot con la durata data su 180 (il massimo predefinito del Rottame), senza
     * moduli e con l'aspetto dato: come lo da' lo smontaggio.
     */
    static ItemStack scrapPieceStack(PieceSlot slot, int durability, Appearance look) {
        return PieceItem.fromPiece(new Piece(slot, Tier.SCRAP, 180, durability), List.of(), look);
    }

    /** Un clic destro con la mano principale sul telaio, nel punto dato relativo ai suoi piedi. */
    static InteractionResult click(ExoframeEntity frame, ServerPlayer player, double x, double y, double z) {
        return frame.interactAt(player, new Vec3(x, y, z), InteractionHand.MAIN_HAND);
    }

    /** Raccogliere il telaio: accovacciati, a mano vuota, il clic sul telaio ({@link #click}, a un metro dai piedi). */
    static InteractionResult pickUp(ExoframeEntity frame, ServerPlayer player) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        return click(frame, player, 0.0, 1.0, 0.0);
    }

    /** L'unico stack del tipo dato nell'inventario principale; vuoto se non c'e'. */
    static ItemStack findInMainInventory(ServerPlayer player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Le identita' dei telai piazzati nel livello. */
    static List<UUID> placedIds(ServerLevel level) {
        return Compat.frameState().placedIn(level).stream().map(PlacedFrame::frameId).toList();
    }

    /** Una voce dell'armatura stivata scritta a mano: slot della testa, versione dei dati e stack dati. */
    static CompoundTag stowedEntry(int dataVersion, CompoundTag item) {
        CompoundTag entry = new CompoundTag();
        entry.putString(NbtKeys.SLOT, "head");
        entry.putInt(NbtKeys.DATA_VERSION, dataVersion);
        entry.put(NbtKeys.ITEM, item);
        return entry;
    }

    /** Verifica che la lista abbia una sola voce, nello slot della testa, uguale allo stack atteso. */
    static void assertOneStowedHelmet(GameTestHelper helper, List<StowedStack> taken, ItemStack expected,
            String where) {
        helper.assertTrue(taken.size() == 1, where + ": expected one stowed stack, got " + taken);
        StowedStack stowed = taken.get(0);
        helper.assertTrue(stowed.slot() == EquipmentSlot.HEAD, where + ": stowed slot is " + stowed.slot());
        helper.assertTrue(ItemStack.matches(expected, stowed.stack()) && stowed.stack().getDamageValue() == 5,
                where + ": stowed stack " + stowed.stack() + " differs from " + expected);
    }

    /** Verifica larghezza, altezza, occhi e occhi da accovacciato del giocatore. */
    static void assertSize(GameTestHelper helper, ServerPlayer player, String when, float width,
            float height, float eyes, float crouchingEyes) {
        helper.assertTrue(near(player.getBbWidth(), width) && near(player.getBbHeight(), height)
                && near(player.getEyeHeight(), eyes) && near(player.getEyeHeight(Pose.CROUCHING), crouchingEyes),
                "wrong size " + when + ": " + size(player) + ", expected w=" + width + " h=" + height + " eye="
                        + eyes + " crouchEye=" + crouchingEyes);
    }

    /**
     * Mette il giocatore nella posa (il cambio di posa ricalcola le dimensioni), verifica larghezza, altezza del
     * riquadro e occhi, e lo rimette in piedi.
     */
    static void assertPoseSize(GameTestHelper helper, ServerPlayer player, Pose pose, float width,
            float height, float eyes) {
        player.setPose(pose);
        String size = size(player);
        boolean ok = near(player.getBbWidth(), width) && near(player.getBbHeight(), height)
                && near((float) player.getBoundingBox().getYsize(), height) && near(player.getEyeHeight(), eyes);
        player.setPose(Pose.STANDING);
        helper.assertTrue(ok, "wrong size in pose " + pose + " with the suit: " + size + ", expected w=" + width
                + " h=" + height + " eye=" + eyes);
    }

    /** Ingombro e occhi del giocatore nella posa data, letti mettendolo in quella posa; poi lo rimette in piedi. */
    static String sizeInPose(ServerPlayer player, Pose pose) {
        player.setPose(pose);
        String size = String.format(Locale.ROOT, "pose=%s w=%.4f h=%.4f box=%.4f eye=%.4f", player.getPose(),
                player.getBbWidth(), player.getBbHeight(), player.getBoundingBox().getYsize(), player.getEyeHeight());
        player.setPose(Pose.STANDING);
        return size;
    }

    /** Posa, ingombro e occhi del giocatore, per i messaggi dei test. */
    static String size(ServerPlayer player) {
        return String.format(Locale.ROOT, "pose=%s w=%.4f h=%.4f eye=%.4f crouchEye=%.4f", player.getPose(),
                player.getBbWidth(), player.getBbHeight(), player.getEyeHeight(),
                player.getEyeHeight(Pose.CROUCHING));
    }

    static boolean near(float a, float b) {
        return Math.abs(a - b) < 1e-3f;
    }

    static boolean near(AABB a, AABB b) {
        return Math.abs(a.minX - b.minX) < 1e-3 && Math.abs(a.minY - b.minY) < 1e-3 && Math.abs(a.minZ - b.minZ) < 1e-3
                && Math.abs(a.maxX - b.maxX) < 1e-3 && Math.abs(a.maxY - b.maxY) < 1e-3
                && Math.abs(a.maxZ - b.maxZ) < 1e-3;
    }

    /** Esegue un comando che deve riuscire; un errore di sintassi o di esecuzione fa fallire il test. */
    static void runCommand(CommandDispatcher<CommandSourceStack> dispatcher, CommandSourceStack source,
            String command) {
        try {
            dispatcher.execute(command, source);
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException("command failed: " + command + ": " + e.getMessage(), e);
        }
    }

    /** Il giocatore in piedi nel punto relativo alla struttura, rivolto a nord (z decrescenti), in orizzontale. */
    static void standFacingNorth(GameTestHelper helper, ServerPlayer player, Vec3 relativeFeet) {
        Vec3 feet = helper.absoluteVec(relativeFeet);
        player.moveTo(feet.x, feet.y, feet.z, 180f, 0f);
    }

    /**
     * Esegue {@code /exoframe <sub>} come il giocatore con il livello di permesso dato e ne restituisce il risultato;
     * un errore di sintassi fa fallire il test.
     */
    static int exoframeCommand(GameTestHelper helper, ServerPlayer player, int permission, String sub) {
        String command = "exoframe " + sub;
        try {
            return helper.getLevel().getServer().getCommands().getDispatcher().execute(command,
                    player.createCommandSourceStack().withPermission(permission).withSuppressedOutput());
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException("command failed: " + command + ": " + e.getMessage(), e);
        }
    }

    /** Verifica che i quattro slot armatura abbiano ciascuno il proprio segnaposto. */
    static void assertPlaceholdersWorn(GameTestHelper helper, ServerPlayer player) {
        Map<EquipmentSlot, Item> expected = Map.of(
                EquipmentSlot.HEAD, ModItems.EXOFRAME_HELMET.get(),
                EquipmentSlot.CHEST, ModItems.EXOFRAME_TORSO.get(),
                EquipmentSlot.LEGS, ModItems.EXOFRAME_LEGS.get(),
                EquipmentSlot.FEET, ModItems.EXOFRAME_BOOTS.get());
        expected.forEach((slot, item) -> helper.assertTrue(player.getItemBySlot(slot).is(item),
                "slot " + slot + " holds " + player.getItemBySlot(slot) + ", expected " + item));
    }

    /**
     * Verifica che i quattro slot armatura abbiano ciascuno, da solo, il segnaposto della corporatura, per id: nel
     * petto {@code exoframe_torso} per il telaio di oggi ed {@code exoframe_heavy_torso} per il pesante. Gli id e non
     * un predicato sui segnaposto: uno che dimenticasse il torso del pesante farebbe passare la prova a vuoto (design
     * exoframe pesante §6.1).
     */
    static void assertPlaceholdersWorn(GameTestHelper helper, ServerPlayer player, FrameBuild build) {
        Map<EquipmentSlot, String> expected = Map.of(
                EquipmentSlot.HEAD, "exoframe_helmet",
                EquipmentSlot.CHEST, switch (build) {
                    case STANDARD -> "exoframe_torso";
                    case HEAVY -> "exoframe_heavy_torso";
                },
                EquipmentSlot.LEGS, "exoframe_legs",
                EquipmentSlot.FEET, "exoframe_boots");
        expected.forEach((slot, path) -> {
            ItemStack stack = player.getItemBySlot(slot);
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            helper.assertTrue(id.equals(Ids.of(path)) && stack.getCount() == 1,
                    "slot " + slot + " holds " + stack + " (" + id + "), expected one " + Ids.of(path));
        });
    }

    /** Quanti segnaposto ha il giocatore in tutto l'inventario (slot armatura e mano secondaria compresi). */
    static int countPlaceholders(ServerPlayer player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (Placeholders.isPlaceholder(player.getInventory().getItem(i))) {
                count += player.getInventory().getItem(i).getCount();
            }
        }
        return count;
    }

    /** Quanti item del tipo dato ci sono nell'inventario principale (senza slot armatura e mano secondaria). */
    static int countInMainInventory(ServerPlayer player, Item item) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    /**
     * Quanti item del tipo dato ha il giocatore dove la stazione li conta e li prende: l'inventario principale e la
     * seconda mano, mai il cursore ne' gli slot dell'armatura (design M4 §19.4, scelta 14).
     */
    static int countPayable(ServerPlayer player, Item item) {
        ItemStack offhand = player.getOffhandItem();
        return countInMainInventory(player, item) + (offhand.is(item) ? offhand.getCount() : 0);
    }

    /**
     * Aggiunge un test obbligatorio nella struttura vuota, il cui corpo parte con {@link #startWhenEntitiesLoaded}. Il
     * nome {@code temaCaso} diventa {@code redstone_exoframes:tema_caso}: Forge lo legge come ResourceLocation, che non
     * ammette maiuscole.
     */
    static void add(List<TestFunction> tests, String name, Consumer<GameTestHelper> test) {
        String id = RedstoneExoframes.MOD_ID + ":" + name.replaceAll("([A-Z])", "_$1").toLowerCase(Locale.ROOT);
        tests.add(new TestFunction(RedstoneExoframes.MOD_ID, id, EMPTY_STRUCTURE, MAX_TICKS, 0L, true,
                helper -> startWhenEntitiesLoaded(helper, test)));
    }

    /**
     * Fa partire il corpo del test solo quando i chunk coperti dalla sua struttura hanno le entita' caricate
     * ({@code ServerLevel.areEntitiesLoaded}). Il gioco le carica in modo asincrono quando il chunk si carica, e su
     * 1.20.1 un test comincia nel tick dopo quello in cui la sua struttura e' piazzata, senza aspettarle (1.21.1
     * aspetta almeno che i chunk della struttura facciano muovere le entita', che non vuol dire ancora averle
     * caricate): su una macchina lenta un test puo' cominciare prima che ci siano, e il riallineamento, che salta per
     * scelta quei chunk, non agirebbe al primo tick del test. Se le entita' ci sono gia', il corpo parte subito, come
     * sempre; altrimenti una sequenza del test riguarda a ogni tick e fa partire il corpo nel tick in cui ci sono, al
     * piu' dopo {@value #ENTITY_LOAD_TICKS} tick (presi dai {@value #MAX_TICKS} del test); se non arrivano il test
     * fallisce e dice quali chunk mancano.
     */
    static void startWhenEntitiesLoaded(GameTestHelper helper, Consumer<GameTestHelper> test) {
        if (chunksWithoutEntities(helper).isEmpty()) {
            test.accept(helper);
            return;
        }
        int[] waited = {0};
        helper.startSequence()
                .thenWaitUntil(() -> {
                    if (!chunksWithoutEntities(helper).isEmpty() && ++waited[0] < ENTITY_LOAD_TICKS) {
                        throw new GameTestAssertException("waiting for the entities of the test's chunks");
                    }
                })
                .thenExecute(() -> {
                    List<ChunkPos> missing = chunksWithoutEntities(helper);
                    if (!missing.isEmpty()) {
                        helper.fail("entities of chunks " + missing + " not loaded after " + ENTITY_LOAD_TICKS
                                + " ticks: the test did not start");
                    }
                    runInSequence(helper, test);
                });
    }

    /**
     * Il corpo del test dentro una sequenza: la sequenza fa fallire il test solo per un {@link GameTestAssertException}
     * e lascerebbe uscire dal tick del server ogni altra eccezione, che invece l'avvio normale del test raccoglie;
     * percio' qui diventa un fallimento del test, con l'eccezione come causa.
     */
    static void runInSequence(GameTestHelper helper, Consumer<GameTestHelper> test) {
        try {
            test.accept(helper);
        } catch (GameTestAssertException e) {
            throw e;
        } catch (RuntimeException e) {
            GameTestAssertException failure = new GameTestAssertException(e.toString());
            failure.initCause(e);
            throw failure;
        }
    }

    /** I chunk coperti dalla struttura del test le cui entita' non sono ancora caricate. */
    static List<ChunkPos> chunksWithoutEntities(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos a = helper.absolutePos(BlockPos.ZERO);
        BlockPos b = helper.absolutePos(new BlockPos(STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1));
        List<ChunkPos> missing = new ArrayList<>();
        for (int x = Math.min(a.getX(), b.getX()) >> 4; x <= Math.max(a.getX(), b.getX()) >> 4; x++) {
            for (int z = Math.min(a.getZ(), b.getZ()) >> 4; z <= Math.max(a.getZ(), b.getZ()) >> 4; z++) {
                if (!level.areEntitiesLoaded(ChunkPos.asLong(x, z))) {
                    missing.add(new ChunkPos(x, z));
                }
            }
        }
        return missing;
    }

    /** Il tick del server ({@code server.getTickCount()}): il {@code now} da dare alle regole di tempo della mod. */
    static long now(GameTestHelper helper) {
        return helper.getLevel().getServer().getTickCount();
    }

    /** Telaio del giocatore con sei pezzi Rottame nuovi e una cella della capacita' in config con {@code stored} RE. */
    static FrameState scrapState(ServerPlayer owner, int stored) {
        return scrapState(owner, stored, FrameBuild.STANDARD);
    }

    /** Come {@link #scrapState(ServerPlayer, int)}, con un telaio della corporatura data. */
    static FrameState scrapState(ServerPlayer owner, int stored, FrameBuild build) {
        FrameState state = ownedBy(owner, build);
        for (PieceSlot slot : PieceSlot.values()) {
            state.mount(scrapPiece(slot));
        }
        state.insertCell(new EnergyCell(RedstoneExoframes.config().energy.cellCapacity, stored));
        return state;
    }

    /** Fa entrare il giocatore in un {@link #scrapState} con {@link #wearFrameAt} ({@code stored} >= 1); il suo id. */
    static UUID wearScrap(GameTestHelper helper, ServerPlayer player, Vec3 relativeFeet, int stored) {
        return wearFrameAt(helper, player, scrapState(player, stored), relativeFeet);
    }

    /** La carica della cella del telaio indossato; {@link IllegalStateException} senza telaio o senza cella. */
    static int stored(ServerPlayer player) {
        EnergyCell cell = Compat.frameState().get(player).map(FrameState::cell)
                .orElseThrow(() -> new IllegalStateException("no worn frame with a cell"));
        return cell.stored();
    }

    /**
     * Porta a {@code stored} RE la cella del telaio indossato con {@code changeWorn} (cambio strutturale, sincronizza):
     * {@link IllegalStateException} senza telaio o senza cella.
     */
    static void setStored(ServerPlayer player, int stored) {
        boolean changed = Compat.frameState().changeWorn(player, s -> {
            EnergyCell cell = s.cell();
            if (cell == null) {
                throw new IllegalStateException("no cell in the worn frame");
            }
            s.insertCell(new EnergyCell(cell.capacity(), stored));
        });
        if (!changed) {
            throw new IllegalStateException("no worn frame");
        }
    }

    /** Il pezzo dello slot nel telaio indossato, null se vuoto; {@link IllegalStateException} senza telaio. */
    static Piece worn(ServerPlayer player, PieceSlot slot) {
        return Compat.frameState().get(player).orElseThrow(() -> new IllegalStateException("no worn frame"))
                .pieces().get(slot);
    }

    /** Riporto del danno dello slot nel telaio indossato, in millesimi; {@link IllegalStateException} senza telaio. */
    static int carry(ServerPlayer player, PieceSlot slot) {
        return Compat.frameState().get(player).orElseThrow(() -> new IllegalStateException("no worn frame"))
                .damageCarryMilli().getOrDefault(slot, 0);
    }

    /** Uno stack di cella con {@code stored} RE. */
    static ItemStack cell(int stored) {
        return CellItem.fromCell(new EnergyCell(RedstoneExoframes.config().energy.cellCapacity, stored));
    }

    /** La carica scritta nei dati dello stack. */
    static int energy(ItemStack stack) {
        return Compat.itemData().cellEnergy(stack);
    }

    /**
     * Il clic destro vero del gioco sul blocco relativo alla struttura, con la mano data e cio' che tiene: lo stesso
     * percorso di un giocatore ({@code ServerPlayerGameMode.useItemOn}: prima il blocco, poi l'oggetto in mano), sulla
     * faccia di sopra, al centro del blocco. Restituisce il risultato del gioco.
     */
    static InteractionResult clickBlock(GameTestHelper helper, ServerPlayer player, BlockPos relative,
            InteractionHand hand) {
        BlockPos abs = helper.absolutePos(relative);
        return player.gameMode.useItemOn(player, helper.getLevel(), player.getItemInHand(hand), hand,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
    }

    /**
     * Apre la stazione per il giocatore come la apre il clic sul server, ma senza la rete: cerca il telaio con la
     * ricerca del clic ({@link StationFinder#find}), che deve trovarlo ({@code FOUND}, altrimenti il test fallisce), e
     * costruisce il menu del server con il costruttore che il clic vero usa attraverso {@code StationMenu.provider},
     * con l'apertura del clic ({@link StationMenu#opening}), per la stazione con la meta' principale in
     * {@code relativeMain} (relativa alla struttura), con l'id {@link #STATION_MENU_ID}; lo mette in
     * {@code player.containerMenu} e lo restituisce. Il menu non si apre dalla rete del loader perche' i loader non lo
     * permettono al giocatore finto: su Fabric aprire un tipo di menu "esteso" con {@code ServerPlayer.openMenu} del
     * gioco base lancia, e su NeoForge il pacchetto dell'apertura con i dati extra, che non e' del gioco base, si
     * rifiuta verso una connessione senza canali negoziati come quella del giocatore finto. Senza sincronizzatore il
     * menu lavora sul server come quello vero (pulsanti, {@code stillValid}, {@code broadcastChanges}, chiusura) e non
     * manda pacchetti di slot ne' di dati del menu; la vista del telaio parte da {@code broadcastChanges} con
     * {@code Net}, che su NeoForge 1.21.1 salta il giocatore finto, e il menu conta i suoi invii
     * ({@code viewsSent}). Che il clic apra davvero la schermata lo prova il client vero (tools/client/m4a_shots.sh).
     */
    static StationMenu openStation(GameTestHelper helper, ServerPlayer player, BlockPos relativeMain) {
        ServerLevel level = helper.getLevel();
        BlockPos main = helper.absolutePos(relativeMain);
        StationFinder.Result found = StationFinder.find(player, level, main, level.getBlockState(main));
        helper.assertTrue(found.outcome() == StationFinder.Outcome.FOUND, "the station at " + relativeMain
                + " found no frame for " + player.getGameProfile().getName() + ": " + found);
        PlacedFrame frame = found.frameId().flatMap(id -> Compat.frameState().placed(level.getServer(), id))
                .orElse(null);
        helper.assertTrue(frame != null, "the frame found by the station is not placed: " + found);
        StationMenu menu = new StationMenu(STATION_MENU_ID, player.getInventory(), level,
                StationMenu.opening(player, main, frame));
        player.containerMenu = menu;
        return menu;
    }

    /**
     * Un telaio con lo stato dato con i piedi sopra la meta' principale della stazione in {@code relativeMain}
     * (relativa alla struttura), al centro del blocco, con yaw 0 ({@link #placeFrame}).
     */
    static ExoframeEntity frameOnStation(GameTestHelper helper, FrameState state, BlockPos relativeMain) {
        return placeFrame(helper, state, new Vec3(relativeMain.getX() + 0.5, relativeMain.getY() + 1,
                relativeMain.getZ() + 0.5), 0f);
    }

    /**
     * Il pulsante {@code buttonId} del menu {@code containerId} premuto dal giocatore come lo preme il client: il
     * pacchetto del gioco base passa dal suo gestore sul server, con i suoi controlli (l'id del menu aperto, lo
     * spettatore, {@code stillValid}) e il {@code broadcastChanges} finale.
     */
    static void pressButton(ServerPlayer player, int containerId, int buttonId) {
        player.connection.handleContainerButtonClick(new ServerboundContainerButtonClickPacket(containerId, buttonId));
    }

    /** {@link StationActions#press} del giocatore sul menu deve dare {@code expected}. */
    static void assertPress(GameTestHelper helper, StationMenu menu, ServerPlayer player, int button,
            StationActions.Outcome expected) {
        StationActions.Outcome outcome = StationActions.press(menu, player, button);
        helper.assertTrue(outcome == expected, "button " + button + " of " + player.getGameProfile().getName()
                + " gave " + outcome + ", expected " + expected);
    }

    /** Uno stato di un telaio di oggi del giocatore con i pezzi Rottame nuovi degli slot dati. */
    static FrameState withPieces(ServerPlayer owner, PieceSlot... slots) {
        return withPieces(owner, FrameBuild.STANDARD, slots);
    }

    /** Come {@link #withPieces(ServerPlayer, PieceSlot...)}, con un telaio della corporatura data. */
    static FrameState withPieces(ServerPlayer owner, FrameBuild build, PieceSlot... slots) {
        FrameState state = ownedBy(owner, build);
        for (PieceSlot slot : slots) {
            state.mount(scrapPiece(slot));
        }
        return state;
    }

    /** Lo stato del giocatore con i pezzi Rottame degli slot dati, tutti con la durata data su 180. */
    static FrameState scrapAt(ServerPlayer owner, int durability, PieceSlot... slots) {
        FrameState state = ownedBy(owner);
        for (PieceSlot slot : slots) {
            state.mount(new Piece(slot, Tier.SCRAP, 180, durability));
        }
        return state;
    }

    /**
     * Il pulsante che dipinge quella regione della scelta con la tinta 0-15, o che con {@link DyePalette#DYES} la
     * riporta al colore del livello: i numeri della tabella di design §5.6, 32-48 per il primario e 64-80 per il
     * secondario, scritti qui e non chiesti a {@code StationAction}, che e' fra cio' che i test provano.
     */
    static int paintButton(PaintRegion region, int dye) {
        return (region == PaintRegion.PRIMARY ? 32 : 64) + dye;
    }

    /** La risposta della stazione con il numero, la chiave e gli argomenti dati. */
    static Optional<StationView.Reply> reply(int serial, String key, StationView.ReplyArg... args) {
        return Optional.of(new StationView.Reply(serial, key, List.of(args)));
    }

    /**
     * Cio' che si controlla dopo un pulsante che si paga, oltre al record (design M4 §5.6 e §19.3): quanti oggetti del
     * tipo con cui si paga restano a chi ha premuto ({@link #countPayable}), la risposta del suo menu, i suoni del
     * banco e nessun messaggio della mod arrivato a lui: le risposte stanno nel menu, mai sulla barra delle azioni.
     */
    static void assertAfter(GameTestHelper helper, Bench bench, ServerPlayer player, StationMenu menu, Item paid,
            int left, Optional<StationView.Reply> reply, List<FrameSounds.Sound> sounds, String when) {
        String name = player.getGameProfile().getName();
        helper.assertTrue(countPayable(player, paid) == left, when + " " + name + " has " + countPayable(player, paid)
                + " " + paid + ", expected " + left);
        helper.assertTrue(menu.reply().equals(reply), when + " the reply of " + name + " is " + menu.reply()
                + ", expected " + reply);
        bench.assertSounds(sounds, when);
        helper.assertTrue(modMessages(player) == 0, when + " the messages to " + name + " are "
                + Compat.gameTests().messagesTo(player));
    }

    /** Svuota i tre preset di colori del giocatore: nel dato del mondo, comune a tutti i test, non resta nulla. */
    static void forgetPresets(MinecraftServer server, UUID player) {
        for (int preset = 0; preset < StationView.PaintInfo.PRESETS; preset++) {
            Compat.presets().save(server, player, preset, ColorPreset.EMPTY);
        }
    }

    /** Il record ha i pezzi degli slot dati, con quelle durate, e nessun altro. */
    static void assertDurabilities(GameTestHelper helper, ExoframeEntity frame, Map<PieceSlot, Integer> expected,
            String when) {
        Map<PieceSlot, Integer> actual = new TreeMap<>();
        recordState(helper, frame).pieces().forEach((slot, piece) -> actual.put(slot, piece.durability()));
        helper.assertTrue(actual.equals(expected), when + " the record has the durabilities " + actual
                + ", expected " + new TreeMap<>(expected));
    }

    /**
     * Il pezzo dello slot ha quei due colori, {@link Appearance#UNPAINTED} per quello del livello, nel record e nel
     * riassunto dell'entita' insieme: un telaio dipinto nel registro e uguale a prima nel mondo e' un errore (design M4
     * §21.3, punto 7, lettera f). Il riassunto di un'entita' appena nata e' nudo fino al suo primo tick, o a un cambio
     * fatto dalla stazione.
     */
    static void assertColours(GameTestHelper helper, ExoframeEntity frame, PieceSlot slot, int primary, int secondary,
            String when) {
        Colors expected = new Colors(primary, secondary);
        Colors recorded = PaintPlan.mounted(recordState(helper, frame)).get(slot);
        PieceLook look = frame.summary().pieces().get(slot);
        Colors shown = look == null ? null : Colors.of(look.appearance());
        helper.assertTrue(expected.equals(recorded) && expected.equals(shown), when + " the piece in " + slot + " has "
                + recorded + " in the record and " + shown + " on the entity, expected " + expected);
    }

    /** Il record piazzato del telaio, che deve esserci. */
    static PlacedFrame placedRecord(GameTestHelper helper, ExoframeEntity frame) {
        PlacedFrame record = Compat.frameState().placed(helper.getLevel().getServer(), frame.frameId()).orElse(null);
        helper.assertTrue(record != null, "frame " + frame.frameId() + " is not placed");
        return record;
    }

    /**
     * Quanti messaggi della mod (le chiavi {@code message.redstone_exoframes.}) sono arrivati al giocatore finto: gli
     * altri messaggi di sistema non contano, perche' l'ingresso di ogni giocatore finto, anche di un altro test, ne
     * manda uno a tutti.
     */
    static int modMessages(ServerPlayer player) {
        String prefix = "message." + RedstoneExoframes.MOD_ID + ".";
        int count = 0;
        for (Component message : Compat.gameTests().messagesTo(player)) {
            if (message.getContents() instanceof TranslatableContents contents
                    && contents.getKey().startsWith(prefix)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Posa con {@code helper.setBlock} una stazione con il fronte verso {@code facing}: la meta' principale in
     * {@code relativeMain} (relativa alla struttura), poi la laterale accanto, verso
     * {@code facing.getCounterClockWise()} (alla destra di chi guarda il fronte, come la posa l'oggetto). Restituisce
     * la posizione relativa della laterale. Per toglierla, prima la principale: la laterale rimasta sola diventa aria
     * senza bottino, mentre una principale rimasta sola diventerebbe aria lasciando a terra una stazione.
     */
    static BlockPos placeStation(GameTestHelper helper, BlockPos relativeMain, Direction facing) {
        BlockState main = ModBlocks.STATION.get().defaultBlockState().setValue(StationBlock.FACING, facing);
        BlockPos relativeSide = relativeMain.relative(facing.getCounterClockWise());
        helper.setBlock(relativeMain, main);
        helper.setBlock(relativeSide, main.setValue(StationBlock.PART, StationPart.SIDE));
        return relativeSide;
    }

    /** Quante stazioni ci sono a terra nel riquadro della struttura: la somma dei conti degli oggetti stazione. */
    static int stationsOnTheGround(GameTestHelper helper) {
        int count = 0;
        for (ItemEntity drop : itemsIn(helper)) {
            if (drop.getItem().is(ModItems.STATION.get())) {
                count += drop.getItem().getCount();
            }
        }
        return count;
    }

    /** Gli oggetti a terra dentro il riquadro della struttura del test ({@link #structureBox}). */
    static List<ItemEntity> itemsIn(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, structureBox(helper));
    }

    /** Il riquadro assoluto della struttura del test ({@value #STRUCTURE_SIZE} blocchi per lato), ruotata o no. */
    static AABB structureBox(GameTestHelper helper) {
        BlockPos a = helper.absolutePos(BlockPos.ZERO);
        BlockPos b = helper.absolutePos(new BlockPos(STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1, STRUCTURE_SIZE - 1));
        return new AABB(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()),
                Math.max(a.getX(), b.getX()) + 1, Math.max(a.getY(), b.getY()) + 1, Math.max(a.getZ(), b.getZ()) + 1);
    }

    /**
     * Nove stack per una griglia 3x3 del banco da lavoro, per righe, in una lista nuova che chi chiama puo' cambiare:
     * al piu' tre righe, ciascuna da uno a tre caratteri, riempite a destra e in basso con il vuoto. {@code I} lingotto
     * di ferro, {@code C} lingotto di rame, {@code R} blocco di redstone, {@code r} polvere di redstone, {@code Q}
     * quarzo, {@code B} blocco di ferro, {@code K} blocco di rame, {@code A} incudine, {@code _} vuoto: le lettere
     * delle forme di design §12.12 e, per il pesante e la stazione, di design exoframe pesante §12.9.
     * {@link IllegalArgumentException} per un altro carattere, per una riga vuota o troppo lunga e per piu' di tre
     * righe.
     */
    static List<ItemStack> craftingGrid(String... rows) {
        if (rows.length > CRAFTING_GRID_SIDE) {
            throw new IllegalArgumentException(rows.length + " rows do not fit a crafting grid");
        }
        List<ItemStack> grid = new ArrayList<>();
        for (int row = 0; row < CRAFTING_GRID_SIDE; row++) {
            String cells = row < rows.length ? rows[row] : "_";
            if (cells.isEmpty() || cells.length() > CRAFTING_GRID_SIDE) {
                throw new IllegalArgumentException("crafting row '" + cells + "' is not one to three characters");
            }
            for (int column = 0; column < CRAFTING_GRID_SIDE; column++) {
                char letter = column < cells.length() ? cells.charAt(column) : '_';
                grid.add(switch (letter) {
                    case 'I' -> new ItemStack(Items.IRON_INGOT);
                    case 'C' -> new ItemStack(Items.COPPER_INGOT);
                    case 'R' -> new ItemStack(Items.REDSTONE_BLOCK);
                    case 'r' -> new ItemStack(Items.REDSTONE);
                    case 'Q' -> new ItemStack(Items.QUARTZ);
                    case 'B' -> new ItemStack(Items.IRON_BLOCK);
                    case 'K' -> new ItemStack(Items.COPPER_BLOCK);
                    case 'A' -> new ItemStack(Items.ANVIL);
                    case '_' -> ItemStack.EMPTY;
                    default -> throw new IllegalArgumentException("unknown crafting letter '" + letter + "' in '"
                            + cells + "'");
                });
            }
        }
        return grid;
    }

    /**
     * Vasca: {@code fluid} fra gli angoli relativi dati (compresi), bordo di vetro, pavimento di pietra sotto; bordo e
     * pavimento (un blocco oltre gli angoli) devono stare dentro la struttura.
     */
    static void fillPool(GameTestHelper helper, BlockPos from, BlockPos to, BlockState fluid) {
        int minX = Math.min(from.getX(), to.getX());
        int minY = Math.min(from.getY(), to.getY());
        int minZ = Math.min(from.getZ(), to.getZ());
        int maxX = Math.max(from.getX(), to.getX());
        int maxY = Math.max(from.getY(), to.getY());
        int maxZ = Math.max(from.getZ(), to.getZ());
        for (int x = minX - 1; x <= maxX + 1; x++) {
            for (int z = minZ - 1; z <= maxZ + 1; z++) {
                helper.setBlock(new BlockPos(x, minY - 1, z), Blocks.STONE);
                boolean wall = x < minX || x > maxX || z < minZ || z > maxZ;
                for (int y = minY; wall && y <= maxY; y++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.GLASS);
                }
            }
        }
        // il fluido per ultimo, con pavimento e pareti gia' al loro posto
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    helper.setBlock(new BlockPos(x, y, z), fluid);
                }
            }
        }
    }

    /**
     * Il banco di un test della stazione (design M4 §19.4, scelta 15), per i test dei pulsanti
     * ({@code StationActionGameTests}), della riparazione ({@code RepairGameTests}), della vernice
     * ({@code PaintGameTests}), dei preset di colori ({@code PresetGameTests}), dei moduli
     * ({@code StationModuleGameTests}) e della vista di un pesante ({@code StationMenuGameTests}): la stazione dei test
     * posata con il fronte a nord, con la meta' principale in
     * {@link #MAIN}; il giocatore A in sopravvivenza due blocchi a sud ({@link #STAND}), rivolto a nord; i suoni di
     * {@link FrameSounds} registrati nel riquadro della struttura; e cio' che il test aggiunge (altri giocatori, di
     * solito in {@link #OTHER_STAND}, e telai). {@link #run} esegue il corpo del test: se il corpo non ha messo un
     * ultimo passo ({@link #last}) pulisce e chiude il test con successo subito; un passo intermedio ({@link #then}) o
     * il corpo che fallisce puliscono, e l'ultimo passo pulisce sempre. Pulire chiude i menu con il cursore vuoto (cio'
     * che resta sul cursore tornerebbe in un inventario che puo' essere pieno, o cadrebbe), svuota il cursore del menu
     * dell'inventario, gli inventari e i preset di colori dei giocatori ({@link #forgetPresets}), toglie i telai, i
     * loro record, gli oggetti a terra nella struttura e le due meta' della stazione.
     */
    static final class Bench {
        /** Dove sta la meta' principale della stazione dei test, relativa alla struttura. */
        static final BlockPos MAIN = new BlockPos(3, 1, 3);

        /** Dove stanno i piedi del giocatore A, relativo alla struttura: due blocchi a sud della stazione. */
        static final Vec3 STAND = new Vec3(3.5, 1.0, 5.5);

        /** Dove stanno i piedi di un secondo giocatore, relativo alla struttura: accanto ad A, a ovest. */
        static final Vec3 OTHER_STAND = new Vec3(2.5, 1.0, 5.5);

        final GameTestHelper helper;
        final BlockPos side;
        final FrameSounds.Recording sounds;
        /** Il giocatore A: in sopravvivenza, in {@link #STAND}, rivolto a nord. */
        final ServerPlayer a;
        final List<ServerPlayer> players = new ArrayList<>();
        final List<ExoframeEntity> frames = new ArrayList<>();
        boolean lastScheduled;
        boolean cleaned;

        Bench(GameTestHelper helper) {
            this.helper = helper;
            this.side = placeStation(helper, MAIN, Direction.NORTH);
            this.sounds = FrameSounds.record(helper.getLevel(), structureBox(helper));
            this.a = player(STAND);
        }

        /** Un giocatore finto in sopravvivenza con i piedi nel punto relativo alla struttura, rivolto a nord. */
        ServerPlayer player(Vec3 feet) {
            return join(Compat.gameTests().mockServerPlayer(helper), feet);
        }

        /**
         * Un operatore finto ({@code GameTests.operatorPlayer}: livello di permesso 2, e {@code isCreative()} che segue
         * la modalita' di gioco) in sopravvivenza, con i piedi nel punto relativo alla struttura, rivolto a nord.
         */
        ServerPlayer operator(Vec3 feet) {
            return join(Compat.gameTests().operatorPlayer(helper), feet);
        }

        /** Il giocatore nel banco: la pulizia lo riguarda; in sopravvivenza, nel punto dato, rivolto a nord. */
        ServerPlayer join(ServerPlayer player, Vec3 feet) {
            players.add(player);
            player.setGameMode(GameType.SURVIVAL);
            standFacingNorth(helper, player, feet);
            return player;
        }

        /** Un telaio con lo stato dato sopra la meta' principale ({@code frameOnStation}). */
        ExoframeEntity frame(FrameState state) {
            return adopt(frameOnStation(helper, state, MAIN));
        }

        /** Un'entita' telaio che il test ha fatto da se': la pulizia toglie lei e il suo record. */
        ExoframeEntity adopt(ExoframeEntity frame) {
            frames.add(frame);
            return frame;
        }

        /** Il menu del giocatore sulla stazione dei test ({@code openStation}). */
        StationMenu open(ServerPlayer player) {
            return openStation(helper, player, MAIN);
        }

        /** I suoni registrati devono essere quelli attesi, in ordine. */
        void assertSounds(List<FrameSounds.Sound> expected, String when) {
            List<FrameSounds.Sound> heard = sounds.sounds();
            helper.assertTrue(heard.equals(expected), when + " the sounds are " + heard + ", expected " + expected);
        }

        /** Esegue il corpo del test, come dice {@link Bench}. */
        void run(Runnable body) {
            boolean ran = false;
            try {
                body.run();
                ran = true;
            } finally {
                if (!ran) {
                    cleanUp();
                }
            }
            if (!lastScheduled) {
                cleanUp();
                helper.succeed();
            }
        }

        /** Un passo intermedio del test, {@code delay} tick dopo il corpo: se fallisce, pulisce. */
        void then(int delay, Consumer<GameTestHelper> step) {
            helper.runAfterDelay(delay, () -> runInSequence(helper, h -> {
                boolean passed = false;
                try {
                    step.accept(h);
                    passed = true;
                } finally {
                    if (!passed) {
                        cleanUp();
                    }
                }
            }));
        }

        /**
         * L'ultimo passo del test, {@code delay} tick dopo il corpo: pulisce comunque e, se e' passato, chiude il test.
         */
        void last(int delay, Consumer<GameTestHelper> step) {
            lastScheduled = true;
            helper.runAfterDelay(delay, () -> runInSequence(helper, h -> {
                try {
                    step.accept(h);
                } finally {
                    cleanUp();
                }
                h.succeed();
            }));
        }

        /**
         * Chiude i menu dei giocatori con il cursore vuoto, toglie i telai, i loro record e le due meta' della
         * stazione: nella pulizia, o a meta' di un test che continua senza; ripeterlo non fa danni.
         */
        void removeStationAndFrames() {
            for (ServerPlayer player : players) {
                if (player.containerMenu != player.inventoryMenu) {
                    player.containerMenu.setCarried(ItemStack.EMPTY);
                    player.closeContainer();
                }
            }
            MinecraftServer server = helper.getLevel().getServer();
            for (ExoframeEntity frame : frames) {
                removeFrame(server, frame);
            }
            helper.setBlock(MAIN, Blocks.AIR);
            helper.setBlock(side, Blocks.AIR);
        }

        /**
         * Toglie tutto cio' che il test ha messo, una volta sola: anche il cursore del menu dell'inventario, che un
         * test puo' riempire senza aprire la stazione.
         */
        void cleanUp() {
            if (cleaned) {
                return;
            }
            cleaned = true;
            sounds.close();
            removeStationAndFrames();
            for (ServerPlayer player : players) {
                player.inventoryMenu.setCarried(ItemStack.EMPTY);
                player.getInventory().clearContent();
                forgetPresets(helper.getLevel().getServer(), player.getUUID());
            }
            for (ItemEntity drop : itemsIn(helper)) {
                drop.discard();
            }
        }
    }
}
