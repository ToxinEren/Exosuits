package com.toxineren.exoframes.compat.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.client.BuildLook;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.client.OpeningBones;
import com.toxineren.exoframes.compat.client.SuitBoneRules;
import com.toxineren.exoframes.compat.client.SuitRenderer;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.compat.impl.SuitModelItem;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
//? if >=1.21 {
import software.bernie.geckolib.renderer.specialty.DyeableGeoArmorRenderer;
import software.bernie.geckolib.util.Color;
//?} else {
/*import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.DyeableGeoArmorRenderer;
*///?}

/**
 * Implementazione di {@link SuitRenderer}: un {@code DyeableGeoArmorRenderer} di GeckoLib guidato a mano con uno
 * stack fittizio dell'item modello ({@link ModItems#SUIT_MODEL}) nello slot del torso, come fa GeckoLib dentro il
 * layer armatura vanilla (ricognizione M3, §3). Il renderer copia dal modello umanoide di base la posa delle sei
 * ossa di primo livello; la visibilita' e i colori delle ossa li decide la {@link SuitView} del disegno in corso. Ce
 * n'e' uno per corporatura (design exoframe pesante §2.3), ciascuno con il modello ({@link SuitModel}) e la maschera
 * della sua; quello di una vista lo sceglie {@code ClientCompat.suitRenderer()}.
 * <p>
 * Comportamento: due passate sullo stesso modello in posa. La prima disegna la tuta con l'atlante; la seconda,
 * {@link GlowLayer}, la ridisegna con la maschera luminosa: a luce piena se le luci della vista sono accese, cosi'
 * cella, spie e vetro della visiera restano accesi anche al buio (design M4 §16), scura se sono spente (design exoframe
 * pesante §12.8). Visibilita' e colori delle ossa li decide {@link SuitBoneRules}, qui solo applicati, e valgono per le
 * due passate: ossa di primo livello e del telaio sempre visibili, del pezzo di ogni slot solo le tre dello stato dato,
 * decalcomanie nascoste; {@code _p1} e {@code _p2} con i colori del pezzo, {@code _n} bianca. Un osso che la geometria
 * non ha si salta, e il suo nome va nel log una volta sola per sessione e per corporatura.
 * {@link #renderArm} passa dallo stesso disegno con la regola di un braccio solo
 * ({@link SuitBoneRules#visibleForArm}); la visibilita' si decide a ogni disegno per tutte le ossa di
 * {@link SuitBoneRules#BONES}, quindi nessun disegno eredita ossa accese o spente da quello di prima.
 * <p>
 * La posa delle ossa di primo livello la copia GeckoLib dal modello di base; il renderer del pesante ferma poi la testa
 * della tuta a 20 gradi in giu' ({@link #applyBaseTransformations}, design exoframe pesante §3.2), quello del telaio di
 * oggi la lascia com'e'. Sotto di loro l'elmo e le braccia si aprono di quanto dice chi disegna (design M4 §23.4);
 * quali ossa e di quanto lo decide {@link OpeningBones}. {@link #renderArm} disegna sempre il braccio chiuso.
 * <p>
 * Differenze chiuse: il package di {@code DyeableGeoArmorRenderer} e di {@code Color} ({@code renderer} e
 * {@code core.object} in GeckoLib 4.8, {@code renderer.specialty} e {@code util} in 4.9); {@code prepForRender} a 4
 * argomenti in 4.8 e a 10 in 4.9 (dove quella a 4 e' deprecata); gli argomenti del colore di {@code reRender}, che
 * la passata delle luci chiama, quattro float in 4.8 e un intero in 4.9. I colori delle ossa passano da
 * {@code getColorForBone}, che ha la stessa firma nelle due versioni, quindi gli altri ganci con il colore a quattro
 * float o intero non si toccano.
 */
