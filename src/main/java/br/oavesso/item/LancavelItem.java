package br.oavesso.item;

import br.oavesso.entidade.Linhada;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Ioiô e Carretel-Gancho: lançam a ponta presa a um fio. */
public class LancavelItem extends ItemComDica {
    private final int modo;

    public LancavelItem(Properties p, int modo) {
        super(p);
        this.modo = modo;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack stack = jogador.getItemInHand(mao);
        if (!level.isClientSide) {
            level.addFreshEntity(new Linhada(level, jogador, modo));
            stack.hurtAndBreak(1, jogador, mao == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            level.playSound(null, jogador.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 1.0F, 1.3F);
        }
        jogador.getCooldowns().addCooldown(this, modo == Linhada.IOIO ? 25 : 20);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
