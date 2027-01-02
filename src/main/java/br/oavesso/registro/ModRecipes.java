package br.oavesso.registro;

import br.oavesso.OAvesso;
import br.oavesso.costura.BancadaMenu;
import br.oavesso.costura.CosturaRecipe;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TIPOS = DeferredRegister.create(Registries.RECIPE_TYPE, OAvesso.ID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZADORES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, OAvesso.ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, OAvesso.ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<CosturaRecipe>> COSTURA =
            TIPOS.register("costura", () -> RecipeType.simple(OAvesso.rl("costura")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CosturaRecipe>> COSTURA_SERIALIZADOR =
            SERIALIZADORES.register("costura", () -> new RecipeSerializer<CosturaRecipe>() {
                private final MapCodec<CosturaRecipe> codec = ShapedRecipe.Serializer.CODEC.xmap(CosturaRecipe::new, CosturaRecipe::base);
                private final StreamCodec<RegistryFriendlyByteBuf, CosturaRecipe> rede =
                        ShapedRecipe.Serializer.STREAM_CODEC.map(CosturaRecipe::new, CosturaRecipe::base);

                @Override
                public MapCodec<CosturaRecipe> codec() {
                    return codec;
                }

                @Override
                public StreamCodec<RegistryFriendlyByteBuf, CosturaRecipe> streamCodec() {
                    return rede;
                }
            });

    public static final DeferredHolder<MenuType<?>, MenuType<BancadaMenu>> BANCADA_MENU =
            MENUS.register("bancada", () -> new MenuType<>(BancadaMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private ModRecipes() {}
}