public final class SuitRendererImpl extends DyeableGeoArmorRenderer<SuitModelItem> implements SuitRenderer {
    private static final SuitView BARE = new SuitView(Map.of());

    /** La corporatura che questo renderer disegna (design exoframe pesante §2.3). */
    private final FrameBuild build;
    private final ItemStack stack;
    private final Set<String> reportedMissing = new HashSet<>();
    private SuitView view = BARE;
    private PieceSlot arm; // null: la tuta intera
    private SuitOpening.Pose opening = SuitOpening.Pose.REST;

    /** Il renderer della tuta di una corporatura, con il suo modello ({@link SuitModel}) e la sua maschera. */
    public SuitRendererImpl(FrameBuild build) {
        super(new SuitModel(build));
        this.build = build;
        // resta l'ultimo strato: uno strato nuovo va aggiunto prima di questa riga (vedi GlowLayer)
        addRenderLayer(new GlowLayer(this, glowTexture(build)));
        this.stack = new ItemStack(ModItems.SUIT_MODEL.get());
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
        Objects.requireNonNull(entity, "entity must not be null");
        Objects.requireNonNull(base, "base model must not be null");
        Objects.requireNonNull(opening, "opening must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
        this.arm = arm;
        this.opening = opening;
        try {
            // Va ripreparato prima di ogni disegno: GeckoLib azzera questi campi dopo il disegno (non su Forge 4.8).
            //? if >=1.21 {
            prepForRender(entity, stack, EquipmentSlot.CHEST, base, buffers, partialTick, 0, 0, 0, 0);
            //?} else {
            /*prepForRender(entity, stack, EquipmentSlot.CHEST, base);
            *///?}
            defaultRender(pose, getAnimatable(), buffers, null, null, 0f, partialTick, packedLight);
        } finally {
            this.view = BARE;
            this.arm = null;
            this.opening = SuitOpening.Pose.REST;
            // Su Forge 1.20.1 GeckoLib non azzera i campi dopo il disegno: senza questo il renderer terrebbe
            // l'ultima entita' disegnata (e con lei il livello) anche dopo l'uscita dal mondo.
            this.baseModel = null;
            this.currentEntity = null;
            this.currentStack = null;
            this.animatable = null;
            this.currentSlot = null;
        }
    }

    /**
     * Visibilita' delle ossa dalla vista del disegno in corso. GeckoLib chiama questo metodo in {@code preRender} per
     * ogni entita' che non e' un animatable GeckoLib (giocatori, umanoidi vanilla, il telaio piazzato) al posto della
     * visibilita' per slot, che leggerebbe i flag {@code visible} del modello di base: qui non si leggono. Ogni osso
     * di {@link SuitBoneRules#BONES} si decide a ogni disegno, per la tuta intera come per un braccio solo: nulla
     * resta com'era dal disegno precedente.
     */
    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
        List<String> missing = new ArrayList<>(0);
        for (String name : SuitBoneRules.BONES) {
            setVisible(name, arm == null ? SuitBoneRules.visible(name, view)
                    : SuitBoneRules.visibleForArm(name, view, arm), missing);
        }
        if (!missing.isEmpty()) {
            RedstoneExoframes.LOGGER.warn(
                    "Suit geometry has no bones named {}: skipped (logged once per session and per build)", missing);
        }
    }

