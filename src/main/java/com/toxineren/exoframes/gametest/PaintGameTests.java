package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.station.StationMenu;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Test in gioco della vernice alla stazione di manutenzione (design M4 §21): le sedici tinte della tavolozza
 * ({@link DyePalette}) sono quelle del gioco (§21.3, punto 1), e la vista porta quante ne ha il giocatore, contate
 * dove si pagano, e i due costi (§21.7). I test con la stazione stanno sul banco dei test della stazione
 * ({@code Bench}), con A in sopravvivenza e un suo telaio con i sei pezzi. Le tinte delle prove sono il lime e il blu
 * ({@link #LIME}, {@link #BLUE}). Gli aiuti comuni stanno in {@link GameTestKit}.
 */
public final class PaintGameTests {
    /** Il lime, nell'ordine di {@link DyePalette}. */
    private static final int LIME = 5;
    /** Il blu, nell'ordine di {@link DyePalette}. */
    private static final int BLUE = 11;

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public PaintGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "gameDyesMatchThePalette", PaintGameTests::gameDyesMatchThePalette);
        add(tests, "viewCarriesDyesAndCosts", PaintGameTests::viewCarriesDyesAndCosts);
        return tests;
    }

    /**
     * La tavolozza e' quella del gioco (design M4 §21.3, punto 1), sulle quattro varianti. Per ognuna delle sedici
     * tinte: l'oggetto {@code minecraft:<nome>_dye} c'e' ed e' una tinta ({@code DyeItem}), con quell'indice e quel
     * nome nel gioco ({@code DyeColor}); la chiave del suo nome e' quella che la stazione dice al client; e il colore
     * che il gioco le da' ({@code GameTests.gameDyeColour}) e' l'intero della tavolozza. Un test in mondo perche'
     * {@code DyeColor} su 1.20.1-forge non si carica in un JUnit.
     */
    private static void gameDyesMatchThePalette(GameTestHelper helper) {
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            String name = DyePalette.name(dye);
            ResourceLocation id = ResourceLocation.tryParse("minecraft:" + name + "_dye");
            helper.assertTrue(id != null && BuiltInRegistries.ITEM.containsKey(id), "dye " + dye + " is called " + name
                    + ", and the game has no item " + id);
            Item item = BuiltInRegistries.ITEM.get(id);
            helper.assertTrue(item instanceof DyeItem, id + " is not a dye but " + item.getClass());
            DyeColor game = ((DyeItem) item).getDyeColor();
            helper.assertTrue(game.getId() == dye && game.getName().equals(name), id + " is the dye " + game.getId()
                    + " of the game, called " + game.getName() + ", expected " + dye + " and " + name);
            helper.assertTrue(item.getDescriptionId().equals(DyePalette.nameKey(dye)), id + " has the name key "
                    + item.getDescriptionId() + ", expected " + DyePalette.nameKey(dye));
            int colour = Compat.gameTests().gameDyeColour(dye);
            helper.assertTrue(colour == DyePalette.rgb(dye), String.format(Locale.ROOT,
                    "%s has the colour %06X in the game, expected %06X", id, colour, DyePalette.rgb(dye)));
        }
        helper.succeed();
    }

    /**
     * La vista porta le tinte del giocatore e i due costi (design M4 §21.7). A ha tre lime nel posto 0 della barra, due
     * lime rinominate nel posto 12 dell'inventario e una blu nella seconda mano: la vista dell'apertura conta cinque
     * lime, una blu e nessun'altra tinta, vuole una tinta per regione, anche per un preset (la config predefinita), e
     * ha tre preset vuoti, non in sola lettura. I due costi vengono ognuno dalla sua chiave della config: con 2 e 3
     * un'altra apertura porta 2 e 3; le chiavi si cambiano e si rimettono nello stesso corpo sincrono, perche' i test
     * girano insieme sullo stesso server. Poi quattro lime sul cursore del menu: in cinque tick senza cambi il menu,
     * ancora aperto, non manda nessuna vista, perche' il cursore non conta e due viste con lo stesso contenuto sono
     * uguali. Poi una lime in meno nella barra: al tick dopo il menu ha mandato una vista, che ne conta quattro.
     */
    private static void viewCarriesDyesAndCosts(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = bench.frame(withPieces(bench.a, PieceSlot.values()));
            Inventory inventory = bench.a.getInventory();
            inventory.setItem(0, new ItemStack(Items.LIME_DYE, 3));
            inventory.setItem(12, renamed(helper, bench.a, new ItemStack(Items.LIME_DYE, 2), "Frame green"));
            bench.a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BLUE_DYE, 1));
            StationMenu menu = bench.open(bench.a);
            assertPaint(helper, menu.view(), paint(5, 1, 1, 1), "the opening view");

            ExoframesConfig.Station config = RedstoneExoframes.config().station;
            int dyesPerRegion = config.paintDyesPerRegion;
            int presetDyesPerRegion = config.presetDyesPerRegion;
            StationView dearer;
            try {
                config.paintDyesPerRegion = 2;
                config.presetDyesPerRegion = 3;
                dearer = StationMenu.opening(bench.a, menu.stationPos(), placedRecord(helper, frame)).view();
            } finally {
                config.paintDyesPerRegion = dyesPerRegion;
                config.presetDyesPerRegion = presetDyesPerRegion;
            }
            assertPaint(helper, dearer, paint(5, 1, 2, 3), "with the costs 2 and 3 in the config an opening view");

            menu.setCarried(new ItemStack(Items.LIME_DYE, 4));
            bench.then(5, h -> {
                h.assertTrue(bench.a.containerMenu == menu && menu.viewsSent() == 0, "in five quiet ticks with four "
                        + "dyes on the cursor " + menu.viewsSent() + " views were sent, the last with "
                        + menu.lastSentView().paint() + ", and the open menu is " + bench.a.containerMenu);
                inventory.getItem(0).shrink(1);
            });
            bench.last(6, h -> {
                h.assertTrue(menu.viewsSent() == 1, "a tick after taking one dye " + menu.viewsSent()
                        + " views were sent");
                assertPaint(h, menu.lastSentView(), paint(4, 1, 1, 1), "a tick after taking one dye the last view");
            });
        });
    }

    /** I dati della vernice con quel numero di lime e di blu, quei costi, e tre preset vuoti da scrivere. */
    private static StationView.PaintInfo paint(int lime, int blue, int dyesPerRegion, int presetDyesPerRegion) {
        List<Integer> dyes = new ArrayList<>(Collections.nCopies(DyePalette.DYES, 0));
        dyes.set(LIME, lime);
        dyes.set(BLUE, blue);
        return new StationView.PaintInfo(dyes, dyesPerRegion, presetDyesPerRegion,
                Collections.nCopies(StationView.PaintInfo.PRESETS, ColorPreset.EMPTY), false);
    }

    /** La vista porta quei dati della vernice. */
    private static void assertPaint(GameTestHelper helper, StationView view, StationView.PaintInfo expected,
            String what) {
        helper.assertTrue(view.paint().equals(expected), what + " carries " + view.paint() + ", expected " + expected);
    }

    /**
     * Lo stack con quel nome, messo da un'incudine del gioco ({@link AnvilMenu}): si usa allo stesso modo sulle due
     * versioni, mentre il modo in cui uno stack tiene il nome cambia. L'incudine non si apre e non sta nel mondo.
     */
    private static ItemStack renamed(GameTestHelper helper, ServerPlayer player, ItemStack stack, String name) {
        AnvilMenu anvil = new AnvilMenu(0, player.getInventory(), ContainerLevelAccess.NULL);
        anvil.getSlot(AnvilMenu.INPUT_SLOT).set(stack);
        anvil.setItemName(name);
        ItemStack result = anvil.getSlot(AnvilMenu.RESULT_SLOT).getItem().copy();
        helper.assertTrue(result.is(stack.getItem()) && result.getCount() == stack.getCount()
                && result.getHoverName().getString().equals(name), "premise: the anvil gave " + result + " called "
                + result.getHoverName().getString() + " for " + stack);
        return result;
    }
}
