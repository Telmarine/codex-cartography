package com.tac5studios.codexcartography.compat;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * A screen that takes mouse and key input as plain numbers, whatever shape the game passes them in. Screens
 * override the on... methods. This copy is for 1.21.3 - 1.21.8; the builds for 1.21.9 and up swap in their own.
 */
public abstract class InputScreen extends Screen {

    protected InputScreen(Component title) {
        super(title);
    }

    @Override
    public final boolean mouseClicked(double mx, double my, int button) {
        return onClick(mx, my, button);
    }

    @Override
    public final boolean mouseReleased(double mx, double my, int button) {
        return onRelease(mx, my, button);
    }

    @Override
    public final boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        return onDrag(mx, my, button, dx, dy);
    }

    @Override
    public final boolean keyPressed(int key, int scan, int mods) {
        return onKey(key, scan, mods);
    }

    @Override
    public final boolean charTyped(char c, int mods) {
        return onChar(c, mods);
    }

    protected boolean onClick(double mx, double my, int button) {
        return super.mouseClicked(mx, my, button);
    }

    protected boolean onRelease(double mx, double my, int button) {
        return super.mouseReleased(mx, my, button);
    }

    protected boolean onDrag(double mx, double my, int button, double dx, double dy) {
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    protected boolean onKey(int key, int scan, int mods) {
        return super.keyPressed(key, scan, mods);
    }

    protected boolean onChar(char c, int mods) {
        return super.charTyped(c, mods);
    }
}
