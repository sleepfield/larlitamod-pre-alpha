package net.bro.larlito;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;

public class LarlitaEvents {

    public static void register() {
        // 1. Блокируем использование предметов в воздухе (ПКМ: еда, луки, запуск элитр)
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (player.isCreative()) return InteractionResultHolder.pass(player.getItemInHand(hand));

            if (LockedItems.isLocked(player.getItemInHand(hand).getItem())) {
                if (!level.isClientSide()) {
                    player.sendSystemMessage(Component.literal("§cВы не понимаете, как этим пользоваться!"));
                }
                return InteractionResultHolder.fail(player.getItemInHand(hand));
            }
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        });

        // 2. Блокируем удары неизвестным оружием (ЛКМ по мобам)
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (player.isCreative()) return InteractionResult.PASS;

            if (LockedItems.isLocked(player.getItemInHand(hand).getItem())) {
                if (!level.isClientSide()) {
                    player.sendSystemMessage(Component.literal("§cЭто оружие слишком тяжелое и непонятное для вас!"));
                }
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        // 3. Блокируем клики по мобам (ПКМ: подстричь овцу, подоить корову)
        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (player.isCreative()) return InteractionResult.PASS;

            if (LockedItems.isLocked(player.getItemInHand(hand).getItem())) {
                if (!level.isClientSide()) {
                    player.sendSystemMessage(Component.literal("§cВы не знаете, как применить это на существе!"));
                }
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }
}