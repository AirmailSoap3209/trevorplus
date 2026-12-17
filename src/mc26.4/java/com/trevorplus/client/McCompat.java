package com.trevorplus.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.trevorplus.Trevorplus;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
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

    /** A HUD element is only given the graphics since 26.4, so the frame's DeltaTracker is read here. */
    static HudElement hud(BiConsumer<GuiGraphicsExtractor, DeltaTracker> draw) {
        return g -> draw.accept(g, Minecraft.getInstance().getDeltaTracker());
    }

    /**
     * Translucent coloured quads without a depth test, so they show through walls. There is one pipeline for
     * normal drawing and one per stage of the game's order-independent transparency; without the stage ones
     * the game throws while drawing in that mode.
     */
    static RenderType seeThroughQuads() {
        if (BuildFlags.ESP) {          // compiled out of Trevor+ Lite
            RenderPipeline plain = seeThroughPipeline(null);
            Map<OitStage, RenderPipeline> stages = new EnumMap<>(OitStage.class);
            for (OitStage stage : OitStage.values()) stages.put(stage, seeThroughPipeline(stage));
            return RenderType.create("trevorplus_block_xray",
                    RenderSetup.builder(stage -> stage == null ? plain : stages.get(stage)).sortOnUpload().createRenderSetup());
        }
        return null;
    }

    /** Vanilla's debug quads pipeline (RenderPipelines.debugPrimitive) with the depth test removed. */
    private static RenderPipeline seeThroughPipeline(OitStage stage) {
        if (BuildFlags.ESP) {
            RenderPipeline.Builder b = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withCull(false);
            if (stage == null) {
                b.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT));
            } else {
                b.withSnippet(switch (stage) {
                    case DEPTH_BOUNDS -> RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
                    case TRANSMITTANCE -> RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
                    case ACCUMULATE -> RenderPipelines.OIT_ACCUMULATE_SNIPPET;
                });
            }
            String suffix = stage == null ? "" : "_" + stage.name().toLowerCase(Locale.ROOT);
            return b.withDepthStencilState(Optional.empty()).withLocation(Trevorplus.id("pipeline/block_xray" + suffix)).build();
        }
        return null;
    }
}
