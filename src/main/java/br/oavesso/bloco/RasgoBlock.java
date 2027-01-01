package br.oavesso.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Rasgo que se abre aos poucos (3 estágios). */
public class RasgoBlock extends FrenteBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 2);

    public RasgoBlock(Properties p) {
        super(p, 2);
        registerDefaultState(defaultBlockState().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(STAGE);
    }

    @Override
    protected void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
        if (s.getValue(STAGE) < 2) level.setBlock(pos, s.setValue(STAGE, s.getValue(STAGE) + 1), 3);
    }
}
