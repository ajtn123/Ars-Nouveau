package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.WornNotebook;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

public class TatteredTomeModel extends TransformAnimatedModel<WornNotebook> {
    public static final Identifier CLOSED = ArsNouveau.prefix( "spellbook_closed");



    public TatteredTomeModel() {
    }

    @Override
    public Identifier getModelResource(WornNotebook object) {
        return getModelResource(object, null);
    }

    @Override
    public Identifier getModelResource(WornNotebook object, @Nullable ItemDisplayContext transformType) {
        return CLOSED;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return ArsNouveau.prefix( "textures/item/tattered_tome.png");
    }

    @Override
    public Identifier getAnimationResource(WornNotebook animatable) {
        return ArsNouveau.prefix( "empty");
    }

    @Override
    public RenderType getRenderType(WornNotebook animatable, Identifier texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}