package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.Item;

import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

final class BoneTintLayer<T extends Item & GeoAnimatable> extends GeoRenderLayer<T, GeoItemRenderer.RenderData, GeoRenderState> {
    private final Function<GeoRenderState, Map<String, Integer>> colors;

    BoneTintLayer(GeoItemRenderer<T> renderer, Function<GeoRenderState, Map<String, Integer>> colors) {
        super(renderer);
        this.colors = colors;
    }

    @Override
    public void preRender(RenderPassInfo<GeoRenderState> pass, SubmitNodeCollector collector) {
        var tintedBones = colors.apply(pass.renderState()).keySet();
        pass.addBoneUpdater((current, bones) ->
                tintedBones.forEach(name -> bones.ifPresent(name, bone -> bone.skipRender(true))));
    }

    @Override
    public void addPerBoneRender(RenderPassInfo<GeoRenderState> pass, BiConsumer<GeoBone, PerBoneRender<GeoRenderState>> register) {
        var state = pass.renderState();
        var type = renderer.getRenderType(state, renderer.getTextureLocation(state));
        if (type == null) {
            return;
        }
        colors.apply(state).forEach((name, color) -> pass.model().getBone(name).ifPresent(bone -> {
            if (bone instanceof CuboidGeoBone cuboids) {
                register.accept(cuboids, (bonePass, ignored, collector) -> {
                    int light = bonePass.packedLight();
                    int overlay = bonePass.packedOverlay();
                    collector.submitCustomGeometry(bonePass.poseStack(), type, (matrix, vertices) -> {
                        PoseStack pose = new PoseStack();
                        pose.last().set(matrix);
                        for (var cube : cuboids.cubes) {
                            pose.pushPose();
                            cube.render(pose, vertices, light, overlay, color);
                            pose.popPose();
                        }
                    });
                });
            }
        }));
    }
}
