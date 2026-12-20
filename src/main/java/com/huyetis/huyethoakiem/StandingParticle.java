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

/**
 * Hinh dung thang dung tren mat dat, luon quay mat ve nguoi nhin (chi xoay quanh truc doc).
 * Dung cho re cay anh dao (moc len roi bi keo xuong dat) va hoa bi ngan.
 */
public class StandingParticle extends TextureSheetParticle {
    private static final float GROW_TICKS = 10.0F;
    private static final float OUT_TICKS = 14.0F;

    private final float size;
    private final boolean shrink;

    protected StandingParticle(ClientLevel level, double x, double y, double z,
                               double size, double lifetimeTicks, boolean shrink, SpriteSet sprites) {
        super(level, x, y, z);
        this.size = (float) Math.max(0.2D, size);
        this.shrink = shrink;
        this.lifetime = Math.max(1, (int) lifetimeTicks);
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.pickSprite(sprites);
        this.setBoundingBox(this.getBoundingBox().inflate(this.size));
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 cam = camera.getPosition();
        float px = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cam.x());
        float py = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cam.y());
        float pz = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cam.z());

        float life = (float) this.age + partialTicks;
        float grow = Mth.clamp(life / GROW_TICKS, 0.0F, 1.0F);
        grow = 1.0F - (1.0F - grow) * (1.0F - grow);
        float out = Mth.clamp(((float) this.lifetime - life) / OUT_TICKS, 0.0F, 1.0F);

        // Re: moc len roi tut xuong dat (bi keo xuong). Hoa: hien ra roi mo dan.
        float heightScale = this.shrink ? grow * out : grow;
        float a = this.shrink ? 1.0F : out;
        float height = this.size * heightScale;
        float half = this.size * 0.5F * (this.shrink ? (0.4F + 0.6F * heightScale) : 1.0F);
        if (height < 0.01F) {
            return;
        }

        // Truc ngang vuong goc voi huong nhin
        float hx = px;
        float hz = pz;
        float len = (float) Math.sqrt(hx * hx + hz * hz);
        if (len < 1.0E-4F) {
            hx = 0.0F;
            hz = 1.0F;
        } else {
            hx /= len;
            hz /= len;
        }
        float rx = -hz * half;
        float rz = hx * half;

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int light = 15728880;

        buffer.vertex(px - rx, py, pz - rz).uv(u0, v1).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
        buffer.vertex(px - rx, py + height, pz - rz).uv(u0, v0).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
        buffer.vertex(px + rx, py + height, pz + rz).uv(u1, v0).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
        buffer.vertex(px + rx, py, pz + rz).uv(u1, v1).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final boolean shrink;

        public Provider(SpriteSet sprites, boolean shrink) {
            this.sprites = sprites;
            this.shrink = shrink;
        }

        @Nullable
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new StandingParticle(level, x, y, z, xSpeed, ySpeed, this.shrink, this.sprites);
        }
    }
}
