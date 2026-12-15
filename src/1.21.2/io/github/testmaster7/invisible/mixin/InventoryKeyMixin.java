package io.github.testmaster7.invisible.mixin;

import io.github.testmaster7.invisible.InvisibleInventorySkin;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class InventoryKeyMixin {
    // Open screens consume gameplay keys. Handle only a fresh press inside the inventory.
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void invisibleInventorySkin$toggle(long window, int key, int scan, int action, int modifiers, CallbackInfo callback) {
        Minecraft client = Minecraft.getInstance();
        if (action != InputConstants.PRESS || window != client.getWindow().getWindow()
            || !InvisibleInventorySkin.isInventory(client.screen)
            || !InvisibleInventorySkin.toggleKey().matches(key, scan)) return;

        for (var child : client.screen.children()) {
            if (child instanceof RecipeBookComponent<?> book && book.isVisible()) {
                var search = ((RecipeSearchAccessor) book).invisibleInventorySkin$getSearchBox();
                if (search != null && search.isFocused()) return;
            }
        }
        InvisibleInventorySkin.toggleVisibility();
        callback.cancel();
    }
}
