package com.toxineren.exoframes.compat.impl;

import com.mojang.datafixers.util.Pair;
import com.toxineren.exoframes.compat.GameTests.Kind;
import com.toxineren.exoframes.compat.GameTests.Sent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Registratore dei pacchetti mandati ai giocatori finti dei test in mondo (design M4 §23.7): lo leggono solo
 * {@code GameTests.packetsTo} e {@code GameTests.forgetPackets}. Per ogni giocatore iscritto ({@link #enrol}) tiene una
 * lista sola, nell'ordine di partenza, dei pacchetti che {@link Kind} nomina, ognuno con il pacco in cui e' partito:
 * quelli del gioco glieli passa la connessione del giocatore finto, i messaggi della mod {@link NetImpl#sendToPlayer} e
 * {@link NetImpl#sendBundled}. Iscrive solo {@code GameTestsImpl.mockPlayer}: nel gioco la mappa resta vuota, e per un
 * giocatore vero non si annota nulla. I giocatori finti restano nel server fino alla fine dei test, quindi nessuno si
 * cancella.
 */
final class PacketRecorder {
    private static final Map<UUID, List<Sent>> SENT = new ConcurrentHashMap<>();

    private PacketRecorder() {
    }

    /** Da qui annota i pacchetti del giocatore. */
    static void enrol(ServerPlayer player) {
        SENT.put(player.getUUID(), new ArrayList<>());
    }

    /** Annota un pacchetto del gioco che parte per il giocatore, se {@link Kind} lo nomina; apre i pacchi. */
    static void packet(ServerPlayer player, Packet<?> packet) {
        if (packet instanceof ClientboundBundlePacket bundle) {
            for (Packet<?> part : bundle.subPackets()) {
                packet(player, part, bundle);
            }
        } else {
            packet(player, packet, null);
        }
    }

    private static void packet(ServerPlayer player, Packet<?> packet, ClientboundBundlePacket bundle) {
        List<Sent> sent = SENT.get(player.getUUID());
        if (sent == null) {
            return;
        }
        long time = player.level().getGameTime();
        if (packet instanceof ClientboundAddEntityPacket add) {
            sent.add(new Sent(Kind.ADD_ENTITY, add.getId(), null, time, bundle));
        } else if (packet instanceof ClientboundRemoveEntitiesPacket remove) {
            for (int id : remove.getEntityIds()) {
                sent.add(new Sent(Kind.REMOVE_ENTITY, id, null, time, bundle));
            }
        } else if (packet instanceof ClientboundSetEquipmentPacket equipment) {
            sent.add(new Sent(Kind.EQUIPMENT, equipment.getEntity(), copied(equipment.getSlots()), time, bundle));
        } else if (packet instanceof ClientboundPlayerPositionPacket) {
            sent.add(new Sent(Kind.POSITION, player.getId(), null, time, bundle));
        }
    }

    /**
     * Annota un messaggio della mod per il giocatore, e il pacco in cui parte, o null se parte da solo. Lo dice chi lo
     * manda, perche' aprendo il pacco non si saprebbe: li' dentro su 1.20.1 il messaggio e' gia' scritto in un buffer,
     * e su NeoForge 1.21.1 a un giocatore finto non parte.
     */
    static void message(ServerPlayer player, Object message, ClientboundBundlePacket bundle) {
        List<Sent> sent = SENT.get(player.getUUID());
        if (sent != null) {
            sent.add(new Sent(Kind.MOD, -1, message, player.level().getGameTime(), bundle));
        }
    }

    /** I pacchetti annotati per il giocatore, in ordine (una copia); vuota se non e' iscritto. */
    static List<Sent> sentTo(ServerPlayer player) {
        return List.copyOf(SENT.getOrDefault(player.getUUID(), List.of()));
    }

    /** Dimentica i pacchetti annotati finora per il giocatore, che resta iscritto. */
    static void forget(ServerPlayer player) {
        SENT.computeIfPresent(player.getUUID(), (id, sent) -> new ArrayList<>());
    }

    /** Gli slot del pacchetto con gli stack di adesso: quelli del pacchetto possono cambiare dopo l'invio. */
    private static Map<EquipmentSlot, ItemStack> copied(List<Pair<EquipmentSlot, ItemStack>> slots) {
        Map<EquipmentSlot, ItemStack> copies = new EnumMap<>(EquipmentSlot.class);
        for (Pair<EquipmentSlot, ItemStack> slot : slots) {
            copies.put(slot.getFirst(), slot.getSecond().copy());
        }
        return Collections.unmodifiableMap(copies);
    }
}
