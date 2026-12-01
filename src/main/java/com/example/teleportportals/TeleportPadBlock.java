package com.example.teleportportals;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TeleportPadBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);
    private static final long COOLDOWN_TICKS = 40;

    public TeleportPadBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier applier, boolean precise) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        long now = serverLevel.getGameTime();
        Long until = TeleportPortals.COOLDOWN.get(entity.getUUID());
        if (until != null && now < until) return;

        GlobalPos from = GlobalPos.of(serverLevel.dimension(), pos);
        GlobalPos target = TeleportPortals.LINKS.get(from);
        if (target == null) return;

        ServerLevel destLevel = serverLevel.getServer().getLevel(target.dimension());
        if (destLevel == null || !destLevel.getBlockState(target.pos()).is(TeleportPortals.TELEPORT_PAD)) {
            // Другий портал зруйновано - прибираємо зв'язок
            TeleportPortals.LINKS.remove(from);
            LinkStorage.save();
            return;
        }

        TeleportPortals.COOLDOWN.put(entity.getUUID(), now + COOLDOWN_TICKS);

        Vec3 dest = Vec3.atBottomCenterOf(target.pos()).add(0, 0.125, 0);
        serverLevel.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);
        entity.teleport(new TeleportTransition(destLevel, dest, Vec3.ZERO,
                entity.getYRot(), entity.getXRot(), TeleportTransition.DO_NOTHING));
        destLevel.playSound(null, target.pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
}
