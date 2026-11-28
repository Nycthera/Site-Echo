package com.siteecho.client;

import com.siteecho.SiteEcho;
import com.siteecho.core.SiteConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SiteEcho.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ResonanceOverlay {
    private ResonanceOverlay() {}
    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("resonance", (gui, graphics, partialTick, width, height) -> {
            var client = Minecraft.getInstance();
            var state = ClientStoryState.get();
            if (client.player == null || client.options.hideGui || client.player.isSpectator() ||
                    !SiteConfig.SHOW_METERS.get() || !state.learnedSpells().contains("pulse")) return;
            int x = 8, y = height - 46, bar = 70;
            graphics.drawString(client.font, Component.translatable("hud.siteecho.resonance"), x, y, 0xC6F6F2, true);
            graphics.fill(x, y+10, x+bar, y+14, 0xB0102025);
            graphics.fill(x, y+10, x+(int)(bar*state.resonance()/100), y+14, 0xFF43D0D3);
            graphics.drawString(client.font, Component.translatable("hud.siteecho.dissonance"), x, y+17, 0xF2D0A9, true);
            graphics.fill(x, y+27, x+bar, y+31, 0xB0102025);
            graphics.fill(x, y+27, x+(int)(bar*state.dissonance()/100), y+31, 0xFFFFA65B);
        });
    }
}
