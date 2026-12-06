package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class ArsEntityModel<T extends GeoAnimatable> extends GeoModel<T> {
    static final DataTicket<BonePose> BONE_POSE = DataTicket.create("ars_nouveau:entity_bone_pose", BonePose.class);
    protected static final DataTicket<Identifier> MODEL_LOCATION = DataTicket.create("ars_nouveau:entity_model", Identifier.class);
    protected static final DataTicket<Identifier> TEXTURE_LOCATION = DataTicket.create("ars_nouveau:entity_texture", Identifier.class);

    @Override
    public void addAdditionalStateData(T entity, Object relatedObject, GeoRenderState state) {
        super.addAdditionalStateData(entity, relatedObject, state);
        BonePose pose = new BonePose();
        capturePose(entity, state, pose);
        state.addGeckolibData(BONE_POSE, pose);
    }

    protected abstract void capturePose(T entity, GeoRenderState state, BonePose pose);

    protected static final class BonePose {
        private final List<Consumer<BoneSnapshots>> changes = new ArrayList<>();

        public void rotateX(String name, float rotation) {
            changes.add(bones -> bones.ifPresent(name, bone -> bone.setRotX(rotation)));
        }

        public void rotateY(String name, float rotation) {
            changes.add(bones -> bones.ifPresent(name, bone -> bone.setRotY(rotation)));
        }

        public void hide(String name, boolean hidden) {
            changes.add(bones -> bones.ifPresent(name, bone -> bone.skipRender(hidden)));
        }

        void apply(BoneSnapshots bones) {
            changes.forEach(change -> change.accept(bones));
        }
    }
}
