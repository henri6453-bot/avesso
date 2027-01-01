package br.oavesso.registro;

import br.oavesso.OAvesso;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, OAvesso.ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> MUSICA_CAMPOS = som("musica.campos");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSICA_GATILHO = som("musica.gatilho");
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSICA_RAINHA = som("musica.rainha");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENTO = som("ambiente.campos");
    public static final DeferredHolder<SoundEvent, SoundEvent> RANGIDO = som("ambiente.rangido");

    private static DeferredHolder<SoundEvent, SoundEvent> som(String nome) {
        return SOUNDS.register(nome, () -> SoundEvent.createVariableRangeEvent(OAvesso.rl(nome)));
    }

    private ModSounds() {}
}
