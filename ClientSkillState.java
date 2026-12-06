package com.example.michaelpower;

/** Client-side memory of the chosen skill. */
public class ClientSkillState {
    public static int selected = 0;
    public static boolean wasHolding = false;

    public static void sendSelection(boolean announce) {
        ModNetwork.CHANNEL.sendToServer(new SelectSkillPacket(selected, announce));
    }
}
