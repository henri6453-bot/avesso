package br.oavesso.item;

import br.oavesso.entidade.Linhada;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Estala até 10 blocos, varre um arco largo e puxa quem for atingido. */
public class ChicoteItem extends SwordItem {
    public ChicoteItem(Tier tier, Properties p) {
        super(tier, p);
    }

    private void estalar(Level level, Player jogador, ItemStack stack) {
        if (level.isClientSide || jogador.getCooldowns().isOnCooldown(this)) return;
        level.addFreshEntity(new Linhada(level, jogador, Linhada.CHICOTE));
        jogador.getCooldowns().addCooldown(this, 16);
        stack.hurtAndBreak(1, jogador, EquipmentSlot.MAINHAND);
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity quem, InteractionHand mao) {
        if (quem instanceof Player p && mao == InteractionHand.MAIN_HAND) estalar(p.level(), p, stack);
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack stack = jogador.getItemInHand(mao);
        estalar(level, jogador, stack);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
    }
}
