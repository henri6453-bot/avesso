package br.oavesso;

import br.oavesso.entidade.BonecoDeMemoria;
import br.oavesso.mundo.Conquistas;
import br.oavesso.mundo.Gatilho;
import br.oavesso.mundo.Vila;
import br.oavesso.mundo.Viagem;
import br.oavesso.registro.ModArmor;
import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = OAvesso.ID)
public final class Eventos {
    private static final EquipmentSlot[] ARMADURA = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** O gatilho: dormir depois de já ter conseguido ferro. */
    @SubscribeEvent
    public static void acordou(PlayerWakeUpEvent e) {
        if (e.getEntity() instanceof ServerPlayer j && j.isSleepingLongEnough()
                && Conquistas.tem(j, "historia/ferro") && !Conquistas.tem(j, "historia/um_fio_solto")) {
            Gatilho.disparar(j, j.getSleepingPos().orElse(j.blockPosition()));
        }
    }

    @SubscribeEvent
    public static void cadaTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer j) || j.tickCount % 20 != 0) return;

        // sem cama: três dias depois do ferro (3600 segundos)
        if (Conquistas.tem(j, "historia/ferro") && !Conquistas.tem(j, "historia/um_fio_solto")) {
            int segundos = Viagem.dados(j).getInt("avesso_espera") + 1;
            Viagem.dados(j).putInt("avesso_espera", segundos);
            if (segundos >= 3600) Gatilho.disparar(j, j.blockPosition());
        }

        if (j.getOffhandItem().is(ModItems.BOTAO_DA_VISAO.get())) efeito(j, MobEffects.NIGHT_VISION, 260, 0);
        if (j.getOffhandItem().is(ModItems.BOTAO_DO_SALTO.get())) efeito(j, MobEffects.JUMP, 30, 0);
        if (j.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOTAS_DE_MOLA.get())) efeito(j, MobEffects.JUMP, 30, 2);

        if (conjunto(j, ModArmor.RETALHOS) && j.tickCount % 200 == 0) {
            for (EquipmentSlot s : ARMADURA) {
                ItemStack peca = j.getItemBySlot(s);
                if (peca.isDamaged()) peca.setDamageValue(peca.getDamageValue() - 1);
            }
        }
        if (conjunto(j, ModArmor.COSTUREIRA)) efeito(j, MobEffects.DAMAGE_RESISTANCE, 40, 0);

        if (Viagem.noAvesso(j.level())) noite(j);
    }

    private static void noite(ServerPlayer j) {
        long hora = j.level().getDayTime() % 24000L;
        boolean eNoite = hora >= 13000L && hora < 23000L;
        var d = Viagem.dados(j);
        if (eNoite) {
            d.putBoolean("avesso_noite", true);
        } else if (d.getBoolean("avesso_noite")) {
            d.putBoolean("avesso_noite", false);
            Conquistas.dar(j, "historia/noite");
        }
    }

    private static void efeito(ServerPlayer j, Holder<net.minecraft.world.effect.MobEffect> tipo, int duracao, int nivel) {
        j.addEffect(new MobEffectInstance(tipo, duracao, nivel, true, false));
    }

    private static boolean conjunto(ServerPlayer j, Holder<ArmorMaterial> material) {
        for (EquipmentSlot s : ARMADURA) {
            if (!(j.getItemBySlot(s).getItem() instanceof ArmorItem a) || !a.getMaterial().value().equals(material.value())) return false;
        }
        return true;
    }

    @SubscribeEvent
    public static void queda(LivingFallEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer j)) return;
        if (j.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOTAS_DE_MOLA.get())) {
            e.setDistance(Math.max(0, e.getDistance() - 8));
        }
        if (conjunto(j, ModArmor.ENCHIMENTO)) e.setDamageMultiplier(e.getDamageMultiplier() * 0.4F);
    }

    /** Quem morre no Avesso deixa os itens em um Boneco de Memória. */
    @SubscribeEvent
    public static void morreu(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer j) || !Viagem.noAvesso(j.level()) || e.getDrops().isEmpty()) return;
        var level = j.serverLevel();
        var onde = j.getY() < level.getMinBuildHeight() + 1 ? Vila.garantir(level) : j.blockPosition();
        BonecoDeMemoria boneco = ModEntities.BONECO_DE_MEMORIA.get().spawn(level, onde, MobSpawnType.MOB_SUMMONED);
        if (boneco == null) return;
        boneco.setPersistenceRequired();
        for (ItemEntity item : e.getDrops()) boneco.guardar(item.getItem().copy());
        e.setCanceled(true);
        j.sendSystemMessage(net.minecraft.network.chat.Component.translatable("mensagem.oavesso.boneco",
                onde.getX(), onde.getY(), onde.getZ()));
    }

    private Eventos() {}
}
