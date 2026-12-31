package com.toxineren.exoframes.compat;

import com.toxineren.exoframes.compat.impl.ArmorMaterialsImpl;
import com.toxineren.exoframes.compat.impl.DamageClassifierImpl;
import com.toxineren.exoframes.compat.impl.EntityMotionImpl;
import com.toxineren.exoframes.compat.impl.FrameAttributesImpl;
import com.toxineren.exoframes.compat.impl.FrameStateAccessImpl;
import com.toxineren.exoframes.compat.impl.GameTestsImpl;
import com.toxineren.exoframes.compat.impl.ItemDataAccessImpl;
import com.toxineren.exoframes.compat.impl.NetImpl;
import com.toxineren.exoframes.compat.impl.PlatformImpl;
import com.toxineren.exoframes.compat.impl.PresetAccessImpl;
import com.toxineren.exoframes.compat.impl.SuitAssetsImpl;

/**
 * Punto di accesso unico alle interfacce di compat/: ogni accessor restituisce il singleton dell'unica
 * implementazione in compat/impl, creato alla prima chiamata (idioma del holder, sicuro tra thread).
 */
public final class Compat {
    private Compat() {
    }

    public static Platform platform() {
        return PlatformHolder.INSTANCE;
    }

    public static ItemDataAccess itemData() {
        return ItemDataHolder.INSTANCE;
    }

    public static ArmorMaterials armorMaterials() {
        return ArmorMaterialsHolder.INSTANCE;
    }

    public static Net net() {
        return NetHolder.INSTANCE;
    }

    public static FrameAttributes attributes() {
        return AttributesHolder.INSTANCE;
    }

    public static DamageClassifier damage() {
        return DamageHolder.INSTANCE;
    }

    public static FrameStateAccess frameState() {
        return FrameStateHolder.INSTANCE;
    }

    public static GameTests gameTests() {
        return GameTestsHolder.INSTANCE;
    }

    public static SuitAssets suitAssets() {
        return SuitAssetsHolder.INSTANCE;
    }

    public static PresetAccess presets() {
        return PresetsHolder.INSTANCE;
    }

    public static EntityMotion entityMotion() {
        return EntityMotionHolder.INSTANCE;
    }

    private static final class PlatformHolder {
        static final Platform INSTANCE = new PlatformImpl();
    }

    private static final class ItemDataHolder {
        static final ItemDataAccess INSTANCE = new ItemDataAccessImpl();
    }

    private static final class ArmorMaterialsHolder {
        static final ArmorMaterials INSTANCE = new ArmorMaterialsImpl();
    }

    private static final class NetHolder {
        static final Net INSTANCE = new NetImpl();
    }

    private static final class AttributesHolder {
        static final FrameAttributes INSTANCE = new FrameAttributesImpl();
    }

    private static final class DamageHolder {
        static final DamageClassifier INSTANCE = new DamageClassifierImpl();
    }

    private static final class FrameStateHolder {
        static final FrameStateAccess INSTANCE = new FrameStateAccessImpl();
    }

    private static final class GameTestsHolder {
        static final GameTests INSTANCE = new GameTestsImpl();
    }

    private static final class SuitAssetsHolder {
        static final SuitAssets INSTANCE = new SuitAssetsImpl();
    }

    private static final class PresetsHolder {
        static final PresetAccess INSTANCE = new PresetAccessImpl();
    }

    private static final class EntityMotionHolder {
        static final EntityMotion INSTANCE = new EntityMotionImpl();
    }
}
