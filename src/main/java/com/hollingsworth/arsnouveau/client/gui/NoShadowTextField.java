package com.hollingsworth.arsnouveau.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.function.Function;

public class NoShadowTextField extends EditBox {
    public Function<String, Void> onClear;

    public NoShadowTextField(Font font, int x, int y, int width, int height, Component label) {
        this(font, x, y, width, height, null, label);
    }

    public NoShadowTextField(Font font, int x, int y, int width, int height, @Nullable EditBox copy, Component label) {
        super(font, x, y, width, height, copy, label);
        setTextShadow(false);
        setTextColor(0x808080);
    }

    @Override
    public void setTextColor(int color) {
        super.setTextColor(ARGB.opaque(color));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && isMouseOver(event.x(), event.y())) {
            setFocused(true);
            if (!getValue().isEmpty()) {
                if (onClear != null) {
                    onClear.apply("");
                }
                setValue("");
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
