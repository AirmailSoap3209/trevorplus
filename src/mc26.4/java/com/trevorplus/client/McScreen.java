package com.trevorplus.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Minecraft 26.4: a screen is no longer handed the mouse position when it draws, so it is read here. */
abstract class McScreen extends Screen {
    McScreen(Component title) { super(title); }

    /** Draws the screen; the mouse position is in GUI-scaled coordinates. */
    abstract void drawScreen(GuiGraphicsExtractor g, int mouseX, int mouseY);

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        drawScreen(g, (int) mc.mouseHandler.getScaledXPos(mc.getWindow()), (int) mc.mouseHandler.getScaledYPos(mc.getWindow()));
    }
}
