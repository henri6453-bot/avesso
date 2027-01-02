package br.oavesso.item;

import br.oavesso.entidade.Traca;
import br.oavesso.registro.ModItems;
import br.oavesso.entidade.RainhaDasTracas;
import br.oavesso.mundo.Viagem;
import br.oavesso.registro.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class Habilidades {
    /** Cajado de Caixinha: adormece os inimigos próximos. */
    public static boolean cajado(ServerLevel level, ServerPlayer j, ItemStack s) {
        var alvos = level.getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(16, 6, 16), e -> e instanceof Enemy);
        for (LivingEntity e : alvos) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 6));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 2));
        }
        level.playSound(null, j.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 2.0F, 0.8F);
        return true;
    }

    public static boolean lampiao(ServerLevel level, ServerPlayer j, ItemStack s) {
        if (s.getDamageValue() >= s.getMaxDamage() - 1) {
            j.displayClientMessage(Component.translatable("mensagem.oavesso.sem_oleo"), true);
            return false;
        }
        if (!j.isCreative()) s.setDamageValue(s.getDamageValue() + 4);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(20), v -> v != j)) {
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0));
        }
        j.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0));
        return true;
    }

    /** Casulo Pulsante: chama a Rainha das Traças. */
    public static boolean casulo(ServerLevel level, ServerPlayer j, ItemStack s) {
        if (!Viagem.noAvesso(level)) {
            j.displayClientMessage(Component.translatable("mensagem.oavesso.so_no_avesso"), true);
            return false;
        }
        if (!level.getEntitiesOfClass(RainhaDasTracas.class, j.getBoundingBox().inflate(128)).isEmpty()) return false;
        ModEntities.RAINHA_DAS_TRACAS.get().spawn(level, j.blockPosition().above(8), MobSpawnType.MOB_SUMMONED);
        if (!j.isCreative()) s.shrink(1);
        return true;
    }

    /** Brinquedo: distrai os inimigos próximos. */
    public static boolean brinquedo(ServerLevel level, ServerPlayer j, ItemStack s) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, j.getBoundingBox().inflate(14), v -> v instanceof Enemy)) {
            m.setTarget(null);
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
        }
        level.playSound(null, j.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1.5F, 1.6F);
        if (!j.isCreative()) s.shrink(1);
        return true;
    }

    /** Isca: atrai as traças para o ponto onde você olha. */
    public static boolean isca(ServerLevel level, ServerPlayer j, ItemStack s) {
        Vec3 ponto = j.getEyePosition().add(j.getViewVector(1.0F).scale(10));
        for (Traca t : level.getEntitiesOfClass(Traca.class, j.getBoundingBox().inflate(24))) {
            t.setTarget(null);
            t.getNavigation().moveTo(ponto.x, ponto.y, ponto.z, 1.2);
            t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
        }
        level.sendParticles(ParticleTypes.END_ROD, ponto.x, ponto.y, ponto.z, 40, 0.3, 0.3, 0.3, 0.02);
        if (!j.isCreative()) s.shrink(1);
        return true;
    }

    /** Óleo: reabastece o lampião que estiver na outra mão. */
    public static boolean oleo(ServerLevel level, ServerPlayer j, ItemStack s) {
        ItemStack outro = j.getMainHandItem() == s ? j.getOffhandItem() : j.getMainHandItem();
        if (!outro.is(ModItems.LAMPIAO_DE_RETALHOS.get()) || !outro.isDamaged()) return false;
        outro.setDamageValue(0);
        if (!j.isCreative()) s.shrink(1);
        return true;
    }

    private Habilidades() {}
}
