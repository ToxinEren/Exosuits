package com.toxineren.exoframes.compat.impl.client;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.toxineren.exoframes.compat.impl.SuitModelItem;
import com.toxineren.exoframes.core.frame.FrameBuild;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.loading.FileLoader;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import software.bernie.geckolib.loading.object.GeometryTree;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

/**
 * Il banco dei test sui renderer della tuta e dei moduli, senza il gioco. Il costruttore di {@code GeoArmorRenderer}
 * chiama {@code Minecraft.getInstance()}, quindi il renderer nasce da {@code Unsafe.allocateInstance}, senza
 * costruttore, e cio' che i metodi leggono si mette per riflessione. La geometria si carica come la carica il gioco,
 * nella cache di GeckoLib, che la prova alla fine lascia vuota ({@link #forget}); una passata intera
 * ({@link #pass}) e' il metodo di GeckoLib che rifa' posa, visibilita' e cubi, e i vertici arrivano a un buffer che li
 * annota.
 */
final class RendererBench {
    /** La luce del posto nei disegni di prova: 5 dai blocchi, 10 dal cielo. */
    static final int PLACE_LIGHT = LightTexture.pack(5, 10);

    private static final Map<ResourceLocation, BakedGeoModel> LOADED = new HashMap<>();

    private RendererBench() {
    }

    static void forget() throws ReflectiveOperationException {
        LOADED.clear();
        set(GeckoLibCache.class, "MODELS", null, Map.of());
    }

