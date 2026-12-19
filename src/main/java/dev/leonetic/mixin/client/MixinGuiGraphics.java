package dev.leonetic.mixin.client;

import dev.leonetic.util.render.font.Fonts;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class MixinGuiGraphics {

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V",
            at = @At("HEAD"), cancellable = true)
    private void homovore$onDrawString(Font font, String text, int x, int y, int color, boolean shadow, CallbackInfo ci) {
        if (text == null || text.isEmpty() || !Fonts.drawOverrideActive()) return;
        try {
            Fonts.renderOverrideString((GuiGraphicsExtractor) (Object) this, text, x, y, color, shadow);
            ci.cancel();
        } catch (Exception ignored) {}
    }

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V",
            at = @At("HEAD"), cancellable = true)
    private void homovore$onDrawStringPlain(Font font, String text, int x, int y, int color, CallbackInfo ci) {
        if (text == null || text.isEmpty() || !Fonts.drawOverrideActive()) return;
        try {
            Fonts.renderOverrideString((GuiGraphicsExtractor) (Object) this, text, x, y, color, false);
            ci.cancel();
        } catch (Exception ignored) {}
    }

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
            at = @At("HEAD"), cancellable = true)
    private void homovore$onDrawFormatted(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow, CallbackInfo ci) {
        if (text == null || !Fonts.drawOverrideActive()) return;
        try {
            Fonts.renderOverrideText((GuiGraphicsExtractor) (Object) this, text, x, y, color, shadow);
            ci.cancel();
        } catch (Exception ignored) {}
    }

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)V",
            at = @At("HEAD"), cancellable = true)
    private void homovore$onDrawFormattedPlain(Font font, FormattedCharSequence text, int x, int y, int color, CallbackInfo ci) {
        if (text == null || !Fonts.drawOverrideActive()) return;
        try {
            Fonts.renderOverrideText((GuiGraphicsExtractor) (Object) this, text, x, y, color, false);
            ci.cancel();
        } catch (Exception ignored) {}
    }
}
