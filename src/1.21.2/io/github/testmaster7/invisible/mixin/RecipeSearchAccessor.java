package io.github.testmaster7.invisible.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeSearchAccessor {
    @Accessor("searchBox")
    EditBox invisibleInventorySkin$getSearchBox();
}
