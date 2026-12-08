package de.pasuki.colorful_redstone.mixin;

import de.pasuki.colorful_redstone.block.ColoredRedstoneWireBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.RedstoneWireEvaluator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Wire-to-wire decay, shared by the default and the experimental evaluator. */
@Mixin(RedstoneWireEvaluator.class)
public abstract class RedstoneWireEvaluatorMixin {
    @Shadow
    @Final
    protected RedstoneWireBlock wireBlock;

    @Shadow
    protected abstract int getWireSignal(BlockPos pos, BlockState state);

    @Inject(method = "getIncomingWireSignal(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I", at = @At("HEAD"), cancellable = true)
    private void colorful_redstone$onlyDecayFromCompatibleWires(Level level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (!(wireBlock instanceof ColoredRedstoneWireBlock)) {
            return;
        }

        int maxWirePower = 0;
        BlockPos above = pos.above();
        boolean aboveBlocksUpPath = level.getBlockState(above).isFaceSturdy(level, above, Direction.UP);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos sidePos = pos.relative(direction);
            BlockState sideState = level.getBlockState(sidePos);
            maxWirePower = Math.max(maxWirePower, colorful_redstone$compatiblePower(sidePos, sideState));

            boolean sideCanClimb = sideState.isFaceSturdy(level, sidePos, Direction.UP);
            if (sideCanClimb && !aboveBlocksUpPath) {
                BlockPos upPos = sidePos.above();
                maxWirePower = Math.max(maxWirePower, colorful_redstone$compatiblePower(upPos, level.getBlockState(upPos)));
            } else if (!sideCanClimb) {
                BlockPos downPos = sidePos.below();
                maxWirePower = Math.max(maxWirePower, colorful_redstone$compatiblePower(downPos, level.getBlockState(downPos)));
            }
        }

        cir.setReturnValue(Math.max(0, maxWirePower - 1));
    }

    /** Power of a wire with the same color or of vanilla redstone wire, 0 for everything else. */
    private int colorful_redstone$compatiblePower(BlockPos pos, BlockState state) {
        if (state.is(wireBlock)) {
            // Goes through the evaluator so the experimental one can report not yet applied values.
            return getWireSignal(pos, state);
        }
        if (state.getBlock() instanceof RedstoneWireBlock && !(state.getBlock() instanceof ColoredRedstoneWireBlock)) {
            return state.getValue(RedstoneWireBlock.POWER);
        }
        return 0;
    }
}
