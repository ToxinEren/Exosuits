package com.toxineren.exoframes.content;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.CompatItem;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.BuildCosts;
import java.util.List;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * L'oggetto di un modulo, uno per tipo ({@link ModItems#module}), in pile da 16 e senza dati (design moduli §6). Si
 * monta solo alla stazione di manutenzione: il clic su un telaio piazzato con un modulo in mano lo dice e non cambia
 * nulla ({@code FrameInteractions}). Il suggerimento non scrive numeri: quanto consuma e quanto fa un modulo lo decide
 * la config del server, che il client non conosce.
 */
public final class ModuleItem extends CompatItem {
    /** Il nome del tasto del visore: scritto qui perche' il codice comune non puo' nominare {@code client/}. */
    private static final String NIGHT_VISOR_KEY = "key." + RedstoneExoframes.MOD_ID + ".night_visor";

    private final ModuleType type;

    public ModuleItem(ModuleType type, Item.Properties properties) {
        super(properties);
        this.type = Objects.requireNonNull(type, "type must not be null");
    }

    public ModuleType type() {
        return type;
    }

    /** Il nome di un tipo di modulo: quello del suo oggetto, o l'id per un tipo che non ne ha uno. */
    public static Component nameOf(ModuleType type) {
        return ModItems.module(type).map(Item::getDescription).orElseGet(() -> Component.literal(type.id()));
    }

    /**
     * Due righe grigie: dove va e che cosa fa. Quella del visore nomina il tasto che lo accende, come
     * {@code Component.keybind}: il client mostra quello scelto dal giocatore.
     */
    @Override
    public void tooltip(ItemStack stack, List<Component> lines, boolean advanced) {
        String key = "tooltip." + RedstoneExoframes.MOD_ID + "." + BuildCosts.keyOf(type);
        Object[] args = type == ModuleType.NIGHT_VISION ? new Object[] {Component.keybind(NIGHT_VISOR_KEY)}
                : new Object[0];
        lines.add(Component.translatable(key + ".where").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable(key + ".what", args).withStyle(ChatFormatting.GRAY));
    }
}
