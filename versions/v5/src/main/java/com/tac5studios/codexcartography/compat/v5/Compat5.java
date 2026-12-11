package com.tac5studios.codexcartography.compat.v5;

import com.tac5studios.codexcartography.compat.Compat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

/** Minecraft 1.21.5 and up. */
@SuppressWarnings("unused") // loaded by name in V
public class Compat5 implements Compat {

    @Override
    public String str(CompoundTag t, String key) {
        return t.getStringOr(key, "");
    }

    @Override
    public int integer(CompoundTag t, String key) {
        return t.getIntOr(key, 0);
    }

    @Override
    public long lng(CompoundTag t, String key) {
        return t.getLongOr(key, 0L);
    }

    @Override
    public double dbl(CompoundTag t, String key) {
        return t.getDoubleOr(key, 0D);
    }

    @Override
    public float flt(CompoundTag t, String key) {
        return t.getFloatOr(key, 0F);
    }

    @Override
    public boolean bool(CompoundTag t, String key) {
        return t.getBooleanOr(key, false);
    }

    @Override
    public CompoundTag compound(CompoundTag t, String key) {
        return t.getCompoundOrEmpty(key);
    }

    @Override
    public ListTag list(CompoundTag t, String key) {
        return t.getListOrEmpty(key);
    }

    @Override
    public int[] ints(CompoundTag t, String key) {
        return t.getIntArray(key).orElse(new int[0]);
    }

    @Override
    public long[] longs(CompoundTag t, String key) {
        return t.getLongArray(key).orElse(new long[0]);
    }

    @Override
    public Set<String> keys(CompoundTag t) {
        return t.keySet();
    }

    @Override
    public String text(Tag t) {
        return t.asString().orElse("");
    }

    @Override
    public ClickEvent runCommand(String command) {
        return new ClickEvent.RunCommand(command);
    }

    @Override
    public HoverEvent showText(Component text) {
        return new HoverEvent.ShowText(text);
    }

    @Override
    public @Nullable UUID ownerId(OwnableEntity e) {
        EntityReference<LivingEntity> ref = e.getOwnerReference();
        return ref == null ? null : ref.getUUID();
    }
}
