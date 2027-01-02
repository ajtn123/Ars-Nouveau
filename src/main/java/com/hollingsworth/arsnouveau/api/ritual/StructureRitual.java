package com.hollingsworth.arsnouveau.api.ritual;

import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import com.hollingsworth.arsnouveau.common.mixin.structure.StructureTemplateAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class StructureRitual extends AbstractRitual {
    public Identifier structure;
    public BlockPos offset;
    public List<StructureTemplate.StructureBlockInfo> blocks = new ArrayList<>();
    public List<StructureTemplate.StructureEntityInfo> entityInfoList = new ArrayList<>();
    public int index;
    public int sourceRequired;
    public boolean hasConsumed;
    public ResourceKey<Biome> biome;

    public StructureRitual(Identifier structure, BlockPos offset, int sourceRequired, ResourceKey<Biome> biome){
        this.structure = structure;
        this.offset = offset;
        this.sourceRequired = sourceRequired;
        this.hasConsumed = sourceRequired == 0;
        this.biome = biome;
    }

    @Override
    public void onStart(@Nullable Player player) {
        super.onStart(player);
        if(getWorld().isClientSide())
            return;
        setup();
    }

    public void setup(){
        if(getWorld().isClientSide())
            return;
        StructureTemplateManager manager = getWorld().getServer().getStructureManager();
        StructureTemplate structureTemplate = manager.getOrCreate(structure);
        List<StructureTemplate.StructureBlockInfo> infoList = structureTemplate.palettes.get(0).blocks();
        blocks = new ArrayList<>(infoList.stream().filter(b -> !b.state().isAir()).toList());
        blocks.sort(new StructureComparator(getPos(), offset));
        entityInfoList = new ArrayList<>(((StructureTemplateAccessor) structureTemplate).getEntityInfoList());
    }

    @Override
    protected void tick() {
        if(getWorld().isClientSide())
            return;
        if(!hasConsumed){
            setNeedsSource(true);
            return;
        }
        int placeCount = 0;
        while(placeCount < 5){
            if (index >= blocks.size()) {
                for(StructureTemplate.StructureEntityInfo entityInfo : entityInfoList){
                    BlockPos translatedPos = getPos().offset(entityInfo.blockPos.getX(), entityInfo.blockPos.getY(), entityInfo.blockPos.getZ()).offset(offset);
                    Optional<Entity> entity;
                    try{
                        CompoundTag entityTag = entityInfo.nbt.copy();
                        entityTag.remove("UUID");
                        entity = EntityType.create(TagValueInput.create(ProblemReporter.DISCARDING, getWorld().registryAccess(), entityTag), getWorld(), EntitySpawnReason.STRUCTURE);
                    }catch (Exception e){
                        continue;
                    }
                    if(entity.isPresent()){
                        entity.get().snapTo(translatedPos, entity.get().getYRot(), entity.get().getXRot());
                        getWorld().addFreshEntity(entity.get());
                    }
                }
                setFinished();
                return;
            }
            StructureTemplate.StructureBlockInfo blockInfo = blocks.get(index);
            BlockPos translatedPos = getPos().offset(blockInfo.pos().getX(), blockInfo.pos().getY(), blockInfo.pos().getZ()).offset(offset);
            if (getWorld().getBlockState(translatedPos).canBeReplaced()) {
                getWorld().setBlock(translatedPos, blockInfo.state(), 2);
                BlockEntity blockentity1 = getWorld().getBlockEntity(translatedPos);
                if (blockentity1 != null && blockInfo.nbt() != null) {
                    CompoundTag blockData = blockInfo.nbt().copy();
                    if (blockentity1 instanceof RandomizableContainerBlockEntity) {
                        blockData.putLong("LootTableSeed", getWorld().getRandom().nextLong());
                    }
                    blockentity1.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, getWorld().registryAccess(), blockData));
                }
                getWorld().playSound(null, translatedPos, blockInfo.state().getSoundType(getWorld(), translatedPos, null).getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                placeCount++;
                if(biome != null){
                    RitualUtil.changeBiome(getWorld(), translatedPos, biome);
                }
            }
            index++;
        }
    }

    @Override
    public void setNeedsSource(boolean needMana) {
        super.setNeedsSource(needMana);
        if(!needMana){
            hasConsumed = true;
        }
    }

    @Override
    public void read(ValueInput input) {
        super.read(input);
        index = input.getIntOr("index", 0);
        hasConsumed = input.getBooleanOr("hasConsumed", false);
        setup();
    }

    @Override
    public void write(ValueOutput output) {
        super.write(output);
        output.putInt("index", index);
        output.putBoolean("hasConsumed", hasConsumed);
    }

    @Override
    public int getSourceCost() {
        return sourceRequired;
    }

    @Override
    public abstract Identifier getRegistryName();
}
