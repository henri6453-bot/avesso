package br.oavesso.entidade;

import br.oavesso.mundo.Conquistas;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Guarda os itens de quem morreu no Avesso. */
public class BonecoDeMemoria extends CriaturaBase {
    private final List<ItemStack> itens = new ArrayList<>();

    public BonecoDeMemoria(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
        setInvulnerable(true);
    }

    public void guardar(ItemStack stack) {
        itens.add(stack);
    }

    @Override
    protected InteractionResult mobInteract(Player jogador, InteractionHand mao) {
        if (jogador instanceof ServerPlayer sp) {
            for (ItemStack s : itens) spawnAtLocation(s);
            itens.clear();
            Conquistas.dar(sp, "historia/memoria");
            discard();
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        ListTag lista = new ListTag();
        for (ItemStack s : itens) {
            if (!s.isEmpty()) lista.add(s.save(registryAccess()));
        }
        tag.put("Guardados", lista);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        itens.clear();
        ListTag lista = tag.getList("Guardados", Tag.TAG_COMPOUND);
        for (int i = 0; i < lista.size(); i++) {
            itens.add(ItemStack.parseOptional(registryAccess(), lista.getCompound(i)));
        }
    }
}
