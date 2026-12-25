package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.ItemDataAccess.PieceData;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Decal;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.FrameFitting;
import com.toxineren.exoframes.frame.FramePlacement;
import com.toxineren.exoframes.frame.FrameSounds.Sound;
import com.toxineren.exoframes.station.StationActions;
import com.toxineren.exoframes.station.StationActions.Outcome;
import com.toxineren.exoframes.station.StationMenu;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/**
 * Test in gioco della vernice alla stazione di manutenzione (design M4 §21): le sedici tinte della tavolozza
 * ({@link DyePalette}) sono quelle del gioco (§21.3, punto 1); la vista porta quante ne ha il giocatore, contate dove
 * si pagano, e i due costi (§21.7); e i pulsanti 32-48 e 64-80 sul server (§5.6, §5.9 e §21.3, punto 7): i pezzi e le
 * regioni che cambiano, le tinte prese, un solo suono {@code PAINT} per pulsante e la risposta
 * {@link StationTexts#MISSING} nel menu. I test con la stazione stanno sul banco dei test della stazione
 * ({@code Bench}), con A in sopravvivenza e un suo telaio di oggi con i sei pezzi Rottame, dove non e' detto altro. Le
 * tinte delle prove sono il lime e il blu ({@link #LIME}, {@link #BLUE}). Dopo ogni pulsante che dipinge, o che
 * dovrebbe, si controllano i colori di tutti i pezzi, nel registro e sull'entita' insieme ({@link #assertPainted}), e
 * le tinte rimaste a chi preme, la risposta del suo menu, i suoni e che nessun messaggio della mod sia arrivato sulla
 * barra delle azioni ({@link #assertAfter}). Gli aiuti comuni stanno in {@link GameTestKit}.
 */
public final class PaintGameTests {
    /** Il lime, nell'ordine di {@link DyePalette}. */
    private static final int LIME = 5;
    /** Il blu, nell'ordine di {@link DyePalette}. */
    private static final int BLUE = 11;

    /** Il pulsante 37: il primario della scelta con il lime. */
    private static final int LIME_PRIMARY = paintButton(PaintRegion.PRIMARY, LIME);
    /** Il pulsante 69: il secondario della scelta con il lime. */
    private static final int LIME_SECONDARY = paintButton(PaintRegion.SECONDARY, LIME);
    /** Il pulsante 43: il primario della scelta con il blu. */
    private static final int BLUE_PRIMARY = paintButton(PaintRegion.PRIMARY, BLUE);
    /** Il pulsante 75: il secondario della scelta con il blu. */
    private static final int BLUE_SECONDARY = paintButton(PaintRegion.SECONDARY, BLUE);
    /** Il pulsante 48: il primario della scelta al colore del livello. */
    private static final int LEVEL_PRIMARY = paintButton(PaintRegion.PRIMARY, DyePalette.DYES);
    /** Il pulsante 80: il secondario della scelta al colore del livello. */
    private static final int LEVEL_SECONDARY = paintButton(PaintRegion.SECONDARY, DyePalette.DYES);

