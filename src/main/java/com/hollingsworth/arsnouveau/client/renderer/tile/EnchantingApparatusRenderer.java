package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.hollingsworth.arsnouveau.common.block.tile.EnchantingApparatusTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

import java.util.function.BiConsumer;

public class EnchantingApparatusRenderer extends ArsGeoBlockRenderer<EnchantingApparatusTile> {
    private static final DataTicket<ItemStackRenderState> DISPLAY = DataTicket.create("ars_nouveau:apparatus_item", ItemStackRenderState.class);

    public EnchantingApparatusRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new GenericModel<>("enchanting_apparatus"));
        withRenderLayer(new GeoRenderLayer<EnchantingApparatusTile, Void, State>(this) {
            @Override
            public void addPerBoneRender(RenderPassInfo<State> pass, BiConsumer<GeoBone, PerBoneRender<State>> register) {
                ItemStackRenderState item = pass.getGeckolibData(DISPLAY);
                if (item == null || item.isEmpty()) {
                    return;
                }
                pass.model().getBone("frame_all").ifPresent(frame -> register.accept(frame, (bonePass, bone, collector) -> {
                    var pose = bonePass.poseStack();
                    pose.pushPose();
                    pose.translate(0.5, 0.4, 0.5);
                    pose.scale(0.75f, 0.75f, 0.75f);
                    item.submit(pose, collector, bonePass.packedLight(), OverlayTexture.NO_OVERLAY, 0);
                    pose.popPose();
                }));
            }
        });
    }

    @Override
    public void addRenderData(EnchantingApparatusTile tile, Void related, State state, float partialTick) {
        state.addGeckolibData(DISPLAY, captureItem(tile, tile.getStack(), ItemDisplayContext.GROUND));
    }
}
