package com.hollingsworth.arsnouveau.client.renderer.entity.familiar;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleSparkleData;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.client.renderer.entity.WhirlisprigModel;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarWhirlisprig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;

public class FamiliarWhirlisprigRenderer extends GenericFamiliarRenderer<FamiliarWhirlisprig> {
    private static final DataTicket<Vec3> PARTICLE_POS = DataTicket.create("ars_nouveau:whirlisprig_familiar_particle", Vec3.class);

    public FamiliarWhirlisprigRenderer(EntityRendererProvider.Context context) {
        super(context, new WhirlisprigModel<>());
    }

    @Override
    public void addRenderData(FamiliarWhirlisprig entity, Void related, State state, float partialTick) {
        super.addRenderData(entity, related, state, partialTick);
        if (!Minecraft.getInstance().isPaused() && ParticleUtil.r.nextInt(5) == 0) {
            state.addGeckolibData(PARTICLE_POS, entity.position());
        }
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        var position = pass.getGeckolibData(PARTICLE_POS);
        var level = Minecraft.getInstance().level;
        if (position == null || level == null) {
            return;
        }
        double height = bones.get("sylph").map(bone -> bone.getTranslateY() / 9f).orElse(0f);
        double angle = bones.get("propellers").map(bone -> bone.getRotY() / 4f).orElse(0f);
        var sparkle = ParticleSparkleData.createData(new ParticleColor(52, 255, 36), 0.05f, 60);
        for (int i = 0; i < 5; i++) {
            level.addParticle(sparkle, position.x + Math.cos(angle) / 2, position.y + 0.5 + height,
                    position.z + Math.sin(angle) / 2, 0, 0, 0);
        }
    }
}
