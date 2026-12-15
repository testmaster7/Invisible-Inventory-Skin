package io.github.testmaster7.invisible.mixin;

import io.github.testmaster7.invisible.InvisibleInventorySkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
abstract class InventoryPreviewMixin {
    @Inject(method = "extractEntityInInventoryFollowsMouse", at = @At("HEAD"), cancellable = true)
    private static void invisibleInventorySkin$hidePreview(GuiGraphicsExtractor graphics,
            int left, int top, int right, int bottom, int size, float offset,
            float mouseX, float mouseY, LivingEntity entity, CallbackInfo callback) {
        if (!InvisibleInventorySkin.isHidden()) return;
        Minecraft client = Minecraft.getInstance();
        if (entity != client.player || !InvisibleInventorySkin.isInventory(client.gui.screen())) return;

        // Use the actual preview bounds so recipe book shifts and GUI scaling are respected.
        graphics.fill(left, top, right, bottom, 0xFF000000);
        callback.cancel();
    }
}
