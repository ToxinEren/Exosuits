package com.toxineren.exoframes.mixin.client;

import com.toxineren.exoframes.client.SuitCamera;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Distanza della telecamera in terza persona su 1.21.1 (design exoframe pesante §14.8): nel pesante sta piu' lontana.
 * Elencato solo nella sezione {@code client} di {@code resources-mc1.21.1/redstone_exoframes.mixins.json}, e compilato
 * solo nelle varianti 1.21.1 ({@code build.gradle.kts} lo esclude dalle altre, dove la distanza e' un {@code double}).
 * Senza stato e senza logica: l'aggancio e' una chiamata a {@link SuitCamera#onDistance}.
 * <p>
 * Bersaglio verificato con javap sui jar di 1.21.1, vanilla e con le patch di NeoForge: {@code Camera.setup} mette da
 * parte l'entita' seguita prima di ogni conto e, solo in terza persona, passa la distanza, 4 blocchi per la scala
 * dell'entita', a {@code getMaxZoom}, che la accorcia contro i blocchi; e' la sola chiamata a quel metodo. Su NeoForge
 * fra i 4 blocchi e la scala c'e' il suo evento, {@code CalculateDetachedCameraDistanceEvent}. Nei jar i due metodi
 * diventano {@code method_19321} e {@code method_19318} su Fabric, e restano i nomi Mojang su NeoForge. Senza
 * {@code index}: l'argomento e' uno solo e Mixin lo trova dal tipo, anche quando un'altra mod ha sostituito quella
 * chiamata.
 */
@Mixin(Camera.class)
abstract class CameraDistance121Mixin {
    @ModifyArg(
            method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"))
    private float exoframes$cameraDistance(float distance) {
        return (float) SuitCamera.onDistance(((Camera) (Object) this).getEntity(), distance);
    }
}
