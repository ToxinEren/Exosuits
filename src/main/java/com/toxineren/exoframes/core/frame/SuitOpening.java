package com.toxineren.exoframes.core.frame;

import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.OptionalInt;
import java.util.Set;

/**
 * La tuta che si apre e si richiude addosso a chi e' appena entrato (design M4 §23.4): dove stanno l'elmo e le braccia
 * di una corporatura a un certo tick dall'ingresso ({@link EntryClock#since}). La tuta compare chiusa, a
 * {@link #FULLY_OPEN} e' tutta aperta e a {@link #TICKS} e' di nuovo chiusa. Prima, dopo e per chi non e' entrato
 * ({@code since} e' infinito) la posa e' {@link Pose#REST}.
 * <p>
 * I numeri sono quelli del movimento scelto dal proprietario (design M4 §23.9), e nessun altro: stanno qui e in
 * {@code tools/art/designs/suit_opening.json}, da cui li legge il disegnatore dei riferimenti, e un test confronta i
 * due. Quali ossa si muovono e come lo dice {@code compat/client/OpeningBones}.
 */
public final class SuitOpening {
    /** Quanti tick dura, dalla tuta chiusa alla tuta chiusa. */
    public static final float TICKS = 12f;

    /** Il tick in cui tutto e' aperto al massimo, nelle due corporature. */
    public static final float FULLY_OPEN = 5f;

    /** L'asse da spalla a spalla attorno a cui va indietro l'elmo del pesante: l'altezza, in pixel della tuta. */
    public static final float HINGE_Y = 26.5f;
    /** Lo stesso asse: quanto sta dietro il centro della tuta, in pixel. */
    public static final float HINGE_Z = 1f;

    /** Nel telaio di oggi l'elmo sale soltanto, e il braccio intero entrerebbe nel busto: si aprono le sole piastre. */
    private static final Movement STANDARD = new Movement(new Channel(2f, 0f, 3f, 8f, 12f, true), Channel.STILL,
            new Channel(2.5f, 0f, 2f, 8f, 10f, true), new Channel(12f, 2f, 4f, 5f, 8f, false), false);

    /** Nel pesante l'elmo si inclina soltanto, e si apre il braccio intero: sarebbero le sole piastre a toccare. */
    private static final Movement HEAVY = new Movement(Channel.STILL, new Channel(25f, 0f, 4f, 7f, 12f, true),
            new Channel(1f, 0f, 2f, 9f, 11f, true), new Channel(15f, 1f, 5f, 5f, 9f, false), true);

    private SuitOpening() {
    }

    /**
     * Quanto e' aperta la tuta: elmo su (pixel della tuta), elmo indietro (gradi), braccia in fuori (pixel), braccia
     * girate (gradi). Nessun numero e' negativo.
     */
    public record Pose(float helmetUpPx, float helmetBackDeg, float armsOutPx, float armsTurnedDeg) {
        /** La tuta chiusa: zeri esatti, anche di segno, perche' a riposo nel disegno non deve cambiare un pixel. */
        public static final Pose REST = new Pose(0f, 0f, 0f, 0f);
    }

    /**
     * La posa a {@code ticks} tick dall'ingresso. E' {@link Pose#REST}, la stessa istanza, fino a 0, da {@link #TICKS}
     * in poi e per un tempo infinito o che non e' un numero.
     */
    public static Pose at(FrameBuild build, float ticks) {
        if (!(ticks > 0f && ticks < TICKS)) { // cosi' anche NaN e' a riposo
            return Pose.REST;
        }
        Movement movement = movement(build);
        return new Pose(movement.helmetUp().at(ticks), movement.helmetBack().at(ticks), movement.armsOut().at(ticks),
                movement.armsTurned().at(ticks));
    }

    /** La posa ferma di chi prova, da 0, chiusa, a 100, tutta aperta: un istante della corsa di apertura. */
    public static Pose still(FrameBuild build, int percent) {
        return at(build, FULLY_OPEN * percent / 100f);
    }

    /** Vero se con le piastre delle braccia si muovono anche i due bracci del telaio; altrimenti restano fermi. */
    public static boolean movesWholeArms(FrameBuild build) {
        return movement(build).wholeArms();
    }

    /**
     * Il tick in cui si chiude l'ultimo pezzo che si muove, con quei pezzi montati: li' cade il colpo di chiusura.
     * L'elmo e' sempre l'ultimo; senza, tocca alle braccia, se ce n'e' uno montato o se in quella corporatura si
     * muovono anche i bracci del telaio. Vuoto se non si muove niente.
     */
    public static OptionalInt closesAt(FrameBuild build, Set<PieceSlot> mounted) {
        Movement movement = movement(build);
        if (mounted.contains(PieceSlot.HELMET)) {
            return OptionalInt.of(lastTick(movement.helmetUp(), movement.helmetBack()));
        }
        if (movement.wholeArms() || mounted.contains(PieceSlot.RIGHT_ARM) || mounted.contains(PieceSlot.LEFT_ARM)) {
            return OptionalInt.of(lastTick(movement.armsOut(), movement.armsTurned()));
        }
        return OptionalInt.empty();
    }

    private static int lastTick(Channel one, Channel other) {
        return (int) Math.max(one.closeTo(), other.closeTo());
    }

    private static Movement movement(FrameBuild build) {
        return switch (build) {
            case STANDARD -> STANDARD;
            case HEAVY -> HEAVY;
        };
    }

    /** Il movimento di una corporatura: i quattro canali della posa, e che cosa si muove con le braccia. */
    private record Movement(Channel helmetUp, Channel helmetBack, Channel armsOut, Channel armsTurned,
            boolean wholeArms) {
    }

    /**
     * Un canale: va da 0 ad {@code amount} fra due tick e ci torna fra altri due. Parte e arriva piano; con
     * {@code snap} il ritorno, l'ultima corsa di quel pezzo, invece accelera fino in fondo, e sbatte.
     */
    private record Channel(float amount, float openFrom, float openTo, float closeFrom, float closeTo, boolean snap) {
        static final Channel STILL = new Channel(0f, 0f, 1f, 0f, 1f, false);

        float at(float ticks) {
            float closing = progress(ticks, closeFrom, closeTo);
            return amount * smooth(progress(ticks, openFrom, openTo))
                    * (1f - (snap ? closing * closing : smooth(closing)));
        }

        private static float progress(float ticks, float from, float to) {
            return Math.max(0f, Math.min(1f, (ticks - from) / (to - from)));
        }

        private static float smooth(float x) {
            return x * x * (3f - 2f * x);
        }
    }
}
