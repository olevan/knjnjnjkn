package com.example.teleportportals;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class PortalLinkerItem extends Item {
    public PortalLinkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos();

        if (player == null || !level.getBlockState(pos).is(TeleportPortals.TELEPORT_PAD)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        GlobalPos here = GlobalPos.of(level.dimension(), pos);

        // Shift + ПКМ - розірвати зв'язок
        if (player.isShiftKeyDown()) {
            GlobalPos other = TeleportPortals.LINKS.remove(here);
            if (other != null) TeleportPortals.LINKS.remove(other);
            TeleportPortals.PENDING.remove(player.getUUID());
            LinkStorage.save();
            player.displayClientMessage(Component.literal("Зв'язок розірвано"), true);
            return InteractionResult.SUCCESS;
        }

        GlobalPos first = TeleportPortals.PENDING.get(player.getUUID());
        if (first == null) {
            TeleportPortals.PENDING.put(player.getUUID(), here);
            player.displayClientMessage(Component.literal("Перша точка обрана. Натисніть на другий портал"), true);
        } else if (first.equals(here)) {
            player.displayClientMessage(Component.literal("Оберіть інший портал"), true);
        } else {
            TeleportPortals.PENDING.remove(player.getUUID());
            // Прибираємо старі зв'язки обох порталів
            unlink(first);
            unlink(here);
            TeleportPortals.LINKS.put(first, here);
            TeleportPortals.LINKS.put(here, first);
            LinkStorage.save();
            player.displayClientMessage(Component.literal("Портали з'єднано!"), true);
        }
        return InteractionResult.SUCCESS;
    }

    private static void unlink(GlobalPos p) {
        GlobalPos other = TeleportPortals.LINKS.remove(p);
        if (other != null) TeleportPortals.LINKS.remove(other);
    }
}
