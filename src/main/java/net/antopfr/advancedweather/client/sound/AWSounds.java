package net.antopfr.advancedweather.client.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AWSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, "advancedweather");

    public static final DeferredHolder<SoundEvent, SoundEvent> WIND_LIGHT = SOUNDS.register("wind_light",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "wind_light")));

    public static final DeferredHolder<SoundEvent, SoundEvent> WIND_HEAVY = SOUNDS.register("wind_heavy",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "wind_heavy")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SANDSTORM = SOUNDS.register("sandstorm",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "sandstorm")));

    public static final DeferredHolder<SoundEvent, SoundEvent> BLIZZARD = SOUNDS.register("blizzard",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "blizzard")));

    public static final DeferredHolder<SoundEvent, SoundEvent> HELLFIRE = SOUNDS.register("hellfire",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "hellfire")));

    public static final DeferredHolder<SoundEvent, SoundEvent> GEIGER_VOID_STORM = SOUNDS.register("geiger_void_storm",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "geiger_void_storm")));

    public static final DeferredHolder<SoundEvent, SoundEvent> BIZARRE_WIND = SOUNDS.register("bizarre_wind",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "bizarre_wind")));

    public static final DeferredHolder<SoundEvent, SoundEvent> ENDERSTORM = SOUNDS.register("enderstorm",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "enderstorm")));

    public static final DeferredHolder<SoundEvent, SoundEvent> BIZARRE_THUNDER = SOUNDS.register("bizarre_thunder",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("advancedweather", "bizarre_thunder")));

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
