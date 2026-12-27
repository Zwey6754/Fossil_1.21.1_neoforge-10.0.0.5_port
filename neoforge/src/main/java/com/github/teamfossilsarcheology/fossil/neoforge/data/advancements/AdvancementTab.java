package com.github.teamfossilsarcheology.fossil.neoforge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public abstract class AdvancementTab {
    protected static final String REQUIREMENT = "requirement";
    protected final Consumer<AdvancementHolder> consumer;
    protected final String folderKey;
    protected final String folderName;
    protected final HolderLookup.Provider registries;

    protected AdvancementTab(Consumer<AdvancementHolder> consumer, String folderName, HolderLookup.Provider registries) {
        this.consumer = consumer;
        this.folderName = folderName;
        this.folderKey = FossilMod.MOD_ID + ":" + folderName + "/";
        this.registries = registries;
    }

    public abstract void generate(AdvancementHolder root);

    public AdvancementHolder root(Item icon, ResourceLocation background, ItemLike... trigger) {
        return Advancement.Builder.advancement().display(icon, title("root"), description("root"), background, AdvancementType.TASK, true, false, false)
                .addCriterion(REQUIREMENT, InventoryChangeTrigger.TriggerInstance.hasItems(trigger))
                .save(consumer, folderKey + "root");
    }

    protected Node builder(AdvancementHolder parent, String key) {
        return new Node(key, parent);
    }

    @SafeVarargs
    protected final AdvancementHolder anyItem(AdvancementHolder parent, RegistrySupplier<? extends ItemLike>... items) {
        return anyItem(parent, itemName(items[0].get()), items);
    }

    @SafeVarargs
    protected final AdvancementHolder anyItem(AdvancementHolder parent, String key, RegistrySupplier<? extends ItemLike>... items) {
        return builder(parent, key).any().hasItems(items).save();
    }

    @SafeVarargs
    protected final AdvancementHolder allItems(AdvancementHolder parent, String key, RegistrySupplier<? extends ItemLike>... items) {
        return builder(parent, key).hasItems(items).save();
    }

    protected AdvancementHolder tag(AdvancementHolder parent, TagKey<Item> tag, ItemLike icon) {
        return tag(parent, tag.location().getPath(), tag, icon);
    }

    protected AdvancementHolder tag(AdvancementHolder parent, String key, TagKey<Item> tag, ItemLike icon) {
        return trigger(parent, key, icon, InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(tag).build()));
    }

    protected AdvancementHolder trigger(AdvancementHolder parent, String key, ItemLike icon, Criterion<?> trigger) {
        return builder(parent, key).icon(icon).criterion(REQUIREMENT, trigger).save();
    }

    protected AdvancementHolder trigger(AdvancementHolder parent, String key, ItemLike icon, AdvancementType frame, Criterion<?> trigger) {
        Node node = builder(parent, key).icon(icon);
        if (frame == AdvancementType.GOAL) {
            node.goal();
        } else if (frame == AdvancementType.CHALLENGE) {
            node.challenge();
        }
        return node.criterion(REQUIREMENT, trigger).save();
    }

    protected AdvancementHolder trigger(AdvancementHolder parent, String key, RegistrySupplier<? extends ItemLike> icon, Criterion<?> trigger) {
        return trigger(parent, key, icon.get(), trigger);
    }

    protected AdvancementHolder trigger(AdvancementHolder parent, String key, RegistrySupplier<? extends ItemLike> icon, AdvancementType frame, Criterion<?> trigger) {
        return trigger(parent, key, icon.get(), frame, trigger);
    }

    protected AdvancementHolder kill(AdvancementHolder parent, String key, RegistrySupplier<? extends ItemLike> icon, EntityType<?> type) {
        return trigger(parent, key, icon, KilledTrigger.TriggerInstance.playerKilledEntity(entity(type)));
    }

    protected AdvancementHolder itemWithEnchantment(AdvancementHolder parent, String key, ItemLike item, Holder<Enchantment> enchantment, int level) {
        ItemStack icon = new ItemStack(item);
        icon.enchant(enchantment, level);
        ItemPredicate predicate = ItemPredicate.Builder.item().of(item)
                .withSubPredicate(ItemSubPredicates.ENCHANTMENTS,
                        ItemEnchantmentsPredicate.enchantments(List.of(new EnchantmentPredicate(enchantment, MinMaxBounds.Ints.exactly(level)))))
                .build();
        return builder(parent, key).icon(icon).goal()
                .criterion(itemName(item), InventoryChangeTrigger.TriggerInstance.hasItems(predicate)).save();
    }

    protected static EntityPredicate.Builder entity(EntityType<?> type) {
        return EntityPredicate.Builder.entity().of(type);
    }

    protected static String itemName(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }

    protected Component title(String key) {
        return Component.translatable(String.format("advancements.%s.%s.%s.title", FossilMod.MOD_ID, folderName, key));
    }

    protected Component description(String key) {
        return Component.translatable(String.format("advancements.%s.%s.%s.description", FossilMod.MOD_ID, folderName, key));
    }

    protected static NbtPredicate professionPredicate(RegistrySupplier<VillagerProfession> profession) {
        CompoundTag villagerData = new CompoundTag();
        villagerData.putString("profession", profession.getId().toString());
        CompoundTag tag = new CompoundTag();
        tag.put("VillagerData", villagerData);
        return new NbtPredicate(tag);
    }

    protected final class Node {
        private final Advancement.Builder builder = Advancement.Builder.advancement();
        private final String key;
        private ItemStack icon = ItemStack.EMPTY;
        private AdvancementType frame = AdvancementType.TASK;
        private boolean hidden;

        private Node(String key, AdvancementHolder parent) {
            this.key = key;
            builder.parent(parent);
        }

        public Node icon(ItemLike item) {
            return icon(new ItemStack(item));
        }

        public Node icon(RegistrySupplier<? extends ItemLike> item) {
            return icon(item.get());
        }

        public Node icon(ItemStack stack) {
            icon = stack;
            return this;
        }

        public Node challenge() {
            frame = AdvancementType.CHALLENGE;
            return this;
        }

        public Node goal() {
            frame = AdvancementType.GOAL;
            return this;
        }

        public Node hidden() {
            hidden = true;
            return this;
        }

        public Node experience(int amount) {
            builder.rewards(AdvancementRewards.Builder.experience(amount));
            return this;
        }

        public Node any() {
            builder.requirements(AdvancementRequirements.Strategy.OR);
            return this;
        }

        public Node criterion(String name, Criterion<?> trigger) {
            builder.addCriterion(name, trigger);
            return this;
        }

        public <T> Node criteria(Iterable<T> values, Function<T, String> name, Function<T, Criterion<?>> trigger) {
            for (T value : values) {
                criterion(name.apply(value), trigger.apply(value));
            }
            return this;
        }

        public Node hasItems(ItemLike... items) {
            for (ItemLike item : items) {
                if (icon.isEmpty()) {
                    icon(item);
                }
                criterion(itemName(item), InventoryChangeTrigger.TriggerInstance.hasItems(item));
            }
            return this;
        }

        @SafeVarargs
        public final Node hasItems(RegistrySupplier<? extends ItemLike>... items) {
            for (RegistrySupplier<? extends ItemLike> item : items) {
                hasItems(item.get());
            }
            return this;
        }

        public Node placed(Iterable<? extends ItemLike> items) {
            for (ItemLike item : items) {
                criterion(itemName(item), ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(MatchTool.toolMatches(ItemPredicate.Builder.item().of(item))));
            }
            return this;
        }

        public AdvancementHolder save() {
            if (icon.isEmpty()) {
                throw new IllegalStateException("no icon");
            }
            builder.display(icon, title(key), description(key), null, frame, true, true, hidden);
            return builder.save(consumer, folderKey + key);
        }
    }
}
