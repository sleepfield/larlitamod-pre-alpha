package net.bro.larlito.mixin;

import net.bro.larlito.LockedItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
public class AbstractFurnaceBlockEntityMixin {

    @Inject(method = "canBurn", at = @At("HEAD"), cancellable = true)
    private static void larlitamod$blockLockedSmelting(RegistryAccess registryAccess, @Nullable Recipe<?> recipe, NonNullList<ItemStack> slots, int maxStackSize, CallbackInfoReturnable<Boolean> cir) {
        // Слот 0 — это входной слот печки
        ItemStack input = slots.get(0);
        if (!input.isEmpty() && LockedItems.isLocked(input.getItem())) {
            cir.setReturnValue(false);
            return;
        }

        // На всякий случай проверяем и результат рецепта плавки
        if (recipe != null) {
            ItemStack result = recipe.getResultItem(registryAccess);
            if (!result.isEmpty() && LockedItems.isLocked(result.getItem())) {
                cir.setReturnValue(false);
            }
        }
    }
}