package de.pasuki.colorful_redstone.mixin;

import de.pasuki.colorful_redstone.block.ColoredComparatorBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneTorchBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneWallTorchBlock;
import de.pasuki.colorful_redstone.block.ColoredRedstoneWireBlock;
import de.pasuki.colorful_redstone.block.ColoredRepeaterBlock;
import de.pasuki.colorful_redstone.block.ColoredSignalUtil;
import de.pasuki.colorful_redstone.block.WireSignals;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RedStoneWireBlock.class)
public abstract class RedStoneWireBlockMixin {
    @Inject(method = "shouldConnectTo(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z", at = @At("HEAD"), cancellable = true)
    private static void colorful_redstone$shouldConnectToColoredWires(BlockState state, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (state.getBlock() instanceof ColoredRedstoneWireBlock) {
            cir.setReturnValue(true);
            return;
        }

        if (state.getBlock() instanceof ColoredRepeaterBlock) {
            if (direction == null) {
                cir.setReturnValue(false);
                return;
            }

            Direction facing = state.getValue(RepeaterBlock.FACING);
            cir.setReturnValue(facing == direction || facing.getOpposite() == direction);
            return;
        }

        if (state.getBlock() instanceof ColoredComparatorBlock) {
            cir.setReturnValue(direction != null);
        }
    }

    /** Colored dust must not draw a connection that only exists because of another color. */
    @Inject(method = "getConnectingSide(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Z)Lnet/minecraft/world/level/block/state/properties/RedstoneSide;", at = @At("RETURN"), cancellable = true)
    private void colorful_redstone$disallowMixedWireConnections(BlockGetter level, BlockPos pos, Direction direction, boolean canConnectUp, CallbackInfoReturnable<RedstoneSide> cir) {
        if (!((Object) this instanceof ColoredRedstoneWireBlock self)) {
            return;
        }

        BlockPos neighborPos = pos.relative(direction);
        BlockState neighbor = level.getBlockState(neighborPos);
        if (ColoredSignalUtil.isDifferentColoredComponent(neighbor, self.getColor())) {
            cir.setReturnValue(RedstoneSide.NONE);
            return;
        }

        BlockState above = level.getBlockState(neighborPos.above());
        boolean climbs = canConnectUp && neighbor.isFaceSturdy(level, neighborPos, Direction.UP);
        if (climbs && above.getBlock() == (Object) self) {
            cir.setReturnValue(RedstoneSide.UP);
            return;
        }
        if (neighbor.getBlock() instanceof ColoredRedstoneBlock) {
            cir.setReturnValue(RedstoneSide.SIDE);
            return;
        }

        RedstoneSide side = cir.getReturnValue();
        if (side == RedstoneSide.NONE) {
            return;
        }

        boolean linkedAbove = canConnectUp && colorful_redstone$isLinkedWire(above, self);
        boolean linkedBelow = !neighbor.isRedstoneConductor(level, neighborPos)
                && colorful_redstone$isLinkedWire(level.getBlockState(neighborPos.below()), self);
        boolean direct = neighbor.isSignalSource();
        if (side == RedstoneSide.UP && !linkedAbove) {
            cir.setReturnValue(direct || linkedBelow ? RedstoneSide.SIDE : RedstoneSide.NONE);
        } else if (side == RedstoneSide.SIDE && !direct && !linkedAbove && !linkedBelow) {
            cir.setReturnValue(RedstoneSide.NONE);
        }
    }

    private static boolean colorful_redstone$isLinkedWire(BlockState state, ColoredRedstoneWireBlock self) {
        return state.getBlock() == self || state.is(Blocks.REDSTONE_WIRE);
    }

    @Inject(method = "calculateTargetStrength(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I", at = @At("HEAD"), cancellable = true)
    private void colorful_redstone$calculateStrength(Level level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        Block self = (Block) (Object) this;
        if (WireSignals.handles(self)) {
            int fromWires = WireSignals.incomingSignal(level, pos, self, (wirePos, state) -> state.getValue(RedStoneWireBlock.POWER));
            cir.setReturnValue(Math.max(WireSignals.blockSignal(level, pos, self), fromWires));
        }
    }

    @Inject(method = "getSignal(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)I", at = @At("HEAD"), cancellable = true)
    private void colorful_redstone$silentSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
        if (WireSignals.silenced()) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "getDirectSignal(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)I", at = @At("HEAD"), cancellable = true)
    private void colorful_redstone$silentDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
        if (WireSignals.silenced()) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "isSignalSource(Lnet/minecraft/world/level/block/state/BlockState;)Z", at = @At("HEAD"), cancellable = true)
    private void colorful_redstone$silentSource(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (WireSignals.silenced()) {
            cir.setReturnValue(false);
        }
    }
}
