package net.bro.larlito.mixin;

import net.bro.larlito.LockedItems;
import net.bro.larlito.ResearchNoteItem; // Наш класс рецепта
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {

    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    private void larlitamod$renderQuestionMarks(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        GuiGraphics guiGraphics = (GuiGraphics) (Object) this;

        // Магия Z-индекса: пушим матрицу и сдвигаем рисование по оси Z вперед на 200 единиц.
        // Это гарантирует, что наши знаки вопроса отрисуются НАД 3D-моделью любого предмета!
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);

        // 1. Если предмет ЗАБЛОКИРОВАН — рисуем КРАСНЫЙ знак вопроса (наша старая логика)
        if (LockedItems.isLocked(stack.getItem())) {
            // Код "§c§l?" делает знак вопроса ярко-красным (§c) и жирным (§l)
            // Рисуем его ближе к центру (x + 6, y + 4)
            guiGraphics.drawString(font, "§c§l?", x + 6, y + 4, 0xFFFFFF, true);
        }
        // 2. Если это НАШ РЕЦЕПТ — рисуем ЗЕЛЕНЫЙ знак вопроса!
        else if (stack.getItem() instanceof ResearchNoteItem) {
            // Код "§a§l?" делает знак вопроса ярко-зеленым (§a) и жирным (§l)
            // Отрисуем его в правом нижнем углу (x + 10, y + 8), чтобы он смотрелся как аккуратная метка
            guiGraphics.drawString(font, "§a§l?", x + 10, y + 8, 0xFFFFFF, true);
        }

        // Обязательно возвращаем матрицу в исходное состояние
        guiGraphics.pose().popPose();
    }
}