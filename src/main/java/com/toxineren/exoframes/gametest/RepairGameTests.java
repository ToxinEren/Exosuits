package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameSounds.Sound;
import com.toxineren.exoframes.frame.Payment;
import com.toxineren.exoframes.station.RepairMaterial;
import com.toxineren.exoframes.station.StationActions;
import com.toxineren.exoframes.station.StationActions.Outcome;
import com.toxineren.exoframes.station.StationMenu;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/**
 * Test in gioco della riparazione alla stazione di manutenzione (design M4 §19): il materiale che ripara i pezzi
 * Rottame, l'oggetto dell'id {@code station.repairMaterialScrap} della config, risolto sul server da
 * {@link RepairMaterial} (design M4 §19.4, scelta 10); la vista con i punti di un'unita' per pezzo, il materiale e il
 * suo conto, seconda mano compresa (scelte 9 e 11); il pagamento di {@link Payment}, nell'ordine del cambio cella e mai
 * dal cursore (scelta 14); i pulsanti 24 ("Ripara") e 25 ("Tutto") sul server (design M4 §5.6 e §5.8, e §19.4,
 * scelte 4, 5 e 11): i pezzi riparati, il ferro preso, un solo suono {@code REPAIR} per pulsante, e le risposte
 * {@link StationTexts#NOT_NEEDED}, {@link StationTexts#NONE_NEEDED} e {@link StationTexts#MISSING} nel menu, mai
 * sulla barra delle azioni (design M4 §19.3). I test con la stazione stanno sul banco dei test della stazione
 * ({@code Bench}), con A in sopravvivenza dove non e' detto altro, e i pezzi Rottame con 180 di durata massima: con la
 * config predefinita un'unita' ne ripara 45. Dopo ogni pulsante si controllano il record, i lingotti di ferro di chi
 * preme (l'inventario principale e la seconda mano), la risposta del suo menu, i suoni e che nessun messaggio della mod
 * sia arrivato sulla barra delle azioni. I WARN che i test provocano di proposito li conta il controllo del log di
 * {@code tools/run_gametests.sh}, con i conteggi di {@code tools/log_allowlist.txt}. Gli aiuti comuni stanno in
 * {@link GameTestKit}.
 */
