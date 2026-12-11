package com.tac5studios.codexcartography.compat;

import com.mojang.blaze3d.platform.NativeImage;

/** Reads and writes image pixels as ABGR (the layout the map tiles use), whatever the image API takes. */
public final class Pix {

    private Pix() {}

    /** Swaps the red and blue bytes: ABGR to ARGB and back. */
    private static int swap(int c) {
        return (c & 0xFF00FF00) | ((c & 0xFF) << 16) | ((c >> 16) & 0xFF);
    }

    public static int get(NativeImage img, int x, int y) {
        return swap(img.getPixel(x, y));
    }

    public static void set(NativeImage img, int x, int y, int abgr) {
        img.setPixel(x, y, swap(abgr));
    }
}
