package com.trevorplus.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Minecraft 26.3: a screen is handed the mouse position when it draws. */
abstract class McScreen extends Screen {
    McScreen(Component title) { super(title); }

    /** Draws the screen; the mouse position is in GUI-scaled coordinates. */
    abstract void drawScreen(GuiGraphicsExtractor g, int mouseX, int mouseY);

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
        drawScreen(g, mouseX, mouseY);
    }
}
