package dev.xkmc.fruitsdelight.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.Nullable;

/**
 * Một bước nấu trong vạc để hiện trong JEI: vạc trước → (đồ cho vào × count, có lửa?) → vạc sau (+ đồ múc ra).
 */
public record CauldronJeiRecipe(Component from, Ingredient input, int count, boolean heat, Component to, @Nullable ItemStack output) {
}
