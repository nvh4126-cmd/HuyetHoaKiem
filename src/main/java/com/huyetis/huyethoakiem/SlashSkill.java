package com.huyetis.huyethoakiem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Ky nang "Tam Tram Khi" (phim X): GIU phim de gong (toi da 20 giay), THA phim de ban ra
 * 3 vet chem khi. Gong cang lau vet chem cang to va cang manh.
 * Ba vet xuat phat gan nhau roi tach ra dan (khong di song song), moi vet bay xa 40 block.
 */
@Mod.EventBusSubscriber(modid = HuyetHoaKiemMod.MODID)
public final class SlashSkill {
    /** Thoi gian gong toi da: 400 tick = 20 giay. */
    public static final int MAX_CHARGE_TICKS = 400;

    /** Goc lech cua hai vet chem ngoai so voi vet giua (do). */
    private static final double FAN_ANGLE_DEG = 9.0D;
    /** Khoang cach ngang luc xuat phat giua cac vet chem (block) khi chua gong. */
    private static final double START_SPACING = 1.4D;

    /** Nguoi choi dang gong -> tick bat dau gong. */
    private static final Map<UUID, Long> CHARGING = new HashMap<>();

    private SlashSkill() {
    }

    public static void beginCharge(ServerPlayer player) {
        CHARGING.put(player.getUUID(), player.serverLevel().getGameTime());
    }

    public static void cancelCharge(ServerPlayer player) {
        CHARGING.remove(player.getUUID());
    }

    /** @return ti le gong 0..1, hoac -1 neu nguoi choi khong o trang thai gong. */
    public static double endCharge(ServerPlayer player) {
        Long start = CHARGING.remove(player.getUUID());
        if (start == null) {
            return -1.0D;
        }
        long held = player.serverLevel().getGameTime() - start;
        return Math.max(0.0D, Math.min(1.0D, (double) held / MAX_CHARGE_TICKS));
    }

    /** Ban 3 vet chem. charge: 0 (khong gong) .. 1 (gong du 20 giay). */
    public static void cast(ServerLevel level, ServerPlayer player, double charge) {
        float scale = 1.0F + (SlashWaveEntity.MAX_SCALE - 1.0F) * (float) charge;
        float damage = SlashWaveEntity.DAMAGE * (1.0F + (SlashWaveEntity.MAX_DAMAGE_MULTIPLIER - 1.0F) * (float) charge);

        Vec3 look = player.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
        right = right.lengthSqr() < 1.0E-6D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
        Vec3 origin = player.getEyePosition().add(look.scale(1.5D + scale)).add(0.0D, -0.4D, 0.0D);

        for (int side = -1; side <= 1; side++) {
            // side > 0: ben phai, side < 0: ben trai, side = 0: o giua
            Vec3 dir = look.yRot((float) Math.toRadians(-side * FAN_ANGLE_DEG)).normalize();
            Vec3 pos = origin.add(right.scale(side * START_SPACING * scale));

            SlashWaveEntity wave = new SlashWaveEntity(ModEntities.SLASH_WAVE.get(), level);
            wave.setPos(pos);
            wave.setDeltaMovement(dir.scale(SlashWaveEntity.SPEED));
            wave.setOwner(player);
            wave.setWaveScale(scale);
            wave.setDamage(damage);
            level.addFreshEntity(wave);
        }
    }

    /** Hieu ung khi dang gong: hat tu tu tu quanh nguoi, thanh thong bao tren thanh hotbar. */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || CHARGING.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Long>> it = CHARGING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Long> entry = it.next();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || !player.isAlive()
                    || !(player.getMainHandItem().getItem() instanceof HuyetHoaKiemItem)) {
                it.remove(); // roi kiem / chet / thoat game: huy gong
                continue;
            }
            ServerLevel level = player.serverLevel();
            long held = level.getGameTime() - entry.getValue();
            double c = Math.min(1.0D, (double) held / MAX_CHARGE_TICKS);

            if (held % 3 == 0) {
                int count = 1 + (int) (c * 7.0D);
                double spread = 0.7D + c * 0.9D;
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, player.getX(), player.getY(0.55D), player.getZ(),
                        count, spread, 0.8D, spread, 0.01D);
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, player.getX(), player.getY(0.9D), player.getZ(),
                        count, spread, 0.9D, spread, 0.0D);
                if (c >= 1.0D) {
                    level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY(0.5D), player.getZ(),
                            3, 0.9D, 0.9D, 0.9D, 0.02D);
                }
            }
            if (held % 5 == 0) {
                String seconds = String.format(Locale.ROOT, "%.1f", held / 20.0D);
                String power = String.format(Locale.ROOT, "%.1f", 1.0D + (SlashWaveEntity.MAX_DAMAGE_MULTIPLIER - 1.0D) * c);
                player.displayClientMessage(Component.translatable(
                                c >= 1.0D ? "message.huyethoakiem.charge_full" : "message.huyethoakiem.charge",
                                seconds, power)
                        .withStyle(c >= 1.0D ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD), true);
            }
            // Am thanh moc: 25%, 50%, 75%, 100%
            long quarter = MAX_CHARGE_TICKS / 4;
            if (held > 0 && held % quarter == 0 && held <= MAX_CHARGE_TICKS) {
                float pitch = 0.6F + 0.4F * (float) (held / quarter) / 4.0F * 2.0F;
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        held == MAX_CHARGE_TICKS ? SoundEvents.PLAYER_LEVELUP : SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS, 1.0F, pitch);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        CHARGING.clear();
    }
}
