package br.oavesso.entidade;

import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BotaoProjetil extends AbstractArrow implements ItemSupplier {
    public BotaoProjetil(EntityType<? extends BotaoProjetil> tipo, Level level) {
        super(tipo, level);
    }

    public BotaoProjetil(Level level, LivingEntity dono, ItemStack municao, ItemStack arma) {
        super(ModEntities.BOTAO_PROJETIL.get(), dono, level, municao, arma);
        setBaseDamage(3.3);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.BOTAO.get());
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.BOTAO.get());
    }
}
