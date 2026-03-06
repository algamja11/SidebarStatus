package com.gamja.sbstatus.mixin;

import com.gamja.sbstatus.Constants;
import com.gamja.sbstatus.SidebarRenderer;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MixinGui {
	@Inject(at = @At("HEAD"), method = "renderEffects", cancellable = true)
    private void renderEffects(GuiGraphics drawContext, DeltaTracker deltaTracker, CallbackInfo ci) {
        // cancel default status effect rendering
        ci.cancel();
    }

    @ModifyVariable(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0), ordinal = 6)
    private int overridePos(int yPos, @Local(ordinal = 5) int totalHeight) {
        SidebarRenderer instance = Constants.getSidebarStatus();
        if (instance != null && instance.scoreboardPos != -1) {
            instance.scoreboardHeight = totalHeight;
            return instance.scoreboardPos;
        }
        return yPos;
    }
}