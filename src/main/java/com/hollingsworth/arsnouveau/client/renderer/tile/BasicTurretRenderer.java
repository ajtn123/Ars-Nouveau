package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.tile.BasicSpellTurretTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

public class BasicTurretRenderer extends ArsGeoBlockRenderer<BasicSpellTurretTile> {
    private static final GeoModel<BasicSpellTurretTile> MODEL = new GenericModel<>("basic_spell_turret");

    public BasicTurretRenderer(BlockEntityRendererProvider.Context context) {
        this(context, MODEL);
    }

    public BasicTurretRenderer(BlockEntityRendererProvider.Context context, GeoModel<BasicSpellTurretTile> model) {
        super(context, model);
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<State> pass) {
        Direction direction = pass.getOrDefaultGeckolibData(DIRECTION_FACING, Direction.NORTH);
        if (direction == Direction.UP) {
            pass.poseStack().translate(0, 0.5, -0.5);
        } else if (direction == Direction.DOWN) {
            pass.poseStack().translate(0, 0.5, 0.5);
        }
        super.adjustRenderPose(pass);
    }

    public static GenericItemBlockRenderer getISTER() {
        return new GenericItemBlockRenderer(MODEL);
    }
}
