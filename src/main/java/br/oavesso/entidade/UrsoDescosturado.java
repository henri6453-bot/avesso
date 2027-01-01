package br.oavesso.entidade;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Abaixo de metade da vida, murcha e fica mais rápido. */
public class UrsoDescosturado extends Hostil {
    private boolean murcho;

    public UrsoDescosturado(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"wither", "charge"};
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!murcho && getHealth() < getMaxHealth() / 2) {
            murcho = true;
            tocar("wither");
            getAttribute(Attributes.SCALE).setBaseValue(0.66);
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.34);
        }
    }
}
