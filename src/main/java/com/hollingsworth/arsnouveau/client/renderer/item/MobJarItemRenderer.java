package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.renderer.tile.GenericModel;
import com.hollingsworth.arsnouveau.client.renderer.tile.MobJarRenderer;
import com.hollingsworth.arsnouveau.common.block.tile.MobJarTile;
import com.hollingsworth.arsnouveau.common.items.MobJarItem;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

public class MobJarItemRenderer extends GeoItemRenderer<MobJarItem> {
    private static final DataTicket<Preview> PREVIEW = DataTicket.create("ars_nouveau:mob_jar_preview", Preview.class);

    public MobJarItemRenderer() {
        super(new GenericModel<>("mob_jar"));
    }

    @Override
    public void addRenderData(MobJarItem item, RenderData renderData, GeoRenderState state, float partialTick) {
        super.addRenderData(item, renderData, state, partialTick);
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null) return;
        var animal = MobJarItem.fromItem(renderData.itemStack(), client.level);
        if (animal == null) return;

        var pos = client.player.getOnPos().above();
        var jar = new MobJarTile(pos, BlockRegistry.MOB_JAR.defaultBlockState());
        jar.setLevel(client.level);
        jar.cachedEntity = animal;
        animal.setPos(Vec3.atCenterOf(pos));

        var dispatcher = client.getBlockEntityRenderDispatcher();
        if (dispatcher.<MobJarTile, MobJarRenderer.State>getRenderer(jar) instanceof MobJarRenderer renderer) {
            var preview = renderer.createRenderState();
            renderer.extractRenderState(jar, preview, partialTick, client.gameRenderer.getMainCamera().position(), null);
            state.addGeckolibData(PREVIEW, new Preview(renderer, preview));
        }
    }

    @Override
    public void postRenderPass(RenderPassInfo<GeoRenderState> pass, SubmitNodeCollector collector) {
        super.postRenderPass(pass, collector);
        var preview = pass.getGeckolibData(PREVIEW);
        if (preview == null) return;
        var pose = pass.poseStack();
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        preview.renderer().submit(preview.state(), pose, collector, pass.cameraState());
        pose.popPose();
    }

    private record Preview(MobJarRenderer renderer, MobJarRenderer.State state) {}
}
