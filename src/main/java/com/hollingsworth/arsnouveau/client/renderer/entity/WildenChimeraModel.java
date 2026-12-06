package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.renderer.base.GeoRenderState;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.common.entity.WildenChimera;
import net.minecraft.resources.Identifier;
import com.geckolib.constant.DataTickets;


public class WildenChimeraModel extends ArsEntityModel<WildenChimera> {

    private static final Identifier TEXTURE = ArsNouveau.prefix( "textures/entity/wilden_chimera.png");
    public static final Identifier NORMAL_MODEL = ArsNouveau.prefix( "wilden_chimera");
    public static final Identifier ANIMATIONS = ArsNouveau.prefix( "wilden_chimera_animations");



    @Override
    protected void capturePose(WildenChimera entity, GeoRenderState state, BonePose pose) {
        if(!entity.isFlying()){
            pose.rotateY("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, 0f) * 0.012453292F);
            pose.rotateX("head", state.getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, 0f) * 0.037453292F);
        }

        boolean useBigWings = entity.hasWings() && (entity.isFlying() || (entity.hasWings() && entity.isRamPrep()));

        pose.hide("wings_folded", !entity.hasWings() || useBigWings);

        pose.hide("wings_extended_right", !useBigWings);
        pose.hide("wings_extended_left", !useBigWings);
        pose.hide("wings_extended_right2", !useBigWings);
        pose.hide("wings_extended_left2", !useBigWings);

        pose.hide("spikes_extended", !entity.isDefensive() || !entity.hasSpikes());
        pose.hide("spikes_retracted", !entity.hasSpikes() || entity.isDefensive());
        pose.hide("fins", !entity.hasSpikes());
        pose.hide("horns", !entity.hasHorns());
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
