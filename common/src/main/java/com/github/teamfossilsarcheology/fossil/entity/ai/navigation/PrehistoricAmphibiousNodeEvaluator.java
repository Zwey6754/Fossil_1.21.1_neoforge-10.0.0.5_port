package com.github.teamfossilsarcheology.fossil.entity.ai.navigation;

import com.github.teamfossilsarcheology.fossil.client.gui.debug.navigation.PathingDebug;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.SwimmingAnimal;
import com.google.common.collect.Maps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.Target;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;

public class PrehistoricAmphibiousNodeEvaluator extends CenteredNodeEvaluator {

    @Override
    public @NotNull Node getStart() {
        if (mob.isInWater() || (mob instanceof SwimmingAnimal swimmingAnimal && !swimmingAnimal.isAmphibious())) {
            int x = NavUtil.toNodeCoord(mob.getX(), footprint);
            int z = NavUtil.toNodeCoord(mob.getZ(), footprint);
            return super.getNode(x, Mth.floor(mob.getBoundingBox().minY + 0.5), z);
        }
        return super.getStart();
    }

    @Override
    public @NotNull Target getTarget(double x, double y, double z) {
        return new Target(super.getNode(Mth.floor(x), Mth.floor(y + 0.5), Mth.floor(z)));
    }

    @Override
    @Nullable
    protected Node getNode(int x, int y, int z) {
        if (isAmphibious()) {
            return super.getNode(x, y, z);
        }
        float f;
        Node node = null;
        PathType blockPathTypes = getCachedPathType(x, y, z);
        if ((blockPathTypes == PathType.WATER || blockPathTypes == PathType.WATER_BORDER) && (f = PathingDebug.getPathfindingMalus(blockPathTypes)) >= 0.0f) {
            node = super.getNode(x, y, z);
            node.type = blockPathTypes;
            node.costMalus = Math.max(node.costMalus, f);
            if (currentContext.level().getFluidState(new BlockPos(x, y, z)).isEmpty()) {
                node.costMalus += 8.0f;
            }
        }
        return node;
    }

    @Override
    public int getNeighbors(Node[] nodes, Node node) {
        int x = node.x;
        int y = node.y;
        int z = node.z;
        PathType type = getCachedPathType(x, y, z);
        int i;
        if (type == PathType.WATER || type == PathType.WATER_BORDER) {
            //SwimNodeEvaluator code
            i = 0;
            EnumMap<Direction, Node> map = Maps.newEnumMap(Direction.class);
            for (Direction direction : Direction.values()) {
                Node faceNode = getNode(x + direction.getStepX(), y + direction.getStepY(), z + direction.getStepZ());
                map.put(direction, faceNode);
                if (!isNodeValid(faceNode)) continue;
                nodes[i++] = faceNode;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                Direction direction2 = direction.getClockWise();
                Node diagonalNode = getNode(x + direction.getStepX() + direction2.getStepX(), y, z + direction.getStepZ() + direction2.getStepZ());
                if (!isDiagonalNodeValid(diagonalNode, map.get(direction), map.get(direction2))) continue;
                nodes[i++] = diagonalNode;
            }
        } else {
            //AmphibiousNodeEvaluator code
            i = super.getNeighbors(nodes, node);
            PathType typeAbove = getCachedPathType(x, y + 1, z);
            int j = mob.getPathfindingMalus(type) > 0 && typeAbove != PathType.STICKY_HONEY ? Mth.floor(Math.max(1, mob.maxUpStep())) : 0;
            double floorLevel = getFloorLevel(new BlockPos(x, y, z));
            Node nodeAbove = findAcceptedNode(x, y + 1, z, Math.max(0, j - 1), floorLevel, Direction.UP, type);
            Node nodeBelow = findAcceptedNode(x, y - 1, z, j, floorLevel, Direction.DOWN, type);
            if (isNeighborValid(nodeAbove, node)) {
                nodes[i++] = nodeAbove;
            }
            if (isNeighborValid(nodeBelow, node) && type != PathType.TRAPDOOR) {
                nodes[i++] = nodeBelow;
            }
        }
        return i;
    }

    protected boolean isNodeValid(@Nullable Node node) {
        return node != null && !node.closed && isPassable(node);
    }

    protected boolean isDiagonalNodeValid(@Nullable Node diagonal, @Nullable Node node1, @Nullable Node node2) {
        return isNodeValid(diagonal) && node1 != null && node1.costMalus >= 0 && isPassable(node1)
                && node2 != null && node2.costMalus >= 0 && isPassable(node2);
    }

    /**
     * Checks the whole area the mob would occupy at this node instead of a single block. Otherwise, large mobs get stuck
     */
    private boolean isPassable(Node node) {
        return getCachedPathType(node.x, node.y, node.z) != PathType.BLOCKED;
    }

    protected boolean isVerticalDiagonalNodeValid(@Nullable Node diagonal, @Nullable Node node1, @Nullable Node node2) {
        return isNodeValid(diagonal) && node1 != null && node1.costMalus >= 0 && node2 != null && node2.costMalus >= 0;
    }

    @Override
    protected boolean isAmphibious() {
        if (mob instanceof SwimmingAnimal swimmingAnimal) {
            return swimmingAnimal.isAmphibious();
        }
        return true;
    }

    @Override
    public @NotNull PathType getPathType(PathfindingContext context, int x, int y, int z) {
        BlockGetter level = context.level();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        PathType type = getPathTypeFromState(level, mutableBlockPos.set(x, y, z));
        if (type == PathType.WATER) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                PathType neighbourType = getPathTypeFromState(level, mutableBlockPos.set(x, y, z).move(direction));
                if (neighbourType != PathType.BLOCKED) continue;
                return PathType.WATER_BORDER;
            }
            return PathType.WATER;
        }
        if (!isAmphibious()) {
            return PathType.BLOCKED;
        }
        return getPathTypeStatic(context, mutableBlockPos);
    }
}
