package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.item.CreativeTabSorting;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Set;

@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {

    @Shadow
    private Collection<ItemStack> displayItems;

    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    // 1.21.1 removed rebuildSearchTree; buildContents assigns both collections at the end.
    @Inject(method = "buildContents", at = @At("TAIL"))
    private void sortFossilTabs(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        CreativeTabSorting.sort((CreativeModeTab) (Object) this, displayItems);
        CreativeTabSorting.sort((CreativeModeTab) (Object) this, displayItemsSearchTab);
    }
}
