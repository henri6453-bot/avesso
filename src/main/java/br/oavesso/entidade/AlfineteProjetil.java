package br.oavesso.entidade;

import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AlfineteProjetil extends AbstractArrow {
    public AlfineteProjetil(EntityType<? extends AlfineteProjetil> tipo, Level level) {
        super(tipo, level);
    }

    public AlfineteProjetil(Level level, LivingEntity dono, ItemStack municao, ItemStack arma) {
        super(ModEntities.ALFINETE_PROJETIL.get(), dono, level, municao, arma);
        setBaseDamage(3.2);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.ALFINETE.get());
    }
}
