package com.toxineren.exoframes.compat.impl.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.toxineren.exoframes.core.frame.FrameBuild;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.junit.jupiter.api.Test;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * Il limite della testa della tuta (design exoframe pesante §3.2, §10.3): il renderer del pesante copia la testa dal
 * modello di base come fa GeckoLib e poi non la lascia guardare in giu' oltre 20 gradi; verso l'alto e di lato resta
 * com'e', e il modello di base non si tocca. Il renderer del telaio di oggi copia la testa intera. Il test chiama il
 * metodo vero del renderer, {@code applyBaseTransformations}, e non solo la funzione del limite: un renderer che si
 * dimentica di chiamare il limite lo fa fallire (design exoframe pesante §10.3).
 * <p>
 * Gira senza il gioco. Il costruttore di {@code GeoArmorRenderer} chiama {@code Minecraft.getInstance()}, quindi il
 * renderer nasce da {@code Unsafe.allocateInstance}, senza costruttore, con l'osso della testa ({@code head}, protetto
 * in {@code GeoArmorRenderer}) e la corporatura ({@code build}) messi per riflessione; gli altri campi restano vuoti,
 * e GeckoLib copia solo le ossa che ci sono. Il modello di base e' un {@code HumanoidModel} fatto da una radice con le
 * sette parti, vuote. Guardare in giu' e' una xRot positiva della parte, che GeckoLib copia nell'osso con il segno
 * cambiato: una rotX negativa. Il test sta nel package del renderer, da cui il metodo protetto si chiama.
 */
class SuitRendererImplTest {
    /** Lo scarto ammesso sugli angoli calcolati, in radianti. */
    private static final double TOLERANCE = 1e-5;

    /** Il beccheggio a cui il pesante ferma la testa (design exoframe pesante §3.2). */
    private static final double HEAVY_LIMIT_DEG = 20;

    @Test
    void heavyRendererHoldsTheHeadAtTwentyDegreesDown() throws ReflectiveOperationException {
        HumanoidModel<LivingEntity> base = baseModel(60, 30, 10);
        GeoBone heavy = headAfter(FrameBuild.HEAVY, base);
        GeoBone standard = headAfter(FrameBuild.STANDARD, base);

        assertEquals(Math.toRadians(-HEAVY_LIMIT_DEG), heavy.getRotX(), TOLERANCE, "pitch of the heavy head");
        assertEquals(standard.getRotY(), heavy.getRotY(), "yaw of the heavy head, as the standard renderer gives it");
        assertEquals(standard.getRotZ(), heavy.getRotZ(), "roll of the heavy head, as the standard renderer gives it");
        assertEquals((float) Math.toRadians(60), base.head.xRot, "pitch of the base model's head");
        assertEquals((float) Math.toRadians(30), base.head.yRot, "yaw of the base model's head");
        assertEquals((float) Math.toRadians(10), base.head.zRot, "roll of the base model's head");
    }

    @Test
    void heavyRendererLeavesSmallerPitchesAndUpwardsAlone() throws ReflectiveOperationException {
        // in giu' 20, 10 e 0; in su 30 e 90
        for (double down : new double[] {20, 10, 0, -30, -90}) {
            HumanoidModel<LivingEntity> base = baseModel(down, 0, 0);
            GeoBone heavy = headAfter(FrameBuild.HEAVY, base);
            assertEquals(-base.head.xRot, heavy.getRotX(), TOLERANCE, "pitch of the heavy head at " + down + " down");
        }
    }

    @Test
    void standardRendererKeepsTheFullPitch() throws ReflectiveOperationException {
        GeoBone standard = headAfter(FrameBuild.STANDARD, baseModel(60, 0, 0));
        assertEquals(Math.toRadians(-60), standard.getRotX(), TOLERANCE, "pitch of the standard head");
    }

    /** Il modello di base con la testa girata: in giu' (negativo: in su), imbardata e rollio, in gradi. */
    private static HumanoidModel<LivingEntity> baseModel(double downDeg, double yawDeg, double rollDeg) {
        Map<String, ModelPart> parts = new HashMap<>();
        for (String name : List.of("head", "hat", "body", "right_arm", "left_arm", "right_leg", "left_leg")) {
            parts.put(name, new ModelPart(List.of(), Map.of()));
        }
        HumanoidModel<LivingEntity> model = new HumanoidModel<>(new ModelPart(List.of(), parts));
        model.head.xRot = (float) Math.toRadians(downDeg);
        model.head.yRot = (float) Math.toRadians(yawDeg);
        model.head.zRot = (float) Math.toRadians(rollDeg);
        return model;
    }

    /** L'osso della testa dopo il metodo vero del renderer della corporatura data, con quel modello di base. */
    private static GeoBone headAfter(FrameBuild build, HumanoidModel<?> base) throws ReflectiveOperationException {
        GeoBone head = new GeoBone(null, "armorHead", false, null, null, null);
        SuitRendererImpl renderer = allocate();
        set(GeoArmorRenderer.class, "head", renderer, head);
        set(SuitRendererImpl.class, "build", renderer, build);
        renderer.applyBaseTransformations(base);
        return head;
    }

    /** Un renderer senza costruttore (vedi il Javadoc della classe), da {@code sun.misc.Unsafe} letto per nome. */
    private static SuitRendererImpl allocate() throws ReflectiveOperationException {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        return SuitRendererImpl.class.cast(
                unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, SuitRendererImpl.class));
    }

    private static void set(Class<?> owner, String name, Object target, Object value)
            throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }
}
