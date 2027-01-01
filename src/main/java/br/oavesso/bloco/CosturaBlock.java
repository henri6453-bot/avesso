package br.oavesso.bloco;

import br.oavesso.mundo.Viagem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

/** O portal: atravessar leva ao Avesso ou traz de volta. */
public class CosturaBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final BooleanProperty TEMPORARIA = BooleanProperty.create("temporaria");

    public CosturaBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(TEMPORARIA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(AXIS, TEMPORARIA);
    }

    @Override
    protected void entityInside(BlockState s, Level level, BlockPos pos, Entity e) {
        if (!level.isClientSide && e instanceof ServerPlayer jogador && !jogador.isOnPortalCooldown()) {
            jogador.setPortalCooldown(100);
            Viagem.atravessar(jogador);
        }
    }

    @Override
    protected void tick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
        if (s.getValue(TEMPORARIA)) level.removeBlock(pos, false);
    }

    @Override
    public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
        level.addParticle(new DustParticleOptions(new Vector3f(0.8F, 0.1F, 0.15F), 1.0F),
                pos.getX() + r.nextDouble(), pos.getY() + r.nextDouble(), pos.getZ() + 0.5, 0, 0, 0);
    }

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        return s.getValue(AXIS) == Direction.Axis.X ? Block.box(0, 0, 6, 16, 16, 10) : Block.box(6, 0, 0, 10, 16, 16);
    }
}
