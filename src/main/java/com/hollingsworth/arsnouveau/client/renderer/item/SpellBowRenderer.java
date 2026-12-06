package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.renderer.ANGeoModel;
import com.hollingsworth.arsnouveau.common.items.SpellBow;
import net.minecraft.world.entity.LivingEntity;

public class SpellBowRenderer extends CasterItemRenderer<SpellBow> {
    private static final DataTicket<BowPose> POSE = DataTicket.create("ars_nouveau:spell_bow_pose", BowPose.class);

    public SpellBowRenderer() {
        super(new ANGeoModel<>("spellbow", "textures/item/spellbow.png", "wand_animation"), "gem", 0.75f, 1f);
    }

    @Override
    public void addRenderData(SpellBow bow, RenderData data, GeoRenderState state, float partialTick) {
        super.addRenderData(bow, data, state, partialTick);
        int drawn = 0;
        if (data.itemOwner() instanceof LivingEntity owner && owner.isUsingItem() && owner.getUseItem() == data.itemStack()) {
            drawn = Math.max(0, bow.getUseDuration(data.itemStack(), owner) - owner.getUseItemRemainingTicks());
        }
        float pull = (float) Math.toRadians(Math.min(drawn, 19) * 2);
        float speed = drawn == 0 ? 10f : drawn < 19 ? 5f : 3f;
        float gemAngle = ((ClientInfo.ticksInGame + partialTick) / speed) % 360;
        state.addGeckolibData(POSE, new BowPose(pull, gemAngle));
        if (drawn > 0) {
            BowChargeParticles.spawn(data, 0.2, 0.45, -0.1);
        }
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        BowPose pose = pass.getGeckolibData(POSE);
        float rest = (float) Math.toRadians(10);
        bones.ifPresent("bow_top", bone -> bone.setRotation(0, 0, -rest - pose.pull()));
        bones.ifPresent("bow_bot", bone -> bone.setRotation(-(float) Math.PI, 0, pose.pull() > 0 ? -rest + pose.pull() : rest));
        bones.ifPresent("gem", bone -> bone.setRotation(pose.gemAngle(), pose.gemAngle(), 0));
    }

    private record BowPose(float pull, float gemAngle) {}
}
