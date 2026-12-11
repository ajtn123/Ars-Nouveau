package com.hollingsworth.arsnouveau.client.gui.radial_menu;

import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.registry.ModKeyBindings;
import com.hollingsworth.arsnouveau.setup.config.Config;
import com.mojang.blaze3d.platform.InputConstants;
import com.hollingsworth.arsnouveau.common.mixin.ClientInputAccessor;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

import java.util.List;

@EventBusSubscriber(Dist.CLIENT)
public class GuiRadialMenu<T> extends Screen {
    private static final float PRECISION = 5.0f;
    private static final int MAX_SLOTS = 20;

    private boolean closing;
    private boolean holdToOpenGUI;
    private RadialMenu<T> radialMenu;
    private List<RadialMenuSlot<T>> radialMenuSlots;
    final float OPEN_ANIMATION_LENGTH = 0.40f;
    private float totalTime;
    private float prevTick;
    private float extraTick;
    /**
     * Zero-Based index
     */
    private int selectedItem;

    public static <T> void open(RadialMenu<T> radialMenu) {
        Minecraft.getInstance().setScreen(new GuiRadialMenu<>(radialMenu));
    }

    public GuiRadialMenu(RadialMenu<T> radialMenu) {
        super(Component.literal(""));
        this.radialMenu = radialMenu;
        this.radialMenuSlots = this.radialMenu.getRadialMenuSlots();
        this.closing = false;
        this.holdToOpenGUI = !Config.TOGGLE_RADIAL_HUD.get();
        this.selectedItem = -1;
    }

    @SubscribeEvent
    public static void updateInputEvent(MovementInputUpdateEvent event) {
        Minecraft client = Minecraft.getInstance();
        if (!(client.screen instanceof GuiRadialMenu<?>)) return;

        Options options = client.options;
        var window = client.getWindow();
        var input = event.getInput();
        Input keys = new Input(
                InputConstants.isKeyDown(window, options.keyUp.getKey().getValue()),
                InputConstants.isKeyDown(window, options.keyDown.getKey().getValue()),
                InputConstants.isKeyDown(window, options.keyLeft.getKey().getValue()),
                InputConstants.isKeyDown(window, options.keyRight.getKey().getValue()),
                InputConstants.isKeyDown(window, options.keyJump.getKey().getValue()),
                InputConstants.isKeyDown(window, options.keyShift.getKey().getValue()),
                input.keyPresses.sprint());
        input.keyPresses = keys;
        float forward = (keys.forward() ? 1 : 0) - (keys.backward() ? 1 : 0);
        float sideways = (keys.left() ? 1 : 0) - (keys.right() ? 1 : 0);
        ((ClientInputAccessor) input).arsNouveau$setMoveVector(new Vec2(sideways, forward).normalized());
    }

