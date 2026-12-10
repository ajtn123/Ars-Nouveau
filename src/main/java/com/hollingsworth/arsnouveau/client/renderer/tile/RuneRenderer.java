package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.BasicSpellTurret;
import com.hollingsworth.arsnouveau.common.block.tile.RuneTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class RuneRenderer extends ArsGeoBlockRenderer<RuneTile> {
    private static final GenericModel<RuneTile> MODEL = new GenericModel<>("rune");

    public RuneRenderer(BlockEntityRendererProvider.Context context) {
        super(context, MODEL);
    }

    @Override
    public void preRenderPass(RenderPassInfo<State> pass, SubmitNodeCollector collector) {
        // The face-specific translations below place the rune directly on its supporting block.
    }

    @Override
    protected net.minecraft.core.Direction getBlockStateDirection(RuneTile tile) {
        return tile.getBlockState().getValue(BasicSpellTurret.FACING);
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<State> pass) {
        PoseStack pose = pass.poseStack();
        switch (pass.getGeckolibData(DIRECTION_FACING)) {
            case UP -> {
                pose.translate(0.5, 0, 0.5);
                pose.mulPose(Axis.XP.rotationDegrees(-90));
            }
            case EAST -> {
                pose.translate(0, 0.5, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(-90));
                pose.mulPose(Axis.XP.rotationDegrees(-90));
            }
            case NORTH -> {
                pose.translate(0.5, 0.5, 1);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.mulPose(Axis.ZP.rotationDegrees(180));
            }
            case DOWN -> {
                pose.translate(0.5, 0.98, 0.5);
                pose.mulPose(Axis.XP.rotationDegrees(90));
            }
            case WEST -> {
                pose.translate(1, 0.5, 0.5);
                pose.mulPose(Axis.ZP.rotationDegrees(90));
            }
            case SOUTH -> {
                pose.translate(0.5, 0.5, 0);
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                pose.mulPose(Axis.ZP.rotationDegrees(-180));
            }
        }
    }

    @Override
    public RenderType getRenderType(State state, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    @Override
    public int getRenderColor(RuneTile tile, Void related, float partialTick) {
        return tile.isCharged ? ARGB.opaque(tile.spell.color().getColor()) : super.getRenderColor(tile, related, partialTick);
    }

    public static GenericItemBlockRenderer getISTER() {
        return new GenericItemBlockRenderer(MODEL);
    }
}
