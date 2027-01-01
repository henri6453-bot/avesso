package br.oavesso.entidade;

import br.oavesso.registro.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Só se move quando ninguém está olhando. */
public class SoldadoDeChumbo extends Hostil {
    public SoldadoDeChumbo(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"freeze", "march", "wind_up"};
    }

    private boolean observado() {
        for (Player p : level().players()) {
            if (p.isSpectator() || p.distanceToSqr(this) > 576) continue;
            if (p.getOffhandItem().is(ModItems.ESPELHO_DE_BOLSO.get()) && p.distanceToSqr(this) < 144) return true;
            Vec3 ate = position().add(0, getBbHeight() * 0.5, 0).subtract(p.getEyePosition()).normalize();
            if (p.getViewVector(1.0F).dot(ate) > 0.7 && p.hasLineOfSight(this)) return true;
        }
        return false;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || observado();
    }
}
