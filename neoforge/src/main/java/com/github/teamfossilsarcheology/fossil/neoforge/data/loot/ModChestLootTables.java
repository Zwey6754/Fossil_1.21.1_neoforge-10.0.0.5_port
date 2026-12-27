package com.github.teamfossilsarcheology.fossil.neoforge.data.loot;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

import static com.github.teamfossilsarcheology.fossil.block.ModBlocks.*;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class ModChestLootTables implements LootTableSubProvider {
    public static final ResourceKey<LootTable> ANU_CASTLE = key("anu_castle");
    public static final ResourceKey<LootTable> ARCHEOLOGIST_HOUSE = key("archeologist_house");
    public static final ResourceKey<LootTable> AZTEC_TEMPLE = key("aztec/aztec_temple");
    public static final ResourceKey<LootTable> AZTEC_WEAPON_SHOP = key("aztec/aztec_weapon_shop");
    public static final ResourceKey<LootTable> EGYPTIAN_ACADEMY = key("egyptian_academy");
    public static final ResourceKey<LootTable> FIGURINES = key("figurines");
    public static final ResourceKey<LootTable> HELL_BOAT = key("hell_boat");
    public static final ResourceKey<LootTable> PALEONTOLOGIST_HOUSE = key("paleontologist_house");

    private static ResourceKey<LootTable> key(String id) {
        return ResourceKey.create(Registries.LOOT_TABLE, FossilMod.location("chests/" + id));
    }

    @Override
    public void generate(@NotNull BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(ANU_CASTLE, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 4))
                .add(item(ANCIENT_GLASS.get(), 20, 4))
                .add(item(RELIC_SCRAP.get(), 70, 6))
                .add(item(Items.IRON_INGOT, 20, 10))
                .add(item(Items.BONE, 20, 10))
                .add(item(Items.BOOK, 10, 2))
                .add(item(Items.OBSIDIAN, 20, 6))
                .add(item(Items.GOLD_INGOT, 30, 10))
                .add(item(Items.GOLD_NUGGET, 40, 16))
                .add(item(Items.SKELETON_SKULL, 3))
                .add(item(Items.COBWEB, 15, 6))
                .add(item(Items.IRON_SWORD, 5))
                .add(item(Items.IRON_HELMET, 5))
                .add(item(Items.IRON_CHESTPLATE, 5))
                .add(item(Items.IRON_LEGGINGS, 5))
                .add(item(Items.IRON_BOOTS, 5))
                .add(item(Items.EXPERIENCE_BOTTLE, 1, 5))
                .add(item(MUSIC_DISC_ANU.get(), 1))
                .add(item(MUSIC_DISC_SCARAB.get(), 1))
                .add(item(MUSIC_DISC_DISCOVERY.get(), 1))));

        output.accept(ARCHEOLOGIST_HOUSE, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 4))
                .add(item(SCARAB_GEM.get(), 1))
                .add(item(RELIC_SCRAP.get(), 70, 6))
                .add(item(STONE_TABLET.get(), 15, 2))
                .add(item(POTTERY_SHARD.get(), 70, 10))
                .add(item(AMPHORA_VASE_DAMAGED.get(), 5))
                .add(item(KYLIX_VASE_DAMAGED.get(), 5))
                .add(item(VOLUTE_VASE_DAMAGED.get(), 5))
                .add(item(GOLD_JAVELIN.get(), 25, 3))
                .add(item(Items.BONE, 20, 10))
                .add(item(Items.BOOK, 10, 2))
                .add(item(Items.LAPIS_LAZULI, 30, 10))
                .add(item(Items.GOLD_NUGGET, 40, 16))
                .add(item(Items.SKELETON_SKULL, 3))
                .add(item(MUSIC_DISC_DISCOVERY.get(), 1))
                .add(item(MUSIC_DISC_BONES.get(), 1)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(SCARAB_UPGRADE_SMITHING_TEMPLATE.get()))
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))));

        output.accept(AZTEC_TEMPLE, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 4))
                .add(NestedLootTable.lootTableReference(FIGURINES).setWeight(5))
                .add(item(RELIC_SCRAP.get(), 70, 6))
                .add(item(STONE_TABLET.get(), 15, 2))
                .add(item(POTTERY_SHARD.get(), 70, 10))
                .add(item(AMPHORA_VASE_DAMAGED.get(), 10, 10))
                .add(item(KYLIX_VASE_DAMAGED.get(), 10, 10))
                .add(item(VOLUTE_VASE_DAMAGED.get(), 10, 10))
                .add(item(Items.GOLD_INGOT, 40, 10))
                .add(item(Items.BONE, 50, 10))
                .add(item(Items.BOOK, 5, 2))
                .add(item(Items.OBSIDIAN, 30, 6))
                .add(item(Items.GOLD_NUGGET, 40, 16))
                .add(item(Items.SKELETON_SKULL, 10))
                .add(item(Items.COBWEB, 15, 6))));

        output.accept(AZTEC_WEAPON_SHOP, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 4))
                .add(item(RELIC_SCRAP.get(), 45, 3))
                .add(item(POTTERY_SHARD.get(), 70, 10))
                .add(item(WOODEN_JAVELIN.get(), 75, 6))
                .add(item(STONE_JAVELIN.get(), 50, 6))
                .add(item(IRON_JAVELIN.get(), 30, 3))
                .add(item(GOLD_JAVELIN.get(), 25, 3))
                .add(item(DIAMOND_JAVELIN.get(), 5))
                .add(item(ANCIENT_JAVELIN.get(), 1))
                .add(item(Items.GOLD_INGOT, 20, 10))
                .add(item(Items.BONE, 20, 10))
                .add(item(Items.BOOK, 10, 2))
                .add(item(Items.OBSIDIAN, 20, 6))
                .add(item(Items.GOLD_NUGGET, 20, 8))
                .add(item(Items.SKELETON_SKULL, 3))
                .add(item(Items.COBWEB, 15, 6))
                .add(item(MUSIC_DISC_DISCOVERY.get(), 1))
                .add(item(MUSIC_DISC_BONES.get(), 1))));

        output.accept(EGYPTIAN_ACADEMY, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 4))
                .add(NestedLootTable.lootTableReference(FIGURINES).setWeight(5))
                .add(item(RELIC_SCRAP.get(), 70, 6))
                .add(item(SCARAB_GEM.get(), 1))
                .add(item(STONE_TABLET.get(), 15, 2))
                .add(item(POTTERY_SHARD.get(), 70, 10))
                .add(item(AMPHORA_VASE_DAMAGED.get(), 10, 10))
                .add(item(KYLIX_VASE_DAMAGED.get(), 10, 10))
                .add(item(VOLUTE_VASE_DAMAGED.get(), 10, 10))
                .add(item(GOLD_JAVELIN.get(), 25, 3))
                .add(item(Items.GOLD_INGOT, 20, 10))
                .add(item(Items.BONE, 20, 10))
                .add(item(Items.BOOK, 10, 2))
                .add(item(Items.OBSIDIAN, 20, 6))
                .add(item(Items.LAPIS_LAZULI, 30, 10))
                .add(item(Items.GOLD_NUGGET, 40, 16))
                .add(item(Items.SKELETON_SKULL, 3))
                .add(item(Items.COBWEB, 15, 6)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(SCARAB_UPGRADE_SMITHING_TEMPLATE.get()))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))));

        output.accept(FIGURINES, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).setBonusRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(ENDERMAN_FIGURINE_DESTROYED.get()))
                .add(LootItem.lootTableItem(ENDERMAN_FIGURINE_RESTORED.get()))
                .add(LootItem.lootTableItem(ENDERMAN_FIGURINE_PRISTINE.get()))
                .add(LootItem.lootTableItem(PIGLIN_FIGURINE_DESTROYED.get()))
                .add(LootItem.lootTableItem(PIGLIN_FIGURINE_RESTORED.get()))
                .add(LootItem.lootTableItem(PIGLIN_FIGURINE_PRISTINE.get()))
                .add(LootItem.lootTableItem(SKELETON_FIGURINE_DESTROYED.get()))
                .add(LootItem.lootTableItem(SKELETON_FIGURINE_RESTORED.get()))
                .add(LootItem.lootTableItem(SKELETON_FIGURINE_PRISTINE.get()))
                .add(LootItem.lootTableItem(STEVE_FIGURINE_DESTROYED.get()))
                .add(LootItem.lootTableItem(STEVE_FIGURINE_RESTORED.get()))
                .add(LootItem.lootTableItem(STEVE_FIGURINE_PRISTINE.get()))
                .add(LootItem.lootTableItem(ZOMBIE_FIGURINE_DESTROYED.get()))
                .add(LootItem.lootTableItem(ZOMBIE_FIGURINE_RESTORED.get()))
                .add(LootItem.lootTableItem(ZOMBIE_FIGURINE_PRISTINE.get()))));

        output.accept(HELL_BOAT, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 4))
                .add(item(ANCIENT_GLASS.get(), 20, 4))
                .add(item(RELIC_SCRAP.get(), 70, 6))
                .add(item(Items.IRON_INGOT, 20, 10))
                .add(item(Items.BONE, 20, 10))
                .add(item(Items.BOOK, 10, 2))
                .add(item(Items.GOLD_INGOT, 30, 10))
                .add(item(Items.GOLD_NUGGET, 40, 16))
                .add(item(Items.SKELETON_SKULL, 3))
                .add(item(Items.COBWEB, 15, 6))
                .add(item(Items.IRON_SWORD, 5))
                .add(item(Items.IRON_HELMET, 5))
                .add(item(Items.IRON_CHESTPLATE, 5))
                .add(item(Items.IRON_LEGGINGS, 5))
                .add(item(Items.IRON_BOOTS, 5))
                .add(item(Items.OBSIDIAN, 7, 6))
                .add(item(Items.EXPERIENCE_BOTTLE, 1, 5))
                .add(item(MUSIC_DISC_ANU.get(), 1))
                .add(item(MUSIC_DISC_SCARAB.get(), 1))));

        output.accept(PALEONTOLOGIST_HOUSE, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(1, 8))
                .add(item(BIO_FOSSIL.get(), 35, 5))
                .add(item(TAR_FOSSIL.get(), 10, 3))
                .add(item(FROZEN_MEAT.get(), 15))
                .add(item(PlANT_FOSSIL.get(), 30, 3))
                .add(item(CHICKEN_ESSENCE.get(), 30))
                .add(item(BIO_GOO.get(), 25, 2))
                .add(item(Items.BONE_MEAL, 30, 10))
                .add(item(Items.BONE, 20, 10))
                .add(item(Items.COAL, 20, 5))));
    }

    private static LootPoolSingletonContainer.Builder<?> item(ItemLike item, int weight) {
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    private static LootPoolSingletonContainer.Builder<?> item(ItemLike item, int weight, int maxCount) {
        return item(item, weight).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, maxCount)));
    }
}
