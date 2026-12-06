package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.GeoEntityRenderer;
import com.hollingsworth.arsnouveau.common.entity.EntityChimeraProjectile;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ChimeraProjectileRenderer extends GeoEntityRenderer<EntityChimeraProjectile, EntityRenderState> {
    public ChimeraProjectileRenderer(EntityRendererProvider.Context context) {
        super(context, new ChimeraProjectileModel());
    }
}
