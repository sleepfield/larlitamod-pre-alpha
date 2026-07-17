package net.bro.larlito;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public class CopperArmorMaterial implements ArmorMaterial {
    public static final CopperArmorMaterial INSTANCE = new CopperArmorMaterial();

    private static final int[] BASE_DURABILITY = new int[]{13, 15, 16, 11};

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return BASE_DURABILITY[type.ordinal()] * 11;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> 1;      // Было 2 -> уменьшили на 1, как ты и просил!
            case CHESTPLATE -> 4;  // Вместо 4.5 ставим целое 4 (железный дает 6)
            case LEGGINGS -> 3;    // Вместо 3.5 ставим целое 3 (железные дают 5)
            case BOOTS -> 1;       // Ботинки оставляем на 1
        };
    }

    @Override
    public int getEnchantmentValue() { return 9; }
    @Override
    public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_IRON; }
    @Override
    public Ingredient getRepairIngredient() { return Ingredient.of(Items.COPPER_INGOT); }
    @Override
    public String getName() { return "copper"; }
    @Override
    public float getToughness() { return 0.0F; }
    @Override
    public float getKnockbackResistance() { return 0.0F; }
}