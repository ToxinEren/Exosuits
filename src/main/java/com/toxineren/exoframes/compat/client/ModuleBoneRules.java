package com.toxineren.exoframes.compat.client;

import com.toxineren.exoframes.compat.ModuleBones;
import com.toxineren.exoframes.compat.ModuleBones.Bone;
import com.toxineren.exoframes.compat.ModuleBones.Part;
import com.toxineren.exoframes.compat.client.SuitView.PieceView;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Le decisioni del renderer dei moduli sulle ossa di {@link ModuleBones}, in Java puro (nessun tipo di Minecraft o di
 * GeckoLib), cosi' i test le provano senza il gioco; {@code ModuleRendererImpl} le applica e non ne tiene copie.
 * <p>
 * Si vedono le ossa dei moduli montati sul loro pezzo, con ogni parte a riposo: lama dentro, nessuna fiamma. Il visore
 * notturno e' integrato nell'elmo, e si vede solo mentre e' acceso. Le spie sono accese quando quel modulo funziona;
 * la lente e le fiamme, che si vedono solo in uso, sempre (design moduli §15.5). Il modulo si scurisce con il suo pezzo
 * ({@link #wear}), ma non nelle luci.
 */
public final class ModuleBoneRules {
    /**
     * Quanto resta del colore di un pezzo, per stato visivo, nelle due corporature (design moduli §15.5): la luminanza
     * media dei pezzi in quello stato, pesata con l'area delle facce, rispetto a quella dei pezzi integri. Un test li
     * ricalcola dagli atlanti.
     */
    private static final float[] STANDARD_WEAR = {1f, 0.77f, 0.56f, 0.31f};
    private static final float[] HEAVY_WEAR = {1f, 0.80f, 0.59f, 0.45f};

    private ModuleBoneRules() {
    }

    /**
     * True se l'osso si vede nella vista data: il suo modulo e' montato sul suo pezzo e, a riposo, non e' una fiamma;
     * il visore solo se e' acceso, e quindi funziona. Con {@code arm}, il disegno di un braccio solo in prima persona,
     * solo i moduli di quel braccio; null vuol dire la tuta intera.
     */
    public static boolean visible(Bone bone, SuitView view, PieceSlot arm) {
        if (arm != null && bone.slot() != arm) {
            return false;
        }
        return switch (bone.part()) {
            case FLAME -> false;
            case VISOR -> view.visorOn() && works(bone, view);
            case BODY, RAM, EDGE, SECOND_EDGE, WHEEL -> view.modules(bone.slot()).stream()
                    .map(MountedModule::type).anyMatch(bone.module()::equals);
        };
    }

    /**
     * True se la vista ha un modulo da disegnare: almeno un osso che si vede, il modulo o una sua parte, ha dei cubi
     * ({@code hasCubes}, per nome, nella geometria caricata). Un modulo senza cubi non si disegna (design moduli
     * §15.7), e un visore spento nemmeno.
     */
    public static boolean drawsSomething(SuitView view, PieceSlot arm, Predicate<String> hasCubes) {
        return ModuleBones.of(view.build()).stream()
                .anyMatch(bone -> hasCubes.test(bone.name()) && visible(bone, view, arm));
    }

    /**
     * Il colore RGB dell'osso nella passata data: nella prima un grigio, tanto piu' scuro quanto e' rovinato il pezzo;
     * in quella delle luci bianco.
     */
    public static int rgb(Bone bone, SuitView view, boolean lights) {
        PieceView piece = view.pieces().get(bone.slot());
        if (lights || piece == null) {
            return SuitBoneRules.WHITE;
        }
        int level = Math.round(wear(view.build(), piece.state()) * 255);
        return level << 16 | level << 8 | level;
    }

    /**
     * True se le luci dell'osso, che si vede, sono accese nella vista data: una spia quando il suo modulo funziona; la
     * lente e le fiamme sempre, perche' si vedono solo in uso.
     */
    public static boolean lit(Bone bone, SuitView view) {
        return fullColour(bone) || works(bone, view);
    }

    /**
     * True se le luci dell'osso si disegnano a colore pieno da ogni lato: lente e fiamme. Il gioco ombreggia anche la
     * luce piena secondo dove guarda la faccia, e le spie restano cosi', come quelle della tuta.
     */
    public static boolean fullColour(Bone bone) {
        return bone.part() == Part.VISOR || bone.part() == Part.FLAME;
    }

    /** Quanto resta del colore di un modulo montato su un pezzo in quello stato visivo, da 0 (nero) a 1 (integro). */
    public static float wear(FrameBuild build, int state) {
        return switch (Objects.requireNonNull(build, "build must not be null")) {
            case STANDARD -> STANDARD_WEAR[state];
            case HEAVY -> HEAVY_WEAR[state];
        };
    }

    private static boolean works(Bone bone, SuitView view) {
        return view.modules(bone.slot()).contains(new MountedModule(bone.module(), true));
    }
}
