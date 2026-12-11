package com.tac5studios.codexcartography.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

/**
 * The keyboard and mouse calls that changed shape between Minecraft versions. This copy is for 1.21.3 - 1.21.8;
 * the builds for 1.21.9 and up swap in their own copy of this file.
 */
public final class Input {

    private static final String CATEGORY = "key.categories.codex_cartography";

    private Input() {}

    /** An in-game key in the mod's Controls category. */
    public static KeyMapping mapping(String name, InputConstants.Key key) {
        return new KeyMapping(name, KeyConflictContext.IN_GAME, key, CATEGORY);
    }

    /** Adds the mod's Controls category (only needed on the versions that register categories). */
    public static void registerCategory(RegisterKeyMappingsEvent event) {
        // categories are plain names here
    }

    public static boolean matches(KeyMapping mapping, int key, int scan) {
        return mapping.matches(key, scan);
    }

    public static boolean isKeyDown(int key) {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key);
    }

    /** True while the mouse button (as a key binding stores it) is held. */
    public static boolean isMouseDown(int button) {
        return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), button) == GLFW.GLFW_PRESS;
    }

    /** Passes a mouse click on to a widget. */
    public static boolean click(GuiEventListener widget, double mx, double my, int button) {
        return widget.mouseClicked(mx, my, button);
    }

    /** Passes a key press on to a widget. */
    public static boolean press(GuiEventListener widget, int key, int scan, int mods) {
        return widget.keyPressed(key, scan, mods);
    }

    /** Passes a typed character on to a widget. */
    public static boolean type(GuiEventListener widget, char c, int mods) {
        return widget.charTyped(c, mods);
    }
}
