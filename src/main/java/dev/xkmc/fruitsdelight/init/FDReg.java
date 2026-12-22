package dev.xkmc.fruitsdelight.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Đăng ký ngay (thay Registrate). Khóa được gắn vào Properties trước khi tạo đối tượng,
 * vì 26.x bắt buộc Properties có id.
 */
public final class FDReg {

	/** Thứ tự vật phẩm trong tab sáng tạo. */
	public static final List<Item> TAB = new ArrayList<>();
	/** Vật phẩm cần nhiều biến thể trong tab (mứt phết lên bánh...). */
	public static final List<Consumer<Consumer<ItemStack>>> TAB_EXTRA = new ArrayList<>();

	/** Tỉ lệ ủ phân (gắn thành phần COMPOSTABLE khi game dựng thành phần mặc định). */
	public static final java.util.Map<Item, Float> COMPOST = new java.util.LinkedHashMap<>();

	private FDReg() {
	}

	public static void compost(Item item, float chance) {
		COMPOST.put(item, chance);
	}

	public static ResourceKey<Block> blockKey(String name) {
		return ResourceKey.create(Registries.BLOCK, FruitsDelight.loc(name));
	}

	public static ResourceKey<Item> itemKey(String name) {
		return ResourceKey.create(Registries.ITEM, FruitsDelight.loc(name));
	}

	public static <T extends Block> T block(String name, BlockBehaviour.Properties props, Function<BlockBehaviour.Properties, T> factory) {
		var key = blockKey(name);
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
	}

	public static <T extends Item> T item(String name, Function<Item.Properties, T> factory) {
		return item(name, new Item.Properties(), factory, true);
	}

	public static <T extends Item> T item(String name, Item.Properties props, Function<Item.Properties, T> factory, boolean tab) {
		var key = itemKey(name);
		T item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
		if (item instanceof BlockItem bi) bi.registerBlocks(Item.BY_BLOCK, item);
		if (tab) TAB.add(item);
		return item;
	}

	/** Vật phẩm khối mang tên khối. */
	public static BlockItem blockItem(Block block) {
		return blockItem(block, BlockItem::new);
	}

	public static <T extends Item> T blockItem(Block block, BiFunction<Block, Item.Properties, T> factory) {
		String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
		return item(name, new Item.Properties().useBlockDescriptionPrefix(), p -> factory.apply(block, p), true);
	}

	/** Vật phẩm đặt khối nhưng mang tên riêng (thay BlockItem). */
	public static <T extends Item> T namedBlockItem(String name, Block block, BiFunction<Block, Item.Properties, T> factory) {
		return item(name, new Item.Properties(), p -> factory.apply(block, p), true);
	}

}
