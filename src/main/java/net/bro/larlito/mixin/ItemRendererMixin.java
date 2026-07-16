package net.bro.larlito.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.bro.larlito.ClientKnowledge;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    // Перехватываем буфер отрисовки предмета прямо перед рендером
    @ModifyVariable(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private MultiBufferSource larlitamod$wrapBufferSource(MultiBufferSource source, ItemStack stack) {
        if (!stack.isEmpty() && net.bro.larlito.LockedItems.isLocked(stack.getItem())) {
            return renderType -> new SilhouetteVertexConsumer(source.getBuffer(renderType));
        }
        return source;
    }

    // Наш кастомный VertexConsumer, который на лету красит модель в черный цвет
    private static class SilhouetteVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;

        public SilhouetteVertexConsumer(VertexConsumer delegate) {
            this.delegate = delegate;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            // Заставляем цвет быть абсолютно черным (0, 0, 0), но сохраняем прозрачность (a)
            delegate.color(0, 0, 0, a);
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
            delegate.defaultColor(0, 0, 0, a);
        }

        @Override
        public void unsetDefaultColor() {
            delegate.unsetDefaultColor();
        }

        // Перехватываем bulk-рендер (быструю отрисовку полигонов модели) и сбрасываем цвета в ноль
        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, int light, int overlay) {
            delegate.putBulkData(pose, quad, 0.0F, 0.0F, 0.0F, light, overlay);
        }

        @Override
        public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightnesses, float red, float green, float blue, int[] lights, int overlay, boolean useQuadColorData) {
            delegate.putBulkData(pose, quad, brightnesses, 0.0F, 0.0F, 0.0F, lights, overlay, useQuadColorData);
        }
    }
}