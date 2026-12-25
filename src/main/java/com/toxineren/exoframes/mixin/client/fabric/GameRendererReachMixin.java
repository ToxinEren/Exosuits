package com.toxineren.exoframes.mixin.client.fabric;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.toxineren.exoframes.client.HeavyReach;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * La mira di chi indossa il pesante su Fabric 1.20.1 (design exoframe pesante §3.4): li' la portata non ha attributi,
 * la mira del client e' fissa ({@code MultiPlayerGameMode.getPickRange()} sui blocchi, 3 sulle entita' dentro
 * {@code pick}) e il server rifiuta in silenzio i blocchi oltre le sue due regole. Elencato nella sezione
 * {@code client} della configurazione dei mixin solo di Fabric ({@code redstone_exoframes.fabric.mixins.json}) di
 * 1.20.1, e compilato solo in quella variante: {@code build.gradle.kts} lo toglie dalle altre tre, dove la mira legge
 * gli attributi della portata. Senza stato e senza logica: ogni aggancio e' una chiamata a {@link HeavyReach}. Gli
 * oggetti che non usano il blocco mirato e rifanno un raggio loro li porta alla stessa distanza
 * {@code mixin/fabric/ItemReachMixin}, nella sezione comune ai due lati della stessa configurazione (design exoframe
 * pesante §14.15).
 * <p>
 * Bersaglio verificato con javap sui jar del client 1.20.1 con i nomi Mojang e intermediary (design exoframe pesante
 * §10.2): {@code GameRenderer.pick(F)V}, l'unico {@code pick} della classe, che nel jar diventa
 * {@code class_757.method_3190(F)V}. Il primo double locale viene da {@code getPickRange()} (la portata sui blocchi);
 * la costante 9,0 e' l'unica del metodo (il quadrato della portata sulle entita', usato solo fuori dalla creativa);
 * la coda, dopo che il gioco ha deciso il colpo della mira, e' il posto degli scarti.
 * <p>
 * Accanto ad altre mod che cambiano gli stessi due numeri (design exoframe pesante §11; docs/compat.md, "Limiti noti e
 * rinvii"). Sulla costante l'aggancio e' {@code @ModifyExpressionValue}, che si concatena con quelli delle altre:
 * {@code @ModifyConstant} e' esclusivo, fra due mod sulla stessa costante una perde, e se a perdere e' la nostra il
 * client non si avvia ({@code defaultRequire} 1). La priorita' 1500, sopra quella predefinita di 1000, fa passare i
 * nostri agganci per ultimi, dopo un {@code @ModifyConstant}, un {@code @ModifyVariable} o una coda di un'altra mod:
 * chi indossa il pesante tiene la sua portata, e senza il pesante resta quella dell'altra mod. Solo un altro
 * {@code @ModifyExpressionValue} sulla costante, con la priorita' predefinita, passa dopo il nostro. L'annotazione
 * viene con Fabric Loader dalla 0.15; la mod chiede almeno la 0.16.
 */
@Mixin(value = GameRenderer.class, priority = 1500)
abstract class GameRendererReachMixin {
    @ModifyVariable(method = "pick(F)V", at = @At(value = "STORE", ordinal = 0), ordinal = 0)
    private double exoframes$blockRange(double vanilla) {
        return HeavyReach.onBlockRange(vanilla);
    }

    @ModifyExpressionValue(method = "pick(F)V", at = @At(value = "CONSTANT", args = "doubleValue=9.0"))
    private double exoframes$entityRangeSqr(double vanilla) {
        return HeavyReach.onEntityRangeSqr(vanilla);
    }

    @Inject(method = "pick(F)V", at = @At("TAIL"))
    private void exoframes$afterPick(float partialTick, CallbackInfo ci) {
        HeavyReach.onPicked();
    }
}
