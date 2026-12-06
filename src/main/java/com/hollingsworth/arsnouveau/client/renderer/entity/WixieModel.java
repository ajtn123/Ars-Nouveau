package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.common.entity.EntityWixie;
import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.item.ICosmeticItem;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarWixie;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;


public class WixieModel<T extends LivingEntity & GeoAnimatable> extends ArsEntityModel<T> {

    private static final Identifier WILD_TEXTURE = ArsNouveau.prefix( "textures/entity/wixie.png");

    @Override
    protected void capturePose(T entity, GeoRenderState state, BonePose pose) {
        if (entity instanceof EntityWixie wild) {
            state.addGeckolibData(TEXTURE_LOCATION, wild.getTexture());
        }
        pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.010453292F);
        pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.015453292F);
        if (entity instanceof FamiliarWixie w) {
            // hides the hat bone if the cosmetic item is a hat
            pose.hide("hat", w.getCosmeticItem().getItem() instanceof ICosmeticItem cosmetic && cosmetic.getBone(w).equals("hat"));
        }
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return ArsNouveau.prefix( "wixie");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return state.getOrDefaultGeckolibData(TEXTURE_LOCATION, WILD_TEXTURE);
    }

    @Override
    public Identifier getAnimationResource(T entityWixie) {
        return ArsNouveau.prefix( "wixie_animations");
    }
}
