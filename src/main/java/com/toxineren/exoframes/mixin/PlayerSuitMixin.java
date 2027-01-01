package com.toxineren.exoframes.mixin;

import com.toxineren.exoframes.frame.HydraulicBlade;
import com.toxineren.exoframes.frame.SuitDamage;
import com.toxineren.exoframes.frame.SuitMovement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Usura e acqua di chi indossa la tuta (design, par. 12.2), e il colpo della lama idraulica andato a segno (design
 * moduli §5.6, §11): nessun evento comune alle quattro varianti copre il punto in cui il gioco consuma l'armatura
 * (l'importo dopo difficolta', scudo e finestra di invulnerabilita'), dice che un attacco e' andato a segno, ne' toglie
 * a un giocatore galleggiamento, corrente e nuoto. Elencato nella sezione {@code mixins} (comune ai due lati) delle due
 * configurazioni, senza direttive: le firme sono le stesse sulle quattro varianti. Senza stato e senza logica: ogni
 * aggancio e' una chiamata a {@link SuitDamage}, a {@link SuitMovement} o, per un {@code ServerPlayer}, a
 * {@link HydraulicBlade}.
 * <p>
 * Bersagli verificati con javap sui jar di 1.20.1 e 1.21.1, vanilla e con le patch di Forge e NeoForge:
 * {@code Player} ridefinisce {@code hurtArmor}, {@code isAffectedByFluids}, {@code isPushedByFluid} e
 * {@code updateSwimming} con la stessa firma ovunque; nei jar diventano {@code method_6105}, {@code method_29920},
 * {@code method_5675}, {@code method_5790} su Fabric, {@code m_6472_}, {@code m_6129_}, {@code m_6063_},
 * {@code m_5844_} su Forge, e restano i nomi Mojang su NeoForge. {@code attack} ({@code method_7324} e
 * {@code m_5706_}), che gira anche sul client, chiama {@code setLastHurtMob} ({@code method_6114} e {@code m_21335_})
 * una volta sola, e solo se {@code hurt} sul bersaglio e' riuscito.
 */
@Mixin(Player.class)
abstract class PlayerSuitMixin {
    @Inject(method = "hurtArmor(Lnet/minecraft/world/damagesource/DamageSource;F)V", at = @At("HEAD"))
    private void exoframes$wearPieces(DamageSource source, float amount, CallbackInfo ci) {
        SuitDamage.onArmorHurt((Player) (Object) this, source, amount);
    }

    @Inject(method = "isAffectedByFluids()Z", at = @At("RETURN"), cancellable = true)
    private void exoframes$fluidMovement(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(SuitMovement.affectedByFluids((Player) (Object) this, cir.getReturnValueZ()));
    }

    @Inject(method = "isPushedByFluid()Z", at = @At("RETURN"), cancellable = true)
    private void exoframes$fluidPush(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(SuitMovement.pushedByFluid((Player) (Object) this, cir.getReturnValueZ()));
    }

    @Inject(method = "updateSwimming()V", at = @At("TAIL"))
    private void exoframes$noSwimming(CallbackInfo ci) {
        SuitMovement.afterUpdateSwimming((Player) (Object) this);
    }

    @Inject(method = "attack(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setLastHurtMob(Lnet/minecraft/world/entity/Entity;)V"))
    private void exoframes$bladeLanded(Entity target, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer attacker) {
            HydraulicBlade.landed(attacker, target);
        }
    }
}
