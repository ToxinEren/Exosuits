package com.toxineren.exoframes.compat.impl.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.client.BuildLook;
import com.toxineren.exoframes.compat.impl.SuitModelItem;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.core.frame.FrameBuild;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
//? if >=1.21 {
import net.minecraft.util.FastColor;
//?}

/**
 * La base dei renderer che disegnano nella posa della tuta (design moduli §15.2): un {@code GeoArmorRenderer} di
 * GeckoLib guidato a mano con uno stack fittizio dell'item modello ({@link ModItems#SUIT_MODEL}) nello slot del torso,
 * come fa GeckoLib dentro il layer armatura vanilla (ricognizione M3, §3). Chi la estende le da' la corporatura, la
 * geometria con il suo atlante, la maschera luminosa e i nomi delle ossa che governa, e a ogni disegno risponde osso
 * per osso: se si vede ({@link #visible}), di che colore e' ({@link #rgb}), se le sue luci sono accese ({@link #lit}) e
 * se hanno il colore pieno da ogni lato ({@link #fullColour}).
 * <p>
 * Comportamento: due passate sullo stesso modello in posa. La prima disegna i cubi delle ossa visibili con l'atlante;
 * la seconda, {@link GlowLayer}, ridisegna con la maschera i soli cubi che hanno almeno un texel acceso: di una tuta
 * con i sei pezzi al piu' 64 facce, su 2672 nel telaio di oggi e 2824 nel pesante. Quali sono lo dice la maschera,
 * letta quando GeckoLib da' una geometria nuova, cioe' a ogni ricarica delle risorse ({@link #grabRelevantBones}).
 * <p>
 * La posa delle ossa di primo livello la copia GeckoLib dal modello umanoide di base; la testa si ferma al limite della
 * corporatura ({@link #applyBaseTransformations}). Le ossa sono le stesse per ogni disegno di una corporatura, e
 * tengono cio' che si e' scritto: visibilita' e posa si decidono a ogni passata per tutte, cosi' nessun disegno eredita
 * da quello di prima.
 * <p>
 * Non estende {@code DyeableGeoArmorRenderer}, che colora le ossa ma le cerca una per una in un elenco, a ogni osso e a
 * ogni passata, con due impronte calcolate a ogni confronto: era un quarto o piu' del tempo del disegno. Qui cio' che
 * si sa di un osso sta in una mappa per identita'.
 * <p>
 * Differenze chiuse: {@code prepForRender} a 4 argomenti in GeckoLib 4.8 e a 10 in 4.9 (dove quella a 4 e' deprecata);
 * il colore di {@code reRender}, {@code renderCubesOfBone} e {@code renderCube}, quattro float in 4.8 e un intero in
 * 4.9, come quello di {@code createVerticesOfQuad}. Il conto del colore di un osso e' quello di
 * {@code DyeableGeoArmorRenderer} nelle due versioni.
 */
abstract class GeoSuitRenderer extends GeoArmorRenderer<SuitModelItem> {
    /**
     * Il colore RGB delle luci spente, 0,22 su ogni canale, che si moltiplica per quello dell'osso e del texel (design
     * exoframe pesante §12.8): gli occhi del pesante, (255, 40, 32), il rosso piu' vivo delle due maschere, diventano
     * (56, 9, 7), scuri quasi quanto le spie morte dipinte nei pezzi critici e rotti. Non si schiarisce (design
     * exoframe pesante §14.4). La misura {@code luci} di tools/client/arm_measure.sh conta acceso un rosso da 52 in su:
     * su una faccia verticale, come negli scatti, nessun texel conta fino a 0x46; su una girata in su, che prende tutta
     * la luce, quelli con il rosso da 239, e per non contarne nessuno il limite sarebbe 0x39 con le spie del pesante,
     * 0x37 con la cella e 0x34 con gli occhi.
     */
    private static final int UNLIT_RGB = 0x383838;

    /** La corporatura che questo renderer disegna (design exoframe pesante §2.3). */
    protected final FrameBuild build;
    private final ResourceLocation mask;
    private final List<String> boneNames;
    /** Le risorse del gioco: lo stesso oggetto per tutta la sessione, che dopo una ricarica da' i file nuovi. */
    private final ResourceProvider resources;
    private final ItemStack stack;
    private final Set<String> reportedMissing = new HashSet<>();

