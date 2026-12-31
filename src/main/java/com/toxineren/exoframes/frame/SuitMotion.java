package com.toxineren.exoframes.frame;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Il primo istante dentro e fuori dal telaio (design M4 §23.3): cio' che il server manda da se', nello stesso tick,
 * perche' telaio e tuta si diano il cambio senza un attimo vuoto ne' uno doppio, per chi entra, esce o muore e per chi
 * guarda. L'ordine lo tiene {@link FrameEntry}: prima parte cio' che compare, poi sparisce cio' che c'era. Il solo
 * pacchetto del gioco che la mod manda da se' e' quello degli slot: mai uno che sposta qualcuno.
 */
public final class SuitMotion {
    private SuitMotion() {
    }

    /**
     * Manda adesso i quattro slot dell'armatura del giocatore, com'e' vestito in questo momento, a lui e a chi lo vede:
     * testa, petto, gambe e piedi, con copie degli stack, anche quelli vuoti. Gli slot cambiano in silenzio
     * ({@link Placeholders#setArmorSlot}) e da solo il gioco li manderebbe al tick dopo; li rimanda comunque, uguali,
     * e non succede nulla. L'invio si chiede al livello del giocatore, che sa chi lo vede: il punto dove resta il
     * telaio di un morto puo' stare in un altro livello.
     */
    static void sendArmor(ServerPlayer player) {
        List<Pair<EquipmentSlot, ItemStack>> slots = Placeholders.ARMOR_SLOTS.stream()
                .map(slot -> Pair.of(slot, player.getItemBySlot(slot).copy())).toList();
        player.serverLevel().getChunkSource().broadcastAndSend(player,
                new ClientboundSetEquipmentPacket(player.getId(), slots));
    }
}
