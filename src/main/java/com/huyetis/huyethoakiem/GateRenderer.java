package com.huyetis.huyethoakiem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Random;

/** Ve Cong Bi Ngan: bo re cay anh dao to o giua va vong hoa bi ngan do quanh mep cong. */
public class GateRenderer extends EntityRenderer<GateEntity> {
    private static final ResourceLocation LILY =
            new ResourceLocation(HuyetHoaKiemMod.MODID, "textures/particle/lily.png");
    private static final float CENTER_ROOT_HEIGHT = 5.0F;
    private static final int RING_LILIES = 16;
    private static final int INNER_LILIES = 8;

    private final ItemRenderer itemRenderer;

    public GateRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public ResourceLocation getTextureLocation(GateEntity entity) {
        return LILY;
    }

    @Override
    protected int getBlockLightLevel(GateEntity entity, BlockPos pos) {
        return 15;
    }

    private static float ease(float t) {
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    @Override
    public void render(GateEntity entity, float entityYaw, float partialTick,
                       PoseStack pose, MultiBufferSource buffer, int packedLight) {
        float life = (float) entity.tickCount + partialTick;
        float radius = entity.getSize();
        float fade = ease(Mth.clamp(((float) entity.getLifetime() - life) / 14.0F, 0.0F, 1.0F));
        if (fade <= 0.01F) {
            return;
        }

        // Re cay anh dao o giua cong (moc len sau khi cong mo)
        float rootGrow = ease(Mth.clamp((life - 8.0F) / 12.0F, 0.0F, 1.0F));
        RootsRenderer.drawRoots(this.itemRenderer, pose, buffer, entity.level(), entity.getId(),
                CENTER_ROOT_HEIGHT * rootGrow * fade, 20.0F);

        // Hoa bi ngan
        Camera camera = this.entityRenderDispatcher.camera;
        Vec3 cam = camera.getPosition();
        float ex = (float) (Mth.lerp(partialTick, entity.xOld, entity.getX()) - cam.x());
        float ez = (float) (Mth.lerp(partialTick, entity.zOld, entity.getZ()) - cam.z());

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(LILY));
        PoseStack.Pose last = pose.last();
        Matrix4f mat = last.pose();
        Matrix3f nrm = last.normal();
        Random rnd = new Random(entity.getId() * 31L + 7L);
        int total = RING_LILIES + INNER_LILIES;
        for (int i = 0; i < total; i++) {
            double angle;
            double r;
            if (i < RING_LILIES) {
                angle = Math.PI * 2.0D * i / RING_LILIES + (rnd.nextDouble() - 0.5D) * 0.25D;
                r = radius * (0.82D + rnd.nextDouble() * 0.2D);
            } else {
                angle = rnd.nextDouble() * Math.PI * 2.0D;
                r = radius * (0.3D + rnd.nextDouble() * 0.45D);
            }
            float size = 1.3F + rnd.nextFloat() * 0.9F;
            float delay = rnd.nextFloat() * 20.0F;
            float grow = ease(Mth.clamp((life - 6.0F - delay) / 14.0F, 0.0F, 1.0F));
            if (grow <= 0.02F) {
                continue;
            }
            float lx = (float) (Math.cos(angle) * r);
            float lz = (float) (Math.sin(angle) * r);

            float px = ex + lx;
            float pz = ez + lz;
            float len = (float) Math.sqrt(px * px + pz * pz);
            float hx = len < 1.0E-4F ? 0.0F : px / len;
            float hz = len < 1.0E-4F ? 1.0F : pz / len;
            float half = size * 0.5F;
            float rx = -hz * half;
            float rz = hx * half;
            float h = size * grow;
            int a = (int) (255.0F * fade);
            float y = 0.03F;
            vertex(vc, mat, nrm, lx - rx, y, lz - rz, 0.0F, 1.0F, a);
            vertex(vc, mat, nrm, lx - rx, y + h, lz - rz, 0.0F, 0.0F, a);
            vertex(vc, mat, nrm, lx + rx, y + h, lz + rz, 1.0F, 0.0F, a);
            vertex(vc, mat, nrm, lx + rx, y, lz + rz, 1.0F, 1.0F, a);
        }
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n,
                               float x, float y, float z, float u, float v, int a) {
        vc.vertex(m, x, y, z)
                .color(255, 255, 255, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(n, 0.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
