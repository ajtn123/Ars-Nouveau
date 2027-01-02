package com.hollingsworth.arsnouveau.client.renderer.item;

import com.geckolib.renderer.GeoItemRenderer;
import com.hollingsworth.arsnouveau.api.registry.SpellCasterRegistry;
import com.hollingsworth.arsnouveau.client.particle.ColoredDynamicTypeData;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

final class BowChargeParticles {
    private BowChargeParticles() {}

    static void spawn(GeoItemRenderer.RenderData data, double x, double y, double z) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var level = data.level();
        if (minecraft.isPaused() || player == null || level == null || data.renderPerspective() != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || level.getRandom().nextInt(6) != 0) {
            return;
        }
        var caster = SpellCasterRegistry.from(data.itemStack());
        if (caster == null) {
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
        Vec3 down = right.cross(look);
        Vec3 destination = player.getEyePosition().add(right.scale(x - player.attackAnim))
                .add(look.scale(y)).add(down.scale(z - player.attackAnim));
        Vec3 origin = destination.add(ParticleUtil.pointInSphere().scale(0.3));
        level.addParticle(new ColoredDynamicTypeData(caster.getColor(), (float) ParticleUtil.inRange(0.05, 0.1),
                        5 + level.getRandom().nextInt(20)),
                origin.x, origin.y, origin.z, destination.x, destination.y, destination.z);
    }
}
