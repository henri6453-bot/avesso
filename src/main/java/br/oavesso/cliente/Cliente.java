package br.oavesso.cliente;

import br.oavesso.OAvesso;
import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@EventBusSubscriber(modid = OAvesso.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class Cliente {
    @SubscribeEvent
    public static void renderizadores(EntityRenderersEvent.RegisterRenderers e) {
        geo(e, ModEntities.REMENDADO.get(), "remendado");
        geo(e, ModEntities.VAGA_BOTAO.get(), "vaga_botao");
        geo(e, ModEntities.CAVALO_DE_PAU.get(), "cavalo_de_pau");
        geo(e, ModEntities.GATO_DE_MEIA.get(), "gato_de_meia");
        geo(e, ModEntities.BONECO_MENSAGEIRO.get(), "boneco_mensageiro");
        geo(e, ModEntities.BONECO_DE_MEMORIA.get(), "boneco_de_memoria");
        geo(e, ModEntities.TRACA.get(), "traca");
        geo(e, ModEntities.URSO_DESCOSTURADO.get(), "urso_descosturado");
        geo(e, ModEntities.SOLDADO_DE_CHUMBO.get(), "soldado_de_chumbo");
        geo(e, ModEntities.MARIONETE.get(), "marionete");
        geo(e, ModEntities.MANEQUIM.get(), "manequim");
        geo(e, ModEntities.ALFAIATE_SEM_ROSTO.get(), "alfaiate_sem_rosto");
        geo(e, ModEntities.URSINHO.get(), "ursinho");
        geo(e, ModEntities.RAINHA_DAS_TRACAS.get(), "rainha_das_tracas");
        geo(e, ModEntities.PALHACO_DE_MOLA.get(), "palhaco_de_mola");
        geo(e, ModEntities.URSO_MAE.get(), "urso_mae");
        geo(e, ModEntities.COSTUREIRA.get(), "costureira");
        e.registerEntityRenderer(ModEntities.BOTAO_PROJETIL.get(), ThrownItemRenderer::new);
    }

    private static <T extends Entity & GeoEntity> void geo(EntityRenderersEvent.RegisterRenderers e, EntityType<T> tipo, String nome) {
        e.registerEntityRenderer(tipo, ctx -> new GeoEntityRenderer<T>(ctx, new DefaultedEntityGeoModel<T>(OAvesso.rl(nome), true)));
    }

    @SubscribeEvent
    public static void preparar(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            ItemProperties.register(ModItems.ARCO_DE_ALFINETES.get(), ResourceLocation.withDefaultNamespace("pull"),
                    (stack, level, quem, semente) -> quem == null || quem.getUseItem() != stack
                            ? 0.0F : (stack.getUseDuration(quem) - quem.getUseItemRemainingTicks()) / 20.0F);
            ItemProperties.register(ModItems.ARCO_DE_ALFINETES.get(), ResourceLocation.withDefaultNamespace("pulling"),
                    (stack, level, quem, semente) -> quem != null && quem.isUsingItem() && quem.getUseItem() == stack ? 1.0F : 0.0F);
        });
    }

    private Cliente() {}
}
