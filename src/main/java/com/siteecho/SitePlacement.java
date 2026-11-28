package com.siteecho;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Check the complete footprint before changing any blocks. */
final class SitePlacement {
    private SitePlacement() {}

    static BlockPos find(ServerPlayer player, boolean relay) {
        var level = player.serverLevel();
        if (!level.dimension().equals(Level.OVERWORLD)) return fail(player, "Return to the Overworld to trace the signal.");
        BlockPos near = player.blockPosition().offset(12, 0, -5);
        int minZ = relay ? 0 : -10, maxZ = relay ? 8 : 20;
        int maxX = relay ? 10 : 26, height = relay ? 12 : 5;
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int x = 0; x <= maxX; x++) for (int z = minZ; z <= maxZ; z++) {
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, near.getX() + x, near.getZ() + z);
            low = Math.min(low, ground);
            high = Math.max(high, ground);
            if (!level.getFluidState(new BlockPos(near.getX() + x, ground - 1, near.getZ() + z)).isEmpty()) {
                return fail(player, "The signal is unstable here. Find dry, flat ground with space to the east.");
            }
        }
        if (high - low > 3 || Math.abs(high - player.getBlockY()) > 6 || high + height >= level.getMaxBuildHeight()) {
            return fail(player, "Find flatter, open ground. The site needs " + (maxX + 1) + " by " + (maxZ - minZ + 1) + " clear blocks to the east.");
        }
        BlockPos origin = new BlockPos(near.getX(), high, near.getZ());
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(0, 0, minZ), origin.offset(maxX, height, maxZ))) {
            if (!level.getWorldBorder().isWithinBounds(p) || level.getBlockEntity(p) != null ||
                    !(level.getBlockState(p).isAir() || level.getBlockState(p).canBeReplaced())) {
                return fail(player, "The site would overlap existing blocks. Move to a clear area and try again.");
            }
        }
        return origin;
    }

    private static BlockPos fail(ServerPlayer player, String reason) {
        player.sendSystemMessage(Component.literal("[Site Echo] " + reason));
        return null;
    }
}
