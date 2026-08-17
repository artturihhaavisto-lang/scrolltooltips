package dev.scrolltooltips;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ScrollTooltipsClient implements ClientModInitializer {
	public static final KeyMapping.Category CATEGORY =
		KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ScrollTooltips.MOD_ID, "keys"));

	public static KeyMapping moveUp;
	public static KeyMapping moveDown;
	public static KeyMapping reset;
	public static KeyMapping horizontal;

	@Override
	public void onInitializeClient() {
		ScrollTooltipsConfig.load();

		moveUp = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.scrolltooltips.moveUp",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_PAGE_UP,
			CATEGORY
		));
		moveDown = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.scrolltooltips.moveDown",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_PAGE_DOWN,
			CATEGORY
		));
		reset = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.scrolltooltips.reset",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_UNKNOWN,
			CATEGORY
		));
		horizontal = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.scrolltooltips.horizontal",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_UNKNOWN,
			CATEGORY
		));
	}
}
