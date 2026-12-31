package com.hollingsworth.arsnouveau.common.items.data;

import com.hollingsworth.arsnouveau.common.util.ANCodecs;
import com.hollingsworth.arsnouveau.setup.config.ServerConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public record WarpScrollData(Optional<BlockPos> pos, String dimension, Vec2 rotation, boolean crossDim) implements TooltipProvider {
    public static final Codec<WarpScrollData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.optionalFieldOf("pos").forGetter(WarpScrollData::pos),
            Codec.STRING.optionalFieldOf("dimension", "").forGetter(WarpScrollData::dimension),
            ANCodecs.VEC2.fieldOf("rotation").forGetter(WarpScrollData::rotation),
            Codec.BOOL.optionalFieldOf("crossDim", false).forGetter(WarpScrollData::crossDim)
    ).apply(instance, WarpScrollData::new));

    public WarpScrollData(boolean crossDim){
        this(Optional.empty(), "", new Vec2(0, 0), crossDim);
    }

    public WarpScrollData withCrossDim(boolean crossDim){
        return new WarpScrollData(pos, dimension, rotation, crossDim);
    }

    public boolean canTeleportWithDim(String dimension) {
        return this.dimension.equals(dimension) || crossDim;
    }

    public boolean canTeleportWithDim(Level level){
        return canTeleportWithDim(level.dimension().identifier().toString());
    }

    public boolean isValid() {
        return pos != null && pos.isPresent() && dimension != null && !dimension.isEmpty() && rotation != null;
    }

    @Override
    public void addToTooltip(Item.TooltipContext pContext, Consumer<Component> pTooltipAdder, TooltipFlag pTooltipFlag, net.minecraft.core.component.DataComponentGetter components) {
        if (!isValid()) {
            pTooltipAdder.accept(Component.translatable("ars_nouveau.warp_scroll.no_location").withStyle(ChatFormatting.GRAY));
            return;
        }
        var pos = this.pos.get();
        pTooltipAdder.accept(Component.translatable("ars_nouveau.position", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.GRAY));
        if(crossDim) {
            String dimId = dimension();
            if (dimId != null) {
                pTooltipAdder.accept(dimensionName(Identifier.parse(dimId)).copy().withStyle(ChatFormatting.GRAY));
            }
        }
        if (!ServerConfig.ENABLE_WARP_PORTALS.get()) {
            pTooltipAdder.accept(Component.translatable("ars_nouveau.warp_scroll.disabled_warp_portal").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }

    /** The name of a world. Ars Nouveau has names for the vanilla worlds only. Others use NeoForge's keys. */
    public static Component dimensionName(Identifier dimension) {
        return dimension.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) ?
                Component.translatable(dimension.getPath() + "." + dimension.getNamespace() + ".name") :
                Component.translatableWithFallback(dimension.toLanguageKey(Level.TRANSLATION_PREFIX), dimension.toString());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WarpScrollData that = (WarpScrollData) o;
        return crossDim == that.crossDim && rotation.equals(that.rotation) && Objects.equals(dimension, that.dimension) && pos.equals(that.pos);
    }

    @Override
    public int hashCode() {
        return Float.hashCode(rotation.x) +  Float.hashCode(rotation.y) + Objects.hash(pos, dimension, crossDim);
    }
}
