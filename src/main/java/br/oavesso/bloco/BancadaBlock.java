package br.oavesso.bloco;

import br.oavesso.costura.BancadaMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BancadaBlock extends FrenteBlock {
    public BancadaBlock(Properties p) {
        super(p, 16);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player jogador, BlockHitResult hit) {
        if (!level.isClientSide) {
            jogador.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new BancadaMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                    Component.translatable("container.oavesso.bancada")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
