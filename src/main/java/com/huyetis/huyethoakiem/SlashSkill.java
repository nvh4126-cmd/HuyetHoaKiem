package com.huyetis.huyethoakiem;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Ky nang "Tam Tram Khi" (phim X): ban ra 3 vet chem khi tu kiem.
 * Ba vet xuat phat gan nhau roi tach ra dan (khong di song song), moi vet bay xa 40 block
 * va gay 500 sat thuong.
 */
public final class SlashSkill {
    /** Goc lech cua hai vet chem ngoai so voi vet giua (do). */
    private static final double FAN_ANGLE_DEG = 9.0D;
    /** Khoang cach ngang luc xuat phat giua cac vet chem (block). */
    private static final double START_SPACING = 1.4D;

    private SlashSkill() {
    }

    public static void cast(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
        right = right.lengthSqr() < 1.0E-6D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
        Vec3 origin = player.getEyePosition().add(look.scale(1.5D)).add(0.0D, -0.4D, 0.0D);

        for (int side = -1; side <= 1; side++) {
            // side > 0: ben phai, side < 0: ben trai, side = 0: o giua
            Vec3 dir = look.yRot((float) Math.toRadians(-side * FAN_ANGLE_DEG)).normalize();
            Vec3 pos = origin.add(right.scale(side * START_SPACING));

            SlashWaveEntity wave = new SlashWaveEntity(ModEntities.SLASH_WAVE.get(), level);
            wave.setPos(pos);
            wave.setDeltaMovement(dir.scale(SlashWaveEntity.SPEED));
            wave.setOwner(player);
            level.addFreshEntity(wave);
        }
    }
}
