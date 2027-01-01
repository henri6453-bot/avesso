package br.oavesso.mundo;

import br.oavesso.OAvesso;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;

/** Conquistas que o código concede (critério "impossible" no JSON). */
public final class Conquistas {
    public static boolean tem(ServerPlayer j, String caminho) {
        AdvancementHolder a = j.server.getAdvancements().get(OAvesso.rl(caminho));
        return a != null && j.getAdvancements().getOrStartProgress(a).isDone();
    }

    public static void dar(ServerPlayer j, String caminho) {
        AdvancementHolder a = j.server.getAdvancements().get(OAvesso.rl(caminho));
        if (a == null) return;
        AdvancementProgress progresso = j.getAdvancements().getOrStartProgress(a);
        if (progresso.isDone()) return;
        for (String criterio : progresso.getRemainingCriteria()) {
            j.getAdvancements().award(a, criterio);
        }
    }

    private Conquistas() {}
}
