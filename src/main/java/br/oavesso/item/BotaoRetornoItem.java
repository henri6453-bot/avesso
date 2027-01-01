package br.oavesso.item;

import br.oavesso.entidade.Chefe;
import br.oavesso.mundo.Viagem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Segure por 5 segundos para voltar ao seu mundo. */
public class BotaoRetornoItem extends ItemComDica {
    public BotaoRetornoItem(Properties p) {
        super(p);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity quem) {
        return 100;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack stack = jogador.getItemInHand(mao);
        String erro = null;
        if (!Viagem.noAvesso(level)) erro = "mensagem.oavesso.so_no_avesso";
        else if (!level.getEntitiesOfClass(Chefe.class, jogador.getBoundingBox().inflate(64)).isEmpty()) erro = "mensagem.oavesso.chefe_segura";
        if (erro != null) {
            if (!level.isClientSide) jogador.displayClientMessage(Component.translatable(erro), true);
            return InteractionResultHolder.fail(stack);
        }
        jogador.startUsingItem(mao);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity quem) {
        if (quem instanceof ServerPlayer jogador) Viagem.voltar(jogador);
        return stack;
    }
}
