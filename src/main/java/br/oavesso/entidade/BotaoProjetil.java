package br.oavesso.entidade;

import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class BotaoProjetil extends ThrowableItemProjectile {
    public BotaoProjetil(EntityType<? extends BotaoProjetil> tipo, Level level) {
        super(tipo, level);
    }

    public BotaoProjetil(Level level, LivingEntity dono) {
        super(ModEntities.BOTAO_PROJETIL.get(), dono, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.BOTAO_DO_SALTO.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        hit.getEntity().hurt(damageSources().thrown(this, getOwner()), 4.0F);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) discard();
    }
}
