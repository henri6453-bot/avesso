package br.oavesso.entidade;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class VagaBotao extends CriaturaBase {
    public VagaBotao(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"blink", "guide"};
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(3, new WaterAvoidingRandomFlyingGoal(this, 1.0));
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
