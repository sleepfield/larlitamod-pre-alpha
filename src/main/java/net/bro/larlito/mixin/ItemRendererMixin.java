package net.bro.larlito.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.bro.larlito.Larlitamod;
import net.bro.larlito.LockedItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("unused")
@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    // Храним чистый оригинальный буфер, чтобы знак вопроса не был темным
    private static final ThreadLocal<MultiBufferSource> ORIGINAL_BUFFER = new ThreadLocal<>();

    @Inject(method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V", at = @At("HEAD"))
    private void larlitamod$captureOriginalBuffer(ItemStack stack, ItemDisplayContext displayContext, boolean leftHanded, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, BakedModel model, CallbackInfo ci) {
        ORIGINAL_BUFFER.set(bufferSource);
    }

    // 1. Первый проход: Превращаем оригинальный заблокированный предмет в узнаваемую темную тень
    @ModifyVariable(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private MultiBufferSource larlitamod$wrapBufferSource(MultiBufferSource source, ItemStack stack) {
        if (!stack.isEmpty() && LockedItems.isLocked(stack.getItem())) {
            return renderType -> new ShadowVertexConsumer(source.getBuffer(renderType));
        }
        return source;
    }

    // 2. Второй проход: Накладываем сочный и яркий знак вопроса строго поверх тени без мерцания и багов
    @Inject(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("TAIL")
    )
    private void larlitamod$renderQuestionMarkOverlay(ItemStack stack, ItemDisplayContext displayContext, boolean leftHanded, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, BakedModel model, CallbackInfo ci) {
        try {
            if (!stack.isEmpty() && LockedItems.isLocked(stack.getItem()) && !stack.is(Larlitamod.QUESTION_MARK) && displayContext != ItemDisplayContext.GUI) {
                ItemRenderer renderer = (ItemRenderer) (Object) this;

                ItemStack questionStack = new ItemStack(Larlitamod.QUESTION_MARK);
                BakedModel questionModel = renderer.getModel(questionStack, null, null, 0);

                MultiBufferSource origSource = ORIGINAL_BUFFER.get();
                if (origSource == null) origSource = bufferSource;

                // Включаем смещение полигонов (убиваем Z-fighting на уровне видеокарты)
                RenderSystem.enablePolygonOffset();
                RenderSystem.polygonOffset(-1.0F, -3.0F);

                // Рендерим знак вопроса через чистый буфер с максимальной яркостью 15728880 (Full Bright)
                renderer.render(questionStack, displayContext, leftHanded, poseStack, origSource, 15728880, combinedOverlay, questionModel);

                // Выключаем смещение, чтобы не сломать рендер других объектов игры
                RenderSystem.disablePolygonOffset();
            }
        } finally {
            // Обязательно очищаем поток, предотвращая утечки памяти
            ORIGINAL_BUFFER.remove();
        }
    }

    // Фильтр плавной тени (оставляет 15% яркости оригинального предмета для контуров)
    private static class ShadowVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;

        public ShadowVertexConsumer(VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            delegate.color(r / 6, g / 6, b / 6, a);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
            delegate.defaultColor(r / 6, g / 6, b / 6, a);
        }

        @Override
        public void unsetDefaultColor() {
            delegate.unsetDefaultColor();
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, int light, int overlay) {
            delegate.putBulkData(pose, quad, red * 0.15F, green * 0.15F, blue * 0.15F, light, overlay);
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightnesses, float red, float green, float blue, int[] lights, int overlay, boolean useQuadColorData) {
            delegate.putBulkData(pose, quad, brightnesses, red * 0.15F, green * 0.15F, blue * 0.15F, lights, overlay, useQuadColorData);
        }
    }
}