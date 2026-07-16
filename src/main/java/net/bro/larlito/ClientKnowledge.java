package net.bro.larlito;

import java.util.HashSet;
import java.util.Set;

public class ClientKnowledge {
    // Наш оперативный кэш изученных предметов на стороне клиента
    private static final Set<String> UNLOCKED_IDS = new HashSet<>();

    public static void setUnlocked(Set<String> unlocked) {
        UNLOCKED_IDS.clear();
        UNLOCKED_IDS.addAll(unlocked);
    }

    public static boolean isUnlocked(String itemId) {
        return UNLOCKED_IDS.contains(itemId);
    }
}