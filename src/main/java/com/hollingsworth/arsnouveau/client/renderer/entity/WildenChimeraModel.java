package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenChimera;
import net.minecraft.resources.Identifier;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

import javax.annotation.Nullable;

public class WildenChimeraModel extends GeoModel<WildenChimera> {

    private static final Identifier TEXTURE = ArsNouveau.prefix( "textures/entity/wilden_chimera.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "wilden_chimera");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "wilden_chimera_animations");



    @Override
    public void setCustomAnimations(WildenChimera entity, long uniqueID, @Nullable AnimationState customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);

        GeoBone head = this.getAnimationProcessor().getBone("head");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        if(!entity.isFlying()){
            head.setRotY(extraData.netHeadYaw() * 0.012453292F);
            head.setRotX(extraData.headPitch() * 0.037453292F);
        }

        boolean useBigWings = entity.hasWings() && (entity.isFlying() || (entity.hasWings() && entity.isRamPrep()));

        this.getBone("wings_folded").get().setHidden(!entity.hasWings() || useBigWings);

        this.getBone("wings_extended_right").get().setHidden(!useBigWings);
        this.getBone("wings_extended_left").get().setHidden(!useBigWings);
        this.getBone("wings_extended_right2").get().setHidden(!useBigWings);
        this.getBone("wings_extended_left2").get().setHidden(!useBigWings);

        this.getBone("spikes_extended").get().setHidden(!entity.isDefensive() || !entity.hasSpikes());
        this.getBone("spikes_retracted").get().setHidden(!entity.hasSpikes() || entity.isDefensive());
        this.getBone("fins").get().setHidden(!entity.hasSpikes());
        this.getBone("horns").get().setHidden(!entity.hasHorns());
    }

    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return NORMAL_MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(WildenChimera animatable) {
        return ANIMATIONS;
    }
}
