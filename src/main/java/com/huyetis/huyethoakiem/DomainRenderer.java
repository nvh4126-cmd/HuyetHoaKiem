package com.huyetis.huyethoakiem;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.Random;

/**
 * Ve lanh dia: qua cau thien ha (den, day sao), mat dat khong gian, hoa bi ngan,
 * cay anh dao khong lo moc len tu dinh qua cau, va day do troi ke dich.
 */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID, value = Dist.CLIENT)
public final class DomainRenderer {
    private static final ResourceLocation GALAXY = new ResourceLocation(HuyetHoaKiemMod.MODID, "textures/domain/galaxy.png");
    private static final ResourceLocation FLOOR = new ResourceLocation(HuyetHoaKiemMod.MODID, "textures/domain/floor.png");
    private static final ResourceLocation TREE = new ResourceLocation(HuyetHoaKiemMod.MODID, "textures/domain/tree.png");
    private static final ResourceLocation LILY = new ResourceLocation(HuyetHoaKiemMod.MODID, "textures/particle/lily.png");

    private static final float TREE_WIDTH = 64.0F;
    private static final float TREE_ASPECT = 0.5469F;   // cao / rong cua anh cay
    private static final float TREE_BASE_OFFSET = 12.0F; // goc cay nam sau dinh qua cau

