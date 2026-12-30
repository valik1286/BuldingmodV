package com.valik1286.buildingwand;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemBuildingWand extends Item {
    private static final int MAX_VOLUME = 32768;

    public ItemBuildingWand() {
        setMaxStackSize(1);
        setRegistryName(BuildingWandMod.MOD_ID, "building_wand");
        setUnlocalizedName(BuildingWandMod.MOD_ID + ".building_wand");
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.TOOLS);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        if (stack.getTagCompound() == null) stack.setTagCompound(new NBTTagCompound());
        NBTTagCompound tag = stack.getTagCompound();

        if (player.isSneaking()) {
            tag.setInteger("block", Block.getIdFromBlock(world.getBlockState(pos).getBlock()));
            tag.setInteger("meta", world.getBlockState(pos).getBlock().getMetaFromState(world.getBlockState(pos)));
            tag.removeTag("x");
            tag.removeTag("y");
            tag.removeTag("z");
            if (world.isRemote) player.sendStatusMessage(new TextComponentString("Saved block"), true);
        } else if (!tag.hasKey("x")) {
            tag.setInteger("x", pos.getX());
            tag.setInteger("y", pos.getY());
            tag.setInteger("z", pos.getZ());
            if (world.isRemote) player.sendStatusMessage(new TextComponentString("First position set"), true);
        } else {
            int ox = tag.getInteger("x");
            int oy = tag.getInteger("y");
            int oz = tag.getInteger("z");
            tag.removeTag("x");
            tag.removeTag("y");
            tag.removeTag("z");
            if (!world.isRemote) {
                int blockId = tag.getInteger("block");
                int meta = tag.getInteger("meta");
                Block block = Block.getBlockById(blockId);
                boolean airOnly = block == Blocks.AIR;
                long volume = (long)(Math.abs(pos.getX() - ox) + 1)
                        * (Math.abs(pos.getY() - oy) + 1)
                        * (Math.abs(pos.getZ() - oz) + 1);
                if (volume <= MAX_VOLUME) {
                    for (int x = Math.min(ox, pos.getX()); x <= Math.max(ox, pos.getX()); x++) {
                        for (int y = Math.min(oy, pos.getY()); y <= Math.max(oy, pos.getY()); y++) {
                            for (int z = Math.min(oz, pos.getZ()); z <= Math.max(oz, pos.getZ()); z++) {
                                BlockPos target = new BlockPos(x, y, z);
                                if (airOnly && world.getBlockState(target).getBlock() != Blocks.AIR) continue;
                                world.setBlockState(target, block.getStateFromMeta(meta), 3);
                            }
                        }
                    }
                }
            }
            if (world.isRemote) player.sendStatusMessage(new TextComponentString("Selection filled"), true);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking()) {
            if (stack.getTagCompound() == null) stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().removeTag("x");
            stack.getTagCompound().removeTag("y");
            stack.getTagCompound().removeTag("z");
            stack.getTagCompound().setInteger("block", 0);
            stack.getTagCompound().setInteger("meta", 0);
            if (world.isRemote) player.sendStatusMessage(new TextComponentString("Building wand cleared"), true);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        tooltip.add("Right-click two blocks to fill");
        tooltip.add("Sneak + right-click a block to save it");
        tooltip.add("Sneak + right-click air to clear");
    }
}
