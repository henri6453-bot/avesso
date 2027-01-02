package br.oavesso.entidade;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/** Chefe: barra de vida, não some, três fases. */
public class Chefe extends Hostil {
    private final ServerBossEvent barra = new ServerBossEvent(getType().getDescription(),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
    private int fase = 1;

    public Chefe(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    public int fase() {
        return fase;
    }

    /** A Tesoura do Destino corta a proteção (os chefes a reforçam nas fases finais). */
    public void cortarProtecao() {
    }

    /** Chamado uma vez ao entrar na fase 2 e na fase 3. */
    protected void aoMudarDeFase(int nova) {
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        float vida = getHealth() / getMaxHealth();
        barra.setProgress(vida);
        int agora = vida > 0.66F ? 1 : vida > 0.33F ? 2 : 3;
        if (agora > fase) {
            fase = agora;
            aoMudarDeFase(agora);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }
}
