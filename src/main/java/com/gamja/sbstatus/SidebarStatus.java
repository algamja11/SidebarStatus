package com.gamja.sbstatus;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Unit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SidebarStatus implements ModInitializer {
	public static final String MOD_ID = "sbstatus";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Sidebar Status({}) Initialized!", MOD_ID);

        Identifier hudIdentifier = Identifier.fromNamespaceAndPath(MOD_ID, "on_render");
        HudElementRegistry.attachElementAfter(VanillaHudElements.STATUS_EFFECTS, hudIdentifier, new HudElement() {
            @Override
            public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
                Constants.getSidebarStatus().onRender(guiGraphics, deltaTracker);
            }
        });

        Identifier resourceIdentifier = Identifier.fromNamespaceAndPath(MOD_ID, "on_resource_reload");
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloader(resourceIdentifier, Constants.getSidebarStatus());
    }
}