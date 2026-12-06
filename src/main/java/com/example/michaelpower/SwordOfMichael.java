package com.example.michaelpower;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

public class SwordOfMichael extends SwordItem {

    private static final double SMITE_RADIUS = 14.0;
    private static final float SMITE_DAMAGE = 30.0F;
    private static final int SMITE_COOLDOWN_TICKS = 200; // 10 seconds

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

    /** Right-click: Holy Smite. Lightning + fire + big damage on every hostile mob nearby. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (level instanceof ServerLevel server) {
            AABB area = player.getBoundingBox().inflate(SMITE_RADIUS);
            List<LivingEntity> targets = server.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e != player && e.isAlive() && e instanceof Enemy);

            for (LivingEntity target : targets) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(server);
                if (bolt != null) {
                    bolt.moveTo(target.position());
                    bolt.setVisualOnly(true);
                    server.addFreshEntity(bolt);
                }
                target.setSecondsOnFire(15);
                target.invulnerableTime = 0;
                target.hurt(player.damageSources().indirectMagic(player, player), SMITE_DAMAGE);
            }

            // Ring of holy fire around the player
            for (int i = 0; i < 72; i++) {
                double angle = Math.toRadians(i * 5);
                double dx = Math.cos(angle);
                double dz = Math.sin(angle);
                server.sendParticles(ParticleTypes.FLAME,
                        player.getX() + dx, player.getY() + 0.2, player.getZ() + dz,
                        0, dx, 0.05, dz, 0.4);
                server.sendParticles(ParticleTypes.END_ROD,
                        player.getX() + dx * 0.5, player.getY() + 1.0, player.getZ() + dz * 0.5,
                        0, dx, 0.2, dz, 0.2);
            }
            server.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                    SoundSource.PLAYERS, 1.0F, 1.6F);
            server.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.PLAYERS, 0.8F, 1.0F);
        }

        player.getCooldowns().addCooldown(this, SMITE_COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 1; i <= 4; i++) {
            tooltip.add(Component.translatable("tooltip.michael_power.sword." + i));
        }
    }
}
