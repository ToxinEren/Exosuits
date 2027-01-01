package com.toxineren.exoframes.gametest;

import static com.toxineren.exoframes.gametest.GameTestKit.*;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameIndicators;
import com.toxineren.exoframes.compat.FrameStateAccess;
import com.toxineren.exoframes.compat.NbtKeys;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleStatus;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.CellSwap;
import com.toxineren.exoframes.frame.EntryHints;
import com.toxineren.exoframes.frame.FrameEntry;
import com.toxineren.exoframes.frame.ModuleToggle;
import com.toxineren.exoframes.frame.SuitTick;
import io.netty.buffer.Unpooled;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/**
 * Test in gioco del tasto N, che accende e spegne il visore notturno (design moduli §8): che cosa fa il server quando
 * gli arriva la richiesta ({@link ModuleToggle}), e la riga dei tasti all'ingresso. Il tasto lo preme {@link #press},
 * che manda la richiesta per la strada del pacchetto; i tempi sono {@code now(helper)} piu' k, sempre in avanti. Come
 * sta il visore lo dice {@link #assertVisor}, con gli stessi dati che il server manda al proprietario e la stessa
 * regola con cui il client sceglie l'icona. I numeri vengono dai valori predefiniti della config. Gli aiuti comuni
 * stanno in {@link GameTestKit}.
 */
public final class ModuleToggleGameTests {
    private static final ModuleType VISOR = ModuleType.NIGHT_VISION;

    private static final Vec3 FEET = new Vec3(2.5, 1.0, 2.5);
    private static final Vec3 OTHER_FEET = new Vec3(5.5, 1.0, 5.5);

    /** Costruttore pubblico senza argomenti: GameTestRegistry vanilla istanzia la classe per chiamare il generatore. */
    public ModuleToggleGameTests() {
    }

    @GameTestGenerator
    public static Collection<TestFunction> generate() {
        List<TestFunction> tests = new ArrayList<>();
        add(tests, "toggleTurnsTheVisorOnAndOff", ModuleToggleGameTests::toggleTurnsTheVisorOnAndOff);
        add(tests, "toggleWithoutAVisorOnlySaysSo", ModuleToggleGameTests::toggleWithoutAVisorOnlySaysSo);
        add(tests, "deadOrSpectatorCannotToggle", ModuleToggleGameTests::deadOrSpectatorCannotToggle);
        add(tests, "oneTogglePerTick", ModuleToggleGameTests::oneTogglePerTick);
        add(tests, "visorComesBackWithANewCell", ModuleToggleGameTests::visorComesBackWithANewCell);
        add(tests, "toggleSurvivesLeavingAndRestart", ModuleToggleGameTests::toggleSurvivesLeavingAndRestart);
        return tests;
    }

