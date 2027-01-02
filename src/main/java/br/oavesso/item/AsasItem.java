package br.oavesso.item;

import br.oavesso.registro.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Olhe para cima e pule: as asas lançam você para o alto. Depois aperte pulo para planar. */
public class AsasItem extends ElytraItem {
    public AsasItem(Properties p) {
        super(p);
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack conserto) {
        return conserto.is(ModItems.RETALHO.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
    }
}
