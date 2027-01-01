package com.toxineren.exoframes.compat;

import com.toxineren.exoframes.core.frame.FrameEffects;
import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Gli effetti del telaio che passano dagli attributi vanilla dell'entita': velocita' di movimento, resistenza al
 * contraccolpo, armatura e robustezza dell'armatura, danno d'attacco della lama idraulica, su 1.21.1 il gradino della
 * tuta (passo di un blocco), e su 1.21.1 e Forge 1.20.1 la portata del pesante.
 * <p>
 * I modificatori sono transitori (non salvati con l'entita') e hanno id stabili: un oggetto giocatore nuovo (ingresso
 * nel server, rinascita, ritorno dall'End, su 1.21.1 solo il primo) ha i soli valori base degli attributi. Li applica
 * il tick dell'energia ({@code frame/SuitTick}) alla prima valutazione di ogni oggetto giocatore nuovo e quando gli
 * effetti cambiano, mai l'aggancio di {@code hurtArmor}; li toglie {@code frame/WornState} quando lo stato indossato
 * finisce. Un semplice cambio di dimensione conserva l'entita' e i modificatori e non richiede nulla. Ogni applicazione
 * sostituisce la precedente invece di sommarsi, e tocca un modificatore solo se importo o operazione cambiano. Corsa,
 * nuoto e immunita' al danno da caduta non sono attributi e non passano da qui.
 * <p>
 * Il gradino: su 1.21.1 e' il quinto modificatore di {@link #apply} ({@code frame_step}, +0,4 su
 * {@code generic.step_height}), che il client riceve con gli attributi; su 1.20.1 il passo e' un campo dell'entita',
 * il {@code ServerPlayer} ha gia' 1,0 e lo alza per il solo giocatore locale {@link #localStep}.
 * <p>
 * La portata (design exoframe pesante §3.4): due modificatori addendi, {@code frame_block_reach} ed
 * {@code frame_entity_reach}, con il bonus della corporatura degli effetti (+1,25 sui blocchi e +1,5 sulle entita' per
 * il pesante), su {@code BLOCK_INTERACTION_RANGE} ed {@code ENTITY_INTERACTION_RANGE} su 1.21.1 e su
 * {@code ForgeMod.BLOCK_REACH} ed {@code ENTITY_REACH} su Forge 1.20.1; il gioco li manda al client, che mira con
 * quegli attributi, e il server li usa nei suoi controlli. Ci sono solo con un bonus diverso da 0: per il telaio di
 * oggi {@link #apply} non li mette, e gli attributi mandati al client restano quelli di oggi (design exoframe pesante
 * §2.6). Fabric 1.20.1 non ha attributi della portata: li' {@link #reach} e' vuota, e la portata del pesante la
 * portano i mixin, quello della mira del client ({@code client/HeavyReach}) e quello degli oggetti che rifanno un
 * raggio loro, tutti e due con la regola di {@code frame/SuitReach} (design exoframe pesante §14.15). Ci passa anche
 * il pennello, che su Fabric e su Forge 1.20.1 ha un raggio fisso e non legge gli attributi.
 * <p>
 * La lama idraulica (design moduli §11): {@code frame_attack_damage}, addendo sul danno d'attacco del gioco, che c'e'
 * solo finche' la lama si puo' usare. E' un attributo, e non un cambio del danno gia' calcolato, perche' carica,
 * critici, striscio e armi funzionino come sempre. Quanto costa un colpo lo dice {@code frame/HydraulicBlade}.
 */
public interface FrameAttributes {
    /**
     * La portata di un giocatore letta dagli attributi, in blocchi dagli occhi.
     *
     * @param block la portata sui blocchi
     * @param entity la portata sulle entita'
     */
    record Reach(double block, double entity) {
    }

    /**
     * Imposta i modificatori del telaio dagli effetti dati: velocita' come "moltiplica totale" di
     * {@code speedMultiplier - 1}; contraccolpo, armatura ({@link FrameEffects#armorPoints()}) e robustezza come
     * addendi; il danno della lama, {@code redstone_exoframes:frame_attack_damage}, addendo di
     * {@link FrameEffects#attackDamageBonus()}; su 1.21.1 anche il gradino, {@code redstone_exoframes:frame_step}, +0,4
     * su {@code generic.step_height}; su 1.21.1 e Forge 1.20.1 la portata, {@code redstone_exoframes:frame_block_reach}
     * e {@code frame_entity_reach}, addendi di {@link FrameEffects#blockReachBonus()} ed
     * {@link FrameEffects#entityReachBonus()}. Lama e portata ci sono solo con un bonus diverso da 0, altrimenti si
     * tolgono.
     * <p>
     * Idempotente: un modificatore gia' presente con lo stesso importo e la stessa operazione non si tocca, cosi' una
     * applicazione senza cambi non fa reinviare nulla al client; uno diverso si toglie e si rimette. Lo chiama il tick
     * dell'energia alla prima valutazione di ogni oggetto giocatore nuovo e quando gli effetti cambiano.
     */
    void apply(LivingEntity e, FrameEffects fx);

    /** Rimuove i modificatori del telaio (su 1.21.1 anche il gradino, e la portata dove c'e'), se presenti. */
    void clear(LivingEntity e);

    /**
     * Il gradino della tuta per il giocatore locale, chiamato a ogni tick da {@code SuitSize.tick} solo per lui
     * ({@code player.isLocalPlayer()}); mai su un {@code ServerPlayer}, per il quale non fa nulla. Su 1.20.1 alza il
     * campo del passo a 1,0 mentre indossa la tuta e lo riporta a 0,6 solo se l'ha alzato la mod e vale ancora 1,0,
     * cosi' non cancella il passo messo da un'altra mod; un giocatore locale nuovo (rinascita, cambio di dimensione)
     * non e' mai stato alzato. Su 1.21.1 non fa nulla: il passo e' il quinto modificatore di {@link #apply}.
     */
    void localStep(Player player, boolean wearing);

    /**
     * La portata del giocatore letta dai due attributi della portata, con tutti i loro modificatori (su 1.21.1 anche
     * quelli che il gioco mette in creativa; su Forge 1.20.1 senza il di piu' della creativa, che Forge aggiunge fuori
     * dagli attributi). Vuota su Fabric 1.20.1, che non ha attributi della portata.
     */
    Optional<Reach> reach(Player player);

    /**
     * Quanto la tuta cambia la velocita' del giocatore: l'importo del suo modificatore {@code frame_speed}, "moltiplica
     * totale" (-0,15 con il telaio di oggi carico, -0,45 con il pesante), 0,0 se non c'e'. Vale sul server e sul
     * client, che riceve il modificatore con gli attributi: lo legge {@code client/SuitFov} per la visuale del pesante
     * (design exoframe pesante §12.7).
     */
    double speedChange(Player player);
}
