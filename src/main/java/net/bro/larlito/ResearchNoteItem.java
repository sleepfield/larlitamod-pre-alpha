package net.bro.larlito;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ResearchNoteItem extends Item {
    public static final ResourceLocation OPEN_BOOK_PACKET_ID = new ResourceLocation("larlitamod", "open_book");

    public ResearchNoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            var nbt = stack.getTag();
            if (nbt != null && nbt.contains("tech")) {
                String tech = nbt.getString("tech");

                // 1. Игрок уже изучил рецепт ранее -> Просто открываем книгу почитать
                if (KnowledgeManager.hasKnowledge(serverPlayer, tech)) {
                    openLoreBook(serverPlayer, tech);
                }
                // 2. Игрок изучает рецепт ВПЕРВЫЕ
                else {
                    KnowledgeManager.unlock(serverPlayer, tech);

                    // Звуковой эффект триумфа
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);

                    serverPlayer.sendSystemMessage(Component.literal("§aВы успешно изучили рецепт: §6" + getTechNameInRussian(tech) + "§a!"));

                    // Открываем лор-книгу
                    openLoreBook(serverPlayer, tech);
                }
            } else {
                serverPlayer.sendSystemMessage(Component.literal("§cЭтот рецепт пуст, чернила стерлись от времени."));
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    // Отправляем пакет на клиент
    private void openLoreBook(ServerPlayer player, String tech) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(tech);
        ServerPlayNetworking.send(player, OPEN_BOOK_PACKET_ID, buf);
    }

    private String getTechNameInRussian(String tech) {
        if ("iron".equals(tech)) return "Железный Век";
        if ("copper".equals(tech)) return "Медный Век";
        return tech;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag context) {
        var nbt = stack.getTag();
        if (nbt != null && nbt.contains("tech")) {
            String tech = nbt.getString("tech");
            tooltip.add(Component.literal("§7Содержит рецепт: §e" + getTechNameInRussian(tech)));
            tooltip.add(Component.literal("§8§o[Нажмите ПКМ, чтобы изучить]"));
        } else {
            tooltip.add(Component.literal("§7Старинный пожелтевший рецепт..."));
        }
    }
}