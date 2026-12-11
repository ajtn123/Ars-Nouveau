package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.parts.IPartHost;
import appeng.api.parts.IPartItem;
import appeng.parts.p2p.P2PTunnelPart;
import com.hollingsworth.arsnouveau.api.event.SpellProjectileHitEvent;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.common.advancement.ANCriteriaTriggers;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAccelerate;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentDecelerate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

final class SpellTunnelPart extends P2PTunnelPart<SpellTunnelPart> {
    SpellTunnelPart(IPartItem<?> item) { super(item); }

    @Override protected float getPowerDrainPerTick() { return 0.5F; }

    static void onSpellHit(SpellProjectileHitEvent event) {
        var spell = event.getProjectile();
        if (!(spell.level() instanceof ServerLevel level) || !(event.getHitResult() instanceof BlockHitResult hit)
                || !(level.getBlockEntity(hit.getBlockPos()) instanceof IPartHost host)
                || !(host.getPart(hit.getDirection()) instanceof SpellTunnelPart tunnel) || !tunnel.isActive() || tunnel.isOutput()) {
            return;
        }
        var outputs = tunnel.getOutputStream().filter(part -> part.isActive() && part.getLevel() == level).toList();
        if (outputs.isEmpty() || spell.spellResolver == null) return;

        var output = outputs.get(level.getRandom().nextInt(outputs.size()));
        var direction = output.getSide();
        var position = output.getBlockEntity().getBlockPos();
        spell.setPos(Vec3.atCenterOf(position).relative(direction, 0.65));
        spell.prismRedirect++;
        if (spell.prismRedirect >= 3) {
            ANCriteriaTriggers.rewardNearbyPlayers(ANCriteriaTriggers.PRISMATIC.get(), level, position, 10);
        }
        var cast = spell.spellResolver.spell;
        int accelerate = cast.getBuffsAtIndex(0, null, AugmentAccelerate.INSTANCE);
        int decelerate = cast.getBuffsAtIndex(0, null, AugmentDecelerate.INSTANCE);
        float speed = (float) Math.max(0.1, 0.5 + 0.1 * Math.min(2, accelerate - decelerate * 0.5));
        spell.shoot(direction.getStepX(), direction.getStepY(), direction.getStepZ(), speed, 0);
        BlockUtil.updateObservers(level, position);
        event.setCanceled(true);
    }
}
