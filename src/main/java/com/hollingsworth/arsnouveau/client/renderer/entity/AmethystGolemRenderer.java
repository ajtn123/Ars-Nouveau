package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.animatable.GeoEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public class AmethystGolemRenderer<T extends LivingEntity & GeoEntity> extends ArsEntityRenderer<T> {
    public AmethystGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new AmethystGolemModel<>());
        withRenderLayer(new EntityItemLayer<>(context, this,
                entity -> List.of(EntityItemLayer.Attachment.heldItem(entity.getMainHandItem(), 1))));
    }

    @Override
    public RenderType getRenderType(State state, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }
}
