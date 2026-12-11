package com.tac5studios.codexcartography.net;

import com.tac5studios.codexcartography.claims.ClaimsData;
import com.tac5studios.codexcartography.client.ClientRules;
import com.tac5studios.codexcartography.client.MapSession;
import com.tac5studios.codexcartography.client.ServerMarkers;
import com.tac5studios.codexcartography.client.SlimeChunks;
import com.tac5studios.codexcartography.client.Teammates;
import com.tac5studios.codexcartography.client.WorldBorders;
import com.tac5studios.codexcartography.compat.V;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** Client side of the network: what the server sends, and what the map asks for. */
public final class ClientNet {

    private static long lastLook;

    private ClientNet() {}

    /** True when the server has Cartography's server side. */
    public static boolean serverHasMod() {
        ClientPacketListener c = Minecraft.getInstance().getConnection();
        return c != null && c.hasChannel(LookPayload.TYPE);
    }

    public static boolean serverHasClaims() {
        ClientPacketListener c = Minecraft.getInstance().getConnection();
        return c != null && c.hasChannel(ClaimsPayload.TYPE);
    }

    public static void sendLookAt(BlockPos pos) {
        long now = System.currentTimeMillis();
        if (now - lastLook < 500) return;
        lastLook = now;
        ClientPacketListener c = Minecraft.getInstance().getConnection();
        if (c != null) c.send(new LookPayload(pos));
    }

