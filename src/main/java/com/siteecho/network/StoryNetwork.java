package com.siteecho.network;

import com.siteecho.SiteEcho;
import com.siteecho.story.StoryCapabilities;
import com.siteecho.story.StoryNbt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.Optional;
import java.util.function.Supplier;

/** Only server-to-client messages: the client cannot grant chapters, resources or rewards. */
public final class StoryNetwork {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SiteEcho.ID, "story"), () -> VERSION, VERSION::equals, VERSION::equals);
    private StoryNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, Snapshot.class, Snapshot::encode, Snapshot::decode, Snapshot::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(1, Cue.class, Cue::encode, Cue::decode, Cue::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sync(ServerPlayer player, boolean openJournal) {
        var state = StoryCapabilities.get(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Snapshot(StoryNbt.write(state), openJournal));
        state.markClean();
    }

    public static void cue(ServerPlayer player, int cue) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Cue(cue));
    }

    private record Snapshot(CompoundTag data, boolean openJournal) {
        static void encode(Snapshot packet, FriendlyByteBuf buffer) { buffer.writeNbt(packet.data); buffer.writeBoolean(packet.openJournal); }
        static Snapshot decode(FriendlyByteBuf buffer) {
            CompoundTag data = buffer.readNbt();
            return new Snapshot(data == null ? new CompoundTag() : data, buffer.readBoolean());
        }
        static void handle(Snapshot packet, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.siteecho.client.ClientStoryState.accept(packet.data, packet.openJournal)));
            context.get().setPacketHandled(true);
        }
    }

    private record Cue(int id) {
        static void encode(Cue cue, FriendlyByteBuf buffer) { buffer.writeVarInt(cue.id); }
        static Cue decode(FriendlyByteBuf buffer) { return new Cue(buffer.readVarInt()); }
        static void handle(Cue cue, Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.siteecho.client.ClientStoryState.playCue(cue.id)));
            context.get().setPacketHandled(true);
        }
    }
}
