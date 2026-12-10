package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.Payment;
import com.toxineren.exoframes.station.RepairMaterial;
import com.toxineren.exoframes.station.StationMenu;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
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

/**
 * Test in gioco della riparazione alla stazione di manutenzione (design M4 §19): il materiale che ripara i pezzi
 * Rottame, l'oggetto dell'id {@code station.repairMaterialScrap} della config, risolto sul server da
 * {@link RepairMaterial} (design M4 §19.4, scelta 10); la vista con i punti di un'unita' per pezzo, il materiale e il
 * suo conto, seconda mano compresa (scelte 9 e 11); il pagamento di {@link Payment}, nell'ordine del cambio cella e mai
 * dal cursore (scelta 14). I test con la stazione stanno sul banco dei test della stazione ({@code Bench}). I WARN che
 * i test provocano di proposito li conta il controllo del log di {@code tools/run_gametests.sh}, con i conteggi di
 * {@code tools/log_allowlist.txt}. Gli aiuti comuni stanno in {@link GameTestKit}.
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
     * tre svuota il posto 2 della barra prima di toccare il posto 20.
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
        });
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
