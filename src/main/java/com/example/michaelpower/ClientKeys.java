package com.example.michaelpower;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MichaelPowerMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientKeys {
    public static final KeyMapping WHEEL = new KeyMapping(
            "key.michael_power.wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.michael_power");

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(WHEEL);
    }
}
