package com.example.kagurabachi.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Kuregumo, Sojo's blade. Weather techniques:
 * Kou (water burst), Yui (ice), Mei (lightning).
 */
public class KuregumoItem extends EnchantedBladeItem {
    private static final String[] MODES = {"Kou", "Yui", "Mei"};

    public KuregumoItem(Tier tier, int attackDamage, float attackSpeed, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
    }

    @Override
    protected String[] modeNames() {
        return MODES;
    }

    @Override
    protected int cooldownFor(int mode) {
        return switch (mode) {
            case 0 -> 60;
            case 1 -> 80;
            default -> 200;
        };
    }

    @Override
    protected void activate(int mode, ServerLevel level, ServerPlayer player,
                            ItemStack stack, InteractionHand hand) {
        switch (mode) {
            case 0 -> kou(level, player);
            case 1 -> yui(level, player);
            default -> mei(level, player);
        }
        stack.hurtAndBreak(2, player, broken -> broken.broadcastBreakEvent(hand));
    }

    /** Kou: a burst of water around the player that shoves enemies back and slows them. */
    private void kou(ServerLevel level, ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(5.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                other -> other != player && other.isAlive())) {
            target.hurt(level.damageSources().playerAttack(player), 4.0F);
            target.knockback(1.2D, player.getX() - target.getX(), player.getZ() - target.getZ());
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        }
        level.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + 1.0D, player.getZ(),
                80, 2.5D, 0.8D, 2.5D, 0.2D);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 1.5F, 0.8F);
    }

    /** Yui: ice that freezes and heavily slows enemies in front of the player. */
    private void yui(ServerLevel level, ServerPlayer player) {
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
            if (to.normalize().dot(look) > 0.5D) {
                target.hurt(level.damageSources().playerAttack(player), 6.0F);
                target.setTicksFrozen(target.getTicksRequiredToFreeze() + 120);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3));
            }
        }
        for (int i = 1; i <= 6; i++) {
            Vec3 point = eye.add(look.scale(i));
            level.sendParticles(ParticleTypes.SNOWFLAKE, point.x, point.y - 0.3D, point.z,
                    15, 0.5D, 0.5D, 0.5D, 0.02D);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    /** Mei: lightning strikes the creature you're aiming at, or the spot you're looking at. */
    private void mei(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 eye = player.getEyePosition();
        AABB area = player.getBoundingBox().inflate(20.0D);

        LivingEntity best = null;
        double bestDot = 0.96D;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                other -> other != player && other.isAlive())) {
            Vec3 to = target.position().add(0.0D, target.getBbHeight() / 2.0D, 0.0D).subtract(eye);
            double dist = to.length();
            if (dist < 1.0D || dist > 20.0D) {
                continue;
            }
            double dot = to.normalize().dot(look);
            if (dot > bestDot) {
                bestDot = dot;
                best = target;
            }
        }

        Vec3 strikePos;
        if (best != null) {
            strikePos = best.position();
        } else {
            strikePos = level.clip(new ClipContext(eye, eye.add(look.scale(20.0D)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        }

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(strikePos.x, strikePos.y, strikePos.z);
            bolt.setCause(player);
            level.addFreshEntity(bolt);
        }
    }
}
