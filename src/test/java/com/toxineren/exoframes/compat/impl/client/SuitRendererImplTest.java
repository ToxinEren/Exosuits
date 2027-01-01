package com.toxineren.exoframes.compat.impl.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.toxineren.exoframes.compat.SuitBones;
import com.toxineren.exoframes.compat.client.OpeningBones;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.core.frame.SuitOpening.Pose;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.junit.jupiter.api.Test;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * La posa che il renderer da' alle ossa prima di disegnare: il limite della testa della tuta (design exoframe pesante
 * §3.2, §10.3) e la tuta che si apre (design M4 §23.4).
 * <ul>
 * <li>Il renderer del pesante copia la testa dal modello di base come fa GeckoLib e poi non la lascia guardare in giu'
 * oltre 20 gradi; verso l'alto e di lato resta com'e', e il modello di base non si tocca. Il renderer del telaio di
 * oggi copia la testa intera.</li>
 * <li>Le ossa sono le stesse per tutte le tute di una corporatura, e tengono cio' che si e' scritto: dopo una tuta
 * aperta una ferma deve averle tutte a riposo, e la passata delle luci, che rifa' la posa, deve ritrovare gli stessi
 * numeri.</li>
 * </ul>
 * Il test chiama il metodo vero del renderer, {@code applyBaseTransformations}, e non solo le funzioni del limite e del
 * movimento: un renderer che si dimentica di chiamarle lo fa fallire (design exoframe pesante §10.3).
 * <p>
 * Gira senza il gioco. Il costruttore di {@code GeoArmorRenderer} chiama {@code Minecraft.getInstance()}, quindi il
 * renderer nasce da {@code Unsafe.allocateInstance}, senza costruttore, e cio' che il metodo legge si mette per
 * riflessione ({@link #renderer}): la corporatura, il modello con le ossa che il movimento scrive, sotto i loro padri,
 * e la posa. Gli altri campi restano vuoti, e GeckoLib copia solo le ossa che ci sono. Il modello di base e' un
 * {@code HumanoidModel} fatto da una radice con le sette parti, vuote. Guardare in giu' e' una xRot positiva della
 * parte, che GeckoLib copia nell'osso con il segno cambiato: una rotX negativa. Il test sta nel package del renderer,
 * da cui il metodo protetto si chiama.
 */
class SuitRendererImplTest {
    /** Lo scarto ammesso sugli angoli calcolati, in radianti. */
    private static final double TOLERANCE = 1e-5;

    /** Il beccheggio a cui il pesante ferma la testa (design exoframe pesante §3.2). */
    private static final double HEAVY_LIMIT_DEG = 20;

    /** I numeri di un osso a riposo ({@link #numbers}); fra {@code Float} uno zero negativo non e' uguale. */
    private static final List<Float> REST = List.of(0f, 0f, 0f, 0f, 0f, 0f);

    /** I padri delle ossa che il movimento scrive, ciascuno con il campo di {@code GeoArmorRenderer} che lo tiene. */
    private static final Map<String, String> PARENTS = Map.of(SuitBones.ARMOR_HEAD, "head",
            SuitBones.ARMOR_RIGHT_ARM, "rightArm", SuitBones.ARMOR_LEFT_ARM, "leftArm");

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

    /** Una tuta ferma accanto a una aperta: lo stesso renderer disegna prima quella aperta, e poi quella ferma. */
    @Test
    void aStillSuitAfterAnOpenOneIsAtRest() throws ReflectiveOperationException {
        for (FrameBuild build : FrameBuild.values()) {
            SuitRendererImpl renderer = renderer(build);

            pose(renderer, baseModel(0, 0, 0), SuitOpening.still(build, 100)).forEach((bone, numbers) -> {
                if (build == FrameBuild.HEAVY || bone.startsWith("piece")) {
                    assertNotEquals(REST, numbers, "premise: " + build + " " + bone + " of the open suit");
                }
            });

            pose(renderer, baseModel(0, 0, 0), Pose.REST).forEach((bone, numbers) ->
                    assertEquals(REST, numbers, build + " " + bone + " of a still suit after an open one"));
        }
    }

    /** GeckoLib rifa' la posa due volte per disegno, per la tuta e per le luci: la seconda non si somma alla prima. */
    @Test
    void bothPassesWriteTheSameNumbers() throws ReflectiveOperationException {
        for (FrameBuild build : FrameBuild.values()) {
            SuitRendererImpl renderer = renderer(build);
            Pose half = SuitOpening.still(build, 50);

            Map<String, List<Float>> suit = pose(renderer, baseModel(0, 0, 0), half);

            assertNotEquals(REST, suit.get("pieceRightArm_s0_p1"), "premise: " + build + " half open");
            assertEquals(suit, pose(renderer, baseModel(0, 0, 0), half), build + " in the pass of the lights");
        }
    }

    /**
     * Con le braccia del corpo gia' girate e spostate, come in un colpo, le ossa di primo livello restano quelle di una
     * tuta ferma, e le loro figlie si aprono come con le braccia giu': i due movimenti si sommano.
     */
    @Test
    void theOpeningAddsToTheArmPose() throws ReflectiveOperationException {
        HumanoidModel<LivingEntity> swinging = baseModel(0, 0, 0);
        swinging.rightArm.setPos(-4f, 3f, 1f);
        swinging.rightArm.setRotation(-1.2f, 0.3f, 0.1f);
        swinging.leftArm.setPos(6f, 3.5f, -1f);
        swinging.leftArm.setRotation(0.5f, 0.2f, -0.1f);
        for (FrameBuild build : FrameBuild.values()) {
            SuitRendererImpl renderer = renderer(build);
            Pose open = SuitOpening.still(build, 100);
            Map<String, List<Float>> armsDown = pose(renderer, baseModel(0, 0, 0), open);
            pose(renderer, swinging, Pose.REST);
            List<Float> right = numbers(bone(renderer, SuitBones.ARMOR_RIGHT_ARM));
            List<Float> left = numbers(bone(renderer, SuitBones.ARMOR_LEFT_ARM));

            assertNotEquals(REST, right, "premise: the right arm of the body swings");
            assertNotEquals(REST, armsDown.get("pieceRightArm_s0_p1"), "premise: " + build + " open");

            assertEquals(armsDown, pose(renderer, swinging, open), build + " opening with the arms swinging");

            assertEquals(right, numbers(bone(renderer, SuitBones.ARMOR_RIGHT_ARM)), build + " right arm of the body");
            assertEquals(left, numbers(bone(renderer, SuitBones.ARMOR_LEFT_ARM)), build + " left arm of the body");
        }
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
        SuitRendererImpl renderer = renderer(build);
        pose(renderer, base, Pose.REST);
        return bone(renderer, SuitBones.ARMOR_HEAD);
    }

    /**
     * Le ossa del movimento, per nome, con i loro numeri dopo una passata del renderer: il metodo vero, con quel
     * modello di base e la tuta aperta cosi'.
     */
    private static Map<String, List<Float>> pose(SuitRendererImpl renderer, HumanoidModel<?> base, Pose opening)
            throws ReflectiveOperationException {
        set(SuitRendererImpl.class, "opening", renderer, opening);
        renderer.applyBaseTransformations(base);
        Map<String, List<Float>> posed = new LinkedHashMap<>();
        for (String name : OpeningBones.BONES) {
            posed.put(name, numbers(bone(renderer, name)));
        }
        return posed;
    }

    /** Spostamento e rotazione di un osso, sui tre assi. */
    private static List<Float> numbers(GeoBone bone) {
        return List.of(bone.getPosX(), bone.getPosY(), bone.getPosZ(), bone.getRotX(), bone.getRotY(), bone.getRotZ());
    }

    private static GeoBone bone(SuitRendererImpl renderer, String name) {
        return renderer.getGeoModel().getBone(name).orElseThrow();
    }

    /**
     * Un renderer senza costruttore (vedi il Javadoc della classe) della corporatura data, con il suo modello e, sotto
     * i loro {@link #PARENTS}, le ossa di {@link OpeningBones#BONES}.
     */
    private static SuitRendererImpl renderer(FrameBuild build) throws ReflectiveOperationException {
        SuitRendererImpl renderer = allocate();
        SuitModel model = new SuitModel(build);
        set(SuitRendererImpl.class, "build", renderer, build);
        set(GeoArmorRenderer.class, "model", renderer, model);
        for (Map.Entry<String, String> parent : PARENTS.entrySet()) {
            GeoBone bone = new GeoBone(null, parent.getKey(), false, null, null, null);
            for (String name : OpeningBones.BONES) {
                // frameRightArm e pieceRightArm_s0_p1 stanno sotto armorRightArm; l'elmo sotto armorHead
                if (name.replace("Helmet", "Head").contains(parent.getKey().substring("armor".length()))) {
                    bone.getChildBones().add(new GeoBone(bone, name, false, null, null, null));
                }
            }
            model.getAnimationProcessor().registerGeoBone(bone);
            set(GeoArmorRenderer.class, parent.getValue(), renderer, bone);
        }
        return renderer;
    }

    /** L'oggetto senza costruttore, da {@code sun.misc.Unsafe} letto per nome. */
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
