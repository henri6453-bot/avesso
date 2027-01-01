package br.oavesso.mundo;

import br.oavesso.OAvesso;
import br.oavesso.registro.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class Viagem {
    public static final ResourceKey<Level> AVESSO = ResourceKey.create(Registries.DIMENSION, OAvesso.rl("avesso"));

    public static boolean noAvesso(Level level) {
        return level.dimension() == AVESSO;
    }

    public static void atravessar(ServerPlayer j) {
        if (noAvesso(j.level())) voltar(j);
        else if (j.level().dimension() == Level.OVERWORLD) entrar(j);
    }

    /** Dados do jogador que continuam depois da morte. */
    public static CompoundTag dados(ServerPlayer j) {
        CompoundTag raiz = j.getPersistentData();
        if (!raiz.contains(Player.PERSISTED_NBT_TAG)) raiz.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return raiz.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static void entrar(ServerPlayer j) {
        ServerLevel avesso = j.server.getLevel(AVESSO);
        if (avesso == null) {
            j.sendSystemMessage(Component.literal("A dimensão do Avesso não foi carregada."));
            return;
        }
        // fecha a costura temporária para não voltar a puxar o jogador
        ServerLevel origem = j.serverLevel();
        for (BlockPos p : BlockPos.betweenClosed(j.blockPosition().offset(-1, -1, -1), j.blockPosition().offset(1, 2, 1))) {
            if (origem.getBlockState(p).is(ModBlocks.COSTURA_PORTAL.get())) origem.removeBlock(p, false);
        }
        CompoundTag d = dados(j);
        d.putDouble("avesso_x", j.getX());
        d.putDouble("avesso_y", j.getY());
        d.putDouble("avesso_z", j.getZ());

        BlockPos vila = Vila.garantir(avesso);
        j.setPortalCooldown(100);
        j.teleportTo(avesso, vila.getX() + 0.5, vila.getY(), vila.getZ() + 0.5, 0.0F, 0.0F);
        j.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
        j.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("titulo.oavesso.chegada")));
    }

    public static void voltar(ServerPlayer j) {
        ServerLevel mundo = j.server.overworld();
        CompoundTag d = dados(j);
        double x, y, z;
        if (d.contains("avesso_x")) {
            x = d.getDouble("avesso_x");
            y = d.getDouble("avesso_y");
            z = d.getDouble("avesso_z");
        } else {
            BlockPos p = mundo.getSharedSpawnPos();
            x = p.getX() + 0.5;
            y = p.getY();
            z = p.getZ() + 0.5;
        }
        j.setPortalCooldown(100);
        j.teleportTo(mundo, x, y, z, j.getYRot(), j.getXRot());
    }

    private Viagem() {}
}
