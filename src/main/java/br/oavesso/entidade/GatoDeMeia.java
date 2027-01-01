package br.oavesso.entidade;

import br.oavesso.mundo.Conquistas;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

/** Neutro: só ataca se for atacado, e avisa quando há perigo. */
public class GatoDeMeia extends CriaturaBase {
    public GatoDeMeia(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"bristle", "purr", "scratch"};
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(5, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new net.minecraft.world.entity.ai.goal.RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 60 != 0) return;
        boolean perigo = !level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(16), e -> e instanceof Enemy).isEmpty();
        if (!perigo) return;
        tocar("bristle");
        playSound(SoundEvents.CAT_HISS, 1.0F, 1.0F);
        for (ServerPlayer p : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(24))) {
            Conquistas.dar(p, "historia/miado");
        }
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }
}
