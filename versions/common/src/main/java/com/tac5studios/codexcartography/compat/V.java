package com.tac5studios.codexcartography.compat;

/** Picks the {@link Compat} for the Minecraft version the game runs. */
public final class V {

    public static final Compat C = load();

    private V() {}

    /** EntityReference is new in 1.21.5. */
    private static boolean from1215() {
        try {
            Class.forName("net.minecraft.world.entity.EntityReference", false, V.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    private static Compat load() {
        String impl = from1215() ? "v5.Compat5" : "v3.Compat3";
        try {
            return (Compat) Class.forName("com.tac5studios.codexcartography.compat." + impl, true, V.class.getClassLoader())
                    .getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("[Cartography] No support for this Minecraft version (" + impl + ")", e);
        }
    }
}
