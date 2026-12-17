package com.trevorplus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.trevorplus.Trevorplus;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;

/**
 * Everything that differs between the supported Minecraft versions, besides McScreen. Each version has its own
 * copy in src/mc&lt;version&gt;; the build compiles the one for its minecraft_version. Keep the method signatures equal.
 */
final class McCompat {
    private McCompat() {}

    /** Draws boxes into the level; see onCollectSubmits. */
    interface LevelDraw { void draw(SubmitNodeCollector collector, PoseStack stack, Vec3 camera); }

    static void onCollectSubmits(LevelDraw draw) {
        LevelRenderEvents.COLLECT_SUBMITS.register(ctx ->
                draw.draw(ctx.submitNodeCollector(), ctx.poseStack(), ctx.levelState().cameraRenderState.pos));
    }

    static HudElement hud(BiConsumer<GuiGraphicsExtractor, DeltaTracker> draw) {
        return draw::accept;
    }

    /**
     * Translucent coloured quads without a depth test, so they show through walls. The second pipeline set is
     * for the game's order-independent transparency; without it the game throws while drawing in that mode.
     */
    static RenderType seeThroughQuads() {
        if (BuildFlags.ESP) {          // compiled out of Trevor+ Lite
            RenderPipeline plain = RenderPipelines.register(
                    RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                            .withLocation(Trevorplus.id("pipeline/block_xray"))
                            .withDepthStencilState(Optional.empty())
                            .build());
            OitPipelineSet oit = RenderPipelines.register(
                    OitPipelineSet.builder("trevorplus_block_xray", RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET))
                            .withoutDepthTest()
                            .build());
            return RenderType.create("trevorplus_block_xray",
                    RenderSetup.builder(plain).setOitPipelines(oit).sortOnUpload().createRenderSetup());
        }
        return null;
    }
}