    /**
     * La posa delle ossa di primo livello copiata dal modello di base, come fa GeckoLib, poi il limite della testa
     * della corporatura ({@link BuildLook#headDownLimitDeg}): con un limite finito, la rotX dell'osso della testa non
     * scende sotto meno il limite, perche' guardare in giu' e' una rotX negativa (GeckoLib copia la xRot della parte
     * con il segno cambiato). Nel pesante la testa della tuta guarda in giu' al piu' di 20 gradi, perche' oltre il
     * collo del telaio scenderebbe sotto il soffitto dell'abitacolo; verso l'alto e di lato resta com'e', e il telaio
     * di oggi non ha limiti (design exoframe pesante §3.2). GeckoLib chiama questo metodo in {@code preRender}, prima
     * di {@code handleAnimations}, che riporta all'istantanea solo le ossa la cui rotazione non e' cambiata nel
     * fotogramma: la rotX scritta qui arriva al disegno, e anche alla passata delle luci, che rifa' {@code preRender}
     * (design exoframe pesante §10.3). Cambia solo l'osso: la parte del modello di base, e con lei la visuale, resta
     * com'e'. Stesse righe in GeckoLib 4.8 e 4.9: nessuna differenza per versione.
     * <p>
     * Infine quanto e' aperta la tuta del disegno in corso (design M4 §23.4): le ossa di {@link OpeningBones#BONES},
     * che stanno sotto quelle di primo livello, prendono spostamento e rotazione da {@link OpeningBones#of}, tutte e a
     * ogni chiamata, anche a zero. Sono le stesse ossa per ogni tuta della corporatura, e GeckoLib non le riporta a
     * riposo in tempo: la passata delle luci le lascia segnate come cambiate, e al disegno dopo
     * {@code handleAnimations} non le tocca. Scritte solo quando la tuta si apre, darebbero la sua posa a quella che si
     * disegna dopo di lei, ferma, o al braccio in prima persona.
     */
    @Override
    protected void applyBaseTransformations(HumanoidModel<?> baseModel) {
        super.applyBaseTransformations(baseModel);
        float limitDeg = BuildLook.of(build).headDownLimitDeg();
        if (head != null && Float.isFinite(limitDeg)) {
            float lowest = (float) -Math.toRadians(limitDeg);
            if (head.getRotX() < lowest) {
                head.setRotX(lowest);
            }
        }
        for (String name : OpeningBones.BONES) {
            OpeningBones.Move move = OpeningBones.of(name, build, opening);
            getGeoModel().getBone(name).ifPresent(bone -> {
                bone.updatePosition(move.posX(), move.posY(), move.posZ());
                bone.updateRotation(move.rotX(), 0f, move.rotZ());
            });
        }
    }

    @Override
    protected boolean isBoneDyeable(GeoBone bone) {
        return SuitBoneRules.region(bone.getName()) != SuitBoneRules.Region.NEUTRAL;
    }

    @Override
    protected Color getColorForBone(GeoBone bone) {
        // un osso di uno slot senza pezzo e' nascosto: il bianco che riceve non si vede
        return Color.ofOpaque(SuitBoneRules.rgb(bone.getName(), view));
    }

    /** Mostra o nasconde l'osso con i suoi figli; un osso assente si salta e il nome si annota la prima volta. */
    private void setVisible(String name, boolean visible, List<String> missing) {
        Optional<GeoBone> bone = getGeoModel().getBone(name);
        if (bone.isPresent()) {
            bone.get().setHidden(!visible);
        } else if (reportedMissing.add(name)) {
            missing.add(name);
        }
    }

