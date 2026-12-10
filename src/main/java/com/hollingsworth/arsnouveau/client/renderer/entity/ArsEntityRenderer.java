package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Map;

public class ArsEntityRenderer<T extends LivingEntity & GeoAnimatable> extends GeoEntityRenderer<T, ArsEntityRenderer.State> {
    public ArsEntityRenderer(EntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
    }

    @Override
    public State createRenderState(T entity, Void relatedObject) {
        return new State();
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        ArsEntityModel.BonePose pose = pass.getOrDefaultGeckolibData(ArsEntityModel.BONE_POSE, null);
        if (pose != null) {
            pose.apply(bones);
        }
    }

    public static class State extends LivingEntityRenderState implements GeoRenderState {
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
