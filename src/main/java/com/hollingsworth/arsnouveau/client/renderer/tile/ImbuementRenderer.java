package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.common.block.tile.ImbuementTile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

public class ImbuementRenderer extends ArsGeoBlockRenderer<ImbuementTile> {
    private static final DataTicket<ItemStackRenderState> DISPLAY = DataTicket.create("ars_nouveau:imbuement_item", ItemStackRenderState.class);
    private static final DataTicket<Float> ROTATION = DataTicket.create("ars_nouveau:imbuement_rotation", Float.class);

    public ImbuementRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new GenericModel<>("imbuement_chamber"));
    }

    @Override
    public void addRenderData(ImbuementTile tile, Void related, State state, float partialTick) {
        state.addGeckolibData(DISPLAY, captureItem(tile, tile.getStack(), ItemDisplayContext.FIXED));
        state.addGeckolibData(ROTATION, (ClientInfo.ticksInGame + partialTick) * 3f);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, pose, collector, camera);
        ItemStackRenderState item = state.getGeckolibData(DISPLAY);
        if (item == null || item.isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.scale(0.5f, 0.5f, 0.5f);
        pose.mulPose(Axis.YP.rotationDegrees(state.getGeckolibData(ROTATION)));
        item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
