package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.module.ModuleInstaller;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.FrameSounds;
import com.toxineren.exoframes.frame.SuitTick;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.OptionalDouble;
import java.util.UUID;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Test in gioco della lama idraulica (design moduli §11): quanto toglie un colpo, quali colpi si pagano e quanto, due
 * lame insieme, l'uno e l'altro braccio, e che cosa resta uscendo dal telaio. Chi colpisce e' un giocatore in
 * sopravvivenza dentro sei pezzi Rottame con 5 000 RE, e colpisce con {@code Player.attack} come fa il gioco; la carica
 * dell'attacco gliela da' {@code doTick}, da cui passa anche il tick dell'energia. Il bersaglio e' un golem di ferro,
 * che ha 100 punti ferita e nessuna armatura, o un altro giocatore finto. I numeri vengono dai valori predefiniti della
 * config. Le regole comuni e gli aiuti stanno in {@link GameTestKit}.
 */
public final class BladeGameTests {
    /** Dove sta chi colpisce: il telaio di oggi e, nella stessa struttura, il pesante. */
    private static final Vec3 TODAY_FEET = new Vec3(1.5, 1.0, 1.5);
    private static final Vec3 HEAVY_FEET = new Vec3(1.5, 1.0, 5.5);

    /** Dove sta chi e' colpito: il golem e, nella stessa struttura, un giocatore. */
    private static final Vec3 GOLEM_FEET = new Vec3(5.5, 1.0, 5.5);
    private static final Vec3 TARGET_FEET = new Vec3(5.5, 1.0, 1.5);

    /** Dove entra chi poi esce dal telaio, sopra uno spiazzo di pietra. */
    private static final Vec3 EXIT_FEET = new Vec3(3.5, 2.0, 3.5);

    /** I tick di chi colpisce prima di un colpo: per la carica piena ne bastano 5 a mano nuda e 13 con una spada. */
    private static final int CHARGE_TICKS = 15;

