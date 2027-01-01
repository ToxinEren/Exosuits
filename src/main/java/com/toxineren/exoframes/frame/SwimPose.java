package com.toxineren.exoframes.frame;

/**
 * Chi nuota si puo' raddrizzare di colpo (design M4 §23.8): il gioco tiene quanto un corpo e' disteso in due campi
 * privati di {@code LivingEntity}, e da solo li fa calare in mezzo secondo. Sul client la realizza ogni entita' viva,
 * con il mixin {@code mixin/client/LivingEntityCullingMixin}; su un server dedicato nessuna.
 */
public interface SwimPose {
    /** Il corpo e' dritto da subito, adesso e al tick prima, perche' il disegno sta fra i due. */
    void exoframes$straighten();
}
