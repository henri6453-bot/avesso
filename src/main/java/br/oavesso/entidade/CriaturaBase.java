package br.oavesso.entidade;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Base de todas as criaturas: liga os modelos e animações do GeckoLib. */
public abstract class CriaturaBase extends PathfinderMob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    protected CriaturaBase(EntityType<? extends PathfinderMob> tipo, Level level) {
        super(tipo, level);
    }

    private String nome() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
    }

    /** Animações especiais que o servidor pode disparar com tocar("nome"). */
    protected String[] especiais() {
        return new String[0];
    }

    public void tocar(String animacao) {
        triggerAnim("acao", animacao);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controles) {
        String base = "animation." + nome() + ".";
        RawAnimation parado = RawAnimation.begin().thenLoop(base + "idle");
        RawAnimation andando = RawAnimation.begin().thenLoop(base + "walk");
        controles.add(new AnimationController<>(this, "base", 5,
                estado -> estado.setAndContinue(estado.isMoving() ? andando : parado)));
        AnimationController<CriaturaBase> acao = new AnimationController<>(this, "acao", 0, estado -> PlayState.STOP);
        acao.triggerableAnim("attack", RawAnimation.begin().thenPlay(base + "attack"));
        for (String especial : especiais()) {
            acao.triggerableAnim(especial, RawAnimation.begin().thenPlay(base + especial));
        }
        controles.add(acao);
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        boolean acertou = super.doHurtTarget(alvo);
        if (acertou) tocar("attack");
        return acertou;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
