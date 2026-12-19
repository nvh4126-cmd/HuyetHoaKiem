package com.huyetis.huyethoakiem;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HuyetHoaKiemMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.huyethoakiem"))
                    .icon(() -> new ItemStack(ModItems.HUYET_HOA_KIEM.get()))
                    .displayItems((params, output) -> output.accept(ModItems.HUYET_HOA_KIEM.get()))
                    .build());
}
