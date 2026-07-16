package net.bro.larlito.mixin;

import net.bro.larlito.LockedItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public class CraftingMenuMixin {

    @Inject(method = "slotChangedCraftingGrid", at = @At("TAIL"))
    private static void larlitamod$blockLockedCrafts(AbstractContainerMenu menu, Level level, Player player, CraftingContainer craftingContainer, ResultContainer resultContainer, CallbackInfo ci) {
        // Теперь метод снова "private static void", как и требует игра!

        ItemStack result = resultContainer.getItem(0);

        // 1. ПРОВЕРКА РЕЗУЛЬТАТА: Если игрок пытается получить неизвестный предмет
        if (!result.isEmpty() && LockedItems.isLocked(result.getItem())) {
            resultContainer.setItem(0, ItemStack.EMPTY); // Стираем результат
            return;
        }

        // 2. ПРОВЕРКА ИНГРЕДИЕНТОВ: Если игрок использует неизвестный материал в сетке
        for (int i = 0; i < craftingContainer.getContainerSize(); i++) {
            ItemStack ingredient = craftingContainer.getItem(i);

            if (!ingredient.isEmpty() && LockedItems.isLocked(ingredient.getItem())) {
                resultContainer.setItem(0, ItemStack.EMPTY);
                return;
            }
        }
    }
}