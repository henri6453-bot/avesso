package br.oavesso.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/** Golpe lento e pesado, com onda de impacto de 3 blocos. */
public class MarteloItem extends SwordItem {
    public MarteloItem(Tier tier, Properties p) {
        super(tier, p);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity alvo, LivingEntity atacante) {
        if (atacante.level() instanceof ServerLevel level) {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, alvo.getBoundingBox().inflate(3),
                    v -> v != alvo && v != atacante && v instanceof Enemy)) {
                e.hurt(level.damageSources().magic(), 4.0F);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
            }
            level.sendParticles(ParticleTypes.EXPLOSION, alvo.getX(), alvo.getY() + 0.5, alvo.getZ(), 3, 1, 0.2, 1, 0);
        }
        return true;
    }
}
