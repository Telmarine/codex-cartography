package com.tac5studios.codexcartography.client;

import com.tac5studios.codexcartography.config.ClientConfig;
import com.tac5studios.codexcartography.config.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Teammates and allies the server sends (Elements: Teams). Positions come once a second;
 * a mate who is close enough for the game to show them uses their live position instead.
 */
public final class Teammates {

    /** One teammate or ally as the server last sent them. */
    public record Mate(UUID id, String name, String team, boolean ally, int teamColor, ResourceLocation dim,
                       double x, int y, double z, float yaw) {
        public int color() {
            if (teamColor >= 0) return teamColor;
            return ally ? ClientConfig.ALLY_COLOR.get() : ClientConfig.TEAMMATE_COLOR.get();
        }
    }

    /** Where to draw a mate this frame. */
    public record Spot(Mate mate, double x, double z, float yaw) {}

    private static final Map<UUID, Mate> MATES = new HashMap<>();

    private Teammates() {}

    public static void set(List<Mate> mates) {
        MATES.clear();
        for (Mate m : mates) MATES.put(m.id(), m);
    }

    public static void clear() {
        MATES.clear();
    }

    /** True when the server allows teammates and the player hasn't turned them off. */
    public static boolean allowed() {
        return Features.TEAMMATES.get() && ClientRules.teammates;
    }

    private static boolean shown(Mate m) {
        return !m.ally() || ClientRules.allies && ClientConfig.TEAMMATES_ALLIES.get();
    }

    /** True when this player is a teammate or ally the map draws itself (so the Sweep leaves them out). */
    public static boolean drawnByTeam(UUID id, boolean minimap) {
        if (!allowed() || (minimap ? !ClientConfig.TEAMMATES_MINIMAP.get() : !ClientConfig.LAYER_TEAMMATES.get())) return false;
        Mate m = MATES.get(id);
        return m != null && shown(m);
    }

    /** The mates in this dimension, at their live position when the game has them nearby. */
    public static List<Spot> in(ResourceLocation dim, float partial) {
        List<Spot> out = new ArrayList<>();
        if (!allowed() || MATES.isEmpty()) return out;
        Minecraft mc = Minecraft.getInstance();
        for (Mate m : MATES.values()) {
            if (!shown(m)) continue;
            Player live = mc.level != null && mc.level.dimension().location().equals(dim) ? mc.level.getPlayerByUUID(m.id()) : null;
            if (live != null && !live.isSpectator()) {
                out.add(new Spot(m, Mth.lerp(partial, live.xo, live.getX()), Mth.lerp(partial, live.zo, live.getZ()), live.getViewYRot(partial)));
            } else if (m.dim().equals(dim)) {
                out.add(new Spot(m, m.x(), m.z(), m.yaw()));
            }
        }
        return out;
    }
}
