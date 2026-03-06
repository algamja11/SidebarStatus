package com.gamja.sbstatus;

import net.minecraft.client.Minecraft;

public class Constants {
    public static Minecraft getMinecraft() {
        return Minecraft.getInstance();
    }

    private static SidebarRenderer instance;
    public static SidebarRenderer getSidebarStatus() {
        if (instance == null) {
            instance = new SidebarRenderer();
        }

        return instance;
    }
}
