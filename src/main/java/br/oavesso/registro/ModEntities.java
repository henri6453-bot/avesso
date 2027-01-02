package br.oavesso.registro;

import br.oavesso.OAvesso;
import br.oavesso.entidade.*;
import br.oavesso.mundo.Vila;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, OAvesso.ID);

    public static final DeferredHolder<EntityType<?>, EntityType<Remendado>> REMENDADO = reg("remendado", Remendado::new, MobCategory.CREATURE, 0.8F, 1.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<VagaBotao>> VAGA_BOTAO = reg("vaga_botao", VagaBotao::new, MobCategory.AMBIENT, 0.4F, 0.4F);
    public static final DeferredHolder<EntityType<?>, EntityType<Pacifico>> CAVALO_DE_PAU = reg("cavalo_de_pau", Pacifico::new, MobCategory.CREATURE, 1.0F, 1.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<GatoDeMeia>> GATO_DE_MEIA = reg("gato_de_meia", GatoDeMeia::new, MobCategory.CREATURE, 0.6F, 0.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<Pacifico>> BONECO_MENSAGEIRO = reg("boneco_mensageiro", Pacifico::new, MobCategory.CREATURE, 0.5F, 1.0F);
    public static final DeferredHolder<EntityType<?>, EntityType<BonecoDeMemoria>> BONECO_DE_MEMORIA = reg("boneco_de_memoria", BonecoDeMemoria::new, MobCategory.MISC, 0.6F, 0.9F);
    public static final DeferredHolder<EntityType<?>, EntityType<Traca>> TRACA = reg("traca", Traca::new, MobCategory.MONSTER, 0.7F, 0.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<UrsoDescosturado>> URSO_DESCOSTURADO = reg("urso_descosturado", UrsoDescosturado::new, MobCategory.MONSTER, 0.9F, 1.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<SoldadoDeChumbo>> SOLDADO_DE_CHUMBO = reg("soldado_de_chumbo", SoldadoDeChumbo::new, MobCategory.MONSTER, 0.6F, 2.1F);
    public static final DeferredHolder<EntityType<?>, EntityType<Hostil>> MARIONETE = reg("marionete", Hostil::new, MobCategory.MONSTER, 0.6F, 1.9F);
    public static final DeferredHolder<EntityType<?>, EntityType<Hostil>> MANEQUIM = reg("manequim", Hostil::new, MobCategory.MONSTER, 0.7F, 2.1F);
    public static final DeferredHolder<EntityType<?>, EntityType<AlfaiateSemRosto>> ALFAIATE_SEM_ROSTO = reg("alfaiate_sem_rosto", AlfaiateSemRosto::new, MobCategory.MONSTER, 0.7F, 2.8F);
    public static final DeferredHolder<EntityType<?>, EntityType<Hostil>> URSINHO = reg("ursinho", Hostil::new, MobCategory.MONSTER, 0.5F, 0.7F);
    public static final DeferredHolder<EntityType<?>, EntityType<RainhaDasTracas>> RAINHA_DAS_TRACAS = reg("rainha_das_tracas", RainhaDasTracas::new, MobCategory.MONSTER, 2.5F, 2.2F);
    public static final DeferredHolder<EntityType<?>, EntityType<PalhacoDeMola>> PALHACO_DE_MOLA = reg("palhaco_de_mola", PalhacoDeMola::new, MobCategory.MONSTER, 1.4F, 3.4F);
    public static final DeferredHolder<EntityType<?>, EntityType<UrsoMae>> URSO_MAE = reg("urso_mae", UrsoMae::new, MobCategory.MONSTER, 2.4F, 3.9F);
    public static final DeferredHolder<EntityType<?>, EntityType<ACostureira>> COSTUREIRA = reg("costureira", ACostureira::new, MobCategory.MONSTER, 1.8F, 3.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<BotaoProjetil>> BOTAO_PROJETIL = reg("botao_projetil", BotaoProjetil::new, MobCategory.MISC, 0.25F, 0.25F);

    public static final DeferredHolder<EntityType<?>, EntityType<AlfineteProjetil>> ALFINETE_PROJETIL = reg("alfinete_projetil", AlfineteProjetil::new, MobCategory.MISC, 0.5F, 0.5F);
    public static final DeferredHolder<EntityType<?>, EntityType<Linhada>> LINHADA = ENTITIES.register("linhada", () -> EntityType.Builder.<Linhada>of(Linhada::new, MobCategory.MISC)
            .sized(0.3F, 0.3F).clientTrackingRange(8).updateInterval(1).build("linhada"));

    private static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> reg(
            String nome, EntityType.EntityFactory<T> fabrica, MobCategory categoria, float largura, float altura) {
        return ENTITIES.register(nome, () -> EntityType.Builder.of(fabrica, categoria).sized(largura, altura).clientTrackingRange(10).build(nome));
    }

    private static AttributeSupplier atr(double vida, double dano, double velocidade) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, vida)
                .add(Attributes.ATTACK_DAMAGE, dano)
                .add(Attributes.MOVEMENT_SPEED, velocidade)
                .add(Attributes.FLYING_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 32)
                .build();
    }

    /** Vida e dano conforme o rascunho. */
    public static void atributos(EntityAttributeCreationEvent e) {
        e.put(REMENDADO.get(), atr(20, 0, 0.22));
        e.put(VAGA_BOTAO.get(), atr(6, 0, 0.25));
        e.put(CAVALO_DE_PAU.get(), atr(24, 0, 0.3));
        e.put(GATO_DE_MEIA.get(), atr(14, 3, 0.3));
        e.put(BONECO_MENSAGEIRO.get(), atr(20, 0, 0.25));
        e.put(BONECO_DE_MEMORIA.get(), atr(20, 0, 0.0));
        e.put(TRACA.get(), atr(8, 2, 0.28));
        e.put(URSO_DESCOSTURADO.get(), atr(30, 5, 0.23));
        e.put(SOLDADO_DE_CHUMBO.get(), atr(40, 7, 0.3));
        e.put(MARIONETE.get(), atr(24, 5, 0.25));
        e.put(MANEQUIM.get(), atr(40, 6, 0.25));
        e.put(ALFAIATE_SEM_ROSTO.get(), atr(80, 10, 0.24));
        e.put(URSINHO.get(), atr(12, 3, 0.3));
        e.put(RAINHA_DAS_TRACAS.get(), atr(180, 7, 0.3));
        e.put(PALHACO_DE_MOLA.get(), atr(220, 9, 0.22));
        e.put(URSO_MAE.get(), atr(300, 12, 0.25));
        e.put(COSTUREIRA.get(), atr(500, 14, 0.28));
    }

    public static <T extends Mob> boolean aNoite(EntityType<T> tipo, ServerLevelAccessor level, MobSpawnType motivo, BlockPos pos, RandomSource r) {
        long hora = level.getLevel().getDayTime() % 24000L;
        return level.getDifficulty() != Difficulty.PEACEFUL && hora >= 13000L && hora < 23000L
                && !Vila.perto(level.getLevel(), pos, 24) && Mob.checkMobSpawnRules(tipo, level, motivo, pos, r);
    }

    public static <T extends Mob> boolean sempre(EntityType<T> tipo, ServerLevelAccessor level, MobSpawnType motivo, BlockPos pos, RandomSource r) {
        return true;
    }

    public static void nascimentos(RegisterSpawnPlacementsEvent e) {
        e.register(TRACA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::aNoite, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(URSO_DESCOSTURADO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::aNoite, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(SOLDADO_DE_CHUMBO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::aNoite, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        e.register(VAGA_BOTAO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sempre, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private ModEntities() {}
}
