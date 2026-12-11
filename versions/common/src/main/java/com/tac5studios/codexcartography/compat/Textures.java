package com.tac5studios.codexcartography.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.function.Supplier;

/** Makes a GPU texture from an image. 1.21.5 added a debug name to the constructor; this picks whichever one exists. */
public final class Textures {

    private static final Constructor<DynamicTexture> NAMED = find(Supplier.class, NativeImage.class);
    private static final Constructor<DynamicTexture> PLAIN = find(NativeImage.class);

    private Textures() {}

    @SuppressWarnings("unchecked") // a constructor of DynamicTexture builds a DynamicTexture
    private static Constructor<DynamicTexture> find(Class<?>... types) {
        for (Constructor<?> c : DynamicTexture.class.getConstructors()) {
            if (Arrays.equals(c.getParameterTypes(), types)) return (Constructor<DynamicTexture>) c;
        }
        return null;
    }

    public static DynamicTexture dynamic(String name, NativeImage image) {
        try {
            if (NAMED != null) return NAMED.newInstance((Supplier<String>) () -> name, image);
            if (PLAIN != null) return PLAIN.newInstance(image);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Can't make the " + name + " texture", e);
        }
        throw new IllegalStateException("No DynamicTexture constructor found");
    }
}
