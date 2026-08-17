package dev.scrolltooltips.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import dev.scrolltooltips.ScrollTooltipsConfig;
import dev.scrolltooltips.TooltipScrollState;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = GuiGraphicsExtractor.class, priority = 1100)
public abstract class GuiGraphicsExtractorMixin {
	@Inject(
		method = "tooltip",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;positionTooltip(IIIIII)Lorg/joml/Vector2ic;"
		)
	)
	private void scrolltooltips$beforePosition(
		Font font,
		List<ClientTooltipComponent> components,
		int x,
		int y,
		ClientTooltipPositioner positioner,
		@Nullable Identifier style,
		CallbackInfo ci
	) {
		TooltipScrollState.unlock();
		TooltipScrollState.tick();
		TooltipScrollState.setTooltip(components);
	}

	@Inject(
		method = "tooltip",
		at = @At(
			value = "INVOKE",
			target = "Lorg/joml/Matrix3x2fStack;pushMatrix()Lorg/joml/Matrix3x2fStack;"
		)
	)
	private void scrolltooltips$applyOffset(
		Font font,
		List<ClientTooltipComponent> components,
		int x,
		int y,
		ClientTooltipPositioner positioner,
		@Nullable Identifier style,
		CallbackInfo ci,
		@Local(ordinal = 6) LocalIntRef effectiveX,
		@Local(ordinal = 7) LocalIntRef effectiveY
	) {
		if (!ScrollTooltipsConfig.get().enabled) {
			return;
		}

		effectiveX.set(effectiveX.get() + TooltipScrollState.getXOffset());
		effectiveY.set(effectiveY.get() + TooltipScrollState.getYOffset());

		if (ScrollTooltipsConfig.get().startOnTop && !TooltipScrollState.hasMoved() && effectiveY.get() < 4) {
			int originalY = effectiveY.get();
			effectiveY.set(4);
			TooltipScrollState.setInitialYOffset(4 - originalY);
		}
	}
}
