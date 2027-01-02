package br.oavesso.mundo;

import br.oavesso.registro.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** O caminho da Linha de Seda: segue o jogador por 12 segundos. */
public final class Tecelagem {
    public static boolean alternar(ServerPlayer j) {
        CompoundTag d = Viagem.dados(j);
        if (d.getInt("avesso_tecendo") > 0) {
            d.putInt("avesso_tecendo", 0);
            j.displayClientMessage(Component.translatable("mensagem.oavesso.linha_fim"), true);
            return false;
        }
        d.putInt("avesso_tecendo", 240);
        d.putInt("avesso_nivel", BlockPos.containing(j.getX(), j.getY() + 0.2, j.getZ()).getY());
        tecer(j);
        j.level().playSound(null, j.blockPosition(), SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.0F, 1.5F);
        return true;
    }

    /** Chamado a cada tick do jogador. */
    public static void tick(ServerPlayer j) {
        CompoundTag d = Viagem.dados(j);
        int resta = d.getInt("avesso_tecendo");
        if (resta > 0) {
            d.putInt("avesso_tecendo", resta - 1);
            int pe = BlockPos.containing(j.getX(), j.getY() + 0.2, j.getZ()).getY();
            int nivel = d.getInt("avesso_nivel");
            if (j.isShiftKeyDown() && j.tickCount % 5 == 0) nivel--;          // agachar desce o caminho
            else if (j.onGround() && pe > nivel) nivel = pe;                  // pisou mais alto: sobe junto
            d.putInt("avesso_nivel", nivel);
            tecer(j);
        }
        if (j.tickCount % 5 == 0) {
            ServerLevel level = j.serverLevel();
            BlockPos baixo = BlockPos.containing(j.getX(), j.getY() - 0.2, j.getZ());
            if (level.getBlockState(baixo).is(ModBlocks.CAMINHO_DE_SEDA.get())) {
                j.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 30, 1, true, false));
                j.resetFallDistance();
            }
        }
    }

    private static void tecer(ServerPlayer j) {
        ServerLevel level = j.serverLevel();
        int y = Viagem.dados(j).getInt("avesso_nivel") - 1;
        BlockPos centro = BlockPos.containing(j.getX(), y, j.getZ());
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos p = new BlockPos(centro.getX() + dx, y, centro.getZ() + dz);
                if (level.getBlockState(p).isAir()) {
                    level.setBlock(p, ModBlocks.CAMINHO_DE_SEDA.get().defaultBlockState(), 3);
                    level.scheduleTick(p, ModBlocks.CAMINHO_DE_SEDA.get(), 300 + level.random.nextInt(60));
                }
            }
        }
    }

    private Tecelagem() {}
}
