package com.huyetis.huyethoakiem;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Vong phep thuc nam phang tren mat dat, mo ra dan nhu mot con mat dang mo. */
public class GateParticle extends TextureSheetParticle {
    private static final float OPEN_TICKS = 12.0F;
    private static final float FADE_TICKS = 12.0F;

    private final float radius;
    private final float yaw;

    protected GateParticle(ClientLevel level, double x, double y, double z,
                           double radius, double yaw, SpriteSet sprites) {
        super(level, x, y, z);
        this.radius = (float) Math.max(0.5D, radius);
        this.yaw = (float) yaw;
        this.lifetime = 70;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.pickSprite(sprites);
        this.setBoundingBox(this.getBoundingBox().inflate(this.radius));
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 cam = camera.getPosition();
        float px = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cam.x());
        float py = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cam.y());
        float pz = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cam.z());

        float life = (float) this.age + partialTicks;
        float t = Mth.clamp(life / OPEN_TICKS, 0.0F, 1.0F);
        float open = Math.max(0.02F, 1.0F - (1.0F - t) * (1.0F - t)); // mo dan nhu mo mat
        float fade = Mth.clamp(((float) this.lifetime - life) / FADE_TICKS, 0.0F, 1.0F);
        float a = fade * Math.min(1.0F, open * 2.5F);

        float cos = (float) Math.cos(this.yaw);
        float sin = (float) Math.sin(this.yaw);
        float ax = cos * this.radius;
        float az = sin * this.radius;
        float bx = -sin * this.radius * open;
        float bz = cos * this.radius * open;

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int light = 15728880;

        buffer.vertex(px - ax - bx, py, pz - az - bz).uv(u0, v1).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
        buffer.vertex(px - ax + bx, py, pz - az + bz).uv(u0, v0).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
        buffer.vertex(px + ax + bx, py, pz + az + bz).uv(u1, v0).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
        buffer.vertex(px + ax - bx, py, pz + az - bz).uv(u1, v1).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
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
            return new GateParticle(level, x, y, z, xSpeed, ySpeed, this.sprites);
        }
    }
}