    // Cio' che si sa della geometria caricata (grabRelevantBones): le ossa di boneNames che ha, e i cubi con almeno un
    // texel acceso di ogni suo osso, per identita'.
    private BakedGeoModel known;
    private List<GeoBone> bones = List.of();
    private Map<GeoBone, List<GeoCube>> litCubes = Map.of();

    /** Vero mentre {@link GlowLayer} ridisegna il modello. */
    private boolean lightPass;

    /** La normale di {@link #fullColour} nel disegno in corso ({@link #up(PoseStack)}). */
    private Vector3f up;
    /** La normale delle facce dell'osso in corso, al posto della loro; null: la loro. */
    private Vector3f normal;

    /**
     * @param build la corporatura, da cui viene il limite della testa
     * @param model la geometria e il suo atlante
     * @param mask la maschera luminosa, con le stesse uv dell'atlante
     * @param boneNames le ossa di cui chi estende decide la visibilita'; una che la geometria non ha si salta, e il suo
     *     nome va nel log una volta sola per sessione e per renderer. Un osso fuori dall'elenco resta come lo da' la
     *     geometria
     */
    protected GeoSuitRenderer(FrameBuild build, GeoModel<SuitModelItem> model, ResourceLocation mask,
            List<String> boneNames) {
        super(model);
        this.build = build;
        this.mask = mask;
        this.boneNames = boneNames;
        this.resources = Minecraft.getInstance().getResourceManager();
        this.stack = new ItemStack(ModItems.SUIT_MODEL.get());
        // resta l'ultimo strato: uno strato nuovo va aggiunto prima di questa riga (vedi GlowLayer)
        addRenderLayer(new GlowLayer(this));
    }

    /** True se l'osso si vede nel disegno in corso; uno nascosto nasconde anche i suoi figli, nelle due passate. */
    protected abstract boolean visible(String bone);

    /**
     * Il colore RGB dell'osso nel disegno in corso, che si moltiplica per quello dei texel; {@code lights} e' vero
     * nella passata delle luci, dove si moltiplica anche per {@link #UNLIT_RGB} se sono spente.
     */
    protected abstract int rgb(String bone, boolean lights);

    /**
     * True se nel disegno in corso le luci dell'osso sono accese: i suoi cubi accesi si ridisegnano a luce piena.
     * Altrimenti si ridisegnano scuri, con la luce del posto.
     */
    protected abstract boolean lit(String bone);

    /**
     * True se le luci accese dell'osso si disegnano a colore pieno da ogni lato (design moduli §15.5). Il gioco
     * ombreggia anche la luce piena secondo dove guarda la faccia: 0,74 del colore a nord e a sud, 0,50 a est e a
     * ovest, 0,40 in giu'; con la normale verso l'alto ogni faccia ne ha 1. Per la tuta no: le sue luci restano
     * ombreggiate.
     */
    protected boolean fullColour(String bone) {
        return false;
    }

