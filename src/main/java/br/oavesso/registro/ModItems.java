package br.oavesso.registro;

import br.oavesso.OAvesso;
import br.oavesso.entidade.Linhada;
import br.oavesso.item.*;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(OAvesso.ID);

    public static final DeferredItem<Item> AGULHA_ENFERRUJADA = ITEMS.register("agulha_enferrujada", () -> new AgulhaEnferrujadaItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> AGULHA_ESPADA = ITEMS.register("agulha_espada", () -> new AgulhaEspadaItem(Tiers.IRON, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.2F))));
    public static final DeferredItem<Item> MARTELO_DE_DEDAL = ITEMS.register("martelo_de_dedal", () -> new MarteloItem(Tiers.IRON, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, 8, -3.2F))));
    public static final DeferredItem<Item> CHICOTE_DE_LINHA = ITEMS.register("chicote_de_linha", () -> new ChicoteItem(Tiers.IRON, new Item.Properties().attributes(alcance(SwordItem.createAttributes(Tiers.IRON, 2, -2.8F)))));
    public static final DeferredItem<Item> TESOURA_DO_DESTINO = ITEMS.register("tesoura_do_destino", () -> new TesouraItem(Tiers.NETHERITE, new Item.Properties().attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -2.4F))));
    public static final DeferredItem<Item> ARCO_DE_ALFINETES = ITEMS.register("arco_de_alfinetes", () -> new ArmaDeMunicaoItem(new Item.Properties().durability(465), true));
    public static final DeferredItem<Item> ESTILINGUE_DE_BOTOES = ITEMS.register("estilingue_de_botoes", () -> new ArmaDeMunicaoItem(new Item.Properties().durability(384), false));
    public static final DeferredItem<Item> IOIO_DE_CARRETEL = ITEMS.register("ioio_de_carretel", () -> new LancavelItem(new Item.Properties().durability(250), Linhada.IOIO));
    public static final DeferredItem<Item> CAJADO_DE_CAIXINHA = ITEMS.register("cajado_de_caixinha", () -> new HabilidadeItem(new Item.Properties().stacksTo(1), 240, Habilidades::cajado));
    public static final DeferredItem<Item> CARRETEL_GANCHO = ITEMS.register("carretel_gancho", () -> new LancavelItem(new Item.Properties().durability(300), Linhada.GANCHO));
    public static final DeferredItem<Item> LINHA_DE_SEDA = ITEMS.register("linha_de_seda", () -> new LinhaSedaItem(new Item.Properties().durability(128)));
    public static final DeferredItem<Item> LAMPIAO_DE_RETALHOS = ITEMS.register("lampiao_de_retalhos", () -> new HabilidadeItem(new Item.Properties().durability(64), 100, Habilidades::lampiao));
    public static final DeferredItem<Item> CASULO_PULSANTE = ITEMS.register("casulo_pulsante", () -> new HabilidadeItem(new Item.Properties().stacksTo(16), 40, Habilidades::casulo));
    public static final DeferredItem<Item> DIARIO_DA_COSTUREIRA = ITEMS.register("diario_da_costureira", () -> new HabilidadeItem(new Item.Properties().stacksTo(1), 20, DiarioItem::ler));
    public static final DeferredItem<Item> BOTAO_DE_RETORNO = ITEMS.register("botao_de_retorno", () -> new BotaoRetornoItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> DEDAL_ENCOLHEDOR = ITEMS.register("dedal_encolhedor", () -> new ItemComDica(new Item.Properties().stacksTo(1).attributes(encolher())));
    public static final DeferredItem<Item> BOTAS_DE_MOLA = ITEMS.register("botas_de_mola", () -> new ArmorItem(ModArmor.BOTOES, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(20))));
    public static final DeferredItem<Item> ASAS_DE_RETALHO = ITEMS.register("asas_de_retalho", () -> new AsasItem(new Item.Properties().durability(60)));
    public static final DeferredItem<Item> BOTAO_DA_VISAO = ITEMS.register("botao_da_visao", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> BOTAO_DO_SILENCIO = ITEMS.register("botao_do_silencio", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> BOTAO_DO_SALTO = ITEMS.register("botao_do_salto", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> BOTAO_RARO = ITEMS.register("botao_raro", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> FIO_MESTRE_TRACA = ITEMS.register("fio_mestre_traca", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> FIO_MESTRE_MOLA = ITEMS.register("fio_mestre_mola", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> FIO_MESTRE_URSO = ITEMS.register("fio_mestre_urso", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> ESPELHO_DE_BOLSO = ITEMS.register("espelho_de_bolso", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> BRINQUEDO_VELHO = ITEMS.register("brinquedo_velho", () -> new HabilidadeItem(new Item.Properties().stacksTo(16), 100, Habilidades::brinquedo));
    public static final DeferredItem<Item> ISCA_LUMINOSA = ITEMS.register("isca_luminosa", () -> new HabilidadeItem(new Item.Properties().stacksTo(16), 100, Habilidades::isca));
    public static final DeferredItem<Item> OLEO_DE_LAMPIAO = ITEMS.register("oleo_de_lampiao", () -> new HabilidadeItem(new Item.Properties().stacksTo(16), 10, Habilidades::oleo));
    public static final DeferredItem<Item> ALFINETE = ITEMS.register("alfinete", () -> new MunicaoItem(new Item.Properties(), true));
    public static final DeferredItem<Item> FIAPO = ITEMS.register("fiapo", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> MAPA_DOS_REMENDADOS = ITEMS.register("mapa_dos_remendados", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> CAPACETE_RETALHOS = ITEMS.register("capacete_retalhos", () -> new ArmorItem(ModArmor.RETALHOS, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(10))));
    public static final DeferredItem<Item> PEITORAL_RETALHOS = ITEMS.register("peitoral_retalhos", () -> new ArmorItem(ModArmor.RETALHOS, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(10))));
    public static final DeferredItem<Item> CALCA_RETALHOS = ITEMS.register("calca_retalhos", () -> new ArmorItem(ModArmor.RETALHOS, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(10))));
    public static final DeferredItem<Item> BOTAS_RETALHOS = ITEMS.register("botas_retalhos", () -> new ArmorItem(ModArmor.RETALHOS, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(10))));
    public static final DeferredItem<Item> CAPACETE_NOVELO = ITEMS.register("capacete_novelo", () -> new ArmorItem(ModArmor.NOVELO, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15))));
    public static final DeferredItem<Item> PEITORAL_NOVELO = ITEMS.register("peitoral_novelo", () -> new ArmorItem(ModArmor.NOVELO, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(15))));
    public static final DeferredItem<Item> CALCA_NOVELO = ITEMS.register("calca_novelo", () -> new ArmorItem(ModArmor.NOVELO, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(15))));
    public static final DeferredItem<Item> BOTAS_NOVELO = ITEMS.register("botas_novelo", () -> new ArmorItem(ModArmor.NOVELO, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15))));
    public static final DeferredItem<Item> CAPACETE_BOTOES = ITEMS.register("capacete_botoes", () -> new ArmorItem(ModArmor.BOTOES, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(20))));
    public static final DeferredItem<Item> PEITORAL_BOTOES = ITEMS.register("peitoral_botoes", () -> new ArmorItem(ModArmor.BOTOES, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(20))));
    public static final DeferredItem<Item> CALCA_BOTOES = ITEMS.register("calca_botoes", () -> new ArmorItem(ModArmor.BOTOES, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(20))));
    public static final DeferredItem<Item> BOTAS_BOTOES = ITEMS.register("botas_botoes", () -> new ArmorItem(ModArmor.BOTOES, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(20))));
    public static final DeferredItem<Item> CAPACETE_ENCHIMENTO = ITEMS.register("capacete_enchimento", () -> new ArmorItem(ModArmor.ENCHIMENTO, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(22))));
    public static final DeferredItem<Item> PEITORAL_ENCHIMENTO = ITEMS.register("peitoral_enchimento", () -> new ArmorItem(ModArmor.ENCHIMENTO, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(22))));
    public static final DeferredItem<Item> CALCA_ENCHIMENTO = ITEMS.register("calca_enchimento", () -> new ArmorItem(ModArmor.ENCHIMENTO, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(22))));
    public static final DeferredItem<Item> BOTAS_ENCHIMENTO = ITEMS.register("botas_enchimento", () -> new ArmorItem(ModArmor.ENCHIMENTO, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(22))));
    public static final DeferredItem<Item> CAPACETE_DEDAL_DE_FERRO = ITEMS.register("capacete_dedal_de_ferro", () -> new ArmorItem(ModArmor.DEDAL, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(33))));
    public static final DeferredItem<Item> PEITORAL_DEDAL_DE_FERRO = ITEMS.register("peitoral_dedal_de_ferro", () -> new ArmorItem(ModArmor.DEDAL, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(33))));
    public static final DeferredItem<Item> CALCA_DEDAL_DE_FERRO = ITEMS.register("calca_dedal_de_ferro", () -> new ArmorItem(ModArmor.DEDAL, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(33))));
    public static final DeferredItem<Item> BOTAS_DEDAL_DE_FERRO = ITEMS.register("botas_dedal_de_ferro", () -> new ArmorItem(ModArmor.DEDAL, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(33))));
    public static final DeferredItem<Item> CAPACETE_COSTUREIRA = ITEMS.register("capacete_costureira", () -> new ArmorItem(ModArmor.COSTUREIRA, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(37))));
    public static final DeferredItem<Item> PEITORAL_COSTUREIRA = ITEMS.register("peitoral_costureira", () -> new ArmorItem(ModArmor.COSTUREIRA, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(37))));
    public static final DeferredItem<Item> CALCA_COSTUREIRA = ITEMS.register("calca_costureira", () -> new ArmorItem(ModArmor.COSTUREIRA, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(37))));
    public static final DeferredItem<Item> BOTAS_COSTUREIRA = ITEMS.register("botas_costureira", () -> new ArmorItem(ModArmor.COSTUREIRA, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(37))));
    public static final DeferredItem<Item> OVO_REMENDADO = ITEMS.register("ovo_remendado", () -> new DeferredSpawnEggItem(ModEntities.REMENDADO, 0xe3c7a1, 0x5a1f38, new Item.Properties()));
    public static final DeferredItem<Item> OVO_VAGA_BOTAO = ITEMS.register("ovo_vaga_botao", () -> new DeferredSpawnEggItem(ModEntities.VAGA_BOTAO, 0xd99a3a, 0xf4f0ff, new Item.Properties()));
    public static final DeferredItem<Item> OVO_CAVALO_DE_PAU = ITEMS.register("ovo_cavalo_de_pau", () -> new DeferredSpawnEggItem(ModEntities.CAVALO_DE_PAU, 0x8a5a32, 0xa8323a, new Item.Properties()));
    public static final DeferredItem<Item> OVO_GATO_DE_MEIA = ITEMS.register("ovo_gato_de_meia", () -> new DeferredSpawnEggItem(ModEntities.GATO_DE_MEIA, 0x8d8782, 0x4a4644, new Item.Properties()));
    public static final DeferredItem<Item> OVO_BONECO_MENSAGEIRO = ITEMS.register("ovo_boneco_mensageiro", () -> new DeferredSpawnEggItem(ModEntities.BONECO_MENSAGEIRO, 0x3f5f8f, 0xe3c7a1, new Item.Properties()));
    public static final DeferredItem<Item> OVO_TRACA = ITEMS.register("ovo_traca", () -> new DeferredSpawnEggItem(ModEntities.TRACA, 0x8d8782, 0xff5a4a, new Item.Properties()));
    public static final DeferredItem<Item> OVO_URSO_DESCOSTURADO = ITEMS.register("ovo_urso_descosturado", () -> new DeferredSpawnEggItem(ModEntities.URSO_DESCOSTURADO, 0xa9794a, 0xece7da, new Item.Properties()));
    public static final DeferredItem<Item> OVO_SOLDADO_DE_CHUMBO = ITEMS.register("ovo_soldado_de_chumbo", () -> new DeferredSpawnEggItem(ModEntities.SOLDADO_DE_CHUMBO, 0xa8323a, 0x1c1a20, new Item.Properties()));
    public static final DeferredItem<Item> OVO_MARIONETE = ITEMS.register("ovo_marionete", () -> new DeferredSpawnEggItem(ModEntities.MARIONETE, 0x8a5a32, 0x6e1f2a, new Item.Properties()));
    public static final DeferredItem<Item> OVO_MANEQUIM = ITEMS.register("ovo_manequim", () -> new DeferredSpawnEggItem(ModEntities.MANEQUIM, 0xd8c3a0, 0x543620, new Item.Properties()));
    public static final DeferredItem<Item> OVO_ALFAIATE_SEM_ROSTO = ITEMS.register("ovo_alfaiate_sem_rosto", () -> new DeferredSpawnEggItem(ModEntities.ALFAIATE_SEM_ROSTO, 0x22305a, 0x1c1a20, new Item.Properties()));
    public static final DeferredItem<Item> OVO_URSINHO = ITEMS.register("ovo_ursinho", () -> new DeferredSpawnEggItem(ModEntities.URSINHO, 0xa9794a, 0x22305a, new Item.Properties()));
    public static final DeferredItem<Item> OVO_RAINHA_DAS_TRACAS = ITEMS.register("ovo_rainha_das_tracas", () -> new DeferredSpawnEggItem(ModEntities.RAINHA_DAS_TRACAS, 0xcfc6b8, 0xd9b348, new Item.Properties()));
    public static final DeferredItem<Item> OVO_PALHACO_DE_MOLA = ITEMS.register("ovo_palhaco_de_mola", () -> new DeferredSpawnEggItem(ModEntities.PALHACO_DE_MOLA, 0xefe9e4, 0xa8323a, new Item.Properties()));
    public static final DeferredItem<Item> OVO_URSO_MAE = ITEMS.register("ovo_urso_mae", () -> new DeferredSpawnEggItem(ModEntities.URSO_MAE, 0x6e4a2c, 0xd99a3a, new Item.Properties()));
    public static final DeferredItem<Item> OVO_COSTUREIRA = ITEMS.register("ovo_costureira", () -> new DeferredSpawnEggItem(ModEntities.COSTUREIRA, 0x5a1f38, 0xd9b348, new Item.Properties()));
    public static final DeferredItem<BlockItem> BLOCO_RETALHO_AMBAR = ITEMS.registerSimpleBlockItem("retalho_ambar", ModBlocks.RETALHO_AMBAR);
    public static final DeferredItem<BlockItem> BLOCO_RETALHO_CREME = ITEMS.registerSimpleBlockItem("retalho_creme", ModBlocks.RETALHO_CREME);
    public static final DeferredItem<BlockItem> BLOCO_BLOCO_COSTURADO = ITEMS.registerSimpleBlockItem("bloco_costurado", ModBlocks.BLOCO_COSTURADO);
    public static final DeferredItem<BlockItem> BLOCO_ENCHIMENTO = ITEMS.registerSimpleBlockItem("enchimento", ModBlocks.ENCHIMENTO);
    public static final DeferredItem<BlockItem> BLOCO_LA_MAGICA = ITEMS.registerSimpleBlockItem("la_magica", ModBlocks.LA_MAGICA);
    public static final DeferredItem<BlockItem> BLOCO_FELTRO_MUSGO = ITEMS.registerSimpleBlockItem("feltro_musgo", ModBlocks.FELTRO_MUSGO);
    public static final DeferredItem<BlockItem> BLOCO_MAR_DE_BOTOES = ITEMS.registerSimpleBlockItem("mar_de_botoes", ModBlocks.MAR_DE_BOTOES);
    public static final DeferredItem<BlockItem> BLOCO_BOTOES_COMPACTADOS = ITEMS.registerSimpleBlockItem("botoes_compactados", ModBlocks.BOTOES_COMPACTADOS);
    public static final DeferredItem<BlockItem> BLOCO_TABUA_DE_COSTURA = ITEMS.registerSimpleBlockItem("tabua_de_costura", ModBlocks.TABUA_DE_COSTURA);
    public static final DeferredItem<BlockItem> BLOCO_ENCHIMENTO_ENCHARCADO = ITEMS.registerSimpleBlockItem("enchimento_encharcado", ModBlocks.ENCHIMENTO_ENCHARCADO);
    public static final DeferredItem<BlockItem> BLOCO_LAMA_DE_PANO = ITEMS.registerSimpleBlockItem("lama_de_pano", ModBlocks.LAMA_DE_PANO);
    public static final DeferredItem<BlockItem> BLOCO_LAPIDE_DE_TECIDO = ITEMS.registerSimpleBlockItem("lapide_de_tecido", ModBlocks.LAPIDE_DE_TECIDO);
    public static final DeferredItem<BlockItem> BLOCO_TIJOLO_DE_DEDAL = ITEMS.registerSimpleBlockItem("tijolo_de_dedal", ModBlocks.TIJOLO_DE_DEDAL);
    public static final DeferredItem<BlockItem> BLOCO_CASULO_DE_SEDA = ITEMS.registerSimpleBlockItem("casulo_de_seda", ModBlocks.CASULO_DE_SEDA);
    public static final DeferredItem<BlockItem> BLOCO_ALMOFADA_DE_ALFINETES = ITEMS.registerSimpleBlockItem("almofada_de_alfinetes", ModBlocks.ALMOFADA_DE_ALFINETES);
    public static final DeferredItem<BlockItem> BLOCO_CAIXA_SURPRESA = ITEMS.registerSimpleBlockItem("caixa_surpresa", ModBlocks.CAIXA_SURPRESA);
    public static final DeferredItem<BlockItem> BLOCO_FOLHAGEM_DE_LINHA = ITEMS.registerSimpleBlockItem("folhagem_de_linha", ModBlocks.FOLHAGEM_DE_LINHA);
    public static final DeferredItem<BlockItem> BLOCO_TRONCO_DE_NOVELO = ITEMS.registerSimpleBlockItem("tronco_de_novelo", ModBlocks.TRONCO_DE_NOVELO);
    public static final DeferredItem<BlockItem> BLOCO_CARRETEL_VERMELHO = ITEMS.registerSimpleBlockItem("carretel_vermelho", ModBlocks.CARRETEL_VERMELHO);
    public static final DeferredItem<BlockItem> BLOCO_LANTERNA_DE_DEDAL = ITEMS.registerSimpleBlockItem("lanterna_de_dedal", ModBlocks.LANTERNA_DE_DEDAL);
    public static final DeferredItem<BlockItem> BLOCO_LANTERNA_DE_DEDAL_APAGADA = ITEMS.registerSimpleBlockItem("lanterna_de_dedal_apagada", ModBlocks.LANTERNA_DE_DEDAL_APAGADA);
    public static final DeferredItem<BlockItem> BLOCO_BOTAO_GIGANTE = ITEMS.registerSimpleBlockItem("botao_gigante", ModBlocks.BOTAO_GIGANTE);
    public static final DeferredItem<BlockItem> BLOCO_AGULHA_GIGANTE = ITEMS.registerSimpleBlockItem("agulha_gigante", ModBlocks.AGULHA_GIGANTE);
    public static final DeferredItem<BlockItem> BLOCO_PONTA_DE_AGULHA = ITEMS.registerSimpleBlockItem("ponta_de_agulha", ModBlocks.PONTA_DE_AGULHA);
    public static final DeferredItem<BlockItem> BLOCO_BURACO_DE_AGULHA = ITEMS.registerSimpleBlockItem("buraco_de_agulha", ModBlocks.BURACO_DE_AGULHA);
    public static final DeferredItem<BlockItem> BLOCO_ALFINETE_CRAVADO = ITEMS.registerSimpleBlockItem("alfinete_cravado", ModBlocks.ALFINETE_CRAVADO);
    public static final DeferredItem<BlockItem> BLOCO_BOTOES_SOLTOS = ITEMS.registerSimpleBlockItem("botoes_soltos", ModBlocks.BOTOES_SOLTOS);
    public static final DeferredItem<BlockItem> BLOCO_ABAJUR = ITEMS.registerSimpleBlockItem("abajur", ModBlocks.ABAJUR);
    public static final DeferredItem<BlockItem> BLOCO_SINO_DE_ALARME = ITEMS.registerSimpleBlockItem("sino_de_alarme", ModBlocks.SINO_DE_ALARME);
    public static final DeferredItem<BlockItem> BLOCO_NO_DE_ANCORAGEM = ITEMS.registerSimpleBlockItem("no_de_ancoragem", ModBlocks.NO_DE_ANCORAGEM);
    public static final DeferredItem<BlockItem> BLOCO_PONTO_MARCADO = ITEMS.registerSimpleBlockItem("ponto_marcado", ModBlocks.PONTO_MARCADO);
    public static final DeferredItem<BlockItem> BLOCO_TEIA_DE_LINHA = ITEMS.registerSimpleBlockItem("teia_de_linha", ModBlocks.TEIA_DE_LINHA);
    public static final DeferredItem<BlockItem> BLOCO_FUNGO_DE_ALFINETE = ITEMS.registerSimpleBlockItem("fungo_de_alfinete", ModBlocks.FUNGO_DE_ALFINETE);
    public static final DeferredItem<BlockItem> BLOCO_FIO_LUMINOSO = ITEMS.registerSimpleBlockItem("fio_luminoso", ModBlocks.FIO_LUMINOSO);
    public static final DeferredItem<BlockItem> BLOCO_TUFO_DE_LINHA = ITEMS.registerSimpleBlockItem("tufo_de_linha", ModBlocks.TUFO_DE_LINHA);
    public static final DeferredItem<BlockItem> BLOCO_ALGODAO = ITEMS.registerSimpleBlockItem("algodao", ModBlocks.ALGODAO);
    public static final DeferredItem<BlockItem> BLOCO_FIO_SOLTO = ITEMS.registerSimpleBlockItem("fio_solto", ModBlocks.FIO_SOLTO);
    public static final DeferredItem<BlockItem> BLOCO_FIO_NA_CAMA = ITEMS.registerSimpleBlockItem("fio_na_cama", ModBlocks.FIO_NA_CAMA);
    public static final DeferredItem<BlockItem> BLOCO_JANELA_ACESA = ITEMS.registerSimpleBlockItem("janela_acesa", ModBlocks.JANELA_ACESA);
    public static final DeferredItem<BlockItem> BLOCO_BANCADA_DE_COSTURA = ITEMS.registerSimpleBlockItem("bancada_de_costura", ModBlocks.BANCADA_DE_COSTURA);
    public static final DeferredItem<BlockItem> BLOCO_MAQUINA_DE_COSTURA = ITEMS.registerSimpleBlockItem("maquina_de_costura", ModBlocks.MAQUINA_DE_COSTURA);
    public static final DeferredItem<BlockItem> BLOCO_GAVETA_DE_BOTOES = ITEMS.registerSimpleBlockItem("gaveta_de_botoes", ModBlocks.GAVETA_DE_BOTOES);
    public static final DeferredItem<BlockItem> BLOCO_MANIVELA_DE_CAIXINHA = ITEMS.registerSimpleBlockItem("manivela_de_caixinha", ModBlocks.MANIVELA_DE_CAIXINHA);
    public static final DeferredItem<BlockItem> BLOCO_ESPELHO_DE_PE = ITEMS.registerSimpleBlockItem("espelho_de_pe", ModBlocks.ESPELHO_DE_PE);
    public static final DeferredItem<BlockItem> BLOCO_BAU_DE_BRINQUEDOS = ITEMS.registerSimpleBlockItem("bau_de_brinquedos", ModBlocks.BAU_DE_BRINQUEDOS);
    public static final DeferredItem<BlockItem> BLOCO_COSTURA_RETA = ITEMS.registerSimpleBlockItem("costura_reta", ModBlocks.COSTURA_RETA);
    public static final DeferredItem<BlockItem> BLOCO_COSTURA_CRUZ = ITEMS.registerSimpleBlockItem("costura_cruz", ModBlocks.COSTURA_CRUZ);
    public static final DeferredItem<BlockItem> BLOCO_COSTURA_ZIGUE_ZAGUE = ITEMS.registerSimpleBlockItem("costura_zigue_zague", ModBlocks.COSTURA_ZIGUE_ZAGUE);
    public static final DeferredItem<BlockItem> BLOCO_REMENDO_AMBAR = ITEMS.registerSimpleBlockItem("remendo_ambar", ModBlocks.REMENDO_AMBAR);
    public static final DeferredItem<BlockItem> BLOCO_REMENDO_VERDE = ITEMS.registerSimpleBlockItem("remendo_verde", ModBlocks.REMENDO_VERDE);
    public static final DeferredItem<BlockItem> BLOCO_REMENDO_AZUL = ITEMS.registerSimpleBlockItem("remendo_azul", ModBlocks.REMENDO_AZUL);
    public static final DeferredItem<BlockItem> BLOCO_LINHA_NO_CHAO = ITEMS.registerSimpleBlockItem("linha_no_chao", ModBlocks.LINHA_NO_CHAO);
    public static final DeferredItem<BlockItem> BLOCO_FIO_DE_ALARME = ITEMS.registerSimpleBlockItem("fio_de_alarme", ModBlocks.FIO_DE_ALARME);
    public static final DeferredItem<BlockItem> BLOCO_CORDA_DE_SEDA = ITEMS.registerSimpleBlockItem("corda_de_seda", ModBlocks.CORDA_DE_SEDA);
    public static final DeferredItem<BlockItem> BLOCO_FIO_INVISIVEL = ITEMS.registerSimpleBlockItem("fio_invisivel", ModBlocks.FIO_INVISIVEL);
    public static final DeferredItem<BlockItem> BLOCO_LINHA_PENDENTE = ITEMS.registerSimpleBlockItem("linha_pendente", ModBlocks.LINHA_PENDENTE);
    public static final DeferredItem<BlockItem> BLOCO_RASGO_NO_CHAO = ITEMS.registerSimpleBlockItem("rasgo_no_chao", ModBlocks.RASGO_NO_CHAO);
    public static final DeferredItem<BlockItem> BLOCO_BOTAO_ENIGMA_VERMELHO = ITEMS.registerSimpleBlockItem("botao_enigma_vermelho", ModBlocks.BOTAO_ENIGMA_VERMELHO);
    public static final DeferredItem<BlockItem> BLOCO_BOTAO_ENIGMA_AZUL = ITEMS.registerSimpleBlockItem("botao_enigma_azul", ModBlocks.BOTAO_ENIGMA_AZUL);
    public static final DeferredItem<BlockItem> BLOCO_BOTAO_ENIGMA_VERDE = ITEMS.registerSimpleBlockItem("botao_enigma_verde", ModBlocks.BOTAO_ENIGMA_VERDE);
    public static final DeferredItem<BlockItem> BLOCO_BOTAO_ENIGMA_AMARELO = ITEMS.registerSimpleBlockItem("botao_enigma_amarelo", ModBlocks.BOTAO_ENIGMA_AMARELO);

    public static final DeferredItem<Item> BOTAO = ITEMS.register("botao", () -> new MunicaoItem(new Item.Properties(), false));
    public static final DeferredItem<Item> RETALHO = ITEMS.register("retalho", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> LINHA_REFORCADA = ITEMS.register("linha_reforcada", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> CHAVE_DE_CORDA = ITEMS.register("chave_de_corda", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> LASCA_DE_AGULHA = ITEMS.register("lasca_de_agulha", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> ULTIMO_FIO = ITEMS.register("ultimo_fio", () -> new ItemComDica(new Item.Properties()));
    public static final DeferredItem<Item> PONTA_IOIO = ITEMS.register("ponta_ioio", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PONTA_GANCHO = ITEMS.register("ponta_gancho", () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> PONTA_CHICOTE = ITEMS.register("ponta_chicote", () -> new Item(new Item.Properties()));

    /** O chicote alcança 3 blocos a mais. */
    private static ItemAttributeModifiers alcance(ItemAttributeModifiers base) {
        return base.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(OAvesso.rl("chicote_alcance"), 3.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    /** Dedal na outra mão: 25% do tamanho e 70% da velocidade. */
    private static ItemAttributeModifiers encolher() {
        return ItemAttributeModifiers.builder()
                .add(Attributes.SCALE, new AttributeModifier(OAvesso.rl("dedal_tamanho"), -0.75, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.OFFHAND)
                .add(Attributes.MOVEMENT_SPEED, new AttributeModifier(OAvesso.rl("dedal_velocidade"), -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.OFFHAND)
                .build();
    }

    private ModItems() {}
}
