package com.github.teamfossilsarcheology.fossil.neoforge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.advancements.*;
import com.github.teamfossilsarcheology.fossil.block.PrehistoricPlantInfo;
import com.github.teamfossilsarcheology.fossil.entity.ModEntities;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import com.github.teamfossilsarcheology.fossil.neoforge.data.providers.ModItemProvider;
import com.github.teamfossilsarcheology.fossil.tags.ModItemTags;
import com.github.teamfossilsarcheology.fossil.villager.ModVillagers;
import com.github.teamfossilsarcheology.fossil.world.dimension.ModDimensions;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.github.teamfossilsarcheology.fossil.block.ModBlocks.*;
import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo.*;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class FossilTab extends AdvancementTab {
    public FossilTab(Consumer<AdvancementHolder> consumer, HolderLookup.Provider registries) {
        super(consumer, "fossil", registries);
    }

    @Override
    public void generate(AdvancementHolder root) {
        fossilPath(root);
        tarPath(root);
        workbenchPath(root);
        //TODO: Set items on the new ones
        AdvancementHolder sifter = anyItem(root, SIFTER);

        //Trade with any F&A villager
        AdvancementHolder trader = builder(root, "trade").icon(Items.EMERALD).any().criteria(List.of(ModVillagers.ARCHEOLOGIST, ModVillagers.PALEONTOLOGIST),
                        profession -> profession.getId().getPath(),
                        profession -> trade(profession))
                .save();
    }

    private static Criterion<TradeTrigger.TriggerInstance> trade(RegistrySupplier<VillagerProfession> profession) {
        return new Criterion<>(CriteriaTriggers.TRADE, new TradeTrigger.TriggerInstance(Optional.empty(),
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().nbt(professionPredicate(profession)).build())),
                Optional.empty()));
    }

    private void fossilPath(AdvancementHolder parent) {
        AdvancementHolder breakFossil = anyItem(parent, "break_fossil", RELIC_SCRAP, BIO_FOSSIL, PlANT_FOSSIL, SHALE_FOSSIL, SKULL_BLOCK);
        analyzerPath(breakFossil);
        anuPath(breakFossil);
        scarabPath(breakFossil);
    }

    private void analyzerPath(AdvancementHolder parent) {
        AdvancementHolder analyzer = anyItem(parent, ANALYZER);
        plantPath(analyzer);
        dnaPath(analyzer);
        AdvancementHolder frozenMeat = anyItem(analyzer, FROZEN_MEAT);
        AdvancementHolder stoneTablet = anyItem(analyzer, STONE_TABLET);
    }

    private void dnaPath(AdvancementHolder parent) {
        AdvancementHolder dna = tag(parent, ModItemTags.DNA, TRICERATOPS.dnaItem);
        AdvancementHolder cultureVat = anyItem(dna, CULTURE_VAT);

        AdvancementHolder failuresaurus = builder(cultureVat, "failuresaurus").icon(FAILURESAURUS_FLESH).hidden()
                .criterion(REQUIREMENT, PlayerHurtEntityTrigger.TriggerInstance.playerHurtEntity(Optional.of(entity(ModEntities.FAILURESAURUS.get()).build())))
                .save();

        AdvancementHolder embryo = tag(cultureVat, ModItemTags.EMBRYOS, MAMMOTH.embryoItem);
        AdvancementHolder dinoEgg = tag(cultureVat, "dino_eggs", ModItemTags.ALL_EGGS, TRICERATOPS.eggItem);
        //TODO: Remove these 3
        AdvancementHolder dinopedia = anyItem(dinoEgg, DINOPEDIA);

        List<PrehistoricEntityInfo> hatchable = Arrays.stream(PrehistoricEntityInfo.values()).filter(info -> info.eggItem != null || info.cultivatedBirdEggItem != null).toList();
        AdvancementHolder allEggs = builder(dinoEgg, "all_eggs").icon(customModelData(PrehistoricEntityInfo.TYRANNOSAURUS.eggItem)).challenge().experience(1000)
                .criteria(hatchable, info -> BuiltInRegistries.ENTITY_TYPE.getKey(info.entityType()).toString(),
                        info -> new Criterion<>(ModTriggers.INCUBATE_EGG_TRIGGER, IncubateEggTrigger.TriggerInstance.incubateEgg(info.entityType())))
                .save();

        List<Item> embryos = Stream.concat(Arrays.stream(PrehistoricEntityInfo.values()).map(info -> info.embryoItem),
                Arrays.stream(VanillaEntityInfo.values()).map(info -> info.embryoItem)).filter(Objects::nonNull).toList();
        //TODO: Custom golden embryo texture
        AdvancementHolder allEmbryos = builder(embryo, "all_embryos").icon(SMILODON.embryoItem).challenge().experience(500)
                .criteria(embryos, item -> BuiltInRegistries.ITEM.getKey(item).toString(),
                        item -> new Criterion<>(ModTriggers.IMPLANT_EMBRYO_TRIGGER, ImplantEmbryoTrigger.TriggerInstance.implantEmbryo(item)))
                .save();
    }

    private static ItemStack customModelData(Item base) {
        ItemStack icon = new ItemStack(base);
        icon.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(ModItemProvider.ADVANCEMENT_ICON_MODEL_DATA));
        return icon;
    }

    private void plantPath(AdvancementHolder parent) {
        AdvancementHolder fossilSeed = tag(parent, ModItemTags.FOSSIL_SEEDS, FERN_SEED_FOSSIL.get());
        AdvancementHolder restoredSeed = tag(fossilSeed, ModItemTags.RESTORED_SEEDS, FERN_SEED.get());

        List<ItemLike> plants = Stream.<ItemLike>concat(
                Stream.concat(Stream.of(FERN_SEED.get()), PrehistoricPlantInfo.plantsWithSeeds().stream().map(PrehistoricPlantInfo::getPlantSeedItem)),
                Stream.of(CALAMITES_SAPLING, CORDAITES_SAPLING, PALM_SAPLING, SIGILLARIA_SAPLING, TEMPSKYA_SAPLING).map(RegistrySupplier::get)).toList();
        AdvancementHolder placePlant = builder(restoredSeed, "place_plant").icon(PALM_SAPLING).any().placed(plants).save();
        //TODO: Maybe also a golden texture?
        AdvancementHolder allPlants = builder(restoredSeed, "place_plant_all").challenge().experience(500).icon(PrehistoricPlantInfo.FLORISSANTIA.getPlantBlock()).placed(plants).save();
        AdvancementHolder allLogs = allItems(placePlant, "logs_all", CALAMITES_LOG, CORDAITES_LOG, PALM_LOG, SIGILLARIA_LOG, TEMPSKYA_LOG);
    }

    private void anuPath(AdvancementHolder parent) {
        AdvancementHolder figurine = tag(parent, ModItemTags.FIGURINES, STEVE_FIGURINE_DESTROYED.get());
        AdvancementHolder anuLair = trigger(figurine, "anu_lair", ANU_STATUE, ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(ModDimensions.ANU_LAIR));
        AdvancementHolder anubite = kill(anuLair, "anubite", ANUBITE_STATUE, ModEntities.ANUBITE.get());
        AdvancementHolder sarcophagus = trigger(anuLair, "sarcophagus", SARCOPHAGUS,
                new Criterion<>(ModTriggers.OPEN_SARCOPHAGUS_TRIGGER, OpenSarcophagusTrigger.TriggerInstance.useScarab()));
        AdvancementHolder killAnu = trigger(sarcophagus, "kill_anu", ANCIENT_KEY, AdvancementType.GOAL,
                KilledTrigger.TriggerInstance.playerKilledEntity(entity(ModEntities.ANU_BOSS.get())));
        AdvancementHolder ancientChest = trigger(killAnu, "ancient_clock", ANCIENT_CHEST,
                ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(
                        LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(ANCIENT_CHEST.get())),
                        ItemPredicate.Builder.item().of(ANCIENT_KEY.get())));
    }

    private void scarabPath(AdvancementHolder parent) {
        AdvancementHolder scarabGem = anyItem(parent, SCARAB_GEM);
        AdvancementHolder scarabTame = trigger(scarabGem, "scarab_tame", AQUATIC_SCARAB_GEM, AdvancementType.GOAL,
                new Criterion<>(ModTriggers.SCARAB_TAME_TRIGGER, ScarabTameTrigger.TriggerInstance.scarabTame()));

        List<PrehistoricEntityInfo> apexes = Arrays.stream(PrehistoricEntityInfo.values())
                .filter(info -> info.data() != null && info.data().ai().taming().isApex()).toList();
        //TODO: Custom scarab texture
        AdvancementHolder allApex = builder(scarabTame, "scarab_tame_all").icon(customModelData(SCARAB_GEM.get())).challenge().experience(500)
                .criteria(apexes, info -> info.resourceName, info -> TameAnimalTrigger.TriggerInstance.tamedAnimal(entity(info.entityType())))
                .save();

        AdvancementHolder scarabBow = anyItem(scarabGem, SCARAB_BOW);
        var powerArrows = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.POWER);
        AdvancementHolder scarabBowMax = itemWithEnchantment(scarabBow, "scarab_bow_max", SCARAB_BOW.get(), powerArrows, powerArrows.value().getMaxLevel() + 1);
        //TODO: Custom texture. Maybe a rex skull?
        AdvancementHolder scarabBowApex = trigger(scarabBow, "scarab_bow_apex", SCARAB_BOW, AdvancementType.GOAL,
                new Criterion<>(ModTriggers.APEX_DEFEATED_BY_SCARAB_BOW_TRIGGER, ScarabBowTrigger.TriggerInstance.scarabBowDefeated()));
    }

    private void tarPath(AdvancementHolder parent) {
        AdvancementHolder tarDrop = builder(parent, itemName(TAR_DROP.get())).icon(TAR_BUCKET).hasItems(TAR_DROP).save();
        AdvancementHolder tarFossil = anyItem(tarDrop, TAR_FOSSIL);
        AdvancementHolder killTarSlime = kill(tarDrop, "tar_slime", TAR_DROP, ModEntities.TAR_SLIME.get());
    }

    private void workbenchPath(AdvancementHolder parent) {
        AdvancementHolder brokenSword = anyItem(parent, BROKEN_SWORD, BROKEN_HELMET);
        AdvancementHolder worktable = anyItem(brokenSword, WORKTABLE);
        AdvancementHolder restoreVase = anyItem(worktable, "restore_vase", AMPHORA_VASE_RESTORED, KYLIX_VASE_RESTORED, VOLUTE_VASE_RESTORED);
        AdvancementHolder allRestore = builder(restoreVase, "restore_all").challenge().hasItems(ANU_FIGURINE_PRISTINE, AMPHORA_VASE_RESTORED, KYLIX_VASE_RESTORED,
                        VOLUTE_VASE_RESTORED, ENDERMAN_FIGURINE_PRISTINE, PIGLIN_FIGURINE_PRISTINE, SKELETON_FIGURINE_PRISTINE, STEVE_FIGURINE_PRISTINE, ZOMBIE_FIGURINE_PRISTINE)
                .save();

        AdvancementHolder ancientSword = anyItem(worktable, ANCIENT_SWORD, ANCIENT_HELMET);
        AdvancementHolder friendlyPiglin = trigger(ancientSword, "tamed_piglin", ANCIENT_HELMET,
                new Criterion<>(ModTriggers.FRIENDLY_PIGLIN_TRIGGER, FriendlyPiglinTrigger.TriggerInstance.tamedInstance()));
        AdvancementHolder friendlyPiglinBuffed = trigger(friendlyPiglin, "buffed_piglin", SCARAB_HELMET, AdvancementType.GOAL,
                new Criterion<>(ModTriggers.FRIENDLY_PIGLIN_TRIGGER, FriendlyPiglinTrigger.TriggerInstance.buffed()));
    }

    @Override
    protected Component title(String key) {
        //Don't want to break every single translation on crowdin rn
        return Component.translatable(String.format("advancements.%s.%s.title", FossilMod.MOD_ID, key));
    }

    @Override
    protected Component description(String key) {
        return Component.translatable(String.format("advancements.%s.%s.description", FossilMod.MOD_ID, key));
    }
}
