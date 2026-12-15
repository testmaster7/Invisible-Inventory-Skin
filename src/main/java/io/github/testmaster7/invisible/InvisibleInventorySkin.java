package io.github.testmaster7.invisible;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class InvisibleInventorySkin implements ClientModInitializer {
    private static final String ID = "invisible_inventory_skin";
    private static final Path VISIBLE_MARKER = FabricLoader.getInstance().getConfigDir()
        .resolve("invisible-inventory-skin.visible");
    private static boolean hidden;
    private static KeyMapping toggle;

    @Override
    public void onInitializeClient() {
        hidden = !Files.exists(VISIBLE_MARKER);
        toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key." + ID + ".toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_U,
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "controls"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                if (client.player != null) toggleVisibility();
            }
        });
    }

    public static boolean isInventory(Screen screen) {
        return screen instanceof InventoryScreen
            || (screen instanceof CreativeModeInventoryScreen creative && creative.isInventoryOpen());
    }

    public static boolean isHidden() {
        return hidden;
    }

    public static KeyMapping toggleKey() {
        return toggle;
    }

    public static void toggleVisibility() {
        hidden = !hidden;
        try {
            if (hidden) {
                Files.deleteIfExists(VISIBLE_MARKER);
            } else {
                Files.createDirectories(VISIBLE_MARKER.getParent());
                Files.writeString(VISIBLE_MARKER, "visible");
            }
        } catch (IOException error) {
            LoggerFactory.getLogger(ID).warn("Could not save inventory preview visibility", error);
        }
    }
}
