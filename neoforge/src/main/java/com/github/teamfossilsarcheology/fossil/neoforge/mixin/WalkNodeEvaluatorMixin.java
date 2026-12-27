package com.github.teamfossilsarcheology.fossil.neoforge.mixin;

import com.github.teamfossilsarcheology.fossil.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkNodeEvaluator.class)
public abstract class WalkNodeEvaluatorMixin {

    // 1.21 removed WalkNodeEvaluator#isBurningBlock; danger classification now flows through getPathTypeFromState,
    // so mark tar as a fire-damage path here to keep vanilla mobs avoiding tar pits.
    @Inject(method = "getPathTypeFromState", at = @At("RETURN"), cancellable = true)
    private static void addTarAsDangerousPath(BlockGetter level, BlockPos pos, CallbackInfoReturnable<PathType> cir) {
        if (ModBlocks.TAR.isPresent() && level.getBlockState(pos).is(ModBlocks.TAR.get())) {
            cir.setReturnValue(PathType.DAMAGE_FIRE);
        }
    }
}
