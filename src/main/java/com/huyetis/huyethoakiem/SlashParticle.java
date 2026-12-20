package com.huyetis.huyethoakiem;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.Nullable;

/** Vet chem hinh cung mau do, xuat hien roi mo dan, nhu khong khi bi xe rach. */
public class SlashParticle extends TextureSheetParticle {

    protected SlashParticle(ClientLevel level, double x, double y, double z, double rollRadians, SpriteSet sprites) {
        super(level, x, y, z);
        this.lifetime = 9;
        this.quadSize = 1.7F;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.alpha = 1.0F;
        this.roll = (float) rollRadians;
        this.oRoll = this.roll;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float t = (float) this.age / (float) this.lifetime;
        this.alpha = Math.max(0.0F, 1.0F - t * t);
        this.quadSize += 0.09F;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 15728880; // luon sang
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Nullable
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new SlashParticle(level, x, y, z, xSpeed, this.sprites);
        }
    }
}
