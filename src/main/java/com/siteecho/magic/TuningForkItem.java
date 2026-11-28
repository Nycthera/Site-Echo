package com.siteecho.magic;

import com.siteecho.story.StoryCapabilities;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Reusable Pulse tool; all gameplay and cost decisions run on the server. */
public final class TuningForkItem extends Item {
    public TuningForkItem(Properties properties) { super(properties); }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(held);
        var state = StoryCapabilities.get(player);
        var spell = SpellReload.pulse();
        if (!spell.tryCast(state)) {
            player.displayClientMessage(Component.translatable("magic.siteecho.low_resonance"), true);
            return InteractionResultHolder.fail(held);
        }
        boolean first = !state.learnedSpells().contains("pulse");
        state.learnSpell("pulse");
        if (first) player.sendSystemMessage(Component.translatable("magic.siteecho.learned_pulse"));
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(spell.radius()), entity -> entity != player && entity.isAlive()
                        && entity.distanceToSqr(player) <= spell.radius() * spell.radius())) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, spell.durationTicks(), 0, false, false, true), player);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, .8f, 1.1f);
        player.getCooldowns().addCooldown(this, spell.cooldownTicks());
        return InteractionResultHolder.consume(held);
    }
}
