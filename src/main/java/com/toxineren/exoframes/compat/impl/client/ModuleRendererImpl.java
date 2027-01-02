package com.toxineren.exoframes.compat.impl.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.ModuleBones;
import com.toxineren.exoframes.compat.ModuleBones.Bone;
import com.toxineren.exoframes.compat.ModuleBones.Part;
import com.toxineren.exoframes.compat.client.ModuleBoneRules;
import com.toxineren.exoframes.compat.client.OpeningBones;
import com.toxineren.exoframes.compat.client.SuitBoneRules;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.compat.impl.SuitModelItem;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

/**
 * Il renderer dei moduli sulla tuta (design moduli §15.1), un secondo disegno che {@code ClientCompat} chiama subito
 * dopo quello della tuta ({@link SuitRendererImpl}) se la vista ha un modulo da disegnare ({@link #draws}): la tuta e'
 * gia' sullo schermo anche se questo lancia. Ce n'e' uno per corporatura, con la geometria, l'atlante e la maschera dei
 * moduli di quella. Le facce non stanno mai alla stessa profondita' di quelle della tuta, quindi l'ordine fra i due non
 * conta, e ciascuno chiude le sue luci.
 * <p>
 * Comportamento: quali ossa si vedono, di che colore e con che luci lo decide {@link ModuleBoneRules}, qui solo
 * applicato. Posa e limite della testa sono quelli della base ({@link GeoSuitRenderer}), gli stessi della tuta, e senza
 * quel limite il visore del pesante si staccherebbe dall'elmo di chi guarda in giu'. Quando la tuta si apre il modulo
 * si muove con il suo pezzo ({@link OpeningBones#ofModule}).
 */
public final class ModuleRendererImpl extends GeoSuitRenderer {
    private static final SuitView BARE = new SuitView(Map.of());

    private final ResourceLocation geometry;
    /** Le ossa dei moduli della corporatura, per nome. */
    private final Map<String, Bone> moduleBones;

    private SuitView view = BARE;
    private PieceSlot arm; // null: la tuta intera
    private SuitOpening.Pose opening = SuitOpening.Pose.REST;

    // I nomi delle ossa con almeno un cubo nella geometria caricata, che cambia a ogni ricarica delle risorse.
    private BakedGeoModel loaded;
    private Set<String> withCubes = Set.of();

    /** Il renderer dei moduli di una corporatura. */
    public ModuleRendererImpl(FrameBuild build) {
        this(build, switch (Objects.requireNonNull(build, "build must not be null")) {
            case STANDARD -> "exoframe_modules";
            case HEAVY -> "exoframe_heavy_modules";
        });
    }

    private ModuleRendererImpl(FrameBuild build, String name) {
        super(build, new Model(name), Ids.of("textures/entity/" + name + "_glowmask.png"),
                ModuleBones.of(build).stream().map(Bone::name).toList());
        this.geometry = Model.geometry(name);
        this.moduleBones = byName(build);
    }

    private static Map<String, Bone> byName(FrameBuild build) {
        return ModuleBones.of(build).stream().collect(Collectors.toUnmodifiableMap(Bone::name, Function.identity()));
    }

    /**
     * True se c'e' un modulo da disegnare nella vista, che e' della corporatura di questo renderer, intera o del solo
     * braccio {@code arm}: uno che si vede, con dei cubi nella geometria caricata
     * ({@link ModuleBoneRules#drawsSomething}). Se e' falso il disegno non si chiama, e costa come una tuta senza
     * moduli.
     */
    public boolean draws(SuitView view, PieceSlot arm) {
        BakedGeoModel model = GeckoLibCache.getBakedModels().get(geometry);
        if (model != loaded) {
            Set<String> names = new HashSet<>();
            if (model != null) {
                collectBonesWithCubes(model.topLevelBones(), names);
            }
            withCubes = names;
            loaded = model;
        }
        return ModuleBoneRules.drawsSomething(view, arm, withCubes::contains);
    }

