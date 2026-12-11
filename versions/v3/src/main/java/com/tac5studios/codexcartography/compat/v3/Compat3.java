package com.tac5studios.codexcartography.compat.v3;

import com.tac5studios.codexcartography.compat.Compat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.entity.OwnableEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

/** Minecraft 1.21.3 - 1.21.4. */
@SuppressWarnings("unused") // loaded by name in V
public class Compat3 implements Compat {

    @Override
    public String str(CompoundTag t, String key) {
        return t.getString(key);
    }

    @Override
    public int integer(CompoundTag t, String key) {
        return t.getInt(key);
    }

    @Override
    public long lng(CompoundTag t, String key) {
        return t.getLong(key);
    }

    @Override
    public double dbl(CompoundTag t, String key) {
        return t.getDouble(key);
    }

    @Override
    public float flt(CompoundTag t, String key) {
        return t.getFloat(key);
    }

    @Override
    public boolean bool(CompoundTag t, String key) {
        return t.getBoolean(key);
    }

    @Override
    public CompoundTag compound(CompoundTag t, String key) {
        return t.getCompound(key);
    }

    @Override
    public ListTag list(CompoundTag t, String key) {
        Tag tag = t.get(key);
        return tag instanceof ListTag l ? l : new ListTag();
    }

    @Override
    public int[] ints(CompoundTag t, String key) {
        return t.getIntArray(key);
    }

    @Override
    public long[] longs(CompoundTag t, String key) {
        return t.getLongArray(key);
    }

    @Override
    public Set<String> keys(CompoundTag t) {
        return t.getAllKeys();
    }

    @Override
    public String text(Tag t) {
        return t.getAsString();
    }

    @Override
    public ClickEvent runCommand(String command) {
        return new ClickEvent(ClickEvent.Action.RUN_COMMAND, command);
    }

    @Override
    public HoverEvent showText(Component text) {
        return new HoverEvent(HoverEvent.Action.SHOW_TEXT, text);
    }

    @Override
    public @Nullable UUID ownerId(OwnableEntity e) {
        return e.getOwnerUUID();
    }
}
