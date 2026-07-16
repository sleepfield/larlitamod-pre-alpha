package net.bro.larlito.mixin;

import net.bro.larlito.LockedItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

// Подавляем все ложные предупреждения IDEA для Mixin-кода
@SuppressWarnings({"unused", "ConstantConditions"})
@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void larlitamod$blockLockedUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        Player player = context.getPlayer();
        if (player != null && player.isCreative()) {
            return;
        }

        if (LockedItems.isLocked(stack.getItem(), player)) {
            // ИСПРАВЛЕНО: Теперь используем правильный метод level()
            if (player != null && !player.level().isClientSide()) {
                String message = stack.getItem() instanceof BlockItem
                        ? "§cВы не знаете, как разместить этот блок!"
                        : "§cВы не понимаете, как использовать этот предмет!";
                player.sendSystemMessage(Component.literal(message));
            }
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }

    @Inject(method = "getTooltipLines", at = @At("RETURN"), cancellable = true)
    private void larlitamod$hideLockedTooltipNames(@Nullable Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (player == null || player.isCreative()) {
            return;
        }

        if (LockedItems.isLocked(stack.getItem(), player)) {
            List<Component> tooltip = cir.getReturnValue();
            if (tooltip != null && !tooltip.isEmpty()) {
                List<Component> modifiedTooltip = new ArrayList<>(tooltip);
                String hiddenName = LockedItems.getHiddenName(stack.getItem());

                modifiedTooltip.set(0, Component.literal(hiddenName));
                cir.setReturnValue(modifiedTooltip);
            }
        }
    }

    @Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
    private void larlitamod$reduceDestroySpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (LockedItems.isLocked(stack.getItem())) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "isCorrectToolForDrops", at = @At("HEAD"), cancellable = true)
    private void larlitamod$blockCorrectToolForDrops(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (LockedItems.isLocked(stack.getItem())) {
            cir.setReturnValue(false);
        }
    }
}