package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.GameTests.Kind;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.DebugOpening;
import com.toxineren.exoframes.frame.DebugOpeningPacket;
import com.toxineren.exoframes.frame.SuitMotion;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/**
 * Il comando di prova {@code /exoframe debug opening} (design M4 §23.4): chi lo puo' dare, quale tuta apre e a chi lo
 * dice, letto nei messaggi che partono ({@link GameTests#packetsTo}); e che cosa ne fa chi li riceve. Nel gioco li
 * riceve il client: il gestore e' codice comune, e qui lo si chiama sul server. Le regole comuni a tutte le classi di
 * test e gli aiuti stanno in {@link GameTestKit}.
 */
public final class DebugOpeningGameTests {
    /** Dove sta chi da' il comando, relativo alla struttura. */
    private static final Vec3 FEET = new Vec3(3.5, 1.0, 3.5);
    /**
     * I punti dei due test che cercano il telaio piu' vicino, in alto sopra la struttura: da li' i telai dei test
     * accanto, che stanno a terra e girano insieme a questi, sono lontani piu' di otto blocchi, e cosi' i due fra loro.
     */
    private static final Vec3 ALOFT = new Vec3(3.5, 24.0, 3.5);
    private static final Vec3 HIGHER = new Vec3(3.5, 48.0, 3.5);
    /** L'inizio comune delle chiavi delle risposte. */
    private static final String ANSWERS = "commands.redstone_exoframes.debug.opening.";

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public DebugOpeningGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "debugOpeningNeedsPermission", DebugOpeningGameTests::debugOpeningNeedsPermission);
        add(tests, "debugOpeningActsOnTheOwnSuitFirst", DebugOpeningGameTests::debugOpeningActsOnTheOwnSuitFirst);
        add(tests, "debugOpeningActsOnTheNearestFrame", DebugOpeningGameTests::debugOpeningActsOnTheNearestFrame);
        add(tests, "debugOpeningReachesOnlyTheRange", DebugOpeningGameTests::debugOpeningReachesOnlyTheRange);
        add(tests, "debugOpeningHoldsPlaysAndStops", DebugOpeningGameTests::debugOpeningHoldsPlaysAndStops);
        return tests;
    }

    /**
     * Con il livello di permesso 1 il ramo non esiste (errore di sintassi), in nessuna delle sue forme, e non parte
     * nulla; con il 2, a chi indossa una tuta, riesce.
     */
    private static void debugOpeningNeedsPermission(GameTestHelper helper) {
        ServerPlayer player = playerAt(helper, FEET);
        CommandDispatcher<CommandSourceStack> dispatcher = helper.getLevel().getServer().getCommands().getDispatcher();
        CommandSourceStack player1 = player.createCommandSourceStack().withPermission(1).withSuppressedOutput();
        try {
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear scrap") == 1, "premise: no suit");
            Compat.gameTests().forgetPackets(player);
            for (String value : List.of("50", "play", "off")) {
                boolean unknown;
                try {
                    dispatcher.execute("exoframe debug opening " + value, player1);
                    unknown = false;
                } catch (CommandSyntaxException e) {
                    unknown = true;
                }
                helper.assertTrue(unknown, "debug opening " + value + " ran without permission level 2");
                helper.assertTrue(openingsTo(player).isEmpty(), "sent without permission: " + openingsTo(player));
                helper.assertTrue(exoframeCommand(helper, player, 2, "debug opening " + value) == 1,
                        "debug opening " + value + " failed with permission level 2");
                Compat.gameTests().forgetPackets(player);
            }
        } finally {
            leaveTestFrame(player);
        }
        helper.succeed();
    }

    /**
     * Chi ha una tuta addosso apre la sua, anche con un telaio piazzato a un blocco: il messaggio parla di lui, con la
     * percentuale, {@code PLAY} o {@code OFF}, e il comando risponde che cosa ha fatto. Senza piu' la tuta lo stesso
     * comando, dallo stesso posto, apre il telaio.
     */
    private static void debugOpeningActsOnTheOwnSuitFirst(GameTestHelper helper) {
        ServerPlayer player = playerAt(helper, FEET);
        ExoframeEntity frame = placeFrame(helper, ownedBy(player), FEET.add(1.0, 0.0, 0.0), 0f);
        try {
            helper.assertTrue(exoframeCommand(helper, player, 2, "debug wear heavy scrap") == 1, "premise: no suit");
            assertOpens(helper, player, FEET, "0", player, 0);
            assertOpens(helper, player, FEET, "100", player, 100);
            assertOpens(helper, player, FEET, "play", player, DebugOpeningPacket.PLAY);
            assertOpens(helper, player, FEET, "off", player, DebugOpeningPacket.OFF);

            leaveTestFrame(player);
            assertOpens(helper, player, FEET, "50", frame, 50);

            List<String> answers = List.of("held[0]", "held[100]", "playing[]", "off[]", "held[50]");
            helper.assertTrue(answersTo(player).equals(answers), "the command answered " + answersTo(player)
                    + ", expected " + answers);
        } finally {
            leaveTestFrame(player);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Chi non ha una tuta apre il telaio piazzato piu' vicino al punto del comando, che qui non e' il suo, entro otto
     * blocchi. Un telaio solo, a nove, non basta: il comando lo dice, e non parte nulla; i nove sono in diagonale, al
     * piu' sette per asse. Poi, con altri due a due e a cinque blocchi, prende quello a due, e tolto quello l'altro.
     */
    private static void debugOpeningActsOnTheNearestFrame(GameTestHelper helper) {
        ServerPlayer player = playerAt(helper, FEET);
        List<ExoframeEntity> frames = new ArrayList<>();
        try {
            frames.add(placeFrame(helper, ownedBy(player), ALOFT.add(4.0, 7.0, 4.0), 0f));
            helper.assertTrue(opening(helper, player, ALOFT, "50") == 0, "opened a frame nine blocks away");
            helper.assertTrue(openingsTo(player).isEmpty(), "nine blocks away, sent " + openingsTo(player));
            helper.assertTrue(answersTo(player).equals(List.of("no_frame[]")), "the command answered "
                    + answersTo(player));

            frames.add(placeFrame(helper, ownedBy(player, FrameBuild.HEAVY), ALOFT.add(0.0, -2.0, 0.0), 0f));
            frames.add(placeFrame(helper, ownedBy(player), ALOFT.add(3.0, 0.0, 4.0), 0f));
            assertOpens(helper, player, ALOFT, "50", frames.get(1), 50);
            removeFrame(helper.getLevel().getServer(), frames.get(1));
            assertOpens(helper, player, ALOFT, "50", frames.get(2), 50);
        } finally {
            frames.forEach(frame -> removeFrame(helper.getLevel().getServer(), frame));
        }
        helper.succeed();
    }

    /**
     * Il messaggio va a chi puo' vedere la tuta, come l'annuncio di un ingresso: entro {@link SuitMotion#RANGE} da lei,
     * in orizzontale. Chi guarda sta a 159 blocchi da un lato e 50 piu' su, poi a 161 in diagonale dall'altro. Chi da'
     * il comando sta sette blocchi da questa parte: contati da lui, il primo sarebbe fuori e il secondo dentro.
     */
    private static void debugOpeningReachesOnlyTheRange(GameTestHelper helper) {
        ServerPlayer watcher = playerAt(helper, FEET);
        ServerPlayer player = playerAt(helper, HIGHER.add(7.0, 0.0, 0.0));
        ExoframeEntity frame = placeFrame(helper, ownedBy(player), HIGHER, 0f);
        Vec3 spot = frame.position();
        Vec3 lookout = watcher.position();
        double diagonal = 161.0 / Math.sqrt(2.0);
        try {
            watcher.moveTo(spot.x - 159.0, spot.y + 50.0, spot.z, 0f, 0f);
            Compat.gameTests().forgetPackets(watcher);
            assertOpens(helper, player, HIGHER.add(7.0, 0.0, 0.0), "50", frame, 50);
            helper.assertTrue(openingsTo(watcher).equals(List.of(new DebugOpeningPacket(frame.getId(), 50))),
                    "at 159 blocks the watcher was sent " + openingsTo(watcher));

            watcher.moveTo(spot.x + diagonal, spot.y, spot.z + diagonal, 0f, 0f);
            Compat.gameTests().forgetPackets(watcher);
            assertOpens(helper, player, HIGHER.add(7.0, 0.0, 0.0), "50", frame, 50);
            helper.assertTrue(openingsTo(watcher).isEmpty(), "at 161 blocks the watcher was sent "
                    + openingsTo(watcher));
        } finally {
            watcher.moveTo(lookout.x, lookout.y, lookout.z, 0f, 0f); // prima che il server carichi i chunk laggiu'
            removeFrame(helper.getLevel().getServer(), frame);
        }
        helper.succeed();
    }

    /**
     * Che cosa fa il messaggio a un telaio piazzato. 50 lo tiene a meta' finche' dura, e solo lui. {@code PLAY} lo fa
     * partire chiuso: il conto comincia al suo tick dopo, e al tredicesimo la corsa e' finita, e con lei la prova.
     * {@code OFF} la toglie. Un valore che non vuol dire niente, un'entita' che non c'e' e una che non ha una tuta non
     * cambiano nulla, nemmeno la prova che c'e' gia'.
     * <p>
     * Su chi indossa la tuta una prova passa davanti al tempo dall'ingresso, e {@code PLAY} e' un ingresso da capo: la
     * prova che c'era se ne va e riparte quel conto, con cui vanno anche le mani e il colpo di chiusura.
     */
    private static void debugOpeningHoldsPlaysAndStops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer owner = playerAt(helper, FEET);
        ExoframeEntity frame = placeFrame(helper, ownedBy(owner, FrameBuild.HEAVY), FEET, 0f);
        ExoframeEntity other = placeFrame(helper, ownedBy(owner, FrameBuild.HEAVY), FEET.add(2.0, 0.0, 0.0), 0f);
        ItemEntity stick = new ItemEntity(level, owner.getX(), owner.getY(), owner.getZ(), new ItemStack(Items.STICK));
        level.addFreshEntity(stick);
        List<DebugOpeningPacket> wrong = List.of(new DebugOpeningPacket(frame.getId(), -1),
                new DebugOpeningPacket(frame.getId(), DebugOpeningPacket.OFF + 1),
                new DebugOpeningPacket(Integer.MAX_VALUE, 50), new DebugOpeningPacket(stick.getId(), 50));
        try {
            wrong.forEach(message -> helper.assertTrue(!DebugOpening.accept(message, level), "accepted " + message));
            assertPose(helper, frame, 0f, null, "before any trial");

            accept(helper, frame, 50);
            frame.tickCount += 40;
            wrong.forEach(message -> helper.assertTrue(!DebugOpening.accept(message, level), "accepted " + message));
            assertPose(helper, frame, 0.5f, SuitOpening.still(FrameBuild.HEAVY, 50), "held at 50 for 40 ticks");
            assertPose(helper, other, 0.5f, null, "next to a frame held at 50");

            accept(helper, frame, DebugOpeningPacket.PLAY);
            assertPose(helper, frame, 0.9f, SuitOpening.Pose.REST, "in the tick of the message");
            frame.tickCount += 6;
            assertPose(helper, frame, 0.5f, SuitOpening.at(FrameBuild.HEAVY, 5.5f), "at the sixth tick");
            frame.tickCount += 6;
            assertPose(helper, frame, 0f, SuitOpening.at(FrameBuild.HEAVY, 11f), "at the twelfth tick");
            frame.tickCount += 1;
            assertPose(helper, frame, 0f, null, "at the thirteenth tick");

            accept(helper, frame, 100);
            assertPose(helper, frame, 0f, SuitOpening.still(FrameBuild.HEAVY, 100), "held at 100");
            accept(helper, frame, DebugOpeningPacket.OFF);
            assertPose(helper, frame, 0f, null, "after off");

            accept(helper, owner, 50);
            owner.tickCount += 40;
            assertWorn(helper, owner, 0.5f, SuitOpening.still(FrameBuild.HEAVY, 50), "held at 50 for 40 ticks");
            helper.assertTrue(SuitMotion.sinceEntry(owner, 0.5f) == Float.POSITIVE_INFINITY,
                    "holding a suit counted as an entry");
            accept(helper, owner, DebugOpeningPacket.PLAY);
            assertWorn(helper, owner, 0.9f, SuitOpening.Pose.REST, "in the tick of play");
            helper.assertTrue(SuitMotion.sinceEntry(owner, 0.9f) == 0f, "play counts "
                    + SuitMotion.sinceEntry(owner, 0.9f) + " ticks since the entry, expected 0");
            owner.tickCount += 6;
            assertWorn(helper, owner, 0.5f, SuitOpening.at(FrameBuild.HEAVY, 5.5f), "at the sixth tick of play");
            accept(helper, owner, 100);
            assertWorn(helper, owner, 0.5f, SuitOpening.still(FrameBuild.HEAVY, 100), "held at 100 in the middle");
            accept(helper, owner, DebugOpeningPacket.OFF);
            assertWorn(helper, owner, 0.5f, SuitOpening.at(FrameBuild.HEAVY, 5.5f), "no longer held, in the middle");
            owner.tickCount += 7;
            assertWorn(helper, owner, 0f, SuitOpening.Pose.REST, "at the thirteenth tick of play");
        } finally {
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /** Un giocatore finto con i piedi nel punto relativo alla struttura, rivolto a nord. */
    private static ServerPlayer playerAt(GameTestHelper helper, Vec3 relativeFeet) {
        ServerPlayer player = Compat.gameTests().mockServerPlayer(helper);
        standFacingNorth(helper, player, relativeFeet);
        return player;
    }

    /**
     * Da' {@code /exoframe debug opening <value>} come il giocatore, con il permesso, in quel punto relativo alla
     * struttura, e ne restituisce il risultato. Il giocatore dimentica prima i messaggi che ha avuto.
     */
    private static int opening(GameTestHelper helper, ServerPlayer player, Vec3 relative, String value) {
        Compat.gameTests().forgetPackets(player);
        String command = "exoframe debug opening " + value;
        try {
            return helper.getLevel().getServer().getCommands().getDispatcher().execute(command,
                    player.createCommandSourceStack().withPermission(2).withPosition(helper.absoluteVec(relative)));
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException("command failed: " + command + ": " + e.getMessage(), e);
        }
    }

    /** Il comando dato in quel punto riesce, e a chi lo da' parte un messaggio solo: quella tuta, quel valore. */
    private static void assertOpens(GameTestHelper helper, ServerPlayer player, Vec3 relative, String value,
            Entity expected, int sent) {
        int result = opening(helper, player, relative, value);
        List<DebugOpeningPacket> messages = openingsTo(player);
        helper.assertTrue(result == 1 && messages.equals(List.of(new DebugOpeningPacket(expected.getId(), sent))),
                "debug opening " + value + " gave " + result + " and sent " + messages + ", expected 1 and one for "
                        + expected + " with " + sent);
    }

    /** I messaggi del comando partiti per il giocatore da quando ha dimenticato gli altri, in ordine. */
    private static List<DebugOpeningPacket> openingsTo(ServerPlayer player) {
        return Compat.gameTests().packetsTo(player).stream().filter(sent -> sent.kind() == Kind.MOD)
                .filter(sent -> sent.detail() instanceof DebugOpeningPacket)
                .map(sent -> (DebugOpeningPacket) sent.detail()).toList();
    }

    /**
     * Le risposte del comando al giocatore, in ordine: la fine della chiave con gli argomenti. Un errore il gioco lo
     * mette dentro un componente vuoto, quindi si guarda anche fra i figli.
     */
    private static List<String> answersTo(ServerPlayer player) {
        return Compat.gameTests().messagesTo(player).stream()
                .flatMap(message -> Stream.concat(Stream.of(message), message.getSiblings().stream()))
                .filter(part -> part.getContents() instanceof TranslatableContents said
                        && said.getKey().startsWith(ANSWERS))
                .map(part -> (TranslatableContents) part.getContents())
                .map(said -> said.getKey().substring(ANSWERS.length()) + Arrays.toString(said.getArgs())).toList();
    }

    private static void accept(GameTestHelper helper, Entity entity, int value) {
        DebugOpeningPacket message = new DebugOpeningPacket(entity.getId(), value);
        helper.assertTrue(DebugOpening.accept(message, helper.getLevel()), "not accepted: " + message);
    }

    /** La tuta addosso al giocatore, un pesante, con quella frazione di tick si disegna in questa posa. */
    private static void assertWorn(GameTestHelper helper, ServerPlayer player, float partialTick,
            SuitOpening.Pose expected, String when) {
        SuitOpening.Pose pose = SuitMotion.opening(player, FrameBuild.HEAVY, partialTick);
        helper.assertTrue(pose.equals(expected), when + " the worn suit is at " + pose + ", expected " + expected);
    }

    /** La prova in corso sul pesante, con quella frazione di tick, da' questa posa; con null non ce n'e' nessuna. */
    private static void assertPose(GameTestHelper helper, Entity entity, float partialTick, SuitOpening.Pose expected,
            String when) {
        Optional<SuitOpening.Pose> pose = DebugOpening.pose(entity, FrameBuild.HEAVY, partialTick);
        helper.assertTrue(pose.equals(Optional.ofNullable(expected)), when + " the trial is " + pose + ", expected "
                + expected);
    }
}
