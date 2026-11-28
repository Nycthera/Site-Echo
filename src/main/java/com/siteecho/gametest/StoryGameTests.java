package com.siteecho.gametest;

import com.siteecho.Facility;
import com.siteecho.SiteEcho;
import com.siteecho.story.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import com.siteecho.magic.SpellReload;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(SiteEcho.ID)
@PrefixGameTestTemplate(false)
public final class StoryGameTests {
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void facilityHasReachableObjectives(GameTestHelper helper) {
        BlockPos base = new BlockPos(2, 1, 11);
        Facility.build(helper.getLevel(), helper.absolutePos(base));
        helper.assertBlockPresent(SiteEcho.CONSOLE.get(), base.offset(7,1,4));
        helper.assertBlockPresent(SiteEcho.CORE.get(), base.offset(14,1,5));
        helper.assertTrue(helper.getLevel().getBlockState(helper.absolutePos(base.offset(7,1,5))).isAir(),
                "Console must leave the entrance approach clear");
        var chest = helper.getLevel().getBlockEntity(helper.absolutePos(base.offset(4,1,3)));
        helper.assertTrue(chest instanceof ChestBlockEntity && ((ChestBlockEntity) chest).getItem(11).is(SiteEcho.KEYCARD.get()),
                "Security cache must contain a usable keycard");
        helper.assertTrue(!SiteEcho.CONSOLE.get().defaultBlockState().canOcclude(), "Console must not hide the floor around its partial model");
        helper.assertTrue(!SiteEcho.CORE.get().defaultBlockState().canOcclude(), "Core must not hide neighboring faces");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void progressSurvivesInvalidatedPlayerClone(GameTestHelper helper) {
        Player oldPlayer = helper.makeMockPlayer();
        Player newPlayer = helper.makeMockPlayer();
        StoryProgress oldState = StoryCapabilities.get(oldPlayer);
        StoryCapabilities.get(newPlayer);
        oldState.initialize();
        oldState.bindSite("minecraft:overworld", 8,64,8);
        oldState.advance(StoryTrigger.TRACE_SIGNAL);
        oldState.unlockCodex("vale_log");
        oldPlayer.invalidateCaps();
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.Clone(newPlayer, oldPlayer, true));
        StoryProgress copied = StoryCapabilities.get(newPlayer);
        helper.assertTrue(copied.chapter() == StoryChapter.SECURITY && copied.codex().contains("vale_log"),
                "Invalidating the original player must not erase story progress at respawn");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void pulseRevealsAndCharges(GameTestHelper helper) {
        var player = helper.makeMockPlayer();
        BlockPos pos = helper.absolutePos(new BlockPos(3, 2, 3));
        player.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SiteEcho.TUNING_FORK.get()));
        var target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(5, 2, 3));
        var state = StoryCapabilities.get(player);
        helper.assertTrue(SpellReload.pulse().resonanceCost() == 20, "Pulse data was not loaded");
        SiteEcho.TUNING_FORK.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(target.hasEffect(MobEffects.GLOWING), "Pulse must reveal a nearby creature");
        helper.assertTrue(state.resonance() == 80 && state.dissonance() == 8, "Pulse must apply both costs");
        helper.assertTrue(state.learnedSpells().contains("pulse"), "First cast must unlock its codex entry");
        helper.assertTrue(player.getCooldowns().isOnCooldown(SiteEcho.TUNING_FORK.get()), "Casting must set a cooldown");
        helper.succeed();
    }
}
