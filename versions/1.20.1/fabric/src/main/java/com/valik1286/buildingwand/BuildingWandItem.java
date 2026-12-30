package com.valik1286.buildingwand;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class BuildingWandItem extends Item {
    private static final int MAX_VOLUME = 32768;

    public BuildingWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        ItemStack stack = context.getItemInHand();
        CompoundTag tag = stack.getOrCreateTag();
        BlockPos pos = context.getClickedPos();

        if (player.isShiftKeyDown()) {
            BlockState state = level.getBlockState(pos);
            tag.put("selected_state", BlockState.CODEC.encodeStart(NbtOps.INSTANCE, state)
                    .result().orElse(new CompoundTag()));
            tag.remove("start");
            if (level.isClientSide) {
                player.displayClientMessage(Component.literal("Saved block: " + state), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!tag.contains("start")) {
            CompoundTag start = new CompoundTag();
            start.putInt("x", pos.getX());
            start.putInt("y", pos.getY());
            start.putInt("z", pos.getZ());
            tag.put("start", start);
            if (level.isClientSide) {
                player.displayClientMessage(Component.literal("First position set"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        CompoundTag start = tag.getCompound("start");
        BlockPos first = new BlockPos(start.getInt("x"), start.getInt("y"), start.getInt("z"));
        fill(level, first, pos, selectedState(tag));
        tag.remove("start");
        if (level.isClientSide) {
            player.displayClientMessage(Component.literal("Selection filled"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            CompoundTag tag = stack.getOrCreateTag();
            tag.remove("start");
            tag.remove("selected_state");
            if (level.isClientSide) {
                player.displayClientMessage(Component.literal("Building wand cleared"), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Right-click two blocks to fill"));
        tooltip.add(Component.literal("Sneak + right-click a block to save it"));
        tooltip.add(Component.literal("Sneak + right-click air to clear"));
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("start")) {
            CompoundTag start = tag.getCompound("start");
            tooltip.add(Component.literal("Start: " + start.getInt("x") + ", " +
                    start.getInt("y") + ", " + start.getInt("z")));
        }
    }

    private BlockState selectedState(CompoundTag tag) {
        if (!tag.contains("selected_state")) return Blocks.AIR.defaultBlockState();
        Tag stateTag = tag.get("selected_state");
        if (stateTag == null) return Blocks.AIR.defaultBlockState();
        return BlockState.CODEC.parse(NbtOps.INSTANCE, stateTag)
                .result().orElse(Blocks.AIR.defaultBlockState());
    }

    private void fill(Level level, BlockPos first, BlockPos second, BlockState state) {
        if (level.isClientSide) return;
        int minX = Math.min(first.getX(), second.getX());
        int minY = Math.min(first.getY(), second.getY());
        int minZ = Math.min(first.getZ(), second.getZ());
        int maxX = Math.max(first.getX(), second.getX());
        int maxY = Math.max(first.getY(), second.getY());
        int maxZ = Math.max(first.getZ(), second.getZ());

        long volume = (long)(maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        if (volume > MAX_VOLUME) return;

        boolean airOnly = state.is(Blocks.AIR);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (airOnly && !level.isEmptyBlock(pos)) continue;
                    level.setBlock(pos, state, 3);
                }
            }
        }
    }
}
