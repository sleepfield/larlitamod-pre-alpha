package net.bro.larlito;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class CopperToolMaterial implements Tier {
    public static final CopperToolMaterial INSTANCE = new CopperToolMaterial();

    @Override
    public int getUses() { return 180; } // Прочность (у камня 131, у железа 250)
    @Override
    public float getSpeed() { return 5.0F; } // Скорость копания
    @Override
    public float getAttackDamageBonus() { return 1.5F; } // Бонусный урон
    @Override
    public int getLevel() { return 1; } // Уровень добычи (как у камня, может добывать железо)
    @Override
    public int getEnchantmentValue() { return 10; } // Шанс хороших чар
    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.COPPER_INGOT); // Чинится медными слитками
    }
}