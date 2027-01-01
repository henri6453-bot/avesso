package br.oavesso.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Fios esticados em qualquer eixo. */
public class CordaBlock extends RotatedPillarBlock {
    public CordaBlock(Properties p) {
        super(p);
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return switch (s.getValue(AXIS)) {
            case X -> Block.box(0, 6, 6, 16, 10, 10);
            case Y -> Block.box(6, 0, 6, 10, 16, 10);
            case Z -> Block.box(6, 6, 0, 10, 10, 16);
        };
    }
}
