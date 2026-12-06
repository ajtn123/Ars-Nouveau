package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.google.common.reflect.TypeToken;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class EntityItemLayer<T extends LivingEntity & GeoAnimatable> extends GeoRenderLayer<T, Void, ArsEntityRenderer.State> {
    private static final DataTicket<List<PreparedItem>> ITEMS =
            DataTicket.create("ars_nouveau:bone_items", new TypeToken<>() {});

    private final ItemModelResolver itemModels;
    private final Function<T, List<Attachment>> attachments;

    public EntityItemLayer(EntityRendererProvider.Context context, ArsEntityRenderer<T> renderer,
                           Function<T, List<Attachment>> attachments) {
        super(renderer);
        this.itemModels = context.getItemModelResolver();
        this.attachments = attachments;
    }

    @Override
    public void addRenderData(T entity, Void related, ArsEntityRenderer.State state, float partialTick) {
        List<PreparedItem> items = new ArrayList<>();
        for (Attachment attachment : attachments.apply(entity)) {
            if (attachment.stack().isEmpty()) {
                continue;
            }
            ItemStackRenderState item = new ItemStackRenderState();
            itemModels.updateForLiving(item, attachment.stack(), attachment.display(), entity);
            items.add(new PreparedItem(attachment.bone(), item, attachment.translation(), attachment.scale()));
        }
        state.addGeckolibData(ITEMS, items);
    }

    @Override
    public void addPerBoneRender(RenderPassInfo<ArsEntityRenderer.State> pass,
                                 BiConsumer<GeoBone, PerBoneRender<ArsEntityRenderer.State>> register) {
        for (PreparedItem item : pass.getOrDefaultGeckolibData(ITEMS, List.of())) {
            pass.model().getBone(item.bone()).ifPresent(bone -> register.accept(bone, (bonePass, ignored, collector) -> {
                var pose = bonePass.poseStack();
                pose.pushPose();
                pose.translate(item.translation().x, item.translation().y, item.translation().z);
                pose.scale((float) item.scale().x, (float) item.scale().y, (float) item.scale().z);
                item.item().submit(pose, collector, bonePass.packedLight(), OverlayTexture.NO_OVERLAY, bonePass.renderState().outlineColor);
                pose.popPose();
            }));
        }
    }

    public record Attachment(String bone, ItemStack stack, ItemDisplayContext display, Vec3 translation, Vec3 scale) {
        public static Attachment heldItem(ItemStack stack, double scale) {
            return new Attachment("item", stack, ItemDisplayContext.GROUND, new Vec3(0, -0.10, 0), new Vec3(scale, scale, scale));
        }
    }

    private record PreparedItem(String bone, ItemStackRenderState item, Vec3 translation, Vec3 scale) {}
}
