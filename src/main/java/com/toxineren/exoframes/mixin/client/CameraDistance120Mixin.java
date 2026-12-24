package com.toxineren.exoframes.mixin.client;

import com.toxineren.exoframes.client.SuitCamera;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Distanza della telecamera in terza persona su 1.20.1 (design exoframe pesante §14.8): nel pesante sta piu' lontana.
 * Elencato solo nella sezione {@code client} di {@code resources-mc1.20.1/redstone_exoframes.mixins.json}, e compilato
 * solo nelle varianti 1.20.1 ({@code build.gradle.kts} lo esclude dalle altre, dove la distanza e' un {@code float}).
 * Senza stato e senza logica: l'aggancio e' una chiamata a {@link SuitCamera#onDistance}.
 * <p>
 * Bersaglio verificato con javap sui jar di 1.20.1, vanilla e con le patch di Forge: {@code Camera.setup} mette da
 * parte l'entita' seguita prima di ogni conto e, solo in terza persona, passa la distanza, 4 blocchi, a
 * {@code getMaxZoom}, che la accorcia contro i blocchi; e' la sola chiamata a quel metodo. Nei jar i due metodi
 * diventano {@code method_19321} e {@code method_19318} su Fabric, {@code m_90575_} e {@code m_90566_} su Forge. Senza
 * {@code index}: l'argomento e' uno solo e Mixin lo trova dal tipo, anche quando un'altra mod ha sostituito quella
 * chiamata.
 */
@Mixin(Camera.class)
abstract class CameraDistance120Mixin {
    @ModifyArg(
            method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"))
    private double exoframes$cameraDistance(double distance) {
        return SuitCamera.onDistance(((Camera) (Object) this).getEntity(), distance);
    }
}
