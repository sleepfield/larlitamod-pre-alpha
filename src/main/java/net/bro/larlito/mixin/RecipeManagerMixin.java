package net.bro.larlito.mixin;

import net.bro.larlito.LockedItems;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public class RecipeManagerMixin {

    // Внедряемся в момент, когда игра загружает или обновляет список рецептов
    @Inject(method = "replaceRecipes", at = @At("TAIL"))
    private void larlitamod$onRecipesLoaded(Iterable<Recipe<?>> recipes, CallbackInfo ci) {
        LockedItems.rebuildRecipeTree(recipes);
    }
}