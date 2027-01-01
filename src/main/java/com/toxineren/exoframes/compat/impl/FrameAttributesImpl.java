package com.toxineren.exoframes.compat.impl;

import com.toxineren.exoframes.compat.FrameAttributes;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.core.frame.FrameEffects;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
//? if >=1.21 {
import net.minecraft.core.Holder;
//?}
//? if <1.21 {
/*import com.google.common.collect.MapMaker;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;*/
//?}
//? if forge {
/*import net.minecraftforge.common.ForgeMod;
*///?}

/**
 * Implementazione di {@link FrameAttributes}.
 * <p>
 * Ogni modificatore ha un id stabile ({@code redstone_exoframes:frame_*}): cosi' una nuova applicazione trova
 * esattamente quella precedente e i valori non si sommano mai. {@code apply} e' idempotente: legge il modificatore
 * presente e, se importo ({@code ==} sul {@code double}) e operazione sono gli stessi, non lo tocca; solo se uno dei
 * due e' diverso lo toglie, e aggiunge quello nuovo con {@code addTransientModifier} (lo aggiunge anche se mancava).
 * Mai {@code addOrUpdateTransientModifier}, che su 1.21.1 sporca l'attributo anche a valori uguali (confronta i
 * riferimenti), e mai {@code AttributeModifier.equals}, che su 1.20.1 confronta solo l'UUID: ogni attributo sporco
 * parte in un pacchetto al proprietario e a chi lo guarda.
 * I modificatori sono transitori perche' sono derivati dallo stato del telaio, che viene salvato altrove: un
 * modificatore permanente sopravviverebbe al salvataggio dell'entita' anche dopo aver tolto il telaio.
 * <p>
 * Gradino della tuta: su 1.21.1 un quinto modificatore, {@code frame_step}, +0,4 {@code ADD_VALUE} su
 * {@code generic.step_height} (0,6 + 0,4 = 1,0), dentro {@code apply} e {@code clear}; il client lo riceve con gli
 * attributi, e {@code localStep} non fa nulla. Su 1.20.1 il passo e' un campo dell'entita' e il {@code ServerPlayer}
 * ha gia' 1,0: niente quinto modificatore, e {@code localStep} alza il campo del solo giocatore locale mentre indossa.
 * <p>
 * La portata (design exoframe pesante §3.4): {@code frame_block_reach} e {@code frame_entity_reach}, addendi del bonus
 * della corporatura degli effetti, su {@code BLOCK_INTERACTION_RANGE} ed {@code ENTITY_INTERACTION_RANGE} su 1.21.1 e
 * su {@code ForgeMod.BLOCK_REACH} ed {@code ENTITY_REACH} su Forge 1.20.1, dentro {@code apply} e {@code clear}.
 * {@code apply} li mette solo con un bonus diverso da 0 e altrimenti li toglie: il telaio di oggi non ne ha, e i suoi
 * attributi restano quelli di oggi (design exoframe pesante §2.6). Per questo con un bonus 0, e in {@code clear},
 * l'istanza dell'attributo si chiede solo se il modificatore c'e' ({@code setBonus}): chiederla la crea, e su Forge
 * 1.20.1 per il giocatore non la crea nessun altro (Forge legge la portata con {@code getAttributeValue}); un'istanza
 * in piu' andrebbe al client e nel salvataggio del giocatore. Fabric 1.20.1 non ha attributi della portata: li'
 * {@code applyReach} e {@code clearReach} non fanno nulla, {@code reach} e' vuota, e la portata del pesante la portano
 * i mixin, con la regola di {@code frame/SuitReach} (design exoframe pesante §3.4, §14.15).
 * <p>
 * La lama idraulica (design moduli §11): {@code frame_attack_damage}, addendo di
 * {@link FrameEffects#attackDamageBonus()} su {@code ATTACK_DAMAGE}, uguale sulle quattro varianti, con la regola della
 * portata: c'e' solo con un bonus diverso da 0, e una tuta senza lama non crea l'istanza dell'attributo. Il gioco non
 * manda questo attributo al client.
 * <p>
 * Le differenze di versione e di loader sono chiuse in {@code key}, {@code modifier}, {@code same}, {@code setBonus},
 * {@code speedChange}, {@code applyStep}, {@code clearStep}, {@code localStep}, {@code applyReach},
 * {@code clearReach} e {@code reach}: su 1.21.1 l'id del modificatore e' il ResourceLocation stesso;
 * su 1.20.1 e' un UUID derivato dal ResourceLocation con {@code UUID.nameUUIDFromBytes}, quindi uguale a ogni avvio,
 * calcolato una volta sola in un campo statico per ciascuno dei sette modificatori (i due della portata servono solo su
 * Forge).
 */
