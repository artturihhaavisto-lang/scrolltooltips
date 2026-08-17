package dev.scrolltooltips.mixin;

import dev.scrolltooltips.TooltipScrollState;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Inject(method = "onClose", at = @At("HEAD"))
	private void scrolltooltips$resetOnClose(CallbackInfo ci) {
		TooltipScrollState.reset();
	}
}
