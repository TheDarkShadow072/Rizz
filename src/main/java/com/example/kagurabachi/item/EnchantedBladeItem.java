package com.example.kagurabachi.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Base for Enchanted Blades. Sneak + right-click cycles the technique,
 * right-click uses the selected technique.
 */
public abstract class EnchantedBladeItem extends SwordItem {

    protected EnchantedBladeItem(Tier tier, int attackDamage, float attackSpeed, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
    }

    protected abstract String[] modeNames();

    protected abstract int cooldownFor(int mode);

    protected abstract void activate(int mode, ServerLevel level, ServerPlayer player,
                                     ItemStack stack, InteractionHand hand);

    public int getMode(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        int mode = tag == null ? 0 : tag.getInt("Mode");
        return Math.floorMod(mode, modeNames().length);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            int next = (getMode(stack) + 1) % modeNames().length;
            stack.getOrCreateTag().putInt("Mode", next);
            if (!level.isClientSide) {
                player.displayClientMessage(Component.literal("Technique: " + modeNames()[next]), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel
                && player instanceof ServerPlayer serverPlayer) {
            int mode = getMode(stack);
            activate(mode, serverLevel, serverPlayer, stack, hand);
            player.getCooldowns().addCooldown(this, cooldownFor(mode));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Technique: " + modeNames()[getMode(stack)]));
        tooltip.add(Component.literal("Sneak + right-click to switch"));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
