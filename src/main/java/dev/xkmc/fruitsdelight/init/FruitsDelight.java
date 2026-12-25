package dev.xkmc.fruitsdelight.init;

import com.mojang.logging.LogUtils;
import dev.xkmc.fruitsdelight.init.food.FDFood;
import dev.xkmc.fruitsdelight.init.food.FDJuice;
import dev.xkmc.fruitsdelight.init.plants.*;
import dev.xkmc.fruitsdelight.init.registrate.*;
import dev.xkmc.fruitsdelight.util.FDConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FruitsDelight implements ModInitializer {

	public static final String MODID = "fruitsdelight";
	public static final Logger LOGGER = LogUtils.getLogger();

	public static final ResourceKey<CreativeModeTab> TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, loc("fruits_delight"));

	/** Rương vanilla vốn có táo, cây non, khoai, cà rốt hoặc hạt lúa. */
	private static final Set<ResourceKey<LootTable>> CHESTS = Set.of(
			BuiltInLootTables.IGLOO_CHEST,
			BuiltInLootTables.PILLAGER_OUTPOST,
			BuiltInLootTables.SHIPWRECK_SUPPLY,
			BuiltInLootTables.SPAWN_BONUS_CHEST,
			BuiltInLootTables.STRONGHOLD_CORRIDOR,
			BuiltInLootTables.STRONGHOLD_CROSSING,
			BuiltInLootTables.VILLAGE_FISHER,
			BuiltInLootTables.VILLAGE_PLAINS_HOUSE,
			BuiltInLootTables.VILLAGE_SAVANNA_HOUSE,
			BuiltInLootTables.VILLAGE_SNOWY_HOUSE,
			BuiltInLootTables.VILLAGE_TAIGA_HOUSE,
			BuiltInLootTables.VILLAGE_WEAPONSMITH
	);

	public static Identifier loc(String id) {
		return Identifier.fromNamespaceAndPath(MODID, id);
	}

	@Override
	public void onInitialize() {
		FDConfig.load();
		FDEffects.register();
		FDTrees.register();
		FDBushes.register();
		FDMelons.register();
		FDPineapple.register();
		FDFruits.register();
		Durian.register();
		FDBlocks.register();
		FDItems.register();
		FDJuice.register();
		FDFood.register();
		FDMiscs.register();
		dev.xkmc.fruitsdelight.init.food.FDCauldrons.register();
		dev.xkmc.fruitsdelight.init.food.FDCauldrons.init();
		initDiegesis("dev.xkmc.fruitsdelight.compat.diegesis.CauldronStation");

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB, FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.fruitsdelight.fruits_delight"))
				.icon(() -> FDTrees.LYCHEE.getFruit().getDefaultInstance())
				.displayItems((params, out) -> {
					for (Item item : FDReg.TAB) out.accept(item);
					for (var extra : FDReg.TAB_EXTRA) extra.accept(out::accept);
				}).build());

		DefaultItemComponentEvents.MODIFY.register(ctx -> {
			for (var e : FDReg.COMPOST.entrySet()) {
				float f = e.getValue();
				var key = f >= 0.65f ? ContextIntProviders.COMPOSTABLE_MEDIUM :
						f >= 0.5f ? ContextIntProviders.COMPOSTABLE_LOW_MEDIUM : ContextIntProviders.COMPOSTABLE_LOW;
				ctx.modify(e.getKey(), b -> b.set(DataComponents.COMPOSTABLE, new Compostable(key)));
			}
		});

		PlantDataEntry.run(e -> BiomeModifications.addFeature(
				BiomeSelectors.tag(TagKey.create(Registries.BIOME, loc("plants/" + e.getName() + "_biomes"))),
				GenerationStep.Decoration.VEGETAL_DECORATION, e.getPlacementKey()));

		LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
			if (!source.isBuiltin()) return;
			if (CHESTS.contains(key)) {
				List<Item> items = new ArrayList<>();
				for (var tree : FDTrees.values()) items.add(tree.getSapling().asItem());
				for (var bush : FDBushes.values()) items.add(bush.getFruit());
				var pool = LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(0.05f));
				for (var item : items) pool.add(LootItem.lootTableItem(item));
				builder.withPool(pool);
			}
		});

		ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
			if (entity instanceof Projectile proj && proj.getOwner() instanceof LivingEntity le
					&& le.hasEffect(FDEffects.LEAF_PIERCING)) {
				proj.addTag(FDEffects.LEAF_PIERCING_TAG);
			}
		});
	}

	/** Gọi init() của lớp nối với Diegesis; không cài Diegesis, hoặc bản build không kèm phần đó, thì vạc dùng kiểu bấm chuột thường. */
	public static void initDiegesis(String className) {
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("diegesis")) return;
		try {
			Class.forName(className).getMethod("init").invoke(null);
		} catch (ReflectiveOperationException | LinkageError e) {
			LOGGER.warn("Không nối được trạm Vạc với Diegesis", e);
		}
	}

	public static ItemStack stack(Item item) {
		return new ItemStack(item);
	}

}
