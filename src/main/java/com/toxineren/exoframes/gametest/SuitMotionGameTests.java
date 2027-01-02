package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.GameTests.Kind;
import com.toxineren.exoframes.compat.GameTests.Sent;
import com.toxineren.exoframes.compat.GameTests.Slide;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.content.ModEntities;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.DebugOpening;
import com.toxineren.exoframes.frame.DebugOpeningPacket;
import com.toxineren.exoframes.frame.DebugWear;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.FrameInteractions;
import com.toxineren.exoframes.frame.SlotGuard;
import com.toxineren.exoframes.frame.SuitMotion;
import com.toxineren.exoframes.frame.SuitMotionPacket;
import com.toxineren.exoframes.frame.SuitSize;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Il primo istante dentro e fuori dal telaio (design M4 §23.3, §23.7). Telaio e tuta si danno il cambio nello stesso
 * tick, e prima arriva cio' che compare, poi sparisce cio' che c'era; all'ingresso in un pacco solo (§23.12). Si legge
 * nei pacchetti che partono per chi entra, esce o muore e per chi lo guarda ({@link GameTests#packetsTo}). Il gestore
 * dell'annuncio nel gioco gira sul client; e' codice comune, e qui lo si chiama sul server con un giocatore finto. Che
 * cosa si vede sullo schermo lo guardano i filmati di {@code tools/client/m4e_shots.sh}; che cosa vede un altro
 * giocatore, nessuno dei due. Le regole comuni a tutte le classi di test e gli aiuti stanno in {@link GameTestKit}.
 */
public final class SuitMotionGameTests {
    /** Dove sta il telaio, relativo alla struttura: in mezzo al pavimento di {@link #onStage}. */
    private static final Vec3 SPOT = new Vec3(3.5, 1.0, 3.5);
    /** Dove sta chi entra prima di entrare: davanti al telaio, che guarda a nord. */
    private static final Vec3 OUTSIDE = new Vec3(3.5, 1.0, 1.5);
    /** Dove sta chi guarda. */
    private static final Vec3 LOOKOUT = new Vec3(6.5, 1.0, 6.5);
    /** La barca da cui scende chi riceve un annuncio, a cinque blocchi dal posto dell'annuncio, {@link #LOOKOUT}. */
    private static final Vec3 MOORING = new Vec3(2.5, 1.0, 3.5);
    /** Lo yaw dell'annuncio, e quello di chi lo riceve: girato di 180 gradi. */
    private static final float STRAIGHT = 90f;
    private static final float ASKEW = -90f;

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
        add(tests, "enterAnnouncesOnceWithinRange", SuitMotionGameTests::enterAnnouncesOnceWithinRange);
        add(tests, "refusedEnterAnnouncesNothing", SuitMotionGameTests::refusedEnterAnnouncesNothing);
        add(tests, "debugWearAnnouncesNothing", SuitMotionGameTests::debugWearAnnouncesNothing);
        add(tests, "slotRepairAnnouncesNothing", SuitMotionGameTests::slotRepairAnnouncesNothing);
        add(tests, "announcedPlayerStandsStraightInTheFrame",
                SuitMotionGameTests::announcedPlayerStandsStraightInTheFrame);
        add(tests, "announcedLocalPlayerStandsInPlaceAtOnce",
                SuitMotionGameTests::announcedLocalPlayerStandsInPlaceAtOnce);
        add(tests, "announcedLocalPlayerFarAwayStaysThere", SuitMotionGameTests::announcedLocalPlayerFarAwayStaysThere);
        add(tests, "cullingBoxIsWiderWhileTheSuitOpens", SuitMotionGameTests::cullingBoxIsWiderWhileTheSuitOpens);
        add(tests, "enterClickDoesNotSwing", SuitMotionGameTests::enterClickDoesNotSwing);
        return tests;
    }

    /**
     * Entrando, nello stesso tick, a chi entra e a chi guarda arriva un pacco solo (design M4 §23.12) con, in
     * quest'ordine, l'annuncio, con il posto e lo yaw del telaio, i quattro slot di chi entra, con i segnaposto che
     * indossa, e il telaio che sparisce: partiti uno alla volta, il client potrebbe disegnare un fotogramma fra l'uno e
     * l'altro. A chi entra la sua posizione arriva dal gioco dopo il pacco, perche' prima si vedrebbe in piedi nel
     * telaio ancora chiuso. Sul server anche la testa prende subito lo yaw del telaio, che il teletrasporto non le da':
     * al tick dopo il gioco manderebbe a chi guarda quello di prima.
     */
    private static void enterSendsTheSuitBeforeTheFrameGoes(GameTestHelper helper) {
        onStage(helper, stage -> {
            ServerPlayer wearer = stage.wearer();
            ExoframeEntity frame = stage.frame();
            stage.forgetPackets();

            helper.assertTrue(FrameEntry.enter(wearer, frame), "enter refused");

            assertPlaceholdersWorn(helper, wearer);
            helper.assertTrue(wearer.getYHeadRot() == frame.getYRot(), "the server turned the head to "
                    + wearer.getYHeadRot() + ", expected the yaw of the frame, " + frame.getYRot());
            SuitMotionPacket announcement = announcement(wearer, frame.position(), frame.getYRot());
            Map<EquipmentSlot, ItemStack> suit = new EnumMap<>(EquipmentSlot.class);
            ARMOR_SLOTS.forEach(slot -> suit.put(slot, wearer.getItemBySlot(slot)));
            for (ServerPlayer player : stage.players()) {
                int announced = stage.onlyOne(player, Kind.MOD, wearer);
                Object message = Compat.gameTests().packetsTo(player).get(announced).detail();
                helper.assertTrue(announcement.equals(message), stage.name(player) + " was sent " + message
                        + ", expected " + announcement);
                int slots = stage.onlyOne(player, Kind.EQUIPMENT, wearer);
                stage.assertSlots(player, slots, suit);
                // Il primo: a chi vedeva il telaio il gioco dice poi da se' che e' sparito, e il client non lo ha piu'.
                stage.assertBundled(player, announced, slots, stage.first(player, Kind.REMOVE_ENTITY, frame));
            }
            stage.assertBefore(wearer, stage.first(wearer, Kind.REMOVE_ENTITY, frame),
                    stage.onlyOne(wearer, Kind.POSITION, wearer));
        });
    }

    /**
     * Uscendo, nello stesso tick e una volta sola, a chi esce e a chi guarda: prima il telaio compare, poi i quattro
     * slot com'erano prima della tuta, qui l'elmo di ferro custodito all'ingresso e gli altri tre vuoti. A chi esce
     * arrivano prima del passo fuori dal telaio (il pavimento attorno c'e'), cosi' la tuta non si sposta con lui. Prima
     * ancora, un'uscita rifiutata, perche' in quel posto sta un altro telaio, non manda nulla.
     */
    private static void exitSendsTheFrameBeforeTheSlots(GameTestHelper helper) {
        onStage(helper, stage -> {
            ServerPlayer wearer = stage.wearer();
            ItemStack helmet = stage.enterWithAHelmet();
            ExoframeEntity other = placeFrame(helper, new FrameState(RedstoneExoframes.config()), SPOT, 0f);
            stage.forgetPackets();

            helper.assertTrue(!FrameEntry.exit(wearer), "left the frame where another one stands");

            helper.assertTrue(messages(wearer, FrameEntry.FRAME_TAKEN) == 1,
                    "premise: not refused for the other frame");
            stage.assertNothingAbout(wearer);

            removeFrame(helper.getLevel().getServer(), other);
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
     * L'annuncio arriva, una volta, a chi entra e a chi sta entro {@link SuitMotion#RANGE} dal telaio, la distanza a
     * cui un client lo vede, contata come fa il gioco: solo in orizzontale. Chi guarda lo ha a 159 blocchi e 50 piu'
     * su, che in linea d'aria sono 167, e non lo ha, all'ingresso dopo, a 161 in diagonale, che lungo ognuno dei due
     * assi sono 114.
     */
    private static void enterAnnouncesOnceWithinRange(GameTestHelper helper) {
        for (FrameBuild build : FrameBuild.values()) {
            int chunks = ModEntities.type(build).get().clientTrackingRange();
            helper.assertTrue(chunks * 16 == SuitMotion.RANGE, "a client sees a " + build + " frame within " + chunks
                    + " chunks, the announcement reaches " + SuitMotion.RANGE + " blocks");
        }
        onStage(helper, stage -> {
            ServerPlayer watcher = stage.watcher();
            ServerPlayer wearer = stage.wearer();
            Vec3 lookout = watcher.position();
            Vec3 spot = stage.frame().position();
            double diagonal = 161.0 / Math.sqrt(2.0);
            try {
                watcher.moveTo(spot.x - 159.0, spot.y + 50.0, spot.z, 0f, 0f);
                stage.forgetPackets();
                helper.assertTrue(FrameEntry.enter(wearer, stage.frame()), "enter refused");
                stage.players().forEach(player -> stage.onlyOne(player, Kind.MOD, wearer));

                helper.assertTrue(FrameEntry.exit(wearer), "exit refused");
                watcher.moveTo(spot.x + diagonal, spot.y, spot.z + diagonal, 0f, 0f);
                stage.forgetPackets();
                helper.assertTrue(FrameEntry.enter(wearer, stage.left()), "second enter refused");
                stage.onlyOne(wearer, Kind.MOD, wearer);
                stage.assertNone(watcher, Kind.MOD, wearer);
            } finally {
                watcher.moveTo(lookout.x, lookout.y, lookout.z, 0f, 0f); // prima che il server carichi i chunk laggiu'
            }
        });
    }

    /**
     * Un ingresso rifiutato non manda nulla, ne' l'annuncio ne' gli slot. Il rifiuto e' l'ultimo che {@code enter}
     * controlla, quindi un invio messo prima di uno qualunque dei controlli si vedrebbe: chi guarda prova a entrare nel
     * telaio sbloccato in cui chi era dentro e' morto con un elmo, che contiene quindi l'armatura di un altro.
     */
    private static void refusedEnterAnnouncesNothing(GameTestHelper helper) {
        onStage(helper, stage -> {
            ServerPlayer watcher = stage.watcher();
            stage.enterAnnounced();
            stage.wearer().kill();
            ExoframeEntity left = stage.left();
            Compat.frameState().updatePlaced(helper.getLevel().getServer(), left.frameId(),
                    state -> state.setUnlocked(true));
            stage.forgetPackets();

            helper.assertTrue(!FrameEntry.enter(watcher, left), "entered a frame holding the armor of another");

            helper.assertTrue(messages(watcher, FrameEntry.HOLDS_ARMOR) == 1,
                    "premise: not refused for the armor in the frame");
            stage.assertNothingAbout(watcher);
        });
    }

    /** {@code /exoframe debug wear} veste chi guarda senza un telaio al suo posto: nessun annuncio. */
    private static void debugWearAnnouncesNothing(GameTestHelper helper) {
        onStage(helper, stage -> {
            ServerPlayer watcher = stage.watcher();
            stage.enterAnnounced();

            helper.assertTrue(exoframeCommand(helper, watcher, 2, "debug wear scrap") == 1, "debug wear failed");

            assertPlaceholdersWorn(helper, watcher);
            stage.assertNothingAbout(watcher);
        });
    }

    /** La guardia degli slot rimette il torso a chi se l'e' tolto: la tuta ricompare, ma nessuno e' entrato. */
    private static void slotRepairAnnouncesNothing(GameTestHelper helper) {
        onStage(helper, stage -> {
            ServerPlayer wearer = stage.wearer();
            stage.enterAnnounced();
            wearer.getInventory().armor.set(EquipmentSlot.CHEST.getIndex(), ItemStack.EMPTY);

            SlotGuard.tick(wearer);

            assertPlaceholdersWorn(helper, wearer);
            stage.assertNothingAbout(wearer);
        });
    }

    /**
     * Il gestore dell'annuncio sul client di chi guarda, dove chi e' entrato non e' il giocatore locale: girato di 180
     * gradi, seduto in una barca a cinque blocchi, con il corpo e la testa che scivolano verso un altro posto e le
     * gambe che corrono. Dopo l'annuncio e' sceso, sta al suo posto, dritto e a gambe ferme, adesso e al tick prima;
     * lo scivolamento che gli resta finisce li', in un passo; e il tempo dall'ingresso si conta dal suo tick dopo, con
     * la tuta che si apre. Un secondo annuncio, mentre nuota, lo lascia in piedi (design M4 §23.8). Chi rinasce non
     * eredita il tempo: ha lo stesso id, ma e' un oggetto nuovo che non e' entrato in nessun telaio.
     * Prima, tre annunci da scartare non fanno nulla: uno yaw che non e' un numero, un'entita' che il client non
     * conosce, una che non e' un giocatore.
     */
    private static void announcedPlayerStandsStraightInTheFrame(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 spot = helper.absoluteVec(LOOKOUT);
        Vec3 elsewhere = spot.add(0.0, 0.0, -20.0);
        ServerPlayer player = arrive(helper, MOORING);
        Boat boat = boatWith(helper, player);
        try {
            turnRunning(player, ASKEW);
            Compat.entityMotion().slideTo(player, elsewhere, ASKEW, 0f, 3);
            player.lerpHeadTo(ASKEW, 3);

            for (SuitMotionPacket wrong : List.of(announcement(player, spot, Float.NaN),
                    new SuitMotionPacket(Integer.MAX_VALUE, spot.x, spot.y, spot.z, STRAIGHT),
                    announcement(boat, spot, STRAIGHT))) {
                helper.assertTrue(!SuitMotion.accept(wrong, level, null), "accepted " + wrong);
            }
            Slide before = Compat.gameTests().slideOf(player);
            helper.assertTrue(player.getVehicle() == boat && player.yBodyRotO == ASKEW && player.yBodyRot == ASKEW
                    && player.yHeadRotO == ASKEW && player.yHeadRot == ASKEW && player.walkAnimation.speed(0f) == 1f
                    && player.walkAnimation.speed(1f) == 1f && before.equals(new Slide(3, elsewhere, 3, ASKEW))
                    && SuitMotion.sinceEntry(player, 0f) == Float.POSITIVE_INFINITY, "premise: before the announcement "
                    + "the player rides " + player.getVehicle() + ", body " + player.yBodyRot + ", head "
                    + player.yHeadRot + ", legs " + player.walkAnimation.speed(1f) + ", " + before + ", entered "
                    + SuitMotion.sinceEntry(player, 0f) + " ticks ago");

            helper.assertTrue(SuitMotion.accept(announcement(player, spot, STRAIGHT), level, null), "not accepted");

            assertStandsStraight(helper, player, spot, "after the announcement");
            Slide slide = Compat.gameTests().slideOf(player);
            Slide expected = new Slide(1, spot, 1, STRAIGHT);
            helper.assertTrue(slide.equals(expected), "still sliding: " + slide + ", expected " + expected);
            float now = SuitMotion.sinceEntry(player, 0.5f);
            player.tickCount += 3;
            float later = SuitMotion.sinceEntry(player, 0.5f);
            helper.assertTrue(now == 0f && later == 2.5f, "the time since the entry is " + now
                    + ", and three ticks later " + later + ", expected 0.0 and 2.5");
            SuitOpening.Pose open = SuitMotion.opening(player, FrameBuild.HEAVY, 0.5f);
            helper.assertTrue(open.equals(SuitOpening.at(FrameBuild.HEAVY, 2.5f)), "three ticks later the suit is "
                    + "open by " + open + ", expected " + SuitOpening.at(FrameBuild.HEAVY, 2.5f));

            // Da terra: chi scende da una barca il server lo mette in piedi da se', il client no.
            turnRunning(player, ASKEW);
            player.setPose(Pose.SWIMMING);
            helper.assertTrue(SuitMotion.accept(announcement(player, spot, STRAIGHT), level, null), "not accepted");
            assertStandsStraight(helper, player, spot, "after the announcement to a swimmer");

            ServerPlayer reborn = Compat.gameTests().respawn(player, false);
            helper.assertTrue(reborn != player && reborn.getId() == player.getId(),
                    "premise: reborn as the same object, or with another id: " + reborn);
            float inherited = SuitMotion.sinceEntry(reborn, 0f);
            helper.assertTrue(inherited == Float.POSITIVE_INFINITY, "the reborn player entered " + inherited
                    + " ticks ago, expected never");
        } finally {
            boat.discard();
        }
        helper.succeed();
    }

    /**
     * Il gestore dell'annuncio sul client di chi e' entrato: anche il giocatore locale sta subito al posto del telaio,
     * dritto e a gambe ferme, perche' la sua posizione il gioco gliela manda solo dopo (design M4 §23.12), e fino ad
     * allora la tuta si vedrebbe dove ha cliccato. Da una barca, e chi stava con lui resta seduto; da terra, anche se
     * nuotava.
     */
    private static void announcedLocalPlayerStandsInPlaceAtOnce(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 spot = helper.absoluteVec(LOOKOUT);
        ServerPlayer local = arrive(helper, MOORING);
        ServerPlayer other = arrive(helper, MOORING);
        Boat boat = boatWith(helper, local, other);
        try {
            turnRunning(local, ASKEW);
            helper.assertTrue(SuitMotion.accept(announcement(local, spot, STRAIGHT), level, local), "not accepted");
            assertStandsStraight(helper, local, spot, "from the boat");
            helper.assertTrue(other.getVehicle() == boat, "the other passenger left the boat too");

            Vec3 ground = helper.absoluteVec(OUTSIDE);
            local.moveTo(ground.x, ground.y, ground.z, ASKEW, 0f);
            turnRunning(local, ASKEW);
            local.setPose(Pose.SWIMMING);
            helper.assertTrue(SuitMotion.accept(announcement(local, spot, STRAIGHT), level, local), "not accepted");
            assertStandsStraight(helper, local, spot, "from the ground");
        } finally {
            boat.discard();
        }
        helper.succeed();
    }

    /**
     * A piu' di 16 blocchi dal posto dell'annuncio il giocatore locale non si sposta: il server lo ha gia' mandato
     * altrove, e vale cio' che gli ha detto il gioco, il posto e dove guarda. Per il resto l'annuncio vale anche per
     * lui: in piedi, dritto e a gambe ferme, e il conto dell'ingresso comincia. Un altro giocatore va al suo posto da
     * qualunque distanza.
     */
    private static void announcedLocalPlayerFarAwayStaysThere(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        Vec3 spot = helper.absoluteVec(LOOKOUT);
        ServerPlayer player = arrive(helper, LOOKOUT);
        try {
            for (Player local : new Player[] {player, null}) {
                for (double away : new double[] {15.9, 16.1, 3_000.0}) {
                    String when = (local == null ? "another player" : "the local player") + " from " + away + " blocks";
                    Vec3 from = spot.add(away, 0.0, 0.0);
                    boolean stays = local != null && away > 16.0;
                    player.moveTo(from.x, from.y, from.z, ASKEW, 0f);
                    turnRunning(player, ASKEW);
                    player.setPose(Pose.SWIMMING);
                    player.tickCount += 20; // l'apertura dell'annuncio di prima e' finita

                    helper.assertTrue(SuitMotion.accept(announcement(player, spot, STRAIGHT), level, local),
                            when + " not accepted");

                    assertStandsStraight(helper, player, stays ? from : spot, when);
                    helper.assertTrue(player.getYRot() == (stays ? ASKEW : STRAIGHT), when + " looks towards "
                            + player.getYRot());
                    float since = SuitMotion.sinceEntry(player, 0f);
                    helper.assertTrue(since == 0f, when + " entered " + since + " ticks ago, expected 0.0");
                }
            }
        } finally {
            player.moveTo(spot.x, spot.y, spot.z, 0f, 0f); // prima che il server carichi i chunk laggiu'
        }
        helper.succeed();
    }

    /**
     * Il riquadro di scarto della tuta che si apre (design M4 §23.4): ai lati ha 0,4 blocchi in piu' nel telaio di oggi
     * e 0,5 nel pesante, dall'annuncio dell'ingresso fino al dodicesimo tick; al tredicesimo la tuta e' chiusa, e il
     * riquadro com'era. Resta largo anche finche' il comando di prova tiene aperta una tuta, indossata o di un telaio
     * piazzato, che in gioco non si apre mai.
     */
    private static void cullingBoxIsWiderWhileTheSuitOpens(GameTestHelper helper) {
        ServerPlayer player = arrive(helper, LOOKOUT);
        try {
            for (FrameBuild build : FrameBuild.values()) {
                double still = build == FrameBuild.STANDARD ? 1.0 : 1.6;
                double placed = build == FrameBuild.STANDARD ? 1.0 : 1.3;
                double opening = build == FrameBuild.STANDARD ? 0.4 : 0.5;
                DebugWear.wear(player, build, SuitSummary.BARE);
                assertCulling(helper, player, still, build + " before the announcement");
                helper.assertTrue(SuitMotion.accept(announcement(player, player.position(), STRAIGHT),
                        helper.getLevel(), null), "not accepted");
                assertCulling(helper, player, still + opening, build + " at the announcement");
                player.tickCount += 12;
                assertCulling(helper, player, still + opening, build + " twelve ticks later");
                player.tickCount += 1;
                assertCulling(helper, player, still, build + " thirteen ticks later");

                ExoframeEntity frame = placeFrame(helper, ownedBy(player, build), SPOT, 0f);
                assertCulling(helper, frame, placed, "placed " + build);
                for (Entity suit : List.of(player, frame)) {
                    double margin = suit == frame ? placed : still;
                    hold(helper, suit, 50);
                    assertCulling(helper, suit, margin + opening, build + " held at 50, " + suit);
                    hold(helper, suit, DebugOpeningPacket.OFF);
                    assertCulling(helper, suit, margin, build + " no longer held, " + suit);
                }
                removeFrame(helper.getLevel().getServer(), frame);
            }
        } finally {
            leaveTestFrame(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Il clic d'ingresso non muove il braccio (design M4 §23.3): {@code CONSUME} sul client e sul server, sia quando si
     * entra sia quando il telaio rifiuta, qui perche' non ha la cella. Gli altri clic che fanno qualcosa lo muovono
     * ancora, {@code SUCCESS} sui due lati: un pezzo, una cella, il kit nella seconda mano e, sempre a mano vuota ma
     * accovacciati, smontare.
     */
    private static void enterClickDoesNotSwing(GameTestHelper helper) {
        ServerPlayer player = arrive(helper, OUTSIDE);
        ExoframeEntity frame = placeFrame(helper, ownedBy(player), SPOT, 180f);
        try {
            assertClick(helper, player, frame, InteractionHand.MAIN_HAND, InteractionResult.CONSUME, "a refused entry");
            helper.assertTrue(messages(player, FrameEntry.NO_CELL) == 1, "premise: the frame without a cell let in");

            player.setItemInHand(InteractionHand.MAIN_HAND, scrapPieceStack(PieceSlot.TORSO, 90, Appearance.DEFAULT));
            assertClick(helper, player, frame, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "a piece");
            player.setItemInHand(InteractionHand.MAIN_HAND, cell(5_000));
            assertClick(helper, player, frame, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "a cell");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.REPAIR_KIT.get()));
            assertClick(helper, player, frame, InteractionHand.OFF_HAND, InteractionResult.SUCCESS,
                    "the kit in the off hand");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setShiftKeyDown(true);
            assertClick(helper, player, frame, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "unmounting");
            player.setShiftKeyDown(false);

            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            assertClick(helper, player, frame, InteractionHand.MAIN_HAND, InteractionResult.CONSUME, "an entry");
            helper.assertTrue(Optional.of(frame.frameId()).equals(Compat.frameState().wornFrameId(player)),
                    "premise: the frame with a cell did not let in");
        } finally {
            leaveTestFrame(player);
            removeFramesAndDrops(helper);
            player.getInventory().clearContent();
        }
        helper.succeed();
    }

    /** L'annuncio dell'ingresso di quell'entita' in quel posto, con quello yaw. */
    private static SuitMotionPacket announcement(Entity entered, Vec3 feet, float yaw) {
        return new SuitMotionPacket(entered.getId(), feet.x, feet.y, feet.z, yaw);
    }

    /** Una barca in {@link #MOORING} con quei giocatori seduti; chi chiama la toglie. */
    private static Boat boatWith(GameTestHelper helper, ServerPlayer... passengers) {
        Vec3 mooring = helper.absoluteVec(MOORING);
        Boat boat = new Boat(helper.getLevel(), mooring.x, mooring.y, mooring.z);
        helper.getLevel().addFreshEntity(boat);
        for (ServerPlayer passenger : passengers) {
            helper.assertTrue(passenger.startRiding(boat, true), "could not board");
        }
        return boat;
    }

    /** Il giocatore ha corpo e testa a quello yaw e corre a piena velocita', adesso e al tick prima. */
    private static void turnRunning(ServerPlayer player, float yaw) {
        player.setYBodyRot(yaw);
        player.yBodyRotO = yaw;
        player.setYHeadRot(yaw);
        player.yHeadRotO = yaw;
        player.walkAnimation.setSpeed(1f);
        player.walkAnimation.update(1f, 1f);
    }

    /** In piedi a terra in quel punto, corpo e testa a {@link #STRAIGHT} e gambe ferme: adesso e al tick prima. */
    private static void assertStandsStraight(GameTestHelper helper, ServerPlayer player, Vec3 spot, String when) {
        helper.assertTrue(!player.isPassenger(), when + " still riding " + player.getVehicle());
        helper.assertTrue(player.getPose() == Pose.STANDING, when + " the pose is " + player.getPose());
        Vec3 before = new Vec3(player.xOld, player.yOld, player.zOld);
        helper.assertTrue(player.position().distanceTo(spot) < 1e-6 && before.distanceTo(spot) < 1e-6, when + " from "
                + before + " to " + player.position() + ", expected " + spot);
        helper.assertTrue(player.yBodyRotO == STRAIGHT && player.yBodyRot == STRAIGHT, when + " the body turns from "
                + player.yBodyRotO + " to " + player.yBodyRot + ", expected " + STRAIGHT);
        helper.assertTrue(player.yHeadRotO == STRAIGHT && player.yHeadRot == STRAIGHT, when + " the head turns from "
                + player.yHeadRotO + " to " + player.yHeadRot + ", expected " + STRAIGHT);
        helper.assertTrue(player.walkAnimation.speed(0f) == 0f && player.walkAnimation.speed(1f) == 0f, when
                + " the legs run from " + player.walkAnimation.speed(0f) + " to " + player.walkAnimation.speed(1f));
    }

    /** Il riquadro di scarto dell'entita' e' il suo riquadro allargato ai lati di tanto, alla stessa altezza. */
    private static void assertCulling(GameTestHelper helper, Entity entity, double margin, String when) {
        AABB box = entity.getBoundingBox();
        AABB culling = entity instanceof Player player ? SuitSize.cullingBox(player, box)
                : entity.getBoundingBoxForCulling();
        helper.assertTrue(near(culling, box.inflate(margin, 0.0, margin)), when + ": culling box " + culling
                + ", expected " + margin + " more on the sides than " + box);
    }

    /** Il messaggio del comando di prova su quella tuta, come lo riceve un client. */
    private static void hold(GameTestHelper helper, Entity suit, int value) {
        helper.assertTrue(DebugOpening.accept(new DebugOpeningPacket(suit.getId(), value), helper.getLevel()),
                "not accepted: " + value + " on " + suit);
    }

    /** Il clic nel busto del telaio con quella mano, e cio' che tiene, da' quel risultato sul client e sul server. */
    private static void assertClick(GameTestHelper helper, ServerPlayer player, ExoframeEntity frame,
            InteractionHand hand, InteractionResult expected, String what) {
        InteractionResult onClient = FrameInteractions.clientResult(player, hand);
        InteractionResult onServer = frame.interactAt(player, new Vec3(0.0, 1.6, 0.0), hand);
        helper.assertTrue(onClient == expected && onServer == expected, what + " gives " + onClient
                + " on the client and " + onServer + " on the server, expected " + expected);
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
                stage.players().forEach(GameTestKit::leaveTestFrame);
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
         * Il controllo positivo di un test che poi non vuole annunci: chi entra entra, con l'elmo, e l'annuncio e gli
         * slot arrivano a tutti e due. Da qui i giocatori ricominciano.
         */
        void enterAnnounced() {
            forgetPackets();
            enterWithAHelmet();
            for (ServerPlayer player : players()) {
                onlyOne(player, Kind.MOD, wearer);
                onlyOne(player, Kind.EQUIPMENT, wearer);
            }
            forgetPackets();
        }

        /** Il telaio che chi entra ha lasciato uscendo o morendo: un'entita' nuova con la stessa identita'. */
        ExoframeEntity left() {
            Entity left = helper.getLevel().getEntity(frame.frameId());
            helper.assertTrue(left instanceof ExoframeEntity && left != frame, "no new frame was left: " + left);
            return (ExoframeEntity) left;
        }

        /**
         * I posti, fra i pacchetti mandati al giocatore dall'ultimo {@link #forgetPackets}, di quelli di quel tipo che
         * parlano di quell'entita'; fra i messaggi della mod solo l'annuncio dell'ingresso parla di qualcuno, e gli
         * annunci degli altri test, che girano insieme e vicini, parlano di altri.
         */
        private List<Integer> places(ServerPlayer to, Kind kind, Entity about) {
            List<Sent> sent = Compat.gameTests().packetsTo(to);
            List<Integer> found = new ArrayList<>();
            for (int i = 0; i < sent.size(); i++) {
                int entity = sent.get(i).detail() instanceof SuitMotionPacket announcement ? announcement.entityId()
                        : sent.get(i).entityId();
                if (sent.get(i).kind() == kind && entity == about.getId()) {
                    found.add(i);
                }
            }
            return found;
        }

        /** Dall'ultimo {@link #forgetPackets} al giocatore non e' partito nulla di quel tipo su quell'entita'. */
        void assertNone(ServerPlayer to, Kind kind, Entity about) {
            helper.assertTrue(places(to, kind, about).isEmpty(), name(to) + " was sent " + kind + " of " + about
                    + ", expected none, in " + Compat.gameTests().packetsTo(to));
        }

        /** Dall'ultimo {@link #forgetPackets} a nessuno dei due e' partito l'annuncio o gli slot di quel giocatore. */
        void assertNothingAbout(ServerPlayer about) {
            for (ServerPlayer player : players()) {
                assertNone(player, Kind.MOD, about);
                assertNone(player, Kind.EQUIPMENT, about);
            }
        }

        /**
         * Il posto dell'unico pacchetto di quel tipo che parla di quell'entita', fra {@link #places}. Il test fallisce
         * se manca, se ce n'e' piu' d'uno o se non e' di questo tick.
         */
        int onlyOne(ServerPlayer to, Kind kind, Entity about) {
            int count = places(to, kind, about).size();
            helper.assertTrue(count == 1, name(to) + " was sent " + count + " " + kind + " of " + about
                    + ", expected 1, in " + Compat.gameTests().packetsTo(to));
            return first(to, kind, about);
        }

        /** Come {@link #onlyOne}, ma dopo il primo, di cui da' il posto, possono essercene altri. */
        int first(ServerPlayer to, Kind kind, Entity about) {
            List<Sent> sent = Compat.gameTests().packetsTo(to);
            List<Integer> found = places(to, kind, about);
            helper.assertTrue(!found.isEmpty(), name(to) + " was not sent " + kind + " of " + about + ", in " + sent);
            long time = sent.get(found.get(0)).gameTime();
            helper.assertTrue(time == helper.getLevel().getGameTime(), name(to) + " was sent " + kind + " of " + about
                    + " at " + time + ", not in this tick, " + helper.getLevel().getGameTime());
            return found.get(0);
        }

        /** I due posti, di {@link #onlyOne} o di {@link #first}, sono in quest'ordine. */
        void assertBefore(ServerPlayer to, int first, int second) {
            helper.assertTrue(first < second, name(to) + " was sent them the other way round: "
                    + Compat.gameTests().packetsTo(to));
        }

        /** Quelli in questi posti sono partiti per il giocatore in un pacco solo, in quest'ordine e senza altri. */
        void assertBundled(ServerPlayer to, Integer... places) {
            List<Sent> sent = Compat.gameTests().packetsTo(to);
            ClientboundBundlePacket bundle = sent.get(places[0]).bundle();
            List<Integer> together = bundle == null ? List.of() : IntStream.range(0, sent.size())
                    .filter(i -> sent.get(i).bundle() == bundle).boxed().toList();
            helper.assertTrue(together.equals(List.of(places)), name(to) + " was sent in one bundle " + together
                    + ", expected " + List.of(places) + ", of " + sent);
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
            Entity left = left();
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
