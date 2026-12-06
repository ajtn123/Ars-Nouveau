package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.common.items.FlaskCannon;
import com.hollingsworth.arsnouveau.common.items.data.PotionLauncherData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import java.util.List;
import java.util.Map;

public class FlaskCannonRenderer extends GeoItemRenderer<FlaskCannon> {
    private static final List<String> LEVELS = List.of("1", "25", "50", "75", "full");
    private static final DataTicket<Fill> FILL = DataTicket.create("ars_nouveau:flask_cannon_fill", Fill.class);

    public FlaskCannonRenderer(GeoModel<FlaskCannon> model) {
        super(model);
        withRenderLayer(new BoneTintLayer<>(this, state -> {
            var fill = state.getGeckolibData(FILL);
            return fill == null ? Map.of() : Map.of(fill.bone(), fill.color());
        }));
    }

    @Override
    public void addRenderData(FlaskCannon cannon, RenderData data, GeoRenderState state, float partialTick) {
        super.addRenderData(cannon, data, state, partialTick);
        var flask = data.itemStack().getOrDefault(DataComponentRegistry.POTION_LAUNCHER, new PotionLauncherData());
        var player = Minecraft.getInstance().player;
        int amount = player == null ? 0 : flask.amountLeft(player);
        if (amount > 0) {
            int index = Math.min(amount / 2, LEVELS.size() - 1);
            state.addGeckolibData(FILL, new Fill(LEVELS.get(index), ARGB.opaque(flask.renderData().getColor())));
        }
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        // The tint layer submits the single visible fill level.
        LEVELS.forEach(name -> bones.ifPresent(name, bone -> bone.skipRender(true)));
    }

    @Override
    public RenderType getRenderType(GeoRenderState state, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    private record Fill(String bone, int color) {}
}
