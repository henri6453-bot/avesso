package br.oavesso.cliente;

import br.oavesso.OAvesso;
import br.oavesso.costura.BancadaMenu;
import br.oavesso.costura.CosturaRecipe;
import br.oavesso.registro.ModRecipes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Tela da bancada, com o livro de moldes ao lado (passe o mouse para ver o desenho). */
public class BancadaScreen extends AbstractContainerScreen<BancadaMenu> {
    private static final ResourceLocation FUNDO = OAvesso.rl("textures/gui/bancada_de_costura.png");
    private static final int COLUNAS = 5;
    private static final int LINHAS = 6;
    private final List<CosturaRecipe> moldes = new ArrayList<>();
    private int pagina;

    public BancadaScreen(BancadaMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
    }

    @Override
    protected void init() {
        super.init();
        if (leftPos < 100) leftPos = Math.min(width - imageWidth, 100);
        moldes.clear();
        if (minecraft != null && minecraft.level != null) {
            for (RecipeHolder<CosturaRecipe> r : minecraft.level.getRecipeManager().getAllRecipesFor(ModRecipes.COSTURA.get())) {
                moldes.add(r.value());
            }
            moldes.sort(Comparator.comparing(r -> r.getResultItem(minecraft.level.registryAccess()).getDescriptionId()));
        }
    }

    private int paginas() {
        return Math.max(1, (moldes.size() + COLUNAS * LINHAS - 1) / (COLUNAS * LINHAS));
    }

    private int painelX() {
        return leftPos - 98;
    }

    @Override
    protected void renderBg(GuiGraphics g, float parcial, int mx, int my) {
        g.blit(FUNDO, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int x = painelX();
        g.fill(x, topPos, x + 96, topPos + imageHeight, 0xFF7A2A38);
        g.fill(x + 3, topPos + 3, x + 93, topPos + imageHeight - 3, 0xFFE2D4B8);
        g.drawString(font, "Moldes " + (pagina + 1) + "/" + paginas(), x + 8, topPos + 7, 0x4A1820, false);
        g.drawString(font, "<", x + 10, topPos + imageHeight - 14, 0x4A1820, false);
        g.drawString(font, ">", x + 80, topPos + imageHeight - 14, 0x4A1820, false);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float parcial) {
        super.render(g, mx, my, parcial);
        if (minecraft == null || minecraft.level == null) return;
        CosturaRecipe sob = null;
        for (int i = 0; i < COLUNAS * LINHAS; i++) {
            int n = pagina * COLUNAS * LINHAS + i;
            if (n >= moldes.size()) break;
            int x = painelX() + 4 + (i % COLUNAS) * 18;
            int y = topPos + 20 + (i / COLUNAS) * 20;
            ItemStack feito = moldes.get(n).getResultItem(minecraft.level.registryAccess());
            g.renderItem(feito, x, y);
            if (mx >= x && mx < x + 16 && my >= y && my < y + 16) sob = moldes.get(n);
        }
        if (sob != null) desenho(g, sob, mx, my);
        else renderTooltip(g, mx, my);
    }

    /** Quadro 3x3 mostrando como montar a receita. */
    private void desenho(GuiGraphics g, CosturaRecipe r, int mx, int my) {
        ItemStack feito = r.getResultItem(minecraft.level.registryAccess());
        Component nome = feito.getHoverName();
        int largura = Math.max(62, font.width(nome) + 8);
        int x = Math.min(mx + 10, width - largura - 2);
        int y = Math.min(my + 6, height - 76);
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        g.fill(x, y, x + largura, y + 74, 0xF0281420);
        g.drawString(font, nome, x + 4, y + 4, 0xF2E6C8, false);
        int w = r.base().getWidth();
        int h = r.base().getHeight();
        for (int l = 0; l < 3; l++) {
            for (int c = 0; c < 3; c++) {
                int sx = x + 4 + c * 18;
                int sy = y + 16 + l * 18;
                g.fill(sx, sy, sx + 16, sy + 16, 0x60F2E6C8);
                if (c < w && l < h) {
                    Ingredient ing = r.getIngredients().get(c + l * w);
                    ItemStack[] opcoes = ing.getItems();
                    if (opcoes.length > 0) {
                        ItemStack s = opcoes[(int) (System.currentTimeMillis() / 1200 % opcoes.length)];
                        g.renderItem(s, sx, sy);
                    }
                }
            }
        }
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int botao) {
        int y = topPos + imageHeight - 18;
        if (my >= y && my <= y + 16) {
            if (mx >= painelX() + 4 && mx <= painelX() + 26) {
                pagina = (pagina + paginas() - 1) % paginas();
                return true;
            }
            if (mx >= painelX() + 70 && mx <= painelX() + 92) {
                pagina = (pagina + 1) % paginas();
                return true;
            }
        }
        return super.mouseClicked(mx, my, botao);
    }

    @Override
    protected boolean hasClickedOutside(double mx, double my, int x, int y, int botao) {
        boolean noPainel = mx >= painelX() && mx < painelX() + 96 && my >= topPos && my < topPos + imageHeight;
        return !noPainel && super.hasClickedOutside(mx, my, x, y, botao);
    }
}
