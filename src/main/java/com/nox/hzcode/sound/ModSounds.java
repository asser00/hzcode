package com.nox.hzcode.sound;

import com.nox.hzcode.HordeSoldiersMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Sound registry scaffold. The vanilla fallback cues are used until the owner supplies ogg files
 * under assets/hzcode/sounds/voice/ and maps them in assets/hzcode/sounds.json.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, HordeSoldiersMod.MOD_ID);

    public static final RegistryObject<SoundEvent> UNIT_AMBIENT = register("unit_ambient");
    public static final RegistryObject<SoundEvent> UNIT_HURT = register("unit_hurt");
    public static final RegistryObject<SoundEvent> UNIT_DEATH = register("unit_death");
    public static final RegistryObject<SoundEvent> UNIT_COMBAT = register("unit_combat");
    public static final RegistryObject<SoundEvent> UNIT_COMMAND = register("unit_command");

    private ModSounds() {}

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () ->
                SoundEvent.createVariableRangeEvent(new ResourceLocation(HordeSoldiersMod.MOD_ID, name)));
    }

    public static void register(IEventBus modBus) {
        SOUND_EVENTS.register(modBus);
    }
}
