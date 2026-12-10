package com.toxineren.exoframes.frame;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Cio' che il giocatore paga alla stazione (design M4 §19.4, scelta 14): conta e prende le pile del suo inventario che
 * passano un filtro (per il materiale di riparazione lo stesso oggetto, {@code stack.is(oggetto)}, con qualunque nome o
 * dato). Un conto solo per mostrare e per pagare: la vista della stazione porta al client cio' che {@link #count} conta
 * (design M4 §19.2, punto 2), e il server prende con {@link #take} nello stesso ordine.
 * <p>
 * L'ordine e' quello del cambio cella ({@link CellSwap}): la barra degli oggetti (posti 0-8), l'inventario (9-35), la
 * seconda mano per ultima. Mai il cursore ne' gli slot dell'armatura: per questo non usa
 * {@code Inventory.clearOrCountMatchingItems}, che prende anche dal cursore del menu aperto (design M4 §19.4, scelta
 * 14), e la stazione non scrive il cursore.
 */
public final class Payment {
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
        long total = 0;
        for (ItemStack stack : payable(player.getInventory())) {
            if (!stack.isEmpty() && filter.test(stack)) {
                total += stack.getCount();
            }
        }
        return (int) Math.min(total, Integer.MAX_VALUE);
    }

    /**
     * Prende fino a {@code amount} oggetti che passano il filtro, nell'ordine barra, inventario, seconda mano, e
     * restituisce quanti ne ha presi: meno di {@code amount} solo se non ce n'erano abbastanza. Il cursore e gli slot
     * dell'armatura non si toccano. Chi chiama paga solo dopo che il registro ha accettato il cambio (design M4 §5.6).
     * <p>
     * Se ha preso qualcosa segna l'inventario come cambiato e manda subito al client il menu dell'inventario del
     * giocatore. A ogni tick il server manda al client solo il menu aperto, e il menu della stazione non ha la seconda
     * mano: senza questo invio il client vedrebbe la seconda mano pagata ancora piena finche' la schermata resta aperta
     * (design M4 §19.4, scelta 9). Il client applica l'aggiornamento del menu dell'inventario al posto della seconda
     * mano anche con un altro menu aperto, sulle due versioni; gli altri posti li manda gia' il menu della stazione.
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
        int taken = 0;
        for (ItemStack stack : payable(inventory)) {
            if (taken == amount) {
                break;
            }
            if (!stack.isEmpty() && filter.test(stack)) {
                int part = Math.min(stack.getCount(), amount - taken);
                stack.shrink(part);
                taken += part;
            }
        }
        if (taken > 0) {
            inventory.setChanged();
            player.inventoryMenu.broadcastChanges();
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
