package br.oavesso.entidade;

import br.oavesso.registro.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RainhaDasTracas extends Chefe {
    public RainhaDasTracas(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"descend", "dive", "dust", "lights_out", "weave", "fall"};
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (fase() >= 2 && tickCount % 300 == 0) {
            tocar("lights_out");
            for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(48))) {
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0));
            }
        }
    }

    @Override
    protected void aoMudarDeFase(int nova) {
        if (nova == 3 && level() instanceof ServerLevel mundo) {
            tocar("weave");
            for (int i = 0; i < 4; i++) {
                ModEntities.TRACA.get().spawn(mundo, blockPosition().offset(i < 2 ? 3 : -3, 1, i % 2 == 0 ? 3 : -3), MobSpawnType.MOB_SUMMONED);
            }
        }
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    public boolean causeFallDamage(float distancia, float multiplicador, DamageSource fonte) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean noChao, BlockState estado, BlockPos pos) {
    }
}
