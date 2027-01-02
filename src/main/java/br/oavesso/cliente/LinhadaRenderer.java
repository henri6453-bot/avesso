package br.oavesso.cliente;

import br.oavesso.entidade.Linhada;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/** Desenha a ponta girando e o fio até o jogador. */
public class LinhadaRenderer extends EntityRenderer<Linhada> {
    private final ItemRenderer itens;

    public LinhadaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.itens = ctx.getItemRenderer();
    }

    @Override
    public boolean shouldRender(Linhada e, Frustum f, double x, double y, double z) {
        return true;
    }

    @Override
    public void render(Linhada e, float giro, float parcial, PoseStack ps, MultiBufferSource buffers, int luz) {
        if (!(e.getOwner() instanceof Player dono)) return;
        float idade = e.tickCount + parcial;
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-dono.getViewYRot(parcial)));
        if (e.modo() == Linhada.IOIO) ps.mulPose(Axis.XP.rotationDegrees(idade * 55));
        ps.scale(1.6F, 1.6F, 1.6F);
        itens.renderStatic(e.getItem(), ItemDisplayContext.NONE, luz, OverlayTexture.NO_OVERLAY, ps, buffers, e.level(), e.getId());
        ps.popPose();

        Vec3 d = dono.getRopeHoldPosition(parcial).subtract(e.getPosition(parcial));
        VertexConsumer linha = buffers.getBuffer(RenderType.lineStrip());
        PoseStack.Pose pose = ps.last();
        Vec3 n = d.normalize();
        for (int i = 0; i <= 24; i++) {
            float t = i / 24.0F;
            float onda = e.modo() == Linhada.CHICOTE ? (float) (Math.sin(t * Math.PI * 3 + idade) * 0.35 * (1 - t) * t * 4) : 0;
            linha.addVertex(pose, (float) d.x * t, (float) d.y * t + onda, (float) d.z * t)
                    .setColor(196, 44, 60, 255)
                    .setNormal(pose, (float) n.x, (float) n.y, (float) n.z);
        }
        super.render(e, giro, parcial, ps, buffers, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(Linhada e) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
