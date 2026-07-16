package net.bro.larlito;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.player.Player; // Импорт игрока
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable; // Импорт Nullable
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LockedItems {
    private static final Map<Item, String> BASE_LOCKED_ITEMS = new HashMap<>();
    private static final Map<Item, String> DYNAMIC_LOCKED_ITEMS = new ConcurrentHashMap<>();

    static {
        // --- ЭРА ЖЕЛЕЗА ---
        BASE_LOCKED_ITEMS.put(Items.IRON_INGOT, "iron");
        BASE_LOCKED_ITEMS.put(Items.RAW_IRON, "iron");
        BASE_LOCKED_ITEMS.put(Items.IRON_ORE, "iron");
        BASE_LOCKED_ITEMS.put(Items.DEEPSLATE_IRON_ORE, "iron");

        DYNAMIC_LOCKED_ITEMS.putAll(BASE_LOCKED_ITEMS);
    }

    public static void rebuildRecipeTree(Iterable<Recipe<?>> recipes) {
        System.out.println("[LarlitaMod] Начинаем авто-сканирование рецептов...");

        DYNAMIC_LOCKED_ITEMS.clear();
        DYNAMIC_LOCKED_ITEMS.putAll(BASE_LOCKED_ITEMS);

        for (int pass = 0; pass < 5; pass++) {
            boolean addedAny = false;

            for (Recipe<?> recipe : recipes) {
                try {
                    ItemStack resultStack = recipe.getResultItem(RegistryAccess.EMPTY);
                    if (resultStack.isEmpty()) continue;

                    Item resultItem = resultStack.getItem();
                    if (DYNAMIC_LOCKED_ITEMS.containsKey(resultItem)) continue;

                    for (Ingredient ingredient : recipe.getIngredients()) {
                        boolean hasLockedIngredient = false;
                        String foundTech = null;

                        for (ItemStack stack : ingredient.getItems()) {
                            Item item = stack.getItem();
                            if (DYNAMIC_LOCKED_ITEMS.containsKey(item)) {
                                hasLockedIngredient = true;
                                foundTech = DYNAMIC_LOCKED_ITEMS.get(item);
                                break;
                            }
                        }

                        if (hasLockedIngredient && foundTech != null) {
                            DYNAMIC_LOCKED_ITEMS.put(resultItem, foundTech);
                            addedAny = true;
                            break;
                        }
                    }
                } catch (Exception ignored) {}
            }
            if (!addedAny) break;
        }
        System.out.println("[LarlitaMod] Сканирование завершено! Заблокировано: " + DYNAMIC_LOCKED_ITEMS.size());
    }

    public static boolean isLocked(Item item, @Nullable Player player) {
        if (DYNAMIC_LOCKED_ITEMS.containsKey(item)) {
            String requiredKnowledge = DYNAMIC_LOCKED_ITEMS.get(item);
            if (player != null) {
                // ИСПРАВЛЕНО: Теперь используем правильный метод level()
                if (player.level().isClientSide()) {
                    return !ClientKnowledge.isUnlocked(requiredKnowledge);
                } else {
                    return !KnowledgeManager.hasKnowledge(player, requiredKnowledge);
                }
            }
            return !ClientKnowledge.isUnlocked(requiredKnowledge);
        }
        return false;
    }

    public static boolean isLocked(Item item) {
        return isLocked(item, null);
    }

    public static String getHiddenName(Item item) {
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath();

        if (id.contains("ore") || id.startsWith("raw_")) {
            return "Неизвестная руда";
        } else if (item instanceof ArmorItem) {
            return "Неизвестная броня";
        } else if (item instanceof BlockItem) {
            return "Неизвестный блок";
        } else if (id.endsWith("_ingot") || id.endsWith("_nugget")) {
            return "Неизвестный материал";
        } else {
            return "Неизвестный предмет";
        }
    }
}