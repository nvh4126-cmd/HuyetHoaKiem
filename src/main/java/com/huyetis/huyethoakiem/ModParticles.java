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

    /** Vet chem khi bay cua ky nang X. Huong bay gui qua xSpeed/ySpeed/zSpeed. */
    public static final RegistryObject<SimpleParticleType> WAVE =
            PARTICLES.register("wave", () -> new SimpleParticleType(true));

    /** Vong phep thuc duoi dat (ky nang Z). xSpeed = ban kinh, ySpeed = goc xoay (radian). */
    public static final RegistryObject<SimpleParticleType> GATE =
            PARTICLES.register("gate", () -> new SimpleParticleType(true));

    /** Re cay anh dao moc len. xSpeed = chieu cao, ySpeed = thoi gian ton tai (tick). */
    public static final RegistryObject<SimpleParticleType> ROOT =
            PARTICLES.register("root", () -> new SimpleParticleType(true));

    /** Hoa bi ngan do. xSpeed = kich thuoc, ySpeed = thoi gian ton tai (tick). */
    public static final RegistryObject<SimpleParticleType> LILY =
            PARTICLES.register("lily", () -> new SimpleParticleType(true));
}
