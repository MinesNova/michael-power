package com.example.michaelpower;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Passive powers granted while holding the Sword of Michael (either hand). */
@Mod.EventBusSubscriber(modid = MichaelPowerMod.MODID)
public class ModEvents {

    private static final String FLIGHT_TAG = "michael_power_flight";

    private static boolean holdsSword(Player p) {
        return p.getMainHandItem().is(ModItems.SWORD_OF_MICHAEL.get())
                || p.getOffhandItem().is(ModItems.SWORD_OF_MICHAEL.get());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        CompoundTag data = player.getPersistentData();
        boolean grantedByUs = data.getBoolean(FLIGHT_TAG);
        ServerLevel level = player.serverLevel();

        if (holdsSword(player)) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                data.putBoolean(FLIGHT_TAG, true);
                player.onUpdateAbilities();
            }
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false));
            }
            // Halo above the head
            if (player.tickCount % 3 == 0) {
                SkillEffects.halo(level, player);
            }
            // Wings while flying
            if (player.getAbilities().flying && player.tickCount % 4 == 0) {
                SkillEffects.wings(level, player, 8, false);
            }
        } else if (grantedByUs) {
            data.putBoolean(FLIGHT_TAG, false);
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }

        // Aegis of Heaven aura
        if (level.getGameTime() < data.getLong(SkillEffects.AEGIS_TAG) && player.tickCount % 3 == 0) {
            SkillEffects.shell(level, player, 14, 1.7, player.tickCount * 0.1);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && holdsSword(player)) {
            event.setCanceled(true);
        }
    }
}
