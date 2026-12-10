package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.hollingsworth.arsnouveau.client.renderer.item.BoneTintLayer;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.tile.RedstoneRelayTile;
import com.hollingsworth.arsnouveau.common.items.AnimBlockItem;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.RedStoneWireBlock;

import java.util.Map;

public class RedstoneRelayRenderer extends ArsGeoBlockRenderer<RedstoneRelayTile> {
    private static final String MODEL = "redstone_relay";
    private static final Map<String, Integer> NEUTRAL_BONES = Map.of(
            "framework_input", -1, "bone", -1, "bone2", -1, "bone3", -1, "bone4", -1);

    public RedstoneRelayRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new GenericModel<>(MODEL));
        withRenderLayer(new BoneTintLayer<>(this, state -> NEUTRAL_BONES));
    }

    @Override
    public int getRenderColor(RedstoneRelayTile tile, Void related, float partialTick) {
        return tint(tile.getOutputPower());
    }

    private static int tint(int power) {
        return ARGB.opaque(RedStoneWireBlock.getColorForPower(Math.max(1, power)));
    }

    public static GenericItemBlockRenderer getISTER() {
        var renderer = new GenericItemBlockRenderer(new GenericModel<>(MODEL)) {
            @Override
            public int getRenderColor(AnimBlockItem item, RenderData data, float partialTick) {
                return tint(1);
            }
        };
        renderer.withRenderLayer(new BoneTintLayer<>(renderer, state -> NEUTRAL_BONES));
        return renderer;
    }
}
