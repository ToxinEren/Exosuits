package com.toxineren.exoframes.content;

import com.toxineren.exoframes.RedstoneExoframes;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * Tab creative del mod. L'icona e' un Supplier: l'item viene risolto solo quando la tab la chiede; gli item entrano
 * nella tab con append: l'oggetto telaio e subito dopo quello del pesante (design exoframe pesante §12.10), i quattro
 * pezzi Rottame, i moduli (design moduli §6), la cella carica (uno stack con dati, quindi appendStack), il caricatore,
 * la stazione di manutenzione e per ultimo il kit di riparazione.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(RedstoneExoframes.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeTabRegistry.create(Component.translatable("itemGroup.redstone_exoframes.main"),
                    () -> new ItemStack(ModItems.REDSTONE_CELL.get())));

    private ModCreativeTabs() {
    }

    @SuppressWarnings("unchecked") // append(DeferredSupplier, T...) con T generico non e' @SafeVarargs in Architectury
    public static void register() {
        TABS.register();
        // una chiamata per tipo di oggetto: append vuole fornitori di un solo tipo
        CreativeTabRegistry.append(MAIN, ModItems.EXOFRAME, ModItems.HEAVY_EXOFRAME);
        CreativeTabRegistry.append(MAIN, ModItems.SCRAP_HELMET, ModItems.SCRAP_TORSO, ModItems.SCRAP_ARM,
                ModItems.SCRAP_LEG);
        ModItems.MODULES.forEach(module -> CreativeTabRegistry.append(MAIN, module));
        CreativeTabRegistry.appendStack(MAIN, CellItem::charged);
        CreativeTabRegistry.append(MAIN, ModItems.CHARGER);
        CreativeTabRegistry.append(MAIN, ModItems.STATION);
        CreativeTabRegistry.append(MAIN, ModItems.REPAIR_KIT);
    }
}
