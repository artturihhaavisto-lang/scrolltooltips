package dev.scrolltooltips;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.scrolltooltips.mixin.ClientTextTooltipAccessor;
import dev.scrolltooltips.mixin.KeyMappingAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTextTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Tracks tooltip scroll offsets. Resets when the hovered tooltip content changes
 * or the screen closes.
 */
public final class TooltipScrollState {
	private static double currentX;
	private static double currentY;
	private static double targetX;
	private static double targetY;
	private static boolean moved;
	private static List<ClientTooltipComponent> currentTooltip;
	private static long unlockUntil;

	private TooltipScrollState() {
	}

	public static void tick() {
		ScrollTooltipsConfig config = ScrollTooltipsConfig.get();
		double smoothness = config.smoothness;
		currentX += (targetX - currentX) * smoothness;
		currentY += (targetY - currentY) * smoothness;

		if (!config.enabled) {
			return;
		}

		Window window = Minecraft.getInstance().getWindow();
		int up = keyCode(ScrollTooltipsClient.moveUp);
		int down = keyCode(ScrollTooltipsClient.moveDown);
		int horizontal = keyCode(ScrollTooltipsClient.horizontal);
		int reset = keyCode(ScrollTooltipsClient.reset);
		int speed = config.keyboardScrollSpeed;
		boolean holdHorizontal = isHorizontalHeld(window, horizontal, config);

		if (up != -1 && InputConstants.isKeyDown(window, up)) {
			if (holdHorizontal) {
				scrollLeft(speed);
			} else {
				scrollUp(speed);
			}
		} else if (down != -1 && InputConstants.isKeyDown(window, down)) {
			if (holdHorizontal) {
				scrollRight(speed);
			} else {
				scrollDown(speed);
			}
		} else if (reset != -1 && InputConstants.isKeyDown(window, reset)) {
			reset();
		}
	}

	public static int getXOffset() {
		return Mth.floor(currentX);
	}

	public static int getYOffset() {
		return Mth.floor(currentY);
	}

	public static boolean hasMoved() {
		return moved;
	}

	public static void setInitialYOffset(int offset) {
		targetY += offset;
		currentY = targetY;
	}

	public static void onMouseScroll(double horizontal, double vertical) {
		ScrollTooltipsConfig config = ScrollTooltipsConfig.get();
		if (!config.enabled || !isUnlocked()) {
			return;
		}

		Window window = Minecraft.getInstance().getWindow();
		int horizontalKey = keyCode(ScrollTooltipsClient.horizontal);
		boolean holdHorizontal = isHorizontalHeld(window, horizontalKey, config);
		int speed = config.scrollSpeed;

		if (holdHorizontal) {
			applyHorizontal(vertical, speed, config.invertHorizontal);
		} else {
			applyVertical(vertical, speed, config.invertVertical);
		}

		if (horizontal > 0) {
			scrollLeft(speed);
		} else if (horizontal < 0) {
			scrollRight(speed);
		}
	}

	public static void unlock() {
		unlockUntil = System.currentTimeMillis() + 100L;
	}

	public static void setTooltip(List<ClientTooltipComponent> components) {
		if (!sameTooltip(currentTooltip, components)) {
			resetOffsets();
			currentTooltip = components;
		}
	}

	public static void reset() {
		resetOffsets();
		currentTooltip = null;
	}

	private static void applyVertical(double vertical, int speed, boolean invert) {
		if (vertical == 0) {
			return;
		}
		boolean up = invert ? vertical < 0 : vertical > 0;
		if (up) {
			scrollUp(speed);
		} else {
			scrollDown(speed);
		}
	}

	private static void applyHorizontal(double vertical, int speed, boolean invert) {
		if (vertical == 0) {
			return;
		}
		boolean left = invert ? vertical < 0 : vertical > 0;
		if (left) {
			scrollLeft(speed);
		} else {
			scrollRight(speed);
		}
	}

	private static void scrollUp(int amount) {
		if (!isUnlocked()) {
			return;
		}
		targetY -= amount;
		moved = true;
	}

	private static void scrollDown(int amount) {
		if (!isUnlocked()) {
			return;
		}
		targetY += amount;
		moved = true;
	}

	private static void scrollLeft(int amount) {
		if (!isUnlocked()) {
			return;
		}
		targetX -= amount;
		moved = true;
	}

	private static void scrollRight(int amount) {
		if (!isUnlocked()) {
			return;
		}
		targetX += amount;
		moved = true;
	}

	private static void resetOffsets() {
		currentX = 0;
		currentY = 0;
		targetX = 0;
		targetY = 0;
		moved = false;
	}

	private static boolean isUnlocked() {
		return System.currentTimeMillis() <= unlockUntil;
	}

	private static boolean isHorizontalHeld(Window window, int horizontalKey, ScrollTooltipsConfig config) {
		if (horizontalKey != -1 && InputConstants.isKeyDown(window, horizontalKey)) {
			return true;
		}
		return config.useShiftForHorizontal && InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT);
	}

	private static int keyCode(net.minecraft.client.KeyMapping mapping) {
		if (mapping == null) {
			return -1;
		}
		return ((KeyMappingAccessor) mapping).scrolltooltips$getKey().getValue();
	}

	private static boolean sameTooltip(List<ClientTooltipComponent> a, List<ClientTooltipComponent> b) {
		if (a == null || b == null || a.size() != b.size()) {
			return false;
		}
		for (int i = 0; i < a.size(); i++) {
			ClientTooltipComponent left = a.get(i);
			ClientTooltipComponent right = b.get(i);
			boolean leftText = left instanceof ClientTextTooltip;
			boolean rightText = right instanceof ClientTextTooltip;
			if (leftText != rightText) {
				return false;
			}
			if (!leftText) {
				continue;
			}
			String textA = FormattedTextReader.read(((ClientTextTooltipAccessor) left).scrolltooltips$getText());
			String textB = FormattedTextReader.read(((ClientTextTooltipAccessor) right).scrolltooltips$getText());
			if (!textA.equals(textB)) {
				return false;
			}
		}
		return true;
	}
}
