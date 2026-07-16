package net.bro.larlito;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class KnowledgeManager {
    // Хранилище: UUID Игрока -> Список изученных им технологий
    private static final Map<UUID, Set<String>> PLAYER_KNOWLEDGE = new HashMap<>();

    // ID пакета для синхронизации сервера с клиентом
    public static final ResourceLocation SYNC_PACKET_ID = new ResourceLocation("larlitamod", "sync_knowledge");

    public static boolean hasKnowledge(Player player, String tech) {
        return PLAYER_KNOWLEDGE.getOrDefault(player.getUUID(), new HashSet<>()).contains(tech);
    }

    public static void unlock(ServerPlayer player, String tech) {
        PLAYER_KNOWLEDGE.computeIfAbsent(player.getUUID(), k -> new HashSet<>()).add(tech);
        sync(player);
    }

    public static void lock(ServerPlayer player, String tech) {
        Set<String> knowledges = PLAYER_KNOWLEDGE.get(player.getUUID());
        if (knowledges != null) {
            knowledges.remove(tech);
            sync(player);
        }
    }

    // Отправка актуальных знаний игрока на его клиент
    public static void sync(ServerPlayer player) {
        Set<String> knowledges = PLAYER_KNOWLEDGE.getOrDefault(player.getUUID(), new HashSet<>());
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeInt(knowledges.size());
        for (String tech : knowledges) {
            buf.writeUtf(tech);
        }
        ServerPlayNetworking.send(player, SYNC_PACKET_ID, buf);
    }
}