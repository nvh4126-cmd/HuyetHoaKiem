package com.huyetis.huyethoakiem;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Tier rieng: kiem khong bi hong, tinh sat thuong nam o ModItems. */
public class HuyetTier implements Tier {
    public static final HuyetTier INSTANCE = new HuyetTier();

    @Override public int getUses() { return 0; } // 0 = khong bi hong
    @Override public float getSpeed() { return 12.0F; }
    @Override public float getAttackDamageBonus() { return 0.0F; }
    @Override public int getLevel() { return 4; }
    @Override public int getEnchantmentValue() { return 30; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
}
