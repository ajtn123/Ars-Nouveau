package com.hollingsworth.arsnouveau.client.registry;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.SkyTextureHandler;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.function.BiFunction;
import java.util.function.Function;

@EventBusSubscriber(modid = ArsNouveau.MODID, value = Dist.CLIENT)
public final class ShaderRegistry {
    private static final RenderPipeline SKY = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(ArsNouveau.prefix("pipeline/sky"))
            .withVertexShader(ArsNouveau.prefix("core/sky"))
            .withFragmentShader(ArsNouveau.prefix("core/sky"))
            .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS)
            .withSampler("Sampler0")
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();
    private static final RenderPipeline RAINBOW = entityPipeline("rainbow_entity").withSampler("Sampler3").build();
    private static final RenderPipeline BLAMED = entityPipeline("blamed_entity").build();
    private static final RenderPipeline ICON = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(ArsNouveau.prefix("pipeline/world_entity_icon"))
            .withVertexShader("core/position_tex")
            .withFragmentShader("core/position_tex")
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS)
            .withSampler("Sampler0")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();

    private static final RenderPipeline INTANGIBLE = RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
            .withLocation(ArsNouveau.prefix("pipeline/intangible_air"))
            .withShaderDefine("ALPHA_CUTOUT", 0.01f)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
            .build();

    public static final RenderType INTANGIBLE_AIR = RenderType.create("ars_nouveau_intangible_air",
            RenderSetup.builder(INTANGIBLE).withTexture("Sampler0", SingleQuadParticle.Layer.OPAQUE_TERRAIN.textureAtlasLocation())
                    .useLightmap().sortOnUpload().setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                    .createRenderSetup());

    public static final RenderType SKY_RENDER_TYPE = RenderType.create("ars_nouveau_sky",
            RenderSetup.builder(SKY).withTexture("Sampler0", SkyTextureHandler.SKY_TEXTURE).createRenderSetup());
    private static final Function<RainbowTextures, RenderType> RAINBOW_TYPES = Util.memoize(key -> RenderType.create(
            "ars_nouveau_rainbow_entity", entitySetup(RAINBOW, key.texture(), key.outline())
                    .withTexture("Sampler3", key.mask()).createRenderSetup()));
    private static final BiFunction<Identifier, Boolean, RenderType> BLAMED_TYPES = Util.memoize((texture, outline) ->
            RenderType.create("ars_nouveau_blamed_entity", entitySetup(BLAMED, texture, outline).createRenderSetup()));
    private static final Function<Identifier, RenderType> ICON_TYPES = Util.memoize(texture -> RenderType.create(
            "ars_nouveau_entity_icon", RenderSetup.builder(ICON).withTexture("Sampler0", texture)
                    .sortOnUpload().createRenderSetup()));

    private ShaderRegistry() {}

    private static RenderPipeline.Builder entityPipeline(String name) {
        Identifier shader = ArsNouveau.prefix("core/" + name);
        return RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET, RenderPipelines.GLOBALS_SNIPPET)
                .withLocation(ArsNouveau.prefix("pipeline/" + name))
                .withVertexShader(shader)
                .withFragmentShader(shader)
                .withSampler("Sampler1")
                .withCull(false);
    }

    private static RenderSetup.RenderSetupBuilder entitySetup(RenderPipeline pipeline, Identifier texture, boolean outline) {
        return RenderSetup.builder(pipeline).withTexture("Sampler0", texture).useLightmap().useOverlay().affectsCrumbling()
                .setOutline(outline ? RenderSetup.OutlineProperty.AFFECTS_OUTLINE : RenderSetup.OutlineProperty.NONE);
    }

    public static RenderType rainbowEntity(Identifier texture, Identifier mask, boolean outline) {
        return RAINBOW_TYPES.apply(new RainbowTextures(texture, mask, outline));
    }

    public static RenderType blamed(Identifier texture, boolean outline) {
        return BLAMED_TYPES.apply(texture, outline);
    }

    public static RenderType worldEntityIcon(Identifier texture) {
        return ICON_TYPES.apply(texture);
    }

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(SKY);
        event.registerPipeline(RAINBOW);
        event.registerPipeline(BLAMED);
        event.registerPipeline(ICON);
        event.registerPipeline(INTANGIBLE);
    }

    private record RainbowTextures(Identifier texture, Identifier mask, boolean outline) {}
}
