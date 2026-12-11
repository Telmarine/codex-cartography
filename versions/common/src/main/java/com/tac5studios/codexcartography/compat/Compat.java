package com.tac5studios.codexcartography.compat;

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

/** The calls that differ between Minecraft versions. {@link V#C} is the one for the running version. */
public interface Compat {

    String str(CompoundTag t, String key);

    int integer(CompoundTag t, String key);

    long lng(CompoundTag t, String key);

    double dbl(CompoundTag t, String key);

    float flt(CompoundTag t, String key);

    boolean bool(CompoundTag t, String key);

    CompoundTag compound(CompoundTag t, String key);

    ListTag list(CompoundTag t, String key);

    int[] ints(CompoundTag t, String key);

    long[] longs(CompoundTag t, String key);

    Set<String> keys(CompoundTag t);

    String text(Tag t);

    ClickEvent runCommand(String command);

    HoverEvent showText(Component text);

    @Nullable UUID ownerId(OwnableEntity e);
}