    /** I colori di un pezzo mai dipinto: quello del livello nelle due regioni. */
    private static final Colors UNPAINTED = new Colors(Appearance.UNPAINTED, Appearance.UNPAINTED);
    /** Il solo primario lime. */
    private static final Colors LIME_ONLY = new Colors(DyePalette.rgb(LIME), Appearance.UNPAINTED);
    /** Il primario lime e il secondario blu. */
    private static final Colors LIME_AND_BLUE = new Colors(DyePalette.rgb(LIME), DyePalette.rgb(BLUE));

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public PaintGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "gameDyesMatchThePalette", PaintGameTests::gameDyesMatchThePalette);
        add(tests, "viewCarriesDyesAndCosts", PaintGameTests::viewCarriesDyesAndCosts);
        add(tests, "oneDyePaintsOneRegionOfOnePiece", PaintGameTests::oneDyePaintsOneRegionOfOnePiece);
        add(tests, "secondaryPaintsOnlyTheSecondary", PaintGameTests::secondaryPaintsOnlyTheSecondary);
        add(tests, "allPiecesPayOnlyTheRegionsThatChange", PaintGameTests::allPiecesPayOnlyTheRegionsThatChange);
        add(tests, "allIsAllOrNothing", PaintGameTests::allIsAllOrNothing);
        add(tests, "sameColourCostsNothing", PaintGameTests::sameColourCostsNothing);
        add(tests, "tierColourIsFree", PaintGameTests::tierColourIsFree);
        add(tests, "legsSecondaryFollowsTheBuild", PaintGameTests::legsSecondaryFollowsTheBuild);
        add(tests, "dyesArePaidHotbarInventoryOffhandNeverCursor",
                PaintGameTests::dyesArePaidHotbarInventoryOffhandNeverCursor);
        add(tests, "creativePaintsForFree", PaintGameTests::creativePaintsForFree);
        add(tests, "pieceRemovedByAnotherIsNotPainted", PaintGameTests::pieceRemovedByAnotherIsNotPainted);
        add(tests, "refusedWriteTakesNoDyes", PaintGameTests::refusedWriteTakesNoDyes);
        add(tests, "twoMenusPaintingOneFramePayOnce", PaintGameTests::twoMenusPaintingOneFramePayOnce);
        add(tests, "paintingTakesTheWriteTurn", PaintGameTests::paintingTakesTheWriteTurn);
        add(tests, "decalsSurvivePainting", PaintGameTests::decalsSurvivePainting);
        add(tests, "brokenPieceIsPainted", PaintGameTests::brokenPieceIsPainted);
        add(tests, "paintedPieceKeepsItsColoursOffTheFrame", PaintGameTests::paintedPieceKeepsItsColoursOffTheFrame);
        add(tests, "paintedFrameKeepsItsColoursWhenWorn", PaintGameTests::paintedFrameKeepsItsColoursWhenWorn);
        add(tests, "anotherPlayersPaintReachesTheView", PaintGameTests::anotherPlayersPaintReachesTheView);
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

    /**
     * Una tinta dipinge una regione di un pezzo (design M4 §5.9 e §21.3, punto 7): A, con tre lime e tre blu, sceglie
     * il torso, e il pulsante 37 da' {@code DONE}. Cambia solo il primario del torso, nel registro e, nello stesso
     * tick, sull'entita'; A paga una lime, suona una volta e non c'e' risposta.
     */
    private static void oneDyePaintsOneRegionOfOnePiece(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of()));
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 1, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            assertPainted(helper, frame, Map.of(PieceSlot.TORSO, LIME_ONLY), "after 37 on the torso");
            assertAfter(helper, bench, bench.a, menu, 2, 3, Optional.empty(), List.of(Sound.PAINT),
                    "after 37 on the torso");
        });
    }

    /**
     * I pulsanti 64-79 dipingono solo il secondario (design M4 §5.6 e §5.9): sul torso di A, gia' con il primario lime,
     * il 75 da' {@code DONE}: il secondario diventa blu, il primario resta lime, e A paga una blu.
     */
    private static void secondaryPaintsOnlyTheSecondary(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of(PieceSlot.TORSO, LIME_ONLY)));
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 1, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, BLUE_SECONDARY, Outcome.DONE);
            assertPainted(helper, frame, Map.of(PieceSlot.TORSO, LIME_AND_BLUE), "after 75 on the torso");
            assertAfter(helper, bench, bench.a, menu, 3, 2, Optional.empty(), List.of(Sound.PAINT),
                    "after 75 on the torso");
        });
    }

    /**
     * Con "All" si paga solo cio' che cambia (design M4 §5.9): l'elmo e la gamba sinistra hanno gia' il primario lime,
     * A ha sei lime, e il 37 da' {@code DONE}: i sei pezzi hanno il primario lime, A ha pagato quattro lime, e il suono
     * e' uno solo. Quante tinte vuole una regione lo dice {@code station.paintDyesPerRegion}, non la chiave dei preset:
     * al tick dopo, con 2 e 3 nella config, il 75 dipinge i quattro secondari e prende otto blu. Le due chiavi si
     * cambiano e si rimettono nello stesso corpo sincrono, perche' i test girano insieme sullo stesso server.
     */
    private static void allPiecesPayOnlyTheRegionsThatChange(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench,
                    sixPieces(bench.a, each(LIME_ONLY, PieceSlot.HELMET, PieceSlot.LEFT_LEG)));
            giveDyes(bench.a, 6, 9);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 7, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            assertPainted(helper, frame, each(LIME_ONLY, PieceSlot.values()), "after 37 on all the pieces");
            assertAfter(helper, bench, bench.a, menu, 2, 9, Optional.empty(), List.of(Sound.PAINT),
                    "after 37 on all the pieces");
            bench.last(1, h -> {
                ExoframesConfig.Station config = RedstoneExoframes.config().station;
                int dyesPerRegion = config.paintDyesPerRegion;
                int presetDyesPerRegion = config.presetDyesPerRegion;
                try {
                    config.paintDyesPerRegion = 2;
                    config.presetDyesPerRegion = 3;
                    assertPress(h, menu, bench.a, BLUE_SECONDARY, Outcome.DONE);
                } finally {
                    config.paintDyesPerRegion = dyesPerRegion;
                    config.presetDyesPerRegion = presetDyesPerRegion;
                }
                Map<PieceSlot, Colors> painted = each(LIME_ONLY, PieceSlot.values());
                painted.putAll(each(LIME_AND_BLUE, PieceSlot.HELMET, PieceSlot.TORSO, PieceSlot.LEFT_ARM,
                        PieceSlot.RIGHT_ARM));
                assertPainted(h, frame, painted, "after 75 on all the pieces, two dyes for each region");
                assertAfter(h, bench, bench.a, menu, 2, 1, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "after 75 on all the pieces, two dyes for each region");
            });
        });
    }

    /**
     * Tutto o niente (design M4 §5.9 e §21.3, punto 7): con "All" il 37 vuole sei lime e A ne ha cinque. Da'
     * {@code REFUSED}: nessun pezzo cambia, A tiene le cinque lime e nulla suona. La risposta {@code missing} dice
     * quante ne vuole il clic, "6", non quante ne mancano, e il nome della tinta, la chiave che il client traduce.
     */
    private static void allIsAllOrNothing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of()));
            giveDyes(bench.a, 5, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 7, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.REFUSED);
            assertPainted(helper, frame, Map.of(), "after 37 on all the pieces with five dyes");
            assertAfter(helper, bench, bench.a, menu, 5, 3, missingLime("6"), List.of(),
                    "after 37 on all the pieces with five dyes");
        });
    }

    /**
     * Ridipingere con il colore che c'e' gia' non fa nulla e non costa (design M4 §5.9 e §21.3, punto 7): sul torso,
     * gia' con il primario lime, il 37 da' {@code REFUSED} senza risposta, e A tiene le sue tinte. Al tick dopo lo
     * stesso pulsante sull'elmo da' {@code DONE} e prende una lime; ripetuto al tick dopo ancora da' {@code REFUSED}, e
     * il conto non cala una seconda volta.
     */
    private static void sameColourCostsNothing(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of(PieceSlot.TORSO, LIME_ONLY)));
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 1, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.REFUSED);
            assertPainted(helper, frame, Map.of(PieceSlot.TORSO, LIME_ONLY), "after 37 on the lime torso");
            assertAfter(helper, bench, bench.a, menu, 3, 3, Optional.empty(), List.of(), "after 37 on the lime torso");
            Map<PieceSlot, Colors> both = each(LIME_ONLY, PieceSlot.HELMET, PieceSlot.TORSO);
            bench.then(1, h -> {
                assertPress(h, menu, bench.a, 0, Outcome.SELECTED);
                assertPress(h, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
                assertPainted(h, frame, both, "after 37 on the helmet");
                assertAfter(h, bench, bench.a, menu, 2, 3, Optional.empty(), List.of(Sound.PAINT),
                        "after 37 on the helmet");
            });
            bench.last(2, h -> {
                assertPress(h, menu, bench.a, LIME_PRIMARY, Outcome.REFUSED);
                assertPainted(h, frame, both, "after the second 37 on the helmet");
                assertAfter(h, bench, bench.a, menu, 2, 3, Optional.empty(), List.of(Sound.PAINT),
                        "after the second 37 on the helmet");
            });
        });
    }

    /**
     * Tornare al colore del livello e' gratis (design M4 §5.9): A non ha tinte, e il torso e' lime e blu. Il 48 da'
     * {@code DONE} e riporta il solo primario al colore del livello ({@code UNPAINTED}); al tick dopo l'80 fa lo stesso
     * con il secondario. L'elmo, lime e non scelto, resta com'e'.
     */
    private static void tierColourIsFree(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a,
                    Map.of(PieceSlot.HELMET, LIME_ONLY, PieceSlot.TORSO, LIME_AND_BLUE)));
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 1, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LEVEL_PRIMARY, Outcome.DONE);
            assertPainted(helper, frame, Map.of(PieceSlot.HELMET, LIME_ONLY, PieceSlot.TORSO,
                    new Colors(Appearance.UNPAINTED, DyePalette.rgb(BLUE))), "after 48 on the torso");
            assertAfter(helper, bench, bench.a, menu, 0, 0, Optional.empty(), List.of(Sound.PAINT),
                    "after 48 on the torso");
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, LEVEL_SECONDARY, Outcome.DONE);
                assertPainted(h, frame, Map.of(PieceSlot.HELMET, LIME_ONLY), "after 80 on the torso");
                assertAfter(h, bench, bench.a, menu, 0, 0, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "after 80 on the torso");
            });
        });
    }

    /**
     * Le gambe del telaio di oggi non hanno il secondario, quelle del pesante si' (design M4 §5.9). Sulla gamba
     * sinistra di oggi il 69 da' {@code REFUSED} senza risposta e senza pagare; al tick dopo, con "All", le due gambe
     * si saltano e bastano le quattro lime che A ha. Al tick dopo ancora c'e' un pesante al suo posto: lo stesso clic
     * vuole sei lime e dipinge anche le gambe.
     */
    private static void legsSecondaryFollowsTheBuild(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            Colors limeSecondary = new Colors(Appearance.UNPAINTED, DyePalette.rgb(LIME));
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of()));
            giveDyes(bench.a, 4, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 4, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_SECONDARY, Outcome.REFUSED);
            assertPainted(helper, frame, Map.of(), "after 69 on the left leg");
            assertAfter(helper, bench, bench.a, menu, 4, 3, Optional.empty(), List.of(), "after 69 on the left leg");
            bench.then(1, h -> {
                assertPress(h, menu, bench.a, 7, Outcome.SELECTED);
                assertPress(h, menu, bench.a, LIME_SECONDARY, Outcome.DONE);
                assertPainted(h, frame, each(limeSecondary, PieceSlot.HELMET, PieceSlot.TORSO, PieceSlot.LEFT_ARM,
                        PieceSlot.RIGHT_ARM), "after 69 on all the pieces of today's frame");
                assertAfter(h, bench, bench.a, menu, 0, 3, Optional.empty(), List.of(Sound.PAINT),
                        "after 69 on all the pieces of today's frame");
            });
            bench.last(2, h -> {
                removeFrame(h.getLevel().getServer(), frame);
                ExoframeEntity heavy = shown(bench, withPieces(bench.a, FrameBuild.HEAVY, PieceSlot.values()));
                giveDyes(bench.a, 6, 3);
                StationMenu onHeavy = bench.open(bench.a);
                assertPress(h, onHeavy, bench.a, 7, Outcome.SELECTED);
                assertPress(h, onHeavy, bench.a, LIME_SECONDARY, Outcome.DONE);
                assertPainted(h, heavy, each(limeSecondary, PieceSlot.values()), "after 69 on all the heavy pieces");
                assertAfter(h, bench, bench.a, onHeavy, 0, 3, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "after 69 on all the heavy pieces");
            });
        });
    }

    /**
     * Le tinte si pagano dalla barra, dall'inventario e dalla seconda mano, mai dal cursore, e con qualunque nome
     * (design M4 §5.6 e §21.7): sul telaio di A ci sono elmo, torso e braccio sinistro; A ha una lime nel posto 3 della
     * barra, una rinominata nel posto 12 dell'inventario, una nella seconda mano e cinque sul cursore del menu. Con
     * "All" il 37 da' {@code DONE} e prende le tre lime, e sul cursore ne restano cinque. Al tick dopo il 69 da'
     * {@code REFUSED} con la risposta {@code missing}, tre lime, perche' quelle sul cursore non contano.
     */
    private static void dyesArePaidHotbarInventoryOffhandNeverCursor(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            PieceSlot[] three = {PieceSlot.HELMET, PieceSlot.TORSO, PieceSlot.LEFT_ARM};
            ExoframeEntity frame = shown(bench, withPieces(bench.a, three));
            Inventory inventory = bench.a.getInventory();
            inventory.setItem(3, new ItemStack(Items.LIME_DYE));
            inventory.setItem(12, renamed(helper, bench.a, new ItemStack(Items.LIME_DYE), "Frame green"));
            bench.a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.LIME_DYE));
            StationMenu menu = bench.open(bench.a);
            menu.setCarried(new ItemStack(Items.LIME_DYE, 5));
            assertPress(helper, menu, bench.a, 7, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            assertPainted(helper, frame, each(LIME_ONLY, three), "after 37 on the three pieces");
            assertAfter(helper, bench, bench.a, menu, 0, 0, Optional.empty(), List.of(Sound.PAINT),
                    "after 37 on the three pieces");
            assertFiveOnTheCursor(helper, menu, "after 37 on the three pieces");
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, LIME_SECONDARY, Outcome.REFUSED);
                assertPainted(h, frame, each(LIME_ONLY, three), "after 69 with dyes only on the cursor");
                assertAfter(h, bench, bench.a, menu, 0, 0, missingLime("3"), List.of(Sound.PAINT),
                        "after 69 with dyes only on the cursor");
                assertFiveOnTheCursor(h, menu, "after 69 with dyes only on the cursor");
            });
        });
    }

    /**
     * In creativa si dipinge senza pagare (design M4 §5.6 e §5.9), e lo decide la capacita' {@code instabuild}: il
     * giocatore finto dice sempre di essere in creativa ({@code isCreative()}), anche in sopravvivenza. A in creativa,
     * con due lime e nessuna blu: il 37 sull'elmo da' {@code DONE} e le lime restano due; al tick dopo il 75 da'
     * {@code DONE} anche senza blu. Al tick dopo ancora lo stesso giocatore e' in sopravvivenza, sceglie il torso, e il
     * 37 gli prende una lime.
     */
    private static void creativePaintsForFree(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            bench.a.setGameMode(GameType.CREATIVE);
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of()));
            giveDyes(bench.a, 2, 0);
            StationMenu menu = bench.open(bench.a);
            helper.assertTrue(menu.view().free(), "premise: in creative the opening view is not free");
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            assertPainted(helper, frame, Map.of(PieceSlot.HELMET, LIME_ONLY), "after 37 in creative");
            assertAfter(helper, bench, bench.a, menu, 2, 0, Optional.empty(), List.of(Sound.PAINT),
                    "after 37 in creative");
            bench.then(1, h -> {
                assertPress(h, menu, bench.a, BLUE_SECONDARY, Outcome.DONE);
                assertPainted(h, frame, Map.of(PieceSlot.HELMET, LIME_AND_BLUE), "after 75 in creative");
                assertAfter(h, bench, bench.a, menu, 2, 0, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "after 75 in creative");
            });
            bench.last(2, h -> {
                bench.a.setGameMode(GameType.SURVIVAL);
                assertPress(h, menu, bench.a, 1, Outcome.SELECTED);
                assertPress(h, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
                assertPainted(h, frame, Map.of(PieceSlot.HELMET, LIME_AND_BLUE, PieceSlot.TORSO, LIME_ONLY),
                        "after 37 in survival");
                assertAfter(h, bench, bench.a, menu, 1, 0, Optional.empty(),
                        List.of(Sound.PAINT, Sound.PAINT, Sound.PAINT), "after 37 in survival");
            });
        });
    }

    /**
     * Un pezzo tolto da un altro non si dipinge, e nemmeno un altro al suo posto (design M4 §5.6, "La scelta"): A
     * sceglie l'elmo, B lo smonta a mano, e il 37 di A da' {@code REFUSED} senza risposta. La scelta resta sull'elmo,
     * nessuno dei cinque pezzi rimasti cambia, A tiene le sue tinte, e l'unico suono e' quello dello smontaggio.
     */
    private static void pieceRemovedByAnotherIsNotPainted(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ServerPlayer b = bench.player(Bench.OTHER_STAND);
            FrameState state = sixPieces(bench.a, Map.of());
            state.setUnlocked(true);
            ExoframeEntity frame = shown(bench, state);
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 0, Outcome.SELECTED);
            FrameFitting.Result byHand = FrameFitting.unmountPiece(b, placedRecord(helper, frame), PieceSlot.HELMET);
            helper.assertTrue(byHand == FrameFitting.Result.DONE, "B unmounting the helmet by hand: " + byHand);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.REFUSED);
            helper.assertTrue(menu.selection() == 0 && recordState(helper, frame).pieces().size() == 5,
                    "after 37 on the missing helmet the selection is " + menu.selection() + " and the pieces are "
                            + recordState(helper, frame).pieces().keySet());
            assertPainted(helper, frame, Map.of(), "after 37 on the missing helmet");
            assertAfter(helper, bench, bench.a, menu, 3, 3, Optional.empty(), List.of(Sound.UNMOUNT),
                    "after 37 on the missing helmet");
        });
    }

    /**
     * Il registro che rifiuta la scrittura non prende tinte (design M4 §5.6 e §21.3, punto 7): il 37 sull'elmo da'
     * {@code FAILED} con la risposta {@code failed}; nessun pezzo cambia, A tiene le sue tinte e nulla suona. La
     * scrittura rifiutata si apre e si chiude nello stesso corpo sincrono: i test girano insieme sullo stesso registro.
     */
    private static void refusedWriteTakesNoDyes(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of()));
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            Outcome outcome;
            try (GameTests.Refusal refusal = Compat.gameTests().refusePlacedUpdates(helper.getLevel().getServer())) {
                outcome = StationActions.press(menu, bench.a, LIME_PRIMARY);
            }
            helper.assertTrue(outcome == Outcome.FAILED, "37 with the write refused gave " + outcome);
            assertPainted(helper, frame, Map.of(), "after 37 with the write refused");
            assertAfter(helper, bench, bench.a, menu, 3, 3, reply(1, StationTexts.FAILED), List.of(),
                    "after 37 with the write refused");
        });
    }

    /**
     * Due menu sullo stesso telaio nello stesso tick pagano una volta sola (design M4 §5.6: ogni azione rilegge il
     * record): A e B, accanto, hanno tre lime ciascuno e un menu ciascuno sul telaio sbloccato di A, con l'elmo scelto.
     * Il 37 di A da' {@code DONE} e gli prende una lime; quello di B, nello stesso tick, da' {@code REFUSED} senza
     * risposta, perche' l'elmo e' gia' lime, e B tiene le sue tre. Suona una volta sola.
     */
    private static void twoMenusPaintingOneFramePayOnce(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ServerPlayer b = bench.player(Bench.OTHER_STAND);
            FrameState state = sixPieces(bench.a, Map.of());
            state.setUnlocked(true);
            ExoframeEntity frame = shown(bench, state);
            giveDyes(bench.a, 3, 3);
            giveDyes(b, 3, 3);
            StationMenu menuOfA = bench.open(bench.a);
            StationMenu menuOfB = bench.open(b);
            assertPress(helper, menuOfA, bench.a, LIME_PRIMARY, Outcome.DONE);
            assertPress(helper, menuOfB, b, LIME_PRIMARY, Outcome.REFUSED);
            assertPainted(helper, frame, Map.of(PieceSlot.HELMET, LIME_ONLY), "after the two 37 of the same tick");
            assertAfter(helper, bench, bench.a, menuOfA, 2, 3, Optional.empty(), List.of(Sound.PAINT),
                    "after the 37 of A");
            assertAfter(helper, bench, b, menuOfB, 3, 3, Optional.empty(), List.of(Sound.PAINT),
                    "after the 37 of B in the same tick");
        });
    }

    /**
     * Dipingere prende il turno di scrittura del menu (design M4 §5.6): nello stesso tick il 37 sull'elmo da'
     * {@code DONE} e il 43 {@code THROTTLED}: l'elmo resta lime, e A paga solo la lime. Al tick dopo il 43 da'
     * {@code DONE}: l'elmo e' blu, A paga una blu, e la lime spesa non torna.
     */
    private static void paintingTakesTheWriteTurn(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of()));
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            assertPress(helper, menu, bench.a, BLUE_PRIMARY, Outcome.THROTTLED);
            assertPainted(helper, frame, Map.of(PieceSlot.HELMET, LIME_ONLY), "after 37 and 43 in the same tick");
            assertAfter(helper, bench, bench.a, menu, 2, 3, Optional.empty(), List.of(Sound.PAINT),
                    "after 37 and 43 in the same tick");
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, BLUE_PRIMARY, Outcome.DONE);
                assertPainted(h, frame, Map.of(PieceSlot.HELMET, new Colors(DyePalette.rgb(BLUE),
                        Appearance.UNPAINTED)), "after 43 in the next tick");
                assertAfter(h, bench, bench.a, menu, 2, 2, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "after 43 in the next tick");
            });
        });
    }

    /**
     * Dipingere non tocca le decalcomanie (design M4 §5.9): il torso ne ha una, messa nei dati, e dopo il 37 la ha
     * ancora, nel registro e sull'entita', con il primario lime.
     */
    private static void decalsSurvivePainting(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            List<Decal> decals = List.of(new Decal("minecraft:creeper", "red"));
            FrameState state = sixPieces(bench.a, Map.of());
            state.setAppearance(PieceSlot.TORSO, new Appearance(Appearance.UNPAINTED, Appearance.UNPAINTED, decals));
            ExoframeEntity frame = shown(bench, state);
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 1, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            List<Decal> recorded = recordState(helper, frame).appearance(PieceSlot.TORSO).decals();
            List<Decal> onTheEntity = frame.summary().pieces().get(PieceSlot.TORSO).appearance().decals();
            helper.assertTrue(recorded.equals(decals) && onTheEntity.equals(decals), "after 37 the torso has the "
                    + "decals " + recorded + " in the record and " + onTheEntity + " on the entity, expected "
                    + decals);
            assertPainted(helper, frame, Map.of(PieceSlot.TORSO, LIME_ONLY), "after 37 on the torso with a decal");
            assertAfter(helper, bench, bench.a, menu, 2, 3, Optional.empty(), List.of(Sound.PAINT),
                    "after 37 on the torso with a decal");
        });
    }

    /**
     * Un pezzo rotto si dipinge come gli altri e resta rotto (design M4 §5.9 e §5.18): sul telaio di A solo l'elmo, a 0
     * di durata; il 37 da' {@code DONE}, l'elmo ha il primario lime e la sua durata e' ancora 0.
     */
    private static void brokenPieceIsPainted(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, scrapAt(bench.a, 0, PieceSlot.HELMET));
            giveDyes(bench.a, 3, 3);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            assertPainted(helper, frame, Map.of(PieceSlot.HELMET, LIME_ONLY), "after 37 on the broken helmet");
            assertDurabilities(helper, frame, Map.of(PieceSlot.HELMET, 0), "after 37 on the broken helmet");
            assertAfter(helper, bench, bench.a, menu, 2, 3, Optional.empty(), List.of(Sound.PAINT),
                    "after 37 on the broken helmet");
        });
    }

    /**
     * I colori vanno con il pezzo (design M4 §5.9): in due tick A dipinge l'elmo di lime e di blu, poi lo smonta con il
     * 16, e l'oggetto che riceve porta i due colori. Tolto quel telaio, A monta l'elmo con l'8 su un pesante che ha
     * solo il torso, e l'elmo ha ancora i suoi due colori.
     */
    private static void paintedPieceKeepsItsColoursOffTheFrame(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, sixPieces(bench.a, Map.of()));
            giveDyes(bench.a, 1, 1);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            bench.then(1, h -> {
                assertPress(h, menu, bench.a, BLUE_SECONDARY, Outcome.DONE);
                assertPainted(h, frame, Map.of(PieceSlot.HELMET, LIME_AND_BLUE), "after 37 and 75 on the helmet");
                assertAfter(h, bench, bench.a, menu, 0, 0, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "after 37 and 75 on the helmet");
            });
            bench.last(2, h -> {
                assertPress(h, menu, bench.a, 16, Outcome.DONE);
                ItemStack helmet = findInMainInventory(bench.a, ModItems.SCRAP_HELMET.get());
                Optional<PieceData> data = Compat.itemData().piece(helmet);
                h.assertTrue(data.isPresent() && Colors.of(data.get().appearance()).equals(LIME_AND_BLUE),
                        "the unmounted helmet carries " + data + ", expected the colors " + LIME_AND_BLUE);
                removeFrame(h.getLevel().getServer(), frame);
                ExoframeEntity heavy = shown(bench, withPieces(bench.a, FrameBuild.HEAVY, PieceSlot.TORSO));
                StationMenu onHeavy = bench.open(bench.a);
                onHeavy.setCarried(helmet.split(1));
                assertPress(h, onHeavy, bench.a, 8, Outcome.DONE);
                assertPainted(h, heavy, Map.of(PieceSlot.HELMET, LIME_AND_BLUE),
                        "after mounting the painted helmet on a heavy frame");
            });
        });
    }

    /**
     * Un telaio dipinto tiene i colori quando si indossa e quando si lascia (design M4 §5.9): in due tick A dipinge
     * tutti i primari di lime e il secondario del torso di blu, poi entra. I colori sono gli stessi nel record
     * indossato e nel riassunto del segnaposto del torso, da cui gli altri vedono la tuta. Uscito A, sono gli stessi
     * nel record piazzato e sull'entita' nuova.
     */
    private static void paintedFrameKeepsItsColoursWhenWorn(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ExoframeEntity frame = shown(bench, charged(sixPieces(bench.a, Map.of())));
            giveDyes(bench.a, 6, 1);
            StationMenu menu = bench.open(bench.a);
            assertPress(helper, menu, bench.a, 7, Outcome.SELECTED);
            assertPress(helper, menu, bench.a, LIME_PRIMARY, Outcome.DONE);
            bench.last(1, h -> {
                assertPress(h, menu, bench.a, 1, Outcome.SELECTED);
                assertPress(h, menu, bench.a, BLUE_SECONDARY, Outcome.DONE);
                Map<PieceSlot, Colors> painted = each(LIME_ONLY, PieceSlot.values());
                painted.put(PieceSlot.TORSO, LIME_AND_BLUE);
                assertPainted(h, frame, painted, "before A enters");
                assertAfter(h, bench, bench.a, menu, 0, 0, Optional.empty(), List.of(Sound.PAINT, Sound.PAINT),
                        "before A enters");
                try {
                    h.assertTrue(FrameEntry.enter(bench.a, frame), "enter refused");
                    Map<PieceSlot, Colors> worn = PaintPlan.mounted(Compat.frameState().get(bench.a).orElseThrow());
                    Map<PieceSlot, Colors> suit = new EnumMap<>(PieceSlot.class);
                    Compat.itemData().suitSummary(bench.a.getItemBySlot(EquipmentSlot.CHEST)).orElseThrow().pieces()
                            .forEach((slot, look) -> suit.put(slot, Colors.of(look.appearance())));
                    h.assertTrue(worn.equals(painted) && suit.equals(painted), "worn, the frame has the colors " + worn
                            + " in the record and " + suit + " on the suit, expected " + painted);
                    h.assertTrue(FrameEntry.exit(bench.a), "exit refused");
                } finally {
                    leaveTestFrame(bench.a);
                }
                Entity left = h.getLevel().getEntity(frame.frameId());
                h.assertTrue(left instanceof ExoframeEntity, "after the exit the entity of the frame is " + left);
                assertPainted(h, bench.adopt((ExoframeEntity) left), painted, "after A left the frame");
            });
        });
    }

    /**
     * La vernice di un altro arriva nella vista entro un tick (design M4 §5.5 e §5.18): A e B hanno un menu ciascuno
     * sul telaio sbloccato di A. B sceglie il torso e il suo 37 da' {@code DONE}; al tick dopo il menu di A ha mandato
     * una vista, con il torso lime. Ha pagato B, e A ha ancora le sue tinte.
     */
    private static void anotherPlayersPaintReachesTheView(GameTestHelper helper) {
        Bench bench = new Bench(helper);
        bench.run(() -> {
            ServerPlayer b = bench.player(Bench.OTHER_STAND);
            FrameState state = sixPieces(bench.a, Map.of());
            state.setUnlocked(true);
            ExoframeEntity frame = shown(bench, state);
            giveDyes(bench.a, 3, 3);
            giveDyes(b, 3, 3);
            StationMenu menuOfA = bench.open(bench.a);
            StationMenu menuOfB = bench.open(b);
            assertPress(helper, menuOfB, b, 1, Outcome.SELECTED);
            assertPress(helper, menuOfB, b, LIME_PRIMARY, Outcome.DONE);
            assertPainted(helper, frame, Map.of(PieceSlot.TORSO, LIME_ONLY), "after the 37 of B");
            assertAfter(helper, bench, b, menuOfB, 2, 3, Optional.empty(), List.of(Sound.PAINT), "after the 37 of B");
            bench.last(1, h -> {
                Map<PieceSlot, Colors> expected = each(UNPAINTED, PieceSlot.values());
                expected.put(PieceSlot.TORSO, LIME_ONLY);
                Map<PieceSlot, Colors> seen = menuOfA.lastSentView().colours();
                h.assertTrue(menuOfA.viewsSent() == 1 && seen.equals(expected), "a tick after the 37 of B the menu of "
                        + "A has sent " + menuOfA.viewsSent() + " views, the last with the colors " + seen
                        + ", expected " + expected);
                assertAfter(h, bench, bench.a, menuOfA, 3, 3, Optional.empty(), List.of(Sound.PAINT),
                        "a tick after the 37 of B");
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

    /** Lo stato di un telaio di oggi del giocatore, con i sei pezzi Rottame nuovi, quelli dati gia' con quei colori. */
    private static FrameState sixPieces(ServerPlayer owner, Map<PieceSlot, Colors> painted) {
        FrameState state = withPieces(owner, PieceSlot.values());
        painted.forEach((slot, colours) -> state.setAppearance(slot, colours.over(Appearance.DEFAULT)));
        return state;
    }

    /**
     * Il telaio con lo stato dato sulla stazione, con il riassunto dell'entita' gia' fatto dal record, come dopo il suo
     * primo tick: cosi' {@link #assertPainted} vale anche dopo un pulsante che non cambia nulla, e l'entita' di un
     * telaio dipinto ha i colori nuovi solo se li mette la stazione.
     */
    private static ExoframeEntity shown(Bench bench, FrameState state) {
        ExoframeEntity frame = bench.frame(state);
        FramePlacement.refreshView(bench.helper.getLevel(), frame.frameId());
        return frame;
    }

    /** Da' al giocatore quelle lime nel posto 0 della barra e quelle blu nel posto 1, al posto di cio' che c'era. */
    private static void giveDyes(ServerPlayer player, int lime, int blue) {
        player.getInventory().setItem(0, new ItemStack(Items.LIME_DYE, lime));
        player.getInventory().setItem(1, new ItemStack(Items.BLUE_DYE, blue));
    }

    /** Gli stessi colori per ogni slot dato, in una mappa nuova che chi chiama puo' cambiare. */
    private static Map<PieceSlot, Colors> each(Colors colours, PieceSlot... slots) {
        Map<PieceSlot, Colors> map = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : slots) {
            map.put(slot, colours);
        }
        return map;
    }

    /**
     * I pezzi montati hanno i colori dati, e quelli del livello dove non ne sono dati, nel registro e sull'entita'
     * insieme ({@link GameTestKit#assertColours}): si guardano tutti, cosi' si vede anche un colore finito sul pezzo o
     * sulla regione sbagliati.
     */
    private static void assertPainted(GameTestHelper helper, ExoframeEntity frame, Map<PieceSlot, Colors> painted,
            String when) {
        Set<PieceSlot> mounted = recordState(helper, frame).pieces().keySet();
        helper.assertTrue(mounted.containsAll(painted.keySet()), when + " the record has the pieces " + mounted
                + ", expected at least " + painted.keySet());
        for (PieceSlot slot : mounted) {
            Colors colours = painted.getOrDefault(slot, UNPAINTED);
            assertColours(helper, frame, slot, colours.primary(), colours.secondary(), when);
        }
    }

    /** {@link GameTestKit#assertAfter} con le lime rimaste, e in piu' le blu rimaste. */
    private static void assertAfter(GameTestHelper helper, Bench bench, ServerPlayer player, StationMenu menu,
            int lime, int blue, Optional<StationView.Reply> reply, List<Sound> sounds, String when) {
        GameTestKit.assertAfter(helper, bench, player, menu, Items.LIME_DYE, lime, reply, sounds, when);
        helper.assertTrue(countPayable(player, Items.BLUE_DYE) == blue, when + " " + player.getGameProfile().getName()
                + " has " + countPayable(player, Items.BLUE_DYE) + " blue dyes, expected " + blue);
    }

    /** Sul cursore del menu ci sono ancora le cinque lime che il test ci ha messo. */
    private static void assertFiveOnTheCursor(GameTestHelper helper, StationMenu menu, String when) {
        ItemStack carried = menu.getCarried();
        helper.assertTrue(carried.is(Items.LIME_DYE) && carried.getCount() == 5, when + " the cursor holds " + carried
                + ", expected five lime dyes");
    }

    /**
     * La prima risposta di un menu, quella delle lime che non bastano: quante ne vuole il clic, come testo, e il nome
     * della tinta, come chiave che il client traduce.
     */
    private static Optional<StationView.Reply> missingLime(String wanted) {
        return reply(1, StationTexts.MISSING, StationView.ReplyArg.plain(wanted),
                StationView.ReplyArg.translatable("item.minecraft.lime_dye"));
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
