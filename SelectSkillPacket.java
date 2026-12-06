package com.example.michaelpower;

import java.util.function.Supplier;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client -> server: the player picked a skill on the wheel. */
public record SelectSkillPacket(int index, boolean announce) {

    public static void encode(SelectSkillPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.index);
        buf.writeBoolean(msg.announce);
    }

    public static SelectSkillPacket decode(FriendlyByteBuf buf) {
        return new SelectSkillPacket(buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(SelectSkillPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context c = ctx.get();
        c.enqueueWork(() -> {
            ServerPlayer p = c.getSender();
            if (p == null) return;
            if (msg.index < 0 || msg.index >= Skill.values().length) return;
            p.getPersistentData().putInt(Skill.TAG, msg.index);
            if (msg.announce) {
                p.displayClientMessage(Component.translatable("message.michael_power.selected",
                        Skill.byIndex(msg.index).displayName()), true);
            }
        });
        c.setPacketHandled(true);
    }
}
