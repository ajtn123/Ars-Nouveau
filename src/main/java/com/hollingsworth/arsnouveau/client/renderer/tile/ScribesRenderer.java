package com.hollingsworth.arsnouveau.client.renderer.tile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.RenderPassInfo;
import com.hollingsworth.arsnouveau.api.recipe.RecipeIngredients;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.renderer.item.GenericItemBlockRenderer;
import com.hollingsworth.arsnouveau.common.block.ScribesBlock;
import com.hollingsworth.arsnouveau.common.block.ThreePartBlock;
import com.hollingsworth.arsnouveau.common.block.tile.ScribesTile;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class ScribesRenderer extends ArsGeoBlockRenderer<ScribesTile> {
    private static final GenericModel<ScribesTile> MODEL = new GenericModel<>("scribes_table");
    private static final DataTicket<Display> DISPLAY = DataTicket.create("ars_nouveau:scribes_display", Display.class);
    private static final DataTicket<Direction> FACING = DataTicket.create("ars_nouveau:scribes_facing", Direction.class);

    public ScribesRenderer(BlockEntityRendererProvider.Context context) {
        super(context, MODEL);
    }

    private static boolean isHead(BlockState state) {
        return state.is(BlockRegistry.SCRIBES_BLOCK.get()) && state.getValue(ScribesBlock.PART) == ThreePartBlock.HEAD;
    }

    @Override
    public boolean shouldRender(ScribesTile tile, Vec3 cameraPosition) {
        return isHead(tile.getBlockState()) && super.shouldRender(tile, cameraPosition);
    }

    @Override
    public void addRenderData(ScribesTile tile, Void related, State state, float partialTick) {
        if (!isHead(tile.getBlockState())) {
            return;
        }
        state.addGeckolibData(FACING, tile.getBlockState().getValue(ScribesBlock.FACING));
        ItemStack pressed = tile.getStack();
        if (tile.crafting && tile.recipe != null) {
            pressed = tile.craftingTicks < 40
                    ? tile.recipe.value().getOutput().getItem().getDefaultInstance()
                    : ItemsRegistry.BLANK_GLYPH.get().getDefaultInstance();
        }
        List<OrbitingItem> ingredients = new ArrayList<>();
        if (tile.recipe != null && !tile.crafting) {
            List<Ingredient> inputs = tile.getRemainingRequired();
            for (int i = 0; i < inputs.size(); i++) {
                var choices = RecipeIngredients.itemHolders(inputs.get(i)).toList();
                if (!choices.isEmpty()) {
                    var choice = choices.get(Math.floorMod(ClientInfo.ticksInGame / 20, choices.size()));
                    ingredients.add(new OrbitingItem(captureItem(tile, choice.value().getDefaultInstance(), ItemDisplayContext.FIXED),
                            i, i * 360f / inputs.size()));
                }
            }
        }
        state.addGeckolibData(DISPLAY, new Display(captureItem(tile, pressed, ItemDisplayContext.FIXED),
                ingredients, 2f * ClientInfo.ticksInGame + partialTick));
    }

    @Override
    public void preRenderPass(RenderPassInfo<State> pass, SubmitNodeCollector collector) {
        // The facing-specific pose is relative to the corner of the table's head block.
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<State> pass) {
        PoseStack pose = pass.poseStack();
        pose.translate(-0.5, 0, 0.5);
        switch (pass.getGeckolibData(FACING)) {
            case NORTH -> {
                pose.mulPose(Axis.YP.rotationDegrees(-90));
                pose.translate(1, 0, -1);
            }
            case SOUTH -> {
                pose.mulPose(Axis.YP.rotationDegrees(270));
                pose.translate(-1, 0, -1);
            }
            case WEST -> {
                pose.mulPose(Axis.YP.rotationDegrees(270));
                pose.translate(0, 0, -2);
            }
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(-90));
            default -> {}
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        Display display = state.getGeckolibData(DISPLAY);
        if (display == null) {
            return;
        }
        super.submit(state, pose, collector, camera);
        Direction facing = state.getGeckolibData(FACING);
        Vec3 offset = switch (facing) {
            case WEST -> new Vec3(1, 0, 0.5);
            case EAST -> new Vec3(0, 0, 0.5);
            case SOUTH -> new Vec3(0.5, 0, 0);
            default -> new Vec3(0.5, 0, 1);
        };
        if (!display.pressed().isEmpty()) {
            pose.pushPose();
            pose.translate(offset.x, 1, offset.z);
            pose.mulPose(Axis.YP.rotationDegrees(90 - facing.getClockWise().toYRot()));
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.mulPose(Axis.ZP.rotationDegrees(facing == Direction.WEST || facing == Direction.NORTH ? 270 : 360));
            pose.scale(0.6f, 0.6f, 0.3f);
            display.pressed().submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }

        float ticks = display.ticks();
        for (OrbitingItem ingredient : display.ingredients()) {
            int i = ingredient.index();
            boolean even = i % 2 == 0;
            pose.pushPose();
            pose.translate(offset.x, 2, offset.z);
            pose.scale(0.25f, 0.25f, 0.25f);
            pose.mulPose(Axis.YP.rotationDegrees(ticks + ingredient.angle()));
            pose.translate(1, -0.5 + (even ? -i : i) * Mth.sin(ticks / 60) * 0.0625, 1);
            pose.mulPose((even ? Axis.ZP : Axis.XP).rotationDegrees(ticks));
            ingredient.item().submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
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
    public AABB getRenderBoundingBox(ScribesTile tile) {
        return AABB.INFINITE;
    }

    private record Display(ItemStackRenderState pressed, List<OrbitingItem> ingredients, float ticks) {}
    private record OrbitingItem(ItemStackRenderState item, int index, float angle) {}
}