    private DomainRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ClientDomains.all().isEmpty()) {
            return;
        }
        long now = mc.level.getGameTime();
        ClientDomains.removeExpired(now);
        if (ClientDomains.all().isEmpty()) {
            return;
        }
        float partial = event.getPartialTick();
        Camera camera = event.getCamera();
        Vec3 cam = camera.getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        Matrix4f m = pose.last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        for (ClientDomains.Domain d : ClientDomains.all()) {
            float age = (float) (now - d.startTick) + partial;
            drawDomain(m, cam, d, age, mc, partial);
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        pose.popPose();
    }

    private static float clamp01(float v) {
        return Math.max(0.0F, Math.min(1.0F, v));
    }

    private static float ease(float t) {
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    private static void drawDomain(Matrix4f m, Vec3 cam, ClientDomains.Domain d, float age, Minecraft mc, float partial) {
        float ox = (float) (d.x - cam.x);
        float oy = (float) (d.y - cam.y);
        float oz = (float) (d.z - cam.z);

        float open = ease(clamp01(age / 20.0F));
        float fade = ease(clamp01(((float) d.duration - age) / 20.0F));
        float scale = Math.min(open, fade);
        float radius = (float) d.radius * scale;

        // 1) Qua cau thien ha
        if (radius > 0.3F) {
            drawSphere(m, ox, oy, oz, radius, age);
        }
        // 2) Mat dat khong gian
        drawFloor(m, ox, oy, oz, (float) d.radius * 0.99F, scale);
        // 3) Hoa bi ngan (trong va ngoai qua cau)
        drawLilies(m, ox, oy, oz, d, age, fade);
        // 4) Cay anh dao khong lo
        drawTree(m, ox, oy, oz, age, fade);
        // 5) Day do troi ke dich
        if (scale > 0.9F) {
            drawStrings(m, cam, d, mc, partial);
        }
    }

    // ---------------------------------------------------------------- qua cau
    private static void sphereVertex(BufferBuilder b, Matrix4f m, float ox, float oy, float oz, float r,
                                     float phi, float theta, float u, float v) {
        float cp = (float) Math.cos(phi);
        b.vertex(m, ox + r * cp * (float) Math.cos(theta), oy + r * (float) Math.sin(phi), oz + r * cp * (float) Math.sin(theta))
                .uv(u, v).color(255, 255, 255, 255).endVertex();
    }

    private static void drawSphere(Matrix4f m, float ox, float oy, float oz, float r, float age) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, GALAXY);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        final int lat = 20;
        final int lon = 40;
        float uOff = age * 0.0015F;
        for (int i = 0; i < lat; i++) {
            float phi0 = (float) (Math.PI * ((double) i / lat - 0.5D));
            float phi1 = (float) (Math.PI * ((double) (i + 1) / lat - 0.5D));
            float v0 = 1.0F - (float) i / lat;
            float v1 = 1.0F - (float) (i + 1) / lat;
            for (int j = 0; j < lon; j++) {
                float t0 = (float) (Math.PI * 2.0D * j / lon);
                float t1 = (float) (Math.PI * 2.0D * (j + 1) / lon);
                float u0 = (float) j / lon + uOff;
                float u1 = (float) (j + 1) / lon + uOff;
                sphereVertex(b, m, ox, oy, oz, r, phi0, t0, u0, v0);
                sphereVertex(b, m, ox, oy, oz, r, phi1, t0, u0, v1);
                sphereVertex(b, m, ox, oy, oz, r, phi1, t1, u1, v1);
                sphereVertex(b, m, ox, oy, oz, r, phi0, t1, u1, v0);
            }
        }
        BufferUploader.drawWithShader(b.end());
    }

    // ---------------------------------------------------------------- mat dat
    private static void drawFloor(Matrix4f m, float ox, float oy, float oz, float r, float alphaScale) {
        if (alphaScale <= 0.02F) {
            return;
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, FLOOR);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        float y = oy + 0.03F;
        int a = (int) (255.0F * alphaScale);
        b.vertex(m, ox - r, y, oz - r).uv(0.0F, 0.0F).color(255, 255, 255, a).endVertex();
        b.vertex(m, ox - r, y, oz + r).uv(0.0F, 1.0F).color(255, 255, 255, a).endVertex();
        b.vertex(m, ox + r, y, oz + r).uv(1.0F, 1.0F).color(255, 255, 255, a).endVertex();
        b.vertex(m, ox + r, y, oz - r).uv(1.0F, 0.0F).color(255, 255, 255, a).endVertex();
        BufferUploader.drawWithShader(b.end());
    }

    // ---------------------------------------------------------------- hoa bi ngan
    private static void drawLilies(Matrix4f m, float ox, float oy, float oz, ClientDomains.Domain d, float age, float fade) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, LILY);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        float y = oy + 0.04F;
        for (int k = 0; k < d.lilyX.length; k++) {
            float grow = ease(clamp01((age - 8.0F - d.lilyDelay[k]) / 14.0F)) * fade;
            if (grow <= 0.02F) {
                continue;
            }
            float px = ox + d.lilyX[k];
            float pz = oz + d.lilyZ[k];
            float len = (float) Math.sqrt(px * px + pz * pz);
            float hx = len < 1.0E-4F ? 0.0F : px / len;
            float hz = len < 1.0E-4F ? 1.0F : pz / len;
            float half = d.lilySize[k] * 0.5F;
            float rx = -hz * half;
            float rz = hx * half;
            float h = d.lilySize[k] * grow;
            b.vertex(m, px - rx, y, pz - rz).uv(0.0F, 1.0F).color(255, 255, 255, 255).endVertex();
            b.vertex(m, px - rx, y + h, pz - rz).uv(0.0F, 0.0F).color(255, 255, 255, 255).endVertex();
            b.vertex(m, px + rx, y + h, pz + rz).uv(1.0F, 0.0F).color(255, 255, 255, 255).endVertex();
            b.vertex(m, px + rx, y, pz + rz).uv(1.0F, 1.0F).color(255, 255, 255, 255).endVertex();
        }
        BufferUploader.drawWithShader(b.end());
    }

    // ---------------------------------------------------------------- cay anh dao
    private static void drawTree(Matrix4f m, float ox, float oy, float oz, float age, float fade) {
        float grow = ease(clamp01((age - 12.0F) / 60.0F)) * fade;
        if (grow <= 0.02F) {
            return;
        }
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, TREE);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        float len = (float) Math.sqrt(ox * ox + oz * oz);
        float hx = len < 1.0E-4F ? 0.0F : ox / len;
        float hz = len < 1.0E-4F ? 1.0F : oz / len;
        float half = TREE_WIDTH * 0.5F * grow;
        float rx = -hz * half;
        float rz = hx * half;
        float y = oy + TREE_BASE_OFFSET;
        float h = TREE_WIDTH * TREE_ASPECT * grow;
        b.vertex(m, ox - rx, y, oz - rz).uv(0.0F, 1.0F).color(255, 255, 255, 255).endVertex();
        b.vertex(m, ox - rx, y + h, oz - rz).uv(0.0F, 0.0F).color(255, 255, 255, 255).endVertex();
        b.vertex(m, ox + rx, y + h, oz + rz).uv(1.0F, 0.0F).color(255, 255, 255, 255).endVertex();
        b.vertex(m, ox + rx, y, oz + rz).uv(1.0F, 1.0F).color(255, 255, 255, 255).endVertex();
        BufferUploader.drawWithShader(b.end());
    }

    // ---------------------------------------------------------------- day do
    private static void drawStrings(Matrix4f m, Vec3 cam, ClientDomains.Domain d, Minecraft mc, float partial) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        double radiusSqr = d.radius * d.radius;
        Vec3 center = new Vec3(d.x, d.y, d.z);
        boolean any = false;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity living) || !(living instanceof Enemy) || !living.isAlive()) {
                continue;
            }
            if (living.position().distanceToSqr(center) > radiusSqr) {
                continue;
            }
            Vec3 target = living.getPosition(partial).add(0.0D, living.getBbHeight() * 0.6D, 0.0D);
            for (int k = 0; k < 5; k++) {
                Random rnd = new Random(living.getId() * 7919L + k * 104729L);
                double theta = rnd.nextDouble() * Math.PI * 2.0D;
                double phi = 0.1D + rnd.nextDouble() * 1.0D;
                Vec3 dir = new Vec3(Math.cos(theta) * Math.cos(phi), Math.sin(phi), Math.sin(theta) * Math.cos(phi));
                Vec3 anchor = center.add(dir.scale(d.radius));
                ribbon(b, m, anchor.subtract(cam), target.subtract(cam), 0.04F);
                any = true;
            }
        }
        if (any) {
            BufferUploader.drawWithShader(b.end());
        } else {
            b.end();
        }
    }

    private static void ribbon(BufferBuilder b, Matrix4f m, Vec3 a, Vec3 c, float width) {
        Vec3 dir = c.subtract(a);
        Vec3 side = dir.cross(a);
        if (side.lengthSqr() < 1.0E-8D) {
            return;
        }
        side = side.normalize().scale(width);
        b.vertex(m, (float) (a.x - side.x), (float) (a.y - side.y), (float) (a.z - side.z)).color(190, 0, 30, 110).endVertex();
        b.vertex(m, (float) (a.x + side.x), (float) (a.y + side.y), (float) (a.z + side.z)).color(190, 0, 30, 110).endVertex();
        b.vertex(m, (float) (c.x + side.x), (float) (c.y + side.y), (float) (c.z + side.z)).color(255, 20, 50, 235).endVertex();
        b.vertex(m, (float) (c.x - side.x), (float) (c.y - side.y), (float) (c.z - side.z)).color(255, 20, 50, 235).endVertex();
    }
}
