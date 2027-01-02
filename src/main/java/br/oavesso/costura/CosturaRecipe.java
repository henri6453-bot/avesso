package br.oavesso.costura;

import br.oavesso.registro.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/** Receita com formato que só vale na Bancada de Costura. */
public record CosturaRecipe(ShapedRecipe base) implements Recipe<CraftingInput> {
    @Override
    public boolean matches(CraftingInput entrada, Level level) {
        return base.matches(entrada, level);
    }

    @Override
    public ItemStack assemble(CraftingInput entrada, HolderLookup.Provider registros) {
        return base.assemble(entrada, registros);
    }

    @Override
    public boolean canCraftInDimensions(int largura, int altura) {
        return base.canCraftInDimensions(largura, altura);
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registros) {
        return base.getResultItem(registros);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return base.getIngredients();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COSTURA_SERIALIZADOR.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.COSTURA.get();
    }
}
