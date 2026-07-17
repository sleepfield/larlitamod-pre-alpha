package net.bro.larlito;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList; // Добавили импорт списков
import java.util.HashMap;
import java.util.List;      // Добавили импорт списков
import java.util.Map;

@SuppressWarnings("resource")
public class LockedItems {
    // ТЕПЕРЬ ТУТ СПИСОК: Каждому предмету может соответствовать несколько технологий сразу
    private static final Map<Item, List<String>> LOCKED_ITEMS = new HashMap<>();

    // Обновлённый метод: теперь он добавляет технологию в список, а не перезаписывает её
    private static void lock(String technology, Item... items) {
        for (Item item : items) {
            LOCKED_ITEMS.computeIfAbsent(item, k -> new ArrayList<>()).add(technology);
        }
    }

    static {
        // ==========================================
        //             РУЧНАЯ НАСТРОЙКА ЭР
        // ==========================================

        lock("residents",
                Items.EMERALD,
                Items.EMERALD_BLOCK,
                Items.EMERALD_ORE,
                Items.DEEPSLATE_EMERALD_ORE,
                Items.TOTEM_OF_UNDYING

        );

        // --- ЭРА ЖЕЛЕЗА ---
        lock("iron",
                // Руда и ресурсы
                Items.IRON_INGOT,
                Items.RAW_IRON,
                Items.IRON_ORE,
                Items.DEEPSLATE_IRON_ORE,
                Items.IRON_BLOCK,
                Items.RAW_IRON_BLOCK,

                // Инструменты и оружие
                Items.IRON_SWORD,
                Items.IRON_PICKAXE,
                Items.IRON_AXE,
                Items.IRON_SHOVEL,
                Items.IRON_HOE,
                Items.SHEARS,

                // Броня
                Items.IRON_HELMET,
                Items.IRON_CHESTPLATE,
                Items.IRON_LEGGINGS,
                Items.IRON_BOOTS,
                Items.CHAINMAIL_HELMET,
                Items.CHAINMAIL_CHESTPLATE,
                Items.CHAINMAIL_LEGGINGS,
                Items.CHAINMAIL_BOOTS,
                Items.SHIELD,

                // Механизмы из железа
                Items.BUCKET,
                Items.WATER_BUCKET,
                Items.LAVA_BUCKET,
                Items.POWDER_SNOW_BUCKET,
                Items.HOPPER,
                Items.MINECART,
                Items.CAULDRON,
                Items.ANVIL,
                Items.CHIPPED_ANVIL,
                Items.DAMAGED_ANVIL,
                Items.COMPASS,
                Items.PISTON,
                Items.STICKY_PISTON,
                Items.IRON_DOOR,
                Items.IRON_TRAPDOOR,
                Items.FLINT_AND_STEEL,
                Items.RAIL,
                Items.POWERED_RAIL,
                Items.DETECTOR_RAIL,
                Items.ACTIVATOR_RAIL,
                Items.HOPPER_MINECART,
                Items.CHEST_MINECART,
                Items.FURNACE_MINECART,
                Items.TNT_MINECART,
                Items.COD_BUCKET,
                Items.SALMON_BUCKET,
                Items.TROPICAL_FISH_BUCKET,
                Items.PUFFERFISH_BUCKET,
                Items.AXOLOTL_BUCKET,
                Items.TADPOLE_BUCKET,
                Items.MILK_BUCKET,
                Items.CROSSBOW,
                Items.IRON_NUGGET,
                Items.BLAST_FURNACE,
                Items.HEAVY_WEIGHTED_PRESSURE_PLATE
        );

        // --- ЭРА ЗОЛОТА ---
        lock("gold",
                Items.GOLD_INGOT,
                Items.RAW_GOLD,
                Items.GOLD_ORE,
                Items.DEEPSLATE_GOLD_ORE,
                Items.NETHER_GOLD_ORE,
                Items.GOLD_BLOCK,
                Items.RAW_GOLD_BLOCK,
                Items.GOLDEN_SWORD,
                Items.GOLDEN_PICKAXE,
                Items.GOLDEN_AXE,
                Items.GOLDEN_SHOVEL,
                Items.GOLDEN_HOE,
                Items.GOLDEN_HELMET,
                Items.GOLDEN_CHESTPLATE,
                Items.GOLDEN_LEGGINGS,
                Items.GOLDEN_BOOTS,
                Items.CLOCK
        );

        // --- ЭРА АЛМАЗОВ ---
        lock("diamond",
                Items.DIAMOND,
                Items.DIAMOND_ORE,
                Items.DEEPSLATE_DIAMOND_ORE,
                Items.DIAMOND_BLOCK,
                Items.DIAMOND_SWORD,
                Items.DIAMOND_PICKAXE,
                Items.DIAMOND_AXE,
                Items.DIAMOND_SHOVEL,
                Items.DIAMOND_HOE,
                Items.DIAMOND_HELMET,
                Items.DIAMOND_CHESTPLATE,
                Items.DIAMOND_LEGGINGS,
                Items.DIAMOND_BOOTS,
                Items.ENCHANTING_TABLE,
                Items.NOTE_BLOCK,
                Items.JUKEBOX
        );

        // ПРИМЕР ИСПОЛЬЗОВАНИЯ ДЛЯ ТЕСТА (можно раскомментировать, если создашь эру "trade"):
        // lock("trade", Items.IRON_INGOT);
    }

    public static void rebuildRecipeTree(Iterable<Recipe<?>> recipes) {
        System.out.println("[LarlitaMod] Используется ручная блокировка предметов. Авто-сканирование пропущено.");
    }

    // Прокачанная проверка блокировки: проверяет абсолютно все привязанные технологии
    public static boolean isLocked(Item item, @Nullable Player player) {
        List<String> requiredKnowledges = LOCKED_ITEMS.get(item);

        if (requiredKnowledges != null) {
            for (String knowledge : requiredKnowledges) {
                boolean hasKnowledge;

                if (player != null) {
                    if (player.level().isClientSide()) {
                        hasKnowledge = ClientKnowledge.isUnlocked(knowledge);
                    } else {
                        hasKnowledge = KnowledgeManager.hasKnowledge(player, knowledge);
                    }
                } else {
                    hasKnowledge = ClientKnowledge.isUnlocked(knowledge);
                }

                // Если у игрока НЕТ ХОТЯ БЫ ОДНОЙ из нужных технологий — предмет железно блокируется!
                if (!hasKnowledge) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isLocked(Item item) {
        return isLocked(item, null);
    }

    public static String getHiddenName(Item item) {
        return "???";
    }
}