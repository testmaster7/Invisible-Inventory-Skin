package testmaster7.qa;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

// Compiled into a separate test-only mod, never included in the release.
public class LaunchCheck implements ClientModInitializer {
    int ticks;
    Screen expected;
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (ticks == 0 && (!(mc.gui.screen() instanceof TitleScreen) || mc.gui.overlay()!=null)) return;
            try {
                if (++ticks == 25) {
                    Class.forName("net.minecraft.client.gui.screens.inventory.InventoryScreen",false,getClass().getClassLoader());
                    Class.forName("net.minecraft.client.gui.screens.recipebook.RecipeBookComponent",false,getClass().getClassLoader());
                    Class.forName("net.minecraft.client.KeyboardHandler",false,getClass().getClassLoader());
                    expected = new KeyBindsScreen(mc.gui.screen(),mc.options);
                    mc.gui.setScreen(expected);
                }
                if (ticks == 65) {
                    if (mc.gui.screen()!=expected) throw new AssertionError("Screen changed unexpectedly");
                    System.out.println("LEGACY_CHECK_OK "+expected.getClass().getName());
                }
            } catch (Exception error) { throw new RuntimeException(error); }
        });
    }
}
