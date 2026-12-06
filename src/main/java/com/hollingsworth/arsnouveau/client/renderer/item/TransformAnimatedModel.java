package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

public abstract class TransformAnimatedModel<T extends GeoAnimatable> extends GeoModel<T> {
    @Override
    public final Identifier getModelResource(GeoRenderState state) {
        return modelFor(state.getGeckolibData(DataTickets.ITEM_RENDER_PERSPECTIVE));
    }

    protected abstract Identifier modelFor(@Nullable ItemDisplayContext context);
}
