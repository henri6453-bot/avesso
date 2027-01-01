package br.oavesso.mundo;

import br.oavesso.OAvesso;
import br.oavesso.bloco.CosturaBlock;
import br.oavesso.bloco.FrenteBlock;
import br.oavesso.registro.ModBlocks;
import br.oavesso.registro.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;

/** Vila dos Remendados: a clareira segura onde o jogador chega. */
public final class Vila {
    public static boolean perto(ServerLevel level, BlockPos pos, int raio) {
        AvessoData d = AvessoData.get(level);
        return d.temVila && pos.closerThan(d.vila, raio);
    }

    public static BlockPos garantir(ServerLevel level) {
        AvessoData d = AvessoData.get(level);
        if (!d.temVila) {
            level.getChunk(0, 0);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
            d.vila = new BlockPos(0, y, 0);
            construir(level, d.vila);
            d.temVila = true;
            d.setDirty();
        }
        return d.vila;
    }

    private static void por(ServerLevel l, BlockPos p, BlockState s) {
        l.setBlock(p, s, 2);
    }

    private static void encher(ServerLevel l, BlockPos c, int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
        for (int x = x0; x <= x1; x++)
            for (int y = y0; y <= y1; y++)
                for (int z = z0; z <= z1; z++) por(l, c.offset(x, y, z), b.defaultBlockState());
    }

    private static void casa(ServerLevel l, BlockPos c, int x, int z, Block parede, Block teto) {
        encher(l, c, x, -1, z, x + 4, 3, z + 4, parede);
        encher(l, c, x + 1, 0, z + 1, x + 3, 2, z + 3, Blocks.AIR);
        encher(l, c, x + 1, -1, z + 1, x + 3, -1, z + 3, ModBlocks.TABUA_DE_COSTURA.get());
        encher(l, c, x + 2, 0, z + 4, x + 2, 1, z + 4, Blocks.AIR);
        encher(l, c, x, 4, z, x + 4, 4, z + 4, teto);
        encher(l, c, x + 1, 5, z + 1, x + 3, 5, z + 3, teto);
        por(l, c.offset(x, 1, z + 2), Blocks.GLASS.defaultBlockState());
        por(l, c.offset(x + 4, 1, z + 2), Blocks.GLASS.defaultBlockState());
        por(l, c.offset(x + 2, 0, z + 2), ModBlocks.ABAJUR.get().defaultBlockState());
    }

    private static void poste(ServerLevel l, BlockPos c, int x, int z) {
        encher(l, c, x, 0, z, x, 2, z, Blocks.DARK_OAK_FENCE);
        por(l, c.offset(x, 3, z), ModBlocks.LANTERNA_DE_DEDAL.get().defaultBlockState());
    }

    private static <T extends Mob> void morador(ServerLevel l, EntityType<T> tipo, BlockPos p) {
        T m = tipo.spawn(l, p, MobSpawnType.STRUCTURE);
        if (m != null) m.setPersistenceRequired();
    }

    private static void construir(ServerLevel l, BlockPos c) {
        for (int x = -2; x <= 2; x++)
            for (int z = -2; z <= 2; z++) l.getChunk((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
        encher(l, c, -13, 0, -13, 13, 14, 13, Blocks.AIR);
        encher(l, c, -13, -5, -13, 13, -2, 13, ModBlocks.ENCHIMENTO.get());
        encher(l, c, -13, -1, -13, 0, -1, 0, ModBlocks.RETALHO_AMBAR.get());
        encher(l, c, 1, -1, -13, 13, -1, 0, ModBlocks.RETALHO_CREME.get());
        encher(l, c, -13, -1, 1, 0, -1, 13, ModBlocks.RETALHO_CREME.get());
        encher(l, c, 1, -1, 1, 13, -1, 13, ModBlocks.RETALHO_AMBAR.get());
        encher(l, c, -13, -1, 0, 13, -1, 0, ModBlocks.BLOCO_COSTURADO.get());
        encher(l, c, 0, -1, -13, 0, -1, 13, ModBlocks.BLOCO_COSTURADO.get());

        casa(l, c, -11, -11, Blocks.LIGHT_BLUE_WOOL, Blocks.RED_WOOL);
        casa(l, c, 6, -11, Blocks.PINK_WOOL, Blocks.GREEN_WOOL);
        casa(l, c, -11, 3, Blocks.YELLOW_WOOL, Blocks.PURPLE_WOOL);
        for (int[] p : new int[][] {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}, {-2, 10}, {2, 10}}) poste(l, c, p[0], p[1]);

        BlockState frente = ModBlocks.BANCADA_DE_COSTURA.get().defaultBlockState().setValue(FrenteBlock.FACING, Direction.SOUTH);
        por(l, c.offset(9, 0, -10), frente);
        por(l, c.offset(-10, 0, 4), Blocks.CRAFTING_TABLE.defaultBlockState());
        BlockPos bau = c.offset(7, 0, -10);
        por(l, bau, Blocks.CHEST.defaultBlockState());
        if (l.getBlockEntity(bau) instanceof RandomizableContainer conteudo) {
            ResourceKey<LootTable> tabela = ResourceKey.create(Registries.LOOT_TABLE, OAvesso.rl("chests/vila"));
            conteudo.setLootTable(tabela);
        }

        BlockState costura = ModBlocks.COSTURA_PORTAL.get().defaultBlockState().setValue(CosturaBlock.AXIS, Direction.Axis.X);
        por(l, c.offset(0, 0, 10), costura);
        por(l, c.offset(0, 1, 10), costura);

        morador(l, ModEntities.REMENDADO.get(), c.offset(-9, 0, -8));
        morador(l, ModEntities.REMENDADO.get(), c.offset(8, 0, -8));
        morador(l, ModEntities.GATO_DE_MEIA.get(), c.offset(3, 0, 2));
    }

    private Vila() {}
}
