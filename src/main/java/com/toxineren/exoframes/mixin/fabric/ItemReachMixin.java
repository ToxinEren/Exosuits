package com.toxineren.exoframes.mixin.fabric;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.toxineren.exoframes.frame.SuitReach;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Il raggio degli oggetti che non usano il blocco mirato e ne rifanno uno loro dagli occhi, su Fabric 1.20.1 (design
 * exoframe pesante §14.15): secchi, barche, ninfee e uova di rana, bottiglie, uova generatrici sull'acqua, occhi di
 * ender. Li' e' lungo 5,0 qualunque cosa si indossi; con il pesante arriva lontano come la mira. Elencato nella sezione
 * {@code mixins} della configurazione dei mixin solo di Fabric ({@code redstone_exoframes.fabric.mixins.json}) di
 * 1.20.1, quindi sui due lati, server dedicato compreso: il raggio lo fanno il client e il server, ciascuno il suo.
 * Compilato solo in quella variante: {@code build.gradle.kts} lo toglie dalle altre tre, dove quel raggio segue gli
 * attributi della portata. Senza stato e senza logica: l'aggancio e' una chiamata a {@link SuitReach#blockRange}.
 * <p>
 * Bersaglio verificato con javap sui jar di 1.20.1 con i nomi Mojang e intermediary:
 * {@code Item.getPlayerPOVHitResult}, statico e solo in quella classe, che nel jar diventa
 * {@code class_1792.method_7872}. La costante 5,0 ci compare quattro volte: una finisce in una variabile che nessuno
 * legge, le altre tre moltiplicano x, y e z. {@code require = 4} le vuole tutte: un aggancio che ne prendesse solo
 * alcune piegherebbe il raggio, in silenzio.
 * <p>
 * {@code @ModifyExpressionValue} e la priorita' 1500 sono quelli di {@code GameRendererReachMixin}, per la stessa
 * ragione (design exoframe pesante §11; docs/compat.md, "Limiti noti e rinvii"): accanto al {@code @ModifyConstant}
 * di un'altra mod sulla stessa costante i due agganci si concatenano e il nostro passa per ultimo, quindi chi indossa
 * il pesante tiene la sua portata, e senza il pesante resta quella dell'altra mod.
 */
@Mixin(value = Item.class, priority = 1500)
abstract class ItemReachMixin {
    @ModifyExpressionValue(
            method = "getPlayerPOVHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;"
                    + "Lnet/minecraft/world/level/ClipContext$Fluid;)Lnet/minecraft/world/phys/BlockHitResult;",
            at = @At(value = "CONSTANT", args = "doubleValue=5.0"), require = 4)
    private static double exoframes$itemRange(double vanilla, Level level, Player player, ClipContext.Fluid fluid) {
        return SuitReach.blockRange(player, vanilla);
    }
}
