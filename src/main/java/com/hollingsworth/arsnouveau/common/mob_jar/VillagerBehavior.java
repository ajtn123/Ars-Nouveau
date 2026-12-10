package com.hollingsworth.arsnouveau.common.mob_jar;

import net.minecraft.server.level.ServerLevel;
import com.hollingsworth.arsnouveau.api.mob_jar.JarBehavior;
import com.hollingsworth.arsnouveau.common.block.tile.MobJarTile;
import net.minecraft.world.entity.npc.villager.Villager;

public class VillagerBehavior extends JarBehavior<Villager> {
    @Override
    public void tick(MobJarTile tile) {
        if (!(tile.getLevel() instanceof ServerLevel server))
            return;
        Villager villager = entityFromJar(tile);
        if (!villager.isTrading()) {
            if (villager.updateMerchantTimer > 0) {
                --villager.updateMerchantTimer;
                if (villager.updateMerchantTimer <= 0) {
                    if (villager.increaseProfessionLevelOnUpdate) {
                        villager.increaseMerchantCareer(server);
                        villager.increaseProfessionLevelOnUpdate = false;
                    }
                }
            }

            if (villager.shouldRestock(server)) {
                villager.restock();
            }
        }
    }
}
