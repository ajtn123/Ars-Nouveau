package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;

public abstract class ArsGeoBlockRenderer<T extends BlockEntity & GeoAnimatable> extends GeoBlockRenderer<T, ArsGeoBlockRenderer.State> {
    private final ItemModelResolver itemModels;

    public ArsGeoBlockRenderer(BlockEntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
        itemModels = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    protected ItemStackRenderState captureItem(T tile, ItemStack stack, ItemDisplayContext display) {
        ItemStackRenderState item = new ItemStackRenderState();
        if (stack != null && !stack.isEmpty()) {
            itemModels.updateForTopItem(item, stack, display, tile.getLevel(), null, (int) tile.getBlockPos().asLong());
        }
        return item;
    }

    public static class State extends BlockEntityRenderState implements GeoRenderState {
        private final Map<DataTicket<?>, Object> data = new HashMap<>();

        @Override
        public <D> void addGeckolibData(DataTicket<D> ticket, D value) {
            data.put(ticket, value);
        }

        @Override
        public boolean hasGeckolibData(DataTicket<?> ticket) {
            return data.containsKey(ticket);
        }

        @Override
        public Map<DataTicket<?>, Object> getDataMap() {
            return data;
        }
    }
}
