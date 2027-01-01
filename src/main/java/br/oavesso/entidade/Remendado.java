package br.oavesso.entidade;

import br.oavesso.mundo.Conquistas;
import br.oavesso.registro.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Remendado extends Pacifico {
    public Remendado(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"wave", "sew", "hide"};
    }

    @Override
    protected InteractionResult mobInteract(Player jogador, InteractionHand mao) {
        if (jogador instanceof ServerPlayer sp && mao == InteractionHand.MAIN_HAND) {
            ItemStack naMao = jogador.getItemInHand(mao);
            tocar("wave");
            if (naMao.is(ModItems.BOTAO_RARO.get())) {
                naMao.consume(1, jogador);
                spawnAtLocation(new ItemStack(ModItems.CAJADO_DE_CAIXINHA.get()));
                Conquistas.dar(sp, "historia/amigo");
                sp.displayClientMessage(Component.translatable("mensagem.oavesso.obrigado"), true);
            } else {
                sp.displayClientMessage(Component.translatable("mensagem.oavesso.remendado"), true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
}
