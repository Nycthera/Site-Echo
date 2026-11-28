package com.siteecho.client;

import com.siteecho.SiteEcho;
import com.siteecho.core.SiteConfig;
import com.siteecho.story.StoryNbt;
import com.siteecho.story.StoryProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SiteEcho.ID, value = Dist.CLIENT)
public final class ClientStoryState {
    private static StoryProgress state = new StoryProgress();
    private ClientStoryState() {}
    public static StoryProgress get() { return state; }
    public static void accept(CompoundTag data, boolean openJournal) {
        state = StoryNbt.read(data);
        Minecraft minecraft = Minecraft.getInstance();
        if (openJournal && minecraft.player != null) minecraft.setScreen(new CodexScreen());
    }
    public static void playCue(int id) {
        var player = Minecraft.getInstance().player;
        if (player == null || !SiteConfig.AMBIENT_AUDIO.get()) return;
        if (id == 0) player.playSound(SoundEvents.AMBIENT_CAVE.value(), .35f, .75f);
        if (id == 1) player.playSound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), .3f, .5f);
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { state = new StoryProgress(); }
}
