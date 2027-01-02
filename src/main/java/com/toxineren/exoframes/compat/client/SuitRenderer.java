package com.toxineren.exoframes.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.SuitOpening;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;

/**
 * Disegna la tuta (telaio e pezzi): l'unica cucitura che conosce GeckoLib. La usano sia la tuta indossata da un
 * giocatore sia il telaio piazzato, che non e' un {@code LivingEntity}: lo stesso oggetto sullo schermo; e, con
 * {@link #renderArm}, il braccio della tuta in prima persona. Solo client, da chiamare sul thread di rendering dentro
 * il disegno dell'entita' (per esempio da un {@code RenderLayer} o da un {@code EntityRenderer}) o, per
 * {@link #renderArm}, dentro il disegno della mano in prima persona; mai prima che i modelli delle entita' siano
 * caricati.
 * <p>
 * Contratto: l'entita' non e' un animabile di GeckoLib ({@code GeoAnimatable}). Solo per queste GeckoLib chiama
 * l'aggancio da cui l'implementazione applica la visibilita' delle ossa ({@code applyBoneVisibilityBySlot}); per un
 * animabile di GeckoLib pezzi e stati non si nasconderebbero.
 */
public interface SuitRenderer {
    /**
     * Disegna la tuta nella posa data. Se le luci di {@code view} sono accese, cella, spie e vetro della visiera lo
     * restano anche al buio (design M4 §16); se sono spente sono scuri, di giorno e al buio (design exoframe pesante
     * §12.8). Le ossa di primo livello seguono le parti di {@code base} (rotazioni e posizioni, accovacciamento,
     * cavalcatura), ma la visibilita' delle ossa dipende solo da {@code view}, non dai flag {@code visible} delle parti
     * di {@code base}, e vale anche per le luci: un osso nascosto non si accende. Eventuali scale o spostamenti della
     * tuta rispetto al giocatore li applica il chiamante su {@code pose}.
     * <p>
     * I moduli montati sui pezzi si disegnano sopra la tuta, a riposo, con le loro spie ({@link ModuleBoneRules}); un
     * modulo di cui la grafica non c'e' ancora non si vede (design moduli §15.7).
     * <p>
     * L'elmo e le braccia si aprono di {@code opening} (design M4 §23.4), che si somma alla posa di {@code base} e vale
     * anche per le luci. E' un argomento, e non un campo della vista, perche' la vista si tiene in cache e si copia:
     * chi disegna una tuta ferma lo dice, con {@link SuitOpening.Pose#REST}.
     *
     * @param entity l'entita' che porta la tuta (il giocatore o il telaio piazzato), non un animabile di GeckoLib;
     *     GeckoLib la usa solo come {@code Entity} (identita', bagliore), senza conversioni
     * @param base il modello umanoide gia' in posa per questo fotogramma; non si disegna
     * @param view pezzi, stati, colori, luci e moduli da disegnare; senza pezzi per il telaio nudo
     * @param opening quanto e' aperta la tuta in questo fotogramma, mai null; chi chiama la legge una volta per disegno
     */
    void render(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers, int packedLight,
            float partialTick, SuitView view, SuitOpening.Pose opening);

    /**
     * Disegna un braccio solo della tuta (la prima persona, design §13). Come {@link #render}: stessa posa (l'osso
     * del braccio segue perno e rotazione del braccio di {@code base}), stesso spazio, stessa entita' non animabile
     * di GeckoLib; ma si vedono le sole ossa che {@link SuitBoneRules#visibleForArm} mostra per {@code arm}, con i
     * colori di {@code view}, e i moduli di quel braccio (design moduli §15.6); e il braccio e' sempre chiuso, anche
     * mentre la tuta di chi guarda si apre (design M4 §23.4). Dopo la chiamata non resta nulla di impostato: il
     * {@link #render} successivo disegna la tuta intera.
     *
     * @param arm {@link PieceSlot#RIGHT_ARM} o {@link PieceSlot#LEFT_ARM}
     * @throws IllegalArgumentException se {@code arm} non e' uno dei due bracci, prima di toccare qualunque cosa
     */
    void renderArm(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers, int packedLight,
            float partialTick, SuitView view, PieceSlot arm);
}
