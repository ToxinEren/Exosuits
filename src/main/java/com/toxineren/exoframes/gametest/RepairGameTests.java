package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.station.RepairMaterial;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Test in gioco della riparazione alla stazione di manutenzione (design M4 §19): il materiale che ripara i pezzi
 * Rottame, l'oggetto dell'id {@code station.repairMaterialScrap} della config, risolto sul server da
 * {@link RepairMaterial} (design M4 §19.4, scelta 10). I WARN che i test provocano di proposito li conta il controllo
 * del log di {@code tools/run_gametests.sh}, con i conteggi di {@code tools/log_allowlist.txt}. Gli aiuti comuni stanno
 * in {@link GameTestKit}.
 */
public final class RepairGameTests {
    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public RepairGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "repairMaterialFallsBackToIron", RepairGameTests::repairMaterialFallsBackToIron);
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

    /** Controlla che {@code what} abbia dato l'oggetto atteso. */
    private static void assertItem(GameTestHelper helper, Item actual, Item expected, String what) {
        helper.assertTrue(actual == expected, what + " gave " + actual + ", expected " + expected);
    }
}