    @Override
    public void tick() {
        if (totalTime != OPEN_ANIMATION_LENGTH){
            extraTick++;
        }

        if(holdToOpenGUI){
            int openRadialKey = ModKeyBindings.OPEN_RADIAL_HUD.getKey().getValue();
            boolean radialKeyIsDown = InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), openRadialKey);
            if(!radialKeyIsDown){
                if (this.selectedItem != -1) {
                    radialMenu.setCurrentSlot(selectedItem);
                }
                minecraft.player.closeContainer();
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        float openAnimation = closing ? 1.0f - totalTime / OPEN_ANIMATION_LENGTH : totalTime / OPEN_ANIMATION_LENGTH;

        float currTick = ClientInfo.partialTicks;
        totalTime += (currTick + extraTick - prevTick)/20f;
        extraTick = 0;
        prevTick = currTick;


        float animProgress = Mth.clamp(openAnimation, 0, 1);
        animProgress = (float) (1 - Math.pow(1 - animProgress, 3));
        float radiusIn = Math.max(0.1f, 45 * animProgress);
        float radiusOut = radiusIn * 2;
        float itemRadius = (radiusIn + radiusOut) * 0.5f;

        int centerOfScreenX = width / 2;
        int centerOfScreenY = height / 2;
        int numberOfSlices = Math.min(MAX_SLOTS, radialMenuSlots.size());
        if (numberOfSlices == 0) return;

        double mousePositionInDegreesInRelationToCenterOfScreen = Math.toDegrees(Math.atan2(mouseY - centerOfScreenY, mouseX - centerOfScreenX));
        double mouseDistanceToCenterOfScreen = Math.sqrt(Math.pow(mouseX - centerOfScreenX, 2) + Math.pow(mouseY - centerOfScreenY, 2));
        float slot0 = (((0 - 0.5f) / (float) numberOfSlices) + 0.25f) * 360;
        if (mousePositionInDegreesInRelationToCenterOfScreen < slot0) {
            mousePositionInDegreesInRelationToCenterOfScreen += 360;
        }







        boolean hasMouseOver = false;
        int mousedOverSlot = -1;

        if (!closing) {
            selectedItem = -1;
            for (int i = 0; i < numberOfSlices; i++) {
                float sliceBorderLeft = (((i - 0.5f) / (float) numberOfSlices) + 0.25f) * 360;
                float sliceBorderRight = (((i + 0.5f) / (float) numberOfSlices) + 0.25f) * 360;
                if (mousePositionInDegreesInRelationToCenterOfScreen >= sliceBorderLeft && mousePositionInDegreesInRelationToCenterOfScreen < sliceBorderRight && mouseDistanceToCenterOfScreen >= radiusIn && mouseDistanceToCenterOfScreen < radiusOut) {
                    selectedItem = i;
                    break;
                }
            }
        }


        for (int i = 0; i < numberOfSlices; i++) {
            float sliceBorderLeft = (((i - 0.5f) / (float) numberOfSlices) + 0.25f) * 360;
            float sliceBorderRight = (((i + 0.5f) / (float) numberOfSlices) + 0.25f) * 360;
            if (selectedItem == i) {
                drawSlice(graphics, centerOfScreenX, centerOfScreenY, radiusIn, radiusOut, sliceBorderLeft, sliceBorderRight, 0x3c3fa1bf);
                hasMouseOver = true;
                mousedOverSlot = selectedItem;
            } else
                drawSlice(graphics, centerOfScreenX, centerOfScreenY, radiusIn, radiusOut, sliceBorderLeft, sliceBorderRight, 0x40000000);
        }


        if (hasMouseOver && mousedOverSlot != -1) {
            int adjusted = ((mousedOverSlot + (numberOfSlices / 2 + 1)) % numberOfSlices) - 1;
            adjusted = adjusted == -1 ? numberOfSlices - 1 : adjusted;
            graphics.centeredText(font, radialMenuSlots.get(adjusted).slotName(), width / 2, (height - font.lineHeight) / 2, (16777215 | 0xFF000000));
        }

        for (int i = 0; i < numberOfSlices; i++) {
            ItemStack stack = new ItemStack(Blocks.DIRT);
            float angle1 = ((i / (float) numberOfSlices) - 0.25f) * 2 * (float) Math.PI;
            if (numberOfSlices % 2 != 0) {
                angle1 += Math.PI / numberOfSlices;
            }
            float posX = centerOfScreenX - 8 + itemRadius * (float) Math.cos(angle1);
            float posY = centerOfScreenY - 8 + itemRadius * (float) Math.sin(angle1);


            T primarySlotIcon = radialMenuSlots.get(i).primarySlotIcon();
            List<T> secondarySlotIcons = radialMenuSlots.get(i).secondarySlotIcons();
            if (primarySlotIcon != null) {
                radialMenu.drawIcon(primarySlotIcon, graphics, (int) posX, (int) posY, 16);
                if (secondarySlotIcons != null && !secondarySlotIcons.isEmpty()) {
                    drawSecondaryIcons(graphics, (int) posX, (int) posY, secondarySlotIcons);
                }
            }
            drawSliceName(graphics, String.valueOf(i + 1), stack, (int) posX, (int) posY);
        }

        if (mousedOverSlot != -1) {
            int adjusted = ((mousedOverSlot + (numberOfSlices / 2 + 1)) % numberOfSlices) - 1;
            adjusted = adjusted == -1 ? numberOfSlices - 1 : adjusted;
            selectedItem = adjusted;
        }
    }

    public void drawSecondaryIcons(GuiGraphicsExtractor ms, int positionXOfPrimaryIcon, int positionYOfPrimaryIcon, List<T> secondarySlotIcons) {
        if (!radialMenu.isShowMoreSecondaryItems()) {
            drawSecondaryIcon(ms, secondarySlotIcons.get(0), positionXOfPrimaryIcon, positionYOfPrimaryIcon, radialMenu.getSecondaryIconStartingPosition());
        } else {
            SecondaryIconPosition currentSecondaryIconPosition = radialMenu.getSecondaryIconStartingPosition();
            for (T secondarySlotIcon : secondarySlotIcons) {
                drawSecondaryIcon(ms, secondarySlotIcon, positionXOfPrimaryIcon, positionYOfPrimaryIcon, currentSecondaryIconPosition);
                currentSecondaryIconPosition = SecondaryIconPosition.getNextPositon(currentSecondaryIconPosition);
            }
        }
    }

