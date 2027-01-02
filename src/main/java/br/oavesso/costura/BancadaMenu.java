package br.oavesso.costura;

import br.oavesso.mundo.Conquistas;
import br.oavesso.registro.ModBlocks;
import br.oavesso.registro.ModRecipes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BancadaMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess acesso;
    private final Player jogador;
    private final CraftingContainer grade = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer saida = new ResultContainer();

    public BancadaMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public BancadaMenu(int id, Inventory inv, ContainerLevelAccess acesso) {
        super(ModRecipes.BANCADA_MENU.get(), id);
        this.acesso = acesso;
        this.jogador = inv.player;
        addSlot(new Slot(saida, 0, 124, 35) {
            @Override
            public boolean mayPlace(ItemStack s) {
                return false;
            }

            @Override
            public void onTake(Player p, ItemStack feito) {
                consumir(p);
                super.onTake(p, feito);
            }
        });
        for (int l = 0; l < 3; l++)
            for (int c = 0; c < 3; c++) addSlot(new Slot(grade, c + l * 3, 30 + c * 18, 17 + l * 18));
        for (int l = 0; l < 3; l++)
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 84 + l * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
    }

    @Override
    public void slotsChanged(Container c) {
        acesso.execute((level, pos) -> atualizar(level));
    }

    private void atualizar(Level level) {
        if (level.isClientSide) return;
        var entrada = grade.asCraftInput();
        ItemStack feito = level.getRecipeManager().getRecipeFor(ModRecipes.COSTURA.get(), entrada, level)
                .map(r -> r.value().assemble(entrada, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        saida.setItem(0, feito);
        broadcastChanges();
    }

    private void consumir(Player p) {
        for (int i = 0; i < grade.getContainerSize(); i++) {
            ItemStack s = grade.getItem(i);
            if (s.isEmpty()) continue;
            ItemStack resto = s.getCraftingRemainingItem();
            grade.removeItem(i, 1);
            if (!resto.isEmpty()) {
                if (grade.getItem(i).isEmpty()) grade.setItem(i, resto);
                else if (!p.getInventory().add(resto)) p.drop(resto, false);
            }
        }
        if (p instanceof ServerPlayer sp) {
            Conquistas.dar(sp, "historia/costureiro");
            sp.playNotifySound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.BLOCKS, 0.8F, 1.4F);
        }
    }

    @Override
    public boolean stillValid(Player p) {
        return stillValid(acesso, p, ModBlocks.BANCADA_DE_COSTURA.get());
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        acesso.execute((level, pos) -> clearContainer(p, grade));
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack s, Slot slot) {
        return slot.container != saida && super.canTakeItemForPickAll(s, slot);
    }

    @Override
    public ItemStack quickMoveStack(Player p, int indice) {
        ItemStack copia = ItemStack.EMPTY;
        Slot slot = slots.get(indice);
        if (!slot.hasItem()) return copia;
        ItemStack s = slot.getItem();
        copia = s.copy();
        if (indice == 0) {
            if (!moveItemStackTo(s, 10, 46, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(s, copia);
        } else if (indice >= 10) {
            if (!moveItemStackTo(s, 1, 10, false)) {
                if (indice < 37) {
                    if (!moveItemStackTo(s, 37, 46, false)) return ItemStack.EMPTY;
                } else if (!moveItemStackTo(s, 10, 37, false)) {
                    return ItemStack.EMPTY;
                }
            }
        } else if (!moveItemStackTo(s, 10, 46, false)) {
            return ItemStack.EMPTY;
        }
        if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (s.getCount() == copia.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, s);
        if (indice == 0) p.drop(s, false);
        return copia;
    }
}