public final class FrameAttributesImpl implements FrameAttributes {
    private static final ResourceLocation SPEED = Ids.of("frame_speed");
    private static final ResourceLocation KNOCKBACK = Ids.of("frame_knockback");
    private static final ResourceLocation ARMOR = Ids.of("frame_armor");
    private static final ResourceLocation TOUGHNESS = Ids.of("frame_toughness");
    private static final ResourceLocation ATTACK_DAMAGE = Ids.of("frame_attack_damage");
    private static final ResourceLocation STEP = Ids.of("frame_step");
    private static final ResourceLocation BLOCK_REACH = Ids.of("frame_block_reach");
    private static final ResourceLocation ENTITY_REACH = Ids.of("frame_entity_reach");

    /** Quanto il gradino della tuta aggiunge al passo vanilla (0,6) su 1.21.1: 1,0 esatto in {@code double}. */
    private static final double STEP_BONUS = 0.4;

    @Override
    public void apply(LivingEntity e, FrameEffects fx) {
        set(e.getAttribute(Attributes.MOVEMENT_SPEED), SPEED, true, fx.speedMultiplier() - 1.0);
        set(e.getAttribute(Attributes.KNOCKBACK_RESISTANCE), KNOCKBACK, false, fx.knockbackResistance());
        // armorPoints() e non protectionPoints: getArmorValue() tronca l'attributo, 19.995 diventerebbe 19
        set(e.getAttribute(Attributes.ARMOR), ARMOR, false, fx.armorPoints());
        set(e.getAttribute(Attributes.ARMOR_TOUGHNESS), TOUGHNESS, false, fx.toughness());
        setBonus(e, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE, fx.attackDamageBonus());
        applyStep(e);
        applyReach(e, fx);
    }

    @Override
    public void clear(LivingEntity e) {
        remove(e.getAttribute(Attributes.MOVEMENT_SPEED), SPEED);
        remove(e.getAttribute(Attributes.KNOCKBACK_RESISTANCE), KNOCKBACK);
        remove(e.getAttribute(Attributes.ARMOR), ARMOR);
        remove(e.getAttribute(Attributes.ARMOR_TOUGHNESS), TOUGHNESS);
        setBonus(e, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE, 0.0);
        clearStep(e);
        clearReach(e);
    }

    @Override
    public void localStep(Player player, boolean wearing) {
        //? if <1.21 {
        /*if (!player.isLocalPlayer()) {
            return; // mai su un ServerPlayer, che ha gia' passo 1,0 dal costruttore
        }
        if (wearing) {
            if (player.maxUpStep() < SUIT_STEP) {
                player.setMaxUpStep(SUIT_STEP);
                RAISED.add(player);
            }
        } else if (RAISED.remove(player) && player.maxUpStep() == SUIT_STEP) {
            // solo il passo alzato dalla mod e ancora com'era: quello messo da un'altra mod resta
            player.setMaxUpStep(VANILLA_STEP);
        }
        *///?}
    }

    /**
     * Imposta il modificatore con id dato: se ce n'e' gia' uno con lo stesso importo e la stessa operazione non lo
     * tocca (l'attributo non si sporca e non si reinvia); altrimenti toglie quello presente e aggiunge il nuovo.
     * Istanza null: niente.
     */
    private static void set(AttributeInstance inst, ResourceLocation id, boolean multiplyTotal, double amount) {
        if (inst == null) {
            return;
        }
        AttributeModifier present = inst.getModifier(key(id));
        if (present != null) {
            if (same(present, multiplyTotal, amount)) {
                return;
            }
            inst.removeModifier(key(id));
        }
        inst.addTransientModifier(modifier(id, multiplyTotal, amount));
    }

    /** Rimuove il modificatore con id dato, se l'entita' ha l'attributo. */
    private static void remove(AttributeInstance inst, ResourceLocation id) {
        if (inst != null) {
            inst.removeModifier(key(id));
        }
    }

    //? if >=1.21 {
    /** L'id con cui l'istanza dell'attributo conosce il modificatore: su 1.21.1 il ResourceLocation stesso. */
    private static ResourceLocation key(ResourceLocation id) {
        return id;
    }

