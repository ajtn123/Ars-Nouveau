package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.common.block.tile.RotatingTurretTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public class RotatingTurretRenderer extends ArsGeoBlockRenderer<RotatingTurretTile> {
    private static final DataTicket<Float> PITCH = DataTicket.create("ars_nouveau:turret_pitch", Float.class);
    private static final DataTicket<Float> YAW = DataTicket.create("ars_nouveau:turret_yaw", Float.class);

    public RotatingTurretRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new GenericModel<>("basic_spell_turret"));
    }

    @Override
    public void addRenderData(RotatingTurretTile tile, Void related, State state, float partialTick) {
        float step = 0.1f + partialTick;
        state.addGeckolibData(PITCH, tile.getRotationY() * Mth.DEG_TO_RAD);
        state.addGeckolibData(YAW, (tile.getRotationX() + 90) * Mth.DEG_TO_RAD);
        tile.setRotationX(approach(tile.rotationX, tile.clientNeededX, step));
        tile.setRotationY(approach(tile.rotationY, tile.clientNeededY, step));
    }

    private static float approach(float rotation, float target, float step) {
        float difference = target - rotation;
        return Math.abs(difference) < step ? target : rotation + difference * step;
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<State> pass) {
        // The turret's own aim determines its orientation.
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        bones.get("spell_turret").ifPresent(bone -> bone.setRotX(pass.getGeckolibData(PITCH)).setRotY(pass.getGeckolibData(YAW)));
    }
}
