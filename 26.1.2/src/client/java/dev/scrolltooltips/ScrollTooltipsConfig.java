package dev.scrolltooltips;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ScrollTooltipsConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("scrolltooltips.json");

	public boolean enabled = true;
	public boolean useShiftForHorizontal = true;
	public boolean invertVertical = false;
	public boolean invertHorizontal = false;
	public boolean startOnTop = true;
	public int scrollSpeed = 10;
	public int keyboardScrollSpeed = 5;
	public double smoothness = 0.35;

	private static ScrollTooltipsConfig instance = new ScrollTooltipsConfig();

	private ScrollTooltipsConfig() {
	}

	public static ScrollTooltipsConfig get() {
		return instance;
	}

	public static void load() {
		if (Files.isRegularFile(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				ScrollTooltipsConfig loaded = GSON.fromJson(reader, ScrollTooltipsConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			} catch (IOException e) {
				ScrollTooltips.LOGGER.warn("Failed to read config, using defaults", e);
			}
		}
		instance.sanitize();
		save();
	}

	public static void save() {
		instance.sanitize();
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			ScrollTooltips.LOGGER.warn("Failed to save config", e);
		}
	}

	private void sanitize() {
		scrollSpeed = Math.max(1, scrollSpeed);
		keyboardScrollSpeed = Math.max(1, keyboardScrollSpeed);
		smoothness = Mth.clamp(smoothness, 0.05, 1.0);
	}
}
