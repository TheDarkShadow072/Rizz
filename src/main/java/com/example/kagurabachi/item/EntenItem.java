package com.example.kagurabachi.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Enten, Chihiro's blade. Three goldfish techniques:
 * Kuro (wide spirit-energy slash), Aka (catch and return attacks), Nishiki (full-body boost).
 */
public class EntenItem extends EnchantedBladeItem {
    public static final String AKA_KEY = "kagurabachi_aka_until";
    private static final String[] MODES = {"Kuro", "Aka", "Nishiki"};

    public EntenItem(Tier tier, int attackDamage, float attackSpeed, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
    }

    @Override
    protected String[] modeNames() {
        return MODES;
    }

    @Override
    protected int cooldownFor(int mode) {
        return switch (mode) {
            case 0 -> 40;
            case 1 -> 200;
            default -> 400;
        };
    }

    @Override
    protected void activate(int mode, ServerLevel level, ServerPlayer player,
                            ItemStack stack, InteractionHand hand) {
        switch (mode) {
            case 0 -> kuro(level, player);
            case 1 -> aka(level, player);
            default -> nishiki(level, player);
        }
        stack.hurtAndBreak(2, player, broken -> broken.broadcastBreakEvent(hand));
    }

    /** Kuro: broad slash in front of the player. */
    private void kuro(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 eye = player.getEyePosition();
        AABB area = player.getBoundingBox().inflate(6.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                other -> other != player && other.isAlive())) {
            Vec3 to = target.position().add(0.0D, target.getBbHeight() / 2.0D, 0.0D).subtract(eye);
            double dist = to.length();
            if (dist < 0.001D || dist > 6.0D) {
                continue;
            }
            if (to.normalize().dot(look) > 0.6D) {
                target.hurt(level.damageSources().playerAttack(player), 12.0F);
            }
        }
        for (int i = 1; i <= 6; i++) {
            Vec3 point = eye.add(look.scale(i));
            level.sendParticles(ParticleTypes.SPLASH, point.x, point.y - 0.3D, point.z,
                    12, 0.4D, 0.4D, 0.4D, 0.1D);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.9F);
    }

    /** Aka: for 3 seconds, hits taken from creatures are returned with extra damage. */
    private void aka(ServerLevel level, ServerPlayer player) {
        player.getPersistentData().putLong(AKA_KEY, level.getGameTime() + 60L);
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 1.0D,
                player.getZ(), 10, 0.5D, 0.5D, 0.5D, 0.0D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.5F);
    }

    /** Nishiki: spirit energy cloak that boosts the body, at a cost. */
    private void nishiki(ServerLevel level, ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
        level.sendParticles(ParticleTypes.BUBBLE_POP, player.getX(), player.getY() + 1.0D,
                player.getZ(), 30, 0.5D, 0.8D, 0.5D, 0.05D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
