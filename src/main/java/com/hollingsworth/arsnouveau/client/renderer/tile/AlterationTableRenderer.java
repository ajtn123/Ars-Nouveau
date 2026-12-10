package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.api.util.PerkUtil;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.AlterationTable;
import com.hollingsworth.arsnouveau.common.block.ThreePartBlock;
import com.hollingsworth.arsnouveau.common.block.tile.AlterationTile;
import com.hollingsworth.arsnouveau.common.items.data.StackPerkHolder;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class AlterationTableRenderer extends ArsGeoBlockRenderer<AlterationTile> {
    private static final GenericModel<AlterationTile> MODEL = new GenericModel<AlterationTile>("alteration_table").withEmptyAnim();
    private static final DataTicket<Display> DISPLAY = DataTicket.create("ars_nouveau:alteration_display", Display.class);

    public AlterationTableRenderer(BlockEntityRendererProvider.Context context) {
        super(context, MODEL);
    }

    private static boolean isHead(BlockState state) {
        return state.is(BlockRegistry.ALTERATION_TABLE.get()) && state.getValue(AlterationTable.PART) == ThreePartBlock.HEAD;
    }

    @Override
    public boolean shouldRender(AlterationTile tile, Vec3 cameraPosition) {
        return isHead(tile.getBlockState()) && super.shouldRender(tile, cameraPosition);
    }

    @Override
    public void addRenderData(AlterationTile tile, Void related, State state, float partialTick) {
        if (!isHead(tile.getBlockState())) {
            return;
        }
        var armor = captureItem(tile, tile.armorStack, ItemDisplayContext.FIXED);
        double bob = Mth.smoothstepDerivative((Math.sin((ClientInfo.ticksInGame + partialTick) / 20f) + 1) / 2) * 0.0625;
        if (tile.newPerkTimer >= 0) {
            double progress = Math.abs(tile.newPerkTimer - 20) / 20f;
            bob = 0.625 * (1 - Mth.smoothstep(progress));
        }

        List<ItemStackRenderState> perks = new ArrayList<>();
        for (int i = 0; i < Math.min(3, tile.perkList.size()); i++) {
            perks.add(captureItem(tile, tile.perkList.get(i), ItemDisplayContext.FIXED));
        }
        List<Component> labels = new ArrayList<>();
        if (PerkUtil.getPerkHolder(tile.armorStack) instanceof StackPerkHolder<?> holder) {
            var slots = holder.getSlotsForTier(tile.armorStack);
            for (int i = 0; i < Math.min(3, slots.size()); i++) {
                labels.add(Component.translatable("enchantment.level." + slots.get(i).value()).withStyle(ChatFormatting.BOLD));
            }
        }
        state.addGeckolibData(DISPLAY, new Display(tile.getBlockState().getValue(AlterationTable.FACING), armor, bob, perks, labels));
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<State> pass) {
        PoseStack pose = pass.poseStack();
        switch (pass.getGeckolibData(DISPLAY).facing()) {
            case NORTH -> {
                pose.mulPose(Axis.YP.rotationDegrees(-90));
                pose.translate(1, 0, 0);
            }
            case SOUTH -> {
                pose.mulPose(Axis.YP.rotationDegrees(270));
                pose.translate(-1, 0, 0);
            }
            case WEST -> {
                pose.mulPose(Axis.YP.rotationDegrees(270));
                pose.translate(0, 0, -1);
            }
            case EAST -> {
                pose.mulPose(Axis.YP.rotationDegrees(-90));
                pose.translate(0, 0, 1);
            }
            default -> {}
        }
        super.adjustRenderPose(pass);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<State> pass, BoneSnapshots bones) {
        super.adjustModelBonesForRender(pass, bones);
        for (String row : List.of("top", "mid", "bot")) {
            for (int slot = 1; slot <= 3; slot++) {
                bones.ifPresent(row + "_" + slot, bone -> bone.skipRender(true));
            }
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Display display = state.getGeckolibData(DISPLAY);
        if (display == null) {
            return;
        }
        super.submit(state, pose, collector, camera);
        pose.pushPose();
        switch (display.facing()) {
            case NORTH -> {
                pose.mulPose(Axis.YP.rotationDegrees(-90));
                pose.translate(1.55, 0, -0.5);
            }
            case SOUTH -> {
                pose.mulPose(Axis.YP.rotationDegrees(90));
                pose.translate(0.55, 0, 0.5);
            }
            case WEST -> pose.translate(1.55, 0, 0.5);
            case EAST -> {
                pose.mulPose(Axis.YP.rotationDegrees(180));
                pose.translate(0.55, 0, -0.5);
            }
            default -> {}
        }

        if (!display.armor().isEmpty()) {
            pose.pushPose();
            pose.translate(0, 0.2, 0);
            pose.scale(0.75f, 0.75f, 0.75f);
            pose.translate(-1.5, 1.95, 0);
            pose.scale(0.5f, 0.5f, 0.5f);
            pose.translate(0, display.bob(), 0);
            display.armor().submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }

        var model = MODEL.getBakedModel(MODEL.getModelResource(state));
        var slate = model.getBone("display").orElse(null);
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < Math.max(display.perks().size(), display.labels().size()); i++) {
            var slot = model.getBone("top_" + (i + 1)).orElse(null);
            if (i < display.perks().size() && !display.perks().get(i).isEmpty()) {
                pose.pushPose();
                pose.translate(-0.25, 0.74 - 0.175 * i, -0.3 - 0.175 * i);
                applySlateRotation(pose, slate, slot);
                pose.scale(0.18f, 0.18f, 0.18f);
                display.perks().get(i).submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                pose.popPose();
            }
            if (i < display.labels().size()) {
                pose.pushPose();
                pose.translate(0.25, 1 - 0.175 * i, -0.05 - 0.175 * i);
                applySlateRotation(pose, slate, slot);
                pose.translate(0.0815, -0.2, 0);
                pose.scale(-0.02f, -0.02f, -0.02f);
                Component label = display.labels().get(i);
                float x = (font.width("WWW") - font.width(label)) / 2f;
                collector.submitText(pose, x, font.lineHeight / 2f, label.getVisualOrderText(), false,
                        Font.DisplayMode.NORMAL, state.lightCoords, 0xff5b5b5b, 0, 0);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static void applySlateRotation(PoseStack pose, com.geckolib.cache.model.GeoBone slate, com.geckolib.cache.model.GeoBone slot) {
        if (slate != null) {
            pose.mulPose(Axis.ZP.rotation(-slate.baseRotZ()));
            pose.mulPose(Axis.YP.rotation(-slate.baseRotY()));
            pose.mulPose(Axis.XP.rotation(-slate.baseRotX()));
        }
        if (slot != null) {
            slot.translateToPivotPoint(pose);
        }
    }

    public static GenericItemBlockRenderer getISTER() {
        return new GenericItemBlockRenderer(MODEL);
    }

    @Override
    public RenderType getRenderType(State state, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    @Override
    public AABB getRenderBoundingBox(AlterationTile tile) {
        return AABB.INFINITE;
    }

    private record Display(Direction facing, ItemStackRenderState armor, double bob, List<ItemStackRenderState> perks, List<Component> labels) {}
}
