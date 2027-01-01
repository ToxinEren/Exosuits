package com.toxineren.exoframes.frame;

import com.google.common.collect.MapMaker;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Grandezza reale di chi indossa la tuta (design, par. 4.8): ingombro e altezza degli occhi crescono con la tuta, sul
 * server e sul client, con la stessa regola e le stesse costanti; nulla si invia, perche' il segnaposto del torso
 * arriva gia' a tutti con gli slot. Codice comune: lo chiamano i due mixin di {@code Player} (uno per versione del
 * gioco, una chiamata per aggancio, senza logica), il mixin client del culling e il tick del giocatore.
 * <p>
 * La corporatura la dice il segnaposto del torso nello slot del petto ({@link #build}, design exoframe pesante §2.2,
 * §2.4): {@code exoframe_torso} per il telaio di oggi, {@code exoframe_heavy_torso} per il pesante; i numeri sono
 * quelli di {@link FrameBuild}. Il tick ricalcola le dimensioni quando cambia la corporatura vista, non solo quando la
 * tuta si mette o si toglie.
 * <p>
 * Le costanti non stanno nella configurazione: server e client devono avere per forza gli stessi numeri. Quelle qui
 * sotto sono le costanti di oggi, uguali a quelle di {@link FrameBuild#STANDARD} (lo prova un test unitario): restano
 * costanti di compilazione, che il codice del disegno e i test leggono senza caricare classi di Minecraft.
 */
public final class SuitSize {
    /** Scala verticale della tuta, la stessa con cui si disegna attorno ai piedi ({@code client/SuitScale.S}). */
    public static final float HEIGHT_SCALE = 1.65f;

    /**
     * Larghezza dell'ingombro con la tuta: passa i 13/16 di blocco lasciati da una scala a pioli, da una porta aperta
     * e da una botola aperta (0,6 * S non ci passerebbe).
     */
    public static final float WIDTH = 0.8f;

    /**
     * Allargamento orizzontale, per lato, del riquadro di culling di chi indossa la tuta: le braccia della tuta con i
     * pezzi escono di circa 0,41 dal riquadro dell'ingombro gonfiato da {@code EntityRenderer.shouldRender}.
     */
    public static final float CULLING_MARGIN = 0.5f;

    /** Larghezza vanilla del giocatore, in ogni posa che non ha dimensioni fisse. */
    private static final float VANILLA_WIDTH = 0.6f;

    /**
     * L'ultima corporatura vista dal tick, o nessuna, per giocatore (design exoframe pesante §2.4). Chiavi deboli e
     * confrontate per identita' ({@code MapMaker.weakKeys}), non {@code WeakHashMap}: {@code Entity.equals} confronta
     * gli id, e in giocatore singolo il giocatore del client e quello del server possono avere lo stesso id.
     */
    private static final Map<Player, Optional<FrameBuild>> LAST_SEEN = new MapMaker().weakKeys().makeMap();

    private SuitSize() {
    }

    /**
     * La corporatura del telaio che il giocatore indossa, letta dal segnaposto del torso nello slot del petto
     * ({@link Placeholders#torsoBuild}): la regola dell'ingombro, uguale sui due lati. Vuoto senza il torso, e se
     * l'inventario non esiste ancora: il costruttore di {@code Entity} chiama {@code getDimensions} (e su 1.20.1
     * l'altezza degli occhi) prima che {@code Player} abbia creato l'inventario.
     */
    public static Optional<FrameBuild> build(Player player) {
        if (player.getInventory() == null) {
            return Optional.empty();
        }
        return Placeholders.torsoBuild(player.getItemBySlot(EquipmentSlot.CHEST));
    }

    /** True se il giocatore ha un segnaposto del torso nello slot del petto, di una corporatura qualunque. */
    public static boolean wearsSuit(Player player) {
        return build(player).isPresent();
    }

    /**
     * Ingombro per la posa: quello vanilla largo {@link FrameBuild#width()} e alto {@link FrameBuild#heightScale()}
     * volte per chi indossa la tuta, con i numeri della sua corporatura, altrimenti quello vanilla. Le dimensioni fisse
     * (sonno, morte) {@code scale} le restituisce invariate; su 1.21.1 scala anche occhi, targhetta del nome e punto di
     * seduta, che stanno nelle dimensioni.
     */
    public static EntityDimensions dimensions(Player player, Pose pose, EntityDimensions vanilla) {
        Optional<FrameBuild> build = build(player);
        if (build.isEmpty()) {
            return vanilla;
        }
        return vanilla.scale(build.get().width() / VANILLA_WIDTH, build.get().heightScale());
    }

    /**
     * Solo 1.20.1 (su 1.21.1 gli occhi stanno nelle dimensioni): altezza degli occhi per la posa,
     * {@link FrameBuild#heightScale()} volte quella vanilla per chi indossa la tuta, con il fattore della sua
     * corporatura. Sonno e morte restano vanilla, come le loro dimensioni fisse.
     */
    public static float eyeHeight(Player player, Pose pose, float vanilla) {
        if (pose == Pose.SLEEPING || pose == Pose.DYING) {
            return vanilla;
        }
        Optional<FrameBuild> build = build(player);
        return build.isPresent() ? vanilla * build.get().heightScale() : vanilla;
    }

    /**
     * A ogni tick di ogni giocatore, sui due lati ({@code TickEvent.PLAYER_PRE}): confronta la corporatura che il
     * giocatore indossa (o nessuna) con l'ultima vista e, se e' cambiata, ricalcola le dimensioni (design exoframe
     * pesante §2.4): anche quando una tuta resta ma il torso passa all'altra corporatura, come quando la guardia degli
     * slot rimette quello del record. Non c'e' un evento di cambio dell'equipaggiamento sui due lati e su tutti i
     * loader; il confronto con l'ultimo valore, invece che con il riquadro atteso, non litiga con altre mod che
     * cambiano la grandezza. Per il solo giocatore locale passa anche "indossa la tuta" al gradino
     * ({@code FrameAttributes.localStep}: su 1.20.1 il passo e' un campo del client).
     */
    public static void tick(Player player) {
        Optional<FrameBuild> now = build(player);
        Optional<FrameBuild> before = LAST_SEEN.put(player, now);
        if (before == null ? now.isPresent() : !before.equals(now)) {
            player.refreshDimensions();
        }
        if (player.isLocalPlayer()) {
            Compat.attributes().localStep(player, now.isPresent());
        }
    }

    /** Il riquadro di oggi in piedi ({@link #WIDTH} x 1,8 * {@link #HEIGHT_SCALE}) con i piedi in {@code feet}. */
    public static AABB standingBox(Vec3 feet) {
        return standingBox(FrameBuild.STANDARD, feet);
    }

    /**
     * Il riquadro in piedi della corporatura ({@link FrameBuild#width()} x {@link FrameBuild#standingHeight()}) con i
     * piedi in {@code feet}.
     */
    public static AABB standingBox(FrameBuild build, Vec3 feet) {
        double half = build.width() / 2f;
        double height = build.standingHeight();
        return new AABB(feet.x - half, feet.y, feet.z - half, feet.x + half, feet.y + height, feet.z + half);
    }

    /**
     * Riquadro di culling: quello vanilla allargato in orizzontale, per lato, di {@link FrameBuild#cullingMargin()}
     * della sua corporatura per un giocatore che indossa la tuta, e anche di {@link FrameBuild#openingMargin()} finche'
     * puo' essere aperta ({@link SuitMotion#mayBeOpen}, design M4 §23.4); altrimenti quello vanilla. Lo chiama il mixin
     * client su {@code LivingEntity.getBoundingBoxForCulling}, per ogni entita' vivente disegnata.
     */
    public static AABB cullingBox(LivingEntity entity, AABB vanilla) {
        if (entity instanceof Player player) {
            Optional<FrameBuild> build = build(player);
            if (build.isPresent()) {
                float margin = build.get().cullingMargin();
                if (SuitMotion.mayBeOpen(player, build.get())) {
                    margin += build.get().openingMargin();
                }
                return vanilla.inflate(margin, 0, margin);
            }
        }
        return vanilla;
    }
}
