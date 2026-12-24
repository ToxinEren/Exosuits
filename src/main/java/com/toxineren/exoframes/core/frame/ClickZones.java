package com.toxineren.exoframes.core.frame;

import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.List;
import java.util.stream.Stream;

/**
 * Le zone di un clic su un telaio piazzato (design §5.4), aritmetica pura: in che fascia d'altezza cade e da che lato
 * del telaio. I lati sono quelli del telaio: con yaw 0 guarda a sud (+Z) e ha la destra verso -X, come un giocatore
 * vanilla. L'altezza si misura dai piedi, con i confini della corporatura ({@link FrameBuild}, design exoframe pesante
 * §12.6): le gambe sotto 1,1 nel telaio di oggi e sotto 2,1 nel pesante, la testa da 2,2 e da 4,2 in su, il busto e le
 * braccia in mezzo; nella fascia di mezzo un braccio se il clic e' a piu' di {@value #ARM_OFFSET} dal centro verso il
 * suo lato, altrimenti il busto, e nel pesante, dopo il busto e le braccia, l'elmo. Un clic esattamente sul centro (0)
 * conta come lato sinistro.
 */
public final class ClickZones {
    /** Distanza laterale dal centro oltre la quale, nella fascia di mezzo, il clic e' su un braccio. */
    public static final double ARM_OFFSET = 0.25;

    private ClickZones() {
    }

    /**
     * Quanto il punto (relativo ai piedi del telaio) sta a destra del centro, sull'asse destro del telaio con yaw
     * {@code yawDegrees}: (-cos yaw, 0, -sin yaw), come per un giocatore che guarda verso (-sin yaw, 0, cos yaw).
     * Positivo a destra, negativo a sinistra.
     */
    public static double rightOf(float yawDegrees, double x, double z) {
        double yaw = Math.toRadians(yawDegrees);
        return -x * Math.cos(yaw) - z * Math.sin(yaw);
    }

    /** Vero se il clic con questa distanza dal centro ({@link #rightOf}) e' sul lato destro del telaio. */
    public static boolean onRightSide(double right) {
        return right > 0;
    }

    /**
     * Le posizioni della fascia d'altezza del clic su un telaio della corporatura data, la parte cliccata per prima e
     * poi le altre dalla piu' vicina: testa sola; le due gambe dal lato cliccato; nella fascia di mezzo il braccio del
     * lato, il busto e l'altro braccio se il clic e' oltre {@link #ARM_OFFSET}, altrimenti il busto e poi le braccia
     * dal lato cliccato, e in fondo cio' che la corporatura vi aggiunge ({@link FrameBuild#middleTail()}).
     */
    public static List<PieceSlot> bandNearestFirst(FrameBuild build, double height, double right) {
        boolean rightSide = onRightSide(right);
        if (height >= build.headBottom()) {
            return List.of(PieceSlot.HELMET);
        }
        if (height < build.legsTop()) {
            return rightSide ? List.of(PieceSlot.RIGHT_LEG, PieceSlot.LEFT_LEG)
                    : List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG);
        }
        PieceSlot near = rightSide ? PieceSlot.RIGHT_ARM : PieceSlot.LEFT_ARM;
        PieceSlot far = rightSide ? PieceSlot.LEFT_ARM : PieceSlot.RIGHT_ARM;
        List<PieceSlot> middle = Math.abs(right) > ARM_OFFSET ? List.of(near, PieceSlot.TORSO, far)
                : List.of(PieceSlot.TORSO, near, far);
        return Stream.concat(middle.stream(), build.middleTail().stream()).toList();
    }
}
