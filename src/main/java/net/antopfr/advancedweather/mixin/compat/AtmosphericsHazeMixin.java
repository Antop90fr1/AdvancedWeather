package net.antopfr.advancedweather.mixin.compat;

import net.antopfr.advancedweather.compat.atmospherics.AtmosphericsCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets = "com.beash.atmospherics.util.HorizonHazeCometRenderer", remap = false)
public abstract class AtmosphericsHazeMixin {

    @ModifyArg(method = "renderHaze(Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Matrix4f;F)V",
            at = @At(value = "INVOKE",
                    target = "Lcom/beash/atmospherics/util/HorizonHazeCometRenderer;getSmoothedHaze(Lcom/beash/atmospherics/config/FogConfig;Ljava/lang/String;FFFFFFFFZ)[F"),
            index = 5, require = 0)
    private static float advancedweather$fadeHazeInFog(float strength) {
        return AtmosphericsCompat.hazeStrength(strength);
    }
}
