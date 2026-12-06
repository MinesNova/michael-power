package com.example.michaelpower;

import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum Skill {
    HOLY_SMITE("holy_smite", 200, 0xFFD34D, () -> Items.LIGHTNING_ROD),
    CELESTIAL_DASH("celestial_dash", 60, 0x7FD6FF, () -> Items.FEATHER),
    FLAME_NOVA("flame_nova", 160, 0xFF6A1A, () -> Items.BLAZE_POWDER),
    AEGIS_OF_HEAVEN("aegis_of_heaven", 400, 0xFFF3A0, () -> Items.SHIELD),
    PILLAR_OF_LIGHT("pillar_of_light", 240, 0xFFFFFF, () -> Items.BEACON);

    public static final String TAG = "michael_power_skill";

    public final String id;
    public final int cooldownTicks;
    public final int color;
    private final Supplier<Item> icon;

    Skill(String id, int cooldownTicks, int color, Supplier<Item> icon) {
        this.id = id;
        this.cooldownTicks = cooldownTicks;
        this.color = color;
        this.icon = icon;
    }

    public Component displayName() {
        return Component.translatable("skill.michael_power." + id);
    }

    public Component description() {
        return Component.translatable("skill.michael_power." + id + ".desc");
    }

    public ItemStack iconStack() {
        return new ItemStack(icon.get());
    }

    public static Skill byIndex(int i) {
        Skill[] all = values();
        if (i < 0 || i >= all.length) return all[0];
        return all[i];
    }
}
