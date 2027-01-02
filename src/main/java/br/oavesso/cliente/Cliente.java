package br.oavesso.cliente;

import br.oavesso.OAvesso;
import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import br.oavesso.registro.ModRecipes;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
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
        e.registerEntityRenderer(ModEntities.ALFINETE_PROJETIL.get(), AlfineteRenderer::new);
        e.registerEntityRenderer(ModEntities.LINHADA.get(), LinhadaRenderer::new);
    }

    private static <T extends Entity & GeoEntity> void geo(EntityRenderersEvent.RegisterRenderers e, EntityType<T> tipo, String nome) {
        e.registerEntityRenderer(tipo, ctx -> new GeoEntityRenderer<T>(ctx, new DefaultedEntityGeoModel<T>(OAvesso.rl(nome), true)));
    }

    @SubscribeEvent
    public static void telas(RegisterMenuScreensEvent e) {
        e.register(ModRecipes.BANCADA_MENU.get(), BancadaScreen::new);
    }

    @SubscribeEvent
    public static void preparar(FMLClientSetupEvent e) {
        e.enqueueWork(() -> {
            puxada(ModItems.ARCO_DE_ALFINETES.get());
            puxada(ModItems.ESTILINGUE_DE_BOTOES.get());
            fora(ModItems.IOIO_DE_CARRETEL.get());
            fora(ModItems.CARRETEL_GANCHO.get());
            fora(ModItems.CHICOTE_DE_LINHA.get());
        });
    }

    private static void puxada(Item arma) {
        ItemProperties.register(arma, ResourceLocation.withDefaultNamespace("pull"),
                (stack, level, quem, semente) -> quem == null || quem.getUseItem() != stack
                        ? 0.0F : (stack.getUseDuration(quem) - quem.getUseItemRemainingTicks()) / 20.0F);
        ItemProperties.register(arma, ResourceLocation.withDefaultNamespace("pulling"),
                (stack, level, quem, semente) -> quem != null && quem.isUsingItem() && quem.getUseItem() == stack ? 1.0F : 0.0F);
    }

    /** Enquanto a ponta está lançada, o item aparece sem ela. */
    private static void fora(Item item) {
        ItemProperties.register(item, OAvesso.rl("fora"),
                (stack, level, quem, semente) -> quem instanceof Player p && p.getCooldowns().isOnCooldown(item) ? 1.0F : 0.0F);
    }

    private Cliente() {}
}
