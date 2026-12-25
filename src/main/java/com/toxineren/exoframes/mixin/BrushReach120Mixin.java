package com.toxineren.exoframes.mixin;

import com.toxineren.exoframes.frame.SuitReach;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BrushItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Il raggio del pennello su 1.20.1 (design exoframe pesante §14.15): e' lungo 5,0 qualunque cosa si indossi, e con il
 * pesante arriva lontano come la mira. Elencato solo nella sezione {@code mixins} di
 * {@code resources-mc1.20.1/redstone_exoframes.mixins.json}, quindi sui due lati, e compilato solo nelle varianti
 * 1.20.1 ({@code build.gradle.kts} lo esclude dalle altre, dove il pennello legge gli attributi della portata). Senza
 * stato e senza logica: l'aggancio e' una chiamata a {@link SuitReach#blockRange}.
 * <p>
 * Bersaglio verificato con javap sui jar di 1.20.1, vanilla e con le patch di Forge: {@code calculateHitResult}, che
 * decide se si comincia a spazzolare e se si continua, passa un campo statico della classe, 5,0, come terzo argomento
 * di {@code ProjectileUtil.getHitResultOnViewVector}; e' la sola chiamata a quel metodo. Nei jar i due metodi
 * diventano {@code method_49999} e {@code method_49998} su Fabric, {@code m_280200_} e {@code m_278180_} su Forge.
 * {@code @ModifyArg} e non {@code @ModifyExpressionValue}, che Forge 1.20.1 non porta con se'.
 */
@Mixin(BrushItem.class)
abstract class BrushReach120Mixin {
    @ModifyArg(
            method = "calculateHitResult(Lnet/minecraft/world/entity/LivingEntity;)"
                    + "Lnet/minecraft/world/phys/HitResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;"
                    + "getHitResultOnViewVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;D)"
                    + "Lnet/minecraft/world/phys/HitResult;"),
            index = 2)
    private double exoframes$brushRange(Entity entity, Predicate<Entity> filter, double vanilla) {
        return SuitReach.blockRange(entity, vanilla);
    }
}
