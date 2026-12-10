package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.RepairKitItem;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameInteractions;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.frame.FrameSounds.Sound;
import com.toxineren.exoframes.frame.SlotGuard;
import com.toxineren.exoframes.frame.SuitDamage;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/**
 * Test in gioco del kit di riparazione da campo, {@link RepairKitItem} (design M4 §5.8 e §19.4, scelte 7, 11, 12 e
 * 13): dentro la tuta, per la strada del gioco ({@code ServerPlayerGameMode.useItem}, che guarda l'attesa prima di
 * {@code Item.use}), e su un telaio piazzato, con il clic sull'entita' ({@code interactAt}, che passa dalla voce del
 * kit di {@link FrameInteractions}). Dopo ogni uso si controllano lo stato indossato o il record, i kit nella mano, i
 * messaggi del kit sulla barra delle azioni ({@link #kitMessages}) e i suoni registrati nel riquadro della struttura,
 * dopo l'ingresso nelle tute, che suona. I pezzi sono Rottame con 180 di durata massima (con la config predefinita il
 * kit ne ripara un quarto, 45 punti), i kit stanno in pile da 16, e ogni test imposta da se' la modalita' di gioco
 * dei suoi giocatori. Il giocatore finto non fa scorrere l'attesa degli oggetti e non riceve {@code PLAYER_POST}:
 * l'attesa e la guardia degli slot si fanno girare a mano ({@code getCooldowns().tick()}, {@link SlotGuard#tick};
 * design M4 §19.5). Ogni test toglie cio' che ha messo anche se fallisce ({@link Field}). Gli aiuti comuni stanno in
 * {@link GameTestKit}.
 */
public final class RepairKitGameTests {
    /** Dove sta il telaio indossato, relativo alla struttura: {@code wearFrameAt} posa la pietra sotto. */
    private static final Vec3 SUIT_FEET = new Vec3(2.5, 1.0, 2.5);

    /** Dove sta il telaio piazzato, relativo alla struttura. */
    private static final Vec3 FRAME_FEET = new Vec3(5.5, 1.0, 5.5);

    /** Dove stanno i piedi di un giocatore senza tuta, relativo alla struttura. */
    private static final Vec3 STAND = new Vec3(5.5, 1.0, 2.5);

    /** Dove stanno i piedi di un secondo giocatore senza tuta, relativo alla struttura. */
    private static final Vec3 OTHER_STAND = new Vec3(4.5, 1.0, 2.5);

    /** Il punto del telaio piazzato che si clicca, relativo ai suoi piedi: il busto. Per il kit non conta. */
    private static final Vec3 CHEST_POINT = new Vec3(0.0, 1.6, 0.0);

    /** La durata massima predefinita del Rottame. */
    private static final int SCRAP_MAX = 180;

    /** Il messaggio del kit quando non c'e' nulla da riparare, come lo scrive {@link #kitMessages}. */
    private static final String NOTHING_TEXT = "nothing";

