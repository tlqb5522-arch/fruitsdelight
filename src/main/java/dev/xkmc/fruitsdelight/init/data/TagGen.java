package dev.xkmc.fruitsdelight.init.data;

import dev.xkmc.fruitsdelight.init.FruitsDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Khóa thẻ dùng trong mã; nội dung thẻ nằm sẵn trong data/ (đã sinh từ bản gốc). */
public class TagGen {

	public static final TagKey<Block> PINEAPPLE_GROW = TagKey.create(Registries.BLOCK, FruitsDelight.loc("pineapple_grows_on"));

	public static final TagKey<Item> JAM = item("jam");
	public static final TagKey<Item> JUICE = item("juice");
	public static final TagKey<Item> ALLOW_JAM = item("allow_jam");
	public static final TagKey<Item> JELLO = item("jello");

	public static TagKey<Item> fruitTag(String name) {
		return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "foods/fruits/" + name));
	}

	private static TagKey<Item> item(String name) {
		return TagKey.create(Registries.ITEM, FruitsDelight.loc(name));
	}

}
