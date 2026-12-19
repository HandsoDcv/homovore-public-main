package dev.leonetic.mixin.client;

import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(ChatComponent.class)
public interface ChatComponentAccessor {

    @Accessor("allMessages")
    List<GuiMessage> homovore$getAllMessages();

    @Accessor("trimmedMessages")
    List<GuiMessage.Line> homovore$getTrimmedMessages();

    @Invoker("refreshTrimmedMessages")
    void homovore$refreshTrimmedMessages();

    @Invoker("addMessage")
    void homovore$addMessage(net.minecraft.network.chat.Component component,
                             net.minecraft.network.chat.MessageSignature signature,
                             net.minecraft.client.multiplayer.chat.GuiMessageSource source,
                             net.minecraft.client.multiplayer.chat.GuiMessageTag tag);
}
