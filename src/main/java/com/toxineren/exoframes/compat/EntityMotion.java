package com.toxineren.exoframes.compat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Lo scivolamento con cui un client porta un'entita' dove il server dice che sta. Il gioco lo comincia con
 * {@code lerpTo}, che su 1.20.1 ha un parametro in piu'. Quello della testa no: {@code LivingEntity.lerpHeadTo} e'
 * uguale sulle due versioni e si chiama direttamente.
 */
public interface EntityMotion {
    /**
     * Da qui l'entita' scivola verso quel posto e quella direzione in {@code steps} tick, al posto dello scivolamento
     * in corso. Non la sposta adesso: a ogni suo tick ne fa un passo il client che la guarda; al server, e al client
     * per il proprio giocatore, non serve e non fa nulla.
     */
    void slideTo(LivingEntity entity, Vec3 feet, float yaw, float pitch, int steps);
}
