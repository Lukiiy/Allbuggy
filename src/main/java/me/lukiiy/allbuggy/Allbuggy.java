package me.lukiiy.allbuggy;

import net.fabricmc.api.ModInitializer;

import java.util.ArrayList;
import java.util.List;

public class Allbuggy implements ModInitializer {
    public static final List<String> DEBUG_FLAGS = new ArrayList<>();
    private static final Config config = new Config("allBuggy", "AllBuggy");

    @Override
    public void onInitialize() {
        config.setIfAbsent("disabledFlags", "GENERATE_SQUARE_TERRAIN_WITHOUT_NOISE ONLY_GENERATE_HALF_THE_WORLD DISABLE_FLUID_GENERATION DISABLE_AQUIFERS DISABLE_SURFACE DISABLE_CARVERS DISABLE_STRUCTURES DISABLE_FEATURES DISABLE_ORE_VEINS DISABLE_BLENDING DISABLE_BELOW_ZERO_RETROGENERATION FAKE_LATENCY_MS FAKE_JITTER_MS FORCE_TELEMETRY DONT_SEND_TELEMETRY_TO_BACKEND DONT_SAVE_WORLD RENDER_UI_LAYERING_RECTANGLES SYNCHRONOUS_GL_LOGS MONITOR_TICK_TIMES");
    }

    public static boolean isFlagConfigDisabled(String flag) {
        return config.getOrDefault("disabledFlags", "").contains(confFormat(flag));
    }

    public static void setFlagConfigDisabled(String flag, boolean disable) {
        String already = config.getOrDefault("disabledFlags", "");
        if (already.endsWith(" ")) already = already.substring(0, already.length() - 1);

        String fFlag = confFormat(flag);

        if (disable) already += " " + fFlag; else already = already.replace(fFlag, "");
        config.set("disabledFlags", already);
    }

    public static String confFormat(String key) {
        return key.toUpperCase().replace("MC_DEBUG_", "");
    }
}