    /**
     * N accende il visore e N lo spegne. Da acceso un secondo fermi toglie 5 RE invece di 2, cioe' 3 in piu'. Ogni
     * volta lo stato parte verso il proprietario subito e una volta sola, e il registro non ha un cambio strutturale da
     * salvare: un tasto non fa salvare tutto quando il giocatore esce. La riga dei tasti di chi entra con un visore
     * montato nomina anche N.
     */
    private static void toggleTurnsTheVisorOnAndOff(GameTestHelper helper) {
        long t0 = now(helper);
        MinecraftServer server = helper.getLevel().getServer();
        ServerPlayer p = wearer(helper, FEET, t0);
        try {
            assertKeysNamed(helper, p, EntryHints.KEYS_HINT_VISOR, EntryHints.KEYS_HINT, "exit", "cell_swap",
                    "hide_hud", "night_visor");
            assertVisor(helper, p, false, ModuleStatus.OFF, "before the key");
            int before = secondStandingStill(p, t0);

            Compat.gameTests().saveRegistry(server);
            int turnedOn = press(p, VISOR, t0 + 20);
            boolean structural = Compat.gameTests().registryChangeUnsaved(server);
            assertVisor(helper, p, true, ModuleStatus.ON, "after the key");
            int on = secondStandingStill(p, t0 + 20);

            int turnedOff = press(p, VISOR, t0 + 40);
            assertVisor(helper, p, false, ModuleStatus.OFF, "after the key again");
            int after = secondStandingStill(p, t0 + 40);

            helper.assertTrue(turnedOn == 1 && turnedOff == 1, "the key sent the state " + turnedOn + " and "
                    + turnedOff + " times, expected 1 and 1");
            helper.assertTrue(!structural, "the key left a structural change to save");
            helper.assertTrue(before == 2 && on == 5 && after == 2, "a second cost " + before + " RE, " + on
                    + " with the visor on and " + after + " with it off again, expected 2, 5 and 2");
            helper.assertTrue(modMessages(p) == 1, "besides the keys hint the player read "
                    + Compat.gameTests().messagesTo(p));
        } finally {
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Senza un visore montato N non cambia nulla e lo dice, e la riga dei tasti all'ingresso non lo nomina. Senza la
     * tuta non dice nemmeno quello, e non fa nascere un telaio. Le richieste che il client della mod non manda non
     * fanno e non dicono nulla: un modulo montato che non si accende e non si spegne, uno che lo fa ma non e' montato e
     * non ha un tasto, un numero che non e' di nessun modulo.
     */
    private static void toggleWithoutAVisorOnlySaysSo(GameTestHelper helper) {
        long t0 = now(helper);
        FrameStateAccess frames = Compat.frameState();
        ServerPlayer p = Compat.gameTests().survivalPlayer(helper);
        int synced = press(p, VISOR, t0);
        helper.assertTrue(synced == 0 && frames.wornFrameId(p).isEmpty() && frames.get(p).isEmpty()
                && modMessages(p) == 0, "without the suit the key gave a frame, or said "
                + Compat.gameTests().messagesTo(p));

        FrameState state = scrapState(p, 5_000);
        state.restoreModules(PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS));
        state.restoreModules(PieceSlot.RIGHT_LEG, List.of(ModuleType.SERVOS));
        wearFrameAt(helper, p, state, FEET);
        try {
            assertKeysNamed(helper, p, EntryHints.KEYS_HINT, EntryHints.KEYS_HINT_VISOR, "exit", "cell_swap",
                    "hide_hud");
            synced = press(p, VISOR, t0 + 1);
            helper.assertTrue(messages(p, ModuleToggle.NO_NIGHT_VISOR) == 1 && modMessages(p) == 2,
                    "without a visor the player read " + Compat.gameTests().messagesTo(p));
            long now = t0 + 1;
            for (int number : new int[] {ModuleType.SERVOS.ordinal(), ModuleType.SCANNER.ordinal(),
                    ModuleType.values().length, -1}) {
                now++;
                synced += press(p, number, now);
                helper.assertTrue(modMessages(p) == 2, "request " + number + " said "
                        + Compat.gameTests().messagesTo(p));
            }
            helper.assertTrue(synced == 0 && wornFrame(p).activeToggles().isEmpty(), "without a visor the modules "
                    + wornFrame(p).activeToggles() + " were switched on, with " + synced + " syncs");
        } finally {
            leaveTestFrame(p);
        }
        helper.succeed();
    }

    /**
     * Da spettatore, e senza vita, N non fa e non dice nulla, anche con la tuta addosso; tornati vivi in sopravvivenza
     * funziona. Chi e' morto non la indossa piu': il telaio che ha lasciato tiene il visore com'era, e non ne nasce un
     * altro (design moduli §5.7).
     */
    private static void deadOrSpectatorCannotToggle(GameTestHelper helper) {
        long t0 = now(helper);
        FrameStateAccess frames = Compat.frameState();
        ServerPlayer p = wearer(helper, FEET, t0);
        UUID id = frames.wornFrameId(p).orElseThrow();
        try {
            p.setGameMode(GameType.SPECTATOR);
            int spectator = press(p, VISOR, t0 + 1);
            assertVisor(helper, p, false, ModuleStatus.OFF, "after the key of a spectator");
            p.setGameMode(GameType.SURVIVAL);
            p.setHealth(0f);
            int dead = press(p, VISOR, t0 + 2);
            assertVisor(helper, p, false, ModuleStatus.OFF, "after the key of a player without health");
            p.setHealth(p.getMaxHealth());
            int alive = press(p, VISOR, t0 + 3);
            assertVisor(helper, p, true, ModuleStatus.ON, "after the key of the player back in survival");
            helper.assertTrue(spectator == 0 && dead == 0 && alive == 1, "syncs for a spectator " + spectator
                    + ", without health " + dead + ", alive " + alive + ", expected 0, 0 and 1");

            p.kill();
            int afterDeath = press(p, VISOR, t0 + 4);
            Set<ModuleType> left = frames.placed(helper.getLevel().getServer(), id).orElseThrow().state()
                    .activeToggles();
            helper.assertTrue(afterDeath == 0 && frames.get(p).isEmpty() && left.equals(Set.of(VISOR)),
                    "after the death " + afterDeath + " syncs, a worn frame: " + frames.get(p).isPresent()
                            + ", switched on in the frame left behind: " + left);
            helper.assertTrue(modMessages(p) == 1, "besides the keys hint the player read "
                    + Compat.gameTests().messagesTo(p));
        } finally {
            leaveTestFrame(p);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Al piu' una richiesta per tick per giocatore: la seconda si scarta, e dal tick dopo il tasto vale di nuovo. Il
     * limite e' di ciascuno: un altro giocatore accende il suo nello stesso tick. Vale anche per la risposta di chi il
     * visore non ce l'ha.
     */
    private static void oneTogglePerTick(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer a = wearer(helper, FEET, t0);
        ServerPlayer b = wearer(helper, OTHER_FEET, t0);
        try {
            int first = press(a, VISOR, t0 + 1);
            int second = press(a, VISOR, t0 + 1);
            int other = press(b, VISOR, t0 + 1);
            assertVisor(helper, a, true, ModuleStatus.ON, "after two requests in a tick");
            assertVisor(helper, b, true, ModuleStatus.ON, "after the request of the other player");
            int next = press(a, VISOR, t0 + 2);
            assertVisor(helper, a, false, ModuleStatus.OFF, "after a request in the next tick");
            helper.assertTrue(first == 1 && second == 0 && other == 1 && next == 1, "syncs " + first + " and " + second
                    + " in a tick, " + other + " for the other player, " + next + " in the next tick");

            Compat.frameState().changeWorn(b, s -> s.uninstallModule(PieceSlot.HELMET, VISOR));
            press(b, VISOR, t0 + 2);
            press(b, VISOR, t0 + 2);
            int answers = messages(b, ModuleToggle.NO_NIGHT_VISOR);
            helper.assertTrue(answers == 1, "two requests in a tick without a visor had " + answers + " answers");
        } finally {
            leaveTestFrame(a);
            leaveTestFrame(b);
        }
        helper.succeed();
    }

    /**
     * Sotto il 10 % il visore si spegne da solo, nel tick in cui la carica ci arriva, e da li' non costa piu'; il
     * giocatore lo vuole ancora acceso, e con una cella carica torna da se', senza premere nulla (design moduli §5.7,
     * §8). Sotto il 10 % N cambia solo cio' che il giocatore vuole: gli effetti restano gli stessi, e lo stato parte
     * subito lo stesso, perche' il tick dell'energia non lo manderebbe.
     */
    private static void visorComesBackWithANewCell(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer p = wearer(helper, FEET, t0);
        try {
            press(p, VISOR, t0);
            setStored(p, 1_002);
            secondStandingStill(p, t0);
            // 5 RE al secondo fino a 999, il primo sotto il 10 %, e poi 2 al secondo: altrimenti sarebbe a 997
            helper.assertTrue(stored(p) == 999 && messages(p, SuitTick.ENERGY_LOW) == 1, stored(p)
                    + " RE after a second from 1 002, and told " + messages(p, SuitTick.ENERGY_LOW) + " times");
            assertVisor(helper, p, true, ModuleStatus.LOW_ENERGY, "below 10 %");

            int off = press(p, VISOR, t0 + 21);
            assertVisor(helper, p, false, ModuleStatus.LOW_ENERGY, "after the key below 10 %");
            int on = press(p, VISOR, t0 + 22);
            assertVisor(helper, p, true, ModuleStatus.LOW_ENERGY, "after the key again below 10 %");
            helper.assertTrue(off == 1 && on == 1, "below 10 % the key sent the state " + off + " and " + on
                    + " times, expected 1 and 1");

            p.getInventory().items.set(0, cell(9_000));
            CellSwap.handle(p, t0 + 23);
            helper.assertTrue(stored(p) == 9_000, "the charged cell is not in the frame: " + stored(p) + " RE");
            assertVisor(helper, p, true, ModuleStatus.ON, "with a charged cell");
            int cost = secondStandingStill(p, t0 + 23);
            helper.assertTrue(cost == 5, "with a charged cell a second cost " + cost + " RE, expected 5");
        } finally {
            leaveTestFrame(p);
            p.getInventory().clearContent();
        }
        helper.succeed();
    }

    /**
     * Che il giocatore voglia il visore acceso si salva con il telaio (design moduli §5.7, §8): resta nel registro
     * riletto come fa il server all'avvio, con il telaio addosso e con il telaio lasciato nel mondo, e chi rientra nel
     * telaio lo ritrova acceso. Il registro si salva subito prima di premere N, quindi il file nuovo lo scrive il
     * tasto.
     */
    private static void toggleSurvivesLeavingAndRestart(GameTestHelper helper) {
        long t0 = now(helper);
        ServerPlayer p = wearer(helper, FEET, t0);
        UUID id = Compat.frameState().wornFrameId(p).orElseThrow();
        try {
            Compat.gameTests().saveRegistry(helper.getLevel().getServer());
            press(p, VISOR, t0);
            assertSavedOn(helper, NbtKeys.WORN, p.getStringUUID());

            helper.assertTrue(FrameEntry.exit(p), "exit refused");
            assertSavedOn(helper, NbtKeys.PLACED, id.toString());

            helper.assertTrue(FrameEntry.enter(p, (ExoframeEntity) helper.getLevel().getEntity(id)), "enter refused");
            assertVisor(helper, p, true, ModuleStatus.ON, "in the frame again");
        } finally {
            leaveTestFrame(p);
            removeFramesAndDrops(helper);
        }
        helper.succeed();
    }

    /**
     * Giocatore in sopravvivenza in un telaio con sei pezzi Rottame, 5 000 RE e il visore nell'elmo, spento, e il tick
     * di preparazione a t0: record creato, 100 millesimi di riporto, perche' quel tick e' fermo.
     */
    private static ServerPlayer wearer(GameTestHelper helper, Vec3 feet, long t0) {
        ServerPlayer player = Compat.gameTests().survivalPlayer(helper);
        FrameState state = scrapState(player, 5_000);
        state.restoreModules(PieceSlot.HELMET, List.of(VISOR));
        wearFrameAt(helper, player, state, feet);
        SuitTick.tick(player, t0);
        helper.assertTrue(SuitTick.hasRecord(player), "preparation tick failed");
        return player;
    }

    /** {@link #press(ServerPlayer, int, long)} con il numero del modulo, come lo manda il client. */
    private static int press(ServerPlayer player, ModuleType module, long now) {
        return press(player, module.ordinal(), now);
    }

    /**
     * La richiesta con quel numero di modulo, scritta e riletta come in rete, e poi il gestore al tick dato: quante
     * volte lo stato e' partito verso il proprietario.
     */
    private static int press(ServerPlayer player, int number, long now) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ModuleToggle.Packet.CODEC.write(buf, new ModuleToggle.Packet(number));
        int before = Compat.gameTests().syncCount(player);
        ModuleToggle.handle(player, ModuleToggle.Packet.CODEC.read(buf), now);
        return Compat.gameTests().syncCount(player) - before;
    }

    /** I venti tick dopo {@code from}, da fermo nella tuta: quanti RE tolgono. */
    private static int secondStandingStill(ServerPlayer player, long from) {
        int before = stored(player);
        for (int i = 1; i <= 20; i++) {
            SuitTick.tick(player, from + i);
        }
        return before - stored(player);
    }

    /**
     * Il visore del telaio indossato: se il giocatore lo vuole acceso, che si salva con il telaio, e lo stato che la
     * sua icona ha con i dati che il server manda.
     */
    private static void assertVisor(GameTestHelper helper, ServerPlayer player, boolean wanted, ModuleStatus status,
            String when) {
        FrameState state = wornFrame(player);
        FrameIndicators sent = FrameIndicators.of(RedstoneExoframes.rules().evaluate(state));
        ModuleStatus actual = ModuleStatus.of(VISOR, sent.enabledModules(), sent.operationalModules(),
                sent.energyState());
        boolean switchedOn = state.activeToggles().contains(VISOR);
        helper.assertTrue(switchedOn == wanted && actual == status, when + " the visor is " + actual + ", switched on: "
                + switchedOn + "; expected " + status + " and " + wanted);
    }

    /**
     * La riga dei tasti all'ingresso e' arrivata una volta, con la chiave data e non con l'altra, e nomina questi tasti
     * della mod, in quest'ordine.
     */
    private static void assertKeysNamed(GameTestHelper helper, ServerPlayer player, String key, String otherKey,
            String... expected) {
        List<String> named = new ArrayList<>();
        for (Component message : Compat.gameTests().messagesTo(player)) {
            if (message.getContents() instanceof TranslatableContents hint && hint.getKey().equals(key)) {
                Arrays.stream(hint.getArgs()).map(ModuleToggleGameTests::keyName).forEach(named::add);
            }
        }
        List<String> wanted = Arrays.stream(expected).map(name -> "key." + RedstoneExoframes.MOD_ID + "." + name)
                .toList();
        helper.assertTrue(named.equals(wanted) && messages(player, otherKey) == 0, "the keys hint " + key + " names "
                + named + ", expected " + wanted + "; " + otherKey + " came " + messages(player, otherKey) + " times");
    }

    /** Il nome del tasto di un argomento {@code Component.keybind}, o l'argomento com'e'. */
    private static String keyName(Object arg) {
        return arg instanceof Component component && component.getContents() instanceof KeybindContents key
                ? key.getName() : String.valueOf(arg);
    }

    /**
     * Il registro salvato adesso e riletto dal suo file come fa il server all'avvio ({@code GameTests.readRegistry}):
     * nel telaio di quella voce e' acceso il visore e nient'altro.
     */
    private static void assertSavedOn(GameTestHelper helper, String section, String entry) {
        MinecraftServer server = helper.getLevel().getServer();
        Path file = Compat.gameTests().saveRegistry(server);
        Optional<CompoundTag> read = Compat.gameTests().readRegistry(server, file.getParent());
        helper.assertTrue(read.isPresent(), "registry file not read back: " + file);
        CompoundTag state = read.get().getCompound(section).getCompound(entry).getCompound(NbtKeys.STATE);
        List<String> on = state.getList(NbtKeys.ACTIVE, Tag.TAG_STRING).stream().map(Tag::getAsString).toList();
        helper.assertTrue(on.equals(List.of(VISOR.id())), "the " + section + " frame read back has " + on
                + " switched on: " + state);
    }

    /** Lo stato vivo del telaio indossato dal giocatore. */
    private static FrameState wornFrame(ServerPlayer player) {
        return Compat.frameState().get(player).orElseThrow();
    }
}
