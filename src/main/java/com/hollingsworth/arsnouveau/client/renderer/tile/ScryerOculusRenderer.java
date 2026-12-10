package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.tile.ScryersOculusTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;

public class ScryerOculusRenderer extends ArsGeoBlockRenderer<ScryersOculusTile> {
    private static final DataTicket<Float> YAW = DataTicket.create("ars_nouveau:oculus_yaw", Float.class);
    private static final DataTicket<Float> HEIGHT = DataTicket.create("ars_nouveau:oculus_height", Float.class);

    public ScryerOculusRenderer(BlockEntityRendererProvider.Context context, ScryersEyeModel model) {
        super(context, model);
    }

    @Override
    public void addRenderData(ScryersOculusTile tile, Void related, State state, float partialTick) {
        float yawDelta = Mth.wrapDegrees((tile.rot - tile.oRot) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        state.addGeckolibData(YAW, 4.7f - tile.oRot - yawDelta * partialTick);
        state.addGeckolibData(HEIGHT, Mth.sin((ClientInfo.ticksInGame + partialTick) / 10f) / 2f);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        bones.get("eye").ifPresent(bone -> bone.setRotY(pass.getGeckolibData(YAW)).setTranslateY(pass.getGeckolibData(HEIGHT)));
    }

    public static GenericItemBlockRenderer getISTER() {
        return new GenericItemBlockRenderer(new ScryersEyeModel());
    }
}
