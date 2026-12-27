package com.github.teamfossilsarcheology.fossil.enchantment;

import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnchantmentUtil {
    public static int increaseMaxLevelForCommand(int maxLevel, Collection<? extends Entity> targets) {
        if (maxLevel <= 1) {
            return maxLevel;
        }
        boolean foundItem = false;
        for (Entity entity : targets) {
            if (entity instanceof LivingEntity livingEntity) {
                ItemStack stack = livingEntity.getMainHandItem();
                if (stack.isEmpty()) {
                    continue;
                }
                if (!stack.is(ModItemTags.EXTRA_ENCHANT_LEVELS)) {
                    return maxLevel;
                }
                foundItem = true;
            }
        }
        return foundItem ? maxLevel + 1 : maxLevel;
    }

    private static Map<Enchantment, Integer> getEnchantments(ItemStack stack) {
        Map<Enchantment, Integer> result = new HashMap<>();
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (var entry : enchantments.entrySet()) {
            result.put(entry.getKey().value(), entry.getIntValue());
        }
        return result;
    }

    public static void increaseMaxLevelForAnvil(Container inputSlots, Map<Enchantment, Integer> map, ItemStack stack) {
        if (stack.is(ModItemTags.EXTRA_ENCHANT_LEVELS)) {
            ItemStack left = inputSlots.getItem(0);
            ItemStack right = inputSlots.getItem(1);
            Map<Enchantment, Integer> leftEnchantments = getEnchantments(left);
            Map<Enchantment, Integer> rightEnchanments = getEnchantments(right);
            for (Map.Entry<Enchantment, Integer> entry : map.entrySet()) {
                Enchantment enchantment = entry.getKey();
                int leftLevel = leftEnchantments.getOrDefault(enchantment, 0);
                int rightLevel = rightEnchanments.getOrDefault(enchantment, 0);
                int max = enchantment.getMaxLevel();
                int level = Math.max(leftLevel, rightLevel);
                if (max > 1 && leftLevel == max && rightLevel == max) {
                    level = max + 1;
                }
                if (level > entry.getValue()) {
                    entry.setValue(level);
                }
            }
        }
    }

    public static void increaseMaxLevelForTable(int level, ItemStack stack, List<EnchantmentInstance> list, Holder<Enchantment> enchantment) {
        Enchantment value = enchantment.value();
        if (value.getMaxLevel() > 1 && stack.is(ModItemTags.EXTRA_ENCHANT_LEVELS)) {
            int i = value.getMaxLevel() + 1;

            if (level >= value.getMinCost(i) && level <= value.getMaxCost(i)) {
                list.add(new EnchantmentInstance(enchantment, i));
            }
        }
    }
}
