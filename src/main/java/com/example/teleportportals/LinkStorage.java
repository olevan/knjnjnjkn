package com.example.teleportportals;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Зберігає зв'язки порталів у папці світу (teleportportals_links.txt). */
public final class LinkStorage {
    private static MinecraftServer server;

    private LinkStorage() {}

    private static Path file() {
        return server.getWorldPath(LevelResource.ROOT).resolve("teleportportals_links.txt");
    }

    public static void load(MinecraftServer s) {
        server = s;
        TeleportPortals.LINKS.clear();
        TeleportPortals.PENDING.clear();
        TeleportPortals.COOLDOWN.clear();
        Path f = file();
        if (!Files.exists(f)) return;
        try {
            for (String line : Files.readAllLines(f)) {
                String[] t = line.trim().split(" ");
                if (t.length != 8) continue;
                GlobalPos a = parse(t[0], t[1], t[2], t[3]);
                GlobalPos b = parse(t[4], t[5], t[6], t[7]);
                TeleportPortals.LINKS.put(a, b);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[teleportportals] Не вдалося прочитати зв'язки: " + e);
        }
    }

    public static void save() {
        if (server == null) return;
        List<String> lines = new ArrayList<>();
        for (Map.Entry<GlobalPos, GlobalPos> e : TeleportPortals.LINKS.entrySet()) {
            lines.add(format(e.getKey()) + " " + format(e.getValue()));
        }
        try {
            Files.write(file(), lines);
        } catch (IOException e) {
            System.err.println("[teleportportals] Не вдалося зберегти зв'язки: " + e);
        }
    }

    public static void unload() {
        save();
        server = null;
    }

    private static String format(GlobalPos p) {
        return p.dimension().identifier() + " " + p.pos().getX() + " " + p.pos().getY() + " " + p.pos().getZ();
    }

    private static GlobalPos parse(String dim, String x, String y, String z) {
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, Identifier.parse(dim));
        return GlobalPos.of(key, new BlockPos(Integer.parseInt(x), Integer.parseInt(y), Integer.parseInt(z)));
    }
}