public final class RepairGameTests {
    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public RepairGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "repairMaterialFallsBackToIron", RepairGameTests::repairMaterialFallsBackToIron);
        add(tests, "viewCountsTheMaterialWithTheOffhand", RepairGameTests::viewCountsTheMaterialWithTheOffhand);
        add(tests, "paymentTakesHotbarThenInventoryThenOffhand",
                RepairGameTests::paymentTakesHotbarThenInventoryThenOffhand);
        add(tests, "oneUnitRepairsABrokenPiece", RepairGameTests::oneUnitRepairsABrokenPiece);
        add(tests, "repairAllFromBrokenTakesFourOfFive", RepairGameTests::repairAllFromBrokenTakesFourOfFive);
        add(tests, "repairAllWithTwoIngotsStopsAtNinety", RepairGameTests::repairAllWithTwoIngotsStopsAtNinety);
        add(tests, "repairWithAllSelectedReachesThePiecesInOrder",
                RepairGameTests::repairWithAllSelectedReachesThePiecesInOrder);
        add(tests, "fullPiecesAnswerNotNeededOrNoneNeeded", RepairGameTests::fullPiecesAnswerNotNeededOrNoneNeeded);
        add(tests, "withoutMaterialAnswersMissing", RepairGameTests::withoutMaterialAnswersMissing);
        add(tests, "creativeRepairsForFree", RepairGameTests::creativeRepairsForFree);
        add(tests, "paymentGoesHotbarInventoryOffhandNeverCursor",
                RepairGameTests::paymentGoesHotbarInventoryOffhandNeverCursor);
        add(tests, "refusedWriteAnswersFailedAndTakesNothing",
                RepairGameTests::refusedWriteAnswersFailedAndTakesNothing);
        add(tests, "cellOrEmptySlotSelectedGivesNoReply", RepairGameTests::cellOrEmptySlotSelectedGivesNoReply);
        add(tests, "twoMenusRepairingOneFramePayOnce", RepairGameTests::twoMenusRepairingOneFramePayOnce);
        return tests;
    }

    /**
     * Il materiale risolto e il ripiego sul ferro (design M4 §19.4, scelta 10). Con la config predefinita il materiale
     * del server e' il lingotto di ferro: su Forge e NeoForge lo ha risolto il gancio d'avvio del server, sulle due
     * varianti Fabric, dove il server dei test non manda l'evento, il primo uso, con il suo WARN (il conteggio per
     * loader dell'elenco: una volta su Fabric, mai su Forge e NeoForge). Un id che non c'e' e {@code minecraft:air}
     * danno il lingotto di ferro, ciascuno con il suo WARN; {@code minecraft:copper_ingot} il lingotto di rame. Il
     * materiale si chiede di nuovo alla fine: e' ancora il ferro, perche' {@code resolve} non tocca il materiale
     * risolto, e su Fabric non c'e' un secondo WARN del primo uso, perche' il primo uso lo ha tenuto.
     */
    private static void repairMaterialFallsBackToIron(GameTestHelper helper) {
        String configured = RedstoneExoframes.config().station.repairMaterialScrap;
        helper.assertTrue(RepairMaterial.DEFAULT_ID.equals(configured),
                "station.repairMaterialScrap is " + configured + ", not the default " + RepairMaterial.DEFAULT_ID);
        MinecraftServer server = helper.getLevel().getServer();

        assertItem(helper, RepairMaterial.scrap(server), Items.IRON_INGOT, "the resolved material");
        assertItem(helper, RepairMaterial.resolve("minecraft:no_such_item"), Items.IRON_INGOT,
                "minecraft:no_such_item");
        assertItem(helper, RepairMaterial.resolve("minecraft:air"), Items.IRON_INGOT, "minecraft:air");
        assertItem(helper, RepairMaterial.resolve("minecraft:copper_ingot"), Items.COPPER_INGOT,
                "minecraft:copper_ingot");
        assertItem(helper, RepairMaterial.scrap(server), Items.IRON_INGOT, "the resolved material asked again");
        helper.succeed();
    }

    /**
     * La vista porta i dati della riparazione, con il conto del materiale fatto come lo paga il server (design M4
     * §19.2, punto 2, e §19.4, scelte 9 e 11). Sul telaio di A l'elmo Rottame rotto, il torso Rottame nuovo e un
     * braccio sinistro Industriale a 100 su 240, montato nel registro (in questa parte l'Industriale non ha oggetti); A
     * ha due lingotti di ferro nel posto 0 della barra, uno nel posto 12 dell'inventario, tre nella seconda mano e uno
     * sulla testa. La vista dell'apertura ha i punti di un'unita' 45, 45 e 0, il lingotto di ferro e il conto 6: la
     * testa non conta. Poi cinque lingotti sul cursore del menu: al tick dopo l'ultima vista mandata conta ancora 6, e
     * il menu non ne ha mandate altre, perche' il cursore non conta. Poi la seconda mano vuota: al tick dopo il menu ha
     * mandato una vista, che conta 3.
     */
    private static void viewCountsTheMaterialWithTheOffhand(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            FrameState state = withPieces(bench.a, PieceSlot.TORSO);
            state.mount(new Piece(PieceSlot.HELMET, Tier.SCRAP, 180, 0));
            ExoframeEntity frame = bench.frame(state);
            Piece industrial = new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 100);
            helper.assertTrue(Compat.frameState().updatePlaced(helper.getLevel().getServer(), frame.frameId(),
                    s -> s.mount(industrial)), "mounting the industrial arm in the registry failed");
            Inventory inventory = bench.a.getInventory();
            inventory.setItem(0, new ItemStack(Items.IRON_INGOT, 2));
            inventory.setItem(12, new ItemStack(Items.IRON_INGOT, 1));
            bench.a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_INGOT, 3));
            bench.a.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_INGOT));
            StationMenu menu = bench.open(bench.a);
            StationView opened = menu.view();
            helper.assertTrue(unitPoints(opened, PieceSlot.HELMET) == 45 && unitPoints(opened, PieceSlot.TORSO) == 45
                    && unitPoints(opened, PieceSlot.LEFT_ARM) == 0, "the opening view has the pieces "
                    + opened.pieces());
            helper.assertTrue(opened.materialId().equals("minecraft:iron_ingot") && opened.materialCount() == 6,
                    "the opening view has the material " + opened.materialId() + " counted "
                            + opened.materialCount());
            menu.setCarried(new ItemStack(Items.IRON_INGOT, 5));
            bench.then(1, h -> {
                StationView sent = menu.lastSentView();
                h.assertTrue(sent.materialCount() == 6 && menu.viewsSent() == 0, "a tick after five ingots on the "
                        + "cursor " + menu.viewsSent() + " views were sent, the last counting " + sent.materialCount());
                bench.a.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            });
            bench.last(2, h -> {
                StationView sent = menu.lastSentView();
                h.assertTrue(sent.materialCount() == 3 && menu.viewsSent() == 1, "a tick after emptying the off hand "
                        + menu.viewsSent() + " views were sent, the last counting " + sent.materialCount());
            });
        });
    }

    /**
     * Il pagamento conta e prende nell'ordine del cambio cella, barra, inventario e seconda mano, mai dal cursore ne'
     * dagli slot dell'armatura (design M4 §19.4, scelta 14). A, senza la stazione aperta, ha due lingotti di ferro nel
     * posto 2 della barra, due nel posto 20 dell'inventario, due nella seconda mano, cinque sul cursore del suo menu e
     * uno sulla testa: il conto e' 6, e prenderne cinque ne prende cinque, svuota i posti 2 e 20 e lascia un lingotto
     * nella seconda mano, i cinque sul cursore e quello sulla testa. Rimessi due lingotti nei posti 2 e 20, prenderne
     * tre svuota il posto 2 della barra prima di toccare il posto 20. Chiederne poi 99, quando ne restano due che si
     * pagano, prende i due, svuota il posto 20 e la seconda mano, e lascia ancora i cinque sul cursore e quello sulla
     * testa.
     */
    private static void paymentTakesHotbarThenInventoryThenOffhand(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ServerPlayer a = bench.a;
            Inventory inventory = a.getInventory();
            inventory.setItem(2, new ItemStack(Items.IRON_INGOT, 2));
            inventory.setItem(20, new ItemStack(Items.IRON_INGOT, 2));
            a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_INGOT, 2));
            helper.assertTrue(a.containerMenu == a.inventoryMenu, "premise: A has the menu " + a.containerMenu);
            a.containerMenu.setCarried(new ItemStack(Items.IRON_INGOT, 5));
            a.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_INGOT));
            Predicate<ItemStack> iron = stack -> stack.is(Items.IRON_INGOT);

            int counted = Payment.count(a, iron);
            helper.assertTrue(counted == 6, "the payment counts " + counted + " ingots, expected 6");
            int taken = Payment.take(a, iron, 5);
            helper.assertTrue(taken == 5, "the payment took " + taken + " ingots, expected 5");
            helper.assertTrue(inventory.getItem(2).isEmpty() && inventory.getItem(20).isEmpty(), "after taking five "
                    + "the hotbar place 2 holds " + inventory.getItem(2) + " and the inventory place 20 "
                    + inventory.getItem(20));
            helper.assertTrue(ingots(a.getOffhandItem(), 1) && ingots(a.containerMenu.getCarried(), 5)
                    && ingots(a.getItemBySlot(EquipmentSlot.HEAD), 1), "after taking five the off hand holds "
                    + a.getOffhandItem() + ", the cursor " + a.containerMenu.getCarried() + " and the head "
                    + a.getItemBySlot(EquipmentSlot.HEAD));

            inventory.setItem(2, new ItemStack(Items.IRON_INGOT, 2));
            inventory.setItem(20, new ItemStack(Items.IRON_INGOT, 2));
            taken = Payment.take(a, iron, 3);
            helper.assertTrue(taken == 3 && inventory.getItem(2).isEmpty() && ingots(inventory.getItem(20), 1)
                    && ingots(a.getOffhandItem(), 1), "taking three took " + taken + " and left " + inventory.getItem(2)
                    + " in the hotbar place 2, " + inventory.getItem(20) + " in the inventory place 20 and "
                    + a.getOffhandItem() + " in the off hand");

            taken = Payment.take(a, iron, 99);
            helper.assertTrue(taken == 2 && inventory.getItem(20).isEmpty() && a.getOffhandItem().isEmpty(),
                    "taking 99 of the two left took " + taken + " and left " + inventory.getItem(20)
                            + " in the inventory place 20 and " + a.getOffhandItem() + " in the off hand");
            helper.assertTrue(ingots(a.containerMenu.getCarried(), 5) && ingots(a.getItemBySlot(EquipmentSlot.HEAD), 1),
                    "after taking 99 the cursor holds " + a.containerMenu.getCarried() + " and the head "
                            + a.getItemBySlot(EquipmentSlot.HEAD));
        });
    }

    /**
     * Un'unita' ripara un pezzo rotto (design M4 §5.6 e §5.8): sul telaio di A con l'elmo Rottame a 0, con un lingotto
     * di ferro, il pulsante 24 da' {@code DONE}: l'elmo va a 45, il lingotto e' preso, suona la riparazione, nessuna
     * risposta e nessun messaggio. Il riassunto dell'entita', che prima non aveva l'elmo danneggiato (un'entita' appena
     * nata ha il riassunto nudo fino al suo primo tick), lo ha nello stesso tick: lo ha rifatto la riparazione.
     */
    private static void oneUnitRepairsABrokenPiece(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.HELMET));
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 1));
            StationMenu menu = bench.open(bench.a);
            helper.assertTrue(condition(frame, PieceSlot.HELMET) != PieceCondition.DAMAGED,
                    "premise: before 24 the entity summary already has the helmet damaged");
            assertPress(helper, menu, bench.a, 24, Outcome.DONE);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 45), "after 24");
            assertAfter(helper, bench, bench.a, menu, 0, Optional.empty(), List.of(Sound.REPAIR), "after 24");
            helper.assertTrue(condition(frame, PieceSlot.HELMET) == PieceCondition.DAMAGED,
                    "after 24 the entity summary has the helmet " + condition(frame, PieceSlot.HELMET));
        });
    }

    /**
     * "Tutto" porta un pezzo rotto al massimo e prende solo le unita' che servono (design M4 §5.8): sul telaio di A con
     * l'elmo a 0 e cinque lingotti, il pulsante 25 da' {@code DONE}, l'elmo va a 180 e A tiene un lingotto, con un
     * suono e nessuna risposta.
     */
    private static void repairAllFromBrokenTakesFourOfFive(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.HELMET));
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 5));
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 25, Outcome.DONE);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 180), "after 25");
            assertAfter(helper, bench, bench.a, menu, 1, Optional.empty(), List.of(Sound.REPAIR), "after 25");
        });
    }

    /**
     * "Tutto" con meno materiale di quanto serve ripara finche' il materiale basta (design M4 §5.8): sul telaio di A
     * con l'elmo a 0 e due lingotti, il pulsante 25 da' {@code DONE}, l'elmo va a 90 e i due lingotti sono presi.
     */
    private static void repairAllWithTwoIngotsStopsAtNinety(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.HELMET));
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 2));
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 25, Outcome.DONE);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 90), "after 25");
            assertAfter(helper, bench, bench.a, menu, 0, Optional.empty(), List.of(Sound.REPAIR), "after 25");
        });
    }

    /**
     * "Ripara" con tutti i pezzi scelti da' un'unita' a ogni pezzo riparabile, nell'ordine degli slot, finche' il
     * materiale basta, e salta un pezzo di un livello senza materiale (design M4 §5.8 e §19.4, scelta 11): sul telaio
     * di A con i sei pezzi Rottame a 0 e due lingotti, A sceglie tutti i pezzi e al tick dopo il pulsante 24 da'
     * {@code DONE}: elmo e torso a 45, gli altri a 0, i due lingotti presi e un solo suono. Al tick dopo il braccio
     * sinistro diventa un Industriale a 100 su 240, montato nel registro, A ha tre lingotti e il 24 ripara elmo e torso
     * a 90 e il braccio destro a 45; il sinistro resta a 100 e non conta fra i pezzi raggiunti.
     */
    private static void repairWithAllSelectedReachesThePiecesInOrder(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.values()));
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 2));
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 7, Outcome.SELECTED);
            bench.then(1, h -> {
                assertPress(h, menu, bench.a, 24, Outcome.DONE);
                assertDurabilities(h, frame, inSlotOrder(45, 45, 0, 0, 0, 0), "after 24 with all pieces selected");
                assertAfter(h, bench, bench.a, menu, 0, Optional.empty(), List.of(Sound.REPAIR),
                        "after 24 with all pieces selected");
            });
            bench.last(2, h -> {
                Piece industrial = new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 100);
                h.assertTrue(Compat.frameState().updatePlaced(h.getLevel().getServer(), frame.frameId(),
                        s -> s.mount(industrial)), "mounting the industrial left arm in the registry failed");
                bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 3));
                assertPress(h, menu, bench.a, 24, Outcome.DONE);
                assertDurabilities(h, frame, inSlotOrder(90, 90, 100, 45, 0, 0),
                        "after 24 with an industrial left arm");
                assertAfter(h, bench, bench.a, menu, 0, Optional.empty(), List.of(Sound.REPAIR, Sound.REPAIR),
                        "after 24 with an industrial left arm");
            });
        });
    }

    /**
     * Un pezzo al massimo, o tutti, non si riparano e nulla si paga (design M4 §19.3 e §19.4, scelta 4): sul telaio di
     * A con elmo e torso a 180 e tre lingotti, il pulsante 24 sull'elmo da' {@code REFUSED} con la risposta
     * {@code not_needed}; al tick dopo A sceglie tutti i pezzi e il 25 da' {@code REFUSED} con la risposta
     * {@code none_needed}. A tiene i tre lingotti, i pezzi restano a 180 e nulla suona.
     */
    private static void fullPiecesAnswerNotNeededOrNoneNeeded(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            Map<PieceSlot, Integer> full = Map.of(PieceSlot.HELMET, 180, PieceSlot.TORSO, 180);
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 180, PieceSlot.HELMET, PieceSlot.TORSO));
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 3));
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 24, Outcome.REFUSED);
            assertDurabilities(helper, frame, full, "after 24 on the full helmet");
            assertAfter(helper, bench, bench.a, menu, 3, reply(1, StationTexts.NOT_NEEDED), List.of(),
                    "after 24 on the full helmet");
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, 7, Outcome.SELECTED);
                assertPress(h, menu, bench.a, 25, Outcome.REFUSED);
                assertDurabilities(h, frame, full, "after 25 with all the full pieces selected");
                assertAfter(h, bench, bench.a, menu, 3, reply(2, StationTexts.NONE_NEEDED), List.of(),
                        "after 25 with all the full pieces selected");
            });
        });
    }

    /**
     * Senza materiale nulla cambia, e la risposta dice che cosa manca (design M4 §19.3 e §19.4, scelta 4): sul telaio
     * di A con l'elmo a 0 e nessun lingotto, il pulsante 24 da' {@code REFUSED} con la risposta {@code missing}, con
     * gli argomenti "1" e il nome del lingotto di ferro, la chiave che il client traduce; al tick dopo il 25 da' la
     * stessa risposta con il numero dopo. L'elmo resta a 0 e nulla suona.
     */
    private static void withoutMaterialAnswersMissing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.HELMET));
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 24, Outcome.REFUSED);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 0), "after 24 without iron");
            assertAfter(helper, bench, bench.a, menu, 0, missing(1), List.of(), "after 24 without iron");
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, 25, Outcome.REFUSED);
                assertDurabilities(h, frame, Map.of(PieceSlot.HELMET, 0), "after 25 without iron");
                assertAfter(h, bench, bench.a, menu, 0, missing(2), List.of(), "after 25 without iron");
            });
        });
    }

    /**
     * In creativa si ripara senza pagare (design M4 §5.6 e §5.8): A in creativa (la capacita'
     * {@code instabuild}, che la vista dice con {@code free}), sul suo telaio l'elmo a 0 e due lingotti; il pulsante 25
     * da' {@code DONE}, l'elmo va a 180 e A ha ancora i due lingotti.
     */
    private static void creativeRepairsForFree(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            bench.a.setGameMode(GameType.CREATIVE);
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.HELMET));
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 2));
            StationMenu menu = bench.open(bench.a);
            helper.assertTrue(menu.view().free(), "premise: in creative the opening view is not free");
            assertPress(helper, menu, bench.a, 25, Outcome.DONE);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 180), "after 25 in creative");
            assertAfter(helper, bench, bench.a, menu, 2, Optional.empty(), List.of(Sound.REPAIR),
                    "after 25 in creative");
        });
    }

    /**
     * La riparazione paga dalla barra, dall'inventario e dalla seconda mano, mai dal cursore (design M4 §5.6 e §19.4,
     * scelta 14): sul telaio di A elmo e torso a 0; A ha un lingotto nel posto 3 della barra, due nel posto 12
     * dell'inventario, tre nella seconda mano e cinque sul cursore del menu della stazione. Il pulsante 25 sull'elmo lo
     * porta a 180 e prende quattro lingotti: svuota i posti 3 e 12, ne lascia due nella seconda mano e i cinque sul
     * cursore. Al tick dopo la seconda mano e' vuota: A sceglie il torso, e il 24 da' {@code REFUSED} con la risposta
     * {@code missing}, perche' il ferro sul cursore non conta; il cursore ne ha ancora cinque e il torso resta a 0.
     */
    private static void paymentGoesHotbarInventoryOffhandNeverCursor(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.HELMET, PieceSlot.TORSO));
            Inventory inventory = bench.a.getInventory();
            inventory.setItem(3, new ItemStack(Items.IRON_INGOT, 1));
            inventory.setItem(12, new ItemStack(Items.IRON_INGOT, 2));
            bench.a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_INGOT, 3));
            StationMenu menu = bench.open(bench.a);
            menu.setCarried(new ItemStack(Items.IRON_INGOT, 5));
            assertPress(helper, menu, bench.a, 25, Outcome.DONE);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 180, PieceSlot.TORSO, 0), "after 25");
            helper.assertTrue(inventory.getItem(3).isEmpty() && inventory.getItem(12).isEmpty()
                    && ingots(bench.a.getOffhandItem(), 2) && ingots(menu.getCarried(), 5), "after 25 the hotbar "
                    + "place 3 holds " + inventory.getItem(3) + ", the inventory place 12 " + inventory.getItem(12)
                    + ", the off hand " + bench.a.getOffhandItem() + " and the cursor " + menu.getCarried());
            assertAfter(helper, bench, bench.a, menu, 2, Optional.empty(), List.of(Sound.REPAIR), "after 25");
            bench.last(1, h -> {
                bench.a.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                assertPress(h, menu, bench.a, 1, Outcome.SELECTED);
                assertPress(h, menu, bench.a, 24, Outcome.REFUSED);
                assertDurabilities(h, frame, Map.of(PieceSlot.HELMET, 180, PieceSlot.TORSO, 0),
                        "after 24 on the torso with iron only on the cursor");
                h.assertTrue(ingots(menu.getCarried(), 5), "after 24 on the torso the cursor holds "
                        + menu.getCarried());
                assertAfter(h, bench, bench.a, menu, 0, missing(1), List.of(Sound.REPAIR),
                        "after 24 on the torso with iron only on the cursor");
            });
        });
    }

    /**
     * Il registro che rifiuta la scrittura non prende nulla e lo dice (design M4 §5.6 e §19.3): sul telaio di A con
     * l'elmo a 0 e due lingotti, con la scrittura rifiutata il pulsante 24 da' {@code FAILED} con la risposta
     * {@code failed}; A tiene i due lingotti, l'elmo resta a 0 e nulla suona. La scrittura rifiutata si apre e si
     * chiude nello stesso corpo sincrono: i test girano insieme sullo stesso registro.
     */
    private static void refusedWriteAnswersFailedAndTakesNothing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(scrapAt(bench.a, 0, PieceSlot.HELMET));
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 2));
            StationMenu menu = bench.open(bench.a);
            Outcome repair;
            try (GameTests.Refusal refusal = Compat.gameTests().refusePlacedUpdates(helper.getLevel().getServer())) {
                repair = StationActions.press(menu, bench.a, 24);
            }
            helper.assertTrue(repair == Outcome.FAILED, "24 with the write refused gave " + repair);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 0), "after 24 with the write refused");
            assertAfter(helper, bench, bench.a, menu, 2, reply(1, StationTexts.FAILED), List.of(),
                    "after 24 with the write refused");
        });
    }

    /**
     * Con nulla da riparare scelto non si risponde e non si paga (design M4 §19.4, scelte 5 e 11): sul telaio di A con
     * una cella e un elmo Industriale a 100 su 240, montato nel registro (alla stazione l'Industriale non ha
     * materiale), e tre lingotti, un tick per ciascuno: la cella e 24; il torso, che manca, e 25; l'elmo e 24; tutti i
     * pezzi e 25. Ogni volta {@code REFUSED} senza risposta: A tiene i tre lingotti, l'elmo resta a 100 e nulla suona.
     */
    private static void cellOrEmptySlotSelectedGivesNoReply(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            FrameState state = ownedBy(bench.a);
            state.insertCell(new EnergyCell(RedstoneExoframes.config().energy.cellCapacity, 3_000));
            ExoframeEntity frame = bench.frame(state);
            Piece industrial = new Piece(PieceSlot.HELMET, Tier.INDUSTRIAL, 240, 100);
            helper.assertTrue(Compat.frameState().updatePlaced(helper.getLevel().getServer(), frame.frameId(),
                    s -> s.mount(industrial)), "mounting the industrial helmet in the registry failed");
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 3));
            StationMenu menu = bench.open(bench.a);
            assertNothingToRepair(helper, bench, menu, frame, 6, 24);
            bench.then(1, h -> assertNothingToRepair(h, bench, menu, frame, 1, 25));
            bench.then(2, h -> assertNothingToRepair(h, bench, menu, frame, 0, 24));
            bench.last(3, h -> assertNothingToRepair(h, bench, menu, frame, 7, 25));
        });
    }

    /**
     * Due menu sullo stesso telaio nello stesso tick pagano una volta sola (design M4 §5.6: ogni azione rilegge il
     * record): sul telaio di A, sbloccato, l'elmo a 0; A e B, accanto, hanno cinque lingotti ciascuno e un menu
     * ciascuno. Nello stesso tick il 25 di A da' {@code DONE}, l'elmo va a 180 e A tiene un lingotto; il 25 di B da'
     * {@code REFUSED} con la risposta {@code not_needed}, perche' l'elmo e' gia' al massimo, e B tiene i cinque
     * lingotti. Suona una riparazione sola.
     */
    private static void twoMenusRepairingOneFramePayOnce(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ServerPlayer b = bench.player(Bench.OTHER_STAND);
            FrameState state = scrapAt(bench.a, 0, PieceSlot.HELMET);
            state.setUnlocked(true);
            ExoframeEntity frame = bench.frame(state);
            bench.a.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 5));
            b.getInventory().setItem(0, new ItemStack(Items.IRON_INGOT, 5));
            StationMenu menuOfA = bench.open(bench.a);
            StationMenu menuOfB = bench.open(b);
            assertPress(helper, menuOfA, bench.a, 25, Outcome.DONE);
            assertPress(helper, menuOfB, b, 25, Outcome.REFUSED);
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 180), "after the two 25 of the same tick");
            assertAfter(helper, bench, bench.a, menuOfA, 1, Optional.empty(), List.of(Sound.REPAIR),
                    "after the 25 of A");
            assertAfter(helper, bench, b, menuOfB, 5, reply(1, StationTexts.NOT_NEEDED), List.of(Sound.REPAIR),
                    "after the 25 of B in the same tick");
        });
    }

    /**
     * A sceglie {@code selection} e preme {@code button}, che deve dare {@code REFUSED} senza risposta e senza nulla
     * preso ne' cambiato: l'elmo Industriale a 100, i tre lingotti, nessun suono e nessun messaggio.
     */
    private static void assertNothingToRepair(GameTestHelper helper, Bench bench, StationMenu menu,
            ExoframeEntity frame, int selection, int button) {
        String when = "after " + selection + " and " + button;
        assertPress(helper, menu, bench.a, selection, Outcome.SELECTED);
        assertPress(helper, menu, bench.a, button, Outcome.REFUSED);
        assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 100), when);
        assertAfter(helper, bench, bench.a, menu, 3, Optional.empty(), List.of(), when);
    }

    /**
     * Cio' che si controlla dopo un pulsante, oltre al record (design M4 §5.6 e §19.3): i lingotti di ferro di chi ha
     * premuto ({@link #ingotsOf}), la risposta del suo menu, i suoni del banco e nessun messaggio della mod arrivato a
     * lui: le risposte stanno nel menu, mai sulla barra delle azioni.
     */
    private static void assertAfter(GameTestHelper helper, Bench bench, ServerPlayer player, StationMenu menu,
            int ingots, Optional<StationView.Reply> reply, List<Sound> sounds, String when) {
        String name = player.getGameProfile().getName();
        helper.assertTrue(ingotsOf(player) == ingots, when + " " + name + " has " + ingotsOf(player)
                + " iron ingots, expected " + ingots);
        helper.assertTrue(menu.reply().equals(reply), when + " the reply of " + name + " is " + menu.reply()
                + ", expected " + reply);
        bench.assertSounds(sounds, when);
        helper.assertTrue(modMessages(player) == 0, when + " the messages to " + name + " are "
                + Compat.gameTests().messagesTo(player));
    }

    /** Il record ha i pezzi degli slot dati, con quelle durate, e nessun altro. */
    private static void assertDurabilities(GameTestHelper helper, ExoframeEntity frame,
            Map<PieceSlot, Integer> expected, String when) {
        Map<PieceSlot, Integer> actual = new TreeMap<>();
        recordState(helper, frame).pieces().forEach((slot, piece) -> actual.put(slot, piece.durability()));
        helper.assertTrue(actual.equals(expected), when + " the record has the durabilities " + actual
                + ", expected " + new TreeMap<>(expected));
    }

    /** Lo stato del giocatore con i pezzi Rottame degli slot dati, tutti con la durata data su 180. */
    private static FrameState scrapAt(ServerPlayer owner, int durability, PieceSlot... slots) {
        FrameState state = ownedBy(owner);
        for (PieceSlot slot : slots) {
            state.mount(new Piece(slot, Tier.SCRAP, 180, durability));
        }
        return state;
    }

    /** Le durate dei sei slot nell'ordine di {@link PieceSlot}: elmo, torso, braccia sinistro e destro, gambe. */
    private static Map<PieceSlot, Integer> inSlotOrder(int... durabilities) {
        Map<PieceSlot, Integer> map = new TreeMap<>();
        for (int i = 0; i < durabilities.length; i++) {
            map.put(PieceSlot.values()[i], durabilities[i]);
        }
        return map;
    }

    /** La condizione del pezzo dello slot nel riassunto dell'entita'; null se il riassunto non lo ha. */
    private static PieceCondition condition(ExoframeEntity frame, PieceSlot slot) {
        SuitSummary.PieceLook look = frame.summary().pieces().get(slot);
        return look == null ? null : look.condition();
    }

    /** La risposta della stazione con il numero e la chiave dati, senza argomenti. */
    private static Optional<StationView.Reply> reply(int serial, String key) {
        return Optional.of(new StationView.Reply(serial, key, List.of()));
    }

    /**
     * La risposta del materiale che manca, con il numero dato: il numero "1" come testo e il nome del lingotto di ferro
     * come chiave che il client traduce.
     */
    private static Optional<StationView.Reply> missing(int serial) {
        return Optional.of(new StationView.Reply(serial, StationTexts.MISSING, List.of(StationView.ReplyArg.plain("1"),
                StationView.ReplyArg.translatable("item.minecraft.iron_ingot"))));
    }

    /** I lingotti di ferro del giocatore che il pagamento vede: l'inventario principale e la seconda mano. */
    private static int ingotsOf(ServerPlayer player) {
        ItemStack offhand = player.getOffhandItem();
        return countInMainInventory(player, Items.IRON_INGOT) + (offhand.is(Items.IRON_INGOT) ? offhand.getCount() : 0);
    }

    /** Controlla che {@code what} abbia dato l'oggetto atteso. */
    private static void assertItem(GameTestHelper helper, Item actual, Item expected, String what) {
        helper.assertTrue(actual == expected, what + " gave " + actual + ", expected " + expected);
    }

    /** I punti di un'unita' del pezzo dello slot nella vista; -1 se lo slot e' vuoto. */
    private static int unitPoints(StationView view, PieceSlot slot) {
        StationView.PieceInfo piece = view.pieces().get(slot);
        return piece == null ? -1 : piece.unitPoints();
    }

    /** Vero se lo stack e' di lingotti di ferro, con quel conto. */
    private static boolean ingots(ItemStack stack, int count) {
        return stack.is(Items.IRON_INGOT) && stack.getCount() == count;
    }
}