    /** I tick per cui uno scudo va tenuto alzato prima che pari. */
    private static final int SHIELD_TICKS = 5;

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public BladeGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "bladeAddsSixToAChargedHit", BladeGameTests::bladeAddsSixToAChargedHit);
        add(tests, "bladePaysOnlyLandedHits", BladeGameTests::bladePaysOnlyLandedHits);
        add(tests, "twoBladesAreOne", BladeGameTests::twoBladesAreOne);
        add(tests, "bladeWorksFromEitherArm", BladeGameTests::bladeWorksFromEitherArm);
        add(tests, "bladeLeavesWithTheSuit", BladeGameTests::bladeLeavesWithTheSuit);
        return tests;
    }

    /**
     * A carica piena la lama aggiunge 6 a cio' che si ha in mano: a mano nuda 7 invece di 1, con la spada di ferro 12
     * invece di 6. Lo stesso giocatore, prima senza lama: li' un colpo non costa nulla e non fa il suo suono.
     */
    private static void bladeAddsSixToAChargedHit(GameTestHelper helper) {
        ServerPlayer p = wearer(helper, TODAY_FEET, FrameBuild.STANDARD);
        IronGolem golem = helper.spawn(EntityType.IRON_GOLEM, GOLEM_FEET);
        try {
            assertHit(helper, p, golem, Hit.withoutBlade(1.0F), "bare hand, no blade");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            assertHit(helper, p, golem, Hit.withoutBlade(6.0F), "iron sword, no blade");
            fitBlade(helper, p, PieceSlot.RIGHT_ARM);
            assertHit(helper, p, golem, Hit.withBlade(12.0F, 10), "iron sword and blade");
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            assertHit(helper, p, golem, Hit.withBlade(7.0F, 10), "bare hand and blade");
        } finally {
            golem.discard();
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Si paga solo il colpo che va a segno, 10 RE e 30 nel pesante: non quello nella finestra di invulnerabilita' del
     * colpo prima, su chi e' invulnerabile, sullo scudo alzato o su un giocatore in creativa. In creativa la lama non
     * costa nulla, sotto il 10 % di energia non conta, e ricaricata la cella torna. Il server dei test nasce con il PvP
     * spento, e rifiuterebbe ogni colpo fra giocatori: si accende qui, e il giocatore senza scudo prova che i colpi gli
     * arrivano. Prima di tutto, il colpo e la barra dell'energia ({@link #assertTheBarFollows}).
     */
    private static void bladePaysOnlyLandedHits(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        boolean pvp = server.isPvpAllowed();
        ServerPlayer today = wearer(helper, TODAY_FEET, FrameBuild.STANDARD, PieceSlot.RIGHT_ARM);
        ServerPlayer heavy = wearer(helper, HEAVY_FEET, FrameBuild.HEAVY, PieceSlot.RIGHT_ARM);
        ServerPlayer target = bystander(helper, TARGET_FEET);
        IronGolem golem = helper.spawn(EntityType.IRON_GOLEM, GOLEM_FEET);
        try {
            server.setPvpAllowed(true);
            assertTheBarFollows(helper, today, golem);
            assertHit(helper, today, golem, Hit.withBlade(7.0F, 10), "a golem");
            assertHit(helper, heavy, golem, Hit.withBlade(7.0F, 30), "a golem, from the heavy");

            hit(helper, today, golem);
            assertHit(helper, today, golem, Hit.withoutBlade(0.0F), "a golem just hit");
            golem.setInvulnerable(true);
            assertHit(helper, today, golem, Hit.withoutBlade(0.0F), "an invulnerable golem");
            golem.setInvulnerable(false);

            assertHit(helper, today, target, Hit.withBlade(7.0F, 10), "a player");
            raiseShield(helper, target, today);
            assertHit(helper, today, target, Hit.withoutBlade(0.0F), "a raised shield");
            target.stopUsingItem();
            target.setGameMode(GameType.CREATIVE);
            assertHit(helper, today, target, Hit.withoutBlade(0.0F), "a player in creative");

            setStored(heavy, 500);
            assertHit(helper, heavy, golem, Hit.withoutBlade(1.0F), "a golem, at low energy");
            setStored(heavy, 5_000);
            assertHit(helper, heavy, golem, Hit.withBlade(7.0F, 30), "a golem, with the cell charged again");
            today.setGameMode(GameType.CREATIVE);
            assertHit(helper, today, golem, Hit.withBlade(7.0F, 0), "a golem, from a player in creative");
        } finally {
            server.setPvpAllowed(pvp);
            golem.discard();
            leaveTestFrame(today);
            leaveTestFrame(heavy);
        }
        helper.succeed();
    }

    /**
     * Due lame valgono come una, 6 di danno e 10 RE, e la seconda e' di scorta: rotto un braccio non cambia nulla,
     * rotti tutti e due la lama non conta e non si paga.
     */
    private static void twoBladesAreOne(GameTestHelper helper) {
        ServerPlayer p = wearer(helper, TODAY_FEET, FrameBuild.STANDARD, PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM);
        IronGolem golem = helper.spawn(EntityType.IRON_GOLEM, GOLEM_FEET);
        try {
            assertHit(helper, p, golem, Hit.withBlade(7.0F, 10), "two blades");
            breakPiece(helper, p, PieceSlot.RIGHT_ARM);
            assertHit(helper, p, golem, Hit.withBlade(7.0F, 10), "two blades, the right arm broken");
            breakPiece(helper, p, PieceSlot.LEFT_ARM);
            assertHit(helper, p, golem, Hit.withoutBlade(1.0F), "two blades, both arms broken");
        } finally {
            golem.discard();
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * La lama vale da qualunque braccio, anche da quello che non colpisce: una sola, a sinistra e poi a destra, con la
     * mano principale a sinistra e a destra. Tolta la lama il colpo torna quello di prima.
     */
    private static void bladeWorksFromEitherArm(GameTestHelper helper) {
        ServerPlayer p = wearer(helper, TODAY_FEET, FrameBuild.STANDARD);
        IronGolem golem = helper.spawn(EntityType.IRON_GOLEM, GOLEM_FEET);
        try {
            for (PieceSlot arm : List.of(PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM)) {
                fitBlade(helper, p, arm);
                for (HumanoidArm hand : HumanoidArm.values()) {
                    p.setMainArm(hand);
                    assertHit(helper, p, golem, Hit.withBlade(7.0F, 10), "blade on " + arm + ", main hand " + hand);
                }
                boolean[] takenOff = {false};
                Compat.frameState().changeWorn(p,
                        s -> takenOff[0] = s.uninstallModule(arm, ModuleType.HYDRAULIC_BLADE));
                helper.assertTrue(takenOff[0], "no blade to take off " + arm);
                assertHit(helper, p, golem, Hit.withoutBlade(1.0F), "blade taken off " + arm);
            }
        } finally {
            golem.discard();
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Uscendo dal telaio con {@link FrameEntry#exit} l'attributo del danno torna quello di prima di entrare, senza il
     * modificatore della lama. Una tuta senza lama il modificatore non ce l'ha mai.
     */
    private static void bladeLeavesWithTheSuit(GameTestHelper helper) {
        for (BlockPos ground : BlockPos.betweenClosed(new BlockPos(2, 1, 2), new BlockPos(4, 1, 4))) {
            helper.setBlock(ground, Blocks.STONE);
        }
        ServerPlayer p = Compat.gameTests().survivalPlayer(helper);
        long t0 = now(helper);
        assertAttackDamage(helper, p, 1.0, OptionalDouble.empty(), "before the suit");
        UUID frameId = wearScrap(helper, p, EXIT_FEET, 5_000);
        SuitTick.tick(p, t0);
        assertAttackDamage(helper, p, 1.0, OptionalDouble.empty(), "in the suit without a blade");
        fitBlade(helper, p, PieceSlot.RIGHT_ARM);
        SuitTick.tick(p, t0 + 1);
        assertAttackDamage(helper, p, 7.0, OptionalDouble.of(6.0), "in the suit with a blade");
        helper.assertTrue(FrameEntry.exit(p), "exit refused");
        assertAttackDamage(helper, p, 1.0, OptionalDouble.empty(), "after leaving the suit");
        ServerLevel level = helper.getLevel();
        removeFrame(level.getServer(), (ExoframeEntity) level.getEntity(frameId));
        helper.succeed();
    }

    /**
     * Che cosa ha fatto un colpo: i punti ferita tolti al bersaglio, gli RE tolti alla cella di chi colpisce e i suoni
     * della mod ({@link FrameSounds}) in quel momento.
     */
    private record Hit(float damage, int energy, List<FrameSounds.Sound> sounds) {
        /** Un colpo a segno con la lama: costa gli RE dati, e la lama si sente una volta. */
        static Hit withBlade(float damage, int energy) {
            return new Hit(damage, energy, List.of(FrameSounds.Sound.BLADE));
        }

        /** Un colpo in cui la lama non conta: nessun RE, nessun suono. */
        static Hit withoutBlade(float damage) {
            return new Hit(damage, 0, List.of());
        }
    }

    /**
     * Un colpo a carica piena di {@code attacker} a {@code target}, da terra (in caduta sarebbe critico). Il bersaglio
     * resta nella finestra di invulnerabilita' che il colpo gli lascia.
     */
    private static Hit hit(GameTestHelper helper, ServerPlayer attacker, LivingEntity target) {
        for (int i = 0; i < CHARGE_TICKS; i++) {
            attacker.doTick();
        }
        float charge = attacker.getAttackStrengthScale(0.5F);
        helper.assertTrue(charge == 1.0F && attacker.onGround(), "premise: attack charge " + charge
                + ", on the ground " + attacker.onGround());
        float health = target.getHealth();
        int stored = stored(attacker);
        try (FrameSounds.Recording sounds = FrameSounds.record(helper.getLevel(), structureBox(helper))) {
            attacker.attack(target);
            return new Hit(health - target.getHealth(), stored - stored(attacker), sounds.sounds());
        }
    }

    /** Il colpo di {@link #hit} fa esattamente cio' che ci si aspetta; poi il bersaglio si puo' colpire di nuovo. */
    private static void assertHit(GameTestHelper helper, ServerPlayer attacker, LivingEntity target, Hit expected,
            String how) {
        Hit hit = hit(helper, attacker, target);
        helper.assertTrue(hit.equals(expected), how + ": " + hit + ", expected " + expected);
        target.invulnerableTime = 0;
    }

    /**
     * Il colpo toglie l'energia senza sincronizzare, e la barra segue con il tick dell'energia, a cinque tick
     * dall'ultima sincronizzazione; senza altri colpi non parte piu' nulla. Basta un colpo senza carica: a segno ci va
     * lo stesso. Prima del primo tick nel telaio la lama non conta ancora, e non si paga. Vuole un giocatore con la
     * lama appena entrato, che non ha ancora fatto un tick.
     */
    private static void assertTheBarFollows(GameTestHelper helper, ServerPlayer attacker, LivingEntity target) {
        long t0 = now(helper);
        attacker.attack(target);
        helper.assertTrue(stored(attacker) == 5_000, stored(attacker)
                + " RE after a hit before the first tick in the suit, expected 5 000");
        target.invulnerableTime = 0;
        SuitTick.tick(attacker, t0);
        int before = Compat.gameTests().syncCount(attacker);
        attacker.attack(target);
        target.invulnerableTime = 0;
        int byTheHit = Compat.gameTests().syncCount(attacker) - before;
        SuitTick.tick(attacker, t0 + 5);
        int byTheTick = Compat.gameTests().syncCount(attacker) - before - byTheHit;
        SuitTick.tick(attacker, t0 + 10);
        int later = Compat.gameTests().syncCount(attacker) - before - byTheHit - byTheTick;
        helper.assertTrue(stored(attacker) == 4_990 && byTheHit == 0 && byTheTick == 1 && later == 0, stored(attacker)
                + " RE after a landed hit, syncs " + byTheHit + " from the hit, " + byTheTick + " from the tick after, "
                + later + " later; expected 4 990 RE and 0, 1, 0");
    }

    /**
     * Un giocatore in sopravvivenza dentro un telaio della corporatura data, con sei pezzi Rottame e 5 000 RE, e una
     * lama su ciascuna delle braccia date; nessun tick ancora fatto nel telaio.
     */
    private static ServerPlayer wearer(GameTestHelper helper, Vec3 feet, FrameBuild build, PieceSlot... blades) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        wearFrameAt(helper, player, scrapState(player, 5_000, build), feet);
        for (PieceSlot arm : blades) {
            fitBlade(helper, player, arm);
        }
        return player;
    }

    /** Un giocatore in sopravvivenza senza telaio, in piedi su un blocco di pietra. */
    private static ServerPlayer bystander(GameTestHelper helper, Vec3 feet) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        helper.setBlock(BlockPos.containing(feet).below(), Blocks.STONE);
        Vec3 spot = helper.absoluteVec(feet);
        player.moveTo(spot.x, spot.y, spot.z, 0f, 0f);
        return player;
    }

    /** Il giocatore alza lo scudo verso chi lo colpisce, e lo tiene finche' para. */
    private static void raiseShield(GameTestHelper helper, ServerPlayer player, ServerPlayer attacker) {
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        player.lookAt(EntityAnchorArgument.Anchor.EYES, attacker.getEyePosition());
        player.startUsingItem(InteractionHand.OFF_HAND);
        for (int i = 0; i < SHIELD_TICKS; i++) {
            player.doTick();
        }
        helper.assertTrue(player.isBlocking(), "premise: the shield is not up after " + SHIELD_TICKS + " ticks");
    }

    /** Monta una lama sul braccio del telaio indossato, che deve accettarla. */
    private static void fitBlade(GameTestHelper helper, ServerPlayer player, PieceSlot arm) {
        ModuleInstaller.Reason[] reason = new ModuleInstaller.Reason[1];
        boolean changed = Compat.frameState().changeWorn(player,
                s -> reason[0] = s.installModule(arm, ModuleType.HYDRAULIC_BLADE));
        helper.assertTrue(changed && reason[0] == ModuleInstaller.Reason.OK, "blade on " + arm + ": " + reason[0]);
    }

    /** Rompe il pezzo del telaio indossato come fa l'usura, senza sincronizzare. */
    private static void breakPiece(GameTestHelper helper, ServerPlayer player, PieceSlot slot) {
        boolean changed = Compat.frameState().mutate(player, s -> {
            Piece piece = s.pieces().get(slot);
            piece.damage(piece.durability());
        });
        helper.assertTrue(changed && worn(player, slot).isBroken(), slot + " not broken");
    }

    /** L'attributo del danno del giocatore, e il modificatore della lama su di lui, sono quelli dati. */
    private static void assertAttackDamage(GameTestHelper helper, ServerPlayer player, double value,
            OptionalDouble blade, String when) {
        double actual = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        OptionalDouble modifier = Compat.gameTests().frameModifier(player, "frame_attack_damage");
        helper.assertTrue(actual == value && modifier.equals(blade), "attack damage " + actual
                + " with frame_attack_damage " + modifier + " " + when + ", expected " + value + " with " + blade);
    }
}
