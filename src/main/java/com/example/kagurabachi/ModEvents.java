package com.example.kagurabachi;

import com.example.kagurabachi.item.EntenItem;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = KagurabachiMod.MODID)
public class ModEvents {

    /** Enten's Aka: while active, attacks against the player are caught and returned. */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }
        long until = player.getPersistentData().getLong(EntenItem.AKA_KEY);
        if (until <= player.level().getGameTime()) {
            return;
        }
        Entity source = event.getSource().getEntity();
        if (source instanceof LivingEntity attacker && attacker != player) {
            float amount = event.getAmount();
            event.setCanceled(true);
            attacker.hurt(player.damageSources().magic(), amount * 1.5F);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.0F, 1.2F);
        }
    }
}
