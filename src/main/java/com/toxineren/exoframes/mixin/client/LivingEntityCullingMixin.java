package com.toxineren.exoframes.mixin.client;

import com.toxineren.exoframes.frame.SuitSize;
import com.toxineren.exoframes.frame.SwimPose;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Riquadro di culling di chi indossa la tuta (design, par. 4.8): con la grandezza reale cresce in altezza da solo, ma
 * le braccia della tuta con i pezzi restano fuori ai lati, e un giocatore al bordo dello schermo sparirebbe con le
 * braccia ancora in vista. Senza stato e senza logica: l'aggancio e' una chiamata a {@link SuitSize#cullingBox}.
 * <p>
 * Bersaglio verificato con javap sui jar di 1.20.1 e 1.21.1, vanilla e con le patch di Forge e NeoForge:
 * {@code LivingEntity} ridefinisce {@code getBoundingBoxForCulling()}, {@code Player} no, e
 * {@code EntityRenderer.shouldRender} lo chiama sull'entita' da disegnare.
 * <p>
 * Sullo stesso bersaglio, e sempre solo sul client, da' anche {@link SwimPose} a ogni entita' viva (design M4 §23.8):
 * quanto e' disteso chi nuota sta in {@code swimAmount} e, per il tick prima, in {@code swimAmountO}, che sono privati.
 * Sono i soli campi del gioco che un mixin della mod tocca (javap, gli stessi jar: due {@code float}, scritti solo da
 * {@code updateSwimAmount}, letti solo li' e da {@code getSwimAmount}).
 */
@Mixin(LivingEntity.class)
abstract class LivingEntityCullingMixin implements SwimPose {
    @Shadow
    private float swimAmount;
    @Shadow
    private float swimAmountO;

    @Inject(method = "getBoundingBoxForCulling()Lnet/minecraft/world/phys/AABB;", at = @At("RETURN"),
            cancellable = true)
    private void exoframes$widenSuitCulling(CallbackInfoReturnable<AABB> cir) {
        cir.setReturnValue(SuitSize.cullingBox((LivingEntity) (Object) this, cir.getReturnValue()));
    }

    @Override
    public void exoframes$straighten() {
        swimAmount = 0f;
        swimAmountO = 0f;
    }
}
