package br.oavesso.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Item simples com uma linha de explicação. */
public class ItemComDica extends Item {
    public ItemComDica(Properties p) {
        super(p);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> linhas, TooltipFlag flag) {
        linhas.add(Component.translatable(getDescriptionId() + ".dica").withStyle(ChatFormatting.GRAY));
    }
}
