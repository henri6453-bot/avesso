package br.oavesso.registro;

import br.oavesso.OAvesso;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModArmor {
    public static final DeferredRegister<ArmorMaterial> MATERIAIS = DeferredRegister.create(Registries.ARMOR_MATERIAL, OAvesso.ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> RETALHOS = material("retalhos", 2, 5, 4, 2, 0);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NOVELO = material("novelo", 2, 6, 5, 2, 0);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BOTOES = material("botoes", 3, 7, 5, 2, 0);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ENCHIMENTO = material("enchimento", 3, 7, 5, 3, 0);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DEDAL = material("dedal_de_ferro", 3, 8, 6, 3, 2);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> COSTUREIRA = material("costureira", 3, 8, 6, 3, 3);

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> material(String nome, int capacete, int peitoral, int calca, int botas, float dureza) {
        return MATERIAIS.register(nome, () -> new ArmorMaterial(
                Map.of(ArmorItem.Type.HELMET, capacete, ArmorItem.Type.CHESTPLATE, peitoral,
                        ArmorItem.Type.LEGGINGS, calca, ArmorItem.Type.BOOTS, botas),
                12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.STRING),
                List.of(new ArmorMaterial.Layer(OAvesso.rl(nome))), dureza, 0.0F));
    }

    private ModArmor() {}
}
