package com.toxineren.exoframes.station;

import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.frame.Payment;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;

/**
 * Le tinte fra gli stack del giocatore e la tavolozza della stazione ({@link DyePalette}), sul server (design M4
 * §21.7). Una tinta e' un oggetto {@link DyeItem}, con qualunque nome o dato, e il suo numero nella tavolozza e'
 * l'indice che il gioco da' al suo colore (design M4 §21.3, punto 1): un test in mondo lega i due elenchi.
 */
final class DyeStacks {
    private DyeStacks() {
    }

    /**
     * Il numero della tinta dello stack nella tavolozza, 0-15; vuoto se lo stack non e' una tinta, o e' una tinta con
     * un indice oltre i sedici del gioco, che la tavolozza non ha.
     */
    static OptionalInt dyeOf(ItemStack stack) {
        if (stack.getItem() instanceof DyeItem item) {
            int dye = item.getDyeColor().getId();
            if (dye >= 0 && dye < DyePalette.DYES) {
                return OptionalInt.of(dye);
            }
        }
        return OptionalInt.empty();
    }

    /**
     * Quante tinte ha il giocatore, un conto per ognuna delle sedici nell'ordine della tavolozza, contate come il
     * materiale di riparazione: la barra, l'inventario e la seconda mano, mai il cursore ({@link Payment#countBy}).
     */
    static List<Integer> count(ServerPlayer player) {
        int[] counts = Payment.countBy(player, stack -> dyeOf(stack).orElse(-1), DyePalette.DYES);
        return Arrays.stream(counts).boxed().toList();
    }

    /**
     * Prende al giocatore le tinte di una voce del costo, dagli stessi posti da cui {@link #count} le conta e
     * nell'ordine barra, inventario, seconda mano, mai dal cursore ({@link Payment#take}). Chi chiama ha gia' guardato
     * che bastino, e paga solo dopo che il registro ha accettato il cambio (design M4 §21.3, punto 7).
     */
    static void take(ServerPlayer player, PaintPlan.Cost cost) {
        Payment.take(player, stack -> dyeOf(stack).orElse(-1) == cost.dye(), cost.units());
    }

    /**
     * Il nome della tinta come argomento di una risposta della stazione (design M4 §19.3): la chiave del gioco base,
     * che il client traduce nella sua lingua ({@link DyePalette#nameKey}).
     *
     * @throws IllegalArgumentException se l'indice non sta fra 0 e 15
     */
    static StationView.ReplyArg nameArg(int dye) {
        return StationView.ReplyArg.translatable(DyePalette.nameKey(dye));
    }
}
