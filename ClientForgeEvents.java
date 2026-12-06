package com.example.michaelpower;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MichaelPowerMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientForgeEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) {
            ClientSkillState.wasHolding = false;
            return;
        }

        boolean holding = p.getMainHandItem().is(ModItems.SWORD_OF_MICHAEL.get())
                || p.getOffhandItem().is(ModItems.SWORD_OF_MICHAEL.get());

        // Re-sync the chosen skill with the server every time the sword is picked up
        if (holding && !ClientSkillState.wasHolding) {
            ClientSkillState.sendSelection(false);
        }
        ClientSkillState.wasHolding = holding;

        if (holding && mc.screen == null && ClientKeys.WHEEL.isDown()) {
            mc.setScreen(new SkillWheelScreen());
        }
    }
}
