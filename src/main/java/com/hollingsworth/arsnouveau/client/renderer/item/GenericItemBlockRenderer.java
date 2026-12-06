package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.common.items.AnimBlockItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;

public class GenericItemBlockRenderer extends GeoItemRenderer<AnimBlockItem> {

    public boolean isTranslucent;

    public GenericItemBlockRenderer(GeoModel modelProvider) {
        super(new GenericItemModel(modelProvider));
    }

    public GenericItemBlockRenderer withTranslucency() {
        this.isTranslucent = true;
        return this;
    }

    @Override
    public RenderType getRenderType(GeoRenderState state, Identifier texture) {
        return this.isTranslucent ? RenderTypes.entityTranslucent(texture) : super.getRenderType(state, texture);
    }
}
