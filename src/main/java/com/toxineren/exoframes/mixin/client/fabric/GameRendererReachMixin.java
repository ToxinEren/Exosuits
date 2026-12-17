package com.toxineren.exoframes.mixin.client.fabric;

import com.toxineren.exoframes.client.HeavyReach;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * La mira di chi indossa il pesante su Fabric 1.20.1 (design exoframe pesante §3.4): li' la portata non ha attributi,
 * la mira del client e' fissa ({@code MultiPlayerGameMode.getPickRange()} sui blocchi, 3 sulle entita' dentro
 * {@code pick}) e il server rifiuta in silenzio i blocchi oltre le sue due regole. Elencato nella sezione
 * {@code client} della configurazione dei mixin solo di Fabric ({@code redstone_exoframes.fabric.mixins.json}) di
 * 1.20.1, e compilato solo in quella variante: {@code build.gradle.kts} lo toglie dalle altre tre, dove la mira legge
 * gli attributi della portata. Senza stato e senza logica: ogni aggancio e' una chiamata a {@link HeavyReach}.
 * <p>
 * Bersaglio verificato con javap sui jar del client 1.20.1 con i nomi Mojang e intermediary (design exoframe pesante
 * §10.2): {@code GameRenderer.pick(F)V}, l'unico {@code pick} della classe, che nel jar diventa
 * {@code class_757.method_3190(F)V}. Il primo double locale viene da {@code getPickRange()} (la portata sui blocchi);
 * la costante 9,0 e' l'unica del metodo (il quadrato della portata sulle entita', usato solo fuori dalla creativa);
 * la coda, dopo che il gioco ha deciso il colpo della mira, e' il posto degli scarti.
 */
@Mixin(GameRenderer.class)
abstract class GameRendererReachMixin {
    @ModifyVariable(method = "pick(F)V", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private double exoframes$blockRange(double vanilla) {
        return HeavyReach.onBlockRange(vanilla);
    }

    @ModifyConstant(method = "pick(F)V", constant = @Constant(doubleValue = 9.0))
    private double exoframes$entityRangeSqr(double vanilla) {
        return HeavyReach.onEntityRangeSqr(vanilla);
    }

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void exoframes$afterPick(float partialTick, CallbackInfo ci) {
        HeavyReach.onPicked();
    }
}
