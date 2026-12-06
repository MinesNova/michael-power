package com.example.michaelpower;

import net.minecraft.nbt.CompoundTag;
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
        } else if (grantedByUs) {
            data.putBoolean(FLIGHT_TAG, false);
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && holdsSword(player)) {
            event.setCanceled(true);
        }
    }
}
