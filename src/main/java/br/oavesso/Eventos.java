package br.oavesso;

import br.oavesso.entidade.BonecoDeMemoria;
import br.oavesso.mundo.Conquistas;
import br.oavesso.mundo.Gatilho;
import br.oavesso.mundo.Tecelagem;
import br.oavesso.mundo.Vila;
import br.oavesso.mundo.Viagem;
import br.oavesso.registro.ModArmor;
import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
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
        if (!(e.getEntity() instanceof ServerPlayer j)) return;
        Tecelagem.tick(j);
        if (j.tickCount % 20 != 0) return;

        // sem cama: três dias depois do ferro (3600 segundos)
        if (Conquistas.tem(j, "historia/ferro") && !Conquistas.tem(j, "historia/um_fio_solto")) {
            int segundos = Viagem.dados(j).getInt("avesso_espera") + 1;
            Viagem.dados(j).putInt("avesso_espera", segundos);
            if (segundos >= 3600) Gatilho.disparar(j, j.blockPosition());
        }

        if (j.getOffhandItem().is(ModItems.BOTAO_DA_VISAO.get())) efeito(j, MobEffects.NIGHT_VISION, 260, 0);
        if (j.getOffhandItem().is(ModItems.BOTAO_DO_SALTO.get())) efeito(j, MobEffects.JUMP, 30, 0);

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

    /** Botas de Mola (agachado) e Asas de Retalho (olhando para cima). */
    @SubscribeEvent
    public static void pulou(LivingEvent.LivingJumpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer j)) return;
        ItemStack botas = j.getItemBySlot(EquipmentSlot.FEET);
        if (j.isShiftKeyDown() && botas.is(ModItems.BOTAS_DE_MOLA.get()) && !j.getCooldowns().isOnCooldown(botas.getItem())) {
            var olhar = j.getViewVector(1.0F);
            j.setDeltaMovement(olhar.x * 2.0, Math.max(0.75, olhar.y * 1.6), olhar.z * 2.0);
            j.hurtMarked = true;
            j.getCooldowns().addCooldown(botas.getItem(), 50);
            botas.hurtAndBreak(1, j, EquipmentSlot.FEET);
            Viagem.dados(j).putBoolean("avesso_impulso", true);
            j.level().playSound(null, j.blockPosition(), SoundEvents.SLIME_JUMP, SoundSource.PLAYERS, 1.0F, 0.8F);
            return;
        }
        ItemStack asas = j.getItemBySlot(EquipmentSlot.CHEST);
        if (j.getXRot() < -50.0F && asas.is(ModItems.ASAS_DE_RETALHO.get()) && asas.getDamageValue() < asas.getMaxDamage() - 5
                && !j.getCooldowns().isOnCooldown(asas.getItem())) {
            // levitação 20 por 1 segundo, como combinado
            j.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20, 19, false, false));
            j.getCooldowns().addCooldown(asas.getItem(), 80);
            asas.hurtAndBreak(4, j, EquipmentSlot.CHEST);
            j.level().playSound(null, j.blockPosition(), SoundEvents.ARMOR_EQUIP_ELYTRA.value(), SoundSource.PLAYERS, 1.5F, 0.8F);
        }
    }

    /** Botão do Silêncio: de longe, os monstros não percebem você. */
    @SubscribeEvent
    public static void alvo(LivingChangeTargetEvent e) {
        if (e.getNewAboutToBeSetTarget() instanceof ServerPlayer j && j.getOffhandItem().is(ModItems.BOTAO_DO_SILENCIO.get())
                && e.getEntity().distanceToSqr(j) > 36) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void queda(LivingFallEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer j)) return;
        if (j.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BOTAS_DE_MOLA.get())) {
            e.setDistance(Math.max(0, e.getDistance() - (Viagem.dados(j).getBoolean("avesso_impulso") ? 40 : 8)));
        }
        Viagem.dados(j).putBoolean("avesso_impulso", false);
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
