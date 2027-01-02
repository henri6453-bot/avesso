package br.oavesso.item;

import br.oavesso.entidade.AlfineteProjetil;
import br.oavesso.entidade.BotaoProjetil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Alfinetes (arco) e botões (estilingue). Funcionam como flechas nos encantamentos. */
public class MunicaoItem extends ArrowItem {
    private final boolean alfinete;

    public MunicaoItem(Properties p, boolean alfinete) {
        super(p);
        this.alfinete = alfinete;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack municao, LivingEntity quem, ItemStack arma) {
        return alfinete ? new AlfineteProjetil(level, quem, municao.copyWithCount(1), arma)
                : new BotaoProjetil(level, quem, municao.copyWithCount(1), arma);
    }
}
