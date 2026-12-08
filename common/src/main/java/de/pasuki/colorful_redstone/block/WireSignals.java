package de.pasuki.colorful_redstone.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.ToIntBiFunction;

/**
 * Power calculation for vanilla and colored dust.
 *
 * <p>Vanilla has a single wire block that silences itself while it looks for power, so dust never feeds other dust
 * through a solid block. With one block per color that has to cover all of them at once. Power between dust only
 * travels from wire to wire and loses one level per step, including across the vanilla bridge.
 */
public final class WireSignals {
    private static final ThreadLocal<Boolean> SILENCED = ThreadLocal.withInitial(() -> false);

    private WireSignals() {
    }

    /** True while some wire is collecting power from its surroundings. No dust emits a signal then. */
    public static boolean silenced() {
        return SILENCED.get();
    }

    /** Whether this class calculates the power of the given wire block. */
    public static boolean handles(Block wire) {
        return wire == Blocks.REDSTONE_WIRE || wire instanceof ColoredRedstoneWireBlock;
    }

    /** Power a wire receives from everything that is not dust. */
    public static int blockSignal(Level level, BlockPos pos, Block self) {
        boolean previous = SILENCED.get();
        SILENCED.set(true);
        try {
            if (!(self instanceof ColoredRedstoneWireBlock wire)) {
                return level.getBestNeighborSignal(pos);
            }

            int best = 0;
            for (Direction direction : Direction.values()) {
                BlockPos neighborPos = pos.relative(direction);
                BlockState neighbor = level.getBlockState(neighborPos);
                if (neighbor.getBlock() instanceof RedstoneWireBlock
                        || ColoredSignalUtil.isDifferentColoredComponent(neighbor, wire.getColor())
                        || isColoredRepeaterSide(neighbor, direction)) {
                    continue;
                }
                best = Math.max(best, level.getSignal(neighborPos, direction));
            }
            return best;
        } finally {
            SILENCED.set(previous);
        }
    }

    /**
     * Power a wire receives from neighbouring dust, following the vanilla rules for steps.
     *
     * @param ownPower reads the power of a wire of the same block, the experimental evaluator has pending values
     */
    public static int incomingSignal(Level level, BlockPos pos, Block self, ToIntBiFunction<BlockPos, BlockState> ownPower) {
        int best = 0;
        BlockPos above = pos.above();
        boolean covered = level.getBlockState(above).isRedstoneConductor(level, above);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = pos.relative(direction);
            BlockState side = level.getBlockState(sidePos);
            best = Math.max(best, powerFrom(self, sidePos, side, ownPower));

            boolean conductor = side.isRedstoneConductor(level, sidePos);
            if (conductor && !covered) {
                BlockPos up = sidePos.above();
                best = Math.max(best, powerFrom(self, up, level.getBlockState(up), ownPower));
            } else if (!conductor) {
                BlockPos down = sidePos.below();
                best = Math.max(best, powerFrom(self, down, level.getBlockState(down), ownPower));
            }
        }

        return Math.max(0, best - 1);
    }

    /** Wires of one color share power, vanilla dust bridges to every color. */
    private static int powerFrom(Block self, BlockPos pos, BlockState other, ToIntBiFunction<BlockPos, BlockState> ownPower) {
        if (other.getBlock() == self) {
            return ownPower.applyAsInt(pos, other);
        }
        boolean bridged = self == Blocks.REDSTONE_WIRE && other.getBlock() instanceof ColoredRedstoneWireBlock
                || self instanceof ColoredRedstoneWireBlock && other.is(Blocks.REDSTONE_WIRE);
        return bridged ? other.getValue(RedstoneWireBlock.POWER) : 0;
    }

    private static boolean isColoredRepeaterSide(BlockState state, Direction direction) {
        return state.getBlock() instanceof ColoredRepeaterBlock
                && state.getValue(RepeaterBlock.FACING).getAxis() != direction.getAxis();
    }
}
