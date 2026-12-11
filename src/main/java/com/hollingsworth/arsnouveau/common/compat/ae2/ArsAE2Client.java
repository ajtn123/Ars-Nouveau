package com.hollingsworth.arsnouveau.common.compat.ae2;

import appeng.api.stacks.AEItemKey;
import appeng.client.api.AEKeyRenderer;
import appeng.client.api.AEKeyRendering;
import appeng.client.renderer.keytypes.ItemKeyRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.List;

final class ArsAE2Client implements AEKeyRenderer<SourceKey, ItemStackRenderState> {
    private final ItemKeyRenderer renderer = new ItemKeyRenderer();

    static void registerRenderer(FMLClientSetupEvent event) {
        event.enqueueWork(() -> AEKeyRendering.register(SourceKey.TYPE, SourceKey.class, new ArsAE2Client()));
    }

    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphicsExtractor graphics, int x, int y, SourceKey key) {
        renderer.drawInGui(minecraft, graphics, x, y, AEItemKey.of(key.wrapForDisplayOrFilter()));
    }

    @Override public Class<ItemStackRenderState> stateClass() { return ItemStackRenderState.class; }
    @Override public ItemStackRenderState createState() { return renderer.createState(); }

    @Override
    public void extract(ItemStackRenderState state, SourceKey key, Level level, int light) {
        renderer.extract(state, AEItemKey.of(key.wrapForDisplayOrFilter()), level, light);
    }

    @Override
    public void submit(PoseStack pose, ItemStackRenderState state, SubmitNodeCollector collector, int light) {
        renderer.submit(pose, state, collector, light);
    }

    @Override public List<Component> getTooltip(SourceKey key) { return List.of(key.getDisplayName()); }
}
