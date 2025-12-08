package me.lukiiy.allbuggy.mixin;

import me.lukiiy.allbuggy.Allbuggy;
import net.minecraft.SharedConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SharedConstants.class)
public class SharedConstantsMixin {
    @Redirect(method = "booleanProperty", at = @At(value = "INVOKE", target = "Ljava/lang/System;getProperty(Ljava/lang/String;)Ljava/lang/String;"))
    private static String allbuggy$boolProp(String key) {
        Allbuggy.DEBUG_FLAGS.add(key);

        try {
            if (key != null && key.startsWith("MC_DEBUG_")) return Allbuggy.isFlagConfigDisabled(key) ? null : "";
        } catch (Throwable ignored) {}

        return System.getProperty(key);
    }

    @Redirect(method = "debugIntValue", at = @At(value = "INVOKE", target = "Ljava/lang/System;getProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))
    private static String allBuggy$debugInt(String key, String def) {
        try {
            if (key != null && key.startsWith("MC_DEBUG_")) return Allbuggy.isFlagConfigDisabled(key) ? def : "1";
        } catch (Throwable ignored) {}

        return System.getProperty(key, def);
    }
}
