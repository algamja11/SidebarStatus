package com.gamja.sbstatus.util;

import com.gamja.sbstatus.Constants;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class FloatDrawContext {
    public static void submitTexturedQuad(GuiGraphics drawContext, RenderPipeline renderPipeline, TextureSetup textureSetup, float x, float y, float width, float height, float uMin, float uMax, float vMin, float vMax, int color) {
        drawContext.guiRenderState.submitGuiElement(new FloatBlitRenderState(renderPipeline, textureSetup, drawContext.pose(), x, y, x + width, y + height, uMin, uMax, vMin, vMax, color, drawContext.scissorStack.peek()));
    }

    public static void fill(GuiGraphics drawContext, RenderPipeline renderPipeline, float x, float y, float width, float height, int color) {
        submitTexturedQuad(drawContext, renderPipeline, TextureSetup.noTexture(), x, y, width, height, 0.0F, 1.0F, 0.0F, 1.0F, color);
    }

    public static void blit(GuiGraphics drawContext, RenderPipeline renderPipeline, Identifier texture, float x, float y, float width, float height, float uMin, float uMax, float vMin, float vMax, int color) {
        AbstractTexture texture2 = Constants.getMinecraft().getTextureManager().getTexture(texture);
        submitTexturedQuad(drawContext, renderPipeline, TextureSetup.singleTexture(texture2.getTextureView(), texture2.getSampler()), x, y, width, height, uMin, uMax, vMin, vMax, color);
    }

    public static void blitSprite(GuiGraphics drawContext, RenderPipeline pipeline, Identifier sprite, float x, float y, int width, int height, int color) {
        drawContext.pose().pushMatrix();
        int mainX = (int) x;
        int mainY = (int) y;
        float deltaX = x - mainX;
        float deltaY = y - mainY;
        drawContext.pose().translate(deltaX, deltaY);
        drawContext.blitSprite(pipeline, sprite, mainX, mainY, width, height, color);

        drawContext.pose().popMatrix();
    }

    public static void drawString(GuiGraphics drawContext, Component component, float x, float y, int color, boolean shadow) {
        drawContext.pose().pushMatrix();
        int mainX = (int) x;
        int mainY = (int) y;
        float deltaX = x - mainX;
        float deltaY = y - mainY;
        drawContext.pose().translate(deltaX, deltaY);
        drawContext.drawString(Constants.getMinecraft().font, component, mainX, mainY, color, shadow);

        drawContext.pose().popMatrix();
    }
}
