package net.bro.larlito;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class LarlitaCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("larlita")
                    .requires(source -> source.hasPermission(2)) // Нужен статус оператора (OP)
                    .then(Commands.literal("unlock")
                            .then(Commands.literal("iron")
                                    .executes(LarlitaCommands::unlockIron)
                            )
                    )
                    .then(Commands.literal("lock")
                            .then(Commands.literal("iron")
                                    .executes(LarlitaCommands::lockIron)
                            )
                    )
            );
        });
    }

    private static int unlockIron(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = context.getSource().getPlayerOrException();
            // Выдаем знание на сервере (оно само синхронизирует клиент!)
            KnowledgeManager.unlock(player, "iron");
            context.getSource().sendSuccess(() -> Component.literal("§aТехнология [Железо] разблокирована для " + player.getScoreboardName()), true);
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cОшибка: Эту команду может выполнять только игрок!"));
        }
        return 1;
    }

    private static int lockIron(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = context.getSource().getPlayerOrException();
            // Забираем знание на сервере
            KnowledgeManager.lock(player, "iron");
            context.getSource().sendSuccess(() -> Component.literal("§cТехнология [Железо] заблокирована для " + player.getScoreboardName()), true);
        } catch (Exception e) {
            context.getSource().sendFailure(Component.literal("§cОшибка: Эту команду может выполнять только игрок!"));
        }
        return 1;
    }
}