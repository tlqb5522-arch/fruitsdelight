package dev.xkmc.fruitsdelight.compat.jei;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Một bước nấu trong vạc để hiện trong JEI: vạc trước + đồ cho vào (kèm số lượng, có cần đun) → vạc sau (+ đồ múc ra).
 */
public record CauldronJeiRecipe(ItemStack from, List<ItemStack> inputs, boolean heat, ItemStack to, @Nullable ItemStack output) {
}
