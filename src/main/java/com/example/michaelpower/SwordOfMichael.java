package com.example.michaelpower;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SwordOfMichael extends SwordItem {

    public SwordOfMichael() {
        super(Tiers.NETHERITE, 5, -2.2F,
                new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    // Not calling super means the sword never loses durability.
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.setSecondsOnFire(10);
        if (target.getMobType() == MobType.UNDEAD) {
            target.invulnerableTime = 0;
            target.hurt(attacker.damageSources().magic(), 8.0F);
        }
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        return true;
    }

    /** Right-click: cast the skill currently chosen on the skill wheel. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level instanceof ServerLevel server && player instanceof ServerPlayer sp) {
            CompoundTag data = sp.getPersistentData();
            Skill skill = Skill.byIndex(data.getInt(Skill.TAG));
            String key = "michael_power_cd_" + skill.id;
            long now = server.getGameTime();
            long end = data.getLong(key);

            if (now < end) {
                long secs = (end - now + 19) / 20;
                sp.displayClientMessage(
                        Component.translatable("message.michael_power.cooldown", skill.displayName(), secs), true);
                return InteractionResultHolder.fail(stack);
            }

            data.putLong(key, now + skill.cooldownTicks);
            SkillEffects.cast(skill, sp, server);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 4; i++) {
            tooltip.add(Component.translatable("tooltip.michael_power.sword." + i));
        }
    }
}