    public void drawSecondaryIcon(GuiGraphicsExtractor poseStack, T item, int positionXOfPrimaryIcon, int positionYOfPrimaryIcon, SecondaryIconPosition secondaryIconPosition) {
        int offset = radialMenu.getOffset();
        switch (secondaryIconPosition) {
            case NORTH ->
                    radialMenu.drawIcon(item, poseStack, positionXOfPrimaryIcon + offset, positionYOfPrimaryIcon - 14 + offset, 10);
            case EAST ->
                    radialMenu.drawIcon(item, poseStack, positionXOfPrimaryIcon + 14 + offset, positionYOfPrimaryIcon + offset, 10);
            case SOUTH ->
                    radialMenu.drawIcon(item, poseStack, positionXOfPrimaryIcon + offset, positionYOfPrimaryIcon + 14 + offset, 10);
            case WEST ->
                    radialMenu.drawIcon(item, poseStack, positionXOfPrimaryIcon - 14 + offset, positionYOfPrimaryIcon + offset, 10);
        }
    }

    public void drawSliceName(GuiGraphicsExtractor graphics, String sliceName, ItemStack stack, int posX, int posY) {
        if (!radialMenu.isShowMoreSecondaryItems()) {
            graphics.itemDecorations(font, stack, posX + 5, posY, sliceName);
        } else {
            graphics.itemDecorations(font, stack, posX + 5, posY + 5, sliceName);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        int adjustedKey = key - 48;
        if (adjustedKey >= 0 && adjustedKey < radialMenuSlots.size()) {
            selectedItem = adjustedKey == 0 ? radialMenuSlots.size() : adjustedKey;
            selectedItem = selectedItem - 1; // Offset by 1 because 0 based indexing but users see 1 indexed
            confirmSelection();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        confirmSelection();
        return super.mouseClicked(event, doubleClick);
    }

    public void confirmSelection() {
        if (selectedItem != -1) {
            radialMenu.setCurrentSlot(selectedItem);
            minecraft.player.closeContainer();
        }
    }

    private static void drawSlice(GuiGraphicsExtractor graphics, float x, float y, float radiusIn, float radiusOut,
                                  float startAngle, float endAngle, int color) {
        var pose = new Matrix3x2f(graphics.pose());
        var scissor = graphics.peekScissorStack();
        int radius = Mth.ceil(radiusOut);
        var bounds = new ScreenRectangle(Mth.floor(x) - radius, Mth.floor(y) - radius, radius * 2 + 1, radius * 2 + 1)
                .transformMaxBounds(pose);
        graphics.submitGuiElementRenderState(new Slice(pose, x, y, radiusIn, radiusOut, startAngle, endAngle, color,
                scissor, scissor == null ? bounds : scissor.intersection(bounds)));
    }

    private record Slice(Matrix3x2fc pose, float x, float y, float innerRadius, float outerRadius,
                         float startAngle, float endAngle, int color, @Nullable ScreenRectangle scissorArea,
                         @Nullable ScreenRectangle bounds) implements GuiElementRenderState {
        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public void buildVertices(VertexConsumer vertices) {
            int sections = Math.max(1, Mth.ceil((endAngle - startAngle) / PRECISION));
            double start = Math.toRadians(startAngle);
            double step = Math.toRadians(endAngle - startAngle) / sections;
            for (int i = 0; i < sections; i++) {
                double first = start + i * step;
                double second = first + step;
                vertex(vertices, first, outerRadius);
                vertex(vertices, first, innerRadius);
                vertex(vertices, second, innerRadius);
                vertex(vertices, second, outerRadius);
            }
        }

        private void vertex(VertexConsumer vertices, double angle, float radius) {
            vertices.addVertexWith2DPose(pose, x + radius * (float) Math.cos(angle), y + radius * (float) Math.sin(angle))
                    .setColor(color);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

/*
Note: This code has been modified from David Quintana's solution.
Below is the required copyright notice.
Copyright (c) 2015, David Quintana <gigaherz@gmail.com>
All rights reserved.
Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:
    * Redistributions of source code must retain the above copyright
      notice, this list of conditions and the following disclaimer.
    * Redistributions in binary form must reproduce the above copyright
      notice, this list of conditions and the following disclaimer in the
      documentation and/or other materials provided with the distribution.
    * Neither the name of the author nor the
      names of the contributors may be used to endorse or promote products
      derived from this software without specific prior written permission.
THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY
DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
(INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/
