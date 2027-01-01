package br.oavesso.mundo;

import br.oavesso.registro.ModBlocks;
import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import br.oavesso.registro.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Um fio se soltou: o começo da aventura. */
public final class Gatilho {
    public static void disparar(ServerPlayer j, BlockPos origem) {
        Conquistas.dar(j, "historia/um_fio_solto");
        dar(j, new ItemStack(ModItems.DIARIO_DA_COSTUREIRA.get()));
        dar(j, new ItemStack(Items.STRING, 4));
        j.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("titulo.oavesso.fio_solto")));
        j.sendSystemMessage(Component.translatable("mensagem.oavesso.siga_o_fio"));
        ServerLevel level = j.serverLevel();
        level.playSound(null, j.blockPosition(), ModSounds.MUSICA_GATILHO.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        trilha(level, origem, j.getDirection().getOpposite());
    }

    private static void dar(ServerPlayer j, ItemStack s) {
        if (!j.getInventory().add(s)) j.drop(s, false);
    }

    /** Desenha a linha no chão até a primeira fenda. */
    private static void trilha(ServerLevel level, BlockPos origem, Direction direcao) {
        BlockState linha = ModBlocks.LINHA_NO_CHAO.get().defaultBlockState();
        BlockPos ultimo = origem;
        java.util.List<BlockPos> postos = new java.util.ArrayList<>();
        Direction lado = direcao.getClockWise();
        int desvio = 0;
        for (int i = 1; i <= 36; i++) {
            if (i % 9 == 0) {
                desvio++;
            }
            BlockPos base = origem.relative(direcao, i).relative(lado, desvio);
            // liga os dois trechos quando a linha faz a curva
            BlockPos[] colunas = i % 9 == 0 ? new BlockPos[] {base.relative(lado, -1), base} : new BlockPos[] {base};
            for (BlockPos coluna : colunas) {
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, coluna.getX(), coluna.getZ());
                BlockPos p = new BlockPos(coluna.getX(), y, coluna.getZ());
                if (Math.abs(y - origem.getY()) > 12 || !level.getBlockState(p).canBeReplaced()
                        || !level.getFluidState(p).isEmpty()) continue;
                level.setBlock(p, linha, 2);
                postos.add(p);
                ultimo = p;
            }
        }
        for (BlockPos p : postos) {
            level.setBlock(p, ModBlocks.LINHA_NO_CHAO.get().conectar(linha, level, p), 2);
        }
        BlockPos fim = ultimo.relative(direcao);
        if (level.getBlockState(fim).canBeReplaced()) {
            level.setBlock(fim, ModBlocks.FENDA.get().defaultBlockState(), 2);
        }
        var mensageiro = ModEntities.BONECO_MENSAGEIRO.get().spawn(level, ultimo, MobSpawnType.MOB_SUMMONED);
        if (mensageiro != null) mensageiro.setPersistenceRequired();
    }

    private Gatilho() {}
}
