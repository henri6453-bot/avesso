package br.oavesso.entidade;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Voa e rói a armadura. */
public class Traca extends Hostil {
    public Traca(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"gnaw", "perch"};
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        boolean acertou = super.doHurtTarget(alvo);
        if (acertou && alvo instanceof LivingEntity vivo) {
            for (EquipmentSlot s : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                vivo.getItemBySlot(s).hurtAndBreak(4, vivo, s);
            }
            tocar("gnaw");
        }
        return acertou;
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
