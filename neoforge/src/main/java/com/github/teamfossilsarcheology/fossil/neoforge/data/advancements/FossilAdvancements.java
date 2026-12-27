package com.github.teamfossilsarcheology.fossil.neoforge.data.advancements;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Blocks;

import java.util.function.Consumer;

import static com.github.teamfossilsarcheology.fossil.item.ModItems.BIO_FOSSIL;

public class FossilAdvancements implements Consumer<Consumer<AdvancementHolder>> {
    private final HolderLookup.Provider registries;

    public FossilAdvancements(HolderLookup.Provider registries) {
        this.registries = registries;
    }

    @Override
    public void accept(Consumer<AdvancementHolder> consumer) {
        FossilTab fossilTab = new FossilTab(consumer, registries);
        fossilTab.generate(fossilTab.root(BIO_FOSSIL.get(), FossilMod.location("textures/block/ancient_stone_bricks.png"), Blocks.CRAFTING_TABLE));

        //LifeTab lifeTab = new LifeTab(consumer, registries);
        //var dna = Arrays.stream(PrehistoricEntityInfo.values()).map(PrehistoricEntityInfo::dnaItem).toArray(Item[]::new);
        //lifeTab.generate(lifeTab.root(PrehistoricEntityInfo.TRICERATOPS.dnaItem, FossilMod.location("textures/block/ancient_stone_bricks.png"), dna));
    }
}
