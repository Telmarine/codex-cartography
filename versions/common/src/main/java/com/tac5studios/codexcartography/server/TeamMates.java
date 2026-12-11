package com.tac5studios.codexcartography.server;

import com.tac5studios.codexcartography.CodexCartography;
import com.tac5studios.codexcartography.config.Features;
import com.tac5studios.codexcartography.net.Net;
import com.tac5studios.codexcartography.net.SyncPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Teammates (and allies) from Elements: Teams, read through its TeamsAPI when it's installed.
 * Each player only gets the positions of their own team's online members, plus allied teams' members when allowed.
 */
public final class TeamMates {

    private static final String API = "com.tac5studios.elementsteams.api.TeamsAPI";

    private static boolean checked;
    private static boolean broken;
    private static Method active;
    private static Method teamOf;
    private static Method members;
    private static Method allies;
    private static Method name;
    private static Method color;

    /** Players who were last sent an empty list (so they aren't sent another one every refresh). */
    private static final Set<UUID> SENT_EMPTY = new HashSet<>();

    private TeamMates() {}

    private static boolean ready() {
        if (!checked) {
            checked = true;
            if (!ModList.get().isLoaded("elements_teams")) {
                broken = true;
                return false;
            }
            try {
                Class<?> c = Class.forName(API);
                active = c.getMethod("active");
                teamOf = c.getMethod("teamOf", UUID.class);
                members = c.getMethod("members", UUID.class);
                allies = c.getMethod("allies", UUID.class);
                name = c.getMethod("name", UUID.class);
                color = c.getMethod("color", UUID.class);
                CodexCartography.LOGGER.info("[Cartography] Elements: Teams found. Teammates show on the map.");
            } catch (ReflectiveOperationException | RuntimeException e) {
                broken = true;
                CodexCartography.LOGGER.warn("[Cartography] Couldn't read Elements: Teams (this version isn't supported): {}", e.toString());
            }
        }
        return !broken;
    }

    /** True when teammates are switched on here and Elements: Teams is there to read. */
    public static boolean enabled() {
        return Features.TEAMMATES.get() && ServerRules.on("teams.teammates") && ready();
    }

    public static int refreshTicks() {
        return Math.max(5, ServerRules.RULES.integer("teams.refresh_ticks", 20));
    }

    public static void forget(UUID player) {
        SENT_EMPTY.remove(player);
    }

    /** Sends every player with the map the positions they may see. */
    public static void sendAll(MinecraftServer server) {
        if (!enabled()) return;
        boolean showAllies = ServerRules.on("teams.allies");
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!p.connection.hasChannel(SyncPayload.TYPE)) continue;
            ListTag list;
            try {
                list = list(server, p, showAllies);
            } catch (ReflectiveOperationException | RuntimeException e) {
                broken = true;
                CodexCartography.LOGGER.warn("[Cartography] Couldn't read Elements: Teams: {}", e.toString());
                return;
            }
            if (list.isEmpty()) {
                if (!SENT_EMPTY.add(p.getUUID())) continue;
            } else {
                SENT_EMPTY.remove(p.getUUID());
            }
            CompoundTag t = new CompoundTag();
            t.putString("kind", "mates");
            t.put("mates", list);
            Net.send(p, t);
        }
    }

    private static ListTag list(MinecraftServer server, ServerPlayer self, boolean showAllies) throws ReflectiveOperationException {
        ListTag out = new ListTag();
        if (!Boolean.TRUE.equals(active.invoke(null))) return out;
        Object team = teamOf.invoke(null, self.getUUID());
        if (!(team instanceof UUID own)) return out;
        add(server, self, own, false, out);
        if (showAllies && allies.invoke(null, own) instanceof List<?> list) {
            for (Object a : list) if (a instanceof UUID ally) add(server, self, ally, true, out);
        }
        return out;
    }

    @SuppressWarnings("resource") // the level belongs to the server
    private static void add(MinecraftServer server, ServerPlayer self, UUID team, boolean ally, ListTag out) throws ReflectiveOperationException {
        if (!(members.invoke(null, team) instanceof List<?> list)) return;
        String teamName = String.valueOf(name.invoke(null, team));
        int rgb = rgb(String.valueOf(color.invoke(null, team)));
        for (Object o : list) {
            if (!(o instanceof UUID id) || id.equals(self.getUUID())) continue;
            ServerPlayer m = server.getPlayerList().getPlayer(id);
            if (m == null || m.isSpectator()) continue;
            CompoundTag t = new CompoundTag();
            t.putIntArray("id", UUIDUtil.uuidToIntArray(id));
            t.putString("name", m.getGameProfile().getName());
            t.putString("team", teamName);
            t.putBoolean("ally", ally);
            t.putInt("color", rgb);
            t.putString("dim", m.level().dimension().location().toString());
            t.putDouble("x", m.getX());
            t.putInt("y", m.getBlockY());
            t.putDouble("z", m.getZ());
            t.putFloat("yaw", m.getYRot());
            out.add(t);
        }
    }

    /** A team color ("&b" or "&#RRGGBB") as RGB; -1 when there's none (the player's own team/ally colors are used then). */
    static int rgb(String code) {
        if (code == null) return -1;
        String c = code.trim();
        if (c.matches("&#[0-9a-fA-F]{6}")) return Integer.parseInt(c.substring(2), 16);
        if (c.length() == 2 && (c.charAt(0) == '&' || c.charAt(0) == '§')) {
            ChatFormatting f = ChatFormatting.getByCode(c.charAt(1));
            if (f != null && f.getColor() != null) return f.getColor();
        }
        return -1;
    }
}
