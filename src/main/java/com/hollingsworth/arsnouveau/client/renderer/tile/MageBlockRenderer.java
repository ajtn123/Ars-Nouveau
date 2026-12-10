package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.constant.dataticket.DataTicket;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.entity.EnchantedMageblock;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.ARGB;

import java.util.HashMap;
import java.util.Map;

public class MageBlockRenderer extends GeoEntityRenderer<EnchantedMageblock, MageBlockRenderer.State> {
    private static final GenericModel<EnchantedMageblock> MODEL = new GenericModel<>("mage_block");

    public MageBlockRenderer(EntityRendererProvider.Context context) {
        super(context, MODEL);
    }

    @Override
    public State createRenderState(EnchantedMageblock entity, Void related) {
        return new State();
    }

    @Override
    public int getRenderColor(EnchantedMageblock entity, Void related, float partialTick) {
        return ARGB.opaque(entity.getParticleColor().getColor());
    }

    public static GenericItemBlockRenderer getISTER() {
        return new GenericItemBlockRenderer(MODEL);
    }

    public static class State extends EntityRenderState implements GeoRenderState {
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
