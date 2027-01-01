package com.toxineren.exoframes.compat.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.client.OpeningBones;
import com.toxineren.exoframes.compat.client.SuitBoneRules;
import com.toxineren.exoframes.compat.client.SuitRenderer;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * Implementazione di {@link SuitRenderer}: la tuta disegnata dalla base comune ({@link GeoSuitRenderer}), nelle sue due
 * passate, con cio' che dice la {@link SuitView} del disegno in corso. Ce n'e' uno per corporatura (design exoframe
 * pesante §2.3), ciascuno con il modello ({@link SuitModel}) e la maschera della sua; quello di una vista lo sceglie
 * {@code ClientCompat.suitRenderer()}.
 * <p>
 * Comportamento: visibilita' e colori delle ossa li decide {@link SuitBoneRules}, qui solo applicati, e valgono per le
 * due passate: ossa di primo livello e del telaio sempre visibili, del pezzo di ogni slot solo le tre dello stato dato,
 * decalcomanie nascoste; {@code _p1} e {@code _p2} con i colori del pezzo, {@code _n} bianca. Le luci sono accese o
 * spente tutte insieme, come quelle della vista: accese a luce piena, cosi' cella, spie e vetro della visiera lo
 * restano anche al buio (design M4 §16), spente scure (design exoframe pesante §12.8). {@link #renderArm} passa dallo
 * stesso disegno con la regola di un braccio solo ({@link SuitBoneRules#visibleForArm}).
 * <p>
 * La posa delle ossa di primo livello, con il limite della testa del pesante, la da' la base. Sotto di loro l'elmo e le
 * braccia si aprono di quanto dice chi disegna (design M4 §23.4); quali ossa e di quanto lo decide
 * {@link OpeningBones}. {@link #renderArm} disegna sempre il braccio chiuso.
 */
public final class SuitRendererImpl extends GeoSuitRenderer implements SuitRenderer {
    private static final SuitView BARE = new SuitView(Map.of());

    private SuitView view = BARE;
    private PieceSlot arm; // null: la tuta intera
    private SuitOpening.Pose opening = SuitOpening.Pose.REST;

    /** Il renderer della tuta di una corporatura, con il suo modello ({@link SuitModel}) e la sua maschera. */
    public SuitRendererImpl(FrameBuild build) {
        super(build, new SuitModel(build), glowTexture(build), SuitBoneRules.BONES);
    }

    /** La maschera luminosa della corporatura, accanto al suo atlante (design exoframe pesante §2.3). */
    private static ResourceLocation glowTexture(FrameBuild build) {
        return switch (build) {
            case STANDARD -> Ids.of("textures/entity/exoframe_glowmask.png");
            case HEAVY -> Ids.of("textures/entity/exoframe_heavy_glowmask.png");
        };
    }

    @Override
    public void render(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
            int packedLight, float partialTick, SuitView view, SuitOpening.Pose opening) {
        draw(entity, base, pose, buffers, packedLight, partialTick, view, null, opening);
    }

    @Override
    public void renderArm(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
            int packedLight, float partialTick, SuitView view, PieceSlot arm) {
        if (arm != PieceSlot.RIGHT_ARM && arm != PieceSlot.LEFT_ARM) {
            throw new IllegalArgumentException("not an arm slot: " + arm);
        }
        draw(entity, base, pose, buffers, packedLight, partialTick, view, arm, SuitOpening.Pose.REST);
    }

    /** Il disegno comune: la tuta intera se {@code arm} e' null, altrimenti le sole ossa di quel braccio. */
    private void draw(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
            int packedLight, float partialTick, SuitView view, PieceSlot arm, SuitOpening.Pose opening) {
        Objects.requireNonNull(opening, "opening must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
        this.arm = arm;
        this.opening = opening;
        try {
            draw(entity, base, pose, buffers, packedLight, partialTick);
        } finally {
            this.view = BARE;
            this.arm = null;
            this.opening = SuitOpening.Pose.REST;
        }
    }

    @Override
    protected boolean visible(String bone) {
        return arm == null ? SuitBoneRules.visible(bone, view) : SuitBoneRules.visibleForArm(bone, view, arm);
    }

    @Override
    protected int rgb(String bone, boolean lights) {
        // un osso di uno slot senza pezzo e' nascosto: il bianco che riceve non si vede
        return SuitBoneRules.rgb(bone, view);
    }

    @Override
    protected boolean lit(String bone) {
        return view.lit();
    }

    /**
     * La posa che da' la base, e sopra quanto e' aperta la tuta del disegno in corso (design M4 §23.4): le ossa di
     * {@link OpeningBones#BONES}, che stanno sotto quelle di primo livello, prendono spostamento e rotazione da
     * {@link OpeningBones#of}, tutte e a ogni chiamata, anche a zero. Sono le stesse ossa per ogni tuta della
     * corporatura, e GeckoLib non le riporta a riposo in tempo: la passata delle luci le lascia segnate come cambiate,
     * e al disegno dopo {@code handleAnimations} non le tocca. Scritte solo quando la tuta si apre, darebbero la sua
     * posa a quella che si disegna dopo di lei, ferma, o al braccio in prima persona.
     */
    @Override
    protected void applyBaseTransformations(HumanoidModel<?> baseModel) {
        super.applyBaseTransformations(baseModel);
        for (String name : OpeningBones.BONES) {
            OpeningBones.Move move = OpeningBones.of(name, build, opening);
            getGeoModel().getBone(name).ifPresent(bone -> {
                bone.updatePosition(move.posX(), move.posY(), move.posZ());
                bone.updateRotation(move.rotX(), 0f, move.rotZ());
            });
        }
    }
}
