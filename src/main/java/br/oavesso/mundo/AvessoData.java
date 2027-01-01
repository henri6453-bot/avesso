package br.oavesso.mundo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Guarda onde a vila foi construída. */
public class AvessoData extends SavedData {
    public boolean temVila;
    public BlockPos vila = BlockPos.ZERO;

    public static AvessoData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(AvessoData::new, AvessoData::carregar), "oavesso");
    }

    private static AvessoData carregar(CompoundTag tag, HolderLookup.Provider registros) {
        AvessoData d = new AvessoData();
        d.temVila = tag.getBoolean("temVila");
        d.vila = new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z"));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registros) {
        tag.putBoolean("temVila", temVila);
        tag.putInt("x", vila.getX());
        tag.putInt("y", vila.getY());
        tag.putInt("z", vila.getZ());
        return tag;
    }
}
