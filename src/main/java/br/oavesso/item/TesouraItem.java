package br.oavesso.item;

import br.oavesso.OAvesso;
import br.oavesso.entidade.Chefe;
import br.oavesso.registro.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Corta fios: ignora armadura, escudos e proteções, arranca efeitos e quebra a defesa dos chefes. */
public class TesouraItem extends SwordItem {
    public static final ResourceKey<DamageType> CORTE = ResourceKey.create(Registries.DAMAGE_TYPE, OAvesso.rl("corte"));

    public TesouraItem(Tier tier, Properties p) {
        super(tier, p);
    }

    private static void cortar(ServerLevel level, LivingEntity alvo, LivingEntity quem, float dano) {
        var tipo = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(CORTE);
        if (alvo instanceof Chefe chefe) chefe.cortarProtecao();
        for (MobEffectInstance efeito : new ArrayList<>(alvo.getActiveEffects())) {
            if (efeito.getEffect().value().isBeneficial()) alvo.removeEffect(efeito.getEffect());
        }
        alvo.invulnerableTime = 0;
        alvo.hurt(new DamageSource(tipo, quem), dano);
        level.sendParticles(ParticleTypes.ENCHANTED_HIT, alvo.getX(), alvo.getY(0.5), alvo.getZ(), 20, 0.4, 0.5, 0.4, 0.2);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity alvo, LivingEntity quem) {
        if (quem.level() instanceof ServerLevel level) cortar(level, alvo, quem, 6.0F);
        return true;
    }

    /** Botão direito: um grande corte à frente. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack stack = jogador.getItemInHand(mao);
        if (level instanceof ServerLevel mundo) {
            Vec3 mira = jogador.getViewVector(1.0F);
            for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, jogador.getBoundingBox().inflate(8),
                    v -> v != jogador && v instanceof Enemy)) {
                Vec3 ate = e.getBoundingBox().getCenter().subtract(jogador.getEyePosition());
                if (ate.length() < 8 && ate.normalize().dot(mira) > 0.6) cortar(mundo, e, jogador, 12.0F);
            }
            for (int i = 1; i <= 8; i++) {
                Vec3 p = jogador.getEyePosition().add(mira.scale(i));
                mundo.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y - 0.3, p.z, 2, 0.5, 0.3, 0.5, 0);
            }
            BlockPos c = jogador.blockPosition();
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-5, -2, -5), c.offset(5, 5, 5))) {
                var s = mundo.getBlockState(p);
                if (s.is(ModBlocks.TEIA_DE_LINHA.get()) || s.is(ModBlocks.FIO_DE_ALARME.get()) || s.is(ModBlocks.FIO_INVISIVEL.get())) {
                    mundo.destroyBlock(p, true);
                }
            }
            mundo.playSound(null, c, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.5F, 0.6F);
            jogador.getCooldowns().addCooldown(this, 100);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
    }
}
