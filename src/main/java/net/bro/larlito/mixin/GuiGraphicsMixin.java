package net.bro.larlito.mixin;

import net.bro.larlito.LockedItems;
import net.bro.larlito.ResearchNoteItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation; // Новый импорт для работы с текстурами
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("unused")
@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {

    // Указываем точный путь к твоей нарисованной текстуре знака вопроса
    private static final ResourceLocation QUESTION_MARK_TEXTURE = new ResourceLocation("larlitamod", "textures/item/question_mark.png");

    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    private void larlitamod$renderQuestionMarks(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        GuiGraphics guiGraphics = (GuiGraphics) (Object) this;

        guiGraphics.pose().pushPose();
        // Сдвигаем рисование вперед по оси Z, чтобы текстура легла строго НАД предметом
        guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);

        // 1. Если предмет ЗАБЛОКИРОВАН — рисуем твою кастомную PNG-текстуру вместо стандартного шрифта!
        if (LockedItems.isLocked(stack.getItem())) {
            // Отрисовываем плоскую пиксельную текстуру 16х16 ровно в границы слота
            guiGraphics.blit(QUESTION_MARK_TEXTURE, x, y, 0, 0, 16, 16, 16, 16);
        }
        // 2. Если это НАШ РЕЦЕПТ — оставляем аккуратную зеленую текстовую метку в углу[cite: 3]
        else if (stack.getItem() instanceof ResearchNoteItem) {
            guiGraphics.drawString(font, "§a§l?", x + 10, y + 8, 0xFFFFFF, true);
        }

        guiGraphics.pose().popPose();
    }
}