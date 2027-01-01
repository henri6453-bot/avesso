package br.oavesso.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Item com um efeito ao usar e tempo de recarga. */
public class HabilidadeItem extends ItemComDica {
    public interface Acao {
        /** Devolve false se nada aconteceu (não gasta a recarga). */
        boolean usar(ServerLevel level, ServerPlayer jogador, ItemStack stack);
    }

    private final int recarga;
    private final Acao acao;

    public HabilidadeItem(Properties p, int recarga, Acao acao) {
        super(p);
        this.recarga = recarga;
        this.acao = acao;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack stack = jogador.getItemInHand(mao);
        if (level instanceof ServerLevel mundo && jogador instanceof ServerPlayer sp && acao.usar(mundo, sp, stack)) {
            jogador.getCooldowns().addCooldown(this, recarga);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