    /** The map's travel action: the server checks the rule and the cartography.travel permission. */
    public static void travel(int x, int z) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p != null) p.connection.sendCommand("cartography travel " + x + " " + z);
    }

    /** Claim or unclaim chunks through Elements: Claims (Claims does every check). */
    public static void claim(ResourceLocation dim, LongList chunks, boolean claim) {
        CompoundTag t = new CompoundTag();
        t.putString("op", claim ? "claim" : "unclaim");
        t.putString("dim", dim.toString());
        t.putLongArray("chunks", chunks.toLongArray());
        sendClaims(t);
    }

    public static void sendClaims(CompoundTag tag) {
        ClientPacketListener c = Minecraft.getInstance().getConnection();
        if (c != null && c.hasChannel(ClaimsPayload.TYPE)) c.send(new ClaimsPayload(tag));
    }

    static void onSync(CompoundTag t) {
        switch (V.C.str(t, "kind")) {
            case "rules" -> rules(t);
            case "borders" -> {
                for (Tag e : V.C.list(t, "borders")) {
                    CompoundTag b = (CompoundTag) e;
                    ResourceLocation dim = ResourceLocation.tryParse(V.C.str(b, "dim"));
                    if (dim != null) {
                        WorldBorders.set(dim, V.C.dbl(b, "cx"), V.C.dbl(b, "cz"), V.C.dbl(b, "size"), V.C.dbl(b, "target"), V.C.lng(b, "ms"));
                    }
                }
            }
            case "markers" -> {
                List<ServerMarkers.Marker> list = new ArrayList<>();
                for (Tag e : V.C.list(t, "markers")) {
                    CompoundTag m = (CompoundTag) e;
                    ResourceLocation dim = ResourceLocation.tryParse(V.C.str(m, "dim"));
                    if (dim != null) list.add(new ServerMarkers.Marker(V.C.str(m, "kind"), V.C.str(m, "name"), dim, V.C.integer(m, "x"), V.C.integer(m, "y"), V.C.integer(m, "z")));
                }
                ServerMarkers.set(list);
            }
            case "slime" -> SlimeChunks.set(V.C.longs(t, "chunks"));
            case "mates" -> {
                List<Teammates.Mate> list = new ArrayList<>();
                for (Tag e : V.C.list(t, "mates")) {
                    CompoundTag m = (CompoundTag) e;
                    ResourceLocation dim = ResourceLocation.tryParse(V.C.str(m, "dim"));
                    if (dim == null || V.C.ints(m, "id").length != 4) continue;
                    list.add(new Teammates.Mate(UUIDUtil.uuidFromIntArray(V.C.ints(m, "id")), V.C.str(m, "name"), V.C.str(m, "team"), V.C.bool(m, "ally"),
                            m.contains("color") ? V.C.integer(m, "color") : -1, dim, V.C.dbl(m, "x"), V.C.integer(m, "y"), V.C.dbl(m, "z"), V.C.flt(m, "yaw")));
                }
                Teammates.set(list);
            }
            case "discovered" -> {
                MapSession s = MapSession.get();
                ResourceLocation dim = ResourceLocation.tryParse(V.C.str(t, "dim"));
                if (s != null && dim != null) {
                    s.marks().discovered(V.C.str(t, "structure"), V.C.str(t, "emblem"), V.C.str(t, "name"), dim, V.C.integer(t, "x"), V.C.integer(t, "y"), V.C.integer(t, "z"));
                }
            }
            default -> { }
        }
    }

    private static void rules(CompoundTag t) {
        ClientRules.fromServer = true;
        ClientRules.sweepPlayers = V.C.bool(t, "sweep_players");
        ClientRules.sweepMobs = V.C.bool(t, "sweep_mobs");
        ClientRules.sweepPets = V.C.bool(t, "sweep_pets");
        ClientRules.sweepVehicles = V.C.bool(t, "sweep_vehicles");
        ClientRules.sweepItems = V.C.bool(t, "sweep_items");
        ClientRules.depthView = V.C.bool(t, "depth_view");
        ClientRules.slimeChunks = V.C.bool(t, "slime_chunks");
        ClientRules.travel = V.C.bool(t, "travel");
        ClientRules.canTravel = V.C.bool(t, "can_travel");
        ClientRules.deathPoints = V.C.bool(t, "death_points");
        ClientRules.discoveredStructures = V.C.bool(t, "discovered_structures");
        ClientRules.markSharing = V.C.bool(t, "mark_sharing");
        ClientRules.claims = V.C.bool(t, "claims");
        ClientRules.claimMarks = V.C.bool(t, "claim_marks");
        ClientRules.waystones = V.C.bool(t, "waystones");
        ClientRules.nexusMarkers = V.C.bool(t, "nexus_markers");
        ClientRules.worldBorder = V.C.bool(t, "world_border");
        ClientRules.teammates = V.C.bool(t, "teammates");
        ClientRules.allies = V.C.bool(t, "allies");
        if (!ClientRules.teammates) Teammates.clear();
        ClientRules.noSweep.clear();
        ClientRules.noDepth.clear();
        ClientRules.dimensionNames.clear();
        for (Tag e : V.C.list(t, "no_sweep")) addDim(ClientRules.noSweep, V.C.text(e));
        for (Tag e : V.C.list(t, "no_depth")) addDim(ClientRules.noDepth, V.C.text(e));
        ClientRules.forceOn.clear();
        for (Tag e : V.C.list(t, "force_on")) ClientRules.forceOn.add(V.C.text(e));
        CompoundTag names = V.C.compound(t, "dimension_names");
        for (String k : V.C.keys(names)) {
            ResourceLocation d = ResourceLocation.tryParse(k);
            if (d != null) ClientRules.dimensionNames.put(d, V.C.str(names, k));
        }
        if (!ClientRules.slimeChunks) SlimeChunks.clear();
    }

    private static void addDim(java.util.Set<ResourceLocation> set, String s) {
        ResourceLocation d = ResourceLocation.tryParse(s);
        if (d != null) set.add(d);
    }

    /** Messages from Elements: Claims' map channel. */
    static void onClaims(CompoundTag t) {
        switch (V.C.str(t, "op")) {
            case "hello", "counts" -> {
                ClaimsData.present = true;
                if (t.contains("claim_range")) ClaimsData.claimRange = V.C.integer(t, "claim_range");
                ClaimsData.chunksUsed = V.C.integer(t, "chunks_used");
                ClaimsData.chunksAllowed = V.C.integer(t, "chunks_allowed");
                ClaimsData.propertiesUsed = V.C.integer(t, "props_used");
                ClaimsData.propertiesMax = V.C.integer(t, "props_max");
            }
            case "claims" -> {
                ClaimsData.present = true;
                ResourceLocation dim = ResourceLocation.tryParse(V.C.str(t, "dim"));
                if (dim == null) return;
                for (Tag e : V.C.list(t, "claims")) ClaimsData.put(claim(dim, (CompoundTag) e));
            }
            case "remove" -> {
                for (int id : V.C.ints(t, "ids")) ClaimsData.remove(id);
            }
            case "clear" -> ClaimsData.clear();
            case "result" -> {
                LocalPlayer p = Minecraft.getInstance().player;
                if (p != null && !V.C.str(t, "message").isEmpty()) p.displayClientMessage(Component.literal(V.C.str(t, "message")), true);
            }
            default -> { }
        }
    }

    private static ClaimsData.Claim claim(ResourceLocation dim, CompoundTag c) {
        List<ClaimsData.SubArea> subs = new ArrayList<>();
        for (Tag e : V.C.list(c, "subs")) {
            CompoundTag s = (CompoundTag) e;
            subs.add(new ClaimsData.SubArea(V.C.str(s, "name"), V.C.integer(s, "x1"), V.C.integer(s, "y1"), V.C.integer(s, "z1"), V.C.integer(s, "x2"), V.C.integer(s, "y2"), V.C.integer(s, "z2")));
        }
        List<ClaimsData.ClaimMark> marks = new ArrayList<>();
        for (Tag e : V.C.list(c, "marks")) {
            CompoundTag m = (CompoundTag) e;
            marks.add(new ClaimsData.ClaimMark(V.C.str(m, "id"), V.C.str(m, "name"), V.C.str(m, "emblem"), V.C.integer(m, "color"),
                    V.C.integer(m, "x"), V.C.integer(m, "y"), V.C.integer(m, "z")));
        }
        return new ClaimsData.Claim(V.C.integer(c, "id"), dim, V.C.str(c, "name"), V.C.str(c, "owner"), V.C.integer(c, "standing"),
                V.C.str(c, "rank"), V.C.bool(c, "private"), c.contains("color") ? V.C.integer(c, "color") : -1, V.C.longs(c, "chunks"),
                subs, marks, V.C.bool(c, "manage"), V.C.bool(c, "active"));
    }
}
