package com.tac5studios.codexcartography.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.tac5studios.codexcartography.CodexCartography;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * The keyboard and mouse calls that changed shape between Minecraft versions. This copy is for 1.21.9 and up,
 * where input comes as event objects and key categories are registered.
 */
public final class Input {

    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(CodexCartography.id("main"));

    private Input() {}

    /** An in-game key in the mod's Controls category. */
    public static KeyMapping mapping(String name, InputConstants.Key key) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, key, CATEGORY);
    }

    /** Adds the mod's Controls category. */
    public static void registerCategory(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
    }

    public static boolean matches(KeyMapping mapping, int key, int scan) {
        return mapping.matches(new KeyEvent(key, scan, 0));
    }

    public static boolean isKeyDown(int key) {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
    }

    /** True while the mouse button (as a key binding stores it) is held. */
    public static boolean isMouseDown(int button) {
        return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().handle(), button) == GLFW.GLFW_PRESS;
    }

    /** Passes a mouse click on to a widget. */
    public static boolean click(GuiEventListener widget, double mx, double my, int button) {
        return widget.mouseClicked(new MouseButtonEvent(mx, my, new MouseButtonInfo(button, 0)), false);
    }

    /** Passes a key press on to a widget. */
    public static boolean press(GuiEventListener widget, int key, int scan, int mods) {
        return widget.keyPressed(new KeyEvent(key, scan, mods));
    }

    /** Passes a typed character on to a widget. */
    public static boolean type(GuiEventListener widget, char c, int mods) {
        return widget.charTyped(new CharacterEvent(c, mods));
    }
}
