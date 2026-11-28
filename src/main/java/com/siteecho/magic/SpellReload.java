package com.siteecho.magic;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import java.util.Map;

/** Reloads spell values from datapacks on the logical server. */
public final class SpellReload extends SimpleJsonResourceReloadListener {
    private static final Logger LOG = LogUtils.getLogger();
    private static final ResourceLocation PULSE = new ResourceLocation("siteecho", "pulse");
    private static volatile SpellSettings pulse = SpellSettings.DEFAULT_PULSE;
    public SpellReload() { super(new Gson(), "spells"); }
    public static SpellSettings pulse() { return pulse; }
    @Override protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        SpellSettings loaded = SpellSettings.DEFAULT_PULSE;
        try {
            JsonElement entry = files.get(PULSE);
            if (entry != null) {
                JsonObject object = entry.getAsJsonObject();
                loaded = new SpellSettings(object.get("resonance_cost").getAsFloat(),
                        object.get("dissonance_cost").getAsFloat(), object.get("radius").getAsDouble(),
                        object.get("duration_ticks").getAsInt(), object.get("cooldown_ticks").getAsInt());
            }
        } catch (RuntimeException failure) {
            LOG.error("Invalid siteecho:pulse spell data; using safe defaults", failure);
        }
        pulse = loaded;
    }
}
