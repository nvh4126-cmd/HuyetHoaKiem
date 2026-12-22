package com.huyetis.huyethoakiem;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HuyetHoaKiemMod.MODID);

    // Sat thuong tong = 1 (tay khong) + 0 (tier) + 199 = 200
    // Toc do danh    = 4 (mac dinh nguoi choi) - 2 = 2
    public static final RegistryObject<Item> HUYET_HOA_KIEM = ITEMS.register("huyet_hoa_kiem",
            () -> new HuyetHoaKiemItem(HuyetTier.INSTANCE, 199, -2.0F,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    /** Item an, chi dung de ve mo hinh re cay anh dao (khong nam trong tab sang tao). */
    public static final RegistryObject<Item> CHERRY_ROOTS = ITEMS.register("cherry_roots",
            () -> new Item(new Item.Properties()));
}
