package net.bro.larlito;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;

public class LarlitaNetworking {
    public static final ResourceLocation SYNC_KNOWLEDGE_PACKET = new ResourceLocation("larlitamod", "sync_knowledge");

    public static void sendSyncPacket(ServerPlayer player, Set<String> unlockedIds) {
        FriendlyByteBuf buf = PacketByteBufs.create();

        buf.writeInt(unlockedIds.size());
        for (String id : unlockedIds) {
            // Используем writeUtf вместо writeString!
            buf.writeUtf(id);
        }

        ServerPlayNetworking.send(player, SYNC_KNOWLEDGE_PACKET, buf);
    }

    public static void registerClientReceivers() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC_KNOWLEDGE_PACKET, (client, handler, buf, responseSender) -> {
            int size = buf.readInt();
            Set<String> unlocked = new HashSet<>();
            for (int i = 0; i < size; i++) {
                // Используем readUtf вместо readString!
                unlocked.add(buf.readUtf());
            }

            client.execute(() -> ClientKnowledge.setUnlocked(unlocked));
        });
    }
}