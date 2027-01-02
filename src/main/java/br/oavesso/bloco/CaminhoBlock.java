package br.oavesso.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Faixa de seda que se desfaz sozinha. */
public class CaminhoBlock extends Block {
    public CaminhoBlock(Properties p) {
        super(p);
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return Block.box(0, 14, 0, 16, 16, 16);
    }

    @Override
    protected void tick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
        level.removeBlock(pos, false);
    }
}
