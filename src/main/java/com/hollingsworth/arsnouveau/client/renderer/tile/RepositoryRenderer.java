package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.tile.RepositoryTile;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class RepositoryRenderer extends ArsGeoBlockRenderer<RepositoryTile> {
    private static final RepositoryModel MODEL = new RepositoryModel();
    private static final DataTicket<Integer> FILL = DataTicket.create("ars_nouveau:repo_fill", Integer.class);
    private static final DataTicket<Integer> CONFIGURATION = DataTicket.create("ars_nouveau:repo_configuration", Integer.class);
    private static final int[] THRESHOLDS = {1, 3, 5, 7, 9, 11, 12, 13, 14, 15};

    public RepositoryRenderer(BlockEntityRendererProvider.Context context) {
        super(context, MODEL);
    }

    @Override
    public void addRenderData(RepositoryTile tile, Void related, State state, float partialTick) {
        state.addGeckolibData(FILL, tile.fillLevel);
        int configuration = tile.configuration;
        state.addGeckolibData(CONFIGURATION, configuration >= 0 && configuration < RepositoryTile.CONFIGURATIONS.length ? configuration : 0);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        applyFill(bones, pass.getGeckolibData(FILL), pass.getGeckolibData(CONFIGURATION));
    }

    private static void applyFill(BoneSnapshots bones, int level, int configuration) {
        String[] shelves = RepositoryTile.CONFIGURATIONS[configuration];
        for (int i = 0; i < shelves.length; i++) {
            boolean hidden = level < THRESHOLDS[i];
            bones.ifPresent(shelves[i], bone -> bone.skipRender(hidden));
        }
    }

    public static GenericItemBlockRenderer getISTER() {
        return new GenericItemBlockRenderer(MODEL) {
            @Override
            public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> pass, BoneSnapshots bones) {
                super.adjustModelBonesForRender(pass, bones);
                applyFill(bones, 0, 0);
            }
        };
    }
}
