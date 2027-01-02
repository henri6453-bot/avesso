package br.oavesso.item;

import br.oavesso.registro.ModItems;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Estilingue (botões) e Arco de Alfinetes. Aceitam os encantamentos de arco. */
public class ArmaDeMunicaoItem extends BowItem {
    private final boolean alfinete;

    public ArmaDeMunicaoItem(Properties p, boolean alfinete) {
        super(p);
        this.alfinete = alfinete;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return s -> s.is(alfinete ? ModItems.ALFINETE.get() : ModItems.BOTAO.get());
    }

    @Override
    public ItemStack getDefaultCreativeAmmo(Player jogador, ItemStack arma) {
        return new ItemStack(alfinete ? ModItems.ALFINETE.get() : ModItems.BOTAO.get());
    }

    @Override
    protected void shootProjectile(LivingEntity quem, Projectile projetil, int indice, float velocidade,
                                   float imprecisao, float angulo, LivingEntity alvo) {
        super.shootProjectile(quem, projetil, indice, alfinete ? velocidade : velocidade * 0.8F, imprecisao, angulo, alvo);
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
    }
}
