package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.renderer.ANGeoModel;
import com.hollingsworth.arsnouveau.common.items.SpellCrossbow;
import net.minecraft.world.entity.LivingEntity;

public class SpellCrossbowRenderer extends CasterItemRenderer<SpellCrossbow> {
    private static final DataTicket<CrossbowPose> POSE = DataTicket.create("ars_nouveau:spell_crossbow_pose", CrossbowPose.class);

    public SpellCrossbowRenderer() {
        super(new ANGeoModel<>("spell_crossbow", "textures/item/spell_crossbow.png", "wand_animation"), "gem", 0.75f, 1f);
    }

    @Override
    public void addRenderData(SpellCrossbow crossbow, RenderData data, GeoRenderState state, float partialTick) {
        super.addRenderData(crossbow, data, state, partialTick);
        int drawn = 0;
        if (data.itemOwner() instanceof LivingEntity owner && owner.isUsingItem() && owner.getUseItem() == data.itemStack()) {
            drawn = Math.max(0, crossbow.getUseDuration(data.itemStack(), owner) - owner.getUseItemRemainingTicks());
        }
        boolean charged = SpellCrossbow.isCharged(data.itemStack());
        float speed = charged ? 3f : drawn > 0 ? 5f : 10f;
        float gemAngle = ((ClientInfo.ticksInGame + partialTick) / speed) % 360;
        float armAngle = charged ? (float) Math.toRadians(35) : (float) Math.toRadians(30 + drawn);
        state.addGeckolibData(POSE, new CrossbowPose(armAngle, gemAngle));
        if (charged) {
            BowChargeParticles.spawn(data, -0.05, 0.35, -0.2);
        } else if (drawn > 0) {
            BowChargeParticles.spawn(data, 0, 0.45, -0.3);
        }
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        CrossbowPose pose = pass.getGeckolibData(POSE);
        bones.ifPresent("bow_right", bone -> bone.setRotY(-pose.armAngle()));
        bones.ifPresent("bow_left", bone -> bone.setRotY(pose.armAngle()));
        bones.ifPresent("gem", bone -> bone.setRotation(pose.gemAngle(), pose.gemAngle(), 0));
    }

    private record CrossbowPose(float armAngle, float gemAngle) {}
}
