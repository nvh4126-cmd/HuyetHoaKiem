package com.huyetis.huyethoakiem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Ve vet chem khi luoi liem bay: dau luoi liem huong ve phia truoc theo huong bay,
 * co nhieu hinh anh mo dan keo dai ra phia sau tao thanh vet cat.
 */
public class SlashWaveRenderer extends EntityRenderer<SlashWaveEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(HuyetHoaKiemMod.MODID, "textures/entity/slash_wave.png");
    private static final float HALF_LENGTH = 3.2F;
    private static final float HALF_HEIGHT = 2.6F;
    private static final int TRAIL = 5;
    private static final float TRAIL_STEP = 0.9F;

    public SlashWaveRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(SlashWaveEntity entity) {
        return TEXTURE;
    }

    @Override
    protected int getBlockLightLevel(SlashWaveEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(SlashWaveEntity entity, float entityYaw, float partialTick,
                       PoseStack pose, MultiBufferSource buffer, int packedLight) {
        Vec3 motion = entity.getDeltaMovement();
        if (motion.lengthSqr() < 1.0E-6D) {
            return;
        }
        Vector3f d = new Vector3f((float) motion.x, (float) motion.y, (float) motion.z).normalize();

        Camera camera = this.entityRenderDispatcher.camera;
        Vec3 cam = camera.getPosition();
        Vector3f view = new Vector3f(
                (float) (Mth.lerp(partialTick, entity.xOld, entity.getX()) - cam.x()),
                (float) (Mth.lerp(partialTick, entity.yOld, entity.getY()) - cam.y()),
                (float) (Mth.lerp(partialTick, entity.zOld, entity.getZ()) - cam.z()));
        if (view.lengthSquared() < 1.0E-6F) {
            return;
        }
        view.normalize();

        // Truc "phia truoc" = huong bay chieu len mat phang nhin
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

        float life = (float) entity.tickCount + partialTick;
        float fade = Mth.clamp((SlashWaveEntity.LIFE_TICKS - life) / 3.0F, 0.0F, 1.0F);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        PoseStack.Pose last = pose.last();
        Matrix4f mat = last.pose();
        Matrix3f nrm = last.normal();

        float scale = entity.getWaveScale();
        for (int k = 0; k < TRAIL; k++) {
            float back = -k * TRAIL_STEP;
            float alpha = (1.0F - (float) k / TRAIL) * fade;
            if (alpha <= 0.01F) {
                continue;
            }
            quad(vc, mat, nrm, d.x * back * scale, d.y * back * scale, d.z * back * scale, r, u, (int) (255.0F * alpha), scale);
        }
    }

    private static void quad(VertexConsumer vc, Matrix4f m, Matrix3f n,
                             float cx, float cy, float cz, Vector3f r, Vector3f u, int a, float scale) {
        float rx = r.x * HALF_LENGTH * scale;
        float ry = r.y * HALF_LENGTH * scale;
        float rz = r.z * HALF_LENGTH * scale;
        float ux = u.x * HALF_HEIGHT * scale;
        float uy = u.y * HALF_HEIGHT * scale;
        float uz = u.z * HALF_HEIGHT * scale;
        vertex(vc, m, n, cx - rx - ux, cy - ry - uy, cz - rz - uz, 0.0F, 1.0F, a);
        vertex(vc, m, n, cx - rx + ux, cy - ry + uy, cz - rz + uz, 0.0F, 0.0F, a);
        vertex(vc, m, n, cx + rx + ux, cy + ry + uy, cz + rz + uz, 1.0F, 0.0F, a);
        vertex(vc, m, n, cx + rx - ux, cy + ry - uy, cz + rz - uz, 1.0F, 1.0F, a);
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
