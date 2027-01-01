package br.oavesso.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;

/** A cada terceiro golpe, costura o alvo a outro inimigo. */
public class AgulhaEspadaItem extends SwordItem {
    public AgulhaEspadaItem(Tier tier, Properties p) {
        super(tier, p);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity alvo, LivingEntity atacante) {
        if (!atacante.level().isClientSide) {
            int golpes = alvo.getPersistentData().getInt("avesso_golpes") + 1;
            if (golpes >= 3) {
                golpes = 0;
                costurar((ServerLevel) atacante.level(), alvo, atacante);
            }
            alvo.getPersistentData().putInt("avesso_golpes", golpes);
        }
        return true;
    }

    private static void costurar(ServerLevel level, LivingEntity alvo, LivingEntity atacante) {
        prender(alvo);
        List<LivingEntity> perto = level.getEntitiesOfClass(LivingEntity.class, alvo.getBoundingBox().inflate(8),
                e -> e != alvo && e != atacante && e.isAlive() && e instanceof Enemy);
        if (perto.isEmpty()) return;
        LivingEntity par = perto.get(0);
        par.hurt(level.damageSources().magic(), 6.0F);
        prender(par);
        for (int i = 0; i <= 12; i++) {
            double t = i / 12.0;
            level.sendParticles(ParticleTypes.CRIT,
                    alvo.getX() + (par.getX() - alvo.getX()) * t,
                    alvo.getY() + 1 + (par.getY() - alvo.getY()) * t,
                    alvo.getZ() + (par.getZ() - alvo.getZ()) * t, 1, 0, 0, 0, 0);
        }
    }

    private static void prender(LivingEntity e) {
        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5));
        e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
    }
}
