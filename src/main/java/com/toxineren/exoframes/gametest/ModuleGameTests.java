package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.GameTests;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameEffects;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.frame.SuitTick;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Test in gioco dei moduli sul telaio indossato (design moduli §5.1-§5.4, §9): i servomotori, cioe' la velocita' vera
 * del giocatore, quanto consumano fermi e in cammino e che cosa succede se una gamba si rompe; e i moduli oltre i posti
 * dopo un riavvio. I tempi dati a {@link SuitTick#tick} sono {@code now(helper)} piu' k, sempre in avanti, e i numeri
 * vengono dai valori predefiniti della config. Le regole comuni e gli aiuti stanno in {@link GameTestKit}.
 */
public final class ModuleGameTests {
    private static final Vec3 FEET = new Vec3(2.5, 1.0, 2.5);

    /** Dove stanno due giocatori nella stessa struttura: il telaio di oggi e il pesante. */
    private static final Vec3 TODAY_FEET = new Vec3(1.5, 1.0, 1.5);
    private static final Vec3 HEAVY_FEET = new Vec3(1.5, 1.0, 5.5);

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public ModuleGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "servosRaiseTheSpeedAttribute", ModuleGameTests::servosRaiseTheSpeedAttribute);
        add(tests, "servosDrainOnlyInMotion", ModuleGameTests::servosDrainOnlyInMotion);
        add(tests, "restartKeepsModulesPastTheCapacity", ModuleGameTests::restartKeepsModulesPastTheCapacity);
        add(tests, "servosTurnOffWithABrokenLeg", ModuleGameTests::servosTurnOffWithABrokenLeg);
        return tests;
    }

    /**
     * I servomotori cambiano la velocita' vera del giocatore (design moduli §9): il modificatore {@code frame_speed}
     * passa da -0,15 a +0,02 nel telaio di oggi e da -0,45 a -0,34 nel pesante, al tick dopo che sono montati su tutte
     * e due le gambe. Su una gamba sola non cambiano nulla (§5.3).
     */
    private static void servosRaiseTheSpeedAttribute(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer today = wearer(helper, TODAY_FEET, FrameBuild.STANDARD, t0);
        ServerPlayer heavy = wearer(helper, HEAVY_FEET, FrameBuild.HEAVY, t0);
        try {
            assertSpeed(helper, today, -0.15, "in today's frame without servos");
            assertSpeed(helper, heavy, -0.45, "in the heavy without servos");
            installServos(helper, today, PieceSlot.LEFT_LEG);
            installServos(helper, heavy, PieceSlot.LEFT_LEG);
            SuitTick.tick(today, t0 + 1);
            SuitTick.tick(heavy, t0 + 1);
            assertSpeed(helper, today, -0.15, "in today's frame with servos on one leg");
            assertSpeed(helper, heavy, -0.45, "in the heavy with servos on one leg");
            installServos(helper, today, PieceSlot.RIGHT_LEG);
            installServos(helper, heavy, PieceSlot.RIGHT_LEG);
            SuitTick.tick(today, t0 + 2);
            SuitTick.tick(heavy, t0 + 2);
            assertSpeed(helper, today, 0.02, "in today's frame with servos on both legs");
            assertSpeed(helper, heavy, -0.34, "in the heavy with servos on both legs");
        } finally {
            leaveTestFrame(today);
            leaveTestFrame(heavy);
        }
        helper.succeed();
    }

    /**
     * I servomotori consumano solo quando ci si muove (design moduli §9): un secondo fermi toglie 2 RE, come senza, e
     * uno di cammino 13 invece di 8. Nel pesante tre volte tanto, 6 e 39.
     */
    private static void servosDrainOnlyInMotion(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer today = wearer(helper, TODAY_FEET, FrameBuild.STANDARD, t0, ModuleType.SERVOS);
        ServerPlayer heavy = wearer(helper, HEAVY_FEET, FrameBuild.HEAVY, t0, ModuleType.SERVOS);
        try {
            for (int i = 1; i <= 20; i++) {
                SuitTick.tick(today, t0 + i);
                SuitTick.tick(heavy, t0 + i);
            }
            helper.assertTrue(stored(today) == 4_998 && stored(heavy) == 4_994, stored(today) + " RE and "
                    + stored(heavy) + " RE in the heavy after standing still, expected 4 998 and 4 994");
            walk(today, t0, 21, 40);
            walk(heavy, t0, 21, 40);
            helper.assertTrue(stored(today) == 4_985 && stored(heavy) == 4_955, stored(today) + " RE and "
                    + stored(heavy) + " RE in the heavy after walking, expected 4 985 and 4 955");
        } finally {
            leaveTestFrame(today);
            leaveTestFrame(heavy);
        }
        helper.succeed();
    }

    /**
     * Un riavvio con meno posti nella config non butta i moduli (design moduli §5.1, §5.2). Il registro si salva con un
     * telaio indossato che ha il visore acceso nell'elmo e i servomotori nelle gambe, e si rilegge come fa il server
     * all'avvio ({@code GameTests.readRegistry}) con {@code pieces.baseModuleSlots} a 0 per ogni pezzo: la voce riletta
     * ha i moduli al loro posto e il visore acceso, ed e' quella salvata. Spenti li tengono le regole, con la stessa
     * config: nessuno e' in ordine, e al tick dopo la velocita' e' quella senza servomotori. Ridati i posti tornano da
     * soli. La config e' di tutto il server: si cambia e si rimette in questo stesso corpo, anche se il test fallisce.
     */
    private static void restartKeepsModulesPastTheCapacity(GameTestHelper helper) {
        long t0 = now(helper);
        MinecraftServer server = helper.getLevel().getServer();
        GameTests tests = Compat.gameTests();
        ServerPlayer p = wearer(helper, FEET, FrameBuild.STANDARD, t0, ModuleType.SERVOS, ModuleType.NIGHT_VISION);
        Map<PieceSlot, Integer> places = RedstoneExoframes.config().pieces.baseModuleSlots;
        Map<PieceSlot, Integer> before = new EnumMap<>(places);
        try {
            Compat.frameState().changeWorn(p, s -> s.activeToggles().add(ModuleType.NIGHT_VISION));
            Set<ModuleType> fitted = Set.of(ModuleType.NIGHT_VISION, ModuleType.SERVOS);
            assertModules(helper, p, fitted, fitted, "with the default places");
            SuitTick.tick(p, t0 + 1);
            assertSpeed(helper, p, 0.02, "with the default places");

            Path file = tests.saveRegistry(server);
            CompoundTag saved = wornState(tests.registryContents(server), p);
            places.replaceAll((slot, base) -> 0);
            Optional<CompoundTag> read = tests.readRegistry(server, file.getParent());
            helper.assertTrue(read.isPresent(), "registry file not read back: " + file);
            CompoundTag reread = wornState(read.get(), p);
            CompoundTag pieces = reread.getCompound(NbtKeys.PIECES);
            helper.assertTrue(ids(pieces.getCompound("helmet"), NbtKeys.MODULES).equals(List.of("night_vision"))
                    && ids(pieces.getCompound("left_leg"), NbtKeys.MODULES).equals(List.of("servos"))
                    && ids(pieces.getCompound("right_leg"), NbtKeys.MODULES).equals(List.of("servos"))
                    && ids(reread, NbtKeys.ACTIVE).equals(List.of("night_vision")),
                    "modules or toggle lost in the restart: " + reread);
            helper.assertTrue(reread.equals(saved), "the frame read back is " + reread + ", saved as " + saved);

            assertModules(helper, p, Set.of(), Set.of(), "without places");
            SuitTick.tick(p, t0 + 2);
            assertSpeed(helper, p, -0.15, "without places");

            places.putAll(before);
            assertModules(helper, p, fitted, fitted, "with the places back");
            SuitTick.tick(p, t0 + 3);
            assertSpeed(helper, p, 0.02, "with the places back");
        } finally {
            places.putAll(before);
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Una gamba che si rompe spegne i servomotori di tutte e due (design moduli §5.3, §5.7): al tick dopo la velocita'
     * e' quella di chi non li ha, con la penalita' della gamba rotta (0,85 x 0,85), e riparata la gamba tornano da
     * soli. Il proprietario lo sa nello stesso tick (§5.5), e lo sa anche quando cambia solo l'insieme dei moduli in
     * ordine: a energia bassa i servomotori sono gia' spenti, e toglierne uno non cambia ne' la velocita' ne' i moduli
     * accesi.
     */
    private static void servosTurnOffWithABrokenLeg(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer p = wearer(helper, FEET, FrameBuild.STANDARD, t0, ModuleType.SERVOS);
        try {
            assertSpeed(helper, p, 0.02, "with both legs");
            changeThenTick(helper, p, t0 + 1, "a leg broke", s -> {
                Piece leg = s.pieces().get(PieceSlot.LEFT_LEG);
                leg.damage(leg.durability());
            });
            assertModules(helper, p, Set.of(), Set.of(), "with a broken leg");
            assertSpeed(helper, p, -0.2775, "with a broken leg");
            changeThenTick(helper, p, t0 + 2, "the leg was repaired",
                    s -> s.pieces().get(PieceSlot.LEFT_LEG).repair(1));
            assertSpeed(helper, p, 0.02, "with the leg repaired");

            setStored(p, 500);
            SuitTick.tick(p, t0 + 3);
            assertModules(helper, p, Set.of(), Set.of(ModuleType.SERVOS), "at low energy");
            assertSpeed(helper, p, -0.15, "at low energy");
            changeThenTick(helper, p, t0 + 4, "a module was taken off at low energy",
                    s -> s.uninstallModule(PieceSlot.RIGHT_LEG, ModuleType.SERVOS));
            assertModules(helper, p, Set.of(), Set.of(), "at low energy with servos on one leg");
            assertSpeed(helper, p, -0.15, "at low energy with servos on one leg");
        } finally {
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Giocatore in sopravvivenza dentro un telaio della corporatura data, con sei pezzi Rottame, 5 000 RE e i moduli
     * dati, ciascuno sui pezzi a cui va (uno per gamba, se vuole la coppia), e il tick di preparazione a t0: record
     * creato, 100 millesimi di riporto (300 nel pesante), perche' quel tick e' fermo.
     */
    private static ServerPlayer wearer(GameTestHelper helper, Vec3 feet, FrameBuild build, long t0,
            ModuleType... modules) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        FrameState state = scrapState(player, 5_000, build);
        for (ModuleType module : modules) {
            for (PieceSlot slot : PieceSlot.values()) {
                if (module.family().accepts(slot)) {
                    ModuleInstaller.Reason reason = state.installModule(slot, module);
                    helper.assertTrue(reason == ModuleInstaller.Reason.OK, module + " in " + slot + ": " + reason);
                }
            }
        }
        wearFrameAt(helper, player, state, feet);
        SuitTick.tick(player, t0);
        helper.assertTrue(SuitTick.hasRecord(player), "preparation tick failed");
        return player;
    }

    /** Monta i servomotori su una gamba del telaio indossato, che deve accettarli. */
    private static void installServos(GameTestHelper helper, ServerPlayer player, PieceSlot leg) {
        ModuleInstaller.Reason[] reason = new ModuleInstaller.Reason[1];
        boolean changed = Compat.frameState().changeWorn(player,
                s -> reason[0] = s.installModule(leg, ModuleType.SERVOS));
        helper.assertTrue(changed && reason[0] == ModuleInstaller.Reason.OK, "servos in " + leg + ": " + reason[0]);
    }

    /** Cammina lungo x di 0,2 blocchi a tick, da t0 + from a t0 + to compresi. */
    private static void walk(ServerPlayer player, long t0, int from, int to) {
        Vec3 start = player.position();
        for (int i = from; i <= to; i++) {
            player.setPos(start.x + 0.2 * (i - from + 1), start.y, start.z);
            SuitTick.tick(player, t0 + i);
        }
    }

    /**
     * Cambia lo stato indossato con {@code mutate}, che come per l'usura non sincronizza, e fa il tick a {@code now}:
     * la sincronizzazione parte in quel tick, una sola.
     */
    private static void changeThenTick(GameTestHelper helper, ServerPlayer player, long now, String what,
            Consumer<FrameState> change) {
        int before = Compat.gameTests().syncCount(player);
        helper.assertTrue(Compat.frameState().mutate(player, change), "refused: " + what);
        int byTheChange = Compat.gameTests().syncCount(player) - before;
        SuitTick.tick(player, now);
        int byTheTick = Compat.gameTests().syncCount(player) - before - byTheChange;
        helper.assertTrue(byTheChange == 0 && byTheTick == 1, byTheChange + " syncs when " + what + " and " + byTheTick
                + " in the tick after, expected 0 and 1");
    }

    /** Il modificatore {@code frame_speed} del giocatore e' quello dato. */
    private static void assertSpeed(GameTestHelper helper, ServerPlayer player, double expected, String when) {
        OptionalDouble speed = Compat.gameTests().frameModifier(player, "frame_speed");
        helper.assertTrue(speed.isPresent() && Math.abs(speed.getAsDouble() - expected) < 1e-9,
                "frame_speed " + speed + " " + when + ", expected " + expected);
    }

    /** I moduli accesi e quelli in ordine del telaio indossato, secondo le regole del server, sono quelli dati. */
    private static void assertModules(GameTestHelper helper, ServerPlayer player, Set<ModuleType> enabled,
            Set<ModuleType> operational, String when) {
        FrameEffects fx = RedstoneExoframes.rules().evaluate(Compat.frameState().get(player).orElseThrow());
        helper.assertTrue(fx.enabledModules().equals(enabled) && fx.operationalModules().equals(operational),
                "modules on " + fx.enabledModules() + " and in order " + fx.operationalModules() + " " + when
                        + ", expected " + enabled + " and " + operational);
    }

    /** Lo stato del telaio indossato dal giocatore nel contenuto del registro. */
    private static CompoundTag wornState(CompoundTag registry, ServerPlayer player) {
        return registry.getCompound(NbtKeys.WORN).getCompound(player.getStringUUID()).getCompound(NbtKeys.STATE);
    }

    /** La lista di id sotto la chiave data. */
    private static List<String> ids(CompoundTag tag, String key) {
        return tag.getList(key, Tag.TAG_STRING).stream().map(Tag::getAsString).toList();
    }
}
