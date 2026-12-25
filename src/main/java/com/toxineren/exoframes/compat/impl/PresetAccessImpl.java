package com.toxineren.exoframes.compat.impl;

import com.toxineren.exoframes.compat.PresetAccess;
import com.toxineren.exoframes.core.station.ColorPreset;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;

/** Implementazione di {@link PresetAccess}: i preset stanno nel dato {@link PresetSavedData} del mondo del server. */
public final class PresetAccessImpl implements PresetAccess {
    @Override
    public List<ColorPreset> presets(MinecraftServer server, UUID player) {
        return PresetSavedData.get(server).presets(player);
    }

    @Override
    public boolean readOnly(MinecraftServer server) {
        return PresetSavedData.get(server).readOnly();
    }

    @Override
    public boolean save(MinecraftServer server, UUID player, int preset, ColorPreset colours) {
        return PresetSavedData.get(server).savePreset(player, preset, colours);
    }
}
