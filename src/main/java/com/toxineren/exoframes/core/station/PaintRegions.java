package com.toxineren.exoframes.core.station;

import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.Objects;

/**
 * Quali regioni ha un pezzo, secondo la corporatura del telaio (design M4 §5.9 e §21.3, punto 2). Il primario c'e' in
 * ogni pezzo sui due telai; del secondario decide {@link #hasSecondary}. E' la sola regola: la usano il server, la
 * schermata, i preset e il colore in prova, attraverso {@link PaintPlan} o chiamandola.
 */
public final class PaintRegions {
    private PaintRegions() {
    }

    /**
     * Vero se su quella corporatura il pezzo di quello slot ha una zona del colore secondario, cioe' almeno un cubo
     * nelle ossa {@code _p2} della sua geometria: falso solo per le gambe del telaio di oggi. Una gamba dipinta sul
     * pesante e montata li' tiene il suo secondario: non si vede, nessuna azione lo tocca, e torna a vedersi sul
     * pesante.
     *
     * @throws NullPointerException se la corporatura o lo slot sono null
     */
    public static boolean hasSecondary(FrameBuild build, PieceSlot slot) {
        Objects.requireNonNull(build, "build must not be null");
        Objects.requireNonNull(slot, "slot must not be null");
        boolean leg = slot == PieceSlot.LEFT_LEG || slot == PieceSlot.RIGHT_LEG;
        return !(leg && build == FrameBuild.STANDARD);
    }
}