    /** Il modello di base con la testa girata: in giu' (negativo: in su), imbardata e rollio, in gradi. */
    static HumanoidModel<LivingEntity> baseModel(double downDeg, double yawDeg, double rollDeg) {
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

    /** L'oggetto senza costruttore, da {@code sun.misc.Unsafe} letto per nome. */
    static <T> T allocate(Class<T> type) throws ReflectiveOperationException {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        return type.cast(unsafeClass.getMethod("allocateInstance", Class.class).invoke(unsafe, type));
    }

    /** Il valore di un campo, anche privato; con {@code target} null e' statico. */
    static void set(Class<?> owner, String name, Object target, Object value) throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    /** Un renderer senza costruttore, pronto per {@link #pass}, con quel modello e quelle risorse. */
    static <T extends GeoSuitRenderer> T drawing(Class<T> type, FrameBuild build, GeoModel<SuitModelItem> model,
            ResourceLocation mask, List<String> bones, ResourceProvider resources)
            throws ReflectiveOperationException {
        T renderer = allocate(type);
        for (Field part : HumanoidModel.class.getDeclaredFields()) {
            if (part.getType() == ModelPart.class) {
                set(HumanoidModel.class, part.getName(), renderer, new ModelPart(List.of(), Map.of()));
            }
        }
        set(GeoArmorRenderer.class, "model", renderer, model);
        set(GeoSuitRenderer.class, "build", renderer, build);
        set(GeoSuitRenderer.class, "mask", renderer, mask);
        set(GeoSuitRenderer.class, "boneNames", renderer, bones);
        set(GeoSuitRenderer.class, "resources", renderer, resources);
        set(GeoSuitRenderer.class, "reportedMissing", renderer, new HashSet<String>());
        return renderer;
    }

    /** Il nome dei file di una corporatura. */
    static String name(FrameBuild build) {
        return build == FrameBuild.HEAVY ? "exoframe_heavy" : "exoframe";
    }

    static InputStream open(String path) {
        InputStream in = RendererBench.class.getResourceAsStream("/assets/redstone_exoframes/" + path);
        assertNotNull(in, "missing resource: " + path);
        return in;
    }

    static BufferedImage maskOf(FrameBuild build) throws IOException {
        try (InputStream in = open("textures/entity/" + name(build) + "_glowmask.png")) {
            return ImageIO.read(in);
        }
    }

    /** La geometria del file, letta da capo come a ogni ricarica delle risorse: GeckoLib ne da' una nuova. */
    static BakedGeoModel load(ResourceLocation geometry) throws ReflectiveOperationException {
        return load(geometry, () -> open(geometry.getPath()));
    }

    /** La stessa, da un altro testo al posto del file. */
    static BakedGeoModel load(ResourceLocation geometry, JsonObject json) throws ReflectiveOperationException {
        byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
        return load(geometry, () -> new ByteArrayInputStream(bytes));
    }

    private static BakedGeoModel load(ResourceLocation geometry, IoSupplier<InputStream> file)
            throws ReflectiveOperationException {
        ResourceManager files = (ResourceManager) Proxy.newProxyInstance(RendererBench.class.getClassLoader(),
                new Class<?>[] {ResourceManager.class}, (self, method, args) -> new Resource(null, file));
        BakedGeoModel model = BakedModelFactory.getForNamespace(geometry.getNamespace())
                .constructGeoModel(GeometryTree.fromModel(FileLoader.loadModelFile(geometry, files)));
        put(geometry, model);
        return model;
    }

    /** Mette nella cache una geometria gia' caricata. */
    static void put(ResourceLocation geometry, BakedGeoModel model) throws ReflectiveOperationException {
        LOADED.put(geometry, model);
        set(GeckoLibCache.class, "MODELS", null, LOADED);
        try {
            set(Class.forName("software.bernie.geckolib.GeckoLib"), "hasInitialized", null, true);
        } catch (ClassNotFoundException | NoSuchFieldException e) {
            // in GeckoLib 4.9 la cache non chiede se la libreria e' partita
        }
    }

    /**
     * Le due passate di un disegno sul modello di base dato: la seconda con il segno che mette lo strato delle luci.
     */
    static Drawing draw(GeoSuitRenderer renderer, HumanoidModel<?> base, ResourceLocation geometry)
            throws ReflectiveOperationException {
        set(GeoArmorRenderer.class, "baseModel", renderer, base);
        PoseStack pose = new PoseStack();
        set(GeoSuitRenderer.class, "up", renderer, GeoSuitRenderer.up(pose));
        BakedGeoModel model = renderer.getGeoModel().getBakedModel(geometry);
        List<Face> first = pass(renderer, model, pose);
        set(GeoSuitRenderer.class, "lightPass", renderer, true);
        List<Face> lights = pass(renderer, model, pose);
        set(GeoSuitRenderer.class, "lightPass", renderer, false);
        return new Drawing(first, lights);
    }

    /**
     * Una passata con il metodo di GeckoLib che rifa' posa, visibilita' e cubi, {@code reRender}, e le facce che ne
     * escono. Il colore e' di quattro float in GeckoLib 4.8 e di un intero in 4.9, negli argomenti e nei vertici.
     */
    private static List<Face> pass(GeoSuitRenderer renderer, BakedGeoModel model, PoseStack pose)
            throws ReflectiveOperationException {
        List<Object[]> vertices = new ArrayList<>();
        VertexConsumer buffer = (VertexConsumer) Proxy.newProxyInstance(RendererBench.class.getClassLoader(),
                new Class<?>[] {VertexConsumer.class}, (self, method, args) -> {
                    vertices.add(args);
                    return null;
                });
        Method reRender = Arrays.stream(GeoRenderer.class.getMethods())
                .filter(method -> method.getName().equals("reRender")).findFirst().orElseThrow();
        List<Object> args = new ArrayList<>(Arrays.asList(model, pose, null, null, null, buffer, 0f, PLACE_LIGHT,
                OverlayTexture.NO_OVERLAY));
        args.addAll(reRender.getParameterCount() == args.size() + 1 ? List.of(-1) : List.of(1f, 1f, 1f, 1f));
        reRender.invoke(renderer, args.toArray());

        List<Face> faces = new ArrayList<>();
        for (int at = 0; at < vertices.size(); at += 4) {
            List<Float> corners = new ArrayList<>();
            for (Object[] vertex : vertices.subList(at, at + 4)) {
                // in fondo ci sono sempre u, v, overlay, luce e i tre numeri della normale
                corners.addAll(List.of((Float) vertex[0], (Float) vertex[1], (Float) vertex[2],
                        (Float) vertex[vertex.length - 7], (Float) vertex[vertex.length - 6]));
            }
            Object[] first = vertices.get(at);
            int rgb = first[3] instanceof Integer argb ? argb & 0xFFFFFF
                    : channel(first[3]) << 16 | channel(first[4]) << 8 | channel(first[5]);
            List<Float> normal = List.of((Float) first[first.length - 3], (Float) first[first.length - 2],
                    (Float) first[first.length - 1]);
            faces.add(new Face(corners, rgb, (Integer) first[first.length - 4], normal));
        }
        return faces;
    }

    private static int channel(Object value) {
        return Math.round((Float) value * 255);
    }

    static List<List<Float>> corners(List<Face> faces) {
        return faces.stream().map(Face::corners).toList();
    }

    /** La prima faccia diversa fra due passate, o una stringa vuota se sono uguali. */
    static String difference(List<?> wanted, List<?> drawn) {
        for (int i = 0; i < Math.min(wanted.size(), drawn.size()); i++) {
            if (!wanted.get(i).equals(drawn.get(i))) {
                return "face " + i + ": " + drawn.get(i) + " instead of " + wanted.get(i);
            }
        }
        return wanted.size() == drawn.size() ? "" : drawn.size() + " faces instead of " + wanted.size();
    }

    /** Una faccia disegnata: x, y, z, u e v dei suoi quattro vertici, il colore, la luce e la normale. */
    record Face(List<Float> corners, int rgb, int light, List<Float> normal) {
    }

    /** Le facce delle due passate di un disegno, nell'ordine in cui arrivano al buffer. */
    record Drawing(List<Face> suit, List<Face> lights) {
    }

    /** Le risorse del gioco ridotte alla maschera, che si cambia come fa una ricarica; conta quante volte si legge. */
    static final class MaskFile implements ResourceProvider {
        BufferedImage image; // null: il file non c'e'
        int reads;

        MaskFile(BufferedImage image) {
            this.image = image;
        }

        @Override
        public Optional<Resource> getResource(ResourceLocation location) {
            reads++;
            return image == null ? Optional.empty() : Optional.of(new Resource(null, this::png));
        }

        private InputStream png() throws IOException {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "png", out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}
