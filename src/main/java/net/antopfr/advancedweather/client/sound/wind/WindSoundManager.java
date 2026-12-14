package net.antopfr.advancedweather.client.sound.wind;

import net.antopfr.advancedweather.AdvancedWeather;
import net.antopfr.advancedweather.client.sound.AWSounds;
import net.antopfr.advancedweather.client.wind.ClientWind;
import net.antopfr.advancedweather.weather.DimensionProfile;
import net.antopfr.advancedweather.weather.WeatherTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = AdvancedWeather.MOD_ID, value = Dist.CLIENT)
public final class WindSoundManager {

    private WindSoundManager() {}

    private static final float AUDIBLE_INTENSITY = 0.03f;

    private static WindLoopSound light;
    private static WindLoopSound heavy;
    private static WindLoopSound bizarre;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            stop(mc);
            return;
        }
        if (mc.isPaused()) return;

        if (ClientWind.intensity() < AUDIBLE_INTENSITY) {
            stop(mc);
            return;
        }

        SoundManager sounds = mc.getSoundManager();
        if (DimensionProfile.getDimension(mc.level) != WeatherTypes.Dimension.OVERWORLD) {
            light = halt(sounds, light);
            heavy = halt(sounds, heavy);
            bizarre = keep(sounds, bizarre, AWSounds.BIZARRE_WIND.get(), WindLoopSound.Layer.BIZARRE);
            return;
        }
        bizarre = halt(sounds, bizarre);
        light = keep(sounds, light, AWSounds.WIND_LIGHT.get(), WindLoopSound.Layer.LIGHT);
        heavy = keep(sounds, heavy, AWSounds.WIND_HEAVY.get(), WindLoopSound.Layer.HEAVY);
    }

    private static WindLoopSound keep(SoundManager sounds, WindLoopSound loop, SoundEvent sound, WindLoopSound.Layer layer) {
        if (loop != null && sounds.isActive(loop)) return loop;
        WindLoopSound fresh = new WindLoopSound(sound, layer);
        sounds.play(fresh);
        return fresh;
    }

    private static WindLoopSound halt(SoundManager sounds, WindLoopSound loop) {
        if (loop != null) sounds.stop(loop);
        return null;
    }

    public static void stop(Minecraft mc) {
        SoundManager sounds = mc.getSoundManager();
        light = halt(sounds, light);
        heavy = halt(sounds, heavy);
        bizarre = halt(sounds, bizarre);
    }
}
