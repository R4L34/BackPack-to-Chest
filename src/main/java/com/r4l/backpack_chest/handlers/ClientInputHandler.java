package com.r4l.backpack_chest.handlers;

import org.lwjgl.input.Keyboard;

import com.r4l.backpack_chest.network.NetworkHandler;
import com.r4l.backpack_chest.network.PacketSwapGui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClientInputHandler {

    @SubscribeEvent
    public void onKeyInput(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (!(event.getGui() instanceof GuiContainer)) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || !BackpackSwapManager.isValidBackpack(mc.player.getHeldItemMainhand())) {
            return;
        }

        // Only fire on initial key press (not key release or held repeat)
        if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) {
            int key = Keyboard.getEventKey();
            if (key == Keyboard.KEY_LEFT || key == Keyboard.KEY_RIGHT) {
                NetworkHandler.INSTANCE.sendToServer(new PacketSwapGui());
                event.setCanceled(true);
            }
        }
    }
}