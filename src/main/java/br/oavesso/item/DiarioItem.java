package br.oavesso.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class DiarioItem {
    public static boolean ler(ServerLevel level, ServerPlayer j, ItemStack s) {
        j.sendSystemMessage(Component.translatable("item.oavesso.diario_da_costureira").withStyle(ChatFormatting.GOLD));
        for (int i = 1; i <= 4; i++) {
            j.sendSystemMessage(Component.translatable("diario.oavesso.pagina" + i).withStyle(ChatFormatting.GRAY));
        }
        return true;
    }

    private DiarioItem() {}
}