    /** Il messaggio del kit fuori dalla tuta e da un telaio piazzato, come lo scrive {@link #kitMessages}. */
    private static final String WHERE_TEXT = "where";

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public RepairKitGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "kitInsideTheSuitRepairsTheWorstPiece", RepairKitGameTests::kitInsideTheSuitRepairsTheWorstPiece);
        add(tests, "kitOnAPlacedFrameRepairsItsWorstPiece",
                RepairKitGameTests::kitOnAPlacedFrameRepairsItsWorstPiece);
        add(tests, "offhandKitWithTheSuitOnRepairsThePlacedFrame",
                RepairKitGameTests::offhandKitWithTheSuitOnRepairsThePlacedFrame);
        add(tests, "kitWithNothingToRepairStays", RepairKitGameTests::kitWithNothingToRepairStays);
        add(tests, "kitInCreativeIsNotUsedUp", RepairKitGameTests::kitInCreativeIsNotUsedUp);
        add(tests, "kitElsewhereSaysWhereAndStays", RepairKitGameTests::kitElsewhereSaysWhereAndStays);
        add(tests, "twoPlayersInOneTickRepairTwice", RepairKitGameTests::twoPlayersInOneTickRepairTwice);
        add(tests, "lockedFrameOfAnotherRefusesTheKit", RepairKitGameTests::lockedFrameOfAnotherRefusesTheKit);
        add(tests, "kitWaitsTwentyTicksBetweenUses", RepairKitGameTests::kitWaitsTwentyTicksBetweenUses);
        add(tests, "refusedWriteKeepsTheKit", RepairKitGameTests::refusedWriteKeepsTheKit);
        return tests;
    }

    /**
     * Dentro la tuta il kit ripara il pezzo messo peggio con un solo {@code changeWorn} (design M4 §5.8): A in
     * sopravvivenza indossa la tuta di {@code wearScrap} con il torso a 10 e il resto a 180, e ha due kit nella mano
     * principale. L'uso consuma il clic: il torso va a 55, gli altri pezzi restano a 180, A ha un kit, un messaggio
     * "Torso: +45" e il suono del kit. Il riassunto del segnaposto del torso, che dall'ingresso ha il torso critico,
     * dopo il tick della guardia degli slot lo ha danneggiato.
     */
    private static void kitInsideTheSuitRepairsTheWorstPiece(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.suited(GameType.SURVIVAL, Map.of(PieceSlot.TORSO, 10));
            helper.assertTrue(torsoShown(a) == PieceCondition.CRITICAL,
                    "premise: before the kit the torso placeholder shows the torso " + torsoShown(a));
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            field.listen();

            assertUse(helper, a, InteractionHand.MAIN_HAND, InteractionResult.CONSUME, "the kit in the suit");
            assertWorn(helper, a, Map.of(PieceSlot.TORSO, 55), "after the kit in the suit");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 1, "after the kit in the suit");
            assertKitMessages(helper, a, List.of(done(PieceSlot.TORSO, 45)), "after the kit in the suit");
            field.assertSounds(List.of(Sound.KIT), "after the kit in the suit");

            SlotGuard.tick(a);
            helper.assertTrue(torsoShown(a) == PieceCondition.DAMAGED,
                    "after the kit and the slot guard the torso placeholder shows the torso " + torsoShown(a));
        });
    }

    /**
     * Sul telaio piazzato il kit ripara il pezzo messo peggio con un solo {@code updatePlaced} e rifa' il riassunto
     * dell'entita' (design M4 §5.8); ripara ogni livello (§19.4, scelta 11). Sul telaio di A l'elmo Rottame a 0, il
     * torso a 90 e un braccio sinistro Industriale a 24 su 240, montato nel registro; A in sopravvivenza ha tre kit.
     * Il primo clic da' {@code SUCCESS}: l'elmo rotto, il peggiore, va a 45, A ha due kit, un messaggio "Helmet: +45" e
     * il suono del kit, e il riassunto dell'entita', che prima non aveva l'elmo danneggiato, lo ha. Dopo venti tick
     * dell'attesa il secondo clic ripara il braccio Industriale, ora il peggiore (un decimo contro un quarto e una
     * meta'), di un quarto di 240: da 24 a 84.
     */
    private static void kitOnAPlacedFrameRepairsItsWorstPiece(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.player(GameType.SURVIVAL, STAND);
            ExoframeEntity frame = field.frame(scrapFrame(a, Map.of(PieceSlot.HELMET, 0, PieceSlot.TORSO, 90)));
            Piece industrial = new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 24);
            helper.assertTrue(Compat.frameState().updatePlaced(server(helper), frame.frameId(),
                    s -> s.mount(industrial)), "mounting the industrial left arm in the registry failed");
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(3));
            helper.assertTrue(condition(frame, PieceSlot.HELMET) != PieceCondition.DAMAGED,
                    "premise: before the kit the entity summary already has the helmet damaged");
            field.listen();

            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "the first click");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 90, PieceSlot.LEFT_ARM, 24),
                    "after the first click");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the first click");
            helper.assertTrue(condition(frame, PieceSlot.HELMET) == PieceCondition.DAMAGED,
                    "after the first click the entity summary has the helmet " + condition(frame, PieceSlot.HELMET));
            assertKitMessages(helper, a, List.of(done(PieceSlot.HELMET, 45)), "after the first click");
            field.assertSounds(List.of(Sound.KIT), "after the first click");

            tickCooldowns(a, RepairKitItem.COOLDOWN_TICKS);
            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "the second click");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 90, PieceSlot.LEFT_ARM, 84),
                    "after the second click");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 1, "after the second click");
            assertKitMessages(helper, a, List.of(done(PieceSlot.HELMET, 45), done(PieceSlot.LEFT_ARM, 60)),
                    "after the second click");
            field.assertSounds(List.of(Sound.KIT, Sound.KIT), "after the second click");
        });
    }

    /**
     * Con la tuta addosso il clic sul telaio piazzato ripara quello piazzato, anche dalla seconda mano quando la
     * principale non vi fa nulla (design M4 §19.4, scelta 12): A in sopravvivenza indossa una tuta con l'elmo a 0, ha
     * un bastone nella mano principale e un kit nella seconda, davanti al suo telaio piazzato con il torso a 0. Il
     * risultato del client e' {@code PASS} per la mano principale e {@code SUCCESS} per la seconda; il clic con la
     * principale da' {@code PASS} e non fa nulla, quello con la seconda {@code SUCCESS}: il torso piazzato va a 45,
     * l'elmo indossato resta a 0, la seconda mano e' vuota e il bastone resta.
     */
    private static void offhandKitWithTheSuitOnRepairsThePlacedFrame(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.suited(GameType.SURVIVAL, Map.of(PieceSlot.HELMET, 0));
            ExoframeEntity frame = field.frame(scrapFrame(a, Map.of(PieceSlot.TORSO, 0)));
            a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            a.setItemInHand(InteractionHand.OFF_HAND, kits(1));
            InteractionResult mainOnClient = FrameInteractions.clientResult(a, InteractionHand.MAIN_HAND);
            InteractionResult offOnClient = FrameInteractions.clientResult(a, InteractionHand.OFF_HAND);
            helper.assertTrue(mainOnClient == InteractionResult.PASS && offOnClient == InteractionResult.SUCCESS,
                    "the client results are " + mainOnClient + " for the main hand and " + offOnClient
                            + " for the off hand, expected PASS and SUCCESS");
            field.listen();

            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.PASS, "the main hand click");
            assertPlaced(helper, frame, Map.of(PieceSlot.TORSO, 0), "after the main hand click");
            assertClick(helper, frame, a, InteractionHand.OFF_HAND, InteractionResult.SUCCESS, "the off hand click");
            assertPlaced(helper, frame, Map.of(PieceSlot.TORSO, 45), "after the off hand click");
            assertWorn(helper, a, Map.of(PieceSlot.HELMET, 0), "after the off hand click");
            helper.assertTrue(a.getOffhandItem().isEmpty() && a.getMainHandItem().is(Items.STICK)
                    && a.getMainHandItem().getCount() == 1, "after the off hand click the off hand holds "
                    + a.getOffhandItem() + " and the main hand " + a.getMainHandItem());
            assertKitMessages(helper, a, List.of(done(PieceSlot.TORSO, 45)), "after the off hand click");
            field.assertSounds(List.of(Sound.KIT), "after the off hand click");
        });
    }

    /**
     * Con nulla da riparare il kit resta e lo dice (design M4 §5.8): A in sopravvivenza indossa una tuta integra e ha
     * due kit, davanti al suo telaio piazzato con elmo e torso a 180. L'uso nella tuta da' {@code PASS} con un
     * messaggio "Nothing to repair"; il clic sul telaio, subito dopo, {@code CONSUME} con un altro: un uso che non
     * ripara non fa partire l'attesa. Nulla cambia, A ha ancora i due kit e nulla suona.
     */
    private static void kitWithNothingToRepairStays(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.suited(GameType.SURVIVAL, Map.of());
            Map<PieceSlot, Integer> intact = Map.of(PieceSlot.HELMET, SCRAP_MAX, PieceSlot.TORSO, SCRAP_MAX);
            ExoframeEntity frame = field.frame(scrapFrame(a, intact));
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            field.listen();

            assertUse(helper, a, InteractionHand.MAIN_HAND, InteractionResult.PASS, "the kit in the intact suit");
            assertWorn(helper, a, Map.of(), "after the kit in the intact suit");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the kit in the intact suit");
            assertKitMessages(helper, a, List.of(NOTHING_TEXT), "after the kit in the intact suit");

            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.CONSUME,
                    "the click on the intact frame");
            assertPlaced(helper, frame, intact, "after the click on the intact frame");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the click on the intact frame");
            assertKitMessages(helper, a, List.of(NOTHING_TEXT, NOTHING_TEXT), "after the click on the intact frame");
            field.assertSounds(List.of(), "after the two uses with nothing to repair");
        });
    }

    /**
     * In creativa il kit ripara e non si consuma, sulle due versioni (design M4 §19.6: dopo {@code Item.use} il gioco
     * base di 1.21.1 non rimette alla pila il conteggio di prima): A in creativa indossa una tuta con l'elmo a 0 e ha
     * due kit, davanti al suo telaio piazzato con l'elmo a 0. L'uso nella tuta, per la strada del gioco, porta l'elmo
     * indossato a 45; dopo venti tick dell'attesa, che vale anche in creativa, il clic sul telaio porta a 45 quello
     * piazzato. A ha ancora i due kit.
     */
    private static void kitInCreativeIsNotUsedUp(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.suited(GameType.CREATIVE, Map.of(PieceSlot.HELMET, 0));
            ExoframeEntity frame = field.frame(scrapFrame(a, Map.of(PieceSlot.HELMET, 0)));
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            helper.assertTrue(a.getAbilities().instabuild, "premise: A in creative cannot build instantly");
            field.listen();

            assertUse(helper, a, InteractionHand.MAIN_HAND, InteractionResult.CONSUME, "the kit in the suit");
            assertWorn(helper, a, Map.of(PieceSlot.HELMET, 45), "after the kit in the suit");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the kit in the suit");

            tickCooldowns(a, RepairKitItem.COOLDOWN_TICKS);
            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS,
                    "the click on the placed frame");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 45), "after the click on the placed frame");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the click on the placed frame");
            assertKitMessages(helper, a, List.of(done(PieceSlot.HELMET, 45), done(PieceSlot.HELMET, 45)),
                    "after the two uses in creative");
            field.assertSounds(List.of(Sound.KIT, Sound.KIT), "after the two uses in creative");
        });
    }

    /**
     * Senza tuta l'uso del kit dice dove si usa e il kit resta (design M4 §5.8): A in sopravvivenza, senza tuta, con
     * due kit; l'uso da' {@code PASS} con un messaggio "Use the kit inside the exoframe or on a placed one", A ha
     * ancora i due kit, l'attesa non parte e nulla suona.
     */
    private static void kitElsewhereSaysWhereAndStays(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.player(GameType.SURVIVAL, STAND);
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            field.listen();

            assertUse(helper, a, InteractionHand.MAIN_HAND, InteractionResult.PASS, "the kit without a suit");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the kit without a suit");
            assertKitMessages(helper, a, List.of(WHERE_TEXT), "after the kit without a suit");
            helper.assertTrue(!onCooldown(a), "after the kit without a suit the kit waits");
            field.assertSounds(List.of(), "after the kit without a suit");
        });
    }

    /**
     * Due giocatori sullo stesso telaio nello stesso tick riparano due volte (design M4 §5.6: ogni clic rilegge il
     * record): sul telaio sbloccato di A elmo e torso a 0; A e B, in sopravvivenza, hanno due kit ciascuno. Nello
     * stesso tick il clic di A ripara l'elmo e quello di B, che legge l'elmo gia' a 45, il torso: tutti e due a 45, un
     * kit in meno a ciascuno, un messaggio a ciascuno e due suoni.
     */
    private static void twoPlayersInOneTickRepairTwice(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.player(GameType.SURVIVAL, STAND);
            ServerPlayer b = field.player(GameType.SURVIVAL, OTHER_STAND);
            FrameState state = scrapFrame(a, Map.of(PieceSlot.HELMET, 0, PieceSlot.TORSO, 0));
            state.setUnlocked(true);
            ExoframeEntity frame = field.frame(state);
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            b.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            field.listen();

            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "the click of A");
            assertClick(helper, frame, b, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS,
                    "the click of B in the same tick");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 45), "after the two clicks");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 1, "after the two clicks, A");
            assertKits(helper, b, InteractionHand.MAIN_HAND, 1, "after the two clicks, B");
            assertKitMessages(helper, a, List.of(done(PieceSlot.HELMET, 45)), "after the two clicks, A");
            assertKitMessages(helper, b, List.of(done(PieceSlot.TORSO, 45)), "after the two clicks, B");
            field.assertSounds(List.of(Sound.KIT, Sound.KIT), "after the two clicks");
        });
    }

    /**
     * Il telaio bloccato di un altro rifiuta il kit come ogni azione (design M4 §5.6, {@code canUse}): sul telaio di A,
     * bloccato, l'elmo a 0; il clic di B in sopravvivenza, con due kit, da' {@code CONSUME} con il solo messaggio
     * "This exoframe is locked by its owner": l'elmo resta a 0, B ha i due kit, l'attesa non parte e nulla suona.
     */
    private static void lockedFrameOfAnotherRefusesTheKit(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            helper.assertTrue(RedstoneExoframes.config().server.ownerOnlyFrames,
                    "premise: ownerOnlyFrames is not the default");
            ServerPlayer a = field.player(GameType.SURVIVAL, STAND);
            ServerPlayer b = field.player(GameType.SURVIVAL, OTHER_STAND);
            ExoframeEntity frame = field.frame(scrapFrame(a, Map.of(PieceSlot.HELMET, 0)));
            b.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            field.listen();

            assertClick(helper, frame, b, InteractionHand.MAIN_HAND, InteractionResult.CONSUME,
                    "the click of B on the locked frame of A");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 0), "after the click of B");
            assertKits(helper, b, InteractionHand.MAIN_HAND, 2, "after the click of B");
            int locked = messages(b, FrameInteractions.LOCKED);
            helper.assertTrue(locked == 1 && modMessages(b) == 1, "after the click of B the locked messages are "
                    + locked + " of " + modMessages(b) + " messages of the mod, expected 1 of 1");
            helper.assertTrue(!onCooldown(b), "after the click of B the kit waits");
            field.assertSounds(List.of(), "after the click of B");
        });
    }

    /**
     * Fra due usi che riparano, 20 tick di attesa (design M4 §19.4, scelta 13). Sul telaio piazzato di A elmo e torso
     * a 0, e A in sopravvivenza ha tre kit: il primo clic ripara l'elmo; il secondo, subito, da' {@code CONSUME} e
     * nulla cambia (il torso a 0, due kit): la voce del kit guarda l'attesa da se', perche' il gioco base non la guarda
     * nel clic su un'entita'. Dopo 19 tick dell'attesa il kit aspetta ancora, al ventesimo non piu', e il terzo clic
     * ripara il torso. Nella tuta di B, in sopravvivenza, elmo e torso a 0 e tre kit: il primo uso ripara l'elmo, il
     * secondo da' {@code PASS} e nulla cambia (l'attesa la guarda il gioco base prima di {@code Item.use}), e dopo
     * venti tick il terzo ripara il torso. Due messaggi e due suoni per ciascuno.
     */
    private static void kitWaitsTwentyTicksBetweenUses(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.player(GameType.SURVIVAL, STAND);
            ExoframeEntity frame = field.frame(scrapFrame(a, Map.of(PieceSlot.HELMET, 0, PieceSlot.TORSO, 0)));
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(3));
            ServerPlayer b = field.suited(GameType.SURVIVAL, Map.of(PieceSlot.HELMET, 0, PieceSlot.TORSO, 0));
            b.setItemInHand(InteractionHand.MAIN_HAND, kits(3));
            field.listen();

            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "the first click");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 0), "after the first click");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the first click");
            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.CONSUME,
                    "the second click, at once");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 0), "after the second click");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the second click");
            tickCooldowns(a, RepairKitItem.COOLDOWN_TICKS - 1);
            helper.assertTrue(onCooldown(a), "the kit no longer waits after " + (RepairKitItem.COOLDOWN_TICKS - 1)
                    + " ticks");
            tickCooldowns(a, 1);
            helper.assertTrue(!onCooldown(a), "the kit still waits after " + RepairKitItem.COOLDOWN_TICKS + " ticks");
            assertClick(helper, frame, a, InteractionHand.MAIN_HAND, InteractionResult.SUCCESS, "the third click");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 45), "after the third click");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 1, "after the third click");
            assertKitMessages(helper, a, List.of(done(PieceSlot.HELMET, 45), done(PieceSlot.TORSO, 45)),
                    "after the three clicks");

            assertUse(helper, b, InteractionHand.MAIN_HAND, InteractionResult.CONSUME, "the first use in the suit");
            assertWorn(helper, b, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 0), "after the first use in the suit");
            assertKits(helper, b, InteractionHand.MAIN_HAND, 2, "after the first use in the suit");
            assertUse(helper, b, InteractionHand.MAIN_HAND, InteractionResult.PASS, "the second use in the suit");
            assertWorn(helper, b, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 0),
                    "after the second use in the suit");
            assertKits(helper, b, InteractionHand.MAIN_HAND, 2, "after the second use in the suit");
            tickCooldowns(b, RepairKitItem.COOLDOWN_TICKS);
            assertUse(helper, b, InteractionHand.MAIN_HAND, InteractionResult.CONSUME, "the third use in the suit");
            assertWorn(helper, b, Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 45), "after the third use in the suit");
            assertKits(helper, b, InteractionHand.MAIN_HAND, 1, "after the third use in the suit");
            assertKitMessages(helper, b, List.of(done(PieceSlot.HELMET, 45), done(PieceSlot.TORSO, 45)),
                    "after the three uses in the suit");
            field.assertSounds(List.of(Sound.KIT, Sound.KIT, Sound.KIT, Sound.KIT), "after the uses of A and B");
        });
    }

    /**
     * Il registro che rifiuta la scrittura non consuma il kit e non dice nulla (design M4 §19.4, ultimo capoverso):
     * sul telaio di A l'elmo a 0, e A in sopravvivenza ha due kit; con la scrittura rifiutata il clic da'
     * {@code CONSUME}, l'elmo resta a 0, A ha i due kit, nessun messaggio della mod, l'attesa non parte e nulla
     * suona. La scrittura rifiutata si apre e si chiude nello stesso corpo sincrono: i test girano insieme sullo stesso
     * registro.
     */
    private static void refusedWriteKeepsTheKit(GameTestHelper helper) {
        Field field = new Field(helper);
        field.run(() -> {
            ServerPlayer a = field.player(GameType.SURVIVAL, STAND);
            ExoframeEntity frame = field.frame(scrapFrame(a, Map.of(PieceSlot.HELMET, 0)));
            a.setItemInHand(InteractionHand.MAIN_HAND, kits(2));
            field.listen();

            InteractionResult click;
            try (GameTests.Refusal refusal = Compat.gameTests().refusePlacedUpdates(server(helper))) {
                click = frame.interactAt(a, CHEST_POINT, InteractionHand.MAIN_HAND);
            }
            helper.assertTrue(click == InteractionResult.CONSUME, "the click with the write refused gave " + click
                    + ", expected CONSUME");
            assertPlaced(helper, frame, Map.of(PieceSlot.HELMET, 0), "after the click with the write refused");
            assertKits(helper, a, InteractionHand.MAIN_HAND, 2, "after the click with the write refused");
            helper.assertTrue(modMessages(a) == 0, "after the click with the write refused the messages to A are "
                    + Compat.gameTests().messagesTo(a));
            helper.assertTrue(!onCooldown(a), "after the click with the write refused the kit waits");
            field.assertSounds(List.of(), "after the click with the write refused");
        });
    }

    /**
     * I messaggi del kit arrivati al giocatore finto, in ordine, scritti corti: per un pezzo riparato la chiave del suo
     * nome e i punti ({@link #done}), {@link #NOTHING_TEXT} e {@link #WHERE_TEXT}; gli altri messaggi non contano.
     */
    private static List<String> kitMessages(ServerPlayer player) {
        List<String> found = new ArrayList<>();
        for (Component message : Compat.gameTests().messagesTo(player)) {
            if (!(message.getContents() instanceof TranslatableContents contents)) {
                continue;
            }
            String key = contents.getKey();
            if (key.equals(RepairKitItem.DONE)) {
                Object[] args = contents.getArgs();
                found.add(args.length == 2 ? "done " + keyOf(args[0]) + " +" + args[1]
                        : "done with " + args.length + " arguments");
            } else if (key.equals(RepairKitItem.NOTHING)) {
                found.add(NOTHING_TEXT);
            } else if (key.equals(RepairKitItem.WHERE)) {
                found.add(WHERE_TEXT);
            }
        }
        return found;
    }

    /** Il messaggio di un pezzo riparato, come lo scrive {@link #kitMessages}: "Torso: +45". */
    private static String done(PieceSlot slot, int points) {
        return "done " + keyOf(SuitDamage.pieceName(slot)) + " +" + points;
    }

    /** La chiave di un testo da tradurre; per un altro argomento, il suo testo. */
    private static String keyOf(Object argument) {
        return argument instanceof Component component
                && component.getContents() instanceof TranslatableContents contents
                ? contents.getKey() : String.valueOf(argument);
    }

    /** I messaggi del kit arrivati al giocatore devono essere quelli attesi, in ordine. */
    private static void assertKitMessages(GameTestHelper helper, ServerPlayer player, List<String> expected,
            String when) {
        List<String> actual = kitMessages(player);
        helper.assertTrue(actual.equals(expected), when + " the kit messages to " + player.getGameProfile().getName()
                + " are " + actual + ", expected " + expected);
    }

    /** L'uso del kit della mano dentro la tuta, per la strada del gioco, deve dare {@code expected}. */
    private static void assertUse(GameTestHelper helper, ServerPlayer player, InteractionHand hand,
            InteractionResult expected, String what) {
        InteractionResult result = player.gameMode.useItem(player, helper.getLevel(), player.getItemInHand(hand), hand);
        helper.assertTrue(result == expected, what + " gave " + result + ", expected " + expected);
    }

    /** Il clic della mano sul telaio piazzato ({@code interactAt}, nel busto) deve dare {@code expected}. */
    private static void assertClick(GameTestHelper helper, ExoframeEntity frame, ServerPlayer player,
            InteractionHand hand, InteractionResult expected, String what) {
        InteractionResult result = frame.interactAt(player, CHEST_POINT, hand);
        helper.assertTrue(result == expected, what + " gave " + result + ", expected " + expected);
    }

    /** La mano del giocatore deve tenere {@code expected} kit. */
    private static void assertKits(GameTestHelper helper, ServerPlayer player, InteractionHand hand, int expected,
            String when) {
        ItemStack held = player.getItemInHand(hand);
        int count = held.is(ModItems.REPAIR_KIT.get()) ? held.getCount() : 0;
        helper.assertTrue(count == expected && (count > 0 || held.isEmpty()), when + " "
                + player.getGameProfile().getName() + " holds " + held + ", expected " + expected + " kits");
    }

    /** Il record ha i pezzi degli slot dati, con quelle durate, e nessun altro. */
    private static void assertPlaced(GameTestHelper helper, ExoframeEntity frame, Map<PieceSlot, Integer> expected,
            String when) {
        Map<PieceSlot, Integer> actual = new TreeMap<>();
        recordState(helper, frame).pieces().forEach((slot, piece) -> actual.put(slot, piece.durability()));
        helper.assertTrue(actual.equals(new TreeMap<>(expected)), when + " the record has the durabilities "
                + actual + ", expected " + new TreeMap<>(expected));
    }

    /** La tuta indossata ha i sei pezzi, con le durate date negli slot dati e gli altri a 180. */
    private static void assertWorn(GameTestHelper helper, ServerPlayer player, Map<PieceSlot, Integer> changed,
            String when) {
        Map<PieceSlot, Integer> actual = new TreeMap<>();
        Map<PieceSlot, Integer> expected = new TreeMap<>();
        for (PieceSlot slot : PieceSlot.values()) {
            Piece piece = worn(player, slot);
            actual.put(slot, piece == null ? -1 : piece.durability());
            expected.put(slot, changed.getOrDefault(slot, SCRAP_MAX));
        }
        helper.assertTrue(actual.equals(expected), when + " the worn frame has the durabilities " + actual
                + ", expected " + expected);
    }

    /** Uno stato del giocatore con i pezzi Rottame degli slot dati, ciascuno con la sua durata su 180. */
    private static FrameState scrapFrame(ServerPlayer owner, Map<PieceSlot, Integer> durabilities) {
        FrameState state = ownedBy(owner);
        durabilities.forEach((slot, durability) -> state.mount(new Piece(slot, Tier.SCRAP, SCRAP_MAX, durability)));
        return state;
    }

    /** Una pila di kit. */
    private static ItemStack kits(int count) {
        return new ItemStack(ModItems.REPAIR_KIT.get(), count);
    }

    /** Fa scorrere l'attesa degli oggetti del giocatore di {@code ticks} tick, a mano. */
    private static void tickCooldowns(ServerPlayer player, int ticks) {
        for (int i = 0; i < ticks; i++) {
            player.getCooldowns().tick();
        }
    }

    /** Vero se il kit del giocatore e' in attesa. */
    private static boolean onCooldown(ServerPlayer player) {
        return player.getCooldowns().isOnCooldown(ModItems.REPAIR_KIT.get());
    }

    /** La condizione del torso nel riassunto del segnaposto del torso del giocatore; null se manca. */
    private static PieceCondition torsoShown(ServerPlayer player) {
        return Compat.itemData().suitSummary(player.getItemBySlot(EquipmentSlot.CHEST))
                .map(summary -> summary.pieces().get(PieceSlot.TORSO))
                .map(SuitSummary.PieceLook::condition)
                .orElse(null);
    }

    /** La condizione del pezzo dello slot nel riassunto dell'entita'; null se il riassunto non lo ha. */
    private static PieceCondition condition(ExoframeEntity frame, PieceSlot slot) {
        SuitSummary.PieceLook look = frame.summary().pieces().get(slot);
        return look == null ? null : look.condition();
    }

    private static MinecraftServer server(GameTestHelper helper) {
        return helper.getLevel().getServer();
    }

    /**
     * Cio' che un test del kit mette nel mondo, tolto alla fine anche se il test fallisce ({@link #run}): i giocatori
     * finti con le tute che indossano e i loro inventari, i telai piazzati con i loro record, e la registrazione dei
     * suoni nel riquadro della struttura, che comincia con {@link #listen}, dopo l'ingresso nelle tute (che suona).
     */
    private static final class Field {
        private final GameTestHelper helper;
        private final List<ServerPlayer> players = new ArrayList<>();
        private final List<ExoframeEntity> frames = new ArrayList<>();
        private FrameSounds.Recording sounds;

        Field(GameTestHelper helper) {
            this.helper = helper;
        }

        /** Un giocatore finto nella modalita' di gioco data, in piedi nel punto relativo alla struttura. */
        ServerPlayer player(GameType mode, Vec3 feet) {
            ServerPlayer player = join(mode);
            standFacingNorth(helper, player, feet);
            return player;
        }

        /**
         * Un giocatore finto nella modalita' di gioco data dentro la tuta di {@code wearScrap} (sei pezzi Rottame da
         * 180 e una cella con 5 000 RE) in {@link #SUIT_FEET}, con le durate date negli slot dati.
         */
        ServerPlayer suited(GameType mode, Map<PieceSlot, Integer> durabilities) {
            ServerPlayer player = join(mode);
            FrameState state = scrapState(player, 5_000);
            durabilities.forEach((slot, durability) -> state.pieces().get(slot).damage(SCRAP_MAX - durability));
            wearFrameAt(helper, player, state, SUIT_FEET);
            return player;
        }

        /** Un telaio piazzato con lo stato dato in {@link #FRAME_FEET}, con yaw 0. */
        ExoframeEntity frame(FrameState state) {
            ExoframeEntity frame = placeFrame(helper, state, FRAME_FEET, 0f);
            frames.add(frame);
            return frame;
        }

        /** Comincia a registrare i suoni nel riquadro della struttura. */
        void listen() {
            sounds = FrameSounds.record(helper.getLevel(), structureBox(helper));
        }

        /** I suoni registrati da {@link #listen} devono essere quelli attesi, in ordine. */
        void assertSounds(List<Sound> expected, String when) {
            List<Sound> heard = sounds == null ? List.of() : sounds.sounds();
            helper.assertTrue(sounds != null && heard.equals(expected), when + " the sounds are " + heard
                    + (sounds == null ? " (not recording)" : "") + ", expected " + expected);
        }

        /** Esegue il corpo del test, pulisce comunque e, se il corpo e' passato, chiude il test con successo. */
        void run(Runnable body) {
            try {
                body.run();
            } finally {
                cleanUp();
            }
            helper.succeed();
        }

        private ServerPlayer join(GameType mode) {
            ServerPlayer player = Compat.gameTests().mockServerPlayer(helper);
            players.add(player);
            player.setGameMode(mode);
            return player;
        }

        /** Chiude la registrazione, toglie i telai piazzati con i loro record, le tute e gli inventari. */
        private void cleanUp() {
            if (sounds != null) {
                sounds.close();
            }
            MinecraftServer server = helper.getLevel().getServer();
            for (ExoframeEntity frame : frames) {
                removeFrame(server, frame);
            }
            for (ServerPlayer player : players) {
                leaveTestFrame(player);
                player.getInventory().clearContent();
            }
        }
    }
}
