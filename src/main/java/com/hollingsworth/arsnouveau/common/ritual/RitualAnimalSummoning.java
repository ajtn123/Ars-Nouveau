package com.hollingsworth.arsnouveau.common.ritual;

import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.registry.RecipeLookup;
import com.hollingsworth.arsnouveau.api.ritual.AbstractRitual;
import com.hollingsworth.arsnouveau.common.crafting.recipes.SummonRitualRecipe;
import com.hollingsworth.arsnouveau.common.lib.EntityTags;
import com.hollingsworth.arsnouveau.common.lib.RitualLib;
import com.hollingsworth.arsnouveau.setup.registry.RecipeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class RitualAnimalSummoning extends AbstractRitual {
    private final MobCategory category = MobCategory.CREATURE;
    private WeightedList<EntityType<?>> mobs;

    private Optional<RecipeHolder<SummonRitualRecipe>> recipe;

    private Optional<RecipeHolder<SummonRitualRecipe>> getRecipe() {
        return RecipeLookup.byType(getWorld(), RecipeRegistry.SUMMON_RITUAL_TYPE.get()).stream()
                .filter(holder -> holder.value().matches(getConsumedItems())).findFirst();
    }

    private WeightedList<EntityType<?>> getMobs(Level world) {
        var configured = recipe.map(RecipeHolder::value).orElse(null);
        if (configured != null && configured.mobSource == SummonRitualRecipe.MobSource.MOB_LIST) {
            return configured.mobs;
        }
        var spawnEntries = world.getBiome(getPos()).value().getMobSettings().getMobs(category).unwrap();
        return WeightedList.of(spawnEntries.stream()
                .filter(entry -> !BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entry.value().type()).is(EntityTags.ANIMAL_SUMMON_BLACKLIST))
                .map(entry -> entry.map(MobSpawnSettings.SpawnerData::type)).toList());
    }

    @Override
    public void onStart(@Nullable Player player) {
        super.onStart(player);
        if (tile == null || getWorld() == null || getPos() == null) return;
        recipe = getRecipe();
        mobs = getMobs(getWorld());
    }

    @Override
    protected void tick() {

        if (!(getWorld() instanceof ServerLevel world) || getPos() == null) return;

        if (recipe == null) recipe = getRecipe();

        //update the mob list if not initialized
        if (mobs == null) mobs = getMobs(world);

        //every 60 ticks, spawn a mob. 1 tick = 1/20th of a second
        if (world.getGameTime() % 60 == 0) {

            //randomize the spawn position
            BlockPos summonPos = getPos().above().east(rand.nextInt(3) - rand.nextInt(6)).north(rand.nextInt(3) - rand.nextInt(6));

            mobs.getRandom(rand).ifPresent(type -> {
                Entity mob = type.create(world, EntitySpawnReason.MOB_SUMMONED);
                if (mob != null && summon(world, mob, summonPos)) {
                    incrementProgress();
                }
            });

            recipe.ifPresentOrElse(recipe -> {
                if (getProgress() >= recipe.value().count) {
                    setFinished();
                }
            }, () -> {
                if (getProgress() >= 5) {
                    setFinished();
                }
            });
        }
    }

    private boolean summon(ServerLevel level, Entity mob, BlockPos pos) {
        mob.setPos(pos.getX(), pos.getY(), pos.getZ());
        if (!level.addFreshEntity(mob)) {
            return false;
        }
        level.sendParticles(ParticleTypes.END_ROD, pos.getX(), pos.getY() + 0.1, pos.getZ(), 10, 0.1, 0.1, 0.1, 0.05);
        return true;
    }

    @Override
    public boolean canStart(@Nullable Player player) {
        if (getConsumedItems().size() == 0) {
            return true;
        }
        return getRecipe().isPresent();
    }

    @Override
    public boolean canConsumeItem(ItemStack stack) {
        return getConsumedItems().isEmpty() && RecipeLookup.byType(getWorld(), RecipeRegistry.SUMMON_RITUAL_TYPE.get()).stream()
                .anyMatch(holder -> holder.value().augment.test(stack));
    }

    @Override
    public String getLangName() {
        return "Summon Animals";
    }

    @Override
    public String getLangDescription() {
        return "Summons a random variety of wild animals native to the biome the ritual is in.";
    }

    @Override
    public Identifier getRegistryName() {
        return ArsNouveau.prefix( RitualLib.ANIMAL_SUMMON);
    }
}
