package com.example.michaelpower;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MichaelPowerMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MichaelPowerMod.MODID);

    public static final RegistryObject<Item> SWORD_OF_MICHAEL =
            ITEMS.register("sword_of_michael", SwordOfMichael::new);

    public static final RegistryObject<CreativeModeTab> MICHAEL_TAB =
            TABS.register("michael_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.michael_power"))
                    .icon(() -> new ItemStack(SWORD_OF_MICHAEL.get()))
                    .displayItems((params, output) -> output.accept(SWORD_OF_MICHAEL.get()))
                    .build());
}
