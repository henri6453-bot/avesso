package br.oavesso.registro;

import br.oavesso.OAvesso;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OAvesso.ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> AVESSO = TABS.register("avesso", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.oavesso"))
            .icon(() -> new ItemStack(ModItems.AGULHA_ENFERRUJADA.get()))
            .displayItems((parametros, saida) -> ModItems.ITEMS.getEntries().forEach(i -> {
                if (!i.getId().getPath().startsWith("ponta_i") && !i.getId().getPath().startsWith("ponta_g") && !i.getId().getPath().startsWith("ponta_c")) {
                    saida.accept(i.get());
                }
            }))
            .build());

    private ModTabs() {}
}
