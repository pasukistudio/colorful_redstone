package de.pasuki.colorful_redstone.mixin;

import de.pasuki.colorful_redstone.block.WireSignals;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;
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
    protected RedStoneWireBlock wireBlock;

    @Shadow
    protected abstract int getWireSignal(BlockPos pos, BlockState state);

    @Inject(method = "getIncomingWireSignal(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I", at = @At("HEAD"), cancellable = true)
    private void colorful_redstone$onlyDecayFromCompatibleWires(Level level, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (WireSignals.handles(wireBlock)) {
            cir.setReturnValue(WireSignals.incomingSignal(level, pos, wireBlock, this::getWireSignal));
        }
    }
}
