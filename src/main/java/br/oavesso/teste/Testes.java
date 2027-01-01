package br.oavesso.teste;

import br.oavesso.OAvesso;
import br.oavesso.mundo.Vila;
import br.oavesso.registro.ModBlocks;
import br.oavesso.registro.ModEntities;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;

@GameTestHolder(OAvesso.ID)
@PrefixGameTestTemplate(false)
public class Testes {
    private static final Logger LOG = LogUtils.getLogger();

    @GameTest(template = "vazio", timeoutTicks = 600)
    public static void carregamento(GameTestHelper h) {
        var level = h.getLevel();
        var server = level.getServer();
        List<String> falhas = new ArrayList<>();
        for (String n : new String[] {"historia/agulha", "historia/alfaiate", "historia/amigo", "historia/asas", "historia/atirador", "historia/costureira", "historia/do_outro_lado", "historia/encolhido", "historia/espada", "historia/ferro", "historia/gancho", "historia/manequim", "historia/marionete", "historia/martelo", "historia/memoria", "historia/miado", "historia/noite", "historia/palhaco", "historia/rainha", "historia/raiz", "historia/retalhos", "historia/retorno", "historia/soldado", "historia/traca", "historia/tres_fios", "historia/um_fio_solto", "historia/urso", "historia/urso_mae"}) {
            if (server.getAdvancements().get(OAvesso.rl(n)) == null) falhas.add("conquista " + n);
        }
        for (String n : new String[] {"agulha_enferrujada", "agulha_espada", "alfinete", "arco_de_alfinetes", "botao_de_retorno", "botas_retalhos", "calca_retalhos", "capacete_retalhos", "carretel_gancho", "casulo_pulsante", "chicote_de_linha", "estilingue_de_botoes", "ioio_de_carretel", "lampiao_de_retalhos", "peitoral_retalhos", "retalho_ambar", "retalho_creme"}) {
            if (server.getRecipeManager().byKey(OAvesso.rl(n)).isEmpty()) falhas.add("receita " + n);
        }
        for (String n : new String[] {"blocks/abajur", "blocks/agulha_gigante", "blocks/alfinete_cravado", "blocks/algodao", "blocks/almofada_de_alfinetes", "blocks/bancada_de_costura", "blocks/bau_de_brinquedos", "blocks/bloco_costurado", "blocks/botao_enigma_amarelo", "blocks/botao_enigma_azul", "blocks/botao_enigma_verde", "blocks/botao_enigma_vermelho", "blocks/botao_gigante", "blocks/botoes_compactados", "blocks/botoes_soltos", "blocks/buraco_de_agulha", "blocks/caixa_surpresa", "blocks/carretel_vermelho", "blocks/casulo_de_seda", "blocks/corda_de_seda", "blocks/costura_cruz", "blocks/costura_reta", "blocks/costura_zigue_zague", "blocks/enchimento", "blocks/enchimento_encharcado", "blocks/espelho_de_pe", "blocks/feltro_musgo", "blocks/fio_de_alarme", "blocks/fio_invisivel", "blocks/fio_luminoso", "blocks/fio_na_cama", "blocks/fio_solto", "blocks/folhagem_de_linha", "blocks/fungo_de_alfinete", "blocks/gaveta_de_botoes", "blocks/janela_acesa", "blocks/la_magica", "blocks/lama_de_pano", "blocks/lanterna_de_dedal", "blocks/lanterna_de_dedal_apagada", "blocks/lapide_de_tecido", "blocks/linha_no_chao", "blocks/linha_pendente", "blocks/manivela_de_caixinha", "blocks/maquina_de_costura", "blocks/mar_de_botoes", "blocks/no_de_ancoragem", "blocks/ponta_de_agulha", "blocks/ponto_marcado", "blocks/rasgo_no_chao", "blocks/remendo_ambar", "blocks/remendo_azul", "blocks/remendo_verde", "blocks/retalho_ambar", "blocks/retalho_creme", "blocks/sino_de_alarme", "blocks/tabua_de_costura", "blocks/teia_de_linha", "blocks/tijolo_de_dedal", "blocks/tronco_de_novelo", "blocks/tufo_de_linha", "chests/vila", "entities/alfaiate_sem_rosto", "entities/costureira", "entities/manequim", "entities/marionete", "entities/palhaco_de_mola", "entities/rainha_das_tracas", "entities/soldado_de_chumbo", "entities/traca", "entities/ursinho", "entities/urso_descosturado", "entities/urso_mae"}) {
            ResourceKey<LootTable> k = ResourceKey.create(Registries.LOOT_TABLE, OAvesso.rl(n));
            if (server.reloadableRegistries().getLootTable(k) == LootTable.EMPTY) falhas.add("saque " + n);
        }
        if (!level.registryAccess().registryOrThrow(Registries.BIOME).containsKey(OAvesso.rl("campos_de_retalho"))) falhas.add("bioma");
        try {
            var json = JsonParser.parseReader(new InputStreamReader(
                    Testes.class.getResourceAsStream("/data/oavesso/dimension/avesso.json"), StandardCharsets.UTF_8));
            LevelStem.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, level.registryAccess()), json).getOrThrow();
        } catch (Exception e) {
            falhas.add("dimensao: " + e);
        }

        // todos os blocos colocados no mundo
        int i = 0;
        for (var bloco : ModBlocks.BLOCKS.getEntries()) {
            BlockPos p = h.absolutePos(new BlockPos(i % 7, 5, i / 7));
            level.setBlock(p, bloco.get().defaultBlockState(), 2);
            i++;
        }
        // a vila inteira
        try {
            Vila.garantir(level);
        } catch (Exception e) {
            LOG.error("TESTE vila", e);
            falhas.add("vila: " + e);
        }
        // terreno do Avesso de verdade, se o servidor de testes tiver a dimensao
        var avesso = server.getLevel(br.oavesso.mundo.Viagem.AVESSO);
        LOG.info("TESTE-DIMENSAO presente: {}", avesso != null);
        if (avesso != null) {
            try {
                java.util.Map<String, Integer> blocos = new java.util.TreeMap<>();
                for (int cx = -6; cx <= 6; cx++) {
                    for (int cz = -6; cz <= 6; cz++) {
                        avesso.getChunk(cx, cz);
                        for (int dx = 0; dx < 16; dx++) {
                            for (int dz = 0; dz < 16; dz++) {
                                int x = cx * 16 + dx, z = cz * 16 + dz;
                                int y = avesso.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                                var nome = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(avesso.getBlockState(new BlockPos(x, y - 1, z)).getBlock());
                                blocos.merge(nome.toString(), 1, Integer::sum);
                            }
                        }
                    }
                }
                LOG.info("TESTE-TERRENO: {}", blocos);
                LOG.info("TESTE-VILA em: {}", Vila.garantir(avesso));
            } catch (Exception e) {
                LOG.error("TESTE terreno", e);
                falhas.add("terreno: " + e);
            }
        }
        // todas as criaturas, deixadas ativas por alguns segundos
        for (var tipo : ModEntities.ENTITIES.getEntries()) {
            if (tipo == ModEntities.BOTAO_PROJETIL) continue;
            try {
                Entity e = tipo.get().spawn(level, h.absolutePos(new BlockPos(3, 2, 3)), MobSpawnType.COMMAND);
                if (e == null) falhas.add("nao nasceu " + tipo.getId());
            } catch (Exception ex) {
                LOG.error("TESTE criatura " + tipo.getId(), ex);
                falhas.add("criatura " + tipo.getId() + ": " + ex);
            }
        }
        h.runAfterDelay(200, () -> {
            LOG.info("TESTE-FALHAS: {}", falhas);
            if (falhas.isEmpty()) h.succeed();
            else h.fail(falhas.size() + " falhas: " + falhas);
        });
    }
}
