package com.siteecho.story;

import com.siteecho.SiteEcho;
import com.siteecho.network.StoryNetwork;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = SiteEcho.ID)
public final class StoryCapabilities {
    public static final Capability<StoryProgress> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
    // Keep direct access during Clone, when Forge may already have invalidated the old LazyOptional.
    // Weak keys and a value that holds no Player reference prevent retaining disconnected players.
    private static final Map<Player, StoryProgress> ATTACHED = Collections.synchronizedMap(new WeakHashMap<>());
    private StoryCapabilities() {}
    public static void register(RegisterCapabilitiesEvent event) { event.register(StoryProgress.class); }

    public static StoryProgress get(Player player) {
        return player.getCapability(CAPABILITY).orElseThrow(() -> new IllegalStateException("Missing Site Echo story capability"));
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player player)) return;
        Provider provider = new Provider();
        ATTACHED.put(player, provider.state);
        event.addCapability(new ResourceLocation(SiteEcho.ID, "story_progress"), provider);
        event.addListener(provider::invalidate);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        StoryProgress previous = ATTACHED.get(event.getOriginal());
        if (previous != null) get(event.getEntity()).copyFrom(previous);
        else StoryNbt.migrateLegacy(get(event.getEntity()), event.getOriginal().getPersistentData());
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            StoryNbt.migrateLegacy(get(player), player.getPersistentData());
            EncounterRecords.apply(player);
            StoryNetwork.sync(player, false);
        }
    }
    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) StoryNetwork.sync(player, false);
    }
    @SubscribeEvent
    public static void dimensionChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) StoryNetwork.sync(player, false);
    }
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player
                && player.tickCount % 20 == 0 && get(player).dirty()) StoryNetwork.sync(player, false);
    }

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final StoryProgress state = new StoryProgress();
        private final LazyOptional<StoryProgress> optional = LazyOptional.of(() -> state);
        @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return cap == CAPABILITY ? optional.cast() : LazyOptional.empty();
        }
        @Override public CompoundTag serializeNBT() { return StoryNbt.write(state); }
        @Override public void deserializeNBT(CompoundTag nbt) { state.copyFrom(StoryNbt.read(nbt)); }
        void invalidate() { optional.invalidate(); }
    }
}
