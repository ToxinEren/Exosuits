package com.toxineren.exoframes.mixin.client;

import com.toxineren.exoframes.client.SuitFov;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Visuale di chi indossa una tuta (design exoframe pesante §12.7): nel pesante la lentezza della tuta non la stringe.
 * Elencato nella sezione {@code client} delle due configurazioni comuni, senza direttive: la firma e' la stessa sulle
 * quattro varianti. Senza stato e senza logica: l'aggancio e' una chiamata a {@link SuitFov#onSpeedApplied}.
 * <p>
 * Bersaglio verificato con javap sui jar di 1.20.1 e 1.21.1, vanilla e con le patch di Forge e NeoForge: il metodo
 * pubblico {@code AbstractClientPlayer.getFieldOfViewModifier()} tiene il valore nel suo primo float, e ce lo mette per
 * la terza volta quando l'ha appena moltiplicato per (velocita' / velocita' di cammino + 1) / 2; prima ci sono il punto
 * di partenza e il volo, dopo l'arco, il cannocchiale, l'opzione del gioco e l'evento dei loader. Nei jar diventa
 * {@code method_3118} su Fabric, {@code m_108565_} su Forge, e resta il nome Mojang su NeoForge.
 */
@Mixin(AbstractClientPlayer.class)
abstract class AbstractClientPlayerFovMixin {
    @ModifyVariable(method = "getFieldOfViewModifier()F", at = @At(value = "STORE", ordinal = 2), ordinal = 0)
    private float exoframes$suitView(float modifier) {
        return SuitFov.onSpeedApplied((AbstractClientPlayer) (Object) this, modifier);
    }
}
