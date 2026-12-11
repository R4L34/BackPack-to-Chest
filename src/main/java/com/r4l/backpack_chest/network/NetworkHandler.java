package com.r4l.backpack_chest.network;


import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {

    // Replace "yourmodid" with your @Mod modid
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel("yourmodid");

    private static int packetId = 0;

    public static void register() {
        INSTANCE.registerMessage(PacketSwapGui.Handler.class, PacketSwapGui.class, packetId++, Side.SERVER);
    }
}