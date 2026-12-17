package com.toxineren.exoframes.content;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.entity.ExoframeEntity;
import com.toxineren.exoframes.frame.SuitSize;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Tipi di entita' della mod. */
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(RedstoneExoframes.MOD_ID, Registries.ENTITY_TYPE);

    /** Altezza dell'entita' telaio: quella della tuta in piedi, 1,8 * {@link SuitSize#HEIGHT_SCALE} = 2,97. */
    private static final float EXOFRAME_HEIGHT = 1.8f * SuitSize.HEIGHT_SCALE;

    /**
     * Il telaio piazzato: riquadro della tuta in piedi ({@link SuitSize#WIDTH} x 2,97), immune al fuoco, tracciato dai
     * client entro 10 chunk.
     */
    public static final RegistrySupplier<EntityType<ExoframeEntity>> EXOFRAME = ENTITY_TYPES.register("exoframe",
            () -> EntityType.Builder.<ExoframeEntity>of(ExoframeEntity::new, MobCategory.MISC)
                    .sized(SuitSize.WIDTH, EXOFRAME_HEIGHT)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("exoframe"));

    /**
     * Il pesante piazzato (design exoframe pesante §2.2, §2.3): la stessa classe e le stesse proprieta' del telaio di
     * oggi, con il riquadro del pesante in piedi (0,8 x 4,95). Il tipo porta la corporatura ai client con il pacchetto
     * di spawn; chi crea l'entita' lo sceglie dal record ({@link #type}).
     */
    public static final RegistrySupplier<EntityType<ExoframeEntity>> HEAVY_EXOFRAME = ENTITY_TYPES.register(
            "heavy_exoframe",
            () -> EntityType.Builder.<ExoframeEntity>of(ExoframeEntity::new, MobCategory.MISC)
                    .sized(FrameBuild.HEAVY.width(), FrameBuild.HEAVY.standingHeight())
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build("heavy_exoframe"));

    private ModEntities() {
    }

    public static void register() {
        ENTITY_TYPES.register();
    }

    /** Il tipo dell'entita' di un telaio piazzato della corporatura data. */
    public static RegistrySupplier<EntityType<ExoframeEntity>> type(FrameBuild build) {
        return switch (build) {
            case STANDARD -> EXOFRAME;
            case HEAVY -> HEAVY_EXOFRAME;
        };
    }

    /** La corporatura del tipo di entita': {@link FrameBuild#HEAVY} per quello del pesante, se no quella di oggi. */
    public static FrameBuild buildOf(EntityType<?> type) {
        return type == HEAVY_EXOFRAME.get() ? FrameBuild.HEAVY : FrameBuild.STANDARD;
    }
}
