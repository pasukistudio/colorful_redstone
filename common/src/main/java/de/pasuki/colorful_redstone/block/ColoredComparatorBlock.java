package de.pasuki.colorful_redstone.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class ColoredComparatorBlock extends ComparatorBlock {
    private final DyeColor color;

    public ColoredComparatorBlock(DyeColor color, BlockBehaviour.Properties properties) {
        super(properties);
        this.color = color;
    }

    public DyeColor getColor() {
        return color;
    }

    @Override
    protected int getInputSignal(Level level, BlockPos pos, BlockState state) {
        Direction inputDirection = state.getValue(FACING);
        BlockPos inputPos = pos.relative(inputDirection);
        BlockState inputState = level.getBlockState(inputPos);

        if (ColoredSignalUtil.isDifferentColoredComponent(inputState, color)) {
            return 0;
        }

        return super.getInputSignal(level, pos, state);
    }

    @Override
    protected int getAlternateSignal(SignalGetter level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        Direction left = facing.getClockWise();
        Direction right = facing.getCounterClockWise();

        int leftSignal = ColoredSignalUtil.sideSignal(level, pos.relative(left), left, color, sideInputDiodesOnly());
        int rightSignal = ColoredSignalUtil.sideSignal(level, pos.relative(right), right, color, sideInputDiodesOnly());
        return Math.max(leftSignal, rightSignal);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Vanilla comparator does not emit redstone dust particles.
    }
}
