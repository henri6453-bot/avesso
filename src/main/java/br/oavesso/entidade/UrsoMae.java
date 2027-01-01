package br.oavesso.entidade;

import br.oavesso.registro.ModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

public class UrsoMae extends Chefe {
    public UrsoMae(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    @Override
    protected String[] especiais() {
        return new String[] {"sniff", "listen", "swipe", "open_zipper", "release_cubs", "chase"};
    }

    @Override
    protected void aoMudarDeFase(int nova) {
        if (level() instanceof ServerLevel mundo) {
            tocar("release_cubs");
            for (int i = 0; i < nova; i++) {
                ModEntities.URSINHO.get().spawn(mundo, blockPosition().offset(i * 2 - 2, 0, 3), MobSpawnType.MOB_SUMMONED);
            }
        }
    }
}
