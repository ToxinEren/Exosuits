package com.toxineren.exoframes.compat;

import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.module.ModuleType;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Le ossa dei moduli disegnati sulla tuta, nelle due geometrie a parte {@code geo/exoframe_modules.geo.json} e
 * {@code geo/exoframe_heavy_modules.geo.json} (design moduli §15.1): e' l'unico posto in cui il codice ne costruisce i
 * nomi, e i test li confrontano con i file. Codice comune senza dipendenze client.
 * <p>
 * Ogni geometria ha le sei ossa di primo livello della tuta ({@link SuitBones#TOP_LEVEL}), vuote, con lo stesso perno.
 * Sotto ciascuna sta un osso {@code module<Modulo>} per ogni modulo di quella parte, con il lato per quelli che vanno
 * sulle braccia e sulle gambe; e sotto di lui un osso per ogni parte che si muove o che si accende da sola.
 */
public final class ModuleBones {
    /** Che parte di un modulo e' un osso. */
    public enum Part {
        /** Il modulo, con le sue spie: il padre delle altre parti. Quello del visore non ha cubi. */
        BODY,
        /** La fiamma sotto un ugello del jetpack. */
        FLAME,
        /** Il martello dell'onda d'urto. */
        RAM,
        /** Il visore notturno, integrato nell'elmo, con la lente: si vede solo acceso. */
        VISOR,
        /** La lama, a riposo dentro la custodia; nel pesante il segmento che esce da lei. */
        EDGE,
        /** Nel pesante, il segmento della lama che esce dal primo. */
        SECOND_EDGE,
        /** La ruota dentata di un servomotore. */
        WHEEL
    }

    /**
     * Un osso: il suo nome, quello del padre, il modulo che disegna, lo slot del pezzo su cui sta e che parte ne e'.
     */
    public record Bone(String name, String parent, ModuleType module, PieceSlot slot, Part part) {
    }

    private static final List<Bone> STANDARD = bones(false);
    private static final List<Bone> HEAVY = bones(true);

    private ModuleBones() {
    }

    /** Le ossa dei moduli nella geometria della corporatura, ogni padre prima dei suoi figli. */
    public static List<Bone> of(FrameBuild build) {
        return switch (Objects.requireNonNull(build, "build must not be null")) {
            case STANDARD -> STANDARD;
            case HEAVY -> HEAVY;
        };
    }

    /** La lama del pesante ha due segmenti, perche' la sua corsa e' piu' lunga della custodia. */
    private static List<Bone> bones(boolean twoEdges) {
        List<Bone> bones = new ArrayList<>();
        Bone jetpack = body(bones, "moduleJetpack", SuitBones.ARMOR_BODY, ModuleType.JETPACK, PieceSlot.TORSO);
        part(bones, jetpack, "_flameRight", Part.FLAME);
        part(bones, jetpack, "_flameLeft", Part.FLAME);
        Bone visor = body(bones, "moduleNightVision", SuitBones.ARMOR_HEAD, ModuleType.NIGHT_VISION, PieceSlot.HELMET);
        part(bones, visor, "_visor", Part.VISOR);
        for (boolean right : new boolean[] {true, false}) {
            String side = right ? "Right" : "Left";
            String arm = right ? SuitBones.ARMOR_RIGHT_ARM : SuitBones.ARMOR_LEFT_ARM;
            String leg = right ? SuitBones.ARMOR_RIGHT_LEG : SuitBones.ARMOR_LEFT_LEG;
            PieceSlot legSlot = right ? PieceSlot.RIGHT_LEG : PieceSlot.LEFT_LEG;
            Bone blade = body(bones, "moduleBlade" + side, arm, ModuleType.HYDRAULIC_BLADE,
                    right ? PieceSlot.RIGHT_ARM : PieceSlot.LEFT_ARM);
            Bone edge = part(bones, blade, "_edge", Part.EDGE);
            if (twoEdges) {
                part(bones, blade, edge.name(), "_edge2", Part.SECOND_EDGE);
            }
            Bone shockwave = body(bones, "moduleShockwave" + side, leg, ModuleType.SHOCKWAVE, legSlot);
            part(bones, shockwave, "_ram", Part.RAM);
            Bone servos = body(bones, "moduleServos" + side, leg, ModuleType.SERVOS, legSlot);
            part(bones, servos, "_wheel", Part.WHEEL);
        }
        return List.copyOf(bones);
    }

    private static Bone body(List<Bone> bones, String name, String parent, ModuleType module, PieceSlot slot) {
        Bone bone = new Bone(name, parent, module, slot, Part.BODY);
        bones.add(bone);
        return bone;
    }

    private static Bone part(List<Bone> bones, Bone body, String suffix, Part part) {
        return part(bones, body, body.name(), suffix, part);
    }

    private static Bone part(List<Bone> bones, Bone body, String parent, String suffix, Part part) {
        Bone bone = new Bone(body.name() + suffix, parent, body.module(), body.slot(), part);
        bones.add(bone);
        return bone;
    }
}
