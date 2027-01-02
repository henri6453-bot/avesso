package br.oavesso;

import br.oavesso.registro.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(OAvesso.ID)
public class OAvesso {
    public static final String ID = "oavesso";

    public OAvesso(IEventBus bus) {
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModArmor.MATERIAIS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModTabs.TABS.register(bus);
        ModRecipes.TIPOS.register(bus);
        ModRecipes.SERIALIZADORES.register(bus);
        ModRecipes.MENUS.register(bus);
        bus.addListener(ModEntities::atributos);
        bus.addListener(ModEntities::nascimentos);
    }

    public static ResourceLocation rl(String caminho) {
        return ResourceLocation.fromNamespaceAndPath(ID, caminho);
    }
}
