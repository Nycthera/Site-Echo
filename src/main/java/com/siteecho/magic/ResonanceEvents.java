package com.siteecho.magic;

import com.siteecho.SiteEcho;
import com.siteecho.story.StoryCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SiteEcho.ID)
public final class ResonanceEvents {
    private ResonanceEvents() {}
    @SubscribeEvent public static void reload(AddReloadListenerEvent event) { event.addListener(new SpellReload()); }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.tickCount % 40 != 0) return;
        var state = StoryCapabilities.get(player);
        if (!state.learnedSpells().contains("pulse")) return;
        boolean sigil = player.level().getBlockState(player.blockPosition().below()).is(SiteEcho.SIGIL.get());
        boolean core = state.hasSite() && player.level().dimension().location().toString().equals(state.dimension()) &&
                player.blockPosition().distSqr(new BlockPos(state.x()+14, state.y()+1, state.z()+5)) <= 25 &&
                player.level().getBlockState(new BlockPos(state.x()+14, state.y()+1, state.z()+5)).is(SiteEcho.CORE.get());
        boolean dark = player.level().getBrightness(LightLayer.BLOCK, player.blockPosition()) < 4
                && player.level().getBrightness(LightLayer.SKY, player.blockPosition()) < 4;
        float resonance = state.resonance() + (sigil || core ? 2.0f : 0.0f);
        float dissonance = state.dissonance() + (dark ? .25f : -.5f);
        state.setResources(resonance, dissonance);
    }
}
