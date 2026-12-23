package dev.xkmc.fruitsdelight.init.registrate;

import com.mojang.serialization.Codec;
import dev.xkmc.fruitsdelight.content.block.JamBottleBlock;
import dev.xkmc.fruitsdelight.init.FDReg;
import dev.xkmc.fruitsdelight.init.FruitsDelight;
import dev.xkmc.fruitsdelight.init.food.FoodType;
import dev.xkmc.fruitsdelight.init.food.FruitType;
import dev.xkmc.fruitsdelight.init.food.RecordFood;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public class FDItems {

	private static final Set<String> SMALL_WORDS = Set.of("of", "the", "with");

	/** Danh sách mứt đã phết lên món (bánh mì mứt, gỏi xoài...). */
	public static final DataComponentType<List<FruitType>> FRUITS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
			FruitsDelight.loc("fruits"), DataComponentType.<List<FruitType>>builder()
					.persistent(Codec.STRING.xmap(s -> FruitType.valueOf(s.toUpperCase(Locale.ROOT)),
							e -> e.name().toLowerCase(Locale.ROOT)).listOf())
					.networkSynchronized(ByteBufCodecs.VAR_INT.<FruitType>map(i -> FruitType.values()[i], Enum::ordinal)
							.apply(ByteBufCodecs.list()))
					.build());

	public static final Item[] JAM;
	public static final JamBottleBlock[] JAM_BOTTLE;
	public static final Item[] JELLO;

	static {
		int fruits = FruitType.values().length;
		JAM = new Item[fruits];
		JAM_BOTTLE = new JamBottleBlock[fruits];
		JELLO = new Item[fruits];
		for (int j = 0; j < fruits; j++) {
			FruitType fruit = FruitType.values()[j];
			String name = fruit.name().toLowerCase(Locale.ROOT);
			FoodType food = FoodType.JAM;
			var block = FDReg.block(name + "_jam", BlockBehaviour.Properties.of().strength(0.3F)
					.sound(net.minecraft.world.level.block.sounds.BlockSoundSets.GLASS).noOcclusion(), p -> new JamBottleBlock(p, fruit));
			JAM_BOTTLE[j] = block;
			JAM[j] = FDReg.item(name + "_jam", new Item.Properties().useBlockDescriptionPrefix(),
					p -> food.build(p, new RecordFood(fruit, food), block), true);
		}
		for (int j = 0; j < fruits; j++) {
			FruitType fruit = FruitType.values()[j];
			String name = fruit.name().toLowerCase(Locale.ROOT);
			FoodType food = FoodType.JELLO;
			JELLO[j] = FDReg.item(name + "_jello", p -> food.build(p, new RecordFood(fruit, food)));
		}
	}

	public static String toEnglishName(String internalName) {
		return Arrays.stream(internalName.split("_"))
				.map(e -> SMALL_WORDS.contains(e) ? e : StringUtils.capitalize(e))
				.collect(Collectors.joining(" "));
	}

	public static void register() {
	}

}