    private static void collectBonesWithCubes(List<GeoBone> bones, Set<String> names) {
        for (GeoBone bone : bones) {
            if (!bone.getCubes().isEmpty()) {
                names.add(bone.getName());
            }
            collectBonesWithCubes(bone.getChildBones(), names);
        }
    }

    /**
     * Disegna i moduli della vista nella posa di {@code base}, con gli argomenti di {@code SuitRenderer#render}; con
     * {@code arm}, uno dei due bracci, solo i suoi (la prima persona), e con null tutti.
     */
    public void render(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
            int packedLight, float partialTick, SuitView view, PieceSlot arm, SuitOpening.Pose opening) {
        this.view = Objects.requireNonNull(view, "view must not be null");
        this.arm = arm;
        this.opening = Objects.requireNonNull(opening, "opening must not be null");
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
        return ModuleBoneRules.visible(moduleBones.get(bone), view, arm);
    }

    @Override
    protected int rgb(String bone, boolean lights) {
        Bone module = moduleBones.get(bone);
        return module == null ? SuitBoneRules.WHITE : ModuleBoneRules.rgb(module, view, lights);
    }

    @Override
    protected boolean lit(String bone) {
        Bone module = moduleBones.get(bone);
        return module != null && ModuleBoneRules.lit(module, view);
    }

    @Override
    protected boolean fullColour(String bone) {
        Bone module = moduleBones.get(bone);
        return module != null && ModuleBoneRules.fullColour(module);
    }

    /**
     * La posa che da' la base, e sopra il movimento del pezzo di ogni modulo mentre la tuta si apre: tutte le ossa dei
     * moduli, a ogni passata, anche a zero, perche' sono le stesse per ogni tuta della corporatura e tengono cio' che
     * si e' scritto.
     */
    @Override
    protected void applyBaseTransformations(HumanoidModel<?> baseModel) {
        super.applyBaseTransformations(baseModel);
        for (Bone module : ModuleBones.of(build)) {
            if (module.part() != Part.BODY) {
                continue; // le parti stanno sotto il modulo, e lo seguono
            }
            getGeoModel().getBone(module.name()).ifPresent(bone -> {
                GeoBone parent = bone.getParent();
                OpeningBones.Move move = OpeningBones.ofModule(module.slot(), build, opening,
                        bone.getPivotX() - parent.getPivotX(), bone.getPivotY() - parent.getPivotY(),
                        bone.getPivotZ() - parent.getPivotZ());
                bone.updatePosition(move.posX(), move.posY(), move.posZ());
                bone.updateRotation(move.rotX(), 0f, move.rotZ());
            });
        }
    }

    /** I file dei moduli di una corporatura, accanto a quelli della sua tuta ({@link SuitModel}). */
    private static final class Model extends GeoModel<SuitModelItem> {
        /** Il file delle animazioni della tuta, vuoto: GeckoLib ne vuole uno per ogni modello. */
        private static final ResourceLocation ANIMATION = Ids.of("animations/exoframe.animation.json");

        private final ResourceLocation geometry;
        private final ResourceLocation texture;

        Model(String name) {
            geometry = geometry(name);
            texture = Ids.of("textures/entity/" + name + ".png");
        }

        static ResourceLocation geometry(String name) {
            return Ids.of("geo/" + name + ".geo.json");
        }

        @Override
        @SuppressWarnings("deprecation") // come in SuitModel
        public ResourceLocation getModelResource(SuitModelItem animatable) {
            return geometry;
        }

        @Override
        @SuppressWarnings("deprecation") // come in SuitModel
        public ResourceLocation getTextureResource(SuitModelItem animatable) {
            return texture;
        }

        @Override
        public ResourceLocation getAnimationResource(SuitModelItem animatable) {
            return ANIMATION;
        }
    }
}
