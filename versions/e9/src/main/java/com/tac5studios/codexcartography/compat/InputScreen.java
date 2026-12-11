package com.tac5studios.codexcartography.compat;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;

/**
 * A screen that takes mouse and key input as plain numbers, whatever shape the game passes them in. Screens
 * override the on... methods. This copy is for 1.21.9 and up, where input comes as event objects.
 */
public abstract class InputScreen extends Screen {

    /** The modifier keys and double-click flag of the mouse event being handled. */
    private int mouseMods;
    private boolean doubleClick;

    protected InputScreen(Component title) {
        super(title);
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        mouseMods = e.modifiers();
        doubleClick = doubled;
        return onClick(e.x(), e.y(), e.button());
    }

    @Override
    public final boolean mouseReleased(MouseButtonEvent e) {
        mouseMods = e.modifiers();
        return onRelease(e.x(), e.y(), e.button());
    }

    @Override
    public final boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        mouseMods = e.modifiers();
        return onDrag(e.x(), e.y(), e.button(), dx, dy);
    }

    @Override
    public final boolean keyPressed(KeyEvent e) {
        return onKey(e.key(), e.scancode(), e.modifiers());
    }

    @Override
    public final boolean charTyped(CharacterEvent e) {
        return onChar((char) e.codepoint(), e.modifiers());
    }

    private MouseButtonEvent mouse(double mx, double my, int button) {
        return new MouseButtonEvent(mx, my, new MouseButtonInfo(button, mouseMods));
    }

    protected boolean onClick(double mx, double my, int button) {
        return super.mouseClicked(mouse(mx, my, button), doubleClick);
    }

    protected boolean onRelease(double mx, double my, int button) {
        return super.mouseReleased(mouse(mx, my, button));
    }

    protected boolean onDrag(double mx, double my, int button, double dx, double dy) {
        return super.mouseDragged(mouse(mx, my, button), dx, dy);
    }

    protected boolean onKey(int key, int scan, int mods) {
        return super.keyPressed(new KeyEvent(key, scan, mods));
    }

    protected boolean onChar(char c, int mods) {
        return super.charTyped(new CharacterEvent(c, mods));
    }
}
