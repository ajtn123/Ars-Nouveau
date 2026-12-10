package com.hollingsworth.arsnouveau.common.mixin;

import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.Component;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ChatComponent.class)
public interface ChatComponentAccessor {
//    @Accessor
//    List<String> getRecentChat();

    @Invoker("addMessage")
    void arsNouveau$addMessage(Component content, MessageSignature signature, GuiMessageSource source, GuiMessageTag tag);

    @Accessor
    List<GuiMessage> getAllMessages();

    @Accessor
    List<GuiMessage.Line> getTrimmedMessages();
}
