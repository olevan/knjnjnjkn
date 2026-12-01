package com.example.teleportportals;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportPortals implements ModInitializer {
    public static final String MOD_ID = "teleportportals";

    /** Зв'язки порталів: точка -> куди веде. */
    public static final Map<GlobalPos, GlobalPos> LINKS = new HashMap<>();
    /** Перша точка, яку гравець вибрав лінкером. */
    public static final Map<UUID, GlobalPos> PENDING = new HashMap<>();
    /** Затримка після телепорту, щоб не телепортувало туди-сюди. */
    public static final Map<UUID, Long> COOLDOWN = new HashMap<>();

    public static Block TELEPORT_PAD;
    public static Item PORTAL_LINKER;

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id("teleport_pad"));
        TELEPORT_PAD = Registry.register(BuiltInRegistries.BLOCK, blockKey,
                new TeleportPadBlock(BlockBehaviour.Properties.of()
                        .setId(blockKey)
                        .strength(2.0f)
                        .lightLevel(s -> 10)
                        .noOcclusion()));

        ResourceKey<Item> padItemKey = ResourceKey.create(Registries.ITEM, id("teleport_pad"));
        Registry.register(BuiltInRegistries.ITEM, padItemKey,
                new BlockItem(TELEPORT_PAD, new Item.Properties().setId(padItemKey).useBlockDescriptionPrefix()));

        ResourceKey<Item> linkerKey = ResourceKey.create(Registries.ITEM, id("portal_linker"));
        PORTAL_LINKER = Registry.register(BuiltInRegistries.ITEM, linkerKey,
                new PortalLinkerItem(new Item.Properties().setId(linkerKey).stacksTo(1)));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(TELEPORT_PAD);
            entries.accept(PORTAL_LINKER);
        });

        ServerLifecycleEvents.SERVER_STARTED.register(LinkStorage::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> LinkStorage.unload());
    }
}
