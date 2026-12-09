package net.euruseve.slotglow.mixin;

import net.euruseve.slotglow.config.Config;
import net.euruseve.slotglow.util.ColorUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

    @Shadow @Final private static Identifier SLOT_HIGHLIGHT_BACK_SPRITE;

    @Shadow @Final protected Slot slot;

    @Inject(method = "extractSlotHighlight", at = @At("HEAD"), cancellable = true)
    private void slotglow$customHighlight(GuiGraphicsExtractor graphics, Identifier highlightSprite, CallbackInfo ci) {
        Config.HighlightMode mode = Config.getHighlightMode();

        if (mode == Config.HighlightMode.DEFAULT) {
            return;
        }

        boolean isBack = highlightSprite.equals(SLOT_HIGHLIGHT_BACK_SPRITE);

        if (mode == Config.HighlightMode.NO_DIM) {
            if (!isBack) {
                ci.cancel();
            }
            return;
        }

        if (isBack && slotglow$shouldHighlight()) {
            AbstractWidget self = (AbstractWidget) (Object) this;
            int x = self.getX() + 1;
            int y = self.getY() + 1;
            int color = Config.getHighlightColor();

            int lightColor = ColorUtils.adjustBrightness(color, 60);
            int darkColor = ColorUtils.adjustBrightness(color, -60);

            graphics.fill(x, y, x + 16, y + 16, color);

            graphics.fill(x - 1, y - 1, x + 17, y, lightColor);
            graphics.fill(x - 1, y, x, y + 17, lightColor);

            graphics.fill(x - 1, y + 16, x + 17, y + 17, darkColor);
            graphics.fill(x + 16, y - 1, x + 17, y + 17, darkColor);
        }
        ci.cancel();
    }

    private boolean slotglow$shouldHighlight() {
        AbstractWidget self = (AbstractWidget) (Object) this;
        boolean keyboardFocused = self.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard();
        return keyboardFocused || self.isHovered() && this.slot.isHighlightable();
    }
}