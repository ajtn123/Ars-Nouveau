package com.hollingsworth.arsnouveau.client.particle;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.setup.config.Config;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.Optional;

@EventBusSubscriber(modid = ArsNouveau.MODID, value = Dist.CLIENT)
public class ParticleRenderTypes {
    private static final RenderPipeline ADDITIVE = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(ArsNouveau.prefix("pipeline/additive_particle"))
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
            .build();

    private static final RenderPipeline ADDITIVE_NO_DEPTH = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(ArsNouveau.prefix("pipeline/additive_particle_no_depth"))
            .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
            .withDepthStencilState(Optional.empty())
            .build();

    private static final RenderPipeline OPAQUE_NO_DEPTH = RenderPipeline.builder(RenderPipelines.PARTICLE_SNIPPET)
            .withLocation(ArsNouveau.prefix("pipeline/opaque_particle_no_depth"))
            .withDepthStencilState(Optional.empty())
            .build();

    private static final SingleQuadParticle.Layer EMBER = new SingleQuadParticle.Layer(true, SingleQuadParticle.Layer.OPAQUE.textureAtlasLocation(), ADDITIVE);
    private static final SingleQuadParticle.Layer EMBER_NO_DEPTH = new SingleQuadParticle.Layer(true, SingleQuadParticle.Layer.OPAQUE.textureAtlasLocation(), ADDITIVE_NO_DEPTH);
    private static final SingleQuadParticle.Layer EMBER_OPAQUE_NO_DEPTH = new SingleQuadParticle.Layer(false, SingleQuadParticle.Layer.OPAQUE.textureAtlasLocation(), OPAQUE_NO_DEPTH);

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(ADDITIVE);
        event.registerPipeline(ADDITIVE_NO_DEPTH);
        event.registerPipeline(OPAQUE_NO_DEPTH);
    }

    static SingleQuadParticle.Layer ember(boolean disableDepthTest) {
        if (Config.DISABLE_TRANSLUCENT_PARTICLES.get()) {
            return disableDepthTest ? EMBER_OPAQUE_NO_DEPTH : SingleQuadParticle.Layer.OPAQUE;
        }
        return disableDepthTest ? EMBER_NO_DEPTH : EMBER;
    }
}
