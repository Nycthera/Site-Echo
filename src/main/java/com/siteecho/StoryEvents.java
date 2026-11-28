package com.siteecho;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import com.siteecho.story.*;
import com.siteecho.network.StoryNetwork;
import com.siteecho.core.SiteConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SiteEcho.ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StoryEvents {
    private static final String OWNER = "siteecho_owner";
    private static final TagKey<net.minecraft.world.item.Item> KEYCARDS = TagKey.create(Registries.ITEM, new ResourceLocation(SiteEcho.ID, "keycards"));
    private static final TagKey<EntityType<?>> ANOMALIES = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(SiteEcho.ID, "breach_entities"));

    private StoryEvents() {}

    private static StoryProgress progress(Player player) { return StoryCapabilities.get(player); }
    private static StoryChapter chapter(Player player) { return progress(player).chapter(); }
    private static BlockPos origin(Player player) {
        StoryProgress state = progress(player);
        return new BlockPos(state.x(), state.y(), state.z());
    }
    private static boolean inSiteDimension(Player player) {
        return progress(player).hasSite() && player.level().dimension().location().toString().equals(progress(player).dimension());
    }
    private static void say(Player player, String message) { player.sendSystemMessage(Component.literal("[Site Echo] " + message)); }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> commands = event.getDispatcher();
        commands.register(Commands.literal("siteecho")
                .then(Commands.literal("start").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    start(player);
                    return 1;
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    showStatus(ctx.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("structure").requires(source -> source.hasPermission(2))
                        .then(Commands.literal("relay").executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            BlockPos site = SitePlacement.find(player, true);
                            if (site == null) return 0;
                            Facility.buildRelay(player.serverLevel(), site);
                            say(player, "Relay Nine located at " + site.getX() + ", " + (site.getY() + 1) + ", " + (site.getZ() + 4) + ".");
                            return 1;
                        }))));
    }

    public static void start(ServerPlayer player) {
        if (chapter(player) != StoryChapter.PROLOGUE) {
            say(player, "Your investigation is already active. Use the field journal for your next objective.");
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(Level.OVERWORLD)) {
            say(player, "The signal can only be traced from the Overworld.");
            return;
        }
        BlockPos site = SitePlacement.find(player, false);
        if (site == null) return;
        Facility.build(level, site);
        progress(player).bindSite(level.dimension().location().toString(), site.getX(), site.getY(), site.getZ());
        progress(player).advance(StoryTrigger.TRACE_SIGNAL);
        progress(player).unlockCodex("signal");
        give(player, new ItemStack(SiteEcho.JOURNAL.get()));
        say(player, "Emergency transmission: Site Echo went silent. Facility entrance: "
                + site.getX() + ", " + (site.getY() + 1) + ", " + (site.getZ() + 5) + ".");
        say(player, "Find the security cache. The last officer left a keycard inside.");
    }

    public static void showStatus(Player player) {
        player.sendSystemMessage(Component.translatable(chapter(player).objectiveKey()));
        if (progress(player).hasSite()) {
            BlockPos site = origin(player);
            say(player, "Site coordinates: " + site.getX() + ", " + site.getY() + ", " + site.getZ() + ".");
        }
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.addItem(stack)) player.drop(stack, false);
    }

    public static void useConsole(Player player, BlockPos pos) {
        // Accept the previous console position so existing saves remain playable.
        if (!inSiteDimension(player) || !(pos.equals(origin(player).offset(7, 1, 4))
                || pos.equals(origin(player).offset(7, 1, 5)))) {
            say(player, "This console does not recognize your investigation.");
            return;
        }
        if (chapter(player) == StoryChapter.SECURITY) {
            if (!(player.getMainHandItem().is(SiteEcho.KEYCARD.get()) || (SiteConfig.SCP_COMPAT.get() && player.getMainHandItem().is(KEYCARDS)))) {
                say(player, "Access denied. Hold the security keycard in your main hand.");
                return;
            }
            if (player.level().getDifficulty() == Difficulty.PEACEFUL) {
                say(player, "Set the difficulty to Easy, Normal, or Hard before opening the containment seal.");
                return;
            }
            if (!progress(player).advance(StoryTrigger.OPEN_SEAL)) return;
            ServerLevel level = (ServerLevel) player.level();
            BlockPos site = origin(player);
            for (int y = 1; y <= 2; y++) for (int z = 4; z <= 6; z++) {
                level.setBlock(site.offset(8, y, z), Blocks.AIR.defaultBlockState(), 3);
            }
            say(player, "Access granted. The inner seal is open. Something heard it.");
            ((ServerPlayer) player).playNotifySound(SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, .65f, .65f);
            spawnAnomaly((ServerPlayer) player);
        } else if (chapter(player) == StoryChapter.BREACH) {
            spawnAnomaly((ServerPlayer) player);
        } else {
            say(player, "Security log: Site Echo was transmitting from inside the core. It wanted to be found.");
        }
    }

    private static void spawnAnomaly(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            say(player, "Set the difficulty above Peaceful to recover the encounter.");
            return;
        }
        if (progress(player).encounter() != null) {
            for (ServerLevel dimension : player.server.getAllLevels()) {
                Entity previous = dimension.getEntity(progress(player).encounter());
                if (previous != null && previous.isAlive()) {
                    say(player, "The anomaly is still active at " + previous.blockPosition().toShortString() + ".");
                    return;
                }
            }
        }
        BlockPos at = origin(player).offset(12, 1, 5);
        AABB chamber = new AABB(origin(player)).inflate(20);
        var existing = level.getEntitiesOfClass(Mob.class, chamber,
                mob -> mob.isAlive() && player.getUUID().toString().equals(mob.getPersistentData().getString(OWNER))
                        && (progress(player).encounter() == null || mob.getUUID().equals(progress(player).encounter())));
        if (!existing.isEmpty()) {
            progress(player).setEncounter(existing.get(0).getUUID());
            say(player, "The anomaly is still in the site.");
            return;
        }
        EntityType<?> type = EntityType.VINDICATOR;
        for (Holder<EntityType<?>> holder : BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(ANOMALIES)) {
            if (!SiteConfig.SCP_COMPAT.get()) break;
            type = holder.value();
            break;
        }
        Entity entity = type.create(level);
        if (!(entity instanceof Mob)) entity = EntityType.VINDICATOR.create(level);
        if (!(entity instanceof Mob mob)) return;
        mob.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
        mob.setCustomName(Component.literal("Echo Breach"));
        mob.setCustomNameVisible(true);
        mob.getPersistentData().putString(OWNER, player.getUUID().toString());
        mob.setPersistenceRequired();
        if (mob.getType() == EntityType.VINDICATOR) mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        if (!level.addFreshEntity(mob)) {
            say(player, "The breach could not materialize. Use the console to try again.");
            return;
        }
        progress(player).setEncounter(mob.getUUID());
        say(player, "Containment failure. Defeat Echo Breach, then approach the core.");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        String owner = event.getEntity().getPersistentData().getString(OWNER);
        if (owner.isEmpty()) return;
        try {
            java.util.UUID investigator = java.util.UUID.fromString(owner);
            EncounterRecords.get(level.getServer()).record(investigator, event.getEntity().getUUID());
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(investigator);
            if (player != null) EncounterRecords.apply(player);
        } catch (IllegalArgumentException ignored) {
            // Ignore malformed external entity tags rather than breaking the death event.
        }
    }

    public static void useCore(Player player, BlockPos pos) {
        if (!inSiteDimension(player) || !pos.equals(origin(player).offset(14, 1, 5))) {
            say(player, "The core is dormant.");
        } else if (chapter(player) == StoryChapter.SECURITY || chapter(player) == StoryChapter.BREACH) {
            say(player, "The core is shielded by the breach entity.");
        } else if (progress(player).advance(StoryTrigger.RECOVER_CORE)) {
            give(player, new ItemStack(SiteEcho.BLADE.get()));
            say(player, "Transmission recovered: 'We did not lose contact. We became the signal.'");
            say(player, "Chapter II complete. You recovered the Resonance Blade. The archive has more names to reveal.");
        } else {
            say(player, "The recovered signal whispers from the blade. Site Echo is quiet—for now.");
        }
    }

    @SubscribeEvent
    public static void ambience(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 40 != 0 || (chapter(player) != StoryChapter.SECURITY && chapter(player) != StoryChapter.BREACH)
                || !inSiteDimension(player)) return;
        BlockPos relative = player.blockPosition().subtract(origin(player));
        if (relative.getX() < 0 || relative.getX() > 26 || relative.getZ() < -10 || relative.getZ() > 20
                || relative.getY() < 1 || relative.getY() > 5) return;
        if (progress(player).markScene("arrival")) {
            StoryNetwork.cue(player, 0);
            say(player, "Your radio clicks on. Three footsteps. Then silence.");
        }
        if (relative.getZ() < -2 && progress(player).markScene("archive")) {
            StoryNetwork.cue(player, 1);
            say(player, "A recording starts between the shelves: 'We remember you.'");
        }
    }

    @SubscribeEvent
    public static void readLog(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.getItemStack().is(Items.WRITTEN_BOOK)
                || event.getItemStack().getTag() == null) return;
        String entry = switch (event.getItemStack().getTag().getString("title")) {
            case "Site Echo: Last Log" -> "vale_log";
            case "Recording 00" -> "recording_00";
            case "Intake Record" -> "intake";
            case "Relay Nine" -> "relay";
            default -> "";
        };
        if (!entry.isEmpty()) progress(player).unlockCodex(entry);
    }
}
