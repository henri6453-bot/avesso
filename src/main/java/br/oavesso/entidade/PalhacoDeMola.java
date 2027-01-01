package br.oavesso.entidade;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;

/** Salta de mola em cima do alvo. */
public class PalhacoDeMola extends Chefe {
    public PalhacoDeMola(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"open_box", "sway", "laugh", "shrink_cast", "grow"};
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity alvo = getTarget();
        if (alvo != null && onGround() && tickCount % (fase() == 3 ? 50 : 80) == 0) {
            Vec3 ate = alvo.position().subtract(position());
            setDeltaMovement(ate.x * 0.12, 0.8, ate.z * 0.12);
            tocar("laugh");
        }
    }

    @Override
    public boolean causeFallDamage(float distancia, float multiplicador, DamageSource fonte) {
        return false;
    }
}
