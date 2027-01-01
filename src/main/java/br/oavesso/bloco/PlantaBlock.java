package br.oavesso.bloco;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Plantas em cruz que crescem sobre qualquer chão firme. */
public class PlantaBlock extends BushBlock {
    public static final MapCodec<PlantaBlock> CODEC = simpleCodec(PlantaBlock::new);

    public PlantaBlock(Properties p) {
        super(p);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState chao, BlockGetter level, BlockPos pos) {
        return chao.isFaceSturdy(level, pos, Direction.UP);
    }
}
