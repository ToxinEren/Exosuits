package com.toxineren.exoframes.core.config;

import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Configurazione del mod: POJO con campi pubblici, una sezione annidata per area. Ogni costruttore senza
 * argomenti contiene i valori di specifica; la lettura del file {@code config/redstone_exoframes.json} (e la
 * scrittura dei predefiniti quando manca) sta in {@code configfile/ConfigFile}, fuori dal core. Le istanze sono
 * mutabili: per ottenere valori sicuri passare da {@link ConfigValidation#validate(ExoframesConfig)}.
 */
public final class ExoframesConfig {

    public Energy energy = new Energy();
    public Damage damage = new Damage();
    public Pieces pieces = new Pieces();
    public Tiers tiers = new Tiers();
    public Modules modules = new Modules();
    public Frame frame = new Frame();
    public World world = new World();
    public Server server = new Server();
    public Station station = new Station();
    public Heavy heavy = new Heavy();

    /** Configurazione con tutti i valori di specifica. */
    public static ExoframesConfig defaults() {
        return new ExoframesConfig();
    }

    /** Energia: capacita' della cella e consumi in RE, soglie e penalita'. */
    public static final class Energy {
        public int cellCapacity = 10_000;
        public int idlePerSecond = 2;
        public int walkPerSecond = 8;
        public int sprintPerSecond = 20;
        public int jumpCost = 15;
        public double lowThreshold = 0.10;
        public double emptySpeedMultiplier = 0.30;
        public double emptyProtectionMultiplier = 0.50;
        public int chargerRePerRedstone = 500;
        public int chargerRePerSecond = 50;
        public int cellSwapSeconds = 2;
    }

    /** Danno: ripartizione tra i pezzi, riparazione ed effetti dei pezzi rotti. */
    public static final class Damage {
        public double primaryShare = 0.60;
        public double repairKitFraction = 0.25;
        public double brokenTorsoConsumptionMultiplier = 1.25;
        public double brokenLegSpeedPenalty = 0.15;
    }

    /** Pezzi: quota di protezione (somma 1) e slot modulo di base per posizione. */
    public static final class Pieces {
        public EnumMap<PieceSlot, Double> shares = new EnumMap<>(PieceSlot.class);
        public EnumMap<PieceSlot, Integer> baseModuleSlots = new EnumMap<>(PieceSlot.class);

        public Pieces() {
            for (PieceSlot slot : PieceSlot.values()) {
                shares.put(slot, slot.protectionShare());
                baseModuleSlots.put(slot, slot.baseModuleSlots());
            }
        }
    }

    /** Livelli: durabilita' massima dei pezzi e moltiplicatore di protezione. */
    public static final class Tiers {
        public EnumMap<Tier, Integer> maxDurability = new EnumMap<>(Tier.class);
        public EnumMap<Tier, Double> protectionMultiplier = new EnumMap<>(Tier.class);

        public Tiers() {
            maxDurability.put(Tier.SCRAP, 180);
            maxDurability.put(Tier.INDUSTRIAL, 360);
            maxDurability.put(Tier.ARMORED, 520);
            maxDurability.put(Tier.NETHERITE, 650);
            maxDurability.put(Tier.PROTOTYPE, 800);
            for (Tier tier : Tier.values()) {
                protectionMultiplier.put(tier, tier.protectionMultiplier());
            }
        }
    }

    /**
     * Moduli: costi energetici e parametri. {@code costPerSecond} contiene solo i moduli a consumo continuo,
     * {@code costPerUse} solo quelli a singolo uso.
     */
    public static final class Modules {
        public EnumMap<ModuleType, Integer> costPerSecond = new EnumMap<>(ModuleType.class);
        public EnumMap<ModuleType, Integer> costPerUse = new EnumMap<>(ModuleType.class);
        public int jetpackMaxSeconds = 4;
        public int shockwaveMinFallBlocks = 6;
        public double servosSpeedBonus = 0.20;
        public int bladeBonusDamage = 6;

        public Modules() {
            for (ModuleType type : ModuleType.values()) {
                if (type.cost().perSecond() > 0) {
                    costPerSecond.put(type, type.cost().perSecond());
                }
                if (type.cost().perUse() > 0) {
                    costPerUse.put(type, type.cost().perUse());
                }
            }
        }
    }

    /** Telaio indossato: penalita' di velocita', resistenza al contraccolpo, uscita. */
    public static final class Frame {
        public double baseSpeedPenalty = 0.15;
        public double knockbackResistance = 0.5;
        public int exitHoldSeconds = 1;
    }

    /** Generazione del mondo e bottino. */
    public static final class World {
        public boolean ruinedVillage = true;
        public boolean buriedLab = true;
        public boolean armoredIllager = true;
        public boolean chestLoot = true;
    }

    /** Regole lato server. */
    public static final class Server {
        public boolean ownerOnlyFrames = true;
    }

    /**
     * Stazione di manutenzione (design M4 §5.15). La usa solo il server:
     * <ul>
     *   <li>{@code reachBlocks}: la distanza in blocchi, dall'impronta della stazione, entro cui trova un telaio
     *       piazzato;</li>
     *   <li>{@code repairMaterialScrap}: l'id dell'oggetto che ripara i pezzi Rottame alla stazione, nella forma
     *       {@code spazio:percorso}; che l'oggetto esista lo controlla il server al suo avvio, e un id che non si puo'
     *       usare vale il lingotto di ferro ({@code station/RepairMaterial}, design M4 §19.4, scelta 10);</li>
     *   <li>{@code repairUnitFraction}: la parte della durata massima di un pezzo che un'unita' di materiale ripara
     *       alla stazione (design M4 §5.8);</li>
     *   <li>{@code paintDyesPerRegion}: quante tinte costa dipingere una regione di un pezzo, se cambia colore; 0 vuol
     *       dire gratis per tutti (design M4 §21.6);</li>
     *   <li>{@code presetDyesPerRegion}: lo stesso, per ogni regione che un preset cambia;</li>
     *   <li>{@code buildCosts}: i materiali di cio' che si costruisce alla stazione, sotto le chiavi di
     *       {@code core/station/BuildCosts}. Nel file nasce vuota: una voce che manca vale il costo della mod, e una
     *       voce con la lista vuota vuol dire gratis; che gli oggetti esistano lo controlla il server al suo avvio
     *       ({@code station/BuildMaterials}, design moduli §6).</li>
     * </ul>
     */
    public static final class Station {
        public double reachBlocks = 2.0;
        public String repairMaterialScrap = "minecraft:iron_ingot";
        public double repairUnitFraction = 0.25;
        public int paintDyesPerRegion = 1;
        public int presetDyesPerRegion = 1;
        public Map<String, List<CostLine>> buildCosts = new LinkedHashMap<>();
    }

    /**
     * Un materiale di una voce di {@code station.buildCosts} (design moduli §6): l'id dell'oggetto, nella forma
     * {@code spazio:percorso}, e quanti ne servono.
     */
    public static final class CostLine {
        public String item;
        public int count;

        /** Vuoto, per chi legge il file: senza oggetto, e zero, che la convalida rifiuta se il file non li dice. */
        public CostLine() {
        }

        public CostLine(String item, int count) {
            this.item = item;
            this.count = count;
        }
    }

    /**
     * Telaio pesante: quante volte il telaio di oggi protegge, consuma e rallenta (design exoframe pesante §12.4). A
     * 1,0 il pesante vale come il telaio di oggi, salvo il tetto della protezione. Li legge solo {@code FrameRules},
     * sul server:
     * <ul>
     *   <li>{@code protectionMultiplier}: i punti di armatura dei pezzi integri, fino al tetto delle regole
     *       ({@code FrameRules.HEAVY_MAX_ARMOR_POINTS}) e prima della riduzione a cella vuota (§12.1);</li>
     *   <li>{@code consumptionMultiplier}: ogni consumo, cioe' attivita', moduli, salto e usi; con il torso rotto si
     *       moltiplica ancora per {@code damage.brokenTorsoConsumptionMultiplier} (§12.2);</li>
     *   <li>{@code speedPenaltyMultiplier}: la sola penalita' di base, {@code frame.baseSpeedPenalty}, fino al massimo
     *       delle regole ({@code FrameRules.HEAVY_MAX_SPEED_PENALTY}); le gambe rotte e la cella vuota rallentano
     *       quanto il telaio di oggi (§12.3).</li>
     * </ul>
     */
    public static final class Heavy {
        public double protectionMultiplier = 3.0;
        public double consumptionMultiplier = 3.0;
        public double speedPenaltyMultiplier = 3.0;
    }
}
