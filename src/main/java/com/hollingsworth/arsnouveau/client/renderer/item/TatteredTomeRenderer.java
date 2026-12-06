package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.common.items.WornNotebook;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class TatteredTomeRenderer extends GeoItemRenderer<WornNotebook> {
    public TatteredTomeRenderer() {
        super(new TatteredTomeModel());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        bones.ifPresent("tier1", bone -> bone.skipRender(false));
        bones.ifPresent("tier2", bone -> bone.skipRender(true));
        bones.ifPresent("tier3", bone -> bone.skipRender(true));
    }

    @Override
    public RenderType getRenderType(GeoRenderState state, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }
}
