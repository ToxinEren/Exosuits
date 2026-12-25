package com.toxineren.exoframes.frame;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Cio' che il giocatore paga alla stazione (design M4 §19.4, scelta 14): conta e prende le pile del suo inventario che
 * passano un filtro (per il materiale di riparazione lo stesso oggetto, {@code stack.is(oggetto)}, con qualunque nome o
 * dato), o le conta divise per tipo in un giro solo (le sedici tinte, design M4 §21.7). Un conto solo per mostrare e
 * per pagare: la vista della stazione porta al client cio' che {@link #count} e {@link #countBy} contano (design M4
 * §19.2, punto 2), e il server prende con {@link #take} nello stesso ordine.
 * <p>
 * L'ordine e' quello del cambio cella ({@link CellSwap}): la barra degli oggetti (posti 0-8), l'inventario (9-35), la
 * seconda mano per ultima. Mai il cursore ne' gli slot dell'armatura: per questo non usa
 * {@code Inventory.clearOrCountMatchingItems}, che prende anche dal cursore del menu aperto (design M4 §19.4, scelta
 * 14), e la stazione non scrive il cursore.
 */
public final class Payment {
    /**
     * L'id di menu di {@link ClientboundContainerSetSlotPacket} che scrive un posto dell'inventario del giocatore: il
     * client lo applica con qualunque menu aperto, e il gioco base lo usa quando rimette un oggetto nell'inventario,
     * sulle due versioni.
     */
    private static final int INVENTORY_SLOT = -2;

    private Payment() {
    }

    /**
     * Quanti oggetti, sommando i conteggi delle pile, passano il filtro nella barra, nell'inventario e nella seconda
     * mano del giocatore; al piu' {@code Integer.MAX_VALUE}. Il cursore e gli slot dell'armatura non contano.
     *
     * @throws NullPointerException se il giocatore o il filtro sono null
     */
    public static int count(ServerPlayer player, Predicate<ItemStack> filter) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(filter, "filter must not be null");
        return countBy(player, stack -> filter.test(stack) ? 0 : -1, 1)[0];
    }

    /**
     * Come {@link #count}, per {@code kinds} tipi in un giro solo sugli stessi posti: {@code kind} da' il tipo di una
     * pila non vuota, da 0 a {@code kinds} escluso, e una pila con un altro numero non conta. L'elemento {@code i} e'
     * il conto del tipo {@code i}, al piu' {@code Integer.MAX_VALUE}; l'array e' nuovo a ogni chiamata.
     *
     * @throws NullPointerException se il giocatore o la funzione sono null
     */
    public static int[] countBy(ServerPlayer player, ToIntFunction<ItemStack> kind, int kinds) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(kind, "kind must not be null");
        int[] counts = new int[kinds];
        for (ItemStack stack : payable(player.getInventory())) {
            if (stack.isEmpty()) {
                continue;
            }
            int i = kind.applyAsInt(stack);
            if (i >= 0 && i < kinds) {
                counts[i] = (int) Math.min((long) counts[i] + stack.getCount(), Integer.MAX_VALUE);
            }
        }
        return counts;
    }

    /**
     * Prende fino a {@code amount} oggetti che passano il filtro, nell'ordine barra, inventario, seconda mano, e
     * restituisce quanti ne ha presi: meno di {@code amount} solo se non ce n'erano abbastanza. Il cursore e gli slot
     * dell'armatura non si toccano. Chi chiama paga solo dopo che il registro ha accettato il cambio (design M4 §5.6).
     * <p>
     * Se ha preso qualcosa segna l'inventario come cambiato. Se ha preso dalla seconda mano manda subito al client quel
     * posto, con il pacchetto di un posto dell'inventario ({@link #INVENTORY_SLOT}, posto
     * {@link Inventory#SLOT_OFFHAND}), come fa il gioco base quando rimette un oggetto nell'inventario: a ogni tick il
     * server manda al client solo il menu aperto, e il menu della stazione non ha la seconda mano, quindi senza questo
     * invio il client vedrebbe la seconda mano pagata ancora piena finche' la schermata resta aperta (design M4 §19.4,
     * scelta 9). Il client applica quel pacchetto con qualunque menu aperto, sulle due versioni; la barra e
     * l'inventario li manda il menu della stazione. Non si manda il menu dell'inventario intero: con un altro menu
     * aperto il client ne scarta i posti 0-35, armatura compresa, che il server segnerebbe comunque come mandati, e un
     * pezzo d'armatura cambiato durante la stessa schermata resterebbe vecchio sul client anche dopo la chiusura. Dopo
     * l'invio il posto della seconda mano risulta mandato nel menu dell'inventario ({@code setRemoteSlot}, posto
     * {@link InventoryMenu#SHIELD_SLOT}), cosi' alla chiusura della schermata il menu dell'inventario lo rimanda
     * esattamente quando la seconda mano del server e' diversa da cio' che il client ha ricevuto, anche se nel
     * frattempo e' tornata com'era all'apertura.
     *
     * @throws NullPointerException se il giocatore o il filtro sono null
     * @throws IllegalArgumentException se {@code amount} e' negativo
     */
    public static int take(ServerPlayer player, Predicate<ItemStack> filter, int amount) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(filter, "filter must not be null");
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be >= 0: " + amount);
        }
        Inventory inventory = player.getInventory();
        ItemStack offhand = inventory.offhand.get(0);
        int taken = 0;
        boolean fromOffhand = false;
        for (ItemStack stack : payable(inventory)) {
            if (taken == amount) {
                break;
            }
            if (!stack.isEmpty() && filter.test(stack)) {
                int part = Math.min(stack.getCount(), amount - taken);
                stack.shrink(part);
                taken += part;
                if (stack == offhand) {
                    fromOffhand = true;
                }
            }
        }
        if (taken > 0) {
            inventory.setChanged();
        }
        if (fromOffhand) {
            ItemStack sent = inventory.getItem(Inventory.SLOT_OFFHAND);
            player.connection.send(
                    new ClientboundContainerSetSlotPacket(INVENTORY_SLOT, 0, Inventory.SLOT_OFFHAND, sent));
            player.inventoryMenu.setRemoteSlot(InventoryMenu.SHIELD_SLOT, sent);
        }
        return taken;
    }

    /** Le pile da cui si paga, nell'ordine: la barra (0-8), l'inventario (9-35), la seconda mano. */
    private static List<ItemStack> payable(Inventory inventory) {
        List<ItemStack> stacks = new ArrayList<>(inventory.items);
        stacks.add(inventory.offhand.get(0));
        return stacks;
    }
}
