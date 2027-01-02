package br.oavesso.entidade;

import br.oavesso.registro.ModEntities;
import br.oavesso.registro.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A ponta de um fio ligado ao jogador: chicote, ioiô ou gancho. */
public class Linhada extends Projectile implements ItemSupplier {
    public static final int CHICOTE = 0;
    public static final int IOIO = 1;
    public static final int GANCHO = 2;
    private static final EntityDataAccessor<Integer> MODO = SynchedEntityData.defineId(Linhada.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PRESO = SynchedEntityData.defineId(Linhada.class, EntityDataSerializers.BOOLEAN);
    private Entity agarrado;
    private int tempoPreso;

    public Linhada(EntityType<? extends Linhada> tipo, Level level) {
        super(tipo, level);
        this.noPhysics = true;
    }

    public Linhada(Level level, Player dono, int modo) {
        this(ModEntities.LINHADA.get(), level);
        setOwner(dono);
        entityData.set(MODO, modo);
        setPos(dono.getX(), dono.getEyeY() - 0.25, dono.getZ());
        if (modo == GANCHO) setDeltaMovement(dono.getViewVector(1.0F).scale(2.8));
    }

    public int modo() {
        return entityData.get(MODO);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(MODO, CHICOTE);
        b.define(PRESO, false);
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(switch (modo()) {
            case IOIO -> ModItems.PONTA_IOIO.get();
            case GANCHO -> ModItems.PONTA_GANCHO.get();
            default -> ModItems.PONTA_CHICOTE.get();
        });
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getOwner() instanceof Player dono) || !dono.isAlive() || distanceToSqr(dono) > 48 * 48) {
            if (!level().isClientSide) discard();
            return;
        }
        switch (modo()) {
            case CHICOTE -> chicote(dono);
            case IOIO -> ioio(dono);
            default -> gancho(dono);
        }
    }

    private void esticar(Player dono, double alcance, float fracao) {
        double ext = Math.sin(Math.PI * Math.min(1.0F, fracao)) * alcance;
        Vec3 p = dono.getEyePosition().add(dono.getViewVector(1.0F).scale(Math.max(0.6, ext))).add(0, -0.25, 0);
        setPos(p.x, p.y, p.z);
    }

    private static boolean alvoValido(Player dono, LivingEntity e) {
        if (e == dono || !e.isAlive() || e instanceof AbstractVillager) return false;
        if (e instanceof Remendado || e instanceof GatoDeMeia || e instanceof Pacifico || e instanceof BonecoDeMemoria) return false;
        return !(e instanceof TamableAnimal t && t.isTame());
    }

    private void chicote(Player dono) {
        double alcance = 10.0;
        esticar(dono, alcance, tickCount / 10.0F);
        if (tickCount == 5 && level() instanceof ServerLevel mundo) {
            Vec3 olho = dono.getEyePosition();
            Vec3 mira = dono.getViewVector(1.0F);
            ItemStack arma = dono.getMainHandItem();
            for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, dono.getBoundingBox().inflate(alcance),
                    v -> alvoValido(dono, v))) {
                Vec3 ate = e.getBoundingBox().getCenter().subtract(olho);
                boolean noArco = ate.length() <= alcance && (ate.normalize().dot(mira) > 0.5 || ate.length() < 2.5);
                if (!noArco || !dono.hasLineOfSight(e)) continue;
                float dano = EnchantmentHelper.modifyDamage(mundo, arma, e, damageSources().playerAttack(dono), 7.0F);
                if (e.hurt(damageSources().playerAttack(dono), dano)) {
                    Vec3 puxao = new Vec3(dono.getX() - e.getX(), 0, dono.getZ() - e.getZ()).normalize().scale(0.5);
                    e.move(MoverType.SELF, puxao);
                    e.hurtMarked = true;
                    mundo.sendParticles(ParticleTypes.SWEEP_ATTACK, e.getX(), e.getY(0.5), e.getZ(), 1, 0, 0, 0, 0);
                }
            }
            mundo.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.5F);
        }
        if (tickCount >= 10 && !level().isClientSide) discard();
    }

    private void ioio(Player dono) {
        esticar(dono, 8.0, tickCount / 24.0F);
        if (level() instanceof ServerLevel mundo) {
            if (tickCount % 3 == 0) {
                for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.4),
                        v -> alvoValido(dono, v))) {
                    e.hurt(damageSources().playerAttack(dono), 11.0F);
                }
                mundo.sendParticles(ParticleTypes.CRIT, getX(), getY(), getZ(), 4, 0.5, 0.2, 0.5, 0.05);
            }
            if (tickCount >= 24) discard();
        }
    }

    private void gancho(Player dono) {
        if (!entityData.get(PRESO)) {
            HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hit.getType() != HitResult.Type.MISS) {
                if (!level().isClientSide) {
                    if (hit instanceof EntityHitResult eh) agarrado = eh.getEntity();
                    setPos(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
                    setDeltaMovement(Vec3.ZERO);
                    entityData.set(PRESO, true);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.TRIPWIRE_ATTACH, SoundSource.PLAYERS, 1.0F, 1.2F);
                }
            } else {
                Vec3 v = getDeltaMovement();
                setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
                if (tickCount > 14 && !level().isClientSide) discard();
            }
            return;
        }
        if (level().isClientSide) return;
        if (agarrado != null) {
            if (!agarrado.isAlive()) {
                discard();
                return;
            }
            setPos(agarrado.getX(), agarrado.getY(0.5), agarrado.getZ());
            // criaturas pequenas vêm até você
            if (agarrado instanceof LivingEntity vivo && !(vivo instanceof Chefe) && vivo.getBbWidth() < 1.2F) {
                Vec3 puxa = dono.position().subtract(vivo.position());
                vivo.setDeltaMovement(puxa.normalize().scale(0.9).add(0, 0.2, 0));
                vivo.hurtMarked = true;
                if (puxa.length() < 2.0 || ++tempoPreso > 30) discard();
                return;
            }
        }
        Vec3 ate = position().subtract(dono.position().add(0, 0.6, 0));
        double dist = ate.length();
        if (dist < 1.3 || (tempoPreso > 5 && dono.isShiftKeyDown()) || ++tempoPreso > 60) {
            dono.setDeltaMovement(dono.getDeltaMovement().scale(0.4).add(0, 0.42, 0));
            dono.hurtMarked = true;
            discard();
            return;
        }
        dono.setDeltaMovement(ate.normalize().scale(Math.min(1.9, 0.75 + dist * 0.15)));
        dono.hurtMarked = true;
        dono.resetFallDistance();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }
}
