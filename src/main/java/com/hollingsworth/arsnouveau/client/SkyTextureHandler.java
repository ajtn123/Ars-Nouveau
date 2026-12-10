package com.hollingsworth.arsnouveau.client;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.renderer.tile.SkyBlockRenderer;
import com.hollingsworth.arsnouveau.common.mixin.camera.SkyWeatherRendererAccessor;
import com.hollingsworth.arsnouveau.setup.config.Config;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.FrameGraphSetupEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = ArsNouveau.MODID)
public final class SkyTextureHandler {
    public static final Identifier SKY_TEXTURE = ArsNouveau.prefix("dynamic/sky_capture");
    private static @Nullable TextureTarget skyTarget;
    private static boolean capturingWeather;
    private static boolean ready;

    private SkyTextureHandler() {}

    public static boolean isReady() {
        return ready;
    }

    public static @Nullable RenderTarget weatherTarget() {
        return capturingWeather ? skyTarget : null;
    }

    @SubscribeEvent
    public static void startFrame(FrameGraphSetupEvent event) {
        ready = false;
    }

    @SubscribeEvent
    public static void renderSky(RenderLevelStageEvent.AfterSky event) {
        if (ArsNouveau.optifineLoaded || Config.DISABLE_SKY_SHADER.get()) return;

        var level = event.getLevelRenderState();
        if (level.blockEntityRenderStates.stream().noneMatch(
                state -> state instanceof SkyBlockRenderer.State sky && sky.usesSky())) return;

        Minecraft client = Minecraft.getInstance();
        RenderTarget main = client.getMainRenderTarget();
        if (skyTarget == null) {
            skyTarget = new TextureTarget("Ars Nouveau Skyweave", main.width, main.height, true);
            client.getTextureManager().register(SKY_TEXTURE, new CaptureTexture(skyTarget));
        } else if (skyTarget.width != main.width || skyTarget.height != main.height) {
            skyTarget.resize(main.width, main.height);
        }
        var commands = RenderSystem.getDevice().createCommandEncoder();
        commands.clearDepthTexture(skyTarget.getDepthTexture(), 1.0);
        commands.copyTextureToTexture(main.getColorTexture(), skyTarget.getColorTexture(),
                0, 0, 0, 0, 0, main.width, main.height);

        capturingWeather = true;
        try {
            var renderer = event.getLevelRenderer();
            var cameraPosition = level.cameraRenderState.pos;
            CloudStatus clouds = client.options.getCloudStatus();
            int cloudRange = client.options.cloudRange().get();
            if (clouds != CloudStatus.OFF && ARGB.alpha(level.cloudColor) > 0) {
                if (level.customCloudsRenderer == null || !level.customCloudsRenderer.renderClouds(
                        level, cameraPosition, clouds, level.cloudColor, level.cloudHeight, cloudRange, event.getModelViewMatrix())) {
                    renderer.getCloudRenderer().render(level.cloudColor, clouds, level.cloudHeight, cloudRange,
                            cameraPosition, level.gameTime, client.getDeltaTracker().getGameTimeDeltaPartialTick(false));
                }
            }
            ((SkyWeatherRendererAccessor) renderer).arsNouveau$getWeatherRenderer().render(cameraPosition, level.weatherRenderState, level);
        } finally {
            capturingWeather = false;
        }
        ready = true;
    }

    public static void release() {
        ready = false;
        if (skyTarget != null) {
            Minecraft.getInstance().getTextureManager().release(SKY_TEXTURE);
            skyTarget.destroyBuffers();
            skyTarget = null;
        }
    }

    private static final class CaptureTexture extends AbstractTexture {
        private final TextureTarget target;

        private CaptureTexture(TextureTarget target) {
            this.target = target;
            sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
        }

        @Override
        public GpuTexture getTexture() {
            return target.getColorTexture();
        }

        @Override
        public GpuTextureView getTextureView() {
            return target.getColorTextureView();
        }
    }
}
