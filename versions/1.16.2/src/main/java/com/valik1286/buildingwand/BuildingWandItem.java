package com.valik1286.buildingwand;

import java.util.List;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTDynamicOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class BuildingWandItem extends Item {
    private static final int MAX_VOLUME = 32768;

    public BuildingWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        World level = context.getLevel();
        PlayerEntity player = context.getPlayer();
        if (player == null) return ActionResultType.PASS;
        ItemStack stack = context.getItemInHand();
        CompoundNBT tag = stack.getOrCreateTag();
        BlockPos pos = context.getClickedPos();

        if (player.isShiftKeyDown()) {
            BlockState state = level.getBlockState(pos);
            tag.put("selected_state", BlockState.CODEC.encodeStart(NBTDynamicOps.INSTANCE, state)
                    .result().orElse(new CompoundNBT()));
            tag.remove("start");
            if (level.isClientSide) {
                player.displayClientMessage(new StringTextComponent("Saved block: " + state), true);
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        if (!tag.contains("start")) {
            CompoundNBT start = new CompoundNBT();
            start.putInt("x", pos.getX());
            start.putInt("y", pos.getY());
            start.putInt("z", pos.getZ());
            tag.put("start", start);
            if (level.isClientSide) {
                player.displayClientMessage(new StringTextComponent("First position set"), true);
            }
            return ActionResultType.sidedSuccess(level.isClientSide);
        }

        CompoundNBT start = tag.getCompound("start");
        BlockPos first = new BlockPos(start.getInt("x"), start.getInt("y"), start.getInt("z"));
        fill(level, first, pos, selectedState(tag));
        tag.remove("start");
        if (level.isClientSide) {
            player.displayClientMessage(new StringTextComponent("Selection filled"), true);
        }
        return ActionResultType.sidedSuccess(level.isClientSide);
    }

    @Override
    public net.minecraft.util.ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            CompoundNBT tag = stack.getOrCreateTag();
            tag.remove("start");
            tag.remove("selected_state");
            if (level.isClientSide) {
                player.displayClientMessage(new StringTextComponent("Building wand cleared"), true);
            }
            return net.minecraft.util.ActionResult.sidedSuccess(stack, level.isClientSide);
        }
        return net.minecraft.util.ActionResult.pass(stack);
    }

    private BlockState selectedState(CompoundNBT tag) {
        if (!tag.contains("selected_state")) return Blocks.AIR.defaultBlockState();
        Tag stateTag = tag.get("selected_state");
        if (stateTag == null) return Blocks.AIR.defaultBlockState();
        return BlockState.CODEC.parse(NBTDynamicOps.INSTANCE, stateTag)
                .result().orElse(Blocks.AIR.defaultBlockState());
    }

    private void fill(World level, BlockPos first, BlockPos second, BlockState state) {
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
