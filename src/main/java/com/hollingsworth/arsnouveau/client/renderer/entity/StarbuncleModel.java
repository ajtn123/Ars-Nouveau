package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.Starbuncle;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

import javax.annotation.Nullable;

public class StarbuncleModel extends GeoModel<Starbuncle> {

    public static Identifier ANIMATION = ArsNouveau.prefix("animations/starbuncle_animations.json");
    @Override
    public void setCustomAnimations(Starbuncle entity, long uniqueID, @Nullable AnimationTest<Starbuncle> customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
        if (entity.partyCarby)
            return;
        if (customPredicate == null)
            return;
        if (this.getBone("basket").isPresent())
            this.getBone("basket").get().setHidden(!entity.isTamed());

        GeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(extraData.headPitch() * 0.017453292F);
        head.setRotY(extraData.netHeadYaw() * 0.017453292F);
    }

    @Override
    public Identifier getModelResource(Starbuncle carbuncle) {
        return carbuncle.getModel();
    }

    @Override
    public Identifier getTextureResource(Starbuncle carbuncle) {
        return carbuncle.getTexture();
    }

    @Override
    public Identifier getAnimationResource(Starbuncle carbuncle) {
        return ANIMATION;
    }
}