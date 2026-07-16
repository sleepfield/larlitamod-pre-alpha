package net.bro.larlito.mixin;

import net.bro.larlito.LockedItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public class AbstractContainerMenuMixin {

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void larlitamod$blockLockedArmorEquip(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (slotId < 0 || slotId >= menu.slots.size()) return;

        Slot slot = menu.getSlot(slotId);
        ItemStack carried = menu.getCarried();

        // 1. Перетаскивание заблокированной брони курсором в слоты брони
        if (larlitamod$isArmorSlot(menu, slotId) && !carried.isEmpty() && LockedItems.isLocked(carried.getItem())) {
            ci.cancel();
            return;
        }

        // 2. Быстрое перетаскивание (Shift-click) заблокированной брони из инвентаря
        if (clickType == ClickType.QUICK_MOVE) {
            ItemStack stackInSlot = slot.getItem();
            if (!stackInSlot.isEmpty() && LockedItems.isLocked(stackInSlot.getItem())) {
                // Блокируем быстрый перенос только если это броня или элитры, чтобы они не улетали в слоты экипировки
                if (stackInSlot.getItem() instanceof ArmorItem || stackInSlot.getItem() instanceof ElytraItem) {
                    ci.cancel();
                    return;
                }
            }
        }

        // 3. Смена предметов через горячие клавиши (цифры 1-9) при наведении на слот брони
        if (clickType == ClickType.SWAP && larlitamod$isArmorSlot(menu, slotId)) {
            ItemStack hotbarStack = player.getInventory().getItem(button);
            if (!hotbarStack.isEmpty() && LockedItems.isLocked(hotbarStack.getItem())) {
                ci.cancel();
            }
        }
    }

    private boolean larlitamod$isArmorSlot(AbstractContainerMenu menu, int slotId) {
        // В ванильном инвентаре слоты 5-8 — это броня, а 45 — левая рука
        if (menu instanceof net.minecraft.world.inventory.InventoryMenu) {
            return (slotId >= 5 && slotId <= 8) || slotId == 45;
        }
        return false;
    }
}