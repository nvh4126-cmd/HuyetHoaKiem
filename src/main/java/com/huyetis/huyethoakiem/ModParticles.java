package com.huyetis.huyethoakiem;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, HuyetHoaKiemMod.MODID);

    /** Vet chem nho khi vung kiem. Goc xoay (radian) gui qua xSpeed. */
    public static final RegistryObject<SimpleParticleType> SLASH =
            PARTICLES.register("slash", () -> new SimpleParticleType(true));

    /** Vet chem khi bay cua ky nang. Huong bay gui qua xSpeed/ySpeed/zSpeed. */
    public static final RegistryObject<SimpleParticleType> WAVE =
            PARTICLES.register("wave", () -> new SimpleParticleType(true));
}
