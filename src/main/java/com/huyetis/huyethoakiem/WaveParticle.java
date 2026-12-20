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
import org.joml.Vector3f;

/**
 * Vet chem khi hinh luoi liem. Tam anh luon xoay sao cho "duoi" vet chem huong ve phia sau,
 * dau luoi liem huong ve phia truoc theo huong bay, nhin tu goc nao cung thay ro.
 */
public class WaveParticle extends TextureSheetParticle {
    private static final float HALF_LENGTH = 3.4F;
    private static final float HALF_HEIGHT = 2.7F;

    private final Vec3 dir;

    protected WaveParticle(ClientLevel level, double x, double y, double z,
                           double dx, double dy, double dz, SpriteSet sprites) {
        super(level, x, y, z);
        Vec3 d = new Vec3(dx, dy, dz);
        this.dir = d.lengthSqr() < 1.0E-6D ? new Vec3(0.0D, 0.0D, 1.0D) : d.normalize();
        this.lifetime = 4;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.alpha = 1.0F;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.alpha = Math.max(0.0F, 1.0F - (float) this.age / (float) this.lifetime);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 cam = camera.getPosition();
        float px = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cam.x());
        float py = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cam.y());
        float pz = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cam.z());

        Vector3f view = new Vector3f(px, py, pz);
        if (view.lengthSquared() < 1.0E-6F) {
            return;
        }
        view.normalize();

        // Truc "phia truoc" = huong bay chieu len mat phang nhin
        Vector3f d = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);
        float dot = d.dot(view);
        Vector3f r = new Vector3f(d.x - view.x * dot, d.y - view.y * dot, d.z - view.z * dot);
        if (r.lengthSquared() < 1.0E-4F) {
            r = new Vector3f(view).cross(new Vector3f(0.0F, 1.0F, 0.0F));
            if (r.lengthSquared() < 1.0E-4F) {
                r = new Vector3f(1.0F, 0.0F, 0.0F);
            }
        }
        r.normalize();
        Vector3f u = new Vector3f(r).cross(view).normalize();

        float rx = r.x * HALF_LENGTH, ry = r.y * HALF_LENGTH, rz = r.z * HALF_LENGTH;
        float ux = u.x * HALF_HEIGHT, uy = u.y * HALF_HEIGHT, uz = u.z * HALF_HEIGHT;

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();
        int light = this.getLightColor(partialTicks);

        buffer.vertex(px - rx - ux, py - ry - uy, pz - rz - uz).uv(u0, v1)
                .color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        buffer.vertex(px - rx + ux, py - ry + uy, pz - rz + uz).uv(u0, v0)
                .color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        buffer.vertex(px + rx + ux, py + ry + uy, pz + rz + uz).uv(u1, v0)
                .color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
        buffer.vertex(px + rx - ux, py + ry - uy, pz + rz - uz).uv(u1, v1)
                .color(this.rCol, this.gCol, this.bCol, this.alpha).uv2(light).endVertex();
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 15728880;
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
            return new WaveParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
