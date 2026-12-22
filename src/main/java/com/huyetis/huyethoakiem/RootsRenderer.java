package com.huyetis.huyethoakiem;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Ve bo re cay anh dao (mo hinh cherry_roots) troi muc tieu: moc len roi tut xuong dat. */
public class RootsRenderer extends EntityRenderer<RootsEntity> {
    /** Chieu cao mo hinh goc: 27,5 don vi = 27,5 / 16 block. */
    private static final float MODEL_HEIGHT = 27.5F / 16.0F;

    private final ItemRenderer itemRenderer;

    public RootsRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public ResourceLocation getTextureLocation(RootsEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    @Override
    protected int getBlockLightLevel(RootsEntity entity, BlockPos pos) {
        return 15;
    }

    @Override
    public void render(RootsEntity entity, float entityYaw, float partialTick,
                       PoseStack pose, MultiBufferSource buffer, int packedLight) {
        float life = (float) entity.tickCount + partialTick;
        float grow = Mth.clamp(life / 10.0F, 0.0F, 1.0F);
        grow = 1.0F - (1.0F - grow) * (1.0F - grow);
        float out = Mth.clamp(((float) entity.getLifetime() - life) / 14.0F, 0.0F, 1.0F);
        drawRoots(this.itemRenderer, pose, buffer, entity.level(), entity.getId(),
                entity.getSize() * grow * out, (entity.getId() * 53) % 360);
    }

    /** Ve mo hinh re voi chieu cao cho truoc (block), chan re dung o goc toa do. */
    static void drawRoots(ItemRenderer itemRenderer, PoseStack pose, MultiBufferSource buffer,
                          Level level, int seed, float height, float yawDegrees) {
        float s = height / MODEL_HEIGHT;
        if (s < 0.02F) {
            return;
        }
        ItemStack stack = new ItemStack(ModItems.CHERRY_ROOTS.get());
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(yawDegrees));
        pose.translate(0.0D, 0.5D * s, 0.0D);
        pose.scale(s, s, s);
        itemRenderer.renderStatic(stack, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, pose, buffer, level, seed);
        pose.popPose();
    }
}
