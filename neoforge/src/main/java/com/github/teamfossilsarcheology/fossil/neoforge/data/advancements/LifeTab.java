package com.github.teamfossilsarcheology.fossil.neoforge.data.advancements;

import com.github.teamfossilsarcheology.fossil.advancements.ImplantEmbryoTrigger;
import com.github.teamfossilsarcheology.fossil.advancements.IncubateEggTrigger;
import com.github.teamfossilsarcheology.fossil.advancements.ModTriggers;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfoAI;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.VanillaEntityInfo;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricEntityInfo.*;
import static com.github.teamfossilsarcheology.fossil.item.ModItems.*;

public class LifeTab extends AdvancementTab {
    public LifeTab(Consumer<AdvancementHolder> consumer, HolderLookup.Provider registries) {
        super(consumer, "life", registries);
    }

    @Override
    public void generate(AdvancementHolder root) {
        AdvancementHolder dinopedia = anyItem(root, DINOPEDIA);
        AdvancementHolder bucketFish = builder(root, "bucket_fish").icon(Items.EMERALD).any().criteria(
                        Arrays.stream(PrehistoricEntityInfo.values()).filter(PrehistoricEntityInfo::isBucketable).toList(),
                        i -> i.resourceName,
                        i -> FilledBucketTrigger.TriggerInstance.filledBucket(ItemPredicate.Builder.item().of(i.bucketItem)))
                .save();
        hatchPath(root);
        embryoPath(root);
        meatPath(root);
    }

    private void hatchPath(AdvancementHolder parent) {
        AdvancementHolder hatchEgg = trigger(parent, "hatch_egg", ALLOSAURUS.eggItem,
                new Criterion<>(ModTriggers.INCUBATE_EGG_TRIGGER, IncubateEggTrigger.TriggerInstance.incubateAnyEgg()));
        raisePath(hatchEgg);
        tamePath(hatchEgg);

        //TODO: Golden egg texture (also change the DinosaursEgg#GOLDEN_EGG_ADV)
        //TODO: Write a DataFixer for the criteria
        List<PrehistoricEntityInfo> hatchable = Arrays.stream(PrehistoricEntityInfo.values()).filter(info -> info.eggItem != null || info.cultivatedBirdEggItem != null).toList();
        AdvancementHolder allEggs = builder(hatchEgg, "all_eggs").icon(TYRANNOSAURUS.eggItem).challenge().experience(1000)
                .criteria(hatchable, info -> info.resourceName,
                        info -> new Criterion<>(ModTriggers.INCUBATE_EGG_TRIGGER, IncubateEggTrigger.TriggerInstance.incubateEgg(info.entityType())))
                .save();
    }

    private void raisePath(AdvancementHolder parent) {
        AdvancementHolder adult = null;
        AdvancementHolder offspring = trigger(adult, "offspring", Items.EMERALD, BredAnimalsTrigger.TriggerInstance.bredAnimals(
                //TODO: Add tag for Prehistoric? Could be reused elsewhere
                EntityPredicate.Builder.entity()
        ));
        //TODO: Nbt predicate or custom trigger. Probably custom trigger for betrayed flag?
        AdvancementHolder hurt = builder(adult, "hurt").icon(Items.EMERALD).hidden().criterion(REQUIREMENT, EntityHurtPlayerTrigger.TriggerInstance.entityHurtPlayer()).save();
        ridePath(adult);
    }

    private void ridePath(AdvancementHolder parent) {
        //TODO: rideable tag? for flying and aquatic too?
        AdvancementHolder ride = null;
        AdvancementHolder rideFlying = builder(ride, "ride_flying").goal().save();
        AdvancementHolder rideAquatic = builder(ride, "ride_aquatic").criterion(REQUIREMENT, StartRidingTrigger.TriggerInstance.playerStartsRiding(
                EntityPredicate.Builder.entity().vehicle(EntityPredicate.Builder.entity())
        )).save();
    }

    private void tamePath(AdvancementHolder parent) {
        AdvancementHolder tame = builder(parent, "tame").icon(Items.EMERALD).any().criteria(
                        Arrays.stream(values()).filter(i -> i.data() != null).toList(),
                        i -> i.resourceName,
                        i -> TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity().of(i.entityType())))
                .save();

        AdvancementHolder tameFeed = builder(parent, "tame_feed").icon(Items.EMERALD).any().criteria(
                        //TODO: Write proper trigger for the tame advancements
                        Arrays.stream(values()).filter(i -> i.data() != null && i.data().ai().taming() == PrehistoricEntityInfoAI.Taming.FEEDING).toList(),
                        i -> i.resourceName,
                        i -> TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity().of(i.entityType())))
                .save();

        feederPath(tame);
        essencePath(tame);

        //TODO: trigger in setattackriding
        AdvancementHolder leaping;
    }

    private void feederPath(AdvancementHolder parent) {
        //TODO:
        AdvancementHolder feedByHand;
        AdvancementHolder feeder;
        AdvancementHolder upgradedFeeder;
    }

    private void essencePath(AdvancementHolder parent) {
        AdvancementHolder chickenEssence = builder(parent, itemName(CHICKEN_ESSENCE.get())).icon(COOKED_CHICKEN_SOUP).hasItems(CHICKEN_ESSENCE).save();
        //TODO: use_essence trigger
        AdvancementHolder useChickenEssence = trigger(chickenEssence, "use_essence_chicken", CHICKEN_ESSENCE, null);
        AdvancementHolder useStuntedEssence = trigger(useChickenEssence, "use_essence_stunted", STUNTED_ESSENCE, null);
    }

    private void embryoPath(AdvancementHolder parent) {
        AdvancementHolder embryo = trigger(parent, "embryo", MAMMOTH.embryoItem,
                new Criterion<>(ModTriggers.IMPLANT_EMBRYO_TRIGGER, ImplantEmbryoTrigger.TriggerInstance.implantAnyEmbryo()));

        List<Item> embryos = Stream.concat(Arrays.stream(PrehistoricEntityInfo.values()).map(info -> info.embryoItem),
                Arrays.stream(VanillaEntityInfo.values()).map(info -> info.embryoItem)).filter(Objects::nonNull).toList();
        AdvancementHolder allEmbryos = builder(embryo, "all_embryos").icon(MAMMOTH.embryoItem).challenge().experience(500)
                .criteria(embryos, item -> BuiltInRegistries.ITEM.getKey(item).toString(),
                        item -> new Criterion<>(ModTriggers.IMPLANT_EMBRYO_TRIGGER, ImplantEmbryoTrigger.TriggerInstance.implantEmbryo(item)))
                .save();
    }

    private void meatPath(AdvancementHolder parent) {
        AdvancementHolder grab;
        AdvancementHolder hunt = null;
        AdvancementHolder allMeat = builder(hunt, "paleo_diet").challenge().experience(300).criteria(
                        Arrays.stream(values()).filter(i -> i.cookedFoodItem != null).toList(),
                        i -> i.resourceName,
                        i -> ConsumeItemTrigger.TriggerInstance.usedItem(i.cookedFoodItem))
                .save();

    }
}