    /**
     * La passata delle luci (design M4 §16): ridisegna la tuta appena disegnata con la maschera luminosa e con il tipo
     * di disegno che il renderer da' alla tuta (come {@code defaultRender}: se la passata della tuta cambia, questa la
     * segue). Le luci della vista del disegno in corso ({@link SuitView#lit}) decidono con che luce e che colore:
     * <ul>
     * <li>accese, a luce piena e con il colore che il renderer da' alla tuta;</li>
     * <li>spente, con la luce del posto e un colore scuro ({@link #UNLIT_COLOR}). La passata si disegna lo stesso,
     * perche' i texel accesi sono dipinti rossi anche nell'atlante: saltandola, di giorno le luci spente resterebbero
     * come quelle accese (design exoframe pesante §12.8).</li>
     * </ul>
     * Funziona perche' i texel accesi della maschera hanno i colori dell'atlante e una trasparenza solo 0 o 255, e il
     * tipo della tuta da' la stessa profondita': dove la maschera e' accesa la passata ridisegna sopra la tuta gli
     * stessi colori, a luce piena o scuri, altrove non disegna nulla. Regge se il lotto delle luci arriva alla scheda
     * dopo quello della tuta e con lo stesso stato: il gioco base disegna la tuta quando si chiede il buffer delle
     * luci, e {@code endBatch} disegna subito le luci. E' l'ultimo strato: dopo la sua richiesta il buffer della tuta
     * non si usa piu', quindi uno strato nuovo va aggiunto prima e chiede il suo buffer. Mai
     * {@code AutoGlowingGeoLayer} ne' {@code AutoGlowingTexture}, nemmeno in futuro: la maschera ha il nome che
     * {@code AutoGlowingTexture} cerca, e il suo ritaglio riporterebbe le luci spente dopo una ricarica delle risorse
     * (design M4 §16). Un'eccezione di questa passata arriva, come una del disegno della tuta, ai chiamanti del
     * renderer ({@code SuitDraw}, {@code FirstPersonArm}), che la scrivono una volta nel log
     * ({@code Suit rendering failed}); la tuta resta, senza le luci o con una parte di esse.
     */
    private static final class GlowLayer extends GeoRenderLayer<SuitModelItem> {
        /**
         * Il colore della passata a luci spente, 0,22 su ogni canale, che si moltiplica per quello dell'osso e del
         * texel (design exoframe pesante §12.8): gli occhi del pesante, (255, 40, 32), il rosso piu' vivo delle due
         * maschere, diventano (56, 9, 7), scuri quasi quanto le spie morte dipinte nei pezzi critici e rotti. Non si
         * schiarisce (design exoframe pesante §14.4). La misura {@code luci} di tools/client/arm_measure.sh conta
         * acceso un rosso da 52 in su: su una faccia verticale, come negli scatti, nessun texel conta fino a 0x46; su
         * una girata in su, che prende tutta la luce, quelli con il rosso da 239, e per non contarne nessuno il limite
         * sarebbe 0x39 con le spie del pesante, 0x37 con la cella e 0x34 con gli occhi.
         */
        private static final Color UNLIT_COLOR = Color.ofOpaque(0x383838);

        private final SuitRendererImpl suit;
        private final ResourceLocation texture;

        GlowLayer(SuitRendererImpl suit, ResourceLocation texture) {
            super(suit);
            this.suit = suit;
            this.texture = texture;
        }

        @Override
        public void render(PoseStack poseStack, SuitModelItem animatable, BakedGeoModel bakedModel,
                RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick,
                int packedLight, int packedOverlay) {
            if (renderType == null) {
                return; // GeckoLib non ha disegnato la tuta: niente luci
            }
            RenderType glow = getRenderer().getRenderType(animatable, texture, bufferSource, partialTick);
            boolean lit = suit.view.lit();
            int light = lit ? LightTexture.FULL_BRIGHT : packedLight;
            Color color = lit ? getRenderer().getRenderColor(animatable, partialTick, packedLight) : UNLIT_COLOR;
            //? if >=1.21 {
            getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glow, bufferSource.getBuffer(glow),
                    partialTick, light, OverlayTexture.NO_OVERLAY, color.argbInt());
            //?} else {
            /*getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glow,
                    bufferSource.getBuffer(glow), partialTick, light, OverlayTexture.NO_OVERLAY,
                    color.getRedFloat(), color.getGreenFloat(), color.getBlueFloat(), color.getAlphaFloat());
            *///?}
            // il lotto delle luci subito, dietro quello della tuta; con il contorno dell'effetto minecraft:glowing il
            // buffer e' un OutlineBufferSource, e resta l'ordine del gioco base
            if (bufferSource instanceof MultiBufferSource.BufferSource batch) {
                batch.endBatch(glow);
            }
        }
    }
}
