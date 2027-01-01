package br.oavesso.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Botão direito puxa o inimigo que estiver na mira (até 7 blocos). */
public class ChicoteItem extends SwordItem {
    public ChicoteItem(Tier tier, Properties p) {
        super(tier, p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player jogador, InteractionHand mao) {
        ItemStack stack = jogador.getItemInHand(mao);
        if (level instanceof ServerLevel) {
            Vec3 olho = jogador.getEyePosition();
            Vec3 mira = jogador.getViewVector(1.0F);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, jogador.getBoundingBox().inflate(7),
                    v -> v != jogador && jogador.hasLineOfSight(v))) {
                Vec3 ate = e.getBoundingBox().getCenter().subtract(olho);
                if (ate.length() <= 7 && ate.normalize().dot(mira) > 0.95) {
                    e.setDeltaMovement(ate.normalize().scale(-1.1).add(0, 0.25, 0));
                    e.hurtMarked = true;
                    e.hurt(level.damageSources().playerAttack(jogador), 2.0F);
                    break;
                }
            }
            level.playSound(null, jogador.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 1.0F, 0.7F);
            jogador.getCooldowns().addCooldown(this, 30);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
