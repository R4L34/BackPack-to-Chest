package com.r4l.backpack_chest.network;

import com.r4l.backpack_chest.handlers.BackpackSwapManager;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketSwapGui implements IMessage {

    // Required empty constructor for Forge
    public PacketSwapGui() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<PacketSwapGui, IMessage> {
        @Override
        public IMessage onMessage(PacketSwapGui message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;

            // Always move off the Netty thread onto the main server thread
            player.getServerWorld().addScheduledTask(() ->
                BackpackSwapManager.handleSwap(player)
            );

            return null;
        }
    }
}