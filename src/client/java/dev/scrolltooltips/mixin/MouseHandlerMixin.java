package dev.scrolltooltips.mixin;

import dev.scrolltooltips.TooltipScrollState;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Inject(method = "onScroll", at = @At("HEAD"))
	private void scrolltooltips$onScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		TooltipScrollState.onMouseScroll(horizontal, vertical);
	}
}
