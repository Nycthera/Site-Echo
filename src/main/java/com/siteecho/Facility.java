package com.siteecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Authored rooms. The original quest coordinates remain stable for existing saves. */
public final class Facility {
    private Facility() {}

    static void put(ServerLevel level, BlockPos origin, int x, int y, int z, Block block) {
        level.setBlock(origin.offset(x, y, z), block.defaultBlockState(), 3);
    }

    static void room(ServerLevel level, BlockPos origin, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            put(level, origin, x, 0, z, SiteEcho.TILE.get());
            for (int depth = 1; depth <= 4; depth++) {
                BlockPos below = origin.offset(x, -depth, z);
                if (!level.getBlockState(below).isAir() && !level.getBlockState(below).canBeReplaced()) break;
                level.setBlock(below, SiteEcho.TILE.get().defaultBlockState(), 3);
            }
            for (int y = 1; y <= 4; y++) {
                boolean wall = x == x0 || x == x1 || z == z0 || z == z1;
                put(level, origin, x, y, z, wall ? SiteEcho.PANEL.get() : Blocks.AIR);
            }
            put(level, origin, x, 5, z, SiteEcho.TILE.get());
        }
    }

    static void doorway(ServerLevel level, BlockPos origin, int x, int z) {
        for (int y = 1; y <= 2; y++) put(level, origin, x, y, z, Blocks.AIR);
        put(level, origin, x, 0, z, SiteEcho.HAZARD.get());
        put(level, origin, x, 3, z, SiteEcho.LAMP.get());
    }

    static ItemStack log(String title, String... text) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", title);
        tag.putString("author", "Officer Vale");
        ListTag pages = new ListTag();
        for (String page : text) pages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(page))));
        tag.put("pages", pages);
        return book;
    }

    static void chest(ServerLevel level, BlockPos origin, int x, int z, ItemStack... items) {
        put(level, origin, x, 1, z, Blocks.CHEST);
        if (level.getBlockEntity(origin.offset(x, 1, z)) instanceof ChestBlockEntity chest) {
            for (int i = 0; i < items.length; i++) chest.setItem(11 + i, items[i]);
            chest.setChanged();
        }
    }

    public static void build(ServerLevel level, BlockPos origin) {
        room(level, origin, 0, 0, 16, 10);
        room(level, origin, 1, -10, 7, 0); // Records wing
        room(level, origin, 1, 10, 7, 20); // Abandoned infirmary
        room(level, origin, 16, 2, 26, 8); // Generator annex
        doorway(level, origin, 0, 5);
        doorway(level, origin, 4, 0);
        doorway(level, origin, 4, 10);
        doorway(level, origin, 16, 5);

        // Continuous containment divider with a single sealed passage.
        for (int z = 1; z <= 9; z++) for (int y = 1; y <= 4; y++) {
            put(level, origin, 8, y, z, z == 5 ? SiteEcho.PANEL.get() : Blocks.IRON_BARS);
        }
        put(level, origin, 8, 3, 5, SiteEcho.LAMP.get());
        for (int x = 1; x <= 15; x++) put(level, origin, x, 0, 5, SiteEcho.HAZARD.get());
        for (int x : new int[]{2, 6, 10, 14}) {
            put(level, origin, x, 4, 2, SiteEcho.LAMP.get());
            put(level, origin, x, 4, 8, SiteEcho.VENT.get());
        }
        chest(level, origin, 4, 3, new ItemStack(SiteEcho.KEYCARD.get()), log("Site Echo: Last Log",
                "DAY 41\n\nThe core speaks with our voices. The recorder runs even when the power is off.",
                "FINAL ENTRY\n\nMy keycard is in this cache. Open the inner seal, silence the breach, then recover the core. Do not answer when it calls your name."));
        level.setBlock(origin.offset(7, 1, 4), SiteEcho.CONSOLE.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.WEST), 3);
        put(level, origin, 14, 1, 5, SiteEcho.CORE.get());
        put(level, origin, 13, 0, 5, SiteEcho.SIGIL.get());
        put(level, origin, 14, 0, 4, SiteEcho.SIGIL.get());
        put(level, origin, 14, 0, 6, SiteEcho.SIGIL.get());

        // A narrow archive aisle ends at a recording that contradicts the first log.
        for (int z = -8; z <= -2; z += 2) for (int y = 1; y <= 2; y++) {
            put(level, origin, 2, y, z, SiteEcho.ARCHIVE.get());
            put(level, origin, 6, y, z, SiteEcho.ARCHIVE.get());
        }
        put(level, origin, 4, 4, -5, SiteEcho.LAMP.get());
        chest(level, origin, 4, -8, log("Recording 00",
                "RECORDING 00\n\nTomorrow, an investigator will arrive. We have already recorded their footsteps.",
                "The signal is not a message. It is a memory looking for someone to remember it."),
                new ItemStack(SiteEcho.TUNING_FORK.get()));

        // Empty examination benches and an unplugged monitor suggest a hurried evacuation.
        for (int z : new int[]{13, 17}) {
            put(level, origin, 2, 1, z, Blocks.SMOOTH_QUARTZ_SLAB);
            put(level, origin, 3, 1, z, Blocks.SMOOTH_QUARTZ_SLAB);
            put(level, origin, 6, 2, z, SiteEcho.VENT.get());
        }
        put(level, origin, 4, 4, 15, SiteEcho.LAMP.get());
        chest(level, origin, 5, 18, log("Intake Record",
                "INTAKE RECORD\n\nNo injuries. No fever. Every patient reports the same dream: a room with one empty chair.",
                "We removed the chairs. The patients began standing in circles."));
        for (int x = 19; x <= 24; x += 2) {
            put(level, origin, x, 1, 3, SiteEcho.VENT.get());
            put(level, origin, x, 2, 3, SiteEcho.VENT.get());
            put(level, origin, x, 1, 7, SiteEcho.TILE.get());
        }
        put(level, origin, 21, 4, 5, SiteEcho.LAMP.get());
        put(level, origin, 23, 1, 7, Blocks.REDSTONE_BLOCK);
        put(level, origin, 12, 0, 7, Blocks.CRACKED_DEEPSLATE_TILES);
        put(level, origin, 13, 1, 8, Blocks.COBWEB);
    }

    /** Standalone, explorable structure; its log foreshadows the main site's story. */
    public static void buildRelay(ServerLevel level, BlockPos origin) {
        room(level, origin, 0, 0, 8, 8);
        doorway(level, origin, 0, 4);
        for (int z = 1; z <= 7; z++) {
            put(level, origin, 9, 0, z, SiteEcho.HAZARD.get());
            put(level, origin, 10, 0, z, SiteEcho.TILE.get());
        }
        for (int y = 1; y <= 10; y++) put(level, origin, 9, y, 4, Blocks.IRON_BARS);
        for (int z = 2; z <= 6; z++) put(level, origin, 9, 8, z, Blocks.IRON_BARS);
        put(level, origin, 9, 11, 4, SiteEcho.LAMP.get());
        for (int x = 2; x <= 6; x++) put(level, origin, x, 1, 7, SiteEcho.ARCHIVE.get());
        put(level, origin, 6, 2, 7, SiteEcho.VENT.get());
        put(level, origin, 3, 4, 4, SiteEcho.LAMP.get());
        put(level, origin, 2, 1, 1, Blocks.COBWEB);
        chest(level, origin, 5, 2, log("Relay Nine",
                "RELAY NINE\n\nThe station has no power. The antenna is still transmitting.",
                "We traced it to Site Echo. Every time we cut the wire, the signal comes back closer."),
                new ItemStack(Items.REDSTONE, 4));
    }
}
