package pl.signoffhand;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import org.lwjgl.glfw.GLFW;

public class SignOffhandClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping swapKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.signoffhand.swap",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.signoffhand"));

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractSignEditScreen)) {
                return;
            }
            ScreenKeyboardEvents.allowKeyPress(screen).register((current, key, scancode, modifiers) -> {
                if (!swapKey.matches(key, scancode)) {
                    return true;
                }
                if (client.player != null && !client.player.isSpectator() && client.getConnection() != null) {
                    // Ten sam pakiet, ktory gra wysyla po nacisnieciu F
                    client.getConnection().send(new ServerboundPlayerActionPacket(
                            ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                            BlockPos.ZERO,
                            Direction.DOWN));
                }
                return false;
            });
        });
    }
}
