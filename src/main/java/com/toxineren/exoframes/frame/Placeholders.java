package com.toxineren.exoframes.frame;

import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.core.frame.FrameBuild;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * I quattro segnaposto del telaio indossato, in un posto solo: quale va in quale slot armatura vanilla, come si
 * riconoscono, come si scrive uno slot armatura in silenzio e come si tolgono da un giocatore. Li usano la vestizione
 * e l'uscita ({@link FrameEntry}), l'autoriparazione degli slot ({@link SlotGuard}) e il comando di debug
 * ({@link DebugWear}). Un segnaposto non e' mai un oggetto vero: dove non deve stare si elimina, non si restituisce.
 * <p>
 * Il segnaposto del torso dice la corporatura del telaio indossato (design exoframe pesante §2.2, §2.4):
 * {@code exoframe_torso} per il telaio di oggi, {@code exoframe_heavy_torso} per il pesante; gli altri tre sono comuni.
 * Questo e' l'unico posto che sceglie il segnaposto dalla corporatura del record ({@link #create}), e quello che la
 * rilegge dal torso, sui due lati ({@link #torsoBuild}).
 * <p>
 * I posti del giocatore in cui un segnaposto puo' finire, e da cui {@link #removeAll} e {@link #removeStrays} lo
 * tolgono: gli slot armatura, l'inventario principale, la mano secondaria, lo stack sul cursore, la griglia 2x2 di
 * fabbricazione e gli slot del menu aperto che non sono l'inventario di un giocatore (una cassa, un banco da lavoro: mai
 * gli slot dell'inventario di un altro giocatore che un menu mostra, che sono dell'autoriparazione di quel giocatore).
 * Alla morte e alla rimozione del giocatore morto il gioco lascerebbe cadere a terra cio' che resta nelle griglie e
 * nel menu aperto ({@code AbstractContainerMenu.clearContainer}), percio' la rimozione li copre tutti.
 */
public final class Placeholders {
    /** Il segnaposto di ciascuno slot armatura vanilla per il telaio di oggi; il pesante cambia solo il torso. */
    static final Map<EquipmentSlot, RegistrySupplier<Item>> BY_SLOT = Map.of(
            EquipmentSlot.HEAD, ModItems.EXOFRAME_HELMET,
            EquipmentSlot.CHEST, ModItems.EXOFRAME_TORSO,
            EquipmentSlot.LEGS, ModItems.EXOFRAME_LEGS,
            EquipmentSlot.FEET, ModItems.EXOFRAME_BOOTS);
    /** Gli slot armatura nell'ordine in cui si vestono. */
    static final List<EquipmentSlot> ARMOR_SLOTS =
            List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    /** Le due risposte di {@link #torsoBuild} con un torso, fatte una volta: la grandezza le chiede spesso. */
    private static final Optional<FrameBuild> STANDARD_TORSO = Optional.of(FrameBuild.STANDARD);
    private static final Optional<FrameBuild> HEAVY_TORSO = Optional.of(FrameBuild.HEAVY);

    private Placeholders() {
    }

    /** Vero se lo stack e' uno dei segnaposto del telaio: i quattro di oggi o il torso del pesante. */
    public static boolean isPlaceholder(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        for (RegistrySupplier<Item> placeholder : BY_SLOT.values()) {
            if (item == placeholder.get()) {
                return true;
            }
        }
        return item == ModItems.EXOFRAME_HEAVY_TORSO.get();
    }

    /** Il segnaposto dello slot per la corporatura: nel petto del pesante il suo torso, altrimenti quello di oggi. */
    static RegistrySupplier<Item> placeholder(FrameBuild build, EquipmentSlot slot) {
        Objects.requireNonNull(build, "build must not be null");
        return build == FrameBuild.HEAVY && slot == EquipmentSlot.CHEST ? ModItems.EXOFRAME_HEAVY_TORSO
                : BY_SLOT.get(slot);
    }

    /** Vero se lo stack e' il segnaposto dello slot per la corporatura, da solo (una pila di uno). */
    static boolean isPlaceholderOf(FrameBuild build, EquipmentSlot slot, ItemStack stack) {
        return stack.getCount() == 1 && stack.is(placeholder(build, slot).get());
    }

    /** Un segnaposto nuovo per lo slot e la corporatura; quello del torso porta {@code summary}. */
    static ItemStack create(FrameBuild build, EquipmentSlot slot, SuitSummary summary) {
        Objects.requireNonNull(summary, "summary must not be null");
        ItemStack placeholder = new ItemStack(placeholder(build, slot).get());
        if (slot == EquipmentSlot.CHEST) {
            Compat.itemData().setSuitSummary(placeholder, summary);
        }
        return placeholder;
    }

    /**
     * La corporatura che dice lo stack, se e' un segnaposto del torso: {@link FrameBuild#STANDARD} per
     * {@code exoframe_torso}, {@link FrameBuild#HEAVY} per {@code exoframe_heavy_torso}; vuoto per ogni altro stack,
     * vuoto compreso. Solo l'identita' dell'oggetto, che il gioco manda a tutti i client con gli slot: la regola e'
     * la stessa sui due lati (design exoframe pesante §2.4).
     */
    public static Optional<FrameBuild> torsoBuild(ItemStack stack) {
        Item item = stack.getItem();
        if (item == ModItems.EXOFRAME_TORSO.get()) {
            return STANDARD_TORSO;
        }
        if (item == ModItems.EXOFRAME_HEAVY_TORSO.get()) {
            return HEAVY_TORSO;
        }
        return Optional.empty();
    }

    /**
     * Scrive uno slot armatura in silenzio: direttamente nella lista {@code armor} dell'inventario, non con
     * {@code setItemSlot}, che chiama {@code LivingEntity.onEquipItem} (suono dell'equipaggiamento ed evento di gioco
     * {@code EQUIP}, che sveglia i sensori sculk) su 1.20.1 e 1.21.1. Il resto segue da solo come per ogni cambio
     * dell'inventario: al tick dopo {@code LivingEntity.detectEquipmentUpdates} confronta gli slot con l'ultimo
     * valore visto, aggiorna i modificatori degli attributi e manda l'equipaggiamento a chi vede il giocatore, e il
     * menu dell'inventario manda lo slot al giocatore stesso.
     */
    static void setArmorSlot(ServerPlayer player, EquipmentSlot slot, ItemStack stack) {
        player.getInventory().armor.set(slot.getIndex(), stack);
        player.getInventory().setChanged();
    }

    /**
     * Toglie ogni segnaposto dal giocatore, in silenzio, da tutti i posti elencati sopra, slot armatura compresi. Uno
     * stack vero resta dov'e'. Non ricalcola le dimensioni: lo fa chi chiama.
     *
     * @return quanti segnaposto ha tolto
     */
    public static int removeAll(ServerPlayer player) {
        return remove(player, true);
    }

    /**
     * Toglie i segnaposto dai soli quattro slot armatura del giocatore, in silenzio: il controllo di ogni tick per chi
     * non indossa un telaio ({@link SlotGuard}). Non ricalcola le dimensioni: lo fa chi chiama.
     *
     * @return quanti segnaposto ha tolto
     */
    static int removeFromArmor(ServerPlayer player) {
        Objects.requireNonNull(player, "player must not be null");
        int removed = clear(player.getInventory().armor);
        if (removed > 0) {
            player.getInventory().setChanged();
        }
        return removed;
    }

    /**
     * Come {@link #removeAll}, ma lascia gli slot armatura come sono: le copie dei segnaposto finite altrove.
     *
     * @return quanti segnaposto ha tolto
     */
    static int removeStrays(ServerPlayer player) {
        return remove(player, false);
    }

    private static int remove(ServerPlayer player, boolean armorToo) {
        Objects.requireNonNull(player, "player must not be null");
        Inventory inventory = player.getInventory();
        int inInventory = clear(inventory.items) + clear(inventory.offhand) + (armorToo ? clear(inventory.armor) : 0);
        if (inInventory > 0) {
            inventory.setChanged();
        }
        int removed = inInventory + clearMenu(player.inventoryMenu);
        if (player.containerMenu != player.inventoryMenu) {
            removed += clearMenu(player.containerMenu);
        }
        return removed;
    }

    private static int clear(NonNullList<ItemStack> stacks) {
        int removed = 0;
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (isPlaceholder(stack)) {
                removed += stack.getCount();
                stacks.set(i, ItemStack.EMPTY);
            }
        }
        return removed;
    }

    /**
     * Il cursore del menu e i suoi slot che non sono dell'inventario di un giocatore: quelli del giocatore li copre gia'
     * {@link #remove} (e gli slot armatura del menu dell'inventario non vanno toccati da {@link #removeStrays}); quelli
     * di un altro giocatore, mostrati da un menu (una mod che apre l'inventario altrui), sono i suoi segnaposto, che il
     * suo tick tiene allineati al suo registro.
     */
    private static int clearMenu(AbstractContainerMenu menu) {
        int removed = 0;
        ItemStack carried = menu.getCarried();
        if (isPlaceholder(carried)) {
            removed += carried.getCount();
            menu.setCarried(ItemStack.EMPTY);
        }
        for (Slot slot : menu.slots) {
            ItemStack stack = slot.getItem();
            if (!(slot.container instanceof Inventory) && isPlaceholder(stack)) {
                removed += stack.getCount();
                slot.set(ItemStack.EMPTY);
            }
        }
        return removed;
    }
}
