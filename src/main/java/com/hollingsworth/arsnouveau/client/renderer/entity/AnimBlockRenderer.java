package com.hollingsworth.arsnouveau.client.renderer.entity;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.client.renderer.MovingBlockModels;
import com.hollingsworth.arsnouveau.common.block.MageBlock;
import com.hollingsworth.arsnouveau.common.entity.AnimBlockSummon;
import com.hollingsworth.arsnouveau.common.entity.AnimHeadSummon;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.RenderShape;

import java.util.function.BiConsumer;

public class AnimBlockRenderer<T extends AnimBlockSummon> extends ArsEntityRenderer<T> {
    private static final Identifier TEXTURE = ArsNouveau.prefix("textures/entity/anim_block.png");
    private static final Identifier MODEL = ArsNouveau.prefix("animated_block");
    private static final Identifier ANIMATIONS = ArsNouveau.prefix("animated_block_animations");
    private static final DataTicket<Boolean> RENDER_MAGE_BLOCK = DataTicket.create("ars_nouveau:animated_mage_block", Boolean.class);
    private static final DataTicket<MovingBlockRenderState> BLOCK = DataTicket.create("ars_nouveau:animated_block_state", MovingBlockRenderState.class);
    private static final DataTicket<ItemStackRenderState> HEAD = DataTicket.create("ars_nouveau:animated_head", ItemStackRenderState.class);

    public AnimBlockRenderer(EntityRendererProvider.Context context) {
        super(context, new GeoModel<T>() {
            @Override
            public Identifier getModelResource(GeoRenderState state) {
                return MODEL;
            }

            @Override
            public Identifier getTextureResource(GeoRenderState state) {
                return TEXTURE;
            }

            @Override
            public Identifier getAnimationResource(T entity) {
                return ANIMATIONS;
            }
        });
        withScale(0.8f);
        withRenderLayer(new GeoRenderLayer<T, Void, State>(this) {
            @Override
            public void addRenderData(T entity, Void related, State state, float partialTick) {
                var block = entity.getBlockState();
                boolean mageBlock = block.getBlock() instanceof MageBlock;
                state.addGeckolibData(RENDER_MAGE_BLOCK, mageBlock);
                if (entity instanceof AnimHeadSummon head) {
                    ItemStackRenderState item = new ItemStackRenderState();
                    context.getItemModelResolver().updateForLiving(item, head.getStack(), ItemDisplayContext.HEAD, head);
                    state.addGeckolibData(HEAD, item);
                } else if (!mageBlock && block.getRenderShape() == RenderShape.MODEL
                        && block != entity.level().getBlockState(entity.blockPosition())) {
                    state.addGeckolibData(BLOCK, MovingBlockModels.capture(entity.level(), entity.blockPosition().above(),
                            entity.getOnPos(), block));
                }
            }

            @Override
            public void addPerBoneRender(RenderPassInfo<State> pass, BiConsumer<GeoBone, PerBoneRender<State>> register) {
                var block = pass.getGeckolibData(BLOCK);
                var head = pass.getGeckolibData(HEAD);
                if (block == null && head == null) {
                    return;
                }
                pass.model().getBone("block").ifPresent(bone -> register.accept(bone, (bonePass, blockBone, collector) -> {
                    var pose = bonePass.poseStack();
                    pose.pushPose();
                    if (head != null) {
                        pose.mulPose(Axis.YP.rotationDegrees(180));
                        pose.translate(0, 0.2, 0);
                        pose.scale(1.4f, 1.4f, 1.4f);
                        head.submit(pose, collector, bonePass.packedLight(), OverlayTexture.NO_OVERLAY, bonePass.renderState().outlineColor);
                    } else {
                        pose.translate(-0.5, -0.5, -0.5);
                        collector.submitMovingBlock(pose, block);
                    }
                    pose.popPose();
                }));
            }
        });
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        boolean mageBlock = pass.getOrDefaultGeckolibData(RENDER_MAGE_BLOCK, false);
        bones.ifPresent("block", bone -> bone.skipRender(!mageBlock));
    }

    @Override
    public int getRenderColor(T entity, Void related, float partialTick) {
        return ARGB.color(0.75f, entity.getColor());
    }
}
