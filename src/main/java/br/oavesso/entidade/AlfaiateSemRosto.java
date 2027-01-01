package br.oavesso.entidade;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

/** Some quando fica na luz. */
public class AlfaiateSemRosto extends Hostil {
    private int naLuz;

    public AlfaiateSemRosto(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"tilt_head", "unravel"};
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        naLuz = level().getBrightness(LightLayer.BLOCK, blockPosition()) > 9 ? naLuz + 1 : 0;
        if (naLuz == 40) tocar("unravel");
        if (naLuz >= 70) {
            ((ServerLevel) level()).sendParticles(ParticleTypes.SMOKE, getX(), getY() + 1.4, getZ(), 40, 0.3, 1.0, 0.3, 0.01);
            discard();
        }
    }
}
