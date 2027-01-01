package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.config.ExoframesConfig.CostLine;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.BuildCosts;
import com.toxineren.exoframes.station.BuildMaterials;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

/**
 * Test in gioco dei costi di cio' che si costruisce alla stazione (design moduli §6), risolti sul server da
 * {@link BuildMaterials}: gli oggetti dei costi della mod esistono nella versione del gioco della variante, e una voce
 * della config con un oggetto che non c'e' torna al costo della mod. Gli avvisi li riceve il test da
 * {@link BuildMaterials#resolve}: nel log non ne arriva nessuno. Gli aiuti comuni stanno in {@link GameTestKit}.
 */
public final class BuildCostGameTests {
    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public BuildCostGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "everyStandardMaterialExists", BuildCostGameTests::everyStandardMaterialExists);
        add(tests, "unknownMaterialFallsBackWithAWarning", BuildCostGameTests::unknownMaterialFallsBackWithAWarning);
        return tests;
    }

    /**
     * Ogni materiale dei costi della mod e' un oggetto di questa versione del gioco, e non l'aria. Con la config
     * predefinita, che ha la tabella vuota, i costi del server sono quelli della mod: su Forge e NeoForge li ha
     * risolti il gancio d'avvio, sulle due varianti Fabric, dove il server dei test non manda l'evento, il primo uso.
     * Un modulo che non si costruisce non ha un costo.
     */
    private static void everyStandardMaterialExists(GameTestHelper helper) {
        helper.assertTrue(RedstoneExoframes.config().station.buildCosts.isEmpty(),
                "station.buildCosts has entries: " + RedstoneExoframes.config().station.buildCosts.keySet());
        for (String key : BuildCosts.keys()) {
            BuildCost standard = BuildCosts.standard(key).orElseThrow();
            for (BuildCost.Line line : standard.lines()) {
                ResourceLocation id = ResourceLocation.tryParse(line.item());
                helper.assertTrue(id != null && BuiltInRegistries.ITEM.containsKey(id)
                        && BuiltInRegistries.ITEM.get(id) != Items.AIR, key + " wants " + line.item()
                        + ", which is not an item here");
            }
            helper.assertTrue(BuildMaterials.cost(key).equals(Optional.of(standard)),
                    key + " costs " + BuildMaterials.cost(key) + ", not " + standard);
        }
        String drill = BuildCosts.keyOf(ModuleType.DRILL);
        helper.assertTrue(BuildMaterials.cost(drill).isEmpty(), drill + " costs " + BuildMaterials.cost(drill));
        helper.succeed();
    }

    /**
     * Una tabella con un id che non c'e' e con {@code minecraft:air}: le due voci tornano intere al costo della mod,
     * ognuna con il suo avviso, e la lista vuota resta gratis. Poi una voce con soli oggetti che ci sono: vale com'e'
     * scritta, le due che mancano valgono il costo della mod, e non c'e' nessun avviso. I costi in uso non cambiano.
     */
    private static void unknownMaterialFallsBackWithAWarning(GameTestHelper helper) {
        String servos = BuildCosts.keyOf(ModuleType.SERVOS);
        String visor = BuildCosts.keyOf(ModuleType.NIGHT_VISION);
        String blade = BuildCosts.keyOf(ModuleType.HYDRAULIC_BLADE);
        BuildCost free = new BuildCost(List.of());
        Optional<BuildCost> inUse = BuildMaterials.cost(servos);

        List<String> warnings = new ArrayList<>();
        Map<String, BuildCost> costs = BuildMaterials.resolve(Map.of(
                servos, List.of(new CostLine("minecraft:stick", 2), new CostLine("minecraft:no_such_item", 1)),
                visor, List.of(new CostLine("minecraft:air", 1)),
                blade, List.of()), warnings::add);
        assertCosts(helper, costs, Map.of(servos, BuildCosts.standard(servos).orElseThrow(),
                visor, BuildCosts.standard(visor).orElseThrow(), blade, free));
        List<String> expected = List.of(
                "station.buildCosts.module_servos: minecraft:no_such_item is not an item that can be paid with, "
                        + "using the mod's own cost",
                "station.buildCosts.module_night_vision: minecraft:air is not an item that can be paid with, "
                        + "using the mod's own cost");
        helper.assertTrue(warnings.equals(expected), "the warnings are " + warnings);

        warnings.clear();
        costs = BuildMaterials.resolve(Map.of(
                servos, List.of(new CostLine("minecraft:stick", 2), new CostLine("minecraft:dirt", 64))),
                warnings::add);
        assertCosts(helper, costs, Map.of(servos, new BuildCost(List.of(new BuildCost.Line("minecraft:stick", 2),
                new BuildCost.Line("minecraft:dirt", 64))), visor, BuildCosts.standard(visor).orElseThrow(),
                blade, BuildCosts.standard(blade).orElseThrow()));
        helper.assertTrue(warnings.isEmpty(), "items that exist gave the warnings " + warnings);

        helper.assertTrue(BuildMaterials.cost(servos).equals(inUse), servos + " costs " + BuildMaterials.cost(servos)
                + " after the tables of the test, and cost " + inUse);
        helper.succeed();
    }

    private static void assertCosts(GameTestHelper helper, Map<String, BuildCost> actual,
            Map<String, BuildCost> expected) {
        helper.assertTrue(actual.equals(expected), "the costs are " + actual + ", not " + expected);
    }
}