    /** Disegna le due passate nella posa di {@code base}; cio' che chi estende risponde vale per tutta la chiamata. */
    protected final void draw(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
            int packedLight, float partialTick) {
        Objects.requireNonNull(entity, "entity must not be null");
        Objects.requireNonNull(base, "base model must not be null");
        up = up(pose);
        try {
            // Va ripreparato prima di ogni disegno: GeckoLib azzera questi campi dopo il disegno (non su Forge 4.8).
            //? if >=1.21 {
            prepForRender(entity, stack, EquipmentSlot.CHEST, base, buffers, partialTick, 0, 0, 0, 0);
            //?} else {
            /*prepForRender(entity, stack, EquipmentSlot.CHEST, base);
            *///?}
            defaultRender(pose, getAnimatable(), buffers, null, null, 0f, partialTick, packedLight);
        } finally {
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
     * L'alto di chi indossa la tuta, come normale in quella posa: nello spazio del modello del giocatore, in cui
     * {@link #draw} la riceve, la y cresce verso il basso. Vale nel mondo e nelle schermate, che hanno luci loro. Chi
     * nuota e' steso, e il suo alto e' dove va: le luci a colore pieno tornano un po' ombreggiate, tutte uguali.
     */
    static Vector3f up(PoseStack pose) {
        return pose.last().normal().transform(new Vector3f(0f, -1f, 0f)).normalize();
    }

    /**
     * GeckoLib chiama questo metodo all'inizio di ogni passata con la geometria in uso. E' sempre la stessa finche' le
     * risorse non si ricaricano: allora GeckoLib ne da' una nuova, e si rileggono le sue ossa e la maschera. Una
     * maschera che non si legge va nel log, e la passata delle luci ridisegna ogni cubo.
     */
    @Override
    protected void grabRelevantBones(BakedGeoModel model) {
        super.grabRelevantBones(model);
        if (model == known) {
            return;
        }
        bones = findBones();
        Map<GeoBone, List<GeoCube>> lit = new IdentityHashMap<>();
        try (InputStream in = resources.open(mask); NativeImage image = NativeImage.read(in)) {
            collectLitCubes(model.topLevelBones(), quad -> hasLitTexel(quad, image), lit);
        } catch (IOException e) {
            RedstoneExoframes.LOGGER.warn("Glow mask {} cannot be read, its pass redraws every cube: {}", mask,
                    e.toString());
            collectLitCubes(model.topLevelBones(), quad -> true, lit);
        }
        litCubes = lit;
        known = model;
    }

    /** Le ossa di {@link #boneNames} che la geometria in uso ha; i nomi delle altre vanno nel log la prima volta. */
    private List<GeoBone> findBones() {
        List<GeoBone> found = new ArrayList<>(boneNames.size());
        List<String> missing = new ArrayList<>(0);
        for (String name : boneNames) {
            Optional<GeoBone> bone = getGeoModel().getBone(name);
            if (bone.isPresent()) {
                found.add(bone.get());
            } else if (reportedMissing.add(name)) {
                missing.add(name);
            }
        }
        if (!missing.isEmpty()) {
            RedstoneExoframes.LOGGER.warn("Suit geometry has no bones named {} in {}: skipped (logged once per session "
                    + "and per build)", missing, geometry());
        }
        return found;
    }

    /** Il file della geometria in uso, per i messaggi. */
    @SuppressWarnings("deprecation") // deprecato in GeckoLib 4.9 a favore della forma con il renderer, ma resta
    private ResourceLocation geometry() {
        return getGeoModel().getModelResource(getAnimatable());
    }

    /** Di ogni osso, figli compresi, i cubi con almeno una faccia accesa. */
    private static void collectLitCubes(List<GeoBone> bones, Predicate<GeoQuad> lit,
            Map<GeoBone, List<GeoCube>> found) {
        for (GeoBone bone : bones) {
            // una faccia senza uv nella geometria e' null, e GeckoLib non la disegna
            found.put(bone, bone.getCubes().stream().filter(
                    cube -> Arrays.stream(cube.quads()).filter(Objects::nonNull).anyMatch(lit)).toList());
            collectLitCubes(bone.getChildBones(), lit, found);
        }
    }

    /** True se la toppa della faccia tocca un texel acceso della maschera, cioe' non del tutto trasparente. */
    private static boolean hasLitTexel(GeoQuad quad, NativeImage mask) {
        float u0 = Float.POSITIVE_INFINITY;
        float v0 = Float.POSITIVE_INFINITY;
        float u1 = Float.NEGATIVE_INFINITY;
        float v1 = Float.NEGATIVE_INFINITY;
        for (GeoVertex vertex : quad.vertices()) {
            u0 = Math.min(u0, vertex.texU());
            v0 = Math.min(v0, vertex.texV());
            u1 = Math.max(u1, vertex.texU());
            v1 = Math.max(v1, vertex.texV());
        }
        int width = mask.getWidth();
        int height = mask.getHeight();
        for (int y = Mth.floor(v0 * height); y < Mth.ceil(v1 * height); y++) {
            for (int x = Mth.floor(u0 * width); x < Mth.ceil(u1 * width); x++) {
                // fuori dalla texture si ricomincia dall'altro bordo, come nel disegno; l'alfa e' il byte piu' alto
                if (mask.getPixelRGBA(Math.floorMod(x, width), Math.floorMod(y, height)) >>> 24 != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * La visibilita' delle ossa nel disegno in corso. GeckoLib chiama questo metodo in {@code preRender} per ogni
     * entita' che non e' un animatable GeckoLib (giocatori, umanoidi vanilla, il telaio piazzato) al posto della
     * visibilita' per slot, che leggerebbe i flag {@code visible} del modello di base: qui non si leggono.
     */
    @Override
    protected void applyBoneVisibilityBySlot(EquipmentSlot currentSlot) {
        for (GeoBone bone : bones) {
            bone.setHidden(!visible(bone.getName()));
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
    }

    /** I cubi dell'osso da disegnare nella passata in corso. */
    private List<GeoCube> cubes(GeoBone bone) {
        if (bone.isHidden()) {
            return List.of();
        }
        return lightPass ? litCubes.get(bone) : bone.getCubes();
    }

    /** True nella passata delle luci se quelle dell'osso sono spente. */
    private boolean unlit(GeoBone bone) {
        return lightPass && !lit(bone.getName());
    }

    /**
     * Le facce dell'osso che si sta per disegnare hanno la normale verso l'alto, o la loro: la prima solo nella passata
     * delle luci, per quelle accese di {@link #fullColour}.
     */
    private void chooseNormal(GeoBone bone) {
        String name = bone.getName();
        normal = lightPass && lit(name) && fullColour(name) ? up : null;
    }

    /** La luce dell'osso nella passata in corso: quella del posto, o piena per le luci accese. */
    private int light(GeoBone bone, int packedLight) {
        return lightPass && lit(bone.getName()) ? LightTexture.FULL_BRIGHT : packedLight;
    }

    //? if >=1.21 {
    @Override
    public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer buffer, int packedLight,
            int packedOverlay, int colour) {
        List<GeoCube> cubes = cubes(bone);
        if (cubes.isEmpty()) {
            return;
        }
        int light = light(bone, packedLight);
        chooseNormal(bone);
        int tint = FastColor.ARGB32.multiply(unlit(bone) ? FastColor.ARGB32.opaque(UNLIT_RGB) : colour,
                FastColor.ARGB32.opaque(rgb(bone.getName(), lightPass)));
        for (GeoCube cube : cubes) {
            pose.pushPose();
            renderCube(pose, cube, buffer, light, packedOverlay, tint);
            pose.popPose();
        }
    }

    @Override
    public void createVerticesOfQuad(GeoQuad quad, Matrix4f poseState, Vector3f normal, VertexConsumer buffer,
            int packedLight, int packedOverlay, int colour) {
        super.createVerticesOfQuad(quad, poseState, this.normal == null ? normal : this.normal, buffer, packedLight,
                packedOverlay, colour);
    }
    //?} else {
    /*@Override
    public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        List<GeoCube> cubes = cubes(bone);
        if (cubes.isEmpty()) {
            return;
        }
        int light = light(bone, packedLight);
        chooseNormal(bone);
        boolean unlit = unlit(bone);
        int rgb = rgb(bone.getName(), lightPass);
        float r = (unlit ? channel(UNLIT_RGB, 16) : red) * channel(rgb, 16);
        float g = (unlit ? channel(UNLIT_RGB, 8) : green) * channel(rgb, 8);
        float b = (unlit ? channel(UNLIT_RGB, 0) : blue) * channel(rgb, 0);
        for (GeoCube cube : cubes) {
            pose.pushPose();
            renderCube(pose, cube, buffer, light, packedOverlay, r, g, b, alpha);
            pose.popPose();
        }
    }

    @Override
    public void createVerticesOfQuad(GeoQuad quad, Matrix4f poseState, Vector3f normal, VertexConsumer buffer,
            int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        super.createVerticesOfQuad(quad, poseState, this.normal == null ? normal : this.normal, buffer, packedLight,
                packedOverlay, red, green, blue, alpha);
    }

    private static float channel(int argb, int shift) {
        return (argb >> shift & 0xFF) / 255f;
    }
    *///?}

    /**
     * La passata delle luci (design M4 §16): ridisegna con la maschera luminosa, e con il tipo di disegno che il
     * renderer da' al modello (come {@code defaultRender}: se la prima passata cambia, questa la segue), i cubi accesi
     * del modello appena disegnato. Le luci di ogni osso ({@link GeoSuitRenderer#lit}) decidono con che luce e che
     * colore:
     * <ul>
     * <li>accese, a luce piena e con il colore che il renderer da' al modello;</li>
     * <li>spente, con la luce del posto e un colore scuro ({@link GeoSuitRenderer#UNLIT_RGB}). I cubi si ridisegnano lo
     * stesso, perche' i texel accesi sono dipinti rossi anche nell'atlante: saltandoli, di giorno le luci spente
     * resterebbero come quelle accese (design exoframe pesante §12.8).</li>
     * </ul>
     * I cubi senza texel accesi si saltano, perche' la maschera non ci disegnerebbe nulla (design moduli §15.2); mai
     * nascondendo il loro osso con {@code setHidden}, che nasconde anche i figli e resta fino al disegno dopo.
     * <p>
     * Funziona perche' i texel accesi della maschera hanno i colori dell'atlante e una trasparenza solo 0 o 255, e il
     * tipo del modello da' la stessa profondita': dove la maschera e' accesa la passata ridisegna sopra il modello gli
     * stessi colori, a luce piena o scuri, altrove non disegna nulla. Regge se il lotto delle luci arriva alla scheda
     * dopo quello del modello e con lo stesso stato: il gioco base disegna il modello quando si chiede il buffer delle
     * luci, e {@code endBatch} disegna subito le luci. E' l'ultimo strato: dopo la sua richiesta il buffer del modello
     * non si usa piu', quindi uno strato nuovo va aggiunto prima e chiede il suo buffer. Mai
     * {@code AutoGlowingGeoLayer} ne' {@code AutoGlowingTexture}, nemmeno in futuro: la maschera ha il nome che
     * {@code AutoGlowingTexture} cerca, e il suo ritaglio riporterebbe le luci spente dopo una ricarica delle risorse
     * (design M4 §16). Un'eccezione di questa passata arriva, come una del disegno della tuta, ai chiamanti del
     * renderer ({@code SuitDraw}, {@code FirstPersonArm}), che la scrivono una volta nel log
     * ({@code Suit rendering failed}); la tuta resta, senza le luci o con una parte di esse.
     */
    private static final class GlowLayer extends GeoRenderLayer<SuitModelItem> {
        private final GeoSuitRenderer suit;

        GlowLayer(GeoSuitRenderer suit) {
            super(suit);
            this.suit = suit;
        }

        @Override
        public void render(PoseStack poseStack, SuitModelItem animatable, BakedGeoModel bakedModel,
                RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick,
                int packedLight, int packedOverlay) {
            if (renderType == null) {
                return; // GeckoLib non ha disegnato il modello: niente luci
            }
            RenderType glow = suit.getRenderType(animatable, suit.mask, bufferSource, partialTick);
            int colour = suit.getRenderColor(animatable, partialTick, packedLight).argbInt();
            suit.lightPass = true;
            try {
                //? if >=1.21 {
                suit.reRender(bakedModel, poseStack, bufferSource, animatable, glow, bufferSource.getBuffer(glow),
                        partialTick, packedLight, OverlayTexture.NO_OVERLAY, colour);
                //?} else {
                /*suit.reRender(bakedModel, poseStack, bufferSource, animatable, glow, bufferSource.getBuffer(glow),
                        partialTick, packedLight, OverlayTexture.NO_OVERLAY, channel(colour, 16), channel(colour, 8),
                        channel(colour, 0), channel(colour, 24));
                *///?}
            } finally {
                suit.lightPass = false;
            }
            // il lotto delle luci subito, dietro quello del modello; con il contorno dell'effetto minecraft:glowing il
            // buffer e' un OutlineBufferSource, e resta l'ordine del gioco base
            if (bufferSource instanceof MultiBufferSource.BufferSource batch) {
                batch.endBatch(glow);
            }
        }
    }
}
