package com.toxineren.exoframes.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.toxineren.exoframes.compat.impl.client.ClientRenderHooksImpl;
import com.toxineren.exoframes.compat.impl.client.GuiEntityScaleImpl;
import com.toxineren.exoframes.compat.impl.client.ModuleRendererImpl;
import com.toxineren.exoframes.compat.impl.client.SuitRendererImpl;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;

/**
 * Punto di accesso alle cuciture solo client, con lo stesso idioma del holder di
 * {@link com.toxineren.exoframes.compat.Compat}: ogni accessor restituisce un singleton creato alla prima chiamata,
 * l'unica implementazione in compat/impl/client o, per il renderer della tuta, quello che sceglie il renderer della
 * corporatura (vedi {@link #suitRenderer}). Un server dedicato non deve mai caricare questa classe: la referenziano
 * solo i package client e gli entrypoint client di platform/ (regola 7 di tools/check_sources.sh).
 */
public final class ClientCompat {
    private ClientCompat() {
    }

    /**
     * Il renderer della tuta. A ogni chiamata di {@code render} e {@code renderArm} sceglie dalla corporatura della
     * vista ({@link SuitView#build}) il renderer GeckoLib di quella corporatura, uno per corporatura con il suo modello
     * e la sua maschera (design exoframe pesante §2.3), e dopo di lui, se la vista ha moduli da disegnare, quello dei
     * moduli di quella corporatura (design moduli §15.1). Ciascuno nasce al suo primo disegno e prende i modelli delle
     * entita' da Minecraft: i disegni vanno fatti sul thread di rendering, dopo il caricamento delle risorse.
     */
    public static SuitRenderer suitRenderer() {
        return SuitRendererHolder.INSTANCE;
    }

    /** Gli agganci ai renderer vanilla per loader (layer sul giocatore); da usare dall'init client. */
    public static ClientRenderHooks renderHooks() {
        return RenderHooksHolder.INSTANCE;
    }

    /** La scala delle entita' disegnate nell'interfaccia, come la applica il gioco base di ogni versione. */
    public static GuiEntityScale guiEntityScale() {
        return GuiEntityScaleHolder.INSTANCE;
    }

    private static final class SuitRendererHolder {
        static final SuitRenderer INSTANCE = new ByBuild();
    }

    private static final class RenderHooksHolder {
        static final ClientRenderHooks INSTANCE = new ClientRenderHooksImpl();
    }

    private static final class GuiEntityScaleHolder {
        static final GuiEntityScale INSTANCE = new GuiEntityScaleImpl();
    }

    /**
     * Il renderer della tuta che passa ogni disegno al {@link SuitRendererImpl} della corporatura della vista, e poi,
     * se la vista ha moduli e la loro grafica c'e', al {@link ModuleRendererImpl}: una tuta senza moduli non lo crea
     * nemmeno, e costa quanto prima dei moduli. Ciascuno nasce al suo primo uso. Li chiama solo il thread di
     * rendering, quindi le mappe non hanno bisogno di sincronizzazione. Rifiuta una vista null e uno slot che non e' un
     * braccio prima di scegliere, come chiede {@link SuitRenderer}.
     */
    private static final class ByBuild implements SuitRenderer {
        private final Map<FrameBuild, SuitRenderer> renderers = new EnumMap<>(FrameBuild.class);
        private final Map<FrameBuild, ModuleRendererImpl> moduleRenderers = new EnumMap<>(FrameBuild.class);

        @Override
        public void render(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
                int packedLight, float partialTick, SuitView view, SuitOpening.Pose opening) {
            rendererOf(view).render(entity, base, pose, buffers, packedLight, partialTick, view, opening);
            drawModules(entity, base, pose, buffers, packedLight, partialTick, view, null, opening);
        }

        @Override
        public void renderArm(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
                int packedLight, float partialTick, SuitView view, PieceSlot arm) {
            if (arm != PieceSlot.RIGHT_ARM && arm != PieceSlot.LEFT_ARM) {
                throw new IllegalArgumentException("not an arm slot: " + arm);
            }
            rendererOf(view).renderArm(entity, base, pose, buffers, packedLight, partialTick, view, arm);
            drawModules(entity, base, pose, buffers, packedLight, partialTick, view, arm, SuitOpening.Pose.REST);
        }

        /** I moduli sopra la tuta appena disegnata, o sopra il solo braccio {@code arm} se non e' null. */
        private void drawModules(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
                int packedLight, float partialTick, SuitView view, PieceSlot arm, SuitOpening.Pose opening) {
            if (view.modules().isEmpty()) {
                return;
            }
            ModuleRendererImpl modules = moduleRenderers.computeIfAbsent(view.build(), ModuleRendererImpl::new);
            if (modules.draws(view, arm)) {
                modules.render(entity, base, pose, buffers, packedLight, partialTick, view, arm, opening);
            }
        }

        private SuitRenderer rendererOf(SuitView view) {
            Objects.requireNonNull(view, "view must not be null");
            return renderers.computeIfAbsent(view.build(), SuitRendererImpl::new);
        }
    }
}
