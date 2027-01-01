package br.oavesso.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A linha no chão: conecta nos vizinhos e sobe degraus. */
public class RastroBlock extends Block {
    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 2, 16);

    public RastroBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any()
                .setValue(BlockStateProperties.NORTH_REDSTONE, RedstoneSide.NONE)
                .setValue(BlockStateProperties.EAST_REDSTONE, RedstoneSide.NONE)
                .setValue(BlockStateProperties.SOUTH_REDSTONE, RedstoneSide.NONE)
                .setValue(BlockStateProperties.WEST_REDSTONE, RedstoneSide.NONE));
    }

    private static EnumProperty<RedstoneSide> lado(Direction d) {
        return switch (d) {
            case NORTH -> BlockStateProperties.NORTH_REDSTONE;
            case EAST -> BlockStateProperties.EAST_REDSTONE;
            case SOUTH -> BlockStateProperties.SOUTH_REDSTONE;
            default -> BlockStateProperties.WEST_REDSTONE;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(BlockStateProperties.NORTH_REDSTONE, BlockStateProperties.EAST_REDSTONE,
                BlockStateProperties.SOUTH_REDSTONE, BlockStateProperties.WEST_REDSTONE);
    }

    public BlockState conectar(BlockState estado, LevelAccessor level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos v = pos.relative(d);
            RedstoneSide r = RedstoneSide.NONE;
            if (level.getBlockState(v.above()).is(this)) r = RedstoneSide.UP;
            else if (level.getBlockState(v).is(this) || level.getBlockState(v.below()).is(this)) r = RedstoneSide.SIDE;
            estado = estado.setValue(lado(d), r);
        }
        return estado;
    }

    @Override
    protected BlockState updateShape(BlockState s, Direction d, BlockState vizinho, LevelAccessor level, BlockPos pos, BlockPos posVizinho) {
        return conectar(s, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return FORMA;
    }
}
