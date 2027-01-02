package br.oavesso.cliente;

import br.oavesso.OAvesso;
import br.oavesso.entidade.AlfineteProjetil;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class AlfineteRenderer extends ArrowRenderer<AlfineteProjetil> {
    public AlfineteRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(AlfineteProjetil e) {
        return OAvesso.rl("textures/entity/alfinete_projetil_flecha.png");
    }
}
