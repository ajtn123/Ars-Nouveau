package com.hollingsworth.arsnouveau.common.ritual;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.ritual.RangeRitual;
import com.hollingsworth.arsnouveau.common.lib.RitualLib;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.village.VillageSiegeEvent;
import org.jetbrains.annotations.Nullable;

public class DenySpawnRitual extends RangeRitual {
    public int radius = 32;
    public boolean deniedSpawn;

    public boolean denySpawn(FinalizeSpawnEvent checkSpawn){
        boolean shouldDeny = checkSpawn.getSpawnType() == EntitySpawnReason.NATURAL
                && checkSpawn.getEntity() instanceof Enemy
                && checkSpawn.getEntity().distanceToSqr(getPos().getX(), getPos().getY(), getPos().getZ()) <= radius * radius;
        if(shouldDeny){
            checkSpawn.setSpawnCancelled(true);
            deniedSpawn = true;
        }
        return shouldDeny;
    }

    public boolean denySiege(VillageSiegeEvent checkSpawn) {
        boolean shouldDeny = checkSpawn.getAttemptedSpawnPos().distanceToSqr(getPos().getX(), getPos().getY(), getPos().getZ()) <= radius * radius;
        if (shouldDeny) {
            checkSpawn.setCanceled(true);
            deniedSpawn = true;
        }
        return shouldDeny;
    }

    @Override
    public void onStart(@Nullable Player player) {
        super.onStart(player);
        if(getWorld().isClientSide()){
            return;
        }
        for(ItemStack i : getConsumedItems()){
            if(i.is(Items.ROTTEN_FLESH)) {
                radius += i.getCount();
            }
        }
    }

    @Override
    protected void tick() {
        super.tick();
        if(getWorld().isClientSide()){
            return;
        }
        if(deniedSpawn && getWorld().getGameTime() % 1200 == 0){
            deniedSpawn = false;
            takeSourceNow();
        }
    }

    @Override
    public boolean canConsumeItem(ItemStack stack) {
        return stack.is(Items.ROTTEN_FLESH) && itemConsumedCount(i -> i.getItem() == Items.ROTTEN_FLESH) < 128;
    }

    @Override
    public int getSourceCost() {
        return 500;
    }

    @Override
    public Identifier getRegistryName() {
        return ArsNouveau.prefix( RitualLib.SANCTUARY);
    }

    @Override
    public String getLangName() {
        return "Sanctuary";
    }

    @Override
    public String getLangDescription() {
        return "Prevents hostile mobs from naturally spawning within a radius of 32 blocks. Each Rotten Flesh used to augment the ritual increases the radius by 1, up to 160. Costs source once a minute if a spawn is denied.";
    }

    @Override
    public void read(ValueInput input) {
        super.read(input);
        radius = input.getIntOr("radius", 0);
        deniedSpawn = input.getBooleanOr("deniedSpawn", false);
    }

    @Override
    public void write(ValueOutput output) {
        super.write(output);
        output.putInt("radius", radius);
        output.putBoolean("deniedSpawn", deniedSpawn);
    }
}
