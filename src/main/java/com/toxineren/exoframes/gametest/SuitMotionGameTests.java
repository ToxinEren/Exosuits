package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.GameTests.Kind;
import com.toxineren.exoframes.compat.GameTests.Sent;
import com.toxineren.exoframes.content.ModEntities;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Il primo istante dentro e fuori dal telaio (design M4 §23.3, §23.7). Telaio e tuta si danno il cambio nello stesso
 * tick, e prima arriva cio' che compare, poi sparisce cio' che c'era: l'ordine si legge nei pacchetti che partono per
 * chi entra, esce o muore e per chi lo guarda ({@link GameTests#packetsTo}). Che cosa se ne vede sullo schermo lo
 * guardano i filmati di {@code tools/client/m4e_shots.sh}. Le regole comuni a tutte le classi di test e gli aiuti
 * stanno in {@link GameTestKit}.
 */
public final class SuitMotionGameTests {
    /** Dove sta il telaio, relativo alla struttura: in mezzo al pavimento di {@link #onStage}. */
    private static final Vec3 SPOT = new Vec3(3.5, 1.0, 3.5);
    /** Dove sta chi entra prima di entrare: davanti al telaio, che guarda a nord. */
    private static final Vec3 OUTSIDE = new Vec3(3.5, 1.0, 1.5);
    /** Dove sta chi guarda. */
    private static final Vec3 LOOKOUT = new Vec3(6.5, 1.0, 6.5);

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public SuitMotionGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "enterSendsTheSuitBeforeTheFrameGoes", SuitMotionGameTests::enterSendsTheSuitBeforeTheFrameGoes);
        add(tests, "exitSendsTheFrameBeforeTheSlots", SuitMotionGameTests::exitSendsTheFrameBeforeTheSlots);
        add(tests, "deathSendsTheFrameBeforeTheSlots", SuitMotionGameTests::deathSendsTheFrameBeforeTheSlots);
        add(tests, "newbornFrameStandsStraight", SuitMotionGameTests::newbornFrameStandsStraight);
        return tests;
    }

    /**
     * Entrando, nello stesso tick e una volta sola, a chi entra e a chi guarda: prima i quattro slot di chi entra, con
     * i segnaposto che indossa, poi il telaio sparisce. A chi entra gli slot arrivano quando il server lo ha gia' messo
     * al posto del telaio, cosi' la tuta non compare dove ha cliccato.
     */
    private static void enterSendsTheSuitBeforeTheFrameGoes(GameTestHelper helper) {
        onStage(helper, stage -> {
            ServerPlayer wearer = stage.wearer();
            stage.forgetPackets();

            helper.assertTrue(FrameEntry.enter(wearer, stage.frame()), "enter refused");

            assertPlaceholdersWorn(helper, wearer);
            Map<EquipmentSlot, ItemStack> suit = new EnumMap<>(EquipmentSlot.class);
            ARMOR_SLOTS.forEach(slot -> suit.put(slot, wearer.getItemBySlot(slot)));
            for (ServerPlayer player : stage.players()) {
                int slots = stage.onlyOne(player, Kind.EQUIPMENT, wearer);
                stage.assertSlots(player, slots, suit);
                stage.assertBefore(player, slots, stage.onlyOne(player, Kind.REMOVE_ENTITY, stage.frame()));
            }
            stage.assertBefore(wearer, stage.onlyOne(wearer, Kind.POSITION, wearer),
                    stage.onlyOne(wearer, Kind.EQUIPMENT, wearer));
        });
    }

    /**
     * Uscendo, nello stesso tick e una volta sola, a chi esce e a chi guarda: prima il telaio compare, poi i quattro
     * slot com'erano prima della tuta, qui l'elmo di ferro custodito all'ingresso e gli altri tre vuoti. A chi esce
     * arrivano prima del passo fuori dal telaio (il pavimento attorno c'e'), cosi' la tuta non si sposta con lui.
     */
    private static void exitSendsTheFrameBeforeTheSlots(GameTestHelper helper) {
        onStage(helper, stage -> {
            ServerPlayer wearer = stage.wearer();
            ItemStack helmet = stage.enterWithAHelmet();
            stage.forgetPackets();

            helper.assertTrue(FrameEntry.exit(wearer), "exit refused");

            stage.assertFrameThenSlots(helmet);
            stage.assertBefore(wearer, stage.onlyOne(wearer, Kind.EQUIPMENT, wearer),
                    stage.onlyOne(wearer, Kind.POSITION, wearer));
        });
    }

    /**
     * Morendo nel telaio, passando dalla morte del gioco ({@code kill}): come all'uscita prima il telaio compare e poi
     * partono i quattro slot, tutti vuoti, perche' l'elmo di ferro resta custodito nel telaio.
     */
    private static void deathSendsTheFrameBeforeTheSlots(GameTestHelper helper) {
        onStage(helper, stage -> {
            stage.enterWithAHelmet();
            stage.forgetPackets();

            stage.wearer().kill();

            helper.assertTrue(stage.wearer().isDeadOrDying(), "the player did not die");
            stage.assertFrameThenSlots(ItemStack.EMPTY);
        });
    }

    /**
     * Il telaio nasce dritto (design M4 §23.3): un'entita' nuova, rifatta come la rifa' un client dal pacchetto di
     * nascita di un telaio piazzato verso nord, prima di ogni tick ha lo yaw del tick prima uguale a quello di adesso.
     * Finche' non fa un tick il gioco la disegna fra i due, e con il primo rimasto a 0 si vedrebbe girata.
     */
    private static void newbornFrameStandsStraight(GameTestHelper helper) {
        try {
            ExoframeEntity placed = placeFrame(helper, new FrameState(RedstoneExoframes.config(), FrameBuild.STANDARD),
                    SPOT, 180f);
            ExoframeEntity newborn = new ExoframeEntity(ModEntities.EXOFRAME.get(), helper.getLevel());

            newborn.recreateFromPacket(new ClientboundAddEntityPacket(placed.getId(), placed.getUUID(), placed.getX(),
                    placed.getY(), placed.getZ(), placed.getXRot(), placed.getYRot(), placed.getType(), 0,
                    placed.getDeltaMovement(), placed.getYHeadRot()));

            helper.assertTrue(newborn.position().equals(placed.position()) && Math.abs(newborn.getYRot()) == 180f,
                    "premise: the newborn frame does not face north where the placed one stands: "
                            + newborn.position() + " yaw " + newborn.getYRot());
            helper.assertTrue(newborn.yRotO == newborn.getYRot(), "before its first tick the newborn frame is drawn "
                    + "between yaw " + newborn.yRotO + " and " + newborn.getYRot());
        } finally {
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * La scena dei test sui pacchetti: un pavimento, chi guarda, chi entra e, davanti a lui, un telaio carico e suo. Il
     * corpo del test gira due tick dopo la nascita dei due giocatori, quando il server ha mandato loro i chunk attorno
     * ({@link GameTests#acknowledgeChunks}); {@code ServerChunkCache.move} aggancia allora ognuno a chi era gia' li', e
     * solo dopo si piazza il telaio, che chi guarda deve aver visto comparire: se no un ordine sbagliato passerebbe a
     * vuoto. Alla fine, anche se il test fallisce, telai, record e oggetti se ne vanno.
     */
    private static void onStage(GameTestHelper helper, Consumer<Stage> body) {
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        ServerPlayer watcher = arrive(helper, LOOKOUT);
        ServerPlayer wearer = arrive(helper, OUTSIDE);
        helper.runAfterDelay(2, () -> runInSequence(helper, h -> {
            ServerLevel level = h.getLevel();
            level.getChunkSource().move(watcher);
            level.getChunkSource().move(wearer);
            ExoframeEntity frame = placeFrame(h, charged(ownedBy(wearer)), SPOT, 180f);
            Stage stage = new Stage(h, watcher, wearer, frame);
            try {
                stage.onlyOne(watcher, Kind.ADD_ENTITY, frame);
                body.accept(stage);
            } finally {
                leaveTestFrame(wearer);
                Compat.frameState().takeStowedOfPlaced(level.getServer(), frame.frameId());
                removeFramesAndDrops(h);
                wearer.getInventory().clearContent();
            }
            h.succeed();
        }));
    }

    /** Un giocatore finto in sopravvivenza con i piedi nel punto relativo alla struttura, che conferma i suoi chunk. */
    private static ServerPlayer arrive(GameTestHelper helper, Vec3 feet) {
        ServerPlayer player = Compat.gameTests().mockServerPlayer(helper);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 spot = helper.absoluteVec(feet);
        player.moveTo(spot.x, spot.y, spot.z, 0f, 0f);
        Compat.gameTests().acknowledgeChunks(player);
        return player;
    }

    /** La scena di {@link #onStage}, con cio' che i test ci fanno e ci leggono. */
    private record Stage(GameTestHelper helper, ServerPlayer watcher, ServerPlayer wearer, ExoframeEntity frame) {
        List<ServerPlayer> players() {
            return List.of(watcher, wearer);
        }

        /** I due giocatori ricominciano da qui: si chiama subito prima di cio' che il test prova. */
        void forgetPackets() {
            players().forEach(Compat.gameTests()::forgetPackets);
        }

        /** Chi entra entra con un elmo di ferro consumato, che il telaio custodisce; da' l'elmo. */
        ItemStack enterWithAHelmet() {
            ItemStack helmet = new ItemStack(Items.IRON_HELMET);
            helmet.setDamageValue(5);
            wearer.setItemSlot(EquipmentSlot.HEAD, helmet.copy());
            helper.assertTrue(FrameEntry.enter(wearer, frame), "enter refused");
            return helmet;
        }

        /**
         * Il posto, fra i pacchetti mandati al giocatore dall'ultimo {@link #forgetPackets}, dell'unico di quel tipo
         * che parla di quell'entita'. Il test fallisce se manca, se ce n'e' piu' d'uno o se non e' di questo tick.
         */
        int onlyOne(ServerPlayer to, Kind kind, Entity about) {
            List<Sent> sent = Compat.gameTests().packetsTo(to);
            List<Integer> found = new ArrayList<>();
            for (int i = 0; i < sent.size(); i++) {
                if (sent.get(i).kind() == kind && sent.get(i).entityId() == about.getId()) {
                    found.add(i);
                }
            }
            helper.assertTrue(found.size() == 1, name(to) + " was sent " + found.size() + " " + kind + " of "
                    + about + ", expected 1, in " + sent);
            long time = sent.get(found.get(0)).gameTime();
            helper.assertTrue(time == helper.getLevel().getGameTime(), name(to) + " was sent " + kind + " of " + about
                    + " at " + time + ", not in this tick, " + helper.getLevel().getGameTime());
            return found.get(0);
        }

        /** I due posti di {@link #onlyOne} sono in quest'ordine. */
        void assertBefore(ServerPlayer to, int first, int second) {
            helper.assertTrue(first < second, name(to) + " was sent them the other way round: "
                    + Compat.gameTests().packetsTo(to));
        }

        /** Il pacchetto in quel posto porta i quattro slot dell'armatura, e nient'altro, con questi stack. */
        void assertSlots(ServerPlayer to, int place, Map<EquipmentSlot, ItemStack> expected) {
            Map<?, ?> slots = (Map<?, ?>) Compat.gameTests().packetsTo(to).get(place).detail();
            helper.assertTrue(slots.keySet().equals(expected.keySet()) && expected.entrySet().stream().allMatch(
                    slot -> ItemStack.matches((ItemStack) slots.get(slot.getKey()), slot.getValue())),
                    name(to) + " was sent the slots " + slots + ", expected " + expected);
        }

        /**
         * A tutti e due, dopo l'uscita o la morte: il telaio, rinato con la sua identita', compare prima dei quattro
         * slot di chi lo ha lasciato, con {@code helmet} in testa e gli altri tre vuoti.
         */
        void assertFrameThenSlots(ItemStack helmet) {
            Entity left = helper.getLevel().getEntity(frame.frameId());
            helper.assertTrue(left instanceof ExoframeEntity && left != frame, "no new frame was left: " + left);
            Map<EquipmentSlot, ItemStack> bare = new EnumMap<>(EquipmentSlot.class);
            ARMOR_SLOTS.forEach(slot -> bare.put(slot, slot == EquipmentSlot.HEAD ? helmet : ItemStack.EMPTY));
            for (ServerPlayer player : players()) {
                int slots = onlyOne(player, Kind.EQUIPMENT, wearer);
                assertSlots(player, slots, bare);
                assertBefore(player, onlyOne(player, Kind.ADD_ENTITY, left), slots);
            }
        }

        private String name(ServerPlayer player) {
            return player == watcher ? "the watcher" : "the wearer";
        }
    }
}
