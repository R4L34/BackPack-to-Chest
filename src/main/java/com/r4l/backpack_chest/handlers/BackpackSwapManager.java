package com.r4l.backpack_chest.handlers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class BackpackSwapManager {

    public static final Map<UUID, SwapSession> SESSIONS = new HashMap<>();

    public static class SwapSession {
        public final BlockPos chestPos;
        public final EnumFacing facing;
        public boolean viewingChest = true;
        public boolean isSwapping = false;

        public SwapSession(BlockPos chestPos, EnumFacing facing) {
            this.chestPos = chestPos;
            this.facing = facing;
        }
    }

    public static boolean isValidBackpack(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        return "backpack".equals(reg.getResourceDomain()) && "backpack".equals(reg.getResourcePath()) && stack.hasTagCompound() && stack.getTagCompound().hasKey("backpack-UID");
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().isRemote || event.getHand() != EnumHand.MAIN_HAND) return;

        EntityPlayer player = event.getEntityPlayer();
        if (player.isSneaking()) return; // Sneak-right-clicking opens rename GUI / bypasses chests

        TileEntity te = event.getWorld().getTileEntity(event.getPos());
        if (te != null && isValidBackpack(event.getItemStack())) {
            SESSIONS.put(player.getUniqueID(), new SwapSession(event.getPos(), event.getFace()));
        }
    }

    @SubscribeEvent
    public void onContainerClose(PlayerContainerEvent.Close event) {
        if (event.getEntityPlayer().world.isRemote) return;

        UUID id = event.getEntityPlayer().getUniqueID();
        SwapSession session = SESSIONS.get(id);

        if (session != null && !session.isSwapping) {
            SESSIONS.remove(id);
        }
    }


    public static void handleSwap(EntityPlayerMP player) {
        SwapSession session = SESSIONS.get(player.getUniqueID());
        if (session == null) return;

        World world = player.world;
        if (player.getDistanceSq(session.chestPos) > 64.0D || !isValidBackpack(player.getHeldItemMainhand())) {
            SESSIONS.remove(player.getUniqueID());
            return;
        }

        // Save cursor stack and clear it so onContainerClosed() won't drop it on the floor
        ItemStack cursorStack = player.inventory.getItemStack().copy();
        player.inventory.setItemStack(ItemStack.EMPTY);

        session.isSwapping = true;
        try {
            if (session.viewingChest) {
                // Opens GuiBackpack via Eydamos's IGuiHandler (GUI ID 1)
                player.openGui("backpack", 1, world, 0, 0, 0);
                session.viewingChest = false;
            } else {
                IBlockState state = world.getBlockState(session.chestPos);
                state.getBlock().onBlockActivated(
                    world, session.chestPos, state, player,
                    EnumHand.MAIN_HAND, session.facing, 0.5F, 0.5F, 0.5F
                );
                session.viewingChest = true;
            }
        } finally {
            session.isSwapping = false;
        }

        // Restore cursor stack and sync it to the client AFTER the new GUI opens
        if (!cursorStack.isEmpty()) {
            player.inventory.setItemStack(cursorStack);
            player.updateHeldItem();
        }
    }
}
