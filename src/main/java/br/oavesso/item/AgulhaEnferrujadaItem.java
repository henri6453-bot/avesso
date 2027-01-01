package br.oavesso.item;

import br.oavesso.bloco.CosturaBlock;
import br.oavesso.mundo.Conquistas;
import br.oavesso.registro.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Abre a Costura em um bloco de lã. */
public class AgulhaEnferrujadaItem extends ItemComDica {
    public AgulhaEnferrujadaItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.getBlockState(ctx.getClickedPos()).is(BlockTags.WOOL)) return InteractionResult.PASS;
        if (!(ctx.getPlayer() instanceof ServerPlayer jogador)) return InteractionResult.SUCCESS;
        ServerLevel mundo = (ServerLevel) level;

        if (mundo.dimension() != Level.OVERWORLD) return aviso(jogador, "mensagem.oavesso.so_no_seu_mundo");
        if (!jogador.isCreative()) {
            if (!Conquistas.tem(jogador, "historia/um_fio_solto")) return aviso(jogador, "mensagem.oavesso.costuras_firmes");
            if (jogador.getInventory().countItem(Items.STRING) < 4) return aviso(jogador, "mensagem.oavesso.faltam_linhas");
        }
        BlockPos base = ctx.getClickedPos().above();
        if (!mundo.getBlockState(base).canBeReplaced() || !mundo.getBlockState(base.above()).canBeReplaced()) {
            return aviso(jogador, "mensagem.oavesso.sem_espaco");
        }
        if (!jogador.isCreative()) {
            jogador.getInventory().clearOrCountMatchingItems(s -> s.is(Items.STRING), 4, jogador.inventoryMenu.getCraftSlots());
        }
        Direction.Axis eixo = jogador.getDirection().getAxis() == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        BlockState costura = ModBlocks.COSTURA_PORTAL.get().defaultBlockState()
                .setValue(CosturaBlock.AXIS, eixo).setValue(CosturaBlock.TEMPORARIA, true);
        for (BlockPos p : new BlockPos[] {base, base.above()}) {
            mundo.setBlock(p, costura, 3);
            mundo.scheduleTick(p, costura.getBlock(), 1200);
        }
        mundo.playSound(null, base, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.BLOCKS, 2.0F, 0.5F);
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult aviso(ServerPlayer jogador, String chave) {
        jogador.displayClientMessage(Component.translatable(chave), true);
        return InteractionResult.FAIL;
    }
}
