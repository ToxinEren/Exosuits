package com.toxineren.exoframes.compat.impl;

import com.toxineren.exoframes.compat.EntityMotion;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Implementazione di {@link EntityMotion}. Il parametro in piu' di {@code lerpTo} su 1.20.1 dice se il movimento viene
 * da un teletrasporto: {@code LivingEntity} non lo guarda.
 */
public final class EntityMotionImpl implements EntityMotion {
    @Override
    public void slideTo(LivingEntity entity, Vec3 feet, float yaw, float pitch, int steps) {
        //? if >=1.21 {
        entity.lerpTo(feet.x, feet.y, feet.z, yaw, pitch, steps);
        //?} else {
        /*entity.lerpTo(feet.x, feet.y, feet.z, yaw, pitch, steps, true);*/
        //?}
    }
}