    /** Il modificatore: "moltiplica totale" se richiesto, altrimenti addendo. */
    private static AttributeModifier modifier(ResourceLocation id, boolean multiplyTotal, double amount) {
        return new AttributeModifier(id, amount,
                multiplyTotal ? AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL : AttributeModifier.Operation.ADD_VALUE);
    }

    /** Vero se il modificatore ha gia' questo importo e questa operazione. */
    private static boolean same(AttributeModifier m, boolean multiplyTotal, double amount) {
        return m.amount() == amount && m.operation() == (multiplyTotal
                ? AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL : AttributeModifier.Operation.ADD_VALUE);
    }

    /**
     * Un modificatore addendo che c'e' solo con un bonus diverso da 0 ({@link #set}): quello della lama e i due della
     * portata. Con 0 si toglie, e l'istanza dell'attributo si chiede solo se il modificatore c'e': chiederla la crea.
     */
    private static void setBonus(LivingEntity e, Holder<Attribute> attribute, ResourceLocation id, double bonus) {
        if (bonus != 0.0) {
            set(e.getAttribute(attribute), id, false, bonus);
        } else if (e.getAttributes().hasModifier(attribute, key(id))) {
            remove(e.getAttribute(attribute), id);
        }
    }

    @Override
    public double speedChange(Player player) {
        AttributeInstance inst = player.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeModifier present = inst == null ? null : inst.getModifier(key(SPEED));
        return present == null ? 0.0 : present.amount();
    }

    /** Il gradino della tuta: il quinto modificatore, +0,4 sul passo. */
    private static void applyStep(LivingEntity e) {
        set(e.getAttribute(Attributes.STEP_HEIGHT), STEP, false, STEP_BONUS);
    }

    /** Toglie il gradino della tuta, se c'e'. */
    private static void clearStep(LivingEntity e) {
        remove(e.getAttribute(Attributes.STEP_HEIGHT), STEP);
    }
    //?} else {
    /*// Gli UUID dei sette modificatori su 1.20.1, derivati una volta sola dai ResourceLocation; i due della portata
    // servono solo su Forge (Fabric 1.20.1 non ha attributi della portata).
    private static final UUID SPEED_UUID = uuidOf(SPEED);
    private static final UUID KNOCKBACK_UUID = uuidOf(KNOCKBACK);
    private static final UUID ARMOR_UUID = uuidOf(ARMOR);
    private static final UUID TOUGHNESS_UUID = uuidOf(TOUGHNESS);
    private static final UUID ATTACK_DAMAGE_UUID = uuidOf(ATTACK_DAMAGE);
    private static final UUID BLOCK_REACH_UUID = uuidOf(BLOCK_REACH);
    private static final UUID ENTITY_REACH_UUID = uuidOf(ENTITY_REACH);

    // Un UUID stabile derivato dal nome: uguale a ogni avvio.
    private static UUID uuidOf(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    // L'id con cui l'istanza dell'attributo conosce il modificatore: su 1.20.1 l'UUID precalcolato dell'id.
    private static UUID key(ResourceLocation id) {
        if (id == SPEED) {
            return SPEED_UUID;
        } else if (id == KNOCKBACK) {
            return KNOCKBACK_UUID;
        } else if (id == ARMOR) {
            return ARMOR_UUID;
        } else if (id == TOUGHNESS) {
            return TOUGHNESS_UUID;
        } else if (id == ATTACK_DAMAGE) {
            return ATTACK_DAMAGE_UUID;
        } else if (id == BLOCK_REACH) {
            return BLOCK_REACH_UUID;
        } else if (id == ENTITY_REACH) {
            return ENTITY_REACH_UUID;
        }
        throw new IllegalArgumentException("Unknown frame attribute id: " + id);
    }

    // Il modificatore: "moltiplica totale" se richiesto, altrimenti addendo; il nome e' l'id testuale.
    private static AttributeModifier modifier(ResourceLocation id, boolean multiplyTotal, double amount) {
        return new AttributeModifier(key(id), id.toString(), amount,
                multiplyTotal ? AttributeModifier.Operation.MULTIPLY_TOTAL : AttributeModifier.Operation.ADDITION);
    }

    // Vero se il modificatore ha gia' questo importo e questa operazione (equals confronterebbe solo l'UUID).
    private static boolean same(AttributeModifier m, boolean multiplyTotal, double amount) {
        return m.getAmount() == amount && m.getOperation() == (multiplyTotal
                ? AttributeModifier.Operation.MULTIPLY_TOTAL : AttributeModifier.Operation.ADDITION);
    }

    // Un modificatore addendo che c'e' solo con un bonus diverso da 0 (set): quello della lama e, su Forge, i due della
    // portata. Con 0 si toglie, e l'istanza dell'attributo si chiede solo se il modificatore c'e': chiederla la crea, e
    // quelle della portata per il giocatore non le crea nessun altro (Forge le legge con getAttributeValue).
    private static void setBonus(LivingEntity e, Attribute attribute, ResourceLocation id, double bonus) {
        if (bonus != 0.0) {
            set(e.getAttribute(attribute), id, false, bonus);
        } else if (e.getAttributes().hasModifier(attribute, key(id))) {
            remove(e.getAttribute(attribute), id);
        }
    }

    @Override
    public double speedChange(Player player) {
        AttributeInstance inst = player.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeModifier present = inst == null ? null : inst.getModifier(key(SPEED));
        return present == null ? 0.0 : present.getAmount();
    }

    // Su 1.20.1 il passo e' un campo del client: localStep. key(STEP) qui non si chiama mai.
    private static void applyStep(LivingEntity e) {
    }

    // Su 1.20.1 il passo e' un campo del client: localStep.
    private static void clearStep(LivingEntity e) {
    }

    // Passo della tuta e passo vanilla del giocatore, per localStep.
    private static final float SUIT_STEP = 1.0F;
    private static final float VANILLA_STEP = 0.6F;

    // I giocatori locali a cui localStep ha alzato il passo: chiavi deboli confrontate per identita' (come
    // SuitSize.LAST_SEEN: Entity.equals confronta gli id). Un LocalPlayer nuovo (rinascita, cambio di dimensione) non
    // c'e'.
    private static final Set<Player> RAISED = Collections.newSetFromMap(new MapMaker().weakKeys().makeMap());
    *///?}

