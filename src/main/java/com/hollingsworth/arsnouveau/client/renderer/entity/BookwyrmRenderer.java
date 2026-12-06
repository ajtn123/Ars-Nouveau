package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.EntityBookwyrm;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import java.util.List;

public class BookwyrmRenderer extends ArsEntityRenderer<EntityBookwyrm> {
    public BookwyrmRenderer(EntityRendererProvider.Context context) {
        super(context, new BookwyrmModel<>());
        withScale(0.6f);
        withRenderLayer(new EntityItemLayer<>(context, this,
                entity -> List.of(EntityItemLayer.Attachment.heldItem(entity.getHeldStack(), 0.75))));
    }
}
