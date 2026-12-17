package com.toxineren.exoframes.compat.impl.client;

import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.impl.SuitModelItem;
import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * Il modello GeckoLib della tuta di una corporatura: geometria e texture della corporatura, generate da tools/art
 * ({@code geo/exoframe.geo.json} e {@code textures/entity/exoframe.png} per il telaio di oggi,
 * {@code geo/exoframe_heavy.geo.json} e {@code textures/entity/exoframe_heavy.png} per il pesante, design exoframe
 * pesante §2.3), e lo stesso file delle animazioni, vuoto. I percorsi sono espliciti perche' i file non seguono lo
 * schema per sottotipo di {@code DefaultedGeoModel} (la texture sta in {@code textures/entity/}, geometria e
 * animazioni no). Il package di {@link GeoModel} e i tre metodi astratti sono uguali in GeckoLib 4.8 e 4.9: nessuna
 * condizione di versione.
 */
public final class SuitModel extends GeoModel<SuitModelItem> {
    private static final ResourceLocation ANIMATION = Ids.of("animations/exoframe.animation.json");

    private final ResourceLocation model;
    private final ResourceLocation texture;

    public SuitModel(FrameBuild build) {
        this.model = switch (Objects.requireNonNull(build, "build must not be null")) {
            case STANDARD -> Ids.of("geo/exoframe.geo.json");
            case HEAVY -> Ids.of("geo/exoframe_heavy.geo.json");
        };
        this.texture = switch (build) {
            case STANDARD -> Ids.of("textures/entity/exoframe.png");
            case HEAVY -> Ids.of("textures/entity/exoframe_heavy.png");
        };
    }

    @Override
    @SuppressWarnings("deprecation") // deprecato in GeckoLib 4.9 a favore della forma con il renderer, ma resta astratto
    public ResourceLocation getModelResource(SuitModelItem animatable) {
        return model;
    }

    @Override
    @SuppressWarnings("deprecation") // deprecato in GeckoLib 4.9 a favore della forma con il renderer, ma resta astratto
    public ResourceLocation getTextureResource(SuitModelItem animatable) {
        return texture;
    }

    @Override
    public ResourceLocation getAnimationResource(SuitModelItem animatable) {
        return ANIMATION;
    }
}
