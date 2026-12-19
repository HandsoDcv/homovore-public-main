package dev.leonetic.util;

import dev.cattyn.catformat.text.Modifier;
import dev.cattyn.catformat.text.TextWrapper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Component wrapper for catformat. Replaces the catformat-fabric module, which is compiled
 * against remapped class names and therefore cannot be used with the unobfuscated 26.x jars.
 */
public final class ComponentTextWrapper implements TextWrapper<MutableComponent> {

    @Override
    public MutableComponent colored(MutableComponent text, int color) {
        return text.withColor(color);
    }

    @Override
    public MutableComponent concat(MutableComponent left, MutableComponent right) {
        return left.append(right);
    }

    @Override
    public MutableComponent modify(MutableComponent text, int modifiers) {
        if (Modifier.BOLD.isIn(modifiers)) text.withStyle(ChatFormatting.BOLD);
        if (Modifier.ITALIC.isIn(modifiers)) text.withStyle(ChatFormatting.ITALIC);
        if (Modifier.UNDERLINE.isIn(modifiers)) text.withStyle(ChatFormatting.UNDERLINE);
        if (Modifier.STRIKETHROUGH.isIn(modifiers)) text.withStyle(ChatFormatting.STRIKETHROUGH);
        if (Modifier.OBFUSCATED.isIn(modifiers)) text.withStyle(ChatFormatting.OBFUSCATED);
        return text;
    }

    @Override
    public MutableComponent newText(String text) {
        return Component.literal(text);
    }
}
