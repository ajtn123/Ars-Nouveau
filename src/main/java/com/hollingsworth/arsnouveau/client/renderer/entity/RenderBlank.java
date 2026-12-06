package com.hollingsworth.arsnouveau.client.renderer.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.entity.Entity;

public class RenderBlank<T extends Entity> extends NoopRenderer<T> {
    public RenderBlank(EntityRendererProvider.Context context) {
        super(context);
    }
}
