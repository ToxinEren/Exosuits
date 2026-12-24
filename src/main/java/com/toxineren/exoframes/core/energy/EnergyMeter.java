package com.toxineren.exoframes.core.energy;

/** Consuma energia a ogni tick accumulando le frazioni in milliRE (1 RE = 1000 milliRE) senza perdita. */
public final class EnergyMeter {

    private static final int MILLI_PER_RE = 1000;

    private final EnergyRates rates;
    private int carry;

    public EnergyMeter(EnergyRates rates) {
        this.rates = rates;
    }

    /**
     * Applica un tick di consumo; restituisce gli RE effettivamente tolti dalla cella. Il conto e' in {@code long}: con
     * la config al massimo i milliRE di un tick superano un {@code int} (design exoframe pesante §12.4).
     */
    public int tick(EnergyCell cell, Activity activity, int extraMilliRePerTick, double multiplier) {
        long milli = Math.round(
                (rates.perSecond(activity) * (double) MILLI_PER_RE / EnergyRates.TICKS_PER_SECOND
                        + extraMilliRePerTick) * multiplier);
        long total = carry + milli;
        long whole = total / MILLI_PER_RE;
        carry = (int) (total % MILLI_PER_RE);
        return whole > 0 ? cell.drain((int) Math.min(whole, Integer.MAX_VALUE)) : 0;
    }

    /**
     * Tariffe usate da questo contatore. Il costo del salto di un telaio indossato si toglie con
     * {@code FrameRules.jump}, che applica anche il moltiplicatore dei consumi del telaio (torso rotto, corporatura).
     */
    public EnergyRates rates() {
        return rates;
    }

    public int carryMilliRe() {
        return carry;
    }
}
