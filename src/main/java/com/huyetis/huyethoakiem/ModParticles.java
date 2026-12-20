package com.huyetis.huyethoakiem;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, HuyetHoaKiemMod.MODID);

    /** Vet chem. Goc xoay (radian) duoc gui qua tham so xSpeed. */
    public static final RegistryObject<SimpleParticleType> SLASH =
            PARTICLES.register("slash", () -> new SimpleParticleType(true));
}
