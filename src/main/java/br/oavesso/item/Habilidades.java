package br.oavesso.item;

import br.oavesso.entidade.BotaoProjetil;
import br.oavesso.entidade.RainhaDasTracas;
import br.oavesso.mundo.Viagem;
import br.oavesso.registro.ModBlocks;
import br.oavesso.registro.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Habilidades {
    /** Carretel-Gancho: puxa o jogador até o bloco na mira (24 blocos). */
    public static boolean gancho(ServerLevel level, ServerPlayer j, ItemStack s) {
        Vec3 olho = j.getEyePosition();
        Vec3 fim = olho.add(j.getViewVector(1.0F).scale(24));
        BlockHitResult hit = level.clip(new ClipContext(olho, fim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, j));
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        Vec3 ate = hit.getLocation().subtract(j.position());
        j.setDeltaMovement(ate.normalize().scale(Math.min(1.8, 0.4 + ate.length() * 0.09)).add(0, 0.25, 0));
        j.hurtMarked = true;
        j.resetFallDistance();
        level.playSound(null, j.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 1.0F, 1.4F);
        return true;
    }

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

    public static boolean estilingue(ServerLevel level, ServerPlayer j, ItemStack s) {
        BotaoProjetil botao = new BotaoProjetil(level, j);
        botao.shootFromRotation(j, j.getXRot(), j.getYRot(), 0.0F, 1.6F, 1.0F);
        level.addFreshEntity(botao);
        level.playSound(null, j.blockPosition(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 1.0F, 1.2F);
        return true;
    }

    /** Ioiô: atinge tudo em volta. */
    public static boolean ioio(ServerLevel level, ServerPlayer j, ItemStack s) {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, j.getBoundingBox().inflate(4, 1, 4),
                v -> v instanceof Enemy)) {
            e.hurt(level.damageSources().playerAttack(j), 4.0F);
        }
        level.playSound(null, j.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 1.0F, 1.6F);
        return true;
    }

    public static boolean lampiao(ServerLevel level, ServerPlayer j, ItemStack s) {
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

    /** Linha de Seda: estende uma ponte de corda à frente (até 16 blocos). */
    public static boolean corda(ServerLevel level, ServerPlayer j, ItemStack s) {
        Direction frente = j.getDirection();
        BlockState corda = ModBlocks.CORDA_DE_SEDA.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, frente.getAxis());
        BlockPos inicio = j.blockPosition().below();
        int postas = 0;
        for (int i = 1; i <= 16; i++) {
            BlockPos p = inicio.relative(frente, i);
            if (!level.getBlockState(p).canBeReplaced()) break;
            level.setBlock(p, corda, 3);
            postas++;
        }
        return postas > 0;
    }

    private Habilidades() {}
}
