package com.r4l.backpack_chest.handlers;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

import com.r4l.backpack_chest.Reference;

@SideOnly(Side.CLIENT)
public class KeybindHandler {

    public static KeyBinding ACTION_KEY;

    public static void init() {
        ACTION_KEY = new KeyBinding(
            "key." + Reference.MOD_ID + ".action",
            Keyboard.KEY_R,
            "key.categories." + Reference.MOD_ID
            );

        ClientRegistry.registerKeyBinding(ACTION_KEY);
    }
}