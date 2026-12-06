package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenStalker;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

import javax.annotation.Nullable;

public class WildenStalkerModel extends GeoModel<WildenStalker> {

    @Override
    public void setCustomAnimations(WildenStalker entity, long uniqueID, @Nullable AnimationState customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
        GeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(extraData.headPitch() * 0.017453292F);
        head.setRotY(extraData.netHeadYaw() * 0.017453292F);

        this.getBone("wing_fly_left").get().setHidden(!entity.isFlying());
        this.getBone("wing_fly_right").get().setHidden(!entity.isFlying());

        this.getBone("wing_run_left").get().setHidden(entity.isFlying());
        this.getBone("wing_run_right").get().setHidden(entity.isFlying());
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return ArsNouveau.prefix( "wilden_stalker");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return ArsNouveau.prefix( "textures/entity/wilden_stalker.png");
    }

    @Override
    public Identifier getAnimationResource(WildenStalker wildenStalker) {
        return ArsNouveau.prefix( "wilden_stalker_animations");
    }

}
