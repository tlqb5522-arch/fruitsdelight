package dev.xkmc.fruitsdelight.util;

import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Cấu hình đơn giản ở config/fruitsdelight.properties (thay ModConfigSpec của NeoForge).
 * Đọc một lần khi khởi động; sửa file rồi khởi động lại game để áp dụng.
 */
public final class FDConfig {

	public static double fruitsGrowChance = 0.1;
	public static double fruitsDropChance = 0.1;
	public static double flowerDecayChance = 0.1;
	public static double peachGrowChance = 0.1;
	public static double peachFruitChance = 0.3;
	public static double peachDecayChance = 0.1;
	public static int rageEffectRange = 24;
	public static int healEffectRange = 6;
	public static int alienatingEffectRange = 12;
	public static boolean foodEffectTooltip = true;

	private FDConfig() {
	}

	public static boolean addTooltip() {
		return foodEffectTooltip;
	}

	public static void load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve(FruitsDelight.MODID + ".properties");
		Properties p = new Properties();
		if (Files.exists(file)) {
			try (Reader r = Files.newBufferedReader(file)) {
				p.load(r);
			} catch (Exception e) {
				FruitsDelight.LOGGER.warn("Không đọc được {}: {}", file, e.toString());
			}
		}
		fruitsGrowChance = d(p, "fruitsGrowChance", fruitsGrowChance);
		fruitsDropChance = d(p, "fruitsDropChance", fruitsDropChance);
		flowerDecayChance = d(p, "flowerDecayChance", flowerDecayChance);
		peachGrowChance = d(p, "peachGrowChance", peachGrowChance);
		peachFruitChance = d(p, "peachFruitChance", peachFruitChance);
		peachDecayChance = d(p, "peachDecayChance", peachDecayChance);
		rageEffectRange = (int) d(p, "rageEffectRange", rageEffectRange);
		healEffectRange = (int) d(p, "healEffectRange", healEffectRange);
		alienatingEffectRange = (int) d(p, "alienatingEffectRange", alienatingEffectRange);
		foodEffectTooltip = Boolean.parseBoolean(p.getProperty("foodEffectTooltip", String.valueOf(foodEffectTooltip)));
		Properties out = new Properties();
		out.setProperty("fruitsGrowChance", String.valueOf(fruitsGrowChance));
		out.setProperty("fruitsDropChance", String.valueOf(fruitsDropChance));
		out.setProperty("flowerDecayChance", String.valueOf(flowerDecayChance));
		out.setProperty("peachGrowChance", String.valueOf(peachGrowChance));
		out.setProperty("peachFruitChance", String.valueOf(peachFruitChance));
		out.setProperty("peachDecayChance", String.valueOf(peachDecayChance));
		out.setProperty("rageEffectRange", String.valueOf(rageEffectRange));
		out.setProperty("healEffectRange", String.valueOf(healEffectRange));
		out.setProperty("alienatingEffectRange", String.valueOf(alienatingEffectRange));
		out.setProperty("foodEffectTooltip", String.valueOf(foodEffectTooltip));
		try (Writer w = Files.newBufferedWriter(file)) {
			out.store(w, "Fruits Delight - ty le moi lan random tick (0..1) va ban kinh hieu ung");
		} catch (Exception e) {
			FruitsDelight.LOGGER.warn("Không ghi được {}: {}", file, e.toString());
		}
	}

	private static double d(Properties p, String key, double def) {
		try {
			return Double.parseDouble(p.getProperty(key, String.valueOf(def)));
		} catch (NumberFormatException e) {
			return def;
		}
	}

}
