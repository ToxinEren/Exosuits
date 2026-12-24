package com.toxineren.exoframes.content;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

/** Item del mod. */
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(RedstoneExoframes.MOD_ID, Registries.ITEM);

    /** L'oggetto che piazza un telaio di oggi vuoto nel mondo (design, par. 5.4). */
    public static final RegistrySupplier<ExoframeItem> EXOFRAME = ITEMS.register("exoframe",
            () -> new ExoframeItem(FrameBuild.STANDARD, new Item.Properties().stacksTo(1)));

    /**
     * L'oggetto che piazza un pesante vuoto (design exoframe pesante §2.3), in pile da 1: si fabbrica al banco da
     * lavoro (design exoframe pesante §12.9) e lo da' la raccolta di un pesante ({@link #frameItem}). Nella scheda
     * creativa sta subito dopo {@link #EXOFRAME}, e ha un'icona sua, un segnaposto di tools/gen_placeholders.py
     * (design exoframe pesante §12.10).
     */
    public static final RegistrySupplier<ExoframeItem> HEAVY_EXOFRAME = ITEMS.register("heavy_exoframe",
            () -> new ExoframeItem(FrameBuild.HEAVY, new Item.Properties().stacksTo(1)));

    public static final RegistrySupplier<CellItem> REDSTONE_CELL = ITEMS.register("redstone_cell",
            () -> new CellItem(new Item.Properties().stacksTo(1)));

    // Pezzi Rottame da montare a mano sul telaio: braccio e gamba valgono per i due lati. Si fabbricano al banco da
    // lavoro: le ricette sono nei dati per versione (src/main/resources-mc<versione>/data, scritti da
    // tools/gen_data.py). Stanno anche nella scheda creativa.
    public static final RegistrySupplier<PieceItem> SCRAP_HELMET =
            registerPiece("scrap_helmet", Tier.SCRAP, PieceKind.HELMET);
    public static final RegistrySupplier<PieceItem> SCRAP_TORSO =
            registerPiece("scrap_torso", Tier.SCRAP, PieceKind.TORSO);
    public static final RegistrySupplier<PieceItem> SCRAP_ARM =
            registerPiece("scrap_arm", Tier.SCRAP, PieceKind.ARM);
    public static final RegistrySupplier<PieceItem> SCRAP_LEG =
            registerPiece("scrap_leg", Tier.SCRAP, PieceKind.LEG);
    /** Tutti gli oggetti pezzo registrati: {@link PieceItem#fromPiece} ci cerca quello del livello e del tipo. */
    public static final List<RegistrySupplier<PieceItem>> PIECES =
            List.of(SCRAP_HELMET, SCRAP_TORSO, SCRAP_ARM, SCRAP_LEG);

    // Segnaposto dei quattro slot armatura vanilla occupati dal telaio indossato. Non disegnano nulla: il layer
    // armatura vanilla li salta (materiale "frame" senza layer su 1.21.1, texture trasparenti su 1.20.1) e la tuta
    // la disegna il suo layer di rendering. Fuori dalla scheda creativa. Esistono solo come ombra di un telaio
    // indossato nel registro (ingresso nel telaio o /exoframe debug wear): l'autoriparazione degli slot
    // (frame/SlotGuard) li tiene negli slot armatura di chi ha un record indossato ed elimina ogni altra copia, anche
    // quelle date con /give. Il pesante ha il suo segnaposto del torso, che porta la corporatura ai due lati; gli altri
    // tre sono comuni (design exoframe pesante §2.2).
    public static final RegistrySupplier<Item> EXOFRAME_HELMET = ITEMS.register("exoframe_helmet",
            () -> Compat.armorMaterials().newPlaceholder(ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistrySupplier<Item> EXOFRAME_TORSO = ITEMS.register("exoframe_torso",
            () -> Compat.armorMaterials().newPlaceholder(ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistrySupplier<Item> EXOFRAME_HEAVY_TORSO = ITEMS.register("exoframe_heavy_torso",
            () -> Compat.armorMaterials().newPlaceholder(ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistrySupplier<Item> EXOFRAME_LEGS = ITEMS.register("exoframe_legs",
            () -> Compat.armorMaterials().newPlaceholder(ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistrySupplier<Item> EXOFRAME_BOOTS = ITEMS.register("exoframe_boots",
            () -> Compat.armorMaterials().newPlaceholder(ArmorItem.Type.BOOTS, new Item.Properties()));

    // Animatable GeckoLib del renderer della tuta, disegnato con uno stack fittizio: non si indossa mai e resta fuori
    // dalla scheda creativa. Va registrato perche' il renderer di GeckoLib 4.9 interroga i tag dello stack.
    public static final RegistrySupplier<Item> SUIT_MODEL = ITEMS.register("suit_model",
            () -> Compat.suitAssets().newSuitModelItem(new Item.Properties()));

    /** L'oggetto che posa il caricatore di celle (design §12.11); il suo nome e' quello del blocco. */
    public static final RegistrySupplier<ChargerItem> CHARGER = ITEMS.register("charger",
            () -> new ChargerItem(ModBlocks.CHARGER.get(), new Item.Properties()));

    /** L'oggetto che posa la stazione di manutenzione (design §5.1); il suo nome e' quello del blocco. */
    public static final RegistrySupplier<StationItem> STATION = ITEMS.register("station",
            () -> new StationItem(ModBlocks.STATION.get(), new Item.Properties()));

    /** Il kit di riparazione da campo (design M4 §5.8), in pile da 16. */
    public static final RegistrySupplier<RepairKitItem> REPAIR_KIT = ITEMS.register("repair_kit",
            () -> new RepairKitItem(new Item.Properties().stacksTo(16)));

    private ModItems() {
    }

    public static void register() {
        ITEMS.register();
    }

    /**
     * L'oggetto telaio della corporatura data, che piazza un telaio di quella corporatura: quello che la raccolta di un
     * telaio restituisce (design exoframe pesante §2.2).
     */
    public static RegistrySupplier<ExoframeItem> frameItem(FrameBuild build) {
        return switch (build) {
            case STANDARD -> EXOFRAME;
            case HEAVY -> HEAVY_EXOFRAME;
        };
    }

    private static RegistrySupplier<PieceItem> registerPiece(String id, Tier tier, PieceKind kind) {
        return ITEMS.register(id, () -> new PieceItem(tier, kind, new Item.Properties().stacksTo(1)));
    }
}
