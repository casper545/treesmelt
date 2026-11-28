package com.example.treesmelt;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TreeSmeltMod implements ModInitializer {

    /** Safety cap so a giant log structure can't freeze the server. */
    private static final int MAX_LOGS = 512;

    @Override
    public void onInitialize() {
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (!(level instanceof ServerLevel serverLevel)) return;
            if (!player.isShiftKeyDown()) return;
            if (!state.is(BlockTags.LOGS)) return;
            fellTree(serverLevel, player, pos);
        });
    }

    private static void fellTree(ServerLevel level, Player player, BlockPos origin) {
        List<BlockPos> logs = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        visited.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos current = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        BlockPos next = current.offset(dx, dy, dz).immutable();
                        if (!visited.add(next)) continue;
                        if (level.getBlockState(next).is(BlockTags.LOGS)) {
                            logs.add(next);
                            queue.add(next);
                        }
                    }
                }
            }
        }

        ItemStack tool = player.getMainHandItem();
        boolean survival = !player.isCreative();
        for (BlockPos log : logs) {
            level.destroyBlock(log, true, player);
            if (survival && tool.isDamageableItem()) {
                tool.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                if (tool.isEmpty()) break; // tool broke, stop felling
            }
        }
    }
}
