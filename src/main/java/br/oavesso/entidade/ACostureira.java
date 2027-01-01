package br.oavesso.entidade;

import br.oavesso.registro.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public class ACostureira extends Chefe {
    public ACostureira(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"rise", "lunge", "sew_floor", "raise_puppets", "unmake", "kneel"};
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity alvo = getTarget();
        if (alvo != null && alvo.onGround() && tickCount % 140 == 0) {
            tocar("sew_floor");
            alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4));
        }
    }

    @Override
    protected void aoMudarDeFase(int nova) {
        if (!(level() instanceof ServerLevel mundo)) return;
        if (nova == 2) {
            tocar("raise_puppets");
            for (int i = 0; i < 4; i++) {
                ModEntities.MARIONETE.get().spawn(mundo, blockPosition().offset(i < 2 ? 4 : -4, 0, i % 2 == 0 ? 4 : -4), MobSpawnType.MOB_SUMMONED);
            }
        } else {
            tocar("unmake");
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 600, 1));
        }
    }
}