    //? if >=1.21 {
    /** La portata: i due modificatori del bonus della corporatura, ciascuno solo se il bonus non e' 0. */
    private static void applyReach(LivingEntity e, FrameEffects fx) {
        setBonus(e, Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH, fx.blockReachBonus());
        setBonus(e, Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH, fx.entityReachBonus());
    }

    /** Toglie i due modificatori della portata, se ci sono: il bonus 0 di {@link #setBonus}. */
    private static void clearReach(LivingEntity e) {
        setBonus(e, Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH, 0.0);
        setBonus(e, Attributes.ENTITY_INTERACTION_RANGE, ENTITY_REACH, 0.0);
    }

    @Override
    public Optional<Reach> reach(Player player) {
        return Optional.of(new Reach(player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE),
                player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE)));
    }
    //?} else if forge {
    /*// La portata su Forge 1.20.1: i due modificatori del bonus della corporatura sugli attributi della portata di
    // Forge, ciascuno solo se il bonus non e' 0.
    private static void applyReach(LivingEntity e, FrameEffects fx) {
        setBonus(e, ForgeMod.BLOCK_REACH.get(), BLOCK_REACH, fx.blockReachBonus());
        setBonus(e, ForgeMod.ENTITY_REACH.get(), ENTITY_REACH, fx.entityReachBonus());
    }

    // Toglie i due modificatori della portata, se ci sono: il bonus 0 di setBonus.
    private static void clearReach(LivingEntity e) {
        setBonus(e, ForgeMod.BLOCK_REACH.get(), BLOCK_REACH, 0.0);
        setBonus(e, ForgeMod.ENTITY_REACH.get(), ENTITY_REACH, 0.0);
    }

    // Gli attributi, non getBlockReach e getEntityReach, che in creativa aggiungono un di piu' fuori dagli attributi.
    @Override
    public Optional<Reach> reach(Player player) {
        return Optional.of(new Reach(player.getAttributeValue(ForgeMod.BLOCK_REACH.get()),
                player.getAttributeValue(ForgeMod.ENTITY_REACH.get())));
    }
    *///?} else {
    /*// Fabric 1.20.1 non ha attributi della portata: la portata del pesante la portano i mixin (frame/SuitReach).
    private static void applyReach(LivingEntity e, FrameEffects fx) {
    }

    private static void clearReach(LivingEntity e) {
    }

    @Override
    public Optional<Reach> reach(Player player) {
        return Optional.empty();
    }
    *///?}
}
