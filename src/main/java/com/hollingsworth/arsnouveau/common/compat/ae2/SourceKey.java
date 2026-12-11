package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.List;

/** AE2 stores all Source under a single key. */
public final class SourceKey extends AEKey {
    public static final Identifier ID = ArsNouveau.prefix("source");
    public static final Component NAME = Component.translatable("ars_nouveau.category.source");
    public static final SourceKey INSTANCE = new SourceKey();
    public static final AEKeyType TYPE = new AEKeyType(ID, SourceKey.class, NAME) {
        @Override public MapCodec<SourceKey> codec() { return MapCodec.unit(INSTANCE); }
        @Override public AEKey readFromPacket(RegistryFriendlyByteBuf buffer) { return INSTANCE; }
        @Override public int getAmountPerByte() { return 1000; }
        @Override public int getAmountPerOperation() { return 1000; }
    };

    private SourceKey() {}

    @Override public AEKeyType getType() { return TYPE; }
    @Override public AEKey dropSecondary() { return this; }
    @Override public Object getPrimaryKey() { return this; }
    @Override public Identifier getId() { return ID; }
    @Override public boolean hasComponents() { return false; }
    @Override public ItemStack wrapForDisplayOrFilter() { return new ItemStack(ItemsRegistry.SOURCE_GEM.get()); }
    @Override protected Component computeDisplayName() { return NAME; }
    @Override public void toTag(ValueOutput output) {}
    @Override public void writeToPacket(RegistryFriendlyByteBuf buffer) {}
    @Override public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {}
}
