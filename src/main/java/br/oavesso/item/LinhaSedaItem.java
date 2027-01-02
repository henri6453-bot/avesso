package br.oavesso.item;

import br.oavesso.mundo.Tecelagem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Tece um caminho de seda sob os pés, até sobre o vazio. Usar de novo interrompe. */
public class LinhaSedaItem extends ItemComDica {
    public LinhaSedaItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack stack = jogador.getItemInHand(mao);
        if (jogador instanceof ServerPlayer sp && Tecelagem.alternar(sp)) {
            stack.hurtAndBreak(1, jogador, mao == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
