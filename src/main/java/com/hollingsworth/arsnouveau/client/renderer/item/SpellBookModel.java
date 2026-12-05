package com.hollingsworth.arsnouveau.client.renderer.item;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.items.SpellBook;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;

public class SpellBookModel extends TransformAnimatedModel<SpellBook> {
    public static final Identifier OPEN = ArsNouveau.prefix( "geo/spellbook_open.geo.json");
    public static final Identifier CLOSED = ArsNouveau.prefix( "geo/spellbook_closed.geo.json");

    public Identifier modelLoc;

    public SpellBookModel(Identifier modelLocation) {
        this.modelLoc = modelLocation;
    }

    @Override
    public Identifier getModelResource(SpellBook object) {
        return getModelResource(object, null);
    }

    @Override
    public Identifier getModelResource(SpellBook object, @Nullable ItemDisplayContext transformType) {
        if (transformType == ItemDisplayContext.GUI || transformType == ItemDisplayContext.FIXED) {
            return CLOSED;
        }
        return modelLoc;
    }


    @Override
    public Identifier getTextureResource(SpellBook object) {
        return ArsNouveau.prefix( "textures/item/spellbook_purple.png");
    }

    @Override
    public Identifier getAnimationResource(SpellBook animatable) {
        return ArsNouveau.prefix( "animations/empty.json");
    }

    @Override
    public RenderType getRenderType(SpellBook animatable, Identifier texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}